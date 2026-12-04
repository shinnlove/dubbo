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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.MethodMetadata;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;

import java.util.Map;

/**
 * Triple 协议调用的接口。调用方可通过 {@code getInvoker} 使用这一契约。
 */
public interface RpcInvocationBuildContext {

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    Invoker<?> getInvoker();

    /**
     * 实现 {@code isHasStub} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isHasStub();

    /**
     * 读取方法名。
     *
     * @return 方法名
     */
    String getMethodName();

    /**
     * 读取方法元数据。
     *
     * @return 方法元数据
     */
    MethodMetadata getMethodMetadata();

    /**
     * 设置方法元数据。
     *
     * @param methodMetadata 方法元数据
     */
    void setMethodMetadata(MethodMetadata methodMetadata);

    /**
     * 读取方法描述符。
     *
     * @return 方法描述符
     */
    MethodDescriptor getMethodDescriptor();

    /**
     * 设置方法描述符。
     *
     * @param methodDescriptor 方法描述符
     */
    void setMethodDescriptor(MethodDescriptor methodDescriptor);

    /**
     * 读取服务描述符。
     *
     * @return 服务描述符
     */
    ServiceDescriptor getServiceDescriptor();

    /**
     * 读取HTTP消息解码器。
     *
     * @return HTTP消息解码器
     */
    HttpMessageDecoder getHttpMessageDecoder();

    /**
     * 读取HTTP消息编码器。
     *
     * @return HTTP消息编码器
     */
    HttpMessageEncoder getHttpMessageEncoder();

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    Map<String, Object> getAttributes();
}
