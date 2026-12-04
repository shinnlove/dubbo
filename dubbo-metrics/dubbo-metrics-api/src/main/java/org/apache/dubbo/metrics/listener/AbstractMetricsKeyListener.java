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
package org.apache.dubbo.metrics.listener;

import org.apache.dubbo.metrics.event.MetricsEvent;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.metrics.event.TimeCounterEvent;
import org.apache.dubbo.metrics.model.key.MetricsKey;

import java.util.function.Consumer;

/**
 * 运行指标采集中的监听器。
 * 承接 {@link org.apache.dubbo.metrics.listener.AbstractMetricsListener} 的约定。
 *
 * According to the event template of {@link MetricsEventBus},
 * build a consistent static method for general and custom monitoring consume methods
 *
 */
public abstract class AbstractMetricsKeyListener extends AbstractMetricsListener<TimeCounterEvent>
        implements MetricsLifeListener<TimeCounterEvent> {

    /** 指标键。 */
    private final MetricsKey metricsKey;

    /**
     * 构造时保存指标键。
     *
     * @param metricsKey 指标键
     */
    public AbstractMetricsKeyListener(MetricsKey metricsKey) {
        this.metricsKey = metricsKey;
    }

    /**
     * 判断支持工具条件是否成立。
     * 判定条件为 {@code super.isSupport(event) && event.isAssignableFrom(metricsKey)}。
     *
     * The MetricsKey type determines whether events are supported
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.AbstractMetricsListener#isSupport
     */
    @Override
    public boolean isSupport(MetricsEvent event) {
        return super.isSupport(event) && event.isAssignableFrom(metricsKey);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#onEvent
     */
    @Override
    public void onEvent(TimeCounterEvent event) {}

    /**
     * 新建并返回 {@code AbstractMetricsKeyListener}。处理事件。
     *
     * @param metricsKey 指标键
     */
    public static AbstractMetricsKeyListener onEvent(MetricsKey metricsKey, Consumer<TimeCounterEvent> postFunc) {

        return new AbstractMetricsKeyListener(metricsKey) {
            @Override
            public void onEvent(TimeCounterEvent event) {
                postFunc.accept(event);
            }
        };
    }

    /**
     * 构造 {@code AbstractMetricsKeyListener} 并返回给调用方。
     *
     * @param metricsKey 指标键
     */
    public static AbstractMetricsKeyListener onFinish(MetricsKey metricsKey, Consumer<TimeCounterEvent> finishFunc) {

        return new AbstractMetricsKeyListener(metricsKey) {
            @Override
            public void onEventFinish(TimeCounterEvent event) {
                finishFunc.accept(event);
            }
        };
    }

    /**
     * 处理错误。
     *
     * @param metricsKey 指标键
     */
    public static AbstractMetricsKeyListener onError(MetricsKey metricsKey, Consumer<TimeCounterEvent> errorFunc) {

        return new AbstractMetricsKeyListener(metricsKey) {
            @Override
            public void onEventError(TimeCounterEvent event) {
                errorFunc.accept(event);
            }
        };
    }
}
