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
package org.apache.dubbo.service;

import org.apache.dubbo.rpc.AttachmentsAdapter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_VERSION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.rpc.Constants.TOKEN_KEY;

/**
 * 测试使用的 {@code MockInvocation}，以 {@link org.apache.dubbo.rpc.Invocation} 作为协作契约。
 *
 * MockInvocation.java
 */
public class MockInvocation implements Invocation {

    private String arg0;

    /** 保存 {@link #getObjectAttachments} 返回的值。 */
    private Map<String, Object> attachments;

    /**
     * 构造时保存{@code arg0}。
     */
    public MockInvocation(String arg0) {
        this.arg0 = arg0;

        attachments = new HashMap<>();
        attachments.put(PATH_KEY, "dubbo");
        attachments.put(GROUP_KEY, "dubbo");
        attachments.put(VERSION_KEY, "1.0.0");
        attachments.put(DUBBO_VERSION_KEY, "1.0.0");
        attachments.put(TOKEN_KEY, "sfag");
        attachments.put(TIMEOUT_KEY, "1000");
    }

    /**
     * 读取目标服务唯一名称。该实现固定返回 {@code null}。
     *
     * @return 目标服务唯一名称
     */
    @Override
    public String getTargetServiceUniqueName() {
        return null;
    }

    /**
     * 读取带协议的服务键。该实现固定返回 {@code null}。
     *
     * @return 带协议的服务键
     */
    @Override
    public String getProtocolServiceKey() {
        return null;
    }

    /**
     * 读取方法名。该实现固定返回 {@code "echo"}。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return "echo";
    }

    /**
     * 读取服务名。该实现固定返回 {@code "DemoService"}。
     *
     * @return 服务名
     */
    @Override
    public String getServiceName() {
        return "DemoService";
    }

    /**
     * 读取方法的形参类型数组。
     *
     * @return 方法的形参类型数组
     */
    public Class<?>[] getParameterTypes() {
        return new Class[] {String.class};
    }

    /**
     * 读取实参数组。
     *
     * @return 实参数组
     */
    public Object[] getArguments() {
        return new Object[] {arg0};
    }

    /**
     * 新建并返回 {@code AttachmentsAdapter.ObjectToStringMap}。读取调用附加信息。
     *
     * @return 调用附加信息
     */
    public Map<String, String> getAttachments() {
        return new AttachmentsAdapter.ObjectToStringMap(attachments);
    }

    /**
     * 读取调用附加信息。
     *
     * @return 对象调用附加信息
     */
    @Override
    public Map<String, Object> getObjectAttachments() {
        return attachments;
    }

    /**
     * 新建并返回 {@code HashMap}。复制对象调用附加信息。
     */
    @Override
    public Map<String, Object> copyObjectAttachments() {
        return new HashMap<>(attachments);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code attachments.entrySet().forEach(consumer)}。
     *
     * @param consumer 消费者
     */
    @Override
    public void foreachAttachment(Consumer<Map.Entry<String, Object>> consumer) {
        attachments.entrySet().forEach(consumer);
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setAttachment(String key, String value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setAttachment(String key, Object value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。具体调用 {@code attachments.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setObjectAttachment(String key, Object value) {
        attachments.put(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setObjectAttachmentIfAbsent(key, value)}。
     *
     * @param key 键
     * @param value 值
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
     */
    @Override
    public void setAttachmentIfAbsent(String key, Object value) {
        setObjectAttachmentIfAbsent(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code attachments.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void setObjectAttachmentIfAbsent(String key, Object value) {
        attachments.put(key, value);
    }

    /**
     * 读取调用器。该实现固定返回 {@code null}。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<?> getInvoker() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public Object put(Object key, Object value) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param key 键
     */
    @Override
    public Object get(Object key) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceModel 服务模型
     */
    @Override
    public void setServiceModel(ServiceModel serviceModel) {}

    /**
     * 读取服务模型。该实现固定返回 {@code null}。
     *
     * @return 服务模型
     */
    @Override
    public ServiceModel getServiceModel() {
        return null;
    }

    /**
     * 读取属性集合。该实现固定返回 {@code null}。
     *
     * @return 属性集合
     */
    @Override
    public Map<Object, Object> getAttributes() {
        return null;
    }

    /**
     * 读取调用附加项。其中读取对象调用附加信息的步骤交给 {@link #getObjectAttachments}。
     *
     * @param key 键
     * @return 调用附加项
     */
    public String getAttachment(String key) {
        return (String) getObjectAttachments().get(key);
    }

    /**
     * 读取对象调用附加项。结果取自 {@code attachments.get(key)}。
     *
     * @param key 键
     * @return 对象调用附加项
     */
    @Override
    public Object getObjectAttachment(String key) {
        return attachments.get(key);
    }

    /**
     * 读取调用附加项。其中读取对象调用附加信息的步骤交给 {@link #getObjectAttachments}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     */
    public String getAttachment(String key, String defaultValue) {
        return (String) getObjectAttachments().get(key);
    }

    /**
     * 读取对象调用附加项。结果为空时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 对象调用附加项
     */
    @Override
    public Object getObjectAttachment(String key, Object defaultValue) {
        Object result = attachments.get(key);
        if (result == null) {
            return defaultValue;
        }
        return result;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     */
    @Override
    public void addInvokedInvoker(Invoker<?> invoker) {}

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public List<Invoker<?>> getInvokedInvokers() {
        return null;
    }
}
