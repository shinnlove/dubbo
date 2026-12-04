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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest;

import org.apache.dubbo.rpc.RpcContext;

import javax.ws.rs.core.Response;

import java.util.HashMap;
import java.util.Map;

import org.jboss.resteasy.specimpl.BuiltResponse;

/**
 * 测试使用的 {@code RestDemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest.RestDemoService} 作为协作契约。
 */
public class RestDemoServiceImpl implements RestDemoService {
    /** 由 {@link #hello} 更新，{@link #getAttachments} 读取。 */
    private static Map<String, Object> context;

    /** 由 {@link #sayHello} 更新，{@link #isCalled} 读取。 */
    private boolean called;

    /**
     * 将 {@code true} 保存到字段 {@code called}。
     *
     * @param name 名称
     */
    @Override
    public String sayHello(String name) {
        called = true;
        return "Hello, " + name;
    }

    /**
     * 返回路径中使用 {@code number} 作为结果。
     *
     * @param number 数值
     */
    @Override
    public Long testFormBody(Long number) {
        return number;
    }

    /**
     * 返回字段 {@code called}。
     *
     * @return 条件是否成立
     */
    public boolean isCalled() {
        return called;
    }

    /**
     * 返回路径中使用 {@code uid} 作为结果。
     */
    @Override
    public String deleteUserByUid(String uid) {
        return uid;
    }

    /**
     * 将 {@code RpcContext.getServerAttachment().getObjectAttachments()} 保存到字段 {@code context}。
     */
    @Override
    public Integer hello(Integer a, Integer b) {
        context = RpcContext.getServerAttachment().getObjectAttachments();
        return a + b;
    }

    /**
     * 通过 {@code content} 记录键值映射。
     *
     * @param id 标识
     */
    @Override
    public Response findUserById(Integer id) {
        Map<String, Object> content = new HashMap<>();
        content.put("username", "jack");
        content.put("id", id);

        return BuiltResponse.ok(content).build();
    }

    @Override
    public String error() {
        throw new RuntimeException();
    }

    /**
     * 结果取自 {@code Response.status(300).entity("deleted").build()}。
     */
    @Override
    public Response deleteUserById(String uid) {
        return Response.status(300).entity("deleted").build();
    }

    /**
     * 读取上下文。
     *
     * @return 调用附加信息
     */
    public static Map<String, Object> getAttachments() {
        return context;
    }
}
