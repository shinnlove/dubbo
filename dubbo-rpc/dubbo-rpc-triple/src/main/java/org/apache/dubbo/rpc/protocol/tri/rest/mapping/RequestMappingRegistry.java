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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.HandlerMeta;

import java.util.Collection;

/**
 * REST 请求到处理方法的映射的接口。调用方可通过 {@code register} 使用这一契约。
 *
 * RequestMappingRegistry used for registering and unregistering rest request mappings.
 */
public interface RequestMappingRegistry {

    /**
     * 实现 {@code register} 时以调用器为输入。
     *
     * @param invoker 调用器
     */
    void register(Invoker<?> invoker);

    /**
     * 实现 {@code unregister} 时以调用器为输入。
     *
     * @param invoker 调用器
     */
    void unregister(Invoker<?> invoker);

    /**
     * 实现 {@code lookup} 时以请求为输入，返回 {@code HandlerMeta} 类型的结果。
     *
     * @param request 请求
     */
    HandlerMeta lookup(HttpRequest request);

    /**
     * 实现 {@code exists} 时以路径、方法为输入，返回 {@code boolean} 类型的结果。
     *
     * @param path 路径
     * @param method 方法
     * @return 条件是否成立
     */
    boolean exists(String path, String method);

    /**
     * 实现 {@code getRegistrations} 时返回 {@code Collection<Registration>} 类型的结果。
     */
    Collection<Registration> getRegistrations();

    void destroy();
}
