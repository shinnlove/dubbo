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

import org.apache.dubbo.common.logger.LoggerAdapter;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * QoS 管理命令中的 {@code ReflectiveLoggerLevelAccess}。可从 {@code resolve} 查看具体处理。
 *
 * Only used by an explicit QoS operation. No backend class literals, static probing, provider
 * discovery, configuration reload, or new logging dependencies. All access failures are handled
 * by the control-plane manager, including linkage errors from incompatible application libraries.
 */
final class ReflectiveLoggerLevelAccess {
    private ReflectiveLoggerLevelAccess() {}

    /**
     * 内部调用 {@link #currentAdapter}。
     *
     * @param name 名称
     */
    static LoggerLevelAccess resolve(String name) throws Exception {
        LoggerAdapter adapter = currentAdapter();
        String type = adapter.getClass().getName();
        if (!type.equals("org.apache.dubbo.common.logger.slf4j.Slf4jLoggerAdapter")
                && !type.equals("org.apache.dubbo.common.logger.log4j2.Log4j2LoggerAdapter")) {
            throw new UnsupportedOperationException("Unsupported Dubbo logger adapter: " + type);
        }
        Object logger = nativeLogger(adapter, name);
        return forLogger(logger, () -> currentAdapter() == adapter && nativeLogger(adapter, name) == logger);
    }

    /**
     * 内部调用 {@link #field}。
     */
    private static LoggerAdapter currentAdapter() throws Exception {
        return (LoggerAdapter) field(LoggerFactory.class, "loggerAdapter").get(null);
    }

    /**
     * 内部调用 {@link #field}。
     *
     * @param adapter 适配器
     * @param name 名称
     */
    private static Object nativeLogger(LoggerAdapter adapter, String name) throws Exception {
        Object wrapper = adapter.getLogger(name);
        Object logger = field(wrapper.getClass(), "logger").get(wrapper);
        if (logger.getClass().getName().equals("org.apache.logging.slf4j.Log4jLogger")) {
            logger = field(logger.getClass(), "logger").get(logger);
        }
        return logger;
    }

    /**
     * 其中判断类型条件是否成立的步骤交给 {@link #isType}。
     *
     * @param logger 日志记录器
     * @param current 当前
     */
    static LoggerLevelAccess forLogger(Object logger, Current current) throws Exception {
        if (logger.getClass().getName().equals("ch.qos.logback.classic.Logger")) {
            return new LogbackAccess(logger, current);
        }
        if (isType(logger.getClass(), "org.apache.logging.log4j.core.Logger")) {
            return new Log4j2Access(logger, current);
        }
        throw new UnsupportedOperationException(
                "Unsupported active logger: " + logger.getClass().getName());
    }

    /**
     * 判断类型条件是否成立。相关处理委托给 {@code candidate.getSuperclass}。
     *
     * @param type 类型
     * @param name 名称
     * @return 条件是否成立
     */
    private static boolean isType(Class<?> type, String name) {
        for (Class<?> candidate = type; candidate != null; candidate = candidate.getSuperclass()) {
            if (candidate.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 相关处理委托给 {@code field.setAccessible}。
     *
     * @param type 类型
     * @param name 名称
     */
    private static Field field(Class<?> type, String name) throws Exception {
        for (Class<?> candidate = type; candidate != null; candidate = candidate.getSuperclass()) {
            try {
                Field field = candidate.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
                // A tested superclass may own the field.
            }
        }
        throw new NoSuchFieldException(type.getName() + "." + name);
    }

    /**
     * 返回路径中使用 {@code value == null ? "INHERITED" : value.toString()} 作为结果。
     *
     * @param value 值
     */
    private static String level(Object value) {
        return value == null ? "INHERITED" : value.toString();
    }

    /**
     * {@code !condition} 成立时抛出 {@code IllegalStateException}。
     */
    private static void check(boolean condition) {
        if (!condition) {
            throw new IllegalStateException("Logger adapter, context or configuration changed");
        }
    }

    /**
     * QoS 管理命令的接口。调用方可通过 {@code check} 使用这一契约。
     */
    interface Current {
        /**
         * 实现 {@code check} 时返回 {@code boolean} 类型的结果。
         *
         * @return 条件是否成立
         */
        boolean check() throws Exception;
    }

    /**
     * QoS 管理命令中的 {@code LogbackAccess}。
     * 承接 {@link org.apache.dubbo.qos.logging.LoggerLevelAccess} 的约定。
     */
    private static final class LogbackAccess implements LoggerLevelAccess {
        /** 日志记录器。 */
        private final Object logger;

        /** 上下文。 */
        private final Object context;

        /** 当前。 */
        private final Current current;

        /** 由 构造函数 查询的字段。 */
        private final Field resets;

        /** 在 {@link #isCurrent} 中通过 {@code equals} 访问的 {@code Object}。 */
        private final Object generation;

        /** 由 构造函数 执行调用的方法。 */
        private final Method getLevel;

        /** 由 {@link #effectiveLevel} 执行调用的方法。 */
        private final Method effective;

        /** 集合级别。 */
        private final Method setLevel;

        /** 级别类。 */
        private final Class<?> levelClass;

        /** 原始。 */
        private final Object original;

        /**
         * 构造时保存日志记录器、当前。
         *
         * @param logger 日志记录器
         * @param current 当前
         */
        LogbackAccess(Object logger, Current current) throws Exception {
            this.logger = logger;
            this.current = current;
            context = logger.getClass().getMethod("getLoggerContext").invoke(logger);
            // resetCount exists in the supported Logback families. If unavailable, decline
            // the operation before changing anything rather than guessing after a reload.
            resets = field(context.getClass(), "resetCount");
            generation = resets.get(context);
            levelClass = Class.forName(
                    "ch.qos.logback.classic.Level", false, logger.getClass().getClassLoader());
            getLevel = logger.getClass().getMethod("getLevel");
            effective = logger.getClass().getMethod("getEffectiveLevel");
            setLevel = logger.getClass().getMethod("setLevel", levelClass);
            original = getLevel.invoke(logger);
        }

        /**
         * 该实现固定返回 {@code "LOGBACK"}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#backend
         */
        @Override
        public String backend() {
            return "LOGBACK";
        }

        /**
         * 结果取自 {@code level(original)}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#originalConfiguredLevel
         */
        @Override
        public String originalConfiguredLevel() {
            return level(original);
        }

        /**
         * 结果取自 {@code level(getLevel.invoke(logger))}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#configuredLevel
         */
        @Override
        public String configuredLevel() throws Exception {
            return level(getLevel.invoke(logger));
        }

        /**
         * 结果取自 {@code level(effective.invoke(logger))}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#effectiveLevel
         */
        @Override
        public String effectiveLevel() throws Exception {
            return level(effective.invoke(logger));
        }

        /**
         * 判断当前条件是否成立。
         * 判定条件为 {@code current.check() && generation.equals(resets.get(context))}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#isCurrent
         */
        @Override
        public boolean isCurrent() throws Exception {
            return current.check() && generation.equals(resets.get(context));
        }

        /**
         * 设置级别。其中判断当前条件是否成立的步骤交给 {@link #isCurrent}。
         *
         * @param level 级别
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#setLevel
         */
        @Override
        public void setLevel(String level) throws Exception {
            check(isCurrent());
            Object value = level.equals("INHERITED")
                    ? null
                    : levelClass.getField(level).get(null);
            setLevel.invoke(logger, value);
        }

        /**
         * 其中判断当前条件是否成立的步骤交给 {@link #isCurrent}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#restore
         */
        @Override
        public void restore() throws Exception {
            check(isCurrent());
            setLevel.invoke(logger, original);
        }
    }

    /**
     * QoS 管理命令中的 {@code Log4j2Access}。
     * 承接 {@link org.apache.dubbo.qos.logging.LoggerLevelAccess} 的约定。
     */
    private static final class Log4j2Access implements LoggerLevelAccess {
        /** 日志记录器。 */
        private final Object logger;

        /** 上下文。 */
        private final Object context;

        /** 配置。 */
        private final Object configuration;

        /** 当前。 */
        private final Current current;

        /** 名称。 */
        private final String name;

        /** 由 构造函数 执行调用的方法。 */
        private final Method getConfiguration;

        /** 由 {@link #exactConfig} 执行调用的方法。 */
        private final Method getLoggers;

        /** 由 {@link #effectiveLevel} 执行调用的方法。 */
        private final Method effective;

        /** 由 {@link #setLevel} 执行调用的方法。 */
        private final Method update;

        /** 集合级别。 */
        private final Method setLevel;

        /** 由 {@link #explicit} 执行调用的方法。 */
        private final Method explicitLevel;

        /** 由 {@link #explicit} 查询的字段。 */
        private final Field explicitLevelFallback;

        /** 由 {@link #setLevel} 执行调用的方法。 */
        private final Method add;

        /** 由 {@link #restore} 执行调用的方法。 */
        private final Method remove;

        /** 在 {@link #setLevel} 中通过 {@code newInstance} 访问的 {@code Constructor}。 */
        private final Constructor<?> constructor;

        /** 级别类。 */
        private final Class<?> levelClass;

        /** 原始配置。 */
        private final Object originalConfig;

        /** 原始级别。 */
        private final Object originalLevel;

        private Object ownedConfig;

        /**
         * 构造时保存日志记录器、当前。
         *
         * @param logger 日志记录器
         * @param current 当前
         */
        Log4j2Access(Object logger, Current current) throws Exception {
            this.logger = logger;
            this.current = current;
            name = (String) logger.getClass().getMethod("getName").invoke(logger);
            context = logger.getClass().getMethod("getContext").invoke(logger);
            getConfiguration = context.getClass().getMethod("getConfiguration");
            configuration = getConfiguration.invoke(context);
            getLoggers = configuration.getClass().getMethod("getLoggers");
            effective = logger.getClass().getMethod("getLevel");
            update = context.getClass().getMethod("updateLoggers");
            ClassLoader loader = logger.getClass().getClassLoader();
            levelClass = Class.forName("org.apache.logging.log4j.Level", false, loader);
            Class<?> configClass = Class.forName("org.apache.logging.log4j.core.config.LoggerConfig", false, loader);
            constructor = configClass.getConstructor(String.class, levelClass, boolean.class);
            add = configuration.getClass().getMethod("addLogger", String.class, configClass);
            remove = configuration.getClass().getMethod("removeLogger", String.class);
            setLevel = configClass.getMethod("setLevel", levelClass);
            Method getter = null;
            Field fallback = null;
            try {
                getter = configClass.getMethod("getExplicitLevel");
            } catch (NoSuchMethodException ignored) {
                fallback = field(configClass, "level");
            }
            explicitLevel = getter;
            explicitLevelFallback = fallback;
            originalConfig = exactConfig();
            originalLevel = originalConfig == null ? null : explicit(originalConfig);
            ownedConfig = originalConfig;
        }

        /**
         * 通过 {@code getLoggers} 委托执行调用。
         */
        private Object exactConfig() throws Exception {
            return ((Map<?, ?>) getLoggers.invoke(configuration)).get(name);
        }

        /**
         * 通过 {@code explicitLevel} 委托执行调用。
         *
         * @param config 配置
         */
        private Object explicit(Object config) throws Exception {
            return explicitLevel != null ? explicitLevel.invoke(config) : explicitLevelFallback.get(config);
        }

        /**
         * 该实现固定返回 {@code "LOG4J2"}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#backend
         */
        @Override
        public String backend() {
            return "LOG4J2";
        }

        /**
         * 结果取自 {@code level(originalLevel)}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#originalConfiguredLevel
         */
        @Override
        public String originalConfiguredLevel() {
            return level(originalLevel);
        }

        /**
         * 内部调用 {@link #exactConfig}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#configuredLevel
         */
        @Override
        public String configuredLevel() throws Exception {
            Object config = exactConfig();
            return level(config == null ? null : explicit(config));
        }

        /**
         * 结果取自 {@code level(effective.invoke(logger))}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#effectiveLevel
         */
        @Override
        public String effectiveLevel() throws Exception {
            return level(effective.invoke(logger));
        }

        /**
         * 判断当前条件是否成立。内部调用 {@link #exactConfig}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#isCurrent
         */
        @Override
        public boolean isCurrent() throws Exception {
            return current.check() && getConfiguration.invoke(context) == configuration && exactConfig() == ownedConfig;
        }

        /**
         * 设置级别。其中判断当前条件是否成立的步骤交给 {@link #isCurrent}。
         *
         * @param level 级别
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#setLevel
         */
        @Override
        public void setLevel(String level) throws Exception {
            check(isCurrent());
            Object value = level.equals("INHERITED")
                    ? null
                    : levelClass.getField(level).get(null);
            if (ownedConfig == null) {
                // Publish ownership before addLogger: rollback can identify a partially added config.
                ownedConfig = constructor.newInstance(name, value, true);
                add.invoke(configuration, name, ownedConfig);
            } else {
                setLevel.invoke(ownedConfig, value);
            }
            update.invoke(context);
        }

        /**
         * 内部调用 {@link #exactConfig}。
         *
         * @see org.apache.dubbo.qos.logging.LoggerLevelAccess#restore
         */
        @Override
        public void restore() throws Exception {
            check(current.check() && getConfiguration.invoke(context) == configuration);
            Object actual = exactConfig();
            if (originalConfig == null) {
                check(actual == null || actual == ownedConfig);
                if (actual != null) {
                    remove.invoke(configuration, name);
                }
                ownedConfig = null;
            } else {
                check(actual == originalConfig);
                setLevel.invoke(originalConfig, originalLevel);
            }
            update.invoke(context);
        }
    }
}
