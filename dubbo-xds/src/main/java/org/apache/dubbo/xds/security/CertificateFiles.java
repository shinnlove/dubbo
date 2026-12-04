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

import org.apache.dubbo.xds.bootstrap.Bootstrapper.CertificateProviderInfo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;

/**
 * 保存xDS 配置与流量管理所需的{@code certificate}、{@code privateKey}、{@code roots}。
 * 相关操作从 {@code read} 进入。
 *
 * Validated snapshots tolerate non-atomic agent file updates without publishing a mismatched key pair.
 */
public final class CertificateFiles {
    private static final int MAX_FILE_BYTES = 1024 * 1024;
    private final Path certificate;
    private final Path privateKey;
    private final Path roots;
    private volatile Material material;

    /** 末项错误。保存 {@link #getLastError} 返回的值。 */
    private volatile String lastError;

    private byte[] fingerprint;
    private Long identityNotBeforeMillis;
    private Long identityNotAfterMillis;
    private Long lastSuccessfulRefreshMillis;

    /**
     * 使用提供者 创建 {@code CertificateFiles}。
     *
     * @param provider 提供者
     */
    CertificateFiles(CertificateProviderInfo provider) {
        certificate = path(provider, "certificate_file");
        privateKey = path(provider, "private_key_file");
        roots = path(provider, "ca_certificate_file");
    }

    /**
     * 相关处理委托给 {@code provider.getConfig}。
     *
     * @param provider 提供者
     * @param key 键
     */
    private static Path path(CertificateProviderInfo provider, String key) {
        return provider.getConfig().containsFields(key)
                ? Paths.get(provider.getConfig().getFieldsOrThrow(key).getStringValue())
                : null;
    }

    /**
     * 内部调用 {@link #read}。
     *
     * @return 条件是否成立
     */
    synchronized boolean refresh() {
        try {
            byte[] chain = read(certificate);
            byte[] key = read(privateKey);
            byte[] trust = read(roots);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (byte[] bytes : new byte[][] {chain, key, trust}) {
                if (bytes != null) {
                    digest.update(bytes);
                }
            }
            byte[] next = digest.digest();
            if (Arrays.equals(next, fingerprint)) {
                checkValidity(material);
                lastError = null;
                return false;
            }
            X509Certificate leaf = null;
            if (chain != null) {
                leaf = (X509Certificate)
                        CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(chain));
                leaf.checkValidity();
                key = validatePair(leaf, key);
            }
            if (trust != null) {
                Collection<? extends Certificate> authorities =
                        CertificateFactory.getInstance("X.509").generateCertificates(new ByteArrayInputStream(trust));
                if (authorities.isEmpty()) {
                    throw new IOException("CA bundle is empty");
                }
            }
            material = new Material(chain, key, trust, leaf, hex(next));
            identityNotBeforeMillis = leaf == null ? null : leaf.getNotBefore().getTime();
            identityNotAfterMillis = leaf == null ? null : leaf.getNotAfter().getTime();
            lastSuccessfulRefreshMillis = System.currentTimeMillis();
            fingerprint = next;
            lastError = null;
            return true;
        } catch (Exception error) {
            lastError = error.getClass().getSimpleName();
            // Retain only a still-valid, previously coherent snapshot.
            try {
                checkValidity(material);
            } catch (Exception invalid) {
                material = null;
            }
            return false;
        }
    }

    /**
     * 结果为空时抛出 {@code IllegalStateException}。内部调用 {@link #checkValidity}。
     */
    public Material current() {
        Material result = material;
        if (result == null) {
            throw new IllegalStateException("Certificate files have no valid snapshot: " + lastError);
        }
        try {
            checkValidity(result);
        } catch (Exception expired) {
            throw new IllegalStateException("Certificate snapshot has expired", expired);
        }
        return result;
    }

    /**
     * 读取末项错误。
     *
     * @return 末项错误
     */
    public String getLastError() {
        return lastError;
    }

    /**
     * 构造 {@code Status} 并返回给调用方。
     *
     * Observes accepted material only; does not read files or expose paths, identity or key-derived hashes.
     */
    public synchronized Status inspect() {
        long now = System.currentTimeMillis();
        Status.State state;
        if (material == null) {
            state = lastError == null ? Status.State.NOT_LOADED : Status.State.UNAVAILABLE;
        } else if (identityNotAfterMillis != null && now > identityNotAfterMillis) {
            state = Status.State.EXPIRED;
        } else if (identityNotBeforeMillis != null && now < identityNotBeforeMillis) {
            state = Status.State.NOT_YET_VALID;
        } else {
            state = Status.State.READY;
        }
        return new Status(
                state, now, identityNotBeforeMillis, identityNotAfterMillis, lastSuccessfulRefreshMillis, lastError);
    }

    /**
     * 保存xDS 配置与流量管理所需的状态、{@code observedAtMillis}、{@code identityNotBeforeMillis}。
     */
    public static final class Status {
        /**
         * xDS 配置与流量管理使用的枚举。
         * 可选值包括 {@code NOT_LOADED}、{@code READY}、{@code EXPIRED}、{@code NOT_YET_VALID}。
         */
        public enum State {
            NOT_LOADED,
            READY,
            EXPIRED,
            NOT_YET_VALID,
            UNAVAILABLE
        }

        /** 状态。保存 {@link #getState} 返回的值。 */
        private final State state;

        /** 保存 {@link #getObservedAtMillis} 返回的值。 */
        private final long observedAtMillis;

        /** 保存 {@link #getIdentityNotBeforeMillis} 返回的值。 */
        private final Long identityNotBeforeMillis;

        /** 保存 {@link #getIdentityNotAfterMillis} 返回的值。 */
        private final Long identityNotAfterMillis;

        /** 保存 {@link #getLastSuccessfulRefreshMillis} 返回的值。 */
        private final Long lastSuccessfulRefreshMillis;

        /** 末项刷新错误。保存 {@link #getLastRefreshError} 返回的值。 */
        private final String lastRefreshError;

        /**
         * 构造时保存状态、{@code observedAtMillis}、{@code identityNotBeforeMillis}。
         */
        private Status(
                State state,
                long observedAtMillis,
                Long identityNotBeforeMillis,
                Long identityNotAfterMillis,
                Long lastSuccessfulRefreshMillis,
                String lastRefreshError) {
            this.state = state;
            this.observedAtMillis = observedAtMillis;
            this.identityNotBeforeMillis = identityNotBeforeMillis;
            this.identityNotAfterMillis = identityNotAfterMillis;
            this.lastSuccessfulRefreshMillis = lastSuccessfulRefreshMillis;
            this.lastRefreshError = lastRefreshError;
        }

        /**
         * 读取状态。
         *
         * @return 状态
         */
        public State getState() {
            return state;
        }

        /**
         * 返回字段 {@code observedAtMillis}。
         */
        public long getObservedAtMillis() {
            return observedAtMillis;
        }

        /**
         * 返回字段 {@code identityNotBeforeMillis}。
         *
         * Last accepted leaf validity; null for a roots-only or never-loaded provider.
         */
        public Long getIdentityNotBeforeMillis() {
            return identityNotBeforeMillis;
        }

        /**
         * 返回字段 {@code identityNotAfterMillis}。
         */
        public Long getIdentityNotAfterMillis() {
            return identityNotAfterMillis;
        }

        /**
         * 返回字段 {@code lastSuccessfulRefreshMillis}。
         *
         * Time when changed coherent material was accepted, not the last unchanged poll.
         */
        public Long getLastSuccessfulRefreshMillis() {
            return lastSuccessfulRefreshMillis;
        }

        /**
         * 读取末项刷新错误。
         *
         * @return 末项刷新错误
         */
        public String getLastRefreshError() {
            return lastRefreshError;
        }

        /**
         * 新建并返回 {@code Status}。
         */
        static Status notLoaded() {
            return new Status(State.NOT_LOADED, System.currentTimeMillis(), null, null, null, null);
        }
    }

    /**
     * 值为空时抛出 {@code IOException}。相关处理委托给 {@code value.leaf.checkValidity}。
     *
     * @param value 值
     */
    private static void checkValidity(Material value) throws Exception {
        if (value == null) {
            throw new IOException("No certificate material");
        }
        if (value.leaf != null) {
            value.leaf.checkValidity();
        }
    }

    /**
     * 路径为空时返回 {@code null}。相关处理委托给 {@code output.write}。
     *
     * @param path 路径
     */
    private static byte[] read(Path path) throws IOException {
        if (path == null) {
            return null;
        }
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (InputStream input = Files.newInputStream(path)) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > MAX_FILE_BYTES) {
                    throw new IOException("Certificate file exceeds size limit");
                }
                output.write(buffer, 0, count);
            }
        }
        byte[] content = output.toByteArray();
        if (content.length == 0 || content.length > MAX_FILE_BYTES) {
            throw new IOException("Invalid certificate file size");
        }
        return content;
    }

    /**
     * {@code pem}为空时抛出 {@code IOException}。内部调用 {@link #der}。
     */
    private static byte[] validatePair(X509Certificate leaf, byte[] pem) throws Exception {
        if (pem == null) {
            throw new IOException("Missing private key");
        }
        String text = new String(pem, StandardCharsets.US_ASCII);
        boolean pkcs1 = text.contains("-----BEGIN RSA PRIVATE KEY-----");
        String begin = pkcs1 ? "-----BEGIN RSA PRIVATE KEY-----" : "-----BEGIN PRIVATE KEY-----";
        String end = pkcs1 ? "-----END RSA PRIVATE KEY-----" : "-----END PRIVATE KEY-----";
        int start = text.indexOf(begin);
        int stop = text.indexOf(end);
        if (start < 0 || stop < start) {
            throw new IOException("Unsupported private key encoding");
        }
        byte[] der = Base64.getMimeDecoder().decode(text.substring(start + begin.length(), stop));
        if (pkcs1) {
            byte[] rsaAlgorithm = new byte[] {
                0x30,
                0x0d,
                0x06,
                0x09,
                0x2a,
                (byte) 0x86,
                0x48,
                (byte) 0x86,
                (byte) 0xf7,
                0x0d,
                0x01,
                0x01,
                0x01,
                0x05,
                0x00
            };
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            body.write(new byte[] {0x02, 0x01, 0x00});
            body.write(rsaAlgorithm);
            body.write(der(0x04, der));
            der = der(0x30, body.toByteArray());
        }
        String algorithm = leaf.getPublicKey().getAlgorithm();
        PrivateKey key = KeyFactory.getInstance(algorithm).generatePrivate(new PKCS8EncodedKeySpec(der));
        String signatureAlgorithm;
        switch (algorithm) {
            case "RSA":
                signatureAlgorithm = "SHA256withRSA";
                break;
            case "EC":
                signatureAlgorithm = "SHA256withECDSA";
                break;
            case "DSA":
                signatureAlgorithm = "SHA256withDSA";
                break;
            case "Ed25519":
                signatureAlgorithm = "Ed25519";
                break;
            default:
                throw new IOException("Unsupported certificate key algorithm");
        }
        byte[] challenge = "dubbo-xds-key-pair-validation".getBytes(StandardCharsets.US_ASCII);
        Signature signature = Signature.getInstance(signatureAlgorithm);
        signature.initSign(key);
        signature.update(challenge);
        byte[] signed = signature.sign();
        signature.initVerify(leaf.getPublicKey());
        signature.update(challenge);
        if (!signature.verify(signed)) {
            throw new IOException("Certificate and private key do not match");
        }
        // Netty's JDK key parser expects PKCS#8, including when the agent supplied PKCS#1 RSA.
        return ("-----BEGIN PRIVATE KEY-----\n"
                        + Base64.getMimeEncoder(64, new byte[] {'\n'}).encodeToString(der)
                        + "\n-----END PRIVATE KEY-----\n")
                .getBytes(StandardCharsets.US_ASCII);
    }

    /**
     * 相关处理委托给 {@code result.write}。
     *
     * @param tag 标签
     * @param value 值
     */
    private static byte[] der(int tag, byte[] value) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        result.write(tag);
        if (value.length < 128) {
            result.write(value.length);
        } else {
            int lengthBytes = (32 - Integer.numberOfLeadingZeros(value.length) + 7) / 8;
            result.write(0x80 | lengthBytes);
            for (int i = lengthBytes - 1; i >= 0; i--) {
                result.write(value.length >>> (8 * i));
            }
        }
        result.write(value);
        return result.toByteArray();
    }

    /**
     * 相关处理委托给 {@code text.append}。
     *
     * @param bytes 字节数据
     */
    static String hex(byte[] bytes) {
        StringBuilder text = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) {
            text.append(Character.forDigit((value >> 4) & 15, 16)).append(Character.forDigit(value & 15, 16));
        }
        return text.toString();
    }

    /**
     * 保存xDS 配置与流量管理所需的链、键、{@code roots}。
     */
    public static final class Material {
        /** 链。 */
        final byte[] chain;

        /** 键。 */
        final byte[] key;

        final byte[] roots;
        final X509Certificate leaf;

        /** 保存 {@link #getFingerprint} 返回的值。 */
        private final String fingerprint;

        /**
         * 构造时保存链、键、{@code roots}。
         *
         * @param chain 链
         * @param key 键
         */
        Material(byte[] chain, byte[] key, byte[] roots, X509Certificate leaf, String fingerprint) {
            this.chain = chain;
            this.key = key;
            this.roots = roots;
            this.leaf = leaf;
            this.fingerprint = fingerprint;
        }

        /**
         * 返回字段 {@code fingerprint}。
         */
        public String getFingerprint() {
            return fingerprint;
        }
    }
}
