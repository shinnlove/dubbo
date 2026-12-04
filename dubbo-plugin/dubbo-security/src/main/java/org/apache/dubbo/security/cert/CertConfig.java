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

import java.util.Objects;

import static org.apache.dubbo.security.cert.Constants.DEFAULT_REFRESH_INTERVAL;

/**
 * 保存org.apache.dubbo.security.cert所需的对端地址、{@code envType}、{@code caCertPath}。
 */
public class CertConfig {
    /** 对端地址。保存 {@link #getRemoteAddress} 返回的值。 */
    private final String remoteAddress;

    /** 保存 {@link #getEnvType} 返回的值。 */
    private final String envType;

    /** 保存 {@link #getCaCertPath} 返回的值。 */
    private final String caCertPath;

    /**
     * 保存 {@link #getOidcTokenPath} 返回的值。
     *
     * Path to OpenID Connect Token file
     */
    private final String oidcTokenPath;

    /** 刷新间隔。保存 {@link #getRefreshInterval} 返回的值。 */
    private final int refreshInterval;

    /**
     * 沿用本类的构造流程，以 {@code remoteAddress, envType, caCertPath, oidcTokenPath, DEFAULT_REFRESH_INTERVAL} 作为委托参数。
     *
     * @param remoteAddress 对端地址
     */
    public CertConfig(String remoteAddress, String envType, String caCertPath, String oidcTokenPath) {
        this(remoteAddress, envType, caCertPath, oidcTokenPath, DEFAULT_REFRESH_INTERVAL);
    }

    /**
     * 构造时保存对端地址、{@code envType}、{@code caCertPath}。
     *
     * @param remoteAddress 对端地址
     * @param refreshInterval 刷新间隔
     */
    public CertConfig(
            String remoteAddress, String envType, String caCertPath, String oidcTokenPath, int refreshInterval) {
        this.remoteAddress = remoteAddress;
        this.envType = envType;
        this.caCertPath = caCertPath;
        this.oidcTokenPath = oidcTokenPath;
        this.refreshInterval = refreshInterval;
    }

    /**
     * 读取对端地址。
     *
     * @return 对端地址
     */
    public String getRemoteAddress() {
        return remoteAddress;
    }

    /**
     * 返回字段 {@code envType}。
     */
    public String getEnvType() {
        return envType;
    }

    /**
     * 返回字段 {@code caCertPath}。
     */
    public String getCaCertPath() {
        return caCertPath;
    }

    /**
     * 返回字段 {@code oidcTokenPath}。
     */
    public String getOidcTokenPath() {
        return oidcTokenPath;
    }

    /**
     * 读取刷新间隔。
     *
     * @return 刷新间隔
     */
    public int getRefreshInterval() {
        return refreshInterval;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CertConfig that = (CertConfig) o;
        return Objects.equals(remoteAddress, that.remoteAddress)
                && Objects.equals(envType, that.envType)
                && Objects.equals(caCertPath, that.caCertPath)
                && Objects.equals(oidcTokenPath, that.oidcTokenPath);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(remoteAddress, envType, caCertPath, oidcTokenPath)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(remoteAddress, envType, caCertPath, oidcTokenPath);
    }
}
