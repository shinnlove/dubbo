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

import java.util.Objects;

import static org.apache.dubbo.metadata.MetadataConstants.DEFAULT_PATH_TAG;

/**
 * 保存服务元数据所需的应用。
 *
 * The Base class of MetadataIdentifier for application scope
 * <p>
 * 2019-08-09
 */
public class BaseApplicationMetadataIdentifier {
    /** 应用。 */
    protected String application;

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
     * 结果取自 {@code KeyTypeEnum.UNIQUE_KEY.build(application, params)}。
     *
     * @param params 参数集合
     */
    protected String getIdentifierKey(String... params) {
        return KeyTypeEnum.UNIQUE_KEY.build(application, params);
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
     * 读取文件路径键。相关处理委托给 {@code KeyTypeEnum.PATH.build}。
     *
     * @param pathTag 路径标签
     * @param params 参数集合
     * @return 文件路径键
     */
    private String getFilePathKey(String pathTag, String... params) {
        String prefix = KeyTypeEnum.PATH.build(pathTag, application);
        return KeyTypeEnum.PATH.build(prefix, params);
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof BaseApplicationMetadataIdentifier)) return false;
        BaseApplicationMetadataIdentifier that = (BaseApplicationMetadataIdentifier) o;
        return Objects.equals(application, that.application);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hashCode(application)}。
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(application);
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "BaseApplicationMetadataIdentifier{" + "application='" + application + '\'' + '}';
    }
}
