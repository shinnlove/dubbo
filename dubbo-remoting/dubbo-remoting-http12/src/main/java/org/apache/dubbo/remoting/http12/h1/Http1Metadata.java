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
package org.apache.dubbo.remoting.http12.h1;

import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpMetadata;

/**
 * HTTP 消息与传输中的 {@code Http1Metadata}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpMetadata} 的约定。
 */
public final class Http1Metadata implements HttpMetadata {

    /** 首部集合。保存 {@link #headers} 返回的值。 */
    private final HttpHeaders headers;

    /**
     * 构造时保存首部集合。
     *
     * @param headers 首部集合
     */
    public Http1Metadata(HttpHeaders headers) {
        this.headers = headers;
    }

    /**
     * 读取首部集合。
     *
     * @see org.apache.dubbo.remoting.http12.HttpMetadata#headers
     */
    @Override
    public HttpHeaders headers() {
        return headers;
    }
}
