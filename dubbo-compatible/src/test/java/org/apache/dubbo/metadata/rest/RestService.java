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
package org.apache.dubbo.metadata.rest;

import java.util.Map;

/**
 * 供服务元数据测试使用的 {@code RestService}。可从 {@code param} 访问这个对象。
 *
 * An interface for REST service
 *
 * @since 2.7.6
 */
public interface RestService {

    /**
     * 测试服务的 {@code param} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param param 参数
     */
    String param(String param);

    /**
     * 测试服务的 {@code params} 契约。调用方接收 {@code String} 类型的结果。
     */
    String params(int a, String b);

    /**
     * 测试服务的 {@code headers} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param header 首部
     * @param param 参数
     */
    String headers(String header, String header2, Integer param);

    /**
     * 测试服务的 {@code pathVariables} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param param 参数
     */
    String pathVariables(String path1, String path2, String param);

    /**
     * 测试服务的 {@code form} 契约。调用方接收 {@code String} 类型的结果。
     */
    String form(String form);

    /**
     * 测试服务的 {@code requestBodyMap} 契约。调用方接收 {@code User} 类型的结果。
     *
     * @param data 数据
     * @param param 参数
     */
    User requestBodyMap(Map<String, Object> data, String param);

    /**
     * 测试服务的 {@code requestBodyUser} 契约。调用方接收 {@code Map<String, Object>} 类型的结果。
     */
    Map<String, Object> requestBodyUser(User user);
}
