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

import static org.apache.dubbo.metadata.MetadataConstants.KEY_REVISION_PREFIX;

/**
 * 服务元数据中的 {@code ServiceMetadataIdentifier}。
 * 承接 {@link org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier} 的约定。
 *
 * The ServiceMetadataIdentifier is used to store the {@link org.apache.dubbo.common.URL}
 * that are from provider and consumer
 * <p>
 * 2019-08-09
 */
public class ServiceMetadataIdentifier extends BaseServiceMetadataIdentifier implements BaseMetadataIdentifier {

    /** 元数据版本标识。由 {@link #setRevision} 更新的状态。 */
    private String revision;

    /** 协议。由 {@link #setProtocol} 更新的状态。 */
    private String protocol;

    public ServiceMetadataIdentifier() {}

    /**
     * 构造时保存元数据版本标识、协议。
     */
    public ServiceMetadataIdentifier(
            String serviceInterface, String version, String group, String side, String revision, String protocol) {
        this.serviceInterface = serviceInterface;
        this.version = version;
        this.group = group;
        this.side = side;
        this.revision = revision;
        this.protocol = protocol;
    }

    /**
     * 使用URL 创建 {@code ServiceMetadataIdentifier}。
     *
     * @param url 本次操作使用的 URL
     */
    public ServiceMetadataIdentifier(URL url) {
        this.serviceInterface = url.getServiceInterface();
        this.version = url.getVersion();
        this.group = url.getGroup();
        this.side = url.getSide();
        this.protocol = url.getProtocol();
    }

    /**
     * 读取唯一键。
     * 结果取自 {@code super.getUniqueKey(keyType, protocol, KEY_REVISION_PREFIX + revision)}。
     *
     * @param keyType 键类型
     * @return 唯一键
     */
    public String getUniqueKey(KeyTypeEnum keyType) {
        return super.getUniqueKey(keyType, protocol, KEY_REVISION_PREFIX + revision);
    }

    /**
     * 结果取自 {@code super.getIdentifierKey(protocol, KEY_REVISION_PREFIX + revision)}。
     */
    public String getIdentifierKey() {
        return super.getIdentifierKey(protocol, KEY_REVISION_PREFIX + revision);
    }

    /**
     * 设置元数据版本标识。
     *
     * @param revision 元数据版本标识
     */
    public void setRevision(String revision) {
        this.revision = revision;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#equals
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ServiceMetadataIdentifier)) return false;
        if (!super.equals(o)) return false;
        ServiceMetadataIdentifier that = (ServiceMetadataIdentifier) o;
        return Objects.equals(revision, that.revision) && Objects.equals(protocol, that.protocol);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(super.hashCode(), revision, protocol)}。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), revision, protocol);
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseServiceMetadataIdentifier#toString
     */
    @Override
    public String toString() {
        return "ServiceMetadataIdentifier{" + "revision='"
                + revision + '\'' + ", protocol='"
                + protocol + '\'' + ", serviceInterface='"
                + serviceInterface + '\'' + ", version='"
                + version + '\'' + ", group='"
                + group + '\'' + ", side='"
                + side + '\'' + "} "
                + super.toString();
    }
}
