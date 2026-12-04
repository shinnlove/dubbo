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
package org.apache.dubbo.rpc;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

/**
 * RPC 调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * PathResolver maintains a mapping between request paths and invokers for multiple protocols.
 */
@SPI(value = CommonConstants.TRIPLE, scope = ExtensionScope.FRAMEWORK)
public interface PathResolver {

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
     * 实现 {@code add} 时以路径、调用器为输入，返回 {@code Invoker<?>} 类型的结果。
     *
     * @param path 路径
     * @param invoker 调用器
     * @return 供上层发起调用的 Invoker
     */
    Invoker<?> add(String path, Invoker<?> invoker);

    /**
     * 实现 {@code addIfAbsent} 时以路径、调用器为输入，返回 {@code Invoker<?>} 类型的结果。
     *
     * @param path 路径
     * @param invoker 调用器
     * @return 供上层发起调用的 Invoker
     */
    Invoker<?> addIfAbsent(String path, Invoker<?> invoker);

    /**
     * 实现 {@code resolve} 时以路径、分组为输入，返回 {@code Invoker<?>} 类型的结果。
     *
     * @param path 路径
     * @param group 分组
     * @param version 版本
     * @return 供上层发起调用的 Invoker
     */
    Invoker<?> resolve(String path, String group, String version);

    /**
     * 实现 {@code hasNativeStub} 时以路径为输入，返回 {@code boolean} 类型的结果。
     *
     * @param path 路径
     * @return 条件是否成立
     */
    boolean hasNativeStub(String path);

    /**
     * 实现 {@code addNativeStub} 时以路径为输入。
     *
     * @param path 路径
     */
    void addNativeStub(String path);

    /**
     * 实现 {@code remove} 时以路径为输入。
     *
     * @param path 路径
     */
    void remove(String path);

    void destroy();
}
