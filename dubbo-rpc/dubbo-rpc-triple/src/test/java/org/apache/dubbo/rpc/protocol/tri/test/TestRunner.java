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
package org.apache.dubbo.rpc.protocol.tri.test;

import java.util.List;

public interface TestRunner {

    /**
     * 测试服务的 {@code run} 契约。调用方接收 {@code TestResponse} 类型的结果。
     *
     * @param request 请求
     */
    TestResponse run(TestRequest request);

    /**
     * 测试服务的 {@code run} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T run(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code get} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T get(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code get} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param request 请求
     */
    String get(TestRequest request);

    /**
     * 测试服务的 {@code get} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param path 路径
     * @param type 类型
     */
    <T> T get(String path, Class<T> type);

    /**
     * 测试服务的 {@code gets} 契约。调用方接收 {@code List<T>} 类型的结果。
     *
     * @param path 路径
     * @param type 类型
     */
    <T> List<T> gets(String path, Class<T> type);

    /**
     * 测试服务的 {@code get} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param path 路径
     */
    String get(String path);

    /**
     * 测试服务的 {@code gets} 契约。调用方接收 {@code List<String>} 类型的结果。
     *
     * @param path 路径
     */
    List<String> gets(String path);

    /**
     * 测试服务的 {@code post} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T post(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code post} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param request 请求
     */
    String post(TestRequest request);

    /**
     * 测试服务的 {@code post} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    <T> T post(String path, Object body, Class<T> type);

    /**
     * 测试服务的 {@code posts} 契约。调用方接收 {@code List<T>} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    <T> List<T> posts(String path, Object body, Class<T> type);

    /**
     * 测试服务的 {@code post} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     */
    String post(String path, Object body);

    /**
     * 测试服务的 {@code posts} 契约。调用方接收 {@code List<String>} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     */
    List<String> posts(String path, Object body);

    /**
     * 测试服务的 {@code put} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T put(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code put} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param request 请求
     */
    String put(TestRequest request);

    /**
     * 测试服务的 {@code put} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    <T> T put(String path, Object body, Class<T> type);

    /**
     * 测试服务的 {@code put} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     */
    String put(String path, Object body);

    /**
     * 测试服务的 {@code patch} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T patch(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code patch} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param request 请求
     */
    String patch(TestRequest request);

    /**
     * 测试服务的 {@code patch} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     * @param type 类型
     */
    <T> T patch(String path, Object body, Class<T> type);

    /**
     * 测试服务的 {@code patch} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param path 路径
     * @param body 消息体
     */
    String patch(String path, Object body);

    /**
     * 测试服务的 {@code delete} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param request 请求
     * @param type 类型
     */
    <T> T delete(TestRequest request, Class<T> type);

    /**
     * 测试服务的 {@code delete} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param request 请求
     */
    String delete(TestRequest request);

    /**
     * 测试服务的 {@code delete} 契约。调用方接收 {@code T} 类型的结果。
     *
     * @param path 路径
     * @param type 类型
     */
    <T> T delete(String path, Class<T> type);

    /**
     * 测试服务的 {@code delete} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param path 路径
     */
    String delete(String path);

    /**
     * 测试服务的 {@code destroy} 契约。
     */
    void destroy();
}
