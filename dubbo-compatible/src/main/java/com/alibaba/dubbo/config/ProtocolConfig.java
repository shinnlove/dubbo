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
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.ProtocolConfig}。
 */
@Deprecated
public class ProtocolConfig extends org.apache.dubbo.config.ProtocolConfig {

    public ProtocolConfig() {}

    /**
     * 将 {@code name} 传给父类构造器。
     *
     * @param name 名称
     */
    public ProtocolConfig(String name) {
        super(name);
    }

    /**
     * 将 {@code name, port} 传给父类构造器。
     *
     * @param name 名称
     * @param port 端口
     */
    public ProtocolConfig(String name, int port) {
        super(name, port);
    }

    /**
     * 合并协议。具体调用 {@code super.mergeProtocol(sourceConfig)}。
     *
     * @param sourceConfig 来源配置
     */
    public void mergeProtocol(ProtocolConfig sourceConfig) {
        super.mergeProtocol(sourceConfig);
    }
}
