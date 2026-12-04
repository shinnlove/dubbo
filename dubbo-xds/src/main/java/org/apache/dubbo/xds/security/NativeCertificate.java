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
package org.apache.dubbo.xds.security;

import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.ProviderCert;
import org.apache.dubbo.xds.security.CertificateFiles.Material;

import javax.net.ssl.TrustManagerFactory;

/**
 * xDS 配置与流量管理中的 {@code NativeCertificate}。
 * 承接 {@link org.apache.dubbo.common.ssl.ProviderCert} 的约定。
 *
 * Immutable connection credentials; the plaintext value deliberately stops global SSL fallback.
 */
public final class NativeCertificate extends ProviderCert {
    private static final NativeCertificate PLAINTEXT = new NativeCertificate();

    /** 在 构造函数 中通过 {@code isClientCertificateRequired} 访问的 {@code TlsPolicy}。 */
    private final TlsPolicy policy;

    /** 在 构造函数 中通过 {@code getFingerprint} 访问的 {@code Material}。 */
    private final Material identity;

    /** 保存 {@link #getTrustManagerFactory} 返回的值。 */
    private final TrustManagerFactory trustManager;

    /** 版本。保存 {@link #getVersion} 返回的值。 */
    private final String version;

    /**
     * 初始化 {@code NativeCertificate}。
     */
    private NativeCertificate() {
        super(null, null, null, AuthPolicy.NONE);
        policy = null;
        identity = null;
        trustManager = null;
        version = "plaintext";
    }

    /**
     * 构造时保存{@code policy}、{@code identity}。
     */
    NativeCertificate(TlsPolicy policy, Material identity, Material roots) {
        super(
                IdentityCertificateChain.normalize(identity.chain, roots.roots),
                identity.key,
                roots.roots,
                policy.isClientCertificateRequired() ? AuthPolicy.CLIENT_AUTH : AuthPolicy.SERVER_AUTH);
        this.policy = policy;
        this.identity = identity;
        trustManager = new XdsTrustManager(roots.roots, policy.getValidation()).factory();
        version = identity.getFingerprint() + "/" + roots.getFingerprint();
    }

    /**
     * 返回字段 {@code PLAINTEXT}。
     */
    static NativeCertificate plaintext() {
        return PLAINTEXT;
    }

    /**
     * 相关处理委托给 {@code identity.leaf.checkValidity}。
     */
    public void checkValidity() {
        if (identity != null) {
            try {
                identity.leaf.checkValidity();
            } catch (Exception error) {
                throw new IllegalStateException("xDS identity certificate has expired", error);
            }
        }
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 判断TLS启用条件是否成立。判定条件为 {@code policy != null}。
     *
     * @see org.apache.dubbo.common.ssl.Cert#isTlsEnabled
     */
    @Override
    public boolean isTlsEnabled() {
        return policy != null;
    }

    /**
     * 返回字段 {@code trustManager}。
     *
     * @see org.apache.dubbo.common.ssl.Cert#getTrustManagerFactory
     */
    @Override
    public TrustManagerFactory getTrustManagerFactory() {
        return trustManager;
    }

    /**
     * 读取应用协议集合。
     *
     * @see org.apache.dubbo.common.ssl.Cert#getApplicationProtocols
     */
    @Override
    public String[] getApplicationProtocols() {
        return policy == null ? new String[0] : new String[] {"h2"};
    }

    /**
     * 读取服务端名称。相关处理委托给 {@code policy.getServerName}。
     *
     * @see org.apache.dubbo.common.ssl.Cert#getServerName
     */
    @Override
    public String getServerName() {
        return policy == null ? null : policy.getServerName();
    }
}
