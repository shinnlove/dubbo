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
package org.apache.dubbo.registry.integration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.lang.Prioritized;
import org.apache.dubbo.rpc.model.ApplicationModel;

import static org.apache.dubbo.common.extension.ExtensionScope.APPLICATION;

/**
 * 注册中心与协议的衔接的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Customize parameters for interface-level registration
 */
@SPI(scope = APPLICATION)
public interface ServiceURLCustomizer extends Prioritized {

    /**
     * 实现 {@code customize} 时以服务URL、应用作用域模型为输入，返回 {@code URL} 类型的结果。
     *
     * Customizes {@link URL the service url}
     *
     * @param serviceURL {@link URL the service url}
     * @return new service url
     * @param applicationModel 应用作用域模型
     */
    URL customize(URL serviceURL, ApplicationModel applicationModel);
}
