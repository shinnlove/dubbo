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
package org.apache.dubbo.remoting.transport.netty4.ssl;

import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.ssl.AuthPolicy;
import org.apache.dubbo.common.ssl.Cert;
import org.apache.dubbo.common.ssl.ProviderCert;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Arrays;

import io.netty.handler.ssl.SslContext;

/**
 * Netty 4 传输中的 {@code TcpSslContextCache}。
 * 承接 {@link org.apache.dubbo.common.resource.Disposable} 的约定。
 * 主要处理入口为 {@code buildAndCache}。
 *
 * Retains the most recent TCP SSL context for each role within one application.
 *
 * @date 2026/11/29
 */
public final class TcpSslContextCache implements Disposable {

    /** 服务端。由 {@link #destroy} 更新的状态。 */
    private volatile Entry server;

    /** 客户端。由 {@link #destroy} 更新的状态。 */
    private volatile Entry client;

    /**
     * 读取服务端。内部调用 {@link #fingerprint}。
     *
     * @return 服务端
     */
    SslContext getServer(ProviderCert cert) {
        byte[] fingerprint = fingerprint(cert);
        Entry cached = server;
        return isCurrent(cached, fingerprint) ? cached.context : buildAndCache(cert, true);
    }

    /**
     * 读取客户端。内部调用 {@link #fingerprint}。
     *
     * @return 客户端
     */
    SslContext getClient(Cert cert) {
        byte[] fingerprint = fingerprint(cert);
        Entry cached = client;
        return isCurrent(cached, fingerprint) ? cached.context : buildAndCache(cert, false);
    }

    /**
     * {@code isCurrent(cached, fingerprint)} 成立时返回 {@code cached.context}。
     * 内部调用 {@link #copy}。
     *
     * @param source 来源
     */
    private synchronized SslContext buildAndCache(Cert source, boolean isServer) {
        byte[] chain = copy(source.getKeyCertChain());
        byte[] key = copy(source.getPrivateKey());
        byte[] trust = copy(source.getTrustCert());
        Cert snapshot = isServer
                ? new ProviderCert(chain, key, trust, source.getPassword(), ((ProviderCert) source).getAuthPolicy())
                : new Cert(chain, key, trust, source.getPassword());
        byte[] fingerprint = fingerprint(snapshot);
        Entry cached = isServer ? server : client;
        if (isCurrent(cached, fingerprint)) {
            return cached.context;
        }

        SslContext context = isServer
                ? SslContexts.buildServerSslContext((ProviderCert) snapshot)
                : SslContexts.buildClientSslContext(snapshot);
        Entry next = createEntry(context, fingerprint, chain, trust);
        if (isServer) {
            server = next;
        } else {
            client = next;
        }
        return context;
    }

    /**
     * 创建条目。相关处理委托给 {@code CertificateFactory.getInstance}。
     *
     * @param context 上下文
     * @param chain 链
     */
    static Entry createEntry(SslContext context, byte[] fingerprint, byte[] chain, byte[] trust) {
        long validFrom = Long.MIN_VALUE;
        long validUntil = Long.MAX_VALUE;
        try {
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            for (byte[] material : new byte[][] {chain, trust}) {
                if (material == null) {
                    continue;
                }
                for (Certificate certificate : factory.generateCertificates(new ByteArrayInputStream(material))) {
                    X509Certificate x509 = (X509Certificate) certificate;
                    validFrom = Math.max(validFrom, x509.getNotBefore().getTime());
                    validUntil = Math.min(validUntil, x509.getNotAfter().getTime());
                }
            }
        } catch (CertificateException e) {
            // If the context provider accepts input we cannot inspect, leave its context uncached.
            return null;
        }
        return new Entry(context, fingerprint, validFrom, validUntil);
    }

    /**
     * 内部调用 {@link #updateDigest}。
     */
    static byte[] fingerprint(Cert cert) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
        updateDigest(digest, cert.getKeyCertChain());
        updateDigest(digest, cert.getPrivateKey());
        updateDigest(digest, cert.getTrustCert());
        String password = cert.getPassword();
        updateDigest(digest, password == null ? null : password.getBytes(StandardCharsets.UTF_8));
        if (cert instanceof ProviderCert) {
            AuthPolicy policy = ((ProviderCert) cert).getAuthPolicy();
            digest.update((byte) (policy == null ? -1 : policy.ordinal()));
        }
        return digest.digest();
    }

    /**
     * 相关处理委托给 {@code digest.update}。
     *
     * @param value 值
     */
    private static void updateDigest(MessageDigest digest, byte[] value) {
        int size = value == null ? -1 : value.length;
        digest.update((byte) (size >>> 24));
        digest.update((byte) (size >>> 16));
        digest.update((byte) (size >>> 8));
        digest.update((byte) size);
        if (value != null) {
            digest.update(value);
        }
    }

    /**
     * 相关处理委托给 {@code value.clone}。
     *
     * @param value 值
     */
    private static byte[] copy(byte[] value) {
        return value == null ? null : value.clone();
    }

    /**
     * 判断当前条件是否成立。条目为空时返回 {@code false}。
     *
     * @param entry 条目
     * @return 条件是否成立
     */
    static boolean isCurrent(Entry entry, byte[] fingerprint) {
        if (entry == null) {
            return false;
        }
        return entry.isValid() && Arrays.equals(entry.fingerprint, fingerprint);
    }

    @Override
    public synchronized void destroy() {
        server = null;
        client = null;
    }

    /**
     * 保存Netty 4 传输所需的上下文、{@code fingerprint}、{@code validFrom}。
     */
    static final class Entry {
        /** 上下文。 */
        private final SslContext context;

        private final byte[] fingerprint;
        private final long validFrom;
        private final long validUntil;

        /**
         * 构造时保存上下文、{@code fingerprint}、{@code validFrom}。
         *
         * @param context 上下文
         */
        private Entry(SslContext context, byte[] fingerprint, long validFrom, long validUntil) {
            this.context = context;
            this.fingerprint = fingerprint;
            this.validFrom = validFrom;
            this.validUntil = validUntil;
        }

        /**
         * 判断有效条件是否成立。
         *
         * @return 条件是否成立
         */
        boolean isValid() {
            long now = System.currentTimeMillis();
            return now >= validFrom && now < validUntil;
        }
    }
}
