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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.model.ServiceModel;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.rpc.Constants.TOKEN_KEY;

/**
 * 一次业务调用的运行时描述，包含服务、方法、参数类型、实参及附加信息。参数类型用来区分同名重载，附加信息可携带超时等调用元数据。
 *
 * RPC Invocation.
 *
 * @serial Don't change the class name and properties.
 */
public class RpcInvocation implements Invocation, Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -4355285085441097045L;

    /** 目标服务唯一名称。由 {@link #setTargetServiceUniqueName} 更新，{@link #getTargetServiceUniqueName} 读取。 */
    private String targetServiceUniqueName;

    /** 带协议的服务键。保存 {@link #getProtocolServiceKey} 返回的值。 */
    private String protocolServiceKey;

    /** 服务模型。由 {@link #setServiceModel} 更新，{@link #getServiceModel} 读取。 */
    private ServiceModel serviceModel;

    /** 方法名。由 {@link #setMethodName} 更新，{@link #getMethodName} 读取。 */
    private String methodName;

    /** 接口全名。由 {@link #setServiceName} 更新，{@link #getServiceName} 读取。 */
    private String interfaceName;

    /** 方法的形参类型数组。由 {@link #setParameterTypes} 更新，{@link #getParameterTypes} 读取。 */
    private transient Class<?>[] parameterTypes;

    /** 由 {@link #setParameterTypesDesc} 更新，{@link #getParameterTypesDesc} 读取。 */
    private String parameterTypesDesc;

    /** 由 {@link #setCompatibleParamSignatures} 更新，{@link #getCompatibleParamSignatures} 读取。 */
    private String[] compatibleParamSignatures;

    /** 实参数组。由 {@link #setArguments} 更新，{@link #getArguments} 读取。 */
    private Object[] arguments;

    /**
     * 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。
     *
     * Passed to the remote server during RPC call
     */
    private Map<String, Object> attachments;

    /** 调用附加项锁。 */
    private final transient Lock attachmentLock = new ReentrantLock();

    /**
     * 属性集合的索引，映射类型为 {@code Map<Object, Object>}。
     *
     * Only used on the caller side, will not appear on the wire.
     */
    private transient Map<Object, Object> attributes = Collections.synchronizedMap(new HashMap<>());

    /** 调用器。由 {@link #setInvoker} 更新，{@link #getInvoker} 读取。 */
    private transient Invoker<?> invoker;

    /** 返回类型。由 {@link #setReturnType} 更新，{@link #getReturnType} 读取。 */
    private transient Class<?> returnType;

    /** 返回类型集合。由 {@link #setReturnTypes} 更新，{@link #getReturnTypes} 读取。 */
    private transient Type[] returnTypes;

    /** 由 {@link #setInvokeMode} 更新，{@link #getInvokeMode} 读取。 */
    private transient InvokeMode invokeMode;

    /** 保存 {@link #getInvokedInvokers} 返回的值。 */
    private transient List<Invoker<?>> invokedInvokers = new LinkedList<>();

    /**
     * @deprecated only for test
     */
    @Deprecated
    public RpcInvocation() {}

    /**
     * 沿用本类的构造流程，以 {@code invocation, null} 作为委托参数。
     *
     * Deep clone of an invocation
     *
     * @param invocation original invocation
     */
    public RpcInvocation(Invocation invocation) {
        this(invocation, null);
    }

    /**
     * 使用本次调用描述、调用器 创建 {@code RpcInvocation}。
     *
     * Deep clone of an invocation & put some service params into attachment from invoker (will not change the invoker in invocation)
     *
     * @param invocation original invocation
     * @param invoker    target invoker
     */
    public RpcInvocation(Invocation invocation, Invoker<?> invoker) {
        this(
                invocation.getTargetServiceUniqueName(),
                invocation.getServiceModel(),
                invocation.getMethodName(),
                invocation.getServiceName(),
                invocation.getProtocolServiceKey(),
                invocation.getParameterTypes(),
                invocation.getArguments(),
                invocation.copyObjectAttachments(),
                invocation.getInvoker(),
                invocation.getAttributes(),
                invocation instanceof RpcInvocation ? ((RpcInvocation) invocation).getInvokeMode() : null);
        if (invoker != null) {
            URL url = invoker.getUrl();
            setAttachment(PATH_KEY, url.getPath());
            if (url.hasParameter(INTERFACE_KEY)) {
                setAttachment(INTERFACE_KEY, url.getParameter(INTERFACE_KEY));
            }
            if (url.hasParameter(GROUP_KEY)) {
                setAttachment(GROUP_KEY, url.getGroup());
            }
            if (url.hasParameter(VERSION_KEY)) {
                setAttachment(VERSION_KEY, url.getVersion("0.0.0"));
            }
            if (url.hasParameter(TIMEOUT_KEY)) {
                setAttachment(TIMEOUT_KEY, url.getParameter(TIMEOUT_KEY));
            }
            if (url.hasParameter(TOKEN_KEY)) {
                setAttachment(TOKEN_KEY, url.getParameter(TOKEN_KEY));
            }
            if (url.hasParameter(APPLICATION_KEY)) {
                setAttachment(APPLICATION_KEY, url.getApplication());
            }
        }
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * To create a brand-new invocation
     *
     * @param serviceModel 服务模型
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    public RpcInvocation(
            ServiceModel serviceModel,
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments) {
        this(
                null,
                serviceModel,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                null,
                null,
                null,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param serviceModel 服务模型
     * @param method 方法
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param arguments 实参数组
     */
    @Deprecated
    public RpcInvocation(
            ServiceModel serviceModel,
            Method method,
            String interfaceName,
            String protocolServiceKey,
            Object[] arguments) {
        this(
                null,
                serviceModel,
                method.getName(),
                interfaceName,
                protocolServiceKey,
                method.getParameterTypes(),
                arguments,
                null,
                null,
                null,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param method 方法
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param arguments 实参数组
     */
    @Deprecated
    public RpcInvocation(Method method, String interfaceName, String protocolServiceKey, Object[] arguments) {
        this(
                null,
                null,
                method.getName(),
                interfaceName,
                protocolServiceKey,
                method.getParameterTypes(),
                arguments,
                null,
                null,
                null,
                null);
    }

    /**
     * 使用服务模型、方法、接口全名 创建 {@code RpcInvocation}。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param serviceModel 服务模型
     * @param method 方法
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param arguments 实参数组
     * @param attachment 调用附加项
     * @param attributes 属性集合
     */
    @Deprecated
    public RpcInvocation(
            ServiceModel serviceModel,
            Method method,
            String interfaceName,
            String protocolServiceKey,
            Object[] arguments,
            Map<String, Object> attachment,
            Map<Object, Object> attributes) {
        this(
                null,
                serviceModel,
                method.getName(),
                interfaceName,
                protocolServiceKey,
                method.getParameterTypes(),
                arguments,
                attachment,
                null,
                attributes,
                null);
    }

    /**
     * 使用方法、接口全名、带协议的服务键 创建 {@code RpcInvocation}。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param method 方法
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param arguments 实参数组
     * @param attachment 调用附加项
     * @param attributes 属性集合
     */
    @Deprecated
    public RpcInvocation(
            Method method,
            String interfaceName,
            String protocolServiceKey,
            Object[] arguments,
            Map<String, Object> attachment,
            Map<Object, Object> attributes) {
        this(
                null,
                null,
                method.getName(),
                interfaceName,
                protocolServiceKey,
                method.getParameterTypes(),
                arguments,
                attachment,
                null,
                attributes,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    @Deprecated
    public RpcInvocation(
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments) {
        this(
                null,
                null,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                null,
                null,
                null,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param serviceModel 服务模型
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     */
    @Deprecated
    public RpcInvocation(
            ServiceModel serviceModel,
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments) {
        this(
                null,
                serviceModel,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                attachments,
                null,
                null,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     */
    @Deprecated
    public RpcInvocation(
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments) {
        this(
                null,
                null,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                attachments,
                null,
                null,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     * @param invoker 调用器
     * @param attributes 属性集合
     */
    @Deprecated
    public RpcInvocation(
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments,
            Invoker<?> invoker,
            Map<Object, Object> attributes) {
        this(
                null,
                null,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                attachments,
                invoker,
                attributes,
                null);
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param serviceModel 服务模型
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     * @param invoker 调用器
     * @param attributes 属性集合
     */
    @Deprecated
    public RpcInvocation(
            ServiceModel serviceModel,
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments,
            Invoker<?> invoker,
            Map<Object, Object> attributes) {
        this(
                null,
                serviceModel,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                attachments,
                invoker,
                attributes,
                null);
    }

    /**
     * 使用服务模型、方法名、接口全名 创建 {@code RpcInvocation}。
     *
     * @deprecated deprecated, will be removed in 3.1.x
     * @param serviceModel 服务模型
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     * @param invoker 调用器
     * @param attributes 属性集合
     */
    @Deprecated
    public RpcInvocation(
            ServiceModel serviceModel,
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments,
            Invoker<?> invoker,
            Map<Object, Object> attributes,
            InvokeMode invokeMode) {
        this(
                null,
                serviceModel,
                methodName,
                interfaceName,
                protocolServiceKey,
                parameterTypes,
                arguments,
                attachments,
                invoker,
                attributes,
                invokeMode);
    }

    /**
     * 构造时保存目标服务唯一名称、服务模型、方法名。
     *
     * To create a brand-new invocation
     *
     * @param targetServiceUniqueName 目标服务唯一名称
     * @param serviceModel 服务模型
     * @param methodName 方法名
     * @param interfaceName 接口全名
     * @param protocolServiceKey 带协议的服务键
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     * @param invoker 调用器
     * @param attributes 属性集合
     */
    public RpcInvocation(
            String targetServiceUniqueName,
            ServiceModel serviceModel,
            String methodName,
            String interfaceName,
            String protocolServiceKey,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, Object> attachments,
            Invoker<?> invoker,
            Map<Object, Object> attributes,
            InvokeMode invokeMode) {
        this.targetServiceUniqueName = targetServiceUniqueName;
        this.serviceModel = serviceModel;
        this.methodName = methodName;
        this.interfaceName = interfaceName;
        this.protocolServiceKey = protocolServiceKey;
        this.parameterTypes = parameterTypes == null ? new Class<?>[0] : parameterTypes;
        this.arguments = arguments == null ? new Object[0] : arguments;
        this.attachments = attachments == null ? new HashMap<>() : attachments;
        this.attributes = attributes == null ? Collections.synchronizedMap(new HashMap<>()) : attributes;
        this.invoker = invoker;
        initParameterDesc();
        this.invokeMode = invokeMode;
    }

    /**
     * 其中读取方法的形参类型数组的步骤交给 {@link #getParameterTypes}。
     */
    private void initParameterDesc() {
        AtomicReference<ServiceDescriptor> serviceDescriptor = new AtomicReference<>();
        if (serviceModel != null) {
            serviceDescriptor.set(serviceModel.getServiceModel());
        } else if (StringUtils.isNotEmpty(interfaceName)) {
            // TODO: Multi Instance compatible mode
            FrameworkModel.defaultModel().getServiceRepository().allProviderModels().stream()
                    .map(ProviderModel::getServiceModel)
                    .filter(s -> interfaceName.equals(s.getInterfaceName()))
                    .findFirst()
                    .ifPresent(serviceDescriptor::set);
        }

        if (serviceDescriptor.get() != null) {
            MethodDescriptor methodDescriptor = serviceDescriptor.get().getMethod(methodName, parameterTypes);
            if (methodDescriptor != null) {
                this.parameterTypesDesc = methodDescriptor.getParamDesc();
                this.compatibleParamSignatures = methodDescriptor.getCompatibleParamSignatures();
                this.returnTypes = methodDescriptor.getReturnTypes();
                this.returnType = methodDescriptor.getReturnClass();
            }
        }

        if (parameterTypesDesc == null) {
            this.parameterTypesDesc = ReflectUtils.getDesc(this.getParameterTypes());
            this.compatibleParamSignatures =
                    Stream.of(this.parameterTypes).map(Class::getName).toArray(String[]::new);
            this.returnTypes = RpcUtils.getReturnTypes(this);
            this.returnType = RpcUtils.getReturnType(this);
        }
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     * @see org.apache.dubbo.rpc.Invocation#getInvoker
     */
    @Override
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 设置调用器。
     *
     * @param invoker 调用器
     */
    public void setInvoker(Invoker<?> invoker) {
        this.invoker = invoker;
    }

    /**
     * 结果取自 {@code attributes.remove(key)}。
     *
     * @param key 键
     */
    public Object remove(Object key) {
        return attributes.remove(key);
    }

    /**
     * 结果取自 {@code attributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#put
     */
    @Override
    public Object put(Object key, Object value) {
        return attributes.put(key, value);
    }

    /**
     * 结果取自 {@code attributes.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.Invocation#get
     */
    @Override
    public Object get(Object key) {
        return attributes.get(key);
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     * @see org.apache.dubbo.rpc.Invocation#getAttributes
     */
    @Override
    public Map<Object, Object> getAttributes() {
        return attributes;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.invokedInvokers.add(invoker)}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Invocation#addInvokedInvoker
     */
    @Override
    public void addInvokedInvoker(Invoker<?> invoker) {
        this.invokedInvokers.add(invoker);
    }

    /**
     * 返回字段 {@code invokedInvokers}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getInvokedInvokers
     */
    @Override
    public List<Invoker<?>> getInvokedInvokers() {
        return this.invokedInvokers;
    }

    /**
     * 读取目标服务唯一名称。
     *
     * @return 目标服务唯一名称
     * @see org.apache.dubbo.rpc.Invocation#getTargetServiceUniqueName
     */
    @Override
    public String getTargetServiceUniqueName() {
        return targetServiceUniqueName;
    }

    /**
     * 设置目标服务唯一名称。
     *
     * @param targetServiceUniqueName 目标服务唯一名称
     */
    public void setTargetServiceUniqueName(String targetServiceUniqueName) {
        this.targetServiceUniqueName = targetServiceUniqueName;
    }

    /**
     * 读取带协议的服务键。
     *
     * @return 带协议的服务键
     * @see org.apache.dubbo.rpc.Invocation#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        return protocolServiceKey;
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     * @see org.apache.dubbo.rpc.Invocation#getMethodName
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
     * 读取接口全名。
     *
     * @return 服务名
     * @see org.apache.dubbo.rpc.Invocation#getServiceName
     */
    @Override
    public String getServiceName() {
        return interfaceName;
    }

    /**
     * 设置接口全名。
     *
     * @param interfaceName 接口全名
     */
    public void setServiceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    /**
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     * @see org.apache.dubbo.rpc.Invocation#getParameterTypes
     */
    @Override
    public Class<?>[] getParameterTypes() {
        return parameterTypes;
    }

    /**
     * 将 {@code parameterTypes == null ? new Class<?>[0] : parameterTypes} 保存到字段 {@code parameterTypes}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    public void setParameterTypes(Class<?>[] parameterTypes) {
        this.parameterTypes = parameterTypes == null ? new Class<?>[0] : parameterTypes;
    }

    /**
     * 返回字段 {@code parameterTypesDesc}。
     */
    public String getParameterTypesDesc() {
        return parameterTypesDesc;
    }

    /**
     * 将 {@code parameterTypesDesc} 保存到字段 {@code parameterTypesDesc}。
     */
    public void setParameterTypesDesc(String parameterTypesDesc) {
        this.parameterTypesDesc = parameterTypesDesc;
    }

    /**
     * 返回字段 {@code compatibleParamSignatures}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getCompatibleParamSignatures
     */
    @Override
    public String[] getCompatibleParamSignatures() {
        return compatibleParamSignatures;
    }

    // parameter signatures can be set independently, it is useful when the service type is not found on caller side and
    // the invocation is not generic invocation either.
    /**
     * 将 {@code compatibleParamSignatures} 保存到字段 {@code compatibleParamSignatures}。
     */
    public void setCompatibleParamSignatures(String[] compatibleParamSignatures) {
        this.compatibleParamSignatures = compatibleParamSignatures;
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     * @see org.apache.dubbo.rpc.Invocation#getArguments
     */
    @Override
    public Object[] getArguments() {
        return arguments;
    }

    /**
     * 将 {@code arguments == null ? new Object[0] : arguments} 保存到字段 {@code arguments}。
     *
     * @param arguments 实参数组
     */
    public void setArguments(Object[] arguments) {
        this.arguments = arguments == null ? new Object[0] : arguments;
    }

    /**
     * 读取对象调用附加信息。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @return 对象调用附加信息
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachments
     */
    @Override
    public Map<String, Object> getObjectAttachments() {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                attachments = new HashMap<>();
            }
            return attachments;
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 复制对象调用附加信息。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @see org.apache.dubbo.rpc.Invocation#copyObjectAttachments
     */
    @Override
    public Map<String, Object> copyObjectAttachments() {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return new HashMap<>();
            }
            return new HashMap<>(attachments);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param consumer 消费者
     * @see org.apache.dubbo.rpc.Invocation#foreachAttachment
     */
    @Override
    public void foreachAttachment(Consumer<Map.Entry<String, Object>> consumer) {
        try {
            attachmentLock.lock();
            if (attachments != null) {
                attachments.entrySet().forEach(consumer);
            }
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 设置对象调用附加信息。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param attachments 调用附加信息
     */
    public void setObjectAttachments(Map<String, Object> attachments) {
        try {
            attachmentLock.lock();
            this.attachments = attachments == null ? new HashMap<>() : attachments;
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachment(String,String)
     */
    @Override
    public void setAttachment(String key, String value) {
        setObjectAttachment(key, value);
    }

    /**
     * 读取调用附加信息。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @return 调用附加信息
     * @see org.apache.dubbo.rpc.Invocation#getAttachments
     */
    @Deprecated
    @Override
    public Map<String, String> getAttachments() {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                attachments = new HashMap<>();
            }
            return new AttachmentsAdapter.ObjectToStringMap(attachments);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 设置调用附加信息。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param attachments 调用附加信息
     */
    @Deprecated
    public void setAttachments(Map<String, String> attachments) {
        try {
            attachmentLock.lock();
            this.attachments = attachments == null ? new HashMap<>() : new HashMap<>(attachments);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachment(String,Object)
     */
    @Override
    public void setAttachment(String key, Object value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。通过 {@code attachments} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setObjectAttachment
     */
    @Override
    public void setObjectAttachment(String key, Object value) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                attachments = new HashMap<>();
            }
            attachments.put(key, value);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setObjectAttachmentIfAbsent(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachmentIfAbsent(String,String)
     */
    @Override
    public void setAttachmentIfAbsent(String key, String value) {
        setObjectAttachmentIfAbsent(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setObjectAttachmentIfAbsent(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setAttachmentIfAbsent(String,Object)
     */
    @Override
    public void setAttachmentIfAbsent(String key, Object value) {
        setObjectAttachmentIfAbsent(key, value);
    }

    /**
     * 通过 {@code attachments} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Invocation#setObjectAttachmentIfAbsent
     */
    @Override
    public void setObjectAttachmentIfAbsent(String key, Object value) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                attachments = new HashMap<>();
            }
            if (!attachments.containsKey(key)) {
                attachments.put(key, value);
            }
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 添加调用附加信息。相关处理委托给 {@code this.attachments.putAll}。
     *
     * @param attachments 调用附加信息
     */
    @Deprecated
    public void addAttachments(Map<String, String> attachments) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return;
            }
            if (this.attachments == null) {
                this.attachments = new HashMap<>();
            }
            this.attachments.putAll(attachments);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 添加对象调用附加信息。相关处理委托给 {@code this.attachments.putAll}。
     *
     * @param attachments 调用附加信息
     */
    public void addObjectAttachments(Map<String, Object> attachments) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return;
            }
            if (this.attachments == null) {
                this.attachments = new HashMap<>();
            }
            this.attachments.putAll(attachments);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 调用附加信息为空时直接结束处理。内部调用 {@code setAttachmentIfAbsent}。
     *
     * @param attachments 调用附加信息
     */
    @Deprecated
    public void addAttachmentsIfAbsent(Map<String, String> attachments) {
        if (attachments == null) {
            return;
        }
        for (Map.Entry<String, String> entry : attachments.entrySet()) {
            setAttachmentIfAbsent(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 调用附加信息为空时直接结束处理。内部调用 {@code setAttachmentIfAbsent}。
     *
     * @param attachments 调用附加信息
     */
    public void addObjectAttachmentsIfAbsent(Map<String, Object> attachments) {
        if (attachments == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : attachments.entrySet()) {
            setAttachmentIfAbsent(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 读取调用附加项。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param key 键
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Invocation#getAttachment(String)
     */
    @Override
    @Deprecated
    public String getAttachment(String key) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return null;
            }
            Object value = attachments.get(key);
            if (value instanceof String) {
                return (String) value;
            }
            return null;
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 读取对象调用附加项。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param key 键
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachment(String)
     */
    @Override
    public Object getObjectAttachment(String key) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return null;
            }
            final Object val = attachments.get(key);
            if (val != null) {
                return val;
            }
            return attachments.get(key.toLowerCase(Locale.ROOT));
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 读取调用附加项。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Invocation#getAttachment(String,String)
     */
    @Override
    @Deprecated
    public String getAttachment(String key, String defaultValue) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return defaultValue;
            }
            Object value = attachments.get(key);
            if (value instanceof String) {
                String strValue = (String) value;
                if (StringUtils.isEmpty(strValue)) {
                    return defaultValue;
                } else {
                    return strValue;
                }
            }
            return defaultValue;
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 读取对象调用附加项。相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachment(String,Object)
     */
    @Deprecated
    @Override
    public Object getObjectAttachment(String key, Object defaultValue) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return defaultValue;
            }
            Object value = attachments.get(key);
            if (value == null) {
                return defaultValue;
            }
            return value;
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 相关处理委托给 {@code attachmentLock.lock}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.Invocation#getObjectAttachmentWithoutConvert
     */
    @Override
    public Object getObjectAttachmentWithoutConvert(String key) {
        try {
            attachmentLock.lock();
            if (attachments == null) {
                return null;
            }
            return attachments.get(key);
        } finally {
            attachmentLock.unlock();
        }
    }

    /**
     * 读取返回类型。
     *
     * @return 返回类型
     */
    public Class<?> getReturnType() {
        return returnType;
    }

    /**
     * 设置返回类型。
     *
     * @param returnType 返回类型
     */
    public void setReturnType(Class<?> returnType) {
        this.returnType = returnType;
    }

    /**
     * 读取返回类型集合。
     *
     * @return 返回类型集合
     */
    public Type[] getReturnTypes() {
        return returnTypes;
    }

    /**
     * 设置返回类型集合。
     *
     * @param returnTypes 返回类型集合
     */
    public void setReturnTypes(Type[] returnTypes) {
        this.returnTypes = returnTypes;
    }

    /**
     * 返回字段 {@code invokeMode}。
     */
    public InvokeMode getInvokeMode() {
        return invokeMode;
    }

    /**
     * 将 {@code invokeMode} 保存到字段 {@code invokeMode}。
     */
    public void setInvokeMode(InvokeMode invokeMode) {
        this.invokeMode = invokeMode;
    }

    /**
     * 设置服务模型。
     *
     * @param serviceModel 服务模型
     * @see org.apache.dubbo.rpc.Invocation#setServiceModel
     */
    @Override
    public void setServiceModel(ServiceModel serviceModel) {
        this.serviceModel = serviceModel;
    }

    /**
     * 读取服务模型。
     *
     * @return 服务模型
     * @see org.apache.dubbo.rpc.Invocation#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return serviceModel;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "RpcInvocation [methodName=" + methodName + ", parameterTypes=" + Arrays.toString(parameterTypes) + "]";
    }
}
