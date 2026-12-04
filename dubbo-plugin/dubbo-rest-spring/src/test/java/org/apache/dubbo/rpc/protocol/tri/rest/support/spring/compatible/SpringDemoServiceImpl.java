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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring.compatible;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.RpcContext;

import java.util.List;
import java.util.Map;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * 测试使用的 {@code SpringDemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.support.spring.compatible.SpringRestDemoService} 作为协作契约。
 */
@CrossOrigin
public class SpringDemoServiceImpl implements SpringRestDemoService {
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
     * 返回字段 {@code called}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isCalled() {
        return called;
    }

    /**
     * 结果取自 {@code user.getName()}。
     */
    @Override
    public String testFormBody(User user) {
        return user.getName();
    }

    /**
     * 结果取自 {@code map.get("form")}。
     *
     * @param map 映射表
     */
    @Override
    public List<String> testFormMapBody(LinkedMultiValueMap map) {
        return map.get("form");
    }

    /**
     * 返回路径中使用 {@code header} 作为结果。
     *
     * @param header 首部
     */
    @Override
    public String testHeader(String header) {
        return header;
    }

    /**
     * 结果取自 {@code String.valueOf(header)}。
     *
     * @param header 首部
     */
    @Override
    public String testHeaderInt(int header) {
        return String.valueOf(header);
    }

    /**
     * 将 {@code RpcContext.getServerAttachment().getObjectAttachments()} 保存到字段 {@code context}。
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
     * 处理错误。该实现固定返回 {@code "ok"}。
     *
     * @param request 请求
     */
    @ExceptionHandler(RuntimeException.class)
    public String onError(HttpRequest request, Throwable t) {
        return "ok";
    }

    /**
     * 该实现固定返回 {@code "ok1"}。
     */
    @ExceptionHandler(Exception.class)
    public String onError1() {
        return "ok1";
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
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    @Override
    public int primitiveInt(int a, int b) {
        return a + b;
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    @Override
    public long primitiveLong(long a, Long b) {
        return a + b;
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    @Override
    public long primitiveByte(byte a, Long b) {
        return a + b;
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    @Override
    public long primitiveShort(short a, Long b, int c) {
        return a + b;
    }
}
