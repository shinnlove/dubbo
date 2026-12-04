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

/**
 * Dubbo 公共组件中的 {@code ProviderCert}。
 * 承接 {@link org.apache.dubbo.common.ssl.Cert} 的约定。
 */
public class ProviderCert extends Cert {
    /** 保存 {@link #getAuthPolicy} 返回的值。 */
    private final AuthPolicy authPolicy;

    /**
     * 构造时保存{@code authPolicy}。
     */
    public ProviderCert(byte[] keyCertChain, byte[] privateKey, byte[] trustCert, AuthPolicy authPolicy) {
        super(keyCertChain, privateKey, trustCert);
        this.authPolicy = authPolicy;
    }

    /**
     * 构造时保存{@code authPolicy}。
     */
    public ProviderCert(
            byte[] keyCertChain, byte[] privateKey, byte[] trustCert, String password, AuthPolicy authPolicy) {
        super(keyCertChain, privateKey, trustCert, password);
        this.authPolicy = authPolicy;
    }

    /**
     * 返回字段 {@code authPolicy}。
     */
    public AuthPolicy getAuthPolicy() {
        return authPolicy;
    }
}
