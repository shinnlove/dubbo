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
package org.apache.dubbo.config.bootstrap;

import org.apache.dubbo.common.extension.SPI;

/**
 * Dubbo 启动配置的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * call on DubboBootstrap start or stop.
 *
 * @scene 2.7.9
 * @see DubboBootstrap
 */
@SPI
@Deprecated
public interface DubboBootstrapStartStopListener {

    /**
     * 处理启动。
     *
     * @param bootstrap 启动
     */
    void onStart(DubboBootstrap bootstrap);

    /**
     * 处理停止。
     *
     * @param bootstrap 启动
     */
    void onStop(DubboBootstrap bootstrap);
}
