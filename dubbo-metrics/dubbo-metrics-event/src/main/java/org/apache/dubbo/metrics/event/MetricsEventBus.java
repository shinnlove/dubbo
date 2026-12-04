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
package org.apache.dubbo.metrics.event;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_METRICS_COLLECTOR_EXCEPTION;

/**
 * 运行指标采集中的 {@code MetricsEventBus}。可从 {@code publish} 查看具体处理。
 *
 * Dispatches events to listeners, and provides ways for listeners to register themselves.
 */
public class MetricsEventBus {

    /** 记录 MetricsEventBus 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(MetricsEventBus.class);

    /**
     * {@code event == null || event.getSource() == null} 成立时直接结束处理。
     * 相关处理委托给 {@code event.getSource}。
     *
     * Posts an event to all registered subscribers and only once.
     *
     * @param event event to post.
     */
    public static void publish(MetricsEvent event) {
        if (event == null || event.getSource() == null) {
            return;
        }
        MetricsEventMulticaster dispatcher = event.getMetricsEventMulticaster();
        Optional.ofNullable(dispatcher).ifPresent(d -> {
            tryInvoke(() -> d.publishEvent(event));
        });
    }

    /**
     * 结果取自 {@code post(event, targetSupplier, null)}。
     *
     * Posts an event to all registered subscribers.
     * Full lifecycle post, judging success or failure by whether there is an exception
     * Loop around the event target and return the original processing result
     *
     * @param event          event to post.
     * @param targetSupplier original processing result targetSupplier
     */
    public static <T> T post(MetricsEvent event, Supplier<T> targetSupplier) {
        return post(event, targetSupplier, null);
    }

    /**
     * 内部调用 {@link #tryInvoke}。
     *
     * Full lifecycle post, success and failure conditions can be customized
     *
     * @param event          event to post.
     * @param targetSupplier original processing result supplier
     * @param trFunction     Custom event success criteria, judged according to the returned boolean type
     * @param <T>            Biz result type
     * @return Biz result
     */
    public static <T> T post(MetricsEvent event, Supplier<T> targetSupplier, Function<T, Boolean> trFunction) {
        T result;
        tryInvoke(() -> before(event));
        if (trFunction == null) {
            try {
                result = targetSupplier.get();
            } catch (Throwable e) {
                tryInvoke(() -> error(event));
                throw e;
            }
            tryInvoke(() -> after(event, result));
        } else {
            // Custom failure status
            result = targetSupplier.get();
            if (trFunction.apply(result)) {
                tryInvoke(() -> after(event, result));
            } else {
                tryInvoke(() -> error(event));
            }
        }
        return result;
    }

    /**
     * {@code runnable}为空时直接结束处理。相关处理委托给 {@code runnable.run}。
     */
    public static void tryInvoke(Runnable runnable) {
        if (runnable == null) {
            return;
        }
        try {
            runnable.run();
        } catch (Throwable e) {
            logger.warn(COMMON_METRICS_COLLECTOR_EXCEPTION, "", "", "invoke metric event error" + e.getMessage());
        }
    }

    /**
     * 分派器为空时直接结束处理。内部调用 {@link #validate}。
     *
     * Applicable to the scene where execution and return are separated,
     * eventSaveRunner saves the event, so that the calculation rt is introverted
     *
     * @param event 事件
     */
    public static void before(MetricsEvent event) {
        MetricsEventMulticaster dispatcher = validate(event);

        if (dispatcher == null) return;
        tryInvoke(() -> dispatcher.publishEvent(event));
    }

    /**
     * 分派器为空时直接结束处理。内部调用 {@link #validate}。
     *
     * @param event 事件
     * @param result 结果
     */
    public static void after(MetricsEvent event, Object result) {
        MetricsEventMulticaster dispatcher = validate(event);
        if (dispatcher == null) return;
        tryInvoke(() -> {
            event.customAfterPost(result);
            if (event instanceof TimeCounterEvent) {
                dispatcher.publishFinishEvent((TimeCounterEvent) event);
            }
        });
    }

    /**
     * 分派器为空时直接结束处理。内部调用 {@link #validate}。
     *
     * @param event 事件
     */
    public static void error(MetricsEvent event) {
        MetricsEventMulticaster dispatcher = validate(event);
        if (dispatcher == null) return;
        tryInvoke(() -> {
            if (event instanceof TimeCounterEvent) {
                dispatcher.publishErrorEvent((TimeCounterEvent) event);
            }
        });
    }

    /**
     * 分派器为空时返回 {@code null}。相关处理委托给 {@code event.getMetricsEventMulticaster}。
     *
     * @param event 事件
     */
    private static MetricsEventMulticaster validate(MetricsEvent event) {
        MetricsEventMulticaster dispatcher = event.getMetricsEventMulticaster();
        if (dispatcher == null) {
            return null;
        }
        if (!(event instanceof TimeCounterEvent)) {
            return null;
        }
        return dispatcher;
    }
}
