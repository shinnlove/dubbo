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

import static org.apache.dubbo.common.constants.CommonConstants.REVISION_KEY;

/**
 * 服务元数据中的 {@code SubscriberMetadataIdentifier}。
 * 承接 {@link org.apache.dubbo.metadata.report.identifier.BaseApplicationMetadataIdentifier} 的约定。
 *
 * 2019-08-12
 */
public class SubscriberMetadataIdentifier extends BaseApplicationMetadataIdentifier implements BaseMetadataIdentifier {

    /** 元数据版本标识。由 {@link #setRevision} 更新，{@link #getRevision} 读取。 */
    private String revision;

    public SubscriberMetadataIdentifier() {}

    /**
     * 构造时保存元数据版本标识。
     *
     * @param application 应用
     * @param revision 元数据版本标识
     */
    public SubscriberMetadataIdentifier(String application, String revision) {
        this.application = application;
        this.revision = revision;
    }

    /**
     * 使用URL 创建 {@code SubscriberMetadataIdentifier}。
     *
     * @param url 本次操作使用的 URL
     */
    public SubscriberMetadataIdentifier(URL url) {
        this.application = url.getApplication("");
        this.revision = url.getParameter(REVISION_KEY, "");
    }

    /**
     * 读取唯一键。结果取自 {@code super.getUniqueKey(keyType, revision)}。
     *
     * @param keyType 键类型
     * @return 唯一键
     */
    public String getUniqueKey(KeyTypeEnum keyType) {
        return super.getUniqueKey(keyType, revision);
    }

    /**
     * 结果取自 {@code super.getIdentifierKey(revision)}。
     */
    public String getIdentifierKey() {
        return super.getIdentifierKey(revision);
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
     * 读取元数据版本标识。
     *
     * @return 元数据版本标识
     */
    public String getRevision() {
        return revision;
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
     * 按本类型的相等规则比较两个对象。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseApplicationMetadataIdentifier#equals
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SubscriberMetadataIdentifier)) return false;
        if (!super.equals(o)) return false;
        SubscriberMetadataIdentifier that = (SubscriberMetadataIdentifier) o;
        return Objects.equals(revision, that.revision);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(super.hashCode(), revision)}。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseApplicationMetadataIdentifier#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), revision);
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.metadata.report.identifier.BaseApplicationMetadataIdentifier#toString
     */
    @Override
    public String toString() {
        return "SubscriberMetadataIdentifier{" + "revision='" + revision + '\'' + ", application='" + application + '\''
                + '}';
    }
}
