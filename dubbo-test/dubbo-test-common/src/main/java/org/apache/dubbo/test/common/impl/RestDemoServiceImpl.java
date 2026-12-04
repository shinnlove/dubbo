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
package org.apache.dubbo.test.common.impl;

import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.test.common.api.RestDemoService;

import java.util.Map;

/**
 * 测试基础设施中的 {@code RestDemoServiceImpl}。
 * 承接 {@link org.apache.dubbo.test.common.api.RestDemoService} 的约定。
 */
public class RestDemoServiceImpl implements RestDemoService {
    /** 上下文的索引，映射类型为 {@code Map<String, Object>}。 */
    private static Map<String, Object> context;

    /** 由 {@link #sayHello} 更新，{@link #isCalled} 读取。 */
    private boolean called;

    /**
     * 将 {@code true} 保存到字段 {@code called}。
     *
     * @param name 名称
     */
    public String sayHello(String name) {
        called = true;
        return "Hello, " + name;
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
     * 将 {@code RpcContext.getServerAttachment().getObjectAttachments()} 保存到字段 {@code context}。
     *
     * @see org.apache.dubbo.test.common.api.RestDemoService#hello
     */
    @Override
    public Integer hello(Integer a, Integer b) {
        context = RpcContext.getServerAttachment().getObjectAttachments();
        return a + b;
    }

    @Override
    public String error() {
        throw new RuntimeException();
    }

    /**
     * 读取上下文。
     *
     * @return 调用附加信息
     */
    public static Map<String, Object> getAttachments() {
        return context;
    }

    /**
     * 读取远端应用名称。
     * 结果取自 {@code RpcContext.getServiceContext().getRemoteApplicationName()}。
     *
     * @see org.apache.dubbo.test.common.api.RestDemoService#getRemoteApplicationName
     */
    @Override
    public String getRemoteApplicationName() {
        return RpcContext.getServiceContext().getRemoteApplicationName();
    }
}
