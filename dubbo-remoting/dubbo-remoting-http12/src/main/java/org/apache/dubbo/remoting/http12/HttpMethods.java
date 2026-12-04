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

import java.nio.charset.StandardCharsets;

/**
 * HTTP 消息与传输使用的枚举。可选值包括 {@code GET}、{@code HEAD}、{@code POST}、{@code PUT}。
 */
public enum HttpMethods {
    GET,
    HEAD,
    POST,
    PUT,
    PATCH,
    DELETE,
    OPTIONS,
    TRACE;

    public static final byte[][] HTTP_METHODS_BYTES;

    static {
        HttpMethods[] methods = values();
        int len = methods.length;
        HTTP_METHODS_BYTES = new byte[len][];
        for (int i = 0; i < len; i++) {
            HTTP_METHODS_BYTES[i] = methods[i].name().getBytes(StandardCharsets.ISO_8859_1);
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code name().equals(name)}。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    public boolean is(String name) {
        return name().equals(name);
    }

    /**
     * 检查当前状态。判定条件为 {@code this == POST || this == PUT || this == PATCH}。
     *
     * @return 条件是否成立
     */
    public boolean supportBody() {
        return this == POST || this == PUT || this == PATCH;
    }

    /**
     * {@code name == GET.name()} 成立时返回 {@code GET}。相关处理委托给 {@code GET.name}。
     *
     * @param name 名称
     */
    @SuppressWarnings("StringEquality")
    public static HttpMethods of(String name) {
        // fast-path
        if (name == GET.name()) {
            return GET;
        } else if (name == POST.name()) {
            return POST;
        }
        return valueOf(name);
    }

    /**
     * 检查当前状态。判定条件为 {@code GET.name().equals(name)}。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    public static boolean isGet(String name) {
        return GET.name().equals(name);
    }

    /**
     * 检查当前状态。判定条件为 {@code POST.name().equals(name)}。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    public static boolean isPost(String name) {
        return POST.name().equals(name);
    }

    /**
     * 检查当前状态。判定条件为 {@code name.charAt(0) == 'P'}。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    public static boolean supportBody(String name) {
        return name.charAt(0) == 'P';
    }
}
