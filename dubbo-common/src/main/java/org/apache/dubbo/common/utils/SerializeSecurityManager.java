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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_FAILED_NOTIFY_EVENT;

/**
 * 框架公共工具中的管理器。内部持有 {@code allowedPrefix}。
 */
public class SerializeSecurityManager {
    /** 记录 SerializeSecurityManager 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(SerializeSecurityManager.class);

    /** 由 {@link #addToAllowed} 添加元素的集合字符串。 */
    private final Set<String> allowedPrefix = new ConcurrentHashSet<>();

    /** 由 {@link #addToAlwaysAllowed} 添加元素的集合字符串。 */
    private final Set<String> alwaysAllowedPrefix = new ConcurrentHashSet<>();

    /** 由 {@link #addToDisAllowed} 添加元素的集合字符串。 */
    private final Set<String> disAllowedPrefix = new ConcurrentHashSet<>();

    /** 监听器集合。 */
    private final Set<AllowClassNotifyListener> listeners = new ConcurrentHashSet<>();

    /** {@code resolvedClassObservers}的索引，映射类型为 {@code ConcurrentHashMap<Consumer<Class<?>>, AtomicBoolean>}。 */
    private final ConcurrentHashMap<Consumer<Class<?>>, AtomicBoolean> resolvedClassObservers =
            new ConcurrentHashMap<>();

    /** 保存 {@link #getWarnedClasses} 返回的值。 */
    private final Set<String> warnedClasses = new ConcurrentHashSet<>(1);

    /** 由 {@link #setCheckStatus} 更新的状态。 */
    private volatile SerializeCheckStatus checkStatus = null;

    /** 由 {@link #setDefaultCheckStatus} 更新的状态。 */
    private volatile SerializeCheckStatus defaultCheckStatus = AllowClassNotifyListener.DEFAULT_STATUS;

    private volatile Boolean checkSerializable = null;

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code resolvedClassObservers.putIfAbsent(Objects.requireNonNull(observer, "observer"), new AtomicBoolean())}。
     *
     * Registers an optional observer for types accepted by the default serialization class checker.
     * An observer runs on the calling thread and should avoid blocking. The checker supplies
     * type metadata only, once for each successful check.
     */
    public void addResolvedClassObserver(Consumer<Class<?>> observer) {
        resolvedClassObservers.putIfAbsent(Objects.requireNonNull(observer, "observer"), new AtomicBoolean());
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code resolvedClassObservers.remove(observer)}。
     */
    public void removeResolvedClassObserver(Consumer<Class<?>> observer) {
        resolvedClassObservers.remove(observer);
    }

    /**
     * {@code resolvedClassObservers.isEmpty() || type.isPrimitive()} 成立时直接结束处理。
     * 相关处理委托给 {@code type.isPrimitive}。
     *
     * @param type 类型
     */
    void notifyClassResolved(Class<?> type) {
        if (resolvedClassObservers.isEmpty() || type.isPrimitive()) {
            return;
        }
        resolvedClassObservers.forEach((observer, failureLogged) -> {
            try {
                observer.accept(type);
            } catch (RuntimeException | LinkageError failure) {
                if (failureLogged.compareAndSet(false, true)) {
                    logger.warn(COMMON_FAILED_NOTIFY_EVENT, "", "", "Serialization class observer failed", failure);
                }
            }
        });
    }

    /**
     * 其中通知前缀的步骤交给 {@link #notifyPrefix}。
     *
     * @param className 类名
     */
    public void addToAlwaysAllowed(String className) {
        boolean modified = alwaysAllowedPrefix.add(className);

        if (modified) {
            notifyPrefix();
        }
    }

    /**
     * {@code disAllowedPrefix.stream().anyMatch(className::startsWith)} 成立时直接结束处理。
     * 其中通知前缀的步骤交给 {@link #notifyPrefix}。
     *
     * @param className 类名
     */
    public void addToAllowed(String className) {
        if (disAllowedPrefix.stream().anyMatch(className::startsWith)) {
            return;
        }

        boolean modified = allowedPrefix.add(className);

        if (modified) {
            notifyPrefix();
        }
    }

    /**
     * 其中通知前缀的步骤交给 {@link #notifyPrefix}。
     *
     * @param className 类名
     */
    public void addToDisAllowed(String className) {
        boolean modified = disAllowedPrefix.add(className);
        modified = allowedPrefix.removeIf(allow -> allow.startsWith(className)) || modified;

        if (modified) {
            notifyPrefix();
        }

        String lowerCase = className.toLowerCase(Locale.ROOT);
        if (!Objects.equals(lowerCase, className)) {
            addToDisAllowed(lowerCase);
        }
    }

    /**
     * {@code this.checkStatus.level() <= checkStatus.level()} 成立时直接结束处理。
     * 内部调用 {@link #notifyCheckStatus}。
     */
    public void setCheckStatus(SerializeCheckStatus checkStatus) {
        if (this.checkStatus == null) {
            this.checkStatus = checkStatus;
            logger.info("Serialize check level: " + checkStatus.name());
            notifyCheckStatus();
            return;
        }

        // If has been set to WARN, ignore STRICT
        if (this.checkStatus.level() <= checkStatus.level()) {
            return;
        }

        this.checkStatus = checkStatus;
        logger.info("Serialize check level: " + checkStatus.name());
        notifyCheckStatus();
    }

    /**
     * 内部调用 {@link #notifyCheckStatus}。
     */
    public void setDefaultCheckStatus(SerializeCheckStatus checkStatus) {
        this.defaultCheckStatus = checkStatus;
        logger.info("Serialize check default level: " + checkStatus.name());
        notifyCheckStatus();
    }

    /**
     * 内部调用 {@link #notifyCheckSerializable}。
     */
    public void setCheckSerializable(boolean checkSerializable) {
        if (this.checkSerializable == null || (Boolean.TRUE.equals(this.checkSerializable) && !checkSerializable)) {
            this.checkSerializable = checkSerializable;
            logger.info("Serialize check serializable: " + checkSerializable);
            notifyCheckSerializable();
        }
    }

    /**
     * 注册监听器。内部调用 {@link #getAllowedPrefix}。
     *
     * @param listener 监听器
     */
    public void registerListener(AllowClassNotifyListener listener) {
        listeners.add(listener);
        listener.notifyPrefix(getAllowedPrefix(), getDisAllowedPrefix());
        listener.notifyCheckSerializable(isCheckSerializable());
        listener.notifyCheckStatus(getCheckStatus());
    }

    /**
     * 通知前缀。内部调用 {@link #getAllowedPrefix}。
     */
    private void notifyPrefix() {
        for (AllowClassNotifyListener listener : listeners) {
            listener.notifyPrefix(getAllowedPrefix(), getDisAllowedPrefix());
        }
    }

    /**
     * 内部调用 {@link #getCheckStatus}。
     */
    private void notifyCheckStatus() {
        for (AllowClassNotifyListener listener : listeners) {
            listener.notifyCheckStatus(getCheckStatus());
        }
    }

    /**
     * 内部调用 {@link #isCheckSerializable}。
     */
    private void notifyCheckSerializable() {
        for (AllowClassNotifyListener listener : listeners) {
            listener.notifyCheckSerializable(isCheckSerializable());
        }
    }

    /**
     * 返回路径中使用 {@code checkStatus == null ? defaultCheckStatus : checkStatus} 作为结果。
     */
    protected SerializeCheckStatus getCheckStatus() {
        return checkStatus == null ? defaultCheckStatus : checkStatus;
    }

    /**
     * 相关处理委托给 {@code set.addAll}。
     */
    protected Set<String> getAllowedPrefix() {
        Set<String> set = new ConcurrentHashSet<>();
        set.addAll(allowedPrefix);
        set.addAll(alwaysAllowedPrefix);
        return set;
    }

    /**
     * 相关处理委托给 {@code set.addAll}。
     */
    protected Set<String> getDisAllowedPrefix() {
        Set<String> set = new ConcurrentHashSet<>();
        set.addAll(disAllowedPrefix);
        return set;
    }

    /**
     * 检查当前状态。判定条件为 {@code checkSerializable == null || checkSerializable}。
     *
     * @return 条件是否成立
     */
    protected boolean isCheckSerializable() {
        return checkSerializable == null || checkSerializable;
    }

    /**
     * 返回字段 {@code warnedClasses}。
     */
    public Set<String> getWarnedClasses() {
        return warnedClasses;
    }
}
