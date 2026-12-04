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
package org.apache.dubbo.remoting.http12.exception;

import org.apache.dubbo.remoting.http12.HttpStatus;

/**
 * HTTP 消息与传输中的 {@code HttpRequestTimeout}。
 * 承接 {@link org.apache.dubbo.remoting.http12.exception.HttpStatusException} 的约定。
 */
public class HttpRequestTimeout extends HttpStatusException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 保存 {@link #getSide} 返回的值。 */
    private final String side;

    /**
     * 构造时保存{@code side}。
     */
    private HttpRequestTimeout(String side) {
        super(HttpStatus.REQUEST_TIMEOUT.getCode());
        this.side = side;
    }

    /**
     * 返回字段 {@code side}。
     */
    public String getSide() {
        return side;
    }

    /**
     * 新建并返回 {@code HttpRequestTimeout}。
     */
    public static HttpRequestTimeout serverSide() {
        return new HttpRequestTimeout("server");
    }

    /**
     * 新建并返回 {@code HttpRequestTimeout}。
     */
    public static HttpRequestTimeout clientSide() {
        return new HttpRequestTimeout("client");
    }
}
