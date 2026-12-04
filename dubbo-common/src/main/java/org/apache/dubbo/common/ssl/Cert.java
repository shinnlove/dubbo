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

import javax.net.ssl.TrustManagerFactory;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * 保存Dubbo 公共组件所需的{@code keyCertChain}、{@code privateKey}、{@code trustCert}。
 */
public class Cert {
    /** 保存 {@link #getKeyCertChain} 返回的值。 */
    private final byte[] keyCertChain;

    /** 保存 {@link #getPrivateKey} 返回的值。 */
    private final byte[] privateKey;

    /** 保存 {@link #getTrustCert} 返回的值。 */
    private final byte[] trustCert;

    /** 保存 {@link #getPassword} 返回的值。 */
    private final String password;

    /**
     * 沿用本类的构造流程，以 {@code keyCertChain, privateKey, trustCert, null} 作为委托参数。
     */
    public Cert(byte[] keyCertChain, byte[] privateKey, byte[] trustCert) {
        this(keyCertChain, privateKey, trustCert, null);
    }

    /**
     * 构造时保存{@code keyCertChain}、{@code privateKey}、{@code trustCert}。
     */
    public Cert(byte[] keyCertChain, byte[] privateKey, byte[] trustCert, String password) {
        this.keyCertChain = keyCertChain;
        this.privateKey = privateKey;
        this.trustCert = trustCert;
        this.password = password;
    }

    /**
     * 返回字段 {@code keyCertChain}。
     */
    public byte[] getKeyCertChain() {
        return keyCertChain;
    }

    /**
     * 返回路径中使用 {@code keyCertChain != null ? new ByteArrayInputStream(keyCertChain) : null} 作为结果。
     */
    public InputStream getKeyCertChainInputStream() {
        return keyCertChain != null ? new ByteArrayInputStream(keyCertChain) : null;
    }

    /**
     * 返回字段 {@code privateKey}。
     */
    public byte[] getPrivateKey() {
        return privateKey;
    }

    /**
     * 返回路径中使用 {@code privateKey != null ? new ByteArrayInputStream(privateKey) : null} 作为结果。
     */
    public InputStream getPrivateKeyInputStream() {
        return privateKey != null ? new ByteArrayInputStream(privateKey) : null;
    }

    /**
     * 返回字段 {@code trustCert}。
     */
    public byte[] getTrustCert() {
        return trustCert;
    }

    /**
     * 返回路径中使用 {@code trustCert != null ? new ByteArrayInputStream(trustCert) : null} 作为结果。
     */
    public InputStream getTrustCertInputStream() {
        return trustCert != null ? new ByteArrayInputStream(trustCert) : null;
    }

    /**
     * 返回字段 {@code password}。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 判断TLS启用条件是否成立。该实现固定返回 {@code true}。
     *
     * Allows a certificate provider to explicitly select plaintext for its managed addresses.
     *
     * @return 条件是否成立
     */
    public boolean isTlsEnabled() {
        return true;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * A provider can add peer identity checks on top of normal certificate-chain validation.
     */
    public TrustManagerFactory getTrustManagerFactory() {
        return null;
    }

    /**
     * 读取应用协议集合。
     *
     * @return 应用协议集合
     */
    public String[] getApplicationProtocols() {
        return new String[0];
    }

    /**
     * 读取服务端名称。该实现固定返回 {@code null}。
     *
     * @return 服务端名称
     */
    public String getServerName() {
        return null;
    }
}
