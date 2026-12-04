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
package org.apache.dubbo.common;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ServiceModel;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_VERSION;

/**
 * 保存Dubbo 公共组件所需的服务键、服务接口名称、版本。相关操作从 {@code buildServiceKey} 进入。
 *
 * 2019-10-10
 */
public class BaseServiceMetadata {
    public static final char COLON_SEPARATOR = ':';

    /** 服务键。由 {@link #generateServiceKey} 更新，{@link #getServiceKey} 读取。 */
    protected String serviceKey;

    /** 服务接口名称。由 {@link #setServiceInterfaceName} 更新，{@link #getServiceInterfaceName} 读取。 */
    protected String serviceInterfaceName;

    /** 版本。由 {@link #setVersion} 更新，{@link #getVersion} 读取。 */
    protected String version;

    /** 分组。由 {@link #setGroup} 更新，{@link #getGroup} 读取。 */
    protected volatile String group;

    /** 服务模型。由 {@link #setServiceModel} 更新，{@link #getServiceModel} 读取。 */
    private ServiceModel serviceModel;

    /**
     * 构造服务键。相关处理委托给 {@code path.length}。
     *
     * @param path 路径
     * @param group 分组
     * @param version 版本
     */
    public static String buildServiceKey(String path, String group, String version) {
        int length = path == null ? 0 : path.length();
        length += group == null ? 0 : group.length();
        length += version == null ? 0 : version.length();
        length += 2;
        StringBuilder buf = new StringBuilder(length);
        if (StringUtils.isNotEmpty(group)) {
            buf.append(group).append('/');
        }
        buf.append(path);
        if (StringUtils.isNotEmpty(version)) {
            buf.append(':').append(version);
        }
        return buf.toString();
    }

    /**
     * {@code index == -1} 成立时返回 {@code DEFAULT_VERSION}。
     * 相关处理委托给 {@code serviceKey.indexOf}。
     *
     * @param serviceKey 服务键
     */
    public static String versionFromServiceKey(String serviceKey) {
        int index = serviceKey.indexOf(":");
        if (index == -1) {
            return DEFAULT_VERSION;
        }
        return serviceKey.substring(index + 1);
    }

    /**
     * {@code index == -1} 成立时返回 {@code null}。相关处理委托给 {@code serviceKey.indexOf}。
     *
     * @param serviceKey 服务键
     */
    public static String groupFromServiceKey(String serviceKey) {
        int index = serviceKey.indexOf("/");
        if (index == -1) {
            return null;
        }
        return serviceKey.substring(0, index);
    }

    /**
     * 相关处理委托给 {@code serviceKey.indexOf}。
     *
     * @param serviceKey 服务键
     */
    public static String interfaceFromServiceKey(String serviceKey) {
        int groupIndex = serviceKey.indexOf("/");
        int versionIndex = serviceKey.indexOf(":");
        groupIndex = (groupIndex == -1) ? 0 : groupIndex + 1;
        versionIndex = (versionIndex == -1) ? serviceKey.length() : versionIndex;
        return serviceKey.substring(groupIndex, versionIndex);
    }

    /**
     * 相关处理委托给 {@code serviceNameBuilder.append}。
     *
     * Format : interface:version
     *
     * @return
     */
    public String getDisplayServiceKey() {
        StringBuilder serviceNameBuilder = new StringBuilder();
        serviceNameBuilder.append(serviceInterfaceName);
        serviceNameBuilder.append(COLON_SEPARATOR).append(version);
        return serviceNameBuilder.toString();
    }

    /**
     * {@code eles == null || eles.length < 1 || eles.length > 2} 成立时返回 {@code new BaseServiceMetadata()}。
     * 相关处理委托给 {@code serviceDescriptor.setServiceInterfaceName}。
     *
     * revert of org.apache.dubbo.common.ServiceDescriptor#getDisplayServiceKey()
     *
     * @param displayKey
     * @return
     */
    public static BaseServiceMetadata revertDisplayServiceKey(String displayKey) {
        String[] eles = StringUtils.split(displayKey, COLON_SEPARATOR);
        if (eles == null || eles.length < 1 || eles.length > 2) {
            return new BaseServiceMetadata();
        }
        BaseServiceMetadata serviceDescriptor = new BaseServiceMetadata();
        serviceDescriptor.setServiceInterfaceName(eles[0]);
        if (eles.length == 2) {
            serviceDescriptor.setVersion(eles[1]);
        }
        return serviceDescriptor;
    }

    /**
     * {@code StringUtils.isEmpty(version)} 成立时返回 {@code interfaceName + ":" + DEFAULT_VERSION}。
     *
     * @param interfaceName 接口全名
     * @param version 版本
     */
    public static String keyWithoutGroup(String interfaceName, String version) {
        if (StringUtils.isEmpty(version)) {
            return interfaceName + ":" + DEFAULT_VERSION;
        }
        return interfaceName + ":" + version;
    }

    /**
     * 读取服务键。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 将 {@code buildServiceKey(serviceInterfaceName, group, version)} 保存到字段 {@code serviceKey}。
     */
    public void generateServiceKey() {
        this.serviceKey = buildServiceKey(serviceInterfaceName, group, version);
    }

    /**
     * 设置服务键。
     *
     * @param serviceKey 服务键
     */
    public void setServiceKey(String serviceKey) {
        this.serviceKey = serviceKey;
    }

    /**
     * 读取服务接口名称。
     *
     * @return 服务接口名称
     */
    public String getServiceInterfaceName() {
        return serviceInterfaceName;
    }

    /**
     * 设置服务接口名称。
     *
     * @param serviceInterfaceName 服务接口名称
     */
    public void setServiceInterfaceName(String serviceInterfaceName) {
        this.serviceInterfaceName = serviceInterfaceName;
    }

    /**
     * 读取版本。
     *
     * @return 版本
     */
    public String getVersion() {
        return version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 读取分组。
     *
     * @return 分组
     */
    public String getGroup() {
        return group;
    }

    /**
     * 设置分组。
     *
     * @param group 分组
     */
    public void setGroup(String group) {
        this.group = group;
    }

    /**
     * 读取服务模型。
     *
     * @return 服务模型
     */
    public ServiceModel getServiceModel() {
        return serviceModel;
    }

    /**
     * 设置服务模型。
     *
     * @param serviceModel 服务模型
     */
    public void setServiceModel(ServiceModel serviceModel) {
        this.serviceModel = serviceModel;
    }
}
