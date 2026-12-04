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
package org.apache.dubbo.spring.boot.actuate.mertics;

import org.apache.dubbo.metrics.MetricsGlobalRegistry;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.composite.CompositeMeterRegistry;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;

/**
 * Spring Boot 集成中的 {@code DubboMetricsBinder}。
 * 承接 {@code ApplicationListener} 的约定。
 */
public class DubboMetricsBinder implements ApplicationListener<ApplicationStartedEvent>, DisposableBean {
    private final MeterRegistry meterRegistry;

    /**
     * 构造时保存{@code meterRegistry}。
     */
    public DubboMetricsBinder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    /**
     * 处理应用事件。相关处理委托给 {@code MetricsGlobalRegistry.setCompositeRegistry}。
     *
     * @param applicationStartedEvent 应用已启动事件
     */
    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
        if (meterRegistry instanceof CompositeMeterRegistry) {
            MetricsGlobalRegistry.setCompositeRegistry((CompositeMeterRegistry) meterRegistry);
        } else {
            MetricsGlobalRegistry.getCompositeRegistry().add(meterRegistry);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}
}
