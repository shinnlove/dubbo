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
package com.alibaba.dubbo.rpc;

import java.beans.Transient;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.dubbo.common.Constants;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.RpcInvocation}。
 */
@Deprecated
public class RpcInvocation implements Invocation, Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -4355285085441097045L;

    /** 方法名。由 {@link #setMethodName} 更新，{@link #getMethodName} 读取。 */
    private String methodName;

    /** 方法的形参类型数组。由 {@link #setParameterTypes} 更新，{@link #getParameterTypes} 读取。 */
    private Class<?>[] parameterTypes;

    /** 实参数组。由 {@link #setArguments} 更新，{@link #getArguments} 读取。 */
    private Object[] arguments;

    /** 调用附加信息的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> attachments;

    /** 调用器。由 {@link #setInvoker} 更新，{@link #getInvoker} 读取。 */
    private transient Invoker<?> invoker;

    public RpcInvocation() {}

    /**
     * 使用本次调用描述、调用器 创建 {@code RpcInvocation}。
     *
     * @param invocation 本次调用描述
     * @param invoker 调用器
     */
    public RpcInvocation(Invocation invocation, Invoker<?> invoker) {
        this(
                invocation.getMethodName(),
                invocation.getParameterTypes(),
                invocation.getArguments(),
                new HashMap<String, String>(invocation.getAttachments()),
                invocation.getInvoker());
        if (invoker != null) {
            URL url = invoker.getUrl();
            setAttachment(Constants.PATH_KEY, url.getPath());
            if (url.hasParameter(Constants.INTERFACE_KEY)) {
                setAttachment(Constants.INTERFACE_KEY, url.getParameter(Constants.INTERFACE_KEY));
            }
            if (url.hasParameter(Constants.GROUP_KEY)) {
                setAttachment(Constants.GROUP_KEY, url.getParameter(Constants.GROUP_KEY));
            }
            if (url.hasParameter(Constants.VERSION_KEY)) {
                setAttachment(Constants.VERSION_KEY, url.getParameter(Constants.VERSION_KEY, "0.0.0"));
            }
            if (url.hasParameter(Constants.TIMEOUT_KEY)) {
                setAttachment(Constants.TIMEOUT_KEY, url.getParameter(Constants.TIMEOUT_KEY));
            }
            if (url.hasParameter(Constants.TOKEN_KEY)) {
                setAttachment(Constants.TOKEN_KEY, url.getParameter(Constants.TOKEN_KEY));
            }
            if (url.hasParameter(Constants.APPLICATION_KEY)) {
                setAttachment(Constants.APPLICATION_KEY, url.getParameter(Constants.APPLICATION_KEY));
            }
        }
    }

    /**
     * 将初始化委托给另一构造重载。
     *
     * @param invocation 本次调用描述
     */
    public RpcInvocation(Invocation invocation) {
        this(
                invocation.getMethodName(),
                invocation.getParameterTypes(),
                invocation.getArguments(),
                invocation.getAttachments(),
                invocation.getInvoker());
    }

    /**
     * 沿用本类的构造流程，以 {@code method.getName(), method.getParameterTypes(), arguments, null, null} 作为委托参数。
     *
     * @param method 方法
     * @param arguments 实参数组
     */
    public RpcInvocation(Method method, Object[] arguments) {
        this(method.getName(), method.getParameterTypes(), arguments, null, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code method.getName(), method.getParameterTypes(), arguments, attachment, null} 作为委托参数。
     *
     * @param method 方法
     * @param arguments 实参数组
     * @param attachment 调用附加项
     */
    public RpcInvocation(Method method, Object[] arguments, Map<String, String> attachment) {
        this(method.getName(), method.getParameterTypes(), arguments, attachment, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code methodName, parameterTypes, arguments, null, null} 作为委托参数。
     *
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    public RpcInvocation(String methodName, Class<?>[] parameterTypes, Object[] arguments) {
        this(methodName, parameterTypes, arguments, null, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code methodName, parameterTypes, arguments, attachments, null} 作为委托参数。
     *
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     */
    public RpcInvocation(
            String methodName, Class<?>[] parameterTypes, Object[] arguments, Map<String, String> attachments) {
        this(methodName, parameterTypes, arguments, attachments, null);
    }

    /**
     * 构造时保存方法名、调用器。
     *
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     * @param attachments 调用附加信息
     * @param invoker 调用器
     */
    public RpcInvocation(
            String methodName,
            Class<?>[] parameterTypes,
            Object[] arguments,
            Map<String, String> attachments,
            Invoker<?> invoker) {
        this.methodName = methodName;
        this.parameterTypes = parameterTypes == null ? new Class<?>[0] : parameterTypes;
        this.arguments = arguments == null ? new Object[0] : arguments;
        this.attachments = attachments == null ? new HashMap<String, String>() : attachments;
        this.invoker = invoker;
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    @Transient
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
     * 读取带协议的服务键。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.Invocation#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        return null;
    }

    /**
     * 读取方法名。
     *
     * @return 方法名
     */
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
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     */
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
     * 读取实参数组。
     *
     * @return 实参数组
     */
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
     * 读取调用附加信息。
     *
     * @return 调用附加信息
     */
    public Map<String, String> getAttachments() {
        return attachments;
    }

    /**
     * 将 {@code attachments == null ? new HashMap<String, String>() : attachments} 保存到字段 {@code attachments}。
     *
     * @param attachments 调用附加信息
     */
    public void setAttachments(Map<String, String> attachments) {
        this.attachments = attachments == null ? new HashMap<String, String>() : attachments;
    }

    /**
     * 设置调用附加项。通过 {@code attachments} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    public void setAttachment(String key, String value) {
        if (attachments == null) {
            attachments = new HashMap<>();
        }
        attachments.put(key, value);
    }

    /**
     * 通过 {@code attachments} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    public void setAttachmentIfAbsent(String key, String value) {
        if (attachments == null) {
            attachments = new HashMap<>();
        }
        if (!attachments.containsKey(key)) {
            attachments.put(key, value);
        }
    }

    /**
     * 添加调用附加信息。调用附加信息为空时直接结束处理。
     *
     * @param attachments 调用附加信息
     */
    public void addAttachments(Map<String, String> attachments) {
        if (attachments == null) {
            return;
        }
        if (this.attachments == null) {
            this.attachments = new HashMap<>();
        }
        this.attachments.putAll(attachments);
    }

    /**
     * 调用附加信息为空时直接结束处理。内部调用 {@link #setAttachmentIfAbsent}。
     *
     * @param attachments 调用附加信息
     */
    public void addAttachmentsIfAbsent(Map<String, String> attachments) {
        if (attachments == null) {
            return;
        }
        for (Map.Entry<String, String> entry : attachments.entrySet()) {
            setAttachmentIfAbsent(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 读取调用附加项。调用附加信息为空时返回 {@code null}。
     *
     * @param key 键
     * @return 调用附加项
     */
    public String getAttachment(String key) {
        if (attachments == null) {
            return null;
        }
        return (String) attachments.get(key);
    }

    /**
     * 读取调用附加项。调用附加信息为空时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     */
    public String getAttachment(String key, String defaultValue) {
        if (attachments == null) {
            return defaultValue;
        }
        String value = (String) attachments.get(key);
        if (value == null || value.length() == 0) {
            return defaultValue;
        }
        return value;
    }

    @Override
    public void addInvokedInvoker(org.apache.dubbo.rpc.Invoker<?> invoker) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<org.apache.dubbo.rpc.Invoker<?>> getInvokedInvokers() {
        throw new UnsupportedOperationException();
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "RpcInvocation [methodName=" + methodName + ", parameterTypes="
                + Arrays.toString(parameterTypes) + ", arguments=" + Arrays.toString(arguments)
                + ", attachments=" + attachments + "]";
    }
}
