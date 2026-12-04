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

import static org.apache.dubbo.common.constants.CommonConstants.ANY_VALUE;
import static org.apache.dubbo.metadata.MetadataConstants.DEFAULT_PATH_TAG;

/**
 * 保存服务元数据所需的服务接口、版本、分组。
 *
 * The Base class of MetadataIdentifier for service scope
 * <p>
 * 2019-08-09
 */
public class BaseServiceMetadataIdentifier {
    /** 服务接口。 */
    protected String serviceInterface;

    /** 版本。 */
    protected String version;

    /** 分组。 */
    protected String group;

    protected String side;

    /**
     * 读取唯一键。
     * {@code keyType == KeyTypeEnum.PATH} 成立时返回 {@code getFilePathKey(params)}。
     *
     * @param keyType 键类型
     * @param params 参数集合
     * @return 唯一键
     */
    protected String getUniqueKey(KeyTypeEnum keyType, String... params) {
        if (keyType == KeyTypeEnum.PATH) {
            return getFilePathKey(params);
        }
        return getIdentifierKey(params);
    }

    /**
     * 相关处理委托给 {@code KeyTypeEnum.UNIQUE_KEY.build}。
     *
     * @param params 参数集合
     */
    protected String getIdentifierKey(String... params) {
        String prefix = KeyTypeEnum.UNIQUE_KEY.build(serviceInterface, version, group, side);
        return KeyTypeEnum.UNIQUE_KEY.build(prefix, params);
    }

    /**
     * 读取文件路径键。结果取自 {@code getFilePathKey(DEFAULT_PATH_TAG, params)}。
     *
     * @param params 参数集合
     * @return 文件路径键
     */
    private String getFilePathKey(String... params) {
        return getFilePathKey(DEFAULT_PATH_TAG, params);
    }

    /**
     * 读取文件路径键。其中转换为服务路径的步骤交给 {@link #toServicePath}。
     *
     * @param pathTag 路径标签
     * @param params 参数集合
     * @return 文件路径键
     */
    private String getFilePathKey(String pathTag, String... params) {
        String prefix = KeyTypeEnum.PATH.build(pathTag, toServicePath(), version, group, side);
        return KeyTypeEnum.PATH.build(prefix, params);
    }

    /**
     * 转换为服务路径。{@code ANY_VALUE.equals(serviceInterface)} 成立时返回 {@code ""}。
     */
    private String toServicePath() {
        if (ANY_VALUE.equals(serviceInterface)) {
            return "";
        }
        return URL.encode(serviceInterface);
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BaseServiceMetadataIdentifier)) return false;
        BaseServiceMetadataIdentifier that = (BaseServiceMetadataIdentifier) o;
        return Objects.equals(serviceInterface, that.serviceInterface)
                && Objects.equals(version, that.version)
                && Objects.equals(group, that.group)
                && Objects.equals(side, that.side);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(serviceInterface, version, group, side)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(serviceInterface, version, group, side);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "BaseServiceMetadataIdentifier{" + "serviceInterface='" + serviceInterface + '\'' + ", version='"
                + version + '\'' + ", group='" + group + '\'' + ", side='" + side + '\'' + '}';
    }
}
