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
package com.alibaba.dubbo.config;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.RegistryConfig}。
 */
@Deprecated
public class RegistryConfig extends org.apache.dubbo.config.RegistryConfig {

    public RegistryConfig() {}

    /**
     * 将 {@code address} 传给父类构造器。
     *
     * @param address 地址
     */
    public RegistryConfig(String address) {
        super(address);
    }

    /**
     * 将 {@code address, protocol} 传给父类构造器。
     *
     * @param address 地址
     * @param protocol 协议
     */
    public RegistryConfig(String address, String protocol) {
        super(address, protocol);
    }
}
