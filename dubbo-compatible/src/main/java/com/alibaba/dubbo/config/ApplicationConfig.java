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
package com.alibaba.dubbo.config;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.ApplicationConfig}。
 */
@Deprecated
public class ApplicationConfig extends org.apache.dubbo.config.ApplicationConfig {

    /**
     * 初始化 {@code ApplicationConfig}。
     */
    public ApplicationConfig() {
        super();
    }

    /**
     * 将 {@code name} 传给父类构造器。
     *
     * @param name 名称
     */
    public ApplicationConfig(String name) {
        super(name);
    }

    /**
     * 设置注册中心。具体调用 {@code super.setRegistry(registry)}。
     *
     * @param registry 注册中心
     */
    public void setRegistry(com.alibaba.dubbo.config.RegistryConfig registry) {
        super.setRegistry(registry);
    }

    /**
     * 设置监控器。具体调用 {@code super.setMonitor(monitor)}。
     *
     * @param monitor 监控器
     */
    public void setMonitor(com.alibaba.dubbo.config.MonitorConfig monitor) {
        super.setMonitor(monitor);
    }

    /**
     * 设置监控器。
     * 具体调用 {@code setMonitor(new com.alibaba.dubbo.config.MonitorConfig(monitor))}。
     *
     * @param monitor 监控器
     * @see org.apache.dubbo.config.ApplicationConfig#setMonitor(String)
     */
    @Override
    public void setMonitor(String monitor) {
        setMonitor(new com.alibaba.dubbo.config.MonitorConfig(monitor));
    }
}
