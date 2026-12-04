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

import org.apache.dubbo.metrics.listener.MetricsListener;

/**
 * 运行指标采集的接口。调用方可通过 {@code addListener} 使用这一契约。
 */
public interface MetricsEventMulticaster {

    /**
     * 添加监听器。
     *
     * @param listener 监听器
     */
    void addListener(MetricsListener<?> listener);

    /**
     * 发布事件。
     *
     * @param event 事件
     */
    void publishEvent(MetricsEvent event);

    /**
     * 实现 {@code publishFinishEvent} 时以事件为输入。
     *
     * @param event 事件
     */
    void publishFinishEvent(TimeCounterEvent event);

    /**
     * 发布错误事件。
     *
     * @param event 事件
     */
    void publishErrorEvent(TimeCounterEvent event);
}
