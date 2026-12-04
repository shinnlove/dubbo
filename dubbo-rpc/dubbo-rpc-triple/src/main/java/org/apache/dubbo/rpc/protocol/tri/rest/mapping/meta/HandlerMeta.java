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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.remoting.http12.message.MethodMetadata;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;

/**
 * 保存REST 请求到处理方法的映射所需的调用器、方法、方法元数据。
 */
public final class HandlerMeta {

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<?> invoker;

    /** 方法。保存 {@link #getMethod} 返回的值。 */
    private final MethodMeta method;

    /** 方法元数据。保存 {@link #getMethodMetadata} 返回的值。 */
    private final MethodMetadata methodMetadata;

    /** 方法描述符。保存 {@link #getMethodDescriptor} 返回的值。 */
    private final MethodDescriptor methodDescriptor;

    /** 服务描述符。保存 {@link #getServiceDescriptor} 返回的值。 */
    private final ServiceDescriptor serviceDescriptor;

    /**
     * 构造时保存调用器、方法、方法元数据。
     *
     * @param invoker 调用器
     * @param method 方法
     * @param methodMetadata 方法元数据
     * @param methodDescriptor 方法描述符
     * @param serviceDescriptor 服务描述符
     */
    public HandlerMeta(
            Invoker<?> invoker,
            MethodMeta method,
            MethodMetadata methodMetadata,
            MethodDescriptor methodDescriptor,
            ServiceDescriptor serviceDescriptor) {
        this.invoker = invoker;
        this.method = method;
        this.methodMetadata = methodMetadata;
        this.methodDescriptor = methodDescriptor;
        this.serviceDescriptor = serviceDescriptor;
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 读取方法。
     *
     * @return 方法
     */
    public MethodMeta getMethod() {
        return method;
    }

    /**
     * 读取服务。结果取自 {@code method.getServiceMeta()}。
     *
     * @return 服务
     */
    public ServiceMeta getService() {
        return method.getServiceMeta();
    }

    /**
     * 读取参数集合。结果取自 {@code method.getParameters()}。
     *
     * @return 参数集合
     */
    public ParameterMeta[] getParameters() {
        return method.getParameters();
    }

    /**
     * 读取方法元数据。
     *
     * @return 方法元数据
     */
    public MethodMetadata getMethodMetadata() {
        return methodMetadata;
    }

    /**
     * 读取方法描述符。
     *
     * @return 方法描述符
     */
    public MethodDescriptor getMethodDescriptor() {
        return methodDescriptor;
    }

    /**
     * 读取服务描述符。
     *
     * @return 服务描述符
     */
    public ServiceDescriptor getServiceDescriptor() {
        return serviceDescriptor;
    }
}
