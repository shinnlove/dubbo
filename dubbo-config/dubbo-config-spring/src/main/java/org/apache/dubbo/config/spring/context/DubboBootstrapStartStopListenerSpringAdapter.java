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
package org.apache.dubbo.config.spring.context;

import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.bootstrap.DubboBootstrapStartStopListener;
import org.apache.dubbo.config.spring.context.event.DubboBootstrapStatedEvent;
import org.apache.dubbo.config.spring.context.event.DubboBootstrapStopedEvent;

import org.springframework.context.ApplicationContext;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.config.bootstrap.DubboBootstrapStartStopListener}。
 * 所在模块负责Spring 容器中的服务配置。
 *
 * convcert Dubbo bootstrap event to spring environment.
 *
 * @scene 2.7.9
 */
@Deprecated
public class DubboBootstrapStartStopListenerSpringAdapter implements DubboBootstrapStartStopListener {

    /** Spring应用上下文。 */
    static ApplicationContext applicationContext;

    /**
     * 处理启动。相关处理委托给 {@code applicationContext.publishEvent}。
     *
     * @param bootstrap 启动
     * @see org.apache.dubbo.config.bootstrap.DubboBootstrapStartStopListener#onStart
     */
    @Override
    public void onStart(DubboBootstrap bootstrap) {
        if (applicationContext != null) {
            applicationContext.publishEvent(new DubboBootstrapStatedEvent(bootstrap));
        }
    }

    /**
     * 处理停止。相关处理委托给 {@code applicationContext.publishEvent}。
     *
     * @param bootstrap 启动
     * @see org.apache.dubbo.config.bootstrap.DubboBootstrapStartStopListener#onStop
     */
    @Override
    public void onStop(DubboBootstrap bootstrap) {
        if (applicationContext != null) {
            applicationContext.publishEvent(new DubboBootstrapStopedEvent(bootstrap));
        }
    }
}
