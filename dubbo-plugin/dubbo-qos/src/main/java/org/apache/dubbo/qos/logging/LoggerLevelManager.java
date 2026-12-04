/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.dubbo.qos.logging;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * QoS 管理命令中的管理器。处理入口为 {@code execute}。
 *
 * Process-local, bounded temporary overrides. No work on RPC/logging hot paths.
 * A single lazily started timer observes current deadlines, so an older timeout cannot undo
 * a renewed override. Failed restorations remain visible and retain a slot for manual retry.
 */
public final class LoggerLevelManager {
    private static final Pattern NAME = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*");

    /** 解析器。 */
    private final LoggerLevelAccess.Resolver resolver;

    /** 在 {@link #set} 中通过 {@code getAsLong} 访问的 {@code LongSupplier}。 */
    private final LongSupplier clock;

    /** 由 {@link #ensureTimer} 查询的{@code Supplier<ScheduledExecutorService>}。 */
    private final Supplier<ScheduledExecutorService> schedulerFactory;

    /** 上限。 */
    private final int limit;

    /** {@code changes}的索引，映射类型为 {@code Map<String, Change>}。 */
    private final Map<String, Change> changes = new LinkedHashMap<>();

    /** 在 {@link #remember} 中通过 {@code addLast} 访问的 {@code Deque}。 */
    private final Deque<Map<String, Object>> recent = new ArrayDeque<>();

    /** 在 {@link #stopIdleTimer} 中通过 {@code shutdown} 访问的 {@code ScheduledExecutorService}。 */
    private ScheduledExecutorService scheduler;

    /**
     * QoS 管理命令中的 {@code Holder}。
     */
    private static final class Holder {
        private static final LoggerLevelManager INSTANCE = new LoggerLevelManager(
                ReflectiveLoggerLevelAccess::resolve,
                System::nanoTime,
                () -> Executors.newSingleThreadScheduledExecutor(task -> {
                    Thread thread = new Thread(task, "Dubbo-qos-loglevel");
                    thread.setDaemon(true);
                    thread.setContextClassLoader(LoggerLevelManager.class.getClassLoader());
                    return thread;
                }),
                64);
    }

    /**
     * 读取实例。
     *
     * @return 实例
     */
    public static LoggerLevelManager getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * 构造时保存解析器、{@code clock}、{@code schedulerFactory}。
     *
     * @param resolver 解析器
     * @param limit 上限
     */
    LoggerLevelManager(
            LoggerLevelAccess.Resolver resolver,
            LongSupplier clock,
            Supplier<ScheduledExecutorService> schedulerFactory,
            int limit) {
        this.resolver = resolver;
        this.clock = clock;
        this.schedulerFactory = schedulerFactory;
        this.limit = limit;
    }

    /**
     * 内部调用 {@link #result}。
     *
     * @param action 操作
     * @param name 名称
     * @param level 级别
     */
    public synchronized Map<String, Object> execute(String action, String name, String level, int duration) {
        if ("status".equals(action)) {
            Map<String, Object> result = result("OK", action, "");
            result.put("limit", limit);
            result.put("pending", changes.size());
            ArrayList<Map<String, Object>> pending = new ArrayList<>();
            for (Change change : changes.values()) {
                pending.add(describe(change, change.state, "pending"));
            }
            result.put("changes", pending);
            result.put("recent", new ArrayList<>(recent));
            return result;
        }
        if (name == null
                || name.length() > 256
                || !NAME.matcher(name).matches()
                || !(name.equals("org.apache.dubbo") || name.startsWith("org.apache.dubbo."))) {
            return error("INVALID_ARGUMENT", action, name, "A Dubbo logger name of at most 256 characters is required");
        }
        if ("set".equals(action)
                && (duration < 1
                        || duration > 600
                        || !("TRACE".equals(level)
                                || "DEBUG".equals(level)
                                || "INFO".equals(level)
                                || "WARN".equals(level)
                                || "ERROR".equals(level)
                                || "OFF".equals(level)))) {
            return error(
                    "INVALID_ARGUMENT", action, name, "level must be TRACE..OFF and duration must be 1..600 seconds");
        }
        try {
            switch (action) {
                case "get":
                    LoggerLevelAccess target = resolver.resolve(name);
                    Map<String, Object> result = read(target, "OK", action, name);
                    Change existing = changes.get(name);
                    if (existing != null) {
                        result.put("override", describe(existing, existing.state, "pending"));
                        result.put("overrideStillOwned", owned(existing));
                    }
                    return result;
                case "set":
                    return set(name, level, duration);
                case "restore":
                    Change change = changes.get(name);
                    return change == null ? result("NOT_MANAGED", action, name) : restore(change, "manual");
                default:
                    return error("INVALID_ARGUMENT", action, name, "Unknown loglevel action");
            }
        } catch (Throwable failure) {
            return error(unsupported(failure) ? "UNSUPPORTED" : "ERROR", action, name, failure);
        } finally {
            stopIdleTimer();
        }
    }

    /**
     * 内部调用 {@code error}。
     *
     * @param name 名称
     * @param level 级别
     */
    private Map<String, Object> set(String name, String level, int duration) throws Exception {
        Change old = changes.get(name);
        if (old == null && changes.size() >= limit) {
            return error("CAPACITY_REJECTED", "set", name, "Temporary log level capacity reached");
        }
        if (old != null && (!"ACTIVE".equals(old.state) || !owned(old))) {
            return error("CONFLICT", "set", name, "Restore or resolve the previous override first");
        }
        LoggerLevelAccess access = old == null ? resolver.resolve(name) : old.access;
        if (!access.isCurrent()) {
            return error("CONFLICT", "set", name, "Logger configuration changed during inspection");
        }
        String before = access.configuredLevel();
        if (old == null && !before.equals(access.originalConfiguredLevel())) {
            return error("CONFLICT", "set", name, "Level changed while capturing the original configuration");
        }
        // Validate reads and arm recovery before mutating the backend.
        access.effectiveLevel();
        ensureTimer();
        Change change = old == null ? new Change(name, access, before) : old;
        try {
            access.setLevel(level);
            if (!access.isCurrent()
                    || !level.equals(access.configuredLevel())
                    || !level.equals(access.effectiveLevel())) {
                throw new IllegalStateException("Backend did not retain the requested level");
            }
        } catch (Throwable failure) {
            rethrowFatal(failure);
            Map<String, Object> result = error("ERROR", "set", name, failure);
            try {
                // Only undo an observed state belonging to this operation.
                String actual = access.configuredLevel();
                if (!access.isCurrent() || !(actual.equals(level) || actual.equals(before))) {
                    throw new IllegalStateException("Concurrent change detected; rollback skipped");
                }
                if (old == null) {
                    access.restore();
                } else {
                    access.setLevel(before);
                }
                if (!before.equals(access.configuredLevel())
                        || (!"INHERITED".equals(before) && !before.equals(access.effectiveLevel()))) {
                    throw new IllegalStateException("Rollback verification failed");
                }
                result.put("rollback", "RESTORED");
            } catch (Throwable rollbackFailure) {
                rethrowFatal(rollbackFailure);
                change.expected = level;
                try {
                    String actual = access.configuredLevel();
                    if (actual.equals(before)) {
                        change.expected = actual;
                    }
                } catch (Throwable readFailure) {
                    rethrowFatal(readFailure);
                }
                change.state = "RESTORE_FAILED";
                change.lastError = message(rollbackFailure);
                changes.put(name, change);
                result.put("rollback", "FAILED");
                result.put("rollbackError", change.lastError);
            }
            remember(result);
            return result;
        }
        change.expected = level;
        change.deadline = clock.getAsLong() + TimeUnit.SECONDS.toNanos(duration);
        change.state = "ACTIVE";
        change.lastError = "";
        changes.put(name, change);
        Map<String, Object> result = read(access, "OK", "set", name);
        result.putAll(describe(change, "OK", "set"));
        return result;
    }

    /**
     * 相关处理委托给 {@code change.access.isCurrent}。
     *
     * @param change 变更
     * @return 条件是否成立
     */
    private boolean owned(Change change) throws Exception {
        return change.access.isCurrent() && change.expected.equals(change.access.configuredLevel());
    }

    /**
     * 内部调用 {@link #owned}。
     *
     * @param change 变更
     */
    private Map<String, Object> restore(Change change, String reason) {
        Map<String, Object> result;
        try {
            if (!owned(change)) {
                result = error(
                        "CONFLICT",
                        "restore",
                        change.name,
                        "Adapter, context, configuration or level changed; no automatic overwrite");
                changes.remove(change.name);
            } else {
                change.access.restore();
                if (!change.original.equals(change.access.configuredLevel())
                        || (!"INHERITED".equals(change.original)
                                && !change.original.equals(change.access.effectiveLevel()))) {
                    throw new IllegalStateException("Restoration verification failed");
                }
                changes.remove(change.name);
                result = read(change.access, "RESTORED", "restore", change.name);
            }
        } catch (Throwable failure) {
            rethrowFatal(failure);
            change.state = "RESTORE_FAILED";
            change.lastError = message(failure);
            changes.put(change.name, change);
            result = error("RESTORE_FAILED", "restore", change.name, failure);
            // A setter can succeed before a listener/update throws. Permit retry from that state.
            try {
                String actual = change.access.configuredLevel();
                if (actual.equals(change.original)) {
                    change.expected = actual;
                }
            } catch (Throwable readFailure) {
                rethrowFatal(readFailure);
            }
        }
        result.put("reason", reason);
        result.put("originalConfiguredLevel", change.original);
        remember(result);
        return result;
    }

    /**
     * 内部调用 {@link #restore}。
     */
    synchronized void expireDue() {
        try {
            long now = clock.getAsLong();
            for (Change change : new ArrayList<>(changes.values())) {
                if ("ACTIVE".equals(change.state) && now - change.deadline >= 0) {
                    restore(change, "duration");
                }
            }
        } finally {
            stopIdleTimer();
        }
    }

    /**
     * 相关处理委托给 {@code created.scheduleWithFixedDelay}。
     */
    private void ensureTimer() {
        if (scheduler == null) {
            ScheduledExecutorService created = schedulerFactory.get();
            try {
                created.scheduleWithFixedDelay(this::expireDue, 1, 1, TimeUnit.SECONDS);
                scheduler = created;
            } catch (RuntimeException | LinkageError failure) {
                created.shutdown();
                throw failure;
            }
        }
    }

    /**
     * 停止空闲定时器。相关处理委托给 {@code changes.values}。
     */
    private void stopIdleTimer() {
        if (scheduler != null && changes.values().stream().noneMatch(change -> "ACTIVE".equals(change.state))) {
            scheduler.shutdown();
            scheduler = null;
        }
    }

    /**
     * 内部调用 {@link #result}。
     *
     * @param change 变更
     * @param status 状态
     * @param action 操作
     */
    private Map<String, Object> describe(Change change, String status, String action) {
        Map<String, Object> result = result(status, action, change.name);
        result.put("backend", change.access.backend());
        result.put("originalConfiguredLevel", change.original);
        result.put("requestedLevel", change.expected);
        result.put(
                "remainingMillis",
                "ACTIVE".equals(change.state)
                        ? Math.max(0, TimeUnit.NANOSECONDS.toMillis(change.deadline - clock.getAsLong()))
                        : 0);
        result.put("lastError", change.lastError);
        return result;
    }

    /**
     * 内部调用 {@link #result}。
     *
     * @param access 访问
     * @param status 状态
     * @param action 操作
     * @param name 名称
     */
    private static Map<String, Object> read(LoggerLevelAccess access, String status, String action, String name)
            throws Exception {
        Map<String, Object> result = result(status, action, name);
        result.put("backend", access.backend());
        result.put("configuredLevel", access.configuredLevel());
        result.put("effectiveLevel", access.effectiveLevel());
        result.put("scope", "LOGGER_LEVEL_ONLY_APPENDER_FILTERS_UNCHANGED");
        return result;
    }

    /**
     * 相关处理委托给 {@code recent.addLast}。
     *
     * @param result 结果
     */
    private void remember(Map<String, Object> result) {
        recent.addLast(new LinkedHashMap<>(result));
        while (recent.size() > limit) {
            recent.removeFirst();
        }
    }

    /**
     * 通过 {@code result} 记录键值映射。
     *
     * @param status 状态
     * @param action 操作
     * @param name 名称
     */
    private static Map<String, Object> result(String status, String action, String name) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", status);
        result.put("action", action);
        result.put("logger", name);
        return result;
    }

    /**
     * 内部调用 {@link #rethrowFatal}。
     *
     * @param status 状态
     * @param action 操作
     * @param name 名称
     * @param failure 失败
     */
    private static Map<String, Object> error(String status, String action, String name, Throwable failure) {
        rethrowFatal(failure);
        return error(status, action, name, message(failure));
    }

    /**
     * 内部调用 {@link #result}。
     *
     * @param status 状态
     * @param action 操作
     * @param name 名称
     * @param message 消息
     */
    private static Map<String, Object> error(String status, String action, String name, String message) {
        Map<String, Object> result = result(status, action, name);
        result.put("message", message);
        return result;
    }

    /**
     * 相关处理委托给 {@code failure.getCause}。
     *
     * @param failure 失败
     */
    private static Throwable unwrap(Throwable failure) {
        while (failure instanceof InvocationTargetException && failure.getCause() != null) {
            failure = failure.getCause();
        }
        return failure;
    }

    /**
     * 内部调用 {@link #unwrap}。
     *
     * @param failure 失败
     * @return 条件是否成立
     */
    private static boolean unsupported(Throwable failure) {
        Throwable cause = unwrap(failure);
        return cause instanceof ReflectiveOperationException
                || cause instanceof LinkageError
                || cause instanceof UnsupportedOperationException
                || cause instanceof SecurityException
                || cause.getClass().getName().equals("java.lang.reflect.InaccessibleObjectException");
    }

    /**
     * 内部调用 {@link #unwrap}。
     *
     * @param failure 失败
     */
    private static void rethrowFatal(Throwable failure) {
        Throwable cause = unwrap(failure);
        if (cause instanceof VirtualMachineError) {
            throw (VirtualMachineError) cause;
        }
        if (cause instanceof ThreadDeath) {
            throw (ThreadDeath) cause;
        }
    }

    /**
     * 内部调用 {@link #unwrap}。
     *
     * @param failure 失败
     */
    private static String message(Throwable failure) {
        String value = unwrap(failure).toString();
        return value.length() > 512 ? value.substring(0, 512) : value;
    }

    /**
     * 保存QoS 管理命令所需的名称、访问、原始。
     */
    private static final class Change {
        /** 名称。 */
        final String name;

        /** 访问。 */
        final LoggerLevelAccess access;

        /** 原始。 */
        final String original;

        /** 期望值。 */
        String expected;

        long deadline;

        /** 状态。 */
        String state = "ACTIVE";

        /** 末项错误。 */
        String lastError = "";

        /**
         * 构造时保存名称、访问、原始。
         *
         * @param name 名称
         * @param access 访问
         * @param original 原始
         */
        Change(String name, LoggerLevelAccess access, String original) {
            this.name = name;
            this.access = access;
            this.original = original;
        }
    }
}
