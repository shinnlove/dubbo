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
package org.apache.dubbo.common.ssl.impl;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.Cert;
import org.apache.dubbo.common.ssl.CertProvider;
import org.apache.dubbo.common.ssl.ProviderCert;
import org.apache.dubbo.common.utils.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * 在 Dubbo SPI 配置中以 {@code ssl-config} 登记到 {@link org.apache.dubbo.common.ssl.CertProvider}。
 */
@Activate(order = Integer.MAX_VALUE - 10000)
public class SSLConfigCertProvider implements CertProvider {
    /** 记录 SSLConfigCertProvider 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(SSLConfigCertProvider.class);

    /**
     * 判断支持工具条件是否成立。相关处理委托给 {@code address.getOrDefaultApplicationModel}。
     *
     * @param address 地址
     * @see org.apache.dubbo.common.ssl.CertProvider#isSupport(org.apache.dubbo.common.URL)
     */
    @Override
    public boolean isSupport(URL address) {
        return address.getOrDefaultApplicationModel()
                .getApplicationConfigManager()
                .getSsl()
                .isPresent();
    }

    /**
     * 读取提供者连接配置。
     *
     * @param localAddress 本地地址
     * @see org.apache.dubbo.common.ssl.CertProvider#getProviderConnectionConfig(org.apache.dubbo.common.URL)
     */
    @Override
    public ProviderCert getProviderConnectionConfig(URL localAddress) {
        return localAddress
                .getOrDefaultApplicationModel()
                .getApplicationConfigManager()
                .getSsl()
                .filter(sslConfig -> Objects.nonNull(sslConfig.getServerKeyCertChainPath()))
                .filter(sslConfig -> Objects.nonNull(sslConfig.getServerPrivateKeyPath()))
                .map(sslConfig -> {
                    try {
                        return new ProviderCert(
                                readAll(sslConfig.getServerKeyCertChainPathStream()),
                                readAll(sslConfig.getServerPrivateKeyPathStream()),
                                sslConfig.getServerTrustCertCollectionPath() != null
                                        ? readAll(sslConfig.getServerTrustCertCollectionPathStream())
                                        : null,
                                sslConfig.getServerKeyPassword(),
                                AuthPolicy.CLIENT_AUTH);
                    } catch (IOException e) {
                        logger.warn(
                                LoggerCodeConstants.CONFIG_SSL_PATH_LOAD_FAILED,
                                "",
                                "",
                                "Failed to load ssl config.",
                                e);
                        return null;
                    }
                })
                .orElse(null);
    }

    /**
     * 读取消费者连接配置。
     *
     * @param remoteAddress 对端地址
     * @see org.apache.dubbo.common.ssl.CertProvider#getConsumerConnectionConfig
     */
    @Override
    public Cert getConsumerConnectionConfig(URL remoteAddress) {
        return remoteAddress
                .getOrDefaultApplicationModel()
                .getApplicationConfigManager()
                .getSsl()
                .filter(sslConfig -> Objects.nonNull(sslConfig.getClientKeyCertChainPath()))
                .filter(sslConfig -> Objects.nonNull(sslConfig.getClientPrivateKeyPath()))
                .map(sslConfig -> {
                    try {
                        return new Cert(
                                readAll(sslConfig.getClientKeyCertChainPathStream()),
                                readAll(sslConfig.getClientPrivateKeyPathStream()),
                                sslConfig.getClientTrustCertCollectionPath() != null
                                        ? readAll(sslConfig.getClientTrustCertCollectionPathStream())
                                        : null,
                                sslConfig.getClientKeyPassword());
                    } catch (IOException e) {
                        logger.warn(
                                LoggerCodeConstants.CONFIG_SSL_PATH_LOAD_FAILED,
                                "",
                                "",
                                "Failed to load ssl config.",
                                e);
                        return null;
                    }
                })
                .orElse(null);
    }

    /**
     * 相关处理委托给 {@code IOUtils.toByteArray}。
     *
     * Reads the stream into memory and closes it. The streams returned by {@code SslConfig} are
     * file-backed; leaving them open keeps the underlying files locked on Windows and blocks
     * deletion of the containing directory.
     *
     * @param inputStream 输入流
     */
    private byte[] readAll(InputStream inputStream) throws IOException {
        try (InputStream stream = inputStream) {
            return IOUtils.toByteArray(stream);
        }
    }
}
