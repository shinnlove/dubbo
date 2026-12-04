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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.BaseServiceMetadata;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 服务运行时模型中的 {@code ServiceMetadata}。
 * 承接 {@link org.apache.dubbo.common.BaseServiceMetadata} 的约定。
 *
 * Notice, this class currently has no usage inside Dubbo.
 *
 * data related to service level such as name, version, classloader of business service,
 * security info, etc. Also, with a AttributeMap for extension.
 */
public class ServiceMetadata extends BaseServiceMetadata {

    /** 默认分组。由 {@link #setDefaultGroup} 更新，{@link #getDefaultGroup} 读取。 */
    private String defaultGroup;

    /** 服务接口类型。由 {@link #setServiceType} 更新，{@link #getServiceType} 读取。 */
    private Class<?> serviceType;

    /** 目标。由 {@link #setTarget} 更新，{@link #getTarget} 读取。 */
    private Object target;

    /**
     * 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。
     *
     * will be transferred to remote side
     */
    private final Map<String, Object> attachments = new ConcurrentHashMap<>();

    /**
     * 属性映射表的索引，映射类型为 {@code ConcurrentHashMap<String, Object>}。
     *
     * used locally
     */
    private final ConcurrentHashMap<String, Object> attributeMap = new ConcurrentHashMap<>();

    /**
     * 构造时保存默认分组、服务接口类型。
     *
     * @param serviceInterfaceName 服务接口名称
     * @param group 分组
     * @param version 版本
     * @param serviceType 服务接口类型
     */
    public ServiceMetadata(String serviceInterfaceName, String group, String version, Class<?> serviceType) {
        this.serviceInterfaceName = serviceInterfaceName;
        this.defaultGroup = group;
        this.group = group;
        this.version = version;
        this.serviceKey = buildServiceKey(serviceInterfaceName, group, version);
        this.serviceType = serviceType;
    }

    public ServiceMetadata() {}

    /**
     * 读取服务键。
     *
     * @see org.apache.dubbo.common.BaseServiceMetadata#getServiceKey
     */
    @Override
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 读取调用附加信息。
     *
     * @return 调用附加信息
     */
    public Map<String, Object> getAttachments() {
        return attachments;
    }

    /**
     * 读取属性映射表。
     *
     * @return 属性映射表
     */
    public ConcurrentHashMap<String, Object> getAttributeMap() {
        return attributeMap;
    }

    /**
     * 读取属性。结果取自 {@code attributeMap.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    public Object getAttribute(String key) {
        return attributeMap.get(key);
    }

    /**
     * 添加属性。具体调用 {@code this.attributeMap.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void addAttribute(String key, Object value) {
        this.attributeMap.put(key, value);
    }

    /**
     * 添加调用附加项。具体调用 {@code this.attachments.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void addAttachment(String key, Object value) {
        this.attachments.put(key, value);
    }

    /**
     * 读取服务接口类型。
     *
     * @return 服务接口类型
     */
    public Class<?> getServiceType() {
        return serviceType;
    }

    /**
     * 读取默认分组。
     *
     * @return 默认分组
     */
    public String getDefaultGroup() {
        return defaultGroup;
    }

    /**
     * 设置默认分组。
     *
     * @param defaultGroup 默认分组
     */
    public void setDefaultGroup(String defaultGroup) {
        this.defaultGroup = defaultGroup;
    }

    /**
     * 设置服务接口类型。
     *
     * @param serviceType 服务接口类型
     */
    public void setServiceType(Class<?> serviceType) {
        this.serviceType = serviceType;
    }

    /**
     * 读取目标。
     *
     * @return 目标
     */
    public Object getTarget() {
        return target;
    }

    /**
     * 设置目标。
     *
     * @param target 目标
     */
    public void setTarget(Object target) {
        this.target = target;
    }
}
