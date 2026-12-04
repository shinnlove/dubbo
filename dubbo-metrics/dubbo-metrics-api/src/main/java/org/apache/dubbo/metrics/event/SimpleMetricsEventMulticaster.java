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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metrics.listener.MetricsLifeListener;
import org.apache.dubbo.metrics.listener.MetricsListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * 运行指标采集中的 {@code SimpleMetricsEventMulticaster}。
 * 承接 {@link org.apache.dubbo.metrics.event.MetricsEventMulticaster} 的约定。
 *
 * A simple event publisher that defines lifecycle events and supports rt events
 */
public class SimpleMetricsEventMulticaster implements MetricsEventMulticaster {
    /** 监听器集合。 */
    private final List<MetricsListener<?>> listeners = Collections.synchronizedList(new ArrayList<>());

    /**
     * 添加监听器。具体调用 {@code listeners.add(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.metrics.event.MetricsEventMulticaster#addListener
     */
    @Override
    public void addListener(MetricsListener<?> listener) {
        listeners.add(listener);
    }

    /**
     * 发布事件。{@code validateIfApplicationConfigExist(event)} 成立时直接结束处理。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.event.MetricsEventMulticaster#publishEvent
     */
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void publishEvent(MetricsEvent event) {
        if (validateIfApplicationConfigExist(event)) return;
        for (MetricsListener listener : listeners) {
            if (listener.isSupport(event)) {
                listener.onEvent(event);
            }
        }
    }

    /**
     * {@code event.getSource() != null} 成立时返回 {@code StringUtils.isEmpty(event.appName())}。
     * 相关处理委托给 {@code event.getSource}。
     *
     * @param event 事件
     * @return 条件是否成立
     */
    private boolean validateIfApplicationConfigExist(MetricsEvent event) {
        if (event.getSource() != null) {
            // Check if exist application config
            return StringUtils.isEmpty(event.appName());
        }
        return false;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code publishTimeEvent(event, metricsLifeListener -> metricsLifeListener.onEventFinish(event))}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.event.MetricsEventMulticaster#publishFinishEvent
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public void publishFinishEvent(TimeCounterEvent event) {
        publishTimeEvent(event, metricsLifeListener -> metricsLifeListener.onEventFinish(event));
    }

    /**
     * 发布错误事件。
     * 具体调用 {@code publishTimeEvent(event, metricsLifeListener -> metricsLifeListener.onEventError(event))}。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.event.MetricsEventMulticaster#publishErrorEvent
     */
    @Override
    @SuppressWarnings({"unchecked"})
    public void publishErrorEvent(TimeCounterEvent event) {
        publishTimeEvent(event, metricsLifeListener -> metricsLifeListener.onEventError(event));
    }

    /**
     * 发布时间事件。{@code validateIfApplicationConfigExist(event)} 成立时直接结束处理。
     *
     * @param event 事件
     * @param consumer 消费者
     */
    @SuppressWarnings({"rawtypes"})
    private void publishTimeEvent(MetricsEvent event, Consumer<MetricsLifeListener> consumer) {
        if (validateIfApplicationConfigExist(event)) return;
        if (event instanceof TimeCounterEvent) {
            ((TimeCounterEvent) event).getTimePair().end();
        }
        for (MetricsListener listener : listeners) {
            if (listener instanceof MetricsLifeListener && listener.isSupport(event)) {
                consumer.accept(((MetricsLifeListener) listener));
            }
        }
    }
}
