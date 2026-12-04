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

import org.apache.dubbo.metrics.model.TimePair;
import org.apache.dubbo.metrics.model.key.TypeWrapper;
import org.apache.dubbo.rpc.model.ApplicationModel;

/**
 * 运行指标采集中的 {@code TimeCounterEvent}。
 * 承接 {@link org.apache.dubbo.metrics.event.MetricsEvent} 的约定。
 *
 * Mark certain types of events, allow automatic recording of start and end times, and provide time pairs
 */
public abstract class TimeCounterEvent extends MetricsEvent {

    /** 保存 {@link #getTimePair} 返回的值。 */
    private final TimePair timePair;

    /**
     * 使用来源、类型包装器 创建 {@code TimeCounterEvent}。
     *
     * @param source 来源
     * @param typeWrapper 类型包装器
     */
    public TimeCounterEvent(ApplicationModel source, TypeWrapper typeWrapper) {
        super(source, typeWrapper);
        this.timePair = TimePair.start();
    }

    /**
     * 使用来源、应用名称、指标分派器 创建 {@code TimeCounterEvent}。
     *
     * @param source 来源
     * @param appName 应用名称
     * @param metricsDispatcher 指标分派器
     * @param typeWrapper 类型包装器
     */
    public TimeCounterEvent(
            ApplicationModel source,
            String appName,
            MetricsEventMulticaster metricsDispatcher,
            TypeWrapper typeWrapper) {
        super(source, appName, metricsDispatcher, typeWrapper);
        this.timePair = TimePair.start();
    }

    /**
     * 返回字段 {@code timePair}。
     */
    public TimePair getTimePair() {
        return timePair;
    }
}
