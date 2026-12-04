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

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ReflectionUtils;
import org.apache.dubbo.metrics.event.MetricsEvent;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 运行指标采集中的监听器。
 * 承接 {@link org.apache.dubbo.metrics.listener.MetricsListener} 的约定。
 */
public abstract class AbstractMetricsListener<E extends MetricsEvent> implements MetricsListener<E> {

    /** 事件匹配缓存的索引，映射类型为 {@code ConcurrentHashMap<Class<?>, Boolean>}。 */
    private final ConcurrentHashMap<Class<?>, Boolean> eventMatchCache = new ConcurrentHashMap<>();

    /**
     * 判断支持工具条件是否成立。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * Whether to support the general determination of event points depends on the event type
     *
     * @param event 事件
     * @return 条件是否成立
     */
    public boolean isSupport(MetricsEvent event) {
        Boolean eventMatch = ConcurrentHashMapUtils.computeIfAbsent(
                eventMatchCache,
                event.getClass(),
                clazz -> ReflectionUtils.match(getClass(), AbstractMetricsListener.class, event));
        return event.isAvailable() && eventMatch;
    }

    /**
     * 处理事件。
     *
     * @param event 事件
     * @see org.apache.dubbo.metrics.listener.MetricsListener#onEvent
     */
    @Override
    public abstract void onEvent(E event);
}
