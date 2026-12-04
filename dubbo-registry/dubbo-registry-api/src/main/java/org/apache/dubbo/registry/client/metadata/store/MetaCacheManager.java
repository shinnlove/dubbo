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
package org.apache.dubbo.registry.client.metadata.store;

import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.metadata.AbstractCacheManager;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.util.Objects;
import java.util.concurrent.ScheduledExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_META_CACHE_ENTRYSIZE;
import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_META_CACHE_FILENAME;
import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_META_CACHE_FILEPATH;
import static org.apache.dubbo.common.constants.CommonConstants.DubboProperty.DUBBO_META_CACHE_MAXFILESIZE;

/**
 * 应用实例元数据中的管理器。
 * 承接 {@link org.apache.dubbo.metadata.AbstractCacheManager} 的约定。
 *
 * Metadata cache with limited size that uses LRU expiry policy.
 */
public class MetaCacheManager extends AbstractCacheManager<MetadataInfo> {
    private static final String DEFAULT_FILE_NAME = ".metadata";

    /** 默认条目大小的取值为 {@code 100}。 */
    private static final int DEFAULT_ENTRY_SIZE = 100;

    /**
     * 读取实例。
     * 结果取自 {@code scopeModel.getBeanFactory().getOrRegisterBean(MetaCacheManager.class)}。
     *
     * @param scopeModel 当前作用域模型
     * @return 实例
     */
    public static MetaCacheManager getInstance(ScopeModel scopeModel) {
        return scopeModel.getBeanFactory().getOrRegisterBean(MetaCacheManager.class);
    }

    /**
     * 使用启用开关文件缓存、注册中心名称、线程池 创建 {@code MetaCacheManager}。
     *
     * @param enableFileCache 启用开关文件缓存
     * @param registryName 注册中心名称
     * @param executorService 线程池
     */
    public MetaCacheManager(boolean enableFileCache, String registryName, ScheduledExecutorService executorService) {
        String filePath = SystemPropertyConfigUtils.getSystemProperty(DUBBO_META_CACHE_FILEPATH);
        String fileName = SystemPropertyConfigUtils.getSystemProperty(DUBBO_META_CACHE_FILENAME);
        if (StringUtils.isEmpty(fileName)) {
            fileName = DEFAULT_FILE_NAME;
        }

        if (StringUtils.isNotEmpty(registryName)) {
            fileName = fileName + "." + registryName;
        }

        String rawEntrySize = SystemPropertyConfigUtils.getSystemProperty(DUBBO_META_CACHE_ENTRYSIZE);
        int entrySize = StringUtils.parseInteger(rawEntrySize);
        entrySize = (entrySize == 0 ? DEFAULT_ENTRY_SIZE : entrySize);

        String rawMaxFileSize = SystemPropertyConfigUtils.getSystemProperty(DUBBO_META_CACHE_MAXFILESIZE);
        long maxFileSize = StringUtils.parseLong(rawMaxFileSize);

        init(enableFileCache, filePath, fileName, entrySize, maxFileSize, 60, executorService);
    }

    // for unit test only
    /**
     * 沿用本类的构造流程，以 {@code true, "", null} 作为委托参数。
     */
    public MetaCacheManager() {
        this(true, "", null);
    }

    /**
     * 转换为值类型。结果取自 {@code JsonUtils.toJavaObject(value, MetadataInfo.class)}。
     *
     * @param value 值
     * @see org.apache.dubbo.metadata.AbstractCacheManager#toValueType
     */
    @Override
    protected MetadataInfo toValueType(String value) {
        return JsonUtils.toJavaObject(value, MetadataInfo.class);
    }

    /**
     * 读取名称。该实现固定返回 {@code "meta"}。
     *
     * @see org.apache.dubbo.metadata.AbstractCacheManager#getName
     */
    @Override
    protected String getName() {
        return "meta";
    }

    /**
     * {@code !super.validate(key, value)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code super.validate}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.metadata.AbstractCacheManager#validate
     */
    @Override
    protected boolean validate(String key, MetadataInfo value) {
        if (!super.validate(key, value)) {
            return false;
        }
        String revision = value.calRevision();
        return Objects.equals(key, revision);
    }
}
