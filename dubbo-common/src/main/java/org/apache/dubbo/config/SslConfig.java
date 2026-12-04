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
package org.apache.dubbo.config;

import org.apache.dubbo.common.utils.IOUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.beans.Transient;
import java.io.IOException;
import java.io.InputStream;

/**
 * Dubbo 配置中的 {@code SslConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractConfig} 的约定。
 *
 * Configuration for ssl.
 *
 * @export
 */
public class SslConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 4072725016922915851L;

    /** 字符串常量，取值为 {@code "server-key-cert-chain-path"}。 */
    public static final String SERVER_KEY_CERT_CHAIN_PATH = "server-key-cert-chain-path";

    /** 字符串常量，取值为 {@code "server-private-key-path"}。 */
    public static final String SERVER_PRIVATE_KEY_PATH = "server-private-key-path";

    /** 字符串常量，取值为 {@code "server-key-password"}。 */
    public static final String SERVER_KEY_PASSWORD = "server-key-password";

    /** 字符串常量，取值为 {@code "server-trust-cert-collection-path"}。 */
    public static final String SERVER_TRUST_CERT_COLLECTION_PATH = "server-trust-cert-collection-path";

    /** 字符串常量，取值为 {@code "client-key-cert-chain-path"}。 */
    public static final String CLIENT_KEY_CERT_CHAIN_PATH = "client-key-cert-chain-path";

    /** 字符串常量，取值为 {@code "client-private-key-path"}。 */
    public static final String CLIENT_PRIVATE_KEY_PATH = "client-private-key-path";

    /** 字符串常量，取值为 {@code "client-key-password"}。 */
    public static final String CLIENT_KEY_PASSWORD = "client-key-password";

    /** 字符串常量，取值为 {@code "client-trust-cert-collection-path"}。 */
    public static final String CLIENT_TRUST_CERT_COLLECTION_PATH = "client-trust-cert-collection-path";

    /**
     * 由 {@link #setServerKeyCertChainPath} 更新，{@link #getServerKeyCertChainPath} 读取。
     *
     * Path to the server's key certificate chain file.
     */
    private String serverKeyCertChainPath;

    /**
     * 由 {@link #setServerPrivateKeyPath} 更新，{@link #getServerPrivateKeyPath} 读取。
     *
     * Path to the server's private key file.
     */
    private String serverPrivateKeyPath;

    /**
     * 由 {@link #setServerKeyPassword} 更新，{@link #getServerKeyPassword} 读取。
     *
     * Password for the server's private key (if applicable).
     */
    private String serverKeyPassword;

    /**
     * 由 {@link #setServerTrustCertCollectionPath} 更新，{@link #getServerTrustCertCollectionPath} 读取。
     *
     * Path to the server's trust certificate collection file.
     */
    private String serverTrustCertCollectionPath;

    /**
     * 由 {@link #setClientKeyCertChainPath} 更新，{@link #getClientKeyCertChainPath} 读取。
     *
     * Path to the client's key certificate chain file.
     */
    private String clientKeyCertChainPath;

    /**
     * 由 {@link #setClientPrivateKeyPath} 更新，{@link #getClientPrivateKeyPath} 读取。
     *
     * Path to the client's private key file.
     */
    private String clientPrivateKeyPath;

    /**
     * 由 {@link #setClientKeyPassword} 更新，{@link #getClientKeyPassword} 读取。
     *
     * Password for the client's private key (if applicable).
     */
    private String clientKeyPassword;

    /**
     * 由 {@link #setClientTrustCertCollectionPath} 更新，{@link #getClientTrustCertCollectionPath} 读取。
     *
     * Path to the client's trust certificate collection file.
     */
    private String clientTrustCertCollectionPath;

    /**
     * 由 {@link #setServerKeyCertChainPathStream} 更新，{@link #getServerKeyCertChainPathStream} 读取。
     *
     * Input stream for the server's key certificate chain (if provided).
     */
    private InputStream serverKeyCertChainPathStream;

    /**
     * 由 {@link #setServerPrivateKeyPathStream} 更新，{@link #getServerPrivateKeyPathStream} 读取。
     *
     * Input stream for the server's private key (if provided).
     */
    private InputStream serverPrivateKeyPathStream;

    /**
     * 由 {@link #setServerTrustCertCollectionPathStream} 更新，{@link #getServerTrustCertCollectionPathStream} 读取。
     *
     * Input stream for the server's trust certificate collection (if provided).
     */
    private InputStream serverTrustCertCollectionPathStream;

    /**
     * 由 {@link #setClientKeyCertChainPathStream} 更新，{@link #getClientKeyCertChainPathStream} 读取。
     *
     * Input stream for the client's key certificate chain (if provided).
     */
    private InputStream clientKeyCertChainPathStream;

    /**
     * 由 {@link #setClientPrivateKeyPathStream} 更新，{@link #getClientPrivateKeyPathStream} 读取。
     *
     * Input stream for the client's private key (if provided).
     */
    private InputStream clientPrivateKeyPathStream;

    /**
     * 由 {@link #setClientTrustCertCollectionPathStream} 更新，{@link #getClientTrustCertCollectionPathStream} 读取。
     *
     * Input stream for the client's trust certificate collection (if provided).
     */
    private InputStream clientTrustCertCollectionPathStream;

    /**
     * 由 {@link #setCaAddress} 更新，{@link #getCaAddress} 读取。
     *
     * Address for Certificate Authority (CA).
     */
    private String caAddress;

    /**
     * 由 {@link #setEnvType} 更新，{@link #getEnvType} 读取。
     *
     * Environment type for SSL configuration.
     */
    private String envType;

    /**
     * 由 {@link #setCaCertPath} 更新，{@link #getCaCertPath} 读取。
     *
     * Path to the CA certificate file.
     */
    private String caCertPath;

    /**
     * 由 {@link #setOidcTokenPath} 更新，{@link #getOidcTokenPath} 读取。
     *
     * Path to the OIDC (OpenID Connect) token file.
     */
    private String oidcTokenPath;

    public SslConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public SslConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 返回字段 {@code serverKeyCertChainPath}。
     */
    @Parameter(key = SERVER_KEY_CERT_CHAIN_PATH)
    public String getServerKeyCertChainPath() {
        return serverKeyCertChainPath;
    }

    /**
     * 将 {@code serverKeyCertChainPath} 保存到字段 {@code serverKeyCertChainPath}。
     */
    public void setServerKeyCertChainPath(String serverKeyCertChainPath) {
        this.serverKeyCertChainPath = serverKeyCertChainPath;
    }

    /**
     * 返回字段 {@code serverPrivateKeyPath}。
     */
    @Parameter(key = SERVER_PRIVATE_KEY_PATH)
    public String getServerPrivateKeyPath() {
        return serverPrivateKeyPath;
    }

    /**
     * 将 {@code serverPrivateKeyPath} 保存到字段 {@code serverPrivateKeyPath}。
     */
    public void setServerPrivateKeyPath(String serverPrivateKeyPath) {
        this.serverPrivateKeyPath = serverPrivateKeyPath;
    }

    /**
     * 返回字段 {@code serverKeyPassword}。
     */
    @Parameter(key = SERVER_KEY_PASSWORD)
    public String getServerKeyPassword() {
        return serverKeyPassword;
    }

    /**
     * 将 {@code serverKeyPassword} 保存到字段 {@code serverKeyPassword}。
     */
    public void setServerKeyPassword(String serverKeyPassword) {
        this.serverKeyPassword = serverKeyPassword;
    }

    /**
     * 返回字段 {@code serverTrustCertCollectionPath}。
     */
    @Parameter(key = SERVER_TRUST_CERT_COLLECTION_PATH)
    public String getServerTrustCertCollectionPath() {
        return serverTrustCertCollectionPath;
    }

    /**
     * 将 {@code serverTrustCertCollectionPath} 保存到字段 {@code serverTrustCertCollectionPath}。
     */
    public void setServerTrustCertCollectionPath(String serverTrustCertCollectionPath) {
        this.serverTrustCertCollectionPath = serverTrustCertCollectionPath;
    }

    /**
     * 返回字段 {@code clientKeyCertChainPath}。
     */
    @Parameter(key = CLIENT_KEY_CERT_CHAIN_PATH)
    public String getClientKeyCertChainPath() {
        return clientKeyCertChainPath;
    }

    /**
     * 将 {@code clientKeyCertChainPath} 保存到字段 {@code clientKeyCertChainPath}。
     */
    public void setClientKeyCertChainPath(String clientKeyCertChainPath) {
        this.clientKeyCertChainPath = clientKeyCertChainPath;
    }

    /**
     * 返回字段 {@code clientPrivateKeyPath}。
     */
    @Parameter(key = CLIENT_PRIVATE_KEY_PATH)
    public String getClientPrivateKeyPath() {
        return clientPrivateKeyPath;
    }

    /**
     * 将 {@code clientPrivateKeyPath} 保存到字段 {@code clientPrivateKeyPath}。
     */
    public void setClientPrivateKeyPath(String clientPrivateKeyPath) {
        this.clientPrivateKeyPath = clientPrivateKeyPath;
    }

    /**
     * 返回字段 {@code clientKeyPassword}。
     */
    @Parameter(key = CLIENT_KEY_PASSWORD)
    public String getClientKeyPassword() {
        return clientKeyPassword;
    }

    /**
     * 将 {@code clientKeyPassword} 保存到字段 {@code clientKeyPassword}。
     */
    public void setClientKeyPassword(String clientKeyPassword) {
        this.clientKeyPassword = clientKeyPassword;
    }

    /**
     * 返回字段 {@code clientTrustCertCollectionPath}。
     */
    @Parameter(key = CLIENT_TRUST_CERT_COLLECTION_PATH)
    public String getClientTrustCertCollectionPath() {
        return clientTrustCertCollectionPath;
    }

    /**
     * 将 {@code clientTrustCertCollectionPath} 保存到字段 {@code clientTrustCertCollectionPath}。
     */
    public void setClientTrustCertCollectionPath(String clientTrustCertCollectionPath) {
        this.clientTrustCertCollectionPath = clientTrustCertCollectionPath;
    }

    /**
     * 返回字段 {@code caAddress}。
     */
    public String getCaAddress() {
        return caAddress;
    }

    /**
     * 将 {@code caAddress} 保存到字段 {@code caAddress}。
     */
    public void setCaAddress(String caAddress) {
        this.caAddress = caAddress;
    }

    /**
     * 返回字段 {@code envType}。
     */
    public String getEnvType() {
        return envType;
    }

    /**
     * 将 {@code envType} 保存到字段 {@code envType}。
     */
    public void setEnvType(String envType) {
        this.envType = envType;
    }

    /**
     * 返回字段 {@code caCertPath}。
     */
    public String getCaCertPath() {
        return caCertPath;
    }

    /**
     * 将 {@code caCertPath} 保存到字段 {@code caCertPath}。
     */
    public void setCaCertPath(String caCertPath) {
        this.caCertPath = caCertPath;
    }

    /**
     * 返回字段 {@code oidcTokenPath}。
     */
    public String getOidcTokenPath() {
        return oidcTokenPath;
    }

    /**
     * 将 {@code oidcTokenPath} 保存到字段 {@code oidcTokenPath}。
     */
    public void setOidcTokenPath(String oidcTokenPath) {
        this.oidcTokenPath = oidcTokenPath;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getServerKeyCertChainPathStream() throws IOException {
        if (serverKeyCertChainPath != null) {
            serverKeyCertChainPathStream =
                    IOUtils.getURL(serverKeyCertChainPath).openStream();
        }
        return serverKeyCertChainPathStream;
    }

    /**
     * 将 {@code serverKeyCertChainPathStream} 保存到字段 {@code serverKeyCertChainPathStream}。
     */
    public void setServerKeyCertChainPathStream(InputStream serverKeyCertChainPathStream) {
        this.serverKeyCertChainPathStream = serverKeyCertChainPathStream;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getServerPrivateKeyPathStream() throws IOException {
        if (serverPrivateKeyPath != null) {
            serverPrivateKeyPathStream = IOUtils.getURL(serverPrivateKeyPath).openStream();
        }
        return serverPrivateKeyPathStream;
    }

    /**
     * 将 {@code serverPrivateKeyPathStream} 保存到字段 {@code serverPrivateKeyPathStream}。
     */
    public void setServerPrivateKeyPathStream(InputStream serverPrivateKeyPathStream) {
        this.serverPrivateKeyPathStream = serverPrivateKeyPathStream;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getServerTrustCertCollectionPathStream() throws IOException {
        if (serverTrustCertCollectionPath != null) {
            serverTrustCertCollectionPathStream =
                    IOUtils.getURL(serverTrustCertCollectionPath).openStream();
        }
        return serverTrustCertCollectionPathStream;
    }

    /**
     * 将 {@code serverTrustCertCollectionPathStream} 保存到字段 {@code serverTrustCertCollectionPathStream}。
     */
    public void setServerTrustCertCollectionPathStream(InputStream serverTrustCertCollectionPathStream) {
        this.serverTrustCertCollectionPathStream = serverTrustCertCollectionPathStream;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getClientKeyCertChainPathStream() throws IOException {
        if (clientKeyCertChainPath != null) {
            clientKeyCertChainPathStream =
                    IOUtils.getURL(clientKeyCertChainPath).openStream();
        }
        return clientKeyCertChainPathStream;
    }

    /**
     * 将 {@code clientKeyCertChainPathStream} 保存到字段 {@code clientKeyCertChainPathStream}。
     */
    public void setClientKeyCertChainPathStream(InputStream clientKeyCertChainPathStream) {
        this.clientKeyCertChainPathStream = clientKeyCertChainPathStream;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getClientPrivateKeyPathStream() throws IOException {
        if (clientPrivateKeyPath != null) {
            clientPrivateKeyPathStream = IOUtils.getURL(clientPrivateKeyPath).openStream();
        }
        return clientPrivateKeyPathStream;
    }

    /**
     * 将 {@code clientPrivateKeyPathStream} 保存到字段 {@code clientPrivateKeyPathStream}。
     */
    public void setClientPrivateKeyPathStream(InputStream clientPrivateKeyPathStream) {
        this.clientPrivateKeyPathStream = clientPrivateKeyPathStream;
    }

    /**
     * 相关处理委托给 {@code IOUtils.getURL}。
     */
    @Transient
    public InputStream getClientTrustCertCollectionPathStream() throws IOException {
        if (clientTrustCertCollectionPath != null) {
            clientTrustCertCollectionPathStream =
                    IOUtils.getURL(clientTrustCertCollectionPath).openStream();
        }
        return clientTrustCertCollectionPathStream;
    }

    /**
     * 将 {@code clientTrustCertCollectionPathStream} 保存到字段 {@code clientTrustCertCollectionPathStream}。
     */
    public void setClientTrustCertCollectionPathStream(InputStream clientTrustCertCollectionPathStream) {
        this.clientTrustCertCollectionPathStream = clientTrustCertCollectionPathStream;
    }
}
