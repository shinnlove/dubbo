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

import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.User;

import java.util.Map;

/**
 * 测试使用的 {@code AnotherUserRestServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest.AnotherUserRestService} 作为协作契约。
 */
public class AnotherUserRestServiceImpl implements AnotherUserRestService {

    /**
     * 相关处理委托给 {@code user.setId}。
     *
     * @param id 标识
     */
    @Override
    public User getUser(Long id) {

        User user = new User();
        user.setId(id);
        return user;
    }

    /**
     * 新建并返回 {@code RegistrationResult}。
     */
    @Override
    public RegistrationResult registerUser(User user) {
        return new RegistrationResult(user.getId());
    }

    /**
     * 读取上下文。该实现固定返回 {@code "context"}。
     *
     * @return 上下文
     */
    @Override
    public String getContext() {

        return "context";
    }

    /**
     * 返回路径中使用 {@code bytes} 作为结果。
     *
     * @param bytes 字节数据
     */
    @Override
    public byte[] bytes(byte[] bytes) {
        return bytes;
    }

    /**
     * 返回路径中使用 {@code number} 作为结果。
     *
     * @param number 数值
     */
    @Override
    public Long number(Long number) {
        return number;
    }

    /**
     * 结果取自 {@code headers.get("headers")}。
     *
     * @param headers 首部集合
     */
    @Override
    public String headerMap(Map<String, String> headers) {
        return headers.get("headers");
    }
}
