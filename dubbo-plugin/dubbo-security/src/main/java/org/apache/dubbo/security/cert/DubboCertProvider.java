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
package org.apache.dubbo.security.cert;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.Cert;
import org.apache.dubbo.common.ssl.CertProvider;
import org.apache.dubbo.common.ssl.ProviderCert;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.nio.charset.StandardCharsets;

/**
 * 在 Dubbo SPI 配置中以 {@code dubbo} 登记到 {@link org.apache.dubbo.common.ssl.CertProvider}。
 * 所在模块负责org.apache.dubbo.security.cert。
 */
@Activate
public class DubboCertProvider implements CertProvider {
    /** 在 {@link #isSupport} 中通过 {@code isConnected} 访问的 {@code DubboCertManager}。 */
    private final DubboCertManager dubboCertManager;

    /**
     * 使用框架作用域模型 创建 {@code DubboCertProvider}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public DubboCertProvider(FrameworkModel frameworkModel) {
        dubboCertManager = frameworkModel.getBeanFactory().getBean(DubboCertManager.class);
    }

    /**
     * 判断支持工具条件是否成立。
     * 判定条件为 {@code dubboCertManager != null && dubboCertManager.isConnected()}。
     *
     * @param address 地址
     * @see org.apache.dubbo.common.ssl.CertProvider#isSupport(org.apache.dubbo.common.URL)
     */
    @Override
    public boolean isSupport(URL address) {
        return dubboCertManager != null && dubboCertManager.isConnected();
    }

    /**
     * 读取提供者连接配置。{@code certPair}为空时返回 {@code null}。
     *
     * @param localAddress 本地地址
     * @see org.apache.dubbo.common.ssl.CertProvider#getProviderConnectionConfig(org.apache.dubbo.common.URL)
     */
    @Override
    public ProviderCert getProviderConnectionConfig(URL localAddress) {
        CertPair certPair = dubboCertManager.generateCert();
        if (certPair == null) {
            return null;
        }
        return new ProviderCert(
                certPair.getCertificate().getBytes(StandardCharsets.UTF_8),
                certPair.getPrivateKey().getBytes(StandardCharsets.UTF_8),
                certPair.getTrustCerts().getBytes(StandardCharsets.UTF_8),
                AuthPolicy.NONE);
    }

    /**
     * 读取消费者连接配置。{@code certPair}为空时返回 {@code null}。
     *
     * @param remoteAddress 对端地址
     * @see org.apache.dubbo.common.ssl.CertProvider#getConsumerConnectionConfig
     */
    @Override
    public Cert getConsumerConnectionConfig(URL remoteAddress) {
        CertPair certPair = dubboCertManager.generateCert();
        if (certPair == null) {
            return null;
        }
        return new Cert(
                certPair.getCertificate().getBytes(StandardCharsets.UTF_8),
                certPair.getPrivateKey().getBytes(StandardCharsets.UTF_8),
                certPair.getTrustCerts().getBytes(StandardCharsets.UTF_8));
    }
}
