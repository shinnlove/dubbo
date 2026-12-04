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
package org.apache.dubbo.filter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;

import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_VERSION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.rpc.Constants.TOKEN_KEY;

/**
 * 测试使用的 {@code LegacyInvocation}，以 {@link com.alibaba.dubbo.rpc.Invocation} 作为协作契约。
 *
 * MockInvocation.java
 */
public class LegacyInvocation implements Invocation {

    private String arg0;

    /**
     * 构造时保存{@code arg0}。
     */
    public LegacyInvocation(String arg0) {
        this.arg0 = arg0;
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
     * 读取调用附加信息。通过 {@code attachments} 记录键值映射。
     *
     * @return 调用附加信息
     */
    public Map<String, String> getAttachments() {
        Map<String, String> attachments = new HashMap<String, String>();
        attachments.put(PATH_KEY, "dubbo");
        attachments.put(GROUP_KEY, "dubbo");
        attachments.put(VERSION_KEY, "1.0.0");
        attachments.put(DUBBO_VERSION_KEY, "1.0.0");
        attachments.put(TOKEN_KEY, "sfag");
        attachments.put(TIMEOUT_KEY, "1000");
        return attachments;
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
     * 读取属性集合。该实现固定返回 {@code null}。
     *
     * @return 属性集合
     */
    @Override
    public Map<Object, Object> getAttributes() {
        return null;
    }

    /**
     * 读取调用附加项。结果取自 {@code getAttachments().get(key)}。
     *
     * @param key 键
     * @return 调用附加项
     */
    public String getAttachment(String key) {
        return getAttachments().get(key);
    }

    /**
     * 读取调用附加项。结果取自 {@code getAttachments().get(key)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     */
    public String getAttachment(String key, String defaultValue) {
        return getAttachments().get(key);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     */
    @Override
    public void addInvokedInvoker(org.apache.dubbo.rpc.Invoker<?> invoker) {}

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public List<org.apache.dubbo.rpc.Invoker<?>> getInvokedInvokers() {
        return null;
    }
}
