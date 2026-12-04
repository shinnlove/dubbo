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
package org.apache.dubbo.remoting.http12;

/**
 * HTTP 消息与传输使用的枚举。可选值包括 {@code HTTP1}、{@code HTTP2}。
 */
public enum HttpVersion {
    HTTP1("http1", "HTTP/1.1"),
    HTTP2("http2", "HTTP/2.0");

    /** 版本。保存 {@link #getVersion} 返回的值。 */
    private final String version;

    /** 协议。保存 {@link #getProtocol} 返回的值。 */
    private final String protocol;

    /**
     * 构造时保存版本、协议。
     *
     * @param version 版本
     * @param protocol 协议
     */
    HttpVersion(String version, String protocol) {
        this.version = version;
        this.protocol = protocol;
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
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }
}
