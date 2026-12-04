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
package org.apache.dubbo.config.spring.api;

public interface MethodCallback {
    /**
     * 测试服务的 {@code oninvoke1} 契约。
     *
     * @param request 请求
     */
    void oninvoke1(String request);

    /**
     * 测试服务的 {@code onreturn1} 契约。
     *
     * @param response 响应
     * @param request 请求
     */
    void onreturn1(String response, String request);

    /**
     * 测试服务的 {@code onthrow1} 契约。
     *
     * @param request 请求
     */
    void onthrow1(Throwable ex, String request);

    /**
     * 测试服务的 {@code oninvoke2} 契约。
     *
     * @param request 请求
     */
    void oninvoke2(String request);

    /**
     * 测试服务的 {@code onreturn2} 契约。
     *
     * @param response 响应
     * @param request 请求
     */
    void onreturn2(String response, String request);

    /**
     * 测试服务的 {@code onthrow2} 契约。
     *
     * @param request 请求
     */
    void onthrow2(Throwable ex, String request);

    /**
     * 测试服务的 {@code getOnInvoke1} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnInvoke1();

    /**
     * 测试服务的 {@code getOnReturn1} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnReturn1();

    /**
     * 测试服务的 {@code getOnThrow1} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnThrow1();

    /**
     * 测试服务的 {@code getOnInvoke2} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnInvoke2();

    /**
     * 测试服务的 {@code getOnReturn2} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnReturn2();

    /**
     * 测试服务的 {@code getOnThrow2} 契约。调用方接收 {@code String} 类型的结果。
     */
    String getOnThrow2();
}
