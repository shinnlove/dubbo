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
import org.apache.dubbo.common.extension.Activate;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 测试使用的 {@code SecondCertProvider}，以 {@link org.apache.dubbo.common.ssl.CertProvider} 作为协作契约。
 */
@Activate(order = 10000)
public class SecondCertProvider implements CertProvider {
    /** 测试中创建并持有的 {@code AtomicBoolean} 实例。 */
    private static final AtomicBoolean isSupport = new AtomicBoolean(false);

    private static final AtomicReference<ProviderCert> providerCert = new AtomicReference<>();
    private static final AtomicReference<Cert> cert = new AtomicReference<>();

    /**
     * 判断支持工具条件是否成立。判定条件为 {@code isSupport.get()}。
     *
     * @param address 地址
     * @return 条件是否成立
     */
    @Override
    public boolean isSupport(URL address) {
        return isSupport.get();
    }

    /**
     * 读取提供者连接配置。结果取自 {@code providerCert.get()}。
     *
     * @param localAddress 本地地址
     * @return 提供者连接配置
     */
    @Override
    public ProviderCert getProviderConnectionConfig(URL localAddress) {
        return providerCert.get();
    }

    /**
     * 读取消费者连接配置。结果取自 {@code cert.get()}。
     *
     * @param remoteAddress 对端地址
     * @return 消费者连接配置
     */
    @Override
    public Cert getConsumerConnectionConfig(URL remoteAddress) {
        return cert.get();
    }

    /**
     * 设置支持工具。具体调用 {@code isSupport.set(support)}。
     *
     * @param support 支持工具
     */
    public static void setSupport(boolean support) {
        isSupport.set(support);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code SecondCertProvider.providerCert.set(providerCert)}。
     */
    public static void setProviderCert(ProviderCert providerCert) {
        SecondCertProvider.providerCert.set(providerCert);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code SecondCertProvider.cert.set(cert)}。
     */
    public static void setCert(Cert cert) {
        SecondCertProvider.cert.set(cert);
    }
}
