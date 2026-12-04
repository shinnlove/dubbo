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

/**
 * 保存org.apache.dubbo.security.cert所需的{@code privateKey}、{@code certificate}、{@code trustCerts}。
 */
public class CertPair {
    /** 保存 {@link #getPrivateKey} 返回的值。 */
    private final String privateKey;

    /** 保存 {@link #getCertificate} 返回的值。 */
    private final String certificate;

    /** 保存 {@link #getTrustCerts} 返回的值。 */
    private final String trustCerts;

    /** 保存 {@link #getExpireTime} 返回的值。 */
    private final long expireTime;

    /**
     * 构造时保存{@code privateKey}、{@code certificate}、{@code trustCerts}。
     */
    public CertPair(String privateKey, String certificate, String trustCerts, long expireTime) {
        this.privateKey = privateKey;
        this.certificate = certificate;
        this.trustCerts = trustCerts;
        this.expireTime = expireTime;
    }

    /**
     * 返回字段 {@code privateKey}。
     */
    public String getPrivateKey() {
        return privateKey;
    }

    /**
     * 返回字段 {@code certificate}。
     */
    public String getCertificate() {
        return certificate;
    }

    /**
     * 返回字段 {@code trustCerts}。
     */
    public String getTrustCerts() {
        return trustCerts;
    }

    /**
     * 返回字段 {@code expireTime}。
     */
    public long getExpireTime() {
        return expireTime;
    }

    /**
     * 检查当前状态。判定条件为 {@code System.currentTimeMillis() > expireTime}。
     *
     * @return 条件是否成立
     */
    public boolean isExpire() {
        return System.currentTimeMillis() > expireTime;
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
        CertPair certPair = (CertPair) o;
        return expireTime == certPair.expireTime
                && Objects.equals(privateKey, certPair.privateKey)
                && Objects.equals(certificate, certPair.certificate)
                && Objects.equals(trustCerts, certPair.trustCerts);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(privateKey, certificate, trustCerts, expireTime)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(privateKey, certificate, trustCerts, expireTime);
    }
}
