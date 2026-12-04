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
package org.apache.dubbo.common.ssl;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.net.SocketAddress;

/**
 * Dubbo 公共组件的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface CertProvider {
    /**
     * 判断支持工具条件是否成立。
     *
     * @param address 地址
     * @return 条件是否成立
     */
    boolean isSupport(URL address);

    /**
     * 判断支持工具条件是否成立。判定条件为 {@code isSupport(address)}。
     *
     * @param address 地址
     * @param remoteAddress 对端地址
     * @return 条件是否成立
     */
    default boolean isSupport(URL address, SocketAddress remoteAddress) {
        return isSupport(address);
    }

    /**
     * 读取提供者连接配置。
     *
     * @param localAddress 本地地址
     * @return 提供者连接配置
     */
    ProviderCert getProviderConnectionConfig(URL localAddress);

    /**
     * 读取提供者连接配置。结果取自 {@code getProviderConnectionConfig(localAddress)}。
     *
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @return 提供者连接配置
     */
    default ProviderCert getProviderConnectionConfig(URL localAddress, SocketAddress remoteAddress) {
        return getProviderConnectionConfig(localAddress);
    }

    /**
     * 读取消费者连接配置。
     *
     * @param remoteAddress 对端地址
     * @return 消费者连接配置
     */
    Cert getConsumerConnectionConfig(URL remoteAddress);
}
