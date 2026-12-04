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
package org.apache.dubbo.rpc.protocol.tri.route;

import org.apache.dubbo.remoting.http12.message.HttpMessageDecoder;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.MethodMetadata;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;

import java.util.HashMap;
import java.util.Map;

/**
 * Triple 协议调用中的处理器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext} 的约定。
 */
public final class RequestHandler implements RpcInvocationBuildContext {

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<?> invoker;

    /** 由 {@link #setHasStub} 更新，{@link #isHasStub} 读取。 */
    private boolean hasStub;

    /** 方法名。由 {@link #setMethodName} 更新，{@link #getMethodName} 读取。 */
    private String methodName;

    /** 方法描述符。由 {@link #setMethodDescriptor} 更新，{@link #getMethodDescriptor} 读取。 */
    private MethodDescriptor methodDescriptor;

    /** 方法元数据。由 {@link #setMethodMetadata} 更新，{@link #getMethodMetadata} 读取。 */
    private MethodMetadata methodMetadata;

    /** 服务描述符。由 {@link #setServiceDescriptor} 更新，{@link #getServiceDescriptor} 读取。 */
    private ServiceDescriptor serviceDescriptor;

    /** HTTP消息解码器。由 {@link #setHttpMessageDecoder} 更新，{@link #getHttpMessageDecoder} 读取。 */
    private HttpMessageDecoder httpMessageDecoder;

    /** HTTP消息编码器。由 {@link #setHttpMessageEncoder} 更新，{@link #getHttpMessageEncoder} 读取。 */
    private HttpMessageEncoder httpMessageEncoder;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attributes = new HashMap<>();

    /**
     * 构造时保存调用器。
     *
     * @param invoker 调用器
     */
    public RequestHandler(Invoker<?> invoker) {
        this.invoker = invoker;
    }

    /**
     * 读取调用器。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getInvoker
     */
    @Override
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 返回字段 {@code hasStub}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#isHasStub
     */
    @Override
    public boolean isHasStub() {
        return hasStub;
    }

    /**
     * 将 {@code hasStub} 保存到字段 {@code hasStub}。
     */
    public void setHasStub(boolean hasStub) {
        this.hasStub = hasStub;
    }

    /**
     * 读取方法名。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getMethodName
     */
    @Override
    public String getMethodName() {
        return methodName;
    }

    /**
     * 设置方法名。
     *
     * @param methodName 方法名
     */
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * 读取方法描述符。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getMethodDescriptor
     */
    @Override
    public MethodDescriptor getMethodDescriptor() {
        return methodDescriptor;
    }

    /**
     * 读取方法元数据。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getMethodMetadata
     */
    @Override
    public MethodMetadata getMethodMetadata() {
        return methodMetadata;
    }

    /**
     * 设置方法元数据。
     *
     * @param methodMetadata 方法元数据
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#setMethodMetadata
     */
    @Override
    public void setMethodMetadata(MethodMetadata methodMetadata) {
        this.methodMetadata = methodMetadata;
    }

    /**
     * 设置方法描述符。
     *
     * @param methodDescriptor 方法描述符
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#setMethodDescriptor
     */
    @Override
    public void setMethodDescriptor(MethodDescriptor methodDescriptor) {
        this.methodDescriptor = methodDescriptor;
    }

    /**
     * 读取服务描述符。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getServiceDescriptor
     */
    @Override
    public ServiceDescriptor getServiceDescriptor() {
        return serviceDescriptor;
    }

    /**
     * 设置服务描述符。
     *
     * @param serviceDescriptor 服务描述符
     */
    public void setServiceDescriptor(ServiceDescriptor serviceDescriptor) {
        this.serviceDescriptor = serviceDescriptor;
    }

    /**
     * 读取HTTP消息解码器。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getHttpMessageDecoder
     */
    @Override
    public HttpMessageDecoder getHttpMessageDecoder() {
        return httpMessageDecoder;
    }

    /**
     * 设置HTTP消息解码器。
     *
     * @param httpMessageDecoder HTTP消息解码器
     */
    public void setHttpMessageDecoder(HttpMessageDecoder httpMessageDecoder) {
        this.httpMessageDecoder = httpMessageDecoder;
    }

    /**
     * 读取HTTP消息编码器。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getHttpMessageEncoder
     */
    @Override
    public HttpMessageEncoder getHttpMessageEncoder() {
        return httpMessageEncoder;
    }

    /**
     * 设置HTTP消息编码器。
     *
     * @param httpMessageEncoder HTTP消息编码器
     */
    public void setHttpMessageEncoder(HttpMessageEncoder httpMessageEncoder) {
        this.httpMessageEncoder = httpMessageEncoder;
    }

    /**
     * 读取属性集合。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext#getAttributes
     */
    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /**
     * 设置属性集合。
     *
     * @param attributes 属性集合
     */
    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    /**
     * 设置属性。具体调用 {@code attributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
}
