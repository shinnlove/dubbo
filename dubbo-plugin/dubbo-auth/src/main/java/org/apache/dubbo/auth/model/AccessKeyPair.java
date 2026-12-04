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
package org.apache.dubbo.auth.model;

/**
 * 保存org.apache.dubbo.auth.model所需的访问键、{@code secretKey}、{@code consumerSide}。
 *
 * The model of AK/SK pair
 */
public class AccessKeyPair {
    /** 访问键。由 {@link #setAccessKey} 更新，{@link #getAccessKey} 读取。 */
    private String accessKey;

    /** 由 {@link #setSecretKey} 更新，{@link #getSecretKey} 读取。 */
    private String secretKey;

    /** 由 {@link #setConsumerSide} 更新，{@link #getConsumerSide} 读取。 */
    private String consumerSide;

    /** 由 {@link #setProviderSide} 更新，{@link #getProviderSide} 读取。 */
    private String providerSide;

    /** 由 {@link #setCreator} 更新，{@link #getCreator} 读取。 */
    private String creator;

    /** 选项。由 {@link #setOptions} 更新，{@link #getOptions} 读取。 */
    private String options;

    /**
     * 读取访问键。
     *
     * @return 访问键
     */
    public String getAccessKey() {
        return accessKey;
    }

    /**
     * 设置访问键。
     *
     * @param accessKey 访问键
     */
    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    /**
     * 返回字段 {@code secretKey}。
     */
    public String getSecretKey() {
        return secretKey;
    }

    /**
     * 将 {@code secretKey} 保存到字段 {@code secretKey}。
     */
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * 返回字段 {@code consumerSide}。
     */
    public String getConsumerSide() {
        return consumerSide;
    }

    /**
     * 将 {@code consumerSide} 保存到字段 {@code consumerSide}。
     */
    public void setConsumerSide(String consumerSide) {
        this.consumerSide = consumerSide;
    }

    /**
     * 返回字段 {@code providerSide}。
     */
    public String getProviderSide() {
        return providerSide;
    }

    /**
     * 将 {@code providerSide} 保存到字段 {@code providerSide}。
     */
    public void setProviderSide(String providerSide) {
        this.providerSide = providerSide;
    }

    /**
     * 返回字段 {@code creator}。
     */
    public String getCreator() {
        return creator;
    }

    /**
     * 将 {@code creator} 保存到字段 {@code creator}。
     */
    public void setCreator(String creator) {
        this.creator = creator;
    }

    /**
     * 读取选项。
     *
     * @return 选项
     */
    public String getOptions() {
        return options;
    }

    /**
     * 设置选项。
     *
     * @param options 选项
     */
    public void setOptions(String options) {
        this.options = options;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "AccessKeyPair{" + "accessKey='"
                + accessKey + '\'' + ", secretKey='"
                + secretKey + '\'' + ", consumerSide='"
                + consumerSide + '\'' + ", providerSide='"
                + providerSide + '\'' + ", creator='"
                + creator + '\'' + ", options='"
                + options + '\'' + '}';
    }
}
