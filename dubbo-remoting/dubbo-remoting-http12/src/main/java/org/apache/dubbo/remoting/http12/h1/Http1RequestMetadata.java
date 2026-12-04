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
import org.apache.dubbo.remoting.http12.RequestMetadata;

/**
 * HTTP 消息与传输中的 {@code Http1RequestMetadata}。
 * 承接 {@link org.apache.dubbo.remoting.http12.RequestMetadata} 的约定。
 */
public final class Http1RequestMetadata implements RequestMetadata {

    /** 首部集合。保存 {@link #headers} 返回的值。 */
    private final HttpHeaders headers;

    /** 方法。保存 {@link #method} 返回的值。 */
    private final String method;

    /** 路径。保存 {@link #path} 返回的值。 */
    private final String path;

    /**
     * 构造时保存首部集合、方法、路径。
     *
     * @param headers 首部集合
     * @param method 方法
     * @param path 路径
     */
    public Http1RequestMetadata(HttpHeaders headers, String method, String path) {
        this.headers = headers;
        this.method = method;
        this.path = path;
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

    /**
     * 读取方法。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#method
     */
    @Override
    public String method() {
        return method;
    }

    /**
     * 读取路径。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#path
     */
    @Override
    public String path() {
        return path;
    }
}
