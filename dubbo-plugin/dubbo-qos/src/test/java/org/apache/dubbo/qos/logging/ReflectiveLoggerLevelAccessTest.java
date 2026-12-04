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

import java.lang.reflect.Proxy;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.qos.logging.ReflectiveLoggerLevelAccess} 的测试。
 * 可从 {@code log4j2ExplicitConfigWithInheritedLevelAndOtherPropertiesSurvivesRestoration} 查看测试输入和断言。
 *
 * Real backends in isolated loaders: Maven test properties select versions without touching
 * production dependency scopes. Appender assertions prove real output, not adapter-field updates.
 */
class ReflectiveLoggerLevelAccessTest {
    private static final String PARENT = "org.apache.dubbo.logleveltest";
    private static final String CHILD = PARENT + ".Client";

    /**
     * 本用例执行 {@code backend.configs}。
     * 同时涉及 {@code ReflectiveLoggerLevelAccess.forLogger}。
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void realDebugOutputAndInheritedRestoration(boolean logback) throws Exception {
        try (Backend backend = new Backend(logback)) {
            LoggerLevelAccess access = ReflectiveLoggerLevelAccess.forLogger(backend.child, () -> true);
            assertEquals("INHERITED", access.configuredLevel());
            backend.debug("before");
            assertEquals(0, backend.messages().size());
            Object rootLevel = backend.rootLevel();
            access.setLevel("DEBUG");
            backend.debug("during");
            assertEquals(1, backend.messages().size());
            assertEquals("DEBUG", access.effectiveLevel());
            assertEquals(rootLevel, backend.rootLevel());
            backend.parentLevel("WARN");
            access.restore();
            assertEquals("INHERITED", access.configuredLevel());
            assertEquals("WARN", access.effectiveLevel());
            backend.debug("after");
            assertEquals(1, backend.messages().size());
            if (!logback) {
                assertFalse(backend.configs().containsKey(CHILD), "temporary LoggerConfig must be removed");
            }
        }
    }

    /**
     * 本用例执行 {@code access.effectiveLevel}。同时涉及 {@code backend.level}。
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void explicitLevelIsRestored(boolean logback) throws Exception {
        try (Backend backend = new Backend(logback)) {
            if (logback) {
                backend.child
                        .getClass()
                        .getMethod("setLevel", backend.levelClass)
                        .invoke(backend.child, backend.level("ERROR"));
            } else {
                backend.addConfig(CHILD, backend.level("ERROR"));
            }
            LoggerLevelAccess access = ReflectiveLoggerLevelAccess.forLogger(backend.child, () -> true);
            access.setLevel("DEBUG");
            access.restore();
            assertEquals("ERROR", access.configuredLevel());
            assertEquals("ERROR", access.effectiveLevel());
        }
    }

    /**
     * 本用例执行 {@code access.configuredLevel}。同时涉及 {@code backend.addConfig}。
     */
    @Test
    void log4j2ExplicitConfigWithInheritedLevelAndOtherPropertiesSurvivesRestoration() throws Exception {
        try (Backend backend = new Backend(false)) {
            Object original = backend.addConfig(CHILD, null);
            LoggerLevelAccess access = ReflectiveLoggerLevelAccess.forLogger(backend.child, () -> true);
            access.setLevel("DEBUG");
            access.restore();
            assertSame(original, backend.configs().get(CHILD));
            assertEquals("INHERITED", access.configuredLevel());
        }
    }

    /**
     * 本用例执行 {@code afterReload.configuredLevel}。同时涉及 {@code manager.execute}。
     */
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void reloadAtTheSameLevelIsDetectedAndNeverOverwritten(boolean logback) throws Exception {
        try (Backend backend = new Backend(logback)) {
            AtomicLong now = new AtomicLong();
            LoggerLevelManager manager = new LoggerLevelManager(
                    name -> ReflectiveLoggerLevelAccess.forLogger(backend.child, () -> true),
                    now::get,
                    () -> mock(ScheduledExecutorService.class),
                    2);
            assertEquals("OK", manager.execute("set", CHILD, "DEBUG", 1).get("status"));
            backend.reload();
            LoggerLevelAccess afterReload = ReflectiveLoggerLevelAccess.forLogger(backend.child, () -> true);
            afterReload.setLevel("DEBUG");
            now.set(TimeUnit.SECONDS.toNanos(2));
            manager.expireDue();
            assertEquals("DEBUG", afterReload.configuredLevel());
            assertTrue(manager.execute("status", null, null, 0).toString().contains("CONFLICT"));
        }
    }

    /**
     * 验证该场景会抛出 {@code UnsupportedOperationException.class} 对应的异常。
     */
    @Test
    void unknownBackendFailsWithoutMutation() {
        assertThrows(
                UnsupportedOperationException.class,
                () -> ReflectiveLoggerLevelAccess.forLogger(new Object(), () -> true));
    }

    /**
     * 相关处理委托给 {@code ReflectiveLoggerLevelAccessTest.class.getClassLoader}。
     *
     * @param resource 资源
     * @return 本次操作得到的 URL
     */
    private static URL jar(String resource) throws Exception {
        URL url = ReflectiveLoggerLevelAccessTest.class.getClassLoader().getResource(resource);
        assertNotNull(url, resource);
        return ((JarURLConnection) url.openConnection()).getJarFileURL();
    }

    /**
     * 测试使用的 {@code Backend}，以 {@code AutoCloseable} 作为协作契约。
     */
    private static final class Backend implements AutoCloseable {
        final boolean logback;

        /** 测试使用的加载器。 */
        final URLClassLoader loader;

        /** 测试使用的级别类。 */
        final Class<?> levelClass;

        /** 测试使用的上下文。 */
        final Object context;

        /** 测试使用的子级。 */
        final Object child;

        /** 测试使用的父级。 */
        final Object parent;

        /** 测试使用的根节点。 */
        final Object root;

        /** 测试使用的配置。 */
        Object config;

        Object appender;
        final List<Object> captured = new ArrayList<>();

        /**
         * 构造时保存{@code logback}。
         */
        Backend(boolean logback) throws Exception {
            this.logback = logback;
            URL[] urls = logback
                    ? new URL[] {
                        jar("org/slf4j/Logger.class"),
                        jar("ch/qos/logback/classic/Logger.class"),
                        jar("ch/qos/logback/core/Context.class")
                    }
                    : new URL[] {
                        jar("org/apache/logging/log4j/Logger.class"), jar("org/apache/logging/log4j/core/Logger.class")
                    };
            loader = new URLClassLoader(urls, ClassLoader.getSystemClassLoader().getParent());
            if (logback) {
                levelClass = loader.loadClass("ch.qos.logback.classic.Level");
                context = loader.loadClass("ch.qos.logback.classic.LoggerContext")
                        .getConstructor()
                        .newInstance();
                parent = logger(PARENT);
                child = logger(CHILD);
                root = logger("ROOT");
                appender = loader.loadClass("ch.qos.logback.core.read.ListAppender")
                        .getConstructor()
                        .newInstance();
                appender.getClass()
                        .getMethod("setContext", loader.loadClass("ch.qos.logback.core.Context"))
                        .invoke(appender, context);
                appender.getClass().getMethod("start").invoke(appender);
                parent.getClass()
                        .getMethod("addAppender", loader.loadClass("ch.qos.logback.core.Appender"))
                        .invoke(parent, appender);
                parent.getClass().getMethod("setAdditive", boolean.class).invoke(parent, false);
            } else {
                levelClass = loader.loadClass("org.apache.logging.log4j.Level");
                context = loader.loadClass("org.apache.logging.log4j.core.LoggerContext")
                        .getConstructor(String.class)
                        .newInstance("isolated-loglevel-test");
                config = context.getClass().getMethod("getConfiguration").invoke(context);
                root = config.getClass().getMethod("getRootLogger").invoke(config);
                parent = addConfig(PARENT, level("INFO"));
                child = logger(CHILD);
                Class<?> appenderClass = loader.loadClass("org.apache.logging.log4j.core.Appender");
                appender = Proxy.newProxyInstance(loader, new Class<?>[] {appenderClass}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "append":
                            captured.add(args[0]);
                            return null;
                        case "getName":
                            return "capture";
                        case "isStarted":
                        case "ignoreExceptions":
                            return true;
                        case "isStopped":
                            return false;
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        case "toString":
                            return "capture";
                        default:
                            return null;
                    }
                });
                parent.getClass()
                        .getMethod(
                                "addAppender",
                                appenderClass,
                                levelClass,
                                loader.loadClass("org.apache.logging.log4j.core.Filter"))
                        .invoke(parent, appender, null, null);
                parent.getClass().getMethod("setAdditive", boolean.class).invoke(parent, false);
            }
            parentLevel("INFO");
        }

        /**
         * 结果取自 {@code levelClass.getField(name).get(null)}。
         *
         * @param name 名称
         */
        Object level(String name) throws Exception {
            return levelClass.getField(name).get(null);
        }

        /**
         * 结果取自 {@code context.getClass().getMethod("getLogger", String.class).invoke(context, name)}。
         *
         * @param name 名称
         */
        Object logger(String name) throws Exception {
            return context.getClass().getMethod("getLogger", String.class).invoke(context, name);
        }

        /**
         * 内部调用 {@link #level}。
         *
         * @param name 名称
         */
        void parentLevel(String name) throws Exception {
            parent.getClass().getMethod("setLevel", levelClass).invoke(parent, level(name));
            if (!logback) {
                context.getClass().getMethod("updateLoggers").invoke(context);
            }
        }

        /**
         * 结果取自 {@code root.getClass().getMethod("getLevel").invoke(root)}。
         */
        Object rootLevel() throws Exception {
            return root.getClass().getMethod("getLevel").invoke(root);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code child.getClass().getMethod("debug", String.class).invoke(child, message)}。
         *
         * @param message 消息
         */
        void debug(String message) throws Exception {
            child.getClass().getMethod("debug", String.class).invoke(child, message);
        }

        List<?> messages() throws Exception {
            return logback ? (List<?>) appender.getClass().getField("list").get(appender) : captured;
        }

        /**
         * 返回路径中使用 {@code (Map<?, ?>) config.getClass().getMethod("getLoggers").invoke(config)} 作为结果。
         */
        Map<?, ?> configs() throws Exception {
            return (Map<?, ?>) config.getClass().getMethod("getLoggers").invoke(config);
        }

        /**
         * 添加配置。相关处理委托给 {@code loader.loadClass}。
         *
         * @param name 名称
         * @param level 级别
         */
        Object addConfig(String name, Object level) throws Exception {
            Class<?> type = loader.loadClass("org.apache.logging.log4j.core.config.LoggerConfig");
            Object entry =
                    type.getConstructor(String.class, levelClass, boolean.class).newInstance(name, level, true);
            config.getClass().getMethod("addLogger", String.class, type).invoke(config, name, entry);
            context.getClass().getMethod("updateLoggers").invoke(context);
            return entry;
        }

        /**
         * 相关处理委托给 {@code loader.loadClass}。
         */
        void reload() throws Exception {
            if (logback) {
                context.getClass().getMethod("reset").invoke(context);
            } else {
                Object next = loader.loadClass("org.apache.logging.log4j.core.config.DefaultConfiguration")
                        .getConstructor()
                        .newInstance();
                context.getClass()
                        .getMethod(
                                "setConfiguration",
                                loader.loadClass("org.apache.logging.log4j.core.config.Configuration"))
                        .invoke(context, next);
                config = next;
            }
        }

        /**
         * 执行期间关闭 {@code loader}。
         */
        @Override
        public void close() throws Exception {
            context.getClass().getMethod("stop").invoke(context);
            loader.close();
        }
    }
}
