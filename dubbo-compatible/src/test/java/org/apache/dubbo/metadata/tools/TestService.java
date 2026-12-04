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
package org.apache.dubbo.metadata.tools;

import org.apache.dubbo.metadata.annotation.processing.model.Model;

import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;

import java.util.concurrent.TimeUnit;

/**
 * 供服务元数据测试使用的 {@code TestService}。可从 {@code echo} 访问这个对象。
 *
 * Test Service
 *
 * @since 2.7.6
 */
@Path("/echo")
public interface TestService {

    /**
     * 测试服务的 {@code echo} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param message 消息
     */
    @GET
    <T> String echo(@PathParam("message") @DefaultValue("mercyblitz") String message);

    /**
     * 测试服务的 {@code model} 契约。调用方接收 {@code Model} 类型的结果。
     *
     * @param model 模型
     */
    @POST
    Model model(@PathParam("model") Model model);

    // Test primitive
    /**
     * 测试服务的 {@code testPrimitive} 契约。调用方接收 {@code String} 类型的结果。
     */
    @PUT
    String testPrimitive(boolean z, int i);

    // Test enumeration
    /**
     * 测试服务的 {@code testEnum} 契约。调用方接收 {@code Model} 类型的结果。
     */
    @PUT
    Model testEnum(TimeUnit timeUnit);

    // Test Array
    /**
     * 测试服务的 {@code testArray} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param intArray 整数数组
     * @param modelArray 模型数组
     */
    @GET
    String testArray(String[] strArray, int[] intArray, Model[] modelArray);
}
