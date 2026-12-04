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

import org.apache.dubbo.common.Experimental;
import org.apache.dubbo.common.diagnostics.DiagnosticCarrier;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.beans.Transient;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * RPC 调用的接口。
 * 承接 {@link org.apache.dubbo.common.diagnostics.DiagnosticCarrier} 的约定。
 *
 * Invocation. (API, Prototype, NonThreadSafe)
 *
 * @serial Don't change the class name and package name.
 * @see org.apache.dubbo.rpc.Invoker#invoke(Invocation)
 * @see org.apache.dubbo.rpc.RpcInvocation
 */
public interface Invocation extends DiagnosticCarrier {

    /**
     * 结果取自 {@code RpcDiagnostics.span(this)}。
     *
     * @see org.apache.dubbo.common.diagnostics.DiagnosticCarrier#getDiagnosticSpan
     */
    @Override
    @Transient
    default DiagnosticSpan getDiagnosticSpan() {
        return RpcDiagnostics.span(this);
    }

    /**
     * 读取目标服务唯一名称。
     *
     * @return 目标服务唯一名称
     */
    String getTargetServiceUniqueName();

    /**
     * 读取带协议的服务键。
     *
     * @return 带协议的服务键
     */
    String getProtocolServiceKey();

    /**
     * 读取方法名。
     *
     * get method name.
     *
     * @return method name.
     * @serial
     */
    String getMethodName();

    /**
     * 读取服务名。
     *
     * get the interface name
     *
     * @return
     */
    String getServiceName();

    /**
     * 读取方法的形参类型数组。
     *
     * get parameter types.
     *
     * @return parameter types.
     * @serial
     */
    Class<?>[] getParameterTypes();

    /**
     * 结果取自 {@code Stream.of(getParameterTypes()).map(Class::getName).toArray(String[]::new)}。
     *
     * get parameter's signature, string representation of parameter types.
     *
     * @return parameter's signature
     */
    default String[] getCompatibleParamSignatures() {
        return Stream.of(getParameterTypes()).map(Class::getName).toArray(String[]::new);
    }

    /**
     * 读取实参数组。
     *
     * get arguments.
     *
     * @return arguments.
     * @serial
     */
    Object[] getArguments();

    /**
     * 读取调用附加信息。
     *
     * get attachments.
     *
     * @return attachments.
     * @serial
     */
    Map<String, String> getAttachments();

    /**
     * 读取对象调用附加信息。
     *
     * @return 对象调用附加信息
     */
    @Experimental("Experiment api for supporting Object transmission")
    Map<String, Object> getObjectAttachments();

    /**
     * 复制对象调用附加信息。
     */
    @Experimental("Experiment api for supporting Object transmission")
    Map<String, Object> copyObjectAttachments();

    /**
     * 实现 {@code foreachAttachment} 时以消费者为输入。
     *
     * @param consumer 消费者
     */
    @Experimental("Experiment api for supporting Object transmission")
    void foreachAttachment(Consumer<Map.Entry<String, Object>> consumer);

    /**
     * 设置调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    void setAttachment(String key, String value);

    /**
     * 设置调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setAttachment(String key, Object value);

    /**
     * 设置对象调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setObjectAttachment(String key, Object value);

    /**
     * 实现 {@code setAttachmentIfAbsent} 时以键、值为输入。
     *
     * @param key 键
     * @param value 值
     */
    void setAttachmentIfAbsent(String key, String value);

    /**
     * 实现 {@code setAttachmentIfAbsent} 时以键、值为输入。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setAttachmentIfAbsent(String key, Object value);

    /**
     * 实现 {@code setObjectAttachmentIfAbsent} 时以键、值为输入。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    void setObjectAttachmentIfAbsent(String key, Object value);

    /**
     * 读取调用附加项。
     *
     * get attachment by key.
     *
     * @return attachment value.
     * @serial
     * @param key 键
     */
    String getAttachment(String key);

    /**
     * 读取对象调用附加项。
     *
     * @param key 键
     * @return 对象调用附加项
     */
    @Experimental("Experiment api for supporting Object transmission")
    Object getObjectAttachment(String key);

    /**
     * 结果取自 {@code getObjectAttachment(key)}。
     *
     * @param key 键
     */
    @Experimental("Experiment api for supporting Object transmission")
    default Object getObjectAttachmentWithoutConvert(String key) {
        return getObjectAttachment(key);
    }

    /**
     * 读取调用附加项。
     *
     * get attachment by key with default value.
     *
     * @return attachment value.
     * @serial
     * @param key 键
     * @param defaultValue 缺省值
     */
    String getAttachment(String key, String defaultValue);

    /**
     * 读取对象调用附加项。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 对象调用附加项
     */
    @Experimental("Experiment api for supporting Object transmission")
    Object getObjectAttachment(String key, Object defaultValue);

    /**
     * 读取调用器。
     *
     * get the invoker in current context.
     *
     * @return invoker.
     * @transient
     */
    @Transient
    Invoker<?> getInvoker();

    /**
     * 设置服务模型。
     *
     * @param serviceModel 服务模型
     */
    void setServiceModel(ServiceModel serviceModel);

    /**
     * 读取服务模型。
     *
     * @return 服务模型
     */
    ServiceModel getServiceModel();

    /**
     * 读取模块作用域模型。其中读取服务模型的步骤交给 {@link #getServiceModel}。
     *
     * @return 模块作用域模型
     */
    default ModuleModel getModuleModel() {
        return ScopeModelUtil.getModuleModel(
                getServiceModel() == null ? null : getServiceModel().getModuleModel());
    }

    /**
     * 实现 {@code put} 时以键、值为输入，返回 {@code Object} 类型的结果。
     *
     * @param key 键
     * @param value 值
     */
    Object put(Object key, Object value);

    /**
     * 实现 {@code get} 时以键为输入，返回 {@code Object} 类型的结果。
     *
     * @param key 键
     */
    Object get(Object key);

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    Map<Object, Object> getAttributes();

    /**
     * 实现 {@code addInvokedInvoker} 时以调用器为输入。
     *
     * To add invoked invokers into invocation. Can be used in ClusterFilter or Filter for tracing or debugging purpose.
     * Currently, only support in consumer side.
     *
     * @param invoker invoked invokers
     */
    void addInvokedInvoker(Invoker<?> invoker);

    /**
     * 实现 {@code getInvokedInvokers} 时返回 {@code List<Invoker<?>>} 类型的结果。
     *
     * Get all invoked invokers in current invocation.
     * NOTICE: A curtain invoker could be invoked for twice or more if retries.
     *
     * @return invokers
     */
    List<Invoker<?>> getInvokedInvokers();
}
