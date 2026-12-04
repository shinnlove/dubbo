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
package org.apache.dubbo.spring.boot.context.event;

import org.apache.dubbo.common.lang.ShutdownHookCallbacks;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationFailedEvent;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.SmartApplicationListener;
import org.springframework.util.ClassUtils;

import static java.util.concurrent.Executors.newSingleThreadExecutor;
import static org.springframework.util.ObjectUtils.containsElement;

/**
 * Spring Boot 集成中的监听器。承接 {@code SmartApplicationListener} 的约定。
 *
 * Awaiting Non-Web Spring Boot {@link ApplicationListener}
 *
 * @since 2.7.0
 */
public class AwaitingNonWebApplicationListener implements SmartApplicationListener {

    private static final String[] WEB_APPLICATION_CONTEXT_CLASSES = new String[] {
        "org.springframework.web.context.WebApplicationContext",
        "org.springframework.boot.web.reactive.context.ReactiveWebApplicationContext"
    };

    /** 记录 AwaitingNonWebApplicationListener 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(AwaitingNonWebApplicationListener.class);

    private static final Class<? extends ApplicationEvent>[] SUPPORTED_APPLICATION_EVENTS =
            of(ApplicationReadyEvent.class, ContextClosedEvent.class);

    /** 保存 {@link #getAwaited} 返回的值。 */
    private final AtomicBoolean awaited = new AtomicBoolean(false);

    private static final Integer UNDEFINED_ID = Integer.valueOf(-1);

    /**
     * 应用上下文标识。
     *
     * Target the application id
     */
    private final AtomicInteger applicationContextId = new AtomicInteger(UNDEFINED_ID);

    /** 锁。 */
    private final Lock lock = new ReentrantLock();

    private final Condition condition = lock.newCondition();

    /** 线程池。 */
    private final ExecutorService executorService = newSingleThreadExecutor();

    /**
     * 返回路径中使用 {@code values} 作为结果。
     *
     * @param values 多个值
     */
    private static <T> T[] of(T... values) {
        return values;
    }

    /**
     * 返回字段 {@code awaited}。
     */
    AtomicBoolean getAwaited() {
        return awaited;
    }

    /**
     * 判断是否支持事件类型。
     * 判定条件为 {@code containsElement(SUPPORTED_APPLICATION_EVENTS, eventType)}。
     *
     * @param eventType 事件类型
     * @return 条件是否成立
     */
    @Override
    public boolean supportsEventType(Class<? extends ApplicationEvent> eventType) {
        return containsElement(SUPPORTED_APPLICATION_EVENTS, eventType);
    }

    /**
     * 判断是否支持源类型。该实现固定返回 {@code true}。
     *
     * @param sourceType 源类型
     * @return 条件是否成立
     */
    @Override
    public boolean supportsSourceType(Class<?> sourceType) {
        return true;
    }

    /**
     * 处理应用事件。内部调用 {@link #onApplicationReadyEvent}。
     *
     * @param event 事件
     */
    @Override
    public void onApplicationEvent(ApplicationEvent event) {
        if (event instanceof ApplicationReadyEvent) {
            onApplicationReadyEvent((ApplicationReadyEvent) event);
        }

        if (event instanceof ApplicationFailedEvent) {
            awaitAndRelease(((ApplicationFailedEvent) event).getApplicationContext());
        }
    }

    /**
     * 读取顺序。
     *
     * @return 顺序
     */
    @Override
    public int getOrder() {
        return LOWEST_PRECEDENCE;
    }

    /**
     * 其中判断根节点应用上下文条件是否成立的步骤交给 {@link #isRootApplicationContext}。
     *
     * @param event 事件
     */
    protected void onApplicationReadyEvent(ApplicationReadyEvent event) {

        final ConfigurableApplicationContext applicationContext = event.getApplicationContext();

        if (!isRootApplicationContext(applicationContext) || isWebApplication(applicationContext)) {
            return;
        }

        if (applicationContextId.compareAndSet(UNDEFINED_ID, applicationContext.hashCode())) {
            awaitAndRelease(event.getApplicationContext());
        }
    }

    /**
     * 内部调用 {@link #await}。
     *
     * @param applicationContext Spring应用上下文
     */
    private void awaitAndRelease(ConfigurableApplicationContext applicationContext) {
        await();
        releaseOnExit(applicationContext);
    }

    /**
     * 应用作用域模型为空时直接结束处理。相关处理委托给 {@code shutdownHookCallbacks.addCallback}。
     *
     * @param applicationContext
     * @since 2.7.8
     */
    private void releaseOnExit(ConfigurableApplicationContext applicationContext) {
        ApplicationModel applicationModel = DubboBeanUtils.getApplicationModel(applicationContext);
        if (applicationModel == null) {
            return;
        }
        ShutdownHookCallbacks shutdownHookCallbacks =
                applicationModel.getBeanFactory().getBean(ShutdownHookCallbacks.class);
        if (shutdownHookCallbacks != null) {
            shutdownHookCallbacks.addCallback(this::release);
        }
    }

    /**
     * 判断根节点应用上下文条件是否成立。判定条件为 {@code applicationContext.getParent() == null}。
     *
     * @param applicationContext Spring应用上下文
     * @return 条件是否成立
     */
    private boolean isRootApplicationContext(ApplicationContext applicationContext) {
        return applicationContext.getParent() == null;
    }

    /**
     * 内部调用 {@link #isAssignable}。
     *
     * @param applicationContext Spring应用上下文
     * @return 条件是否成立
     */
    private boolean isWebApplication(ApplicationContext applicationContext) {
        boolean webApplication = false;
        for (String contextClass : WEB_APPLICATION_CONTEXT_CLASSES) {
            if (isAssignable(contextClass, applicationContext.getClass(), applicationContext.getClassLoader())) {
                webApplication = true;
                break;
            }
        }
        return webApplication;
    }

    /**
     * 相关处理委托给 {@code ClassUtils.resolveClassName}。
     *
     * @param target 目标
     * @param type 类型
     * @param classLoader 类加载器
     * @return 条件是否成立
     */
    private static boolean isAssignable(String target, Class<?> type, ClassLoader classLoader) {
        try {
            return ClassUtils.resolveClassName(target, classLoader).isAssignableFrom(type);
        } catch (Throwable ex) {
            return false;
        }
    }

    /**
     * {@code awaited.get()} 成立时直接结束处理。相关处理委托给 {@code executorService.execute}。
     */
    protected void await() {

        // has been waited, return immediately
        if (awaited.get()) {
            return;
        }

        if (!executorService.isShutdown()) {
            executorService.execute(() -> executeMutually(() -> {
                while (!awaited.get()) {
                    if (logger.isInfoEnabled()) {
                        logger.info(" [Dubbo] Current Spring Boot Application is await...");
                    }
                    try {
                        condition.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }));
        }
    }

    /**
     * 内部调用 {@link #executeMutually}。
     */
    protected void release() {
        executeMutually(() -> {
            while (awaited.compareAndSet(false, true)) {
                if (logger.isInfoEnabled()) {
                    logger.info(" [Dubbo] Current Spring Boot Application is about to shutdown...");
                }
                condition.signalAll();
                // @since 2.7.8 method shutdown() is combined into the method release()
                shutdown();
            }
        });
    }

    /**
     * 相关处理委托给 {@code executorService.isShutdown}。
     */
    private void shutdown() {
        if (!executorService.isShutdown()) {
            // Shutdown executorService
            executorService.shutdown();
        }
    }

    /**
     * 相关处理委托给 {@code lock.lock}。
     */
    private void executeMutually(Runnable runnable) {
        try {
            lock.lock();
            runnable.run();
        } finally {
            lock.unlock();
        }
    }
}
