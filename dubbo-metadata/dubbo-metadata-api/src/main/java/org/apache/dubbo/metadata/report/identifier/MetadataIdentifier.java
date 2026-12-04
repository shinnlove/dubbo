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
package org.apache.dubbo.metadata.report.identifier;

import org.apache.dubbo.common.URL;

import java.util.Objects;

/**
 * 服务元数据中的 {@code MetadataIdentifier}。
 * 承接 {@link org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier} 的约定。
 *
 * The MetadataIdentifier is used to store method descriptor.
 * <p>
 * The name of class is reserved because of it has been used in the previous version.
 * <p>
 * 2018/10/25
 */
public class MetadataIdentifier extends BaseServiceMetadataIdentifier implements BaseMetadataIdentifier {

    /** 应用。由 {@link #setApplication} 更新，{@link #getApplication} 读取。 */
    private String application;

    public MetadataIdentifier() {}

    /**
     * 构造时保存应用。
     *
     * @param serviceInterface 服务接口
     * @param version 版本
     * @param group 分组
     * @param application 应用
     */
    public MetadataIdentifier(String serviceInterface, String version, String group, String side, String application) {
        this.serviceInterface = serviceInterface;
        this.version = version;
        this.group = group;
        this.side = side;
        this.application = application;
    }

    /**
     * 使用URL 创建 {@code MetadataIdentifier}。
     *
     * @param url 本次操作使用的 URL
     */
    public MetadataIdentifier(URL url) {
        this.serviceInterface = url.getServiceInterface();
        this.version = url.getVersion();
        this.group = url.getGroup();
        this.side = url.getSide();
        setApplication(url.getApplication());
    }

    /**
     * 读取唯一键。结果取自 {@code super.getUniqueKey(keyType, application)}。
     *
     * @param keyType 键类型
     * @return 唯一键
     */
    public String getUniqueKey(KeyTypeEnum keyType) {
        return super.getUniqueKey(keyType, application);
    }

    /**
     * 结果取自 {@code super.getIdentifierKey(application)}。
     */
    public String getIdentifierKey() {
        return super.getIdentifierKey(application);
    }

    /**
     * 读取服务接口。
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return serviceInterface;
    }

    /**
     * 设置服务接口。
     *
     * @param serviceInterface 服务接口
     */
    public void setServiceInterface(String serviceInterface) {
        this.serviceInterface = serviceInterface;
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
     * 返回路径中使用 {@code side} 作为结果。
     */
    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    /**
     * 读取应用。
     *
     * @return 应用
     */
    public String getApplication() {
        return application;
    }

    /**
     * 设置应用。
     *
     * @param application 应用
     */
    public void setApplication(String application) {
        this.application = application;
    }

    /**
     * 读取唯一服务名称。其中读取分组的步骤交给 {@link #getGroup}。
     *
     * @return 唯一服务名称
     */
    public String getUniqueServiceName() {
        return serviceInterface != null ? URL.buildKey(serviceInterface, getGroup(), getVersion()) : null;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#equals
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MetadataIdentifier)) return false;
        if (!super.equals(o)) return false;
        MetadataIdentifier that = (MetadataIdentifier) o;
        return Objects.equals(application, that.application);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(super.hashCode(), application)}。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), application);
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#toString
     */
    @Override
    public String toString() {
        return "MetadataIdentifier{" + "application='"
                + application + '\'' + ", serviceInterface='"
                + serviceInterface + '\'' + ", version='"
                + version + '\'' + ", group='"
                + group + '\'' + ", side='"
                + side + '\'' + '}';
    }
}
