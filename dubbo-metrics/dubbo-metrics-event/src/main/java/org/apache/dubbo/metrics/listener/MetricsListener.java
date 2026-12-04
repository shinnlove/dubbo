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

/**
 * 运行指标采集的接口。实现者通过 {@code onEvent} 参与处理。
 *
 * Metrics Listener.
 */
public interface MetricsListener<E extends MetricsEvent> {

    /**
     * 判断支持工具条件是否成立。
     *
     * @param event 事件
     * @return 条件是否成立
     */
    boolean isSupport(MetricsEvent event);

    /**
     * 处理事件。
     *
     * notify event.
     *
     * @param event BaseMetricsEvent
     */
    void onEvent(E event);
}
