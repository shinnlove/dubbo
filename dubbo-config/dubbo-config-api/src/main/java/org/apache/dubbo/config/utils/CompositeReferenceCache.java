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
package org.apache.dubbo.config.utils;

import org.apache.dubbo.common.BaseServiceMetadata;
import org.apache.dubbo.common.config.ReferenceCache;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.ArrayList;
import java.util.List;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_API_WRONG_USE;

/**
 * Dubbo 配置中的 {@code CompositeReferenceCache}。
 * 承接 {@link org.apache.dubbo.common.config.ReferenceCache} 的约定。
 *
 * A impl of ReferenceCache for Application
 */
public class CompositeReferenceCache implements ReferenceCache {

    /** 记录 CompositeReferenceCache 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(CompositeReferenceCache.class);

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public CompositeReferenceCache(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 相关处理委托给 {@code referenceConfig.getInterfaceClass}。
     *
     * @param referenceConfig 消费者引用配置
     * @see org.apache.dubbo.common.config.ReferenceCache#get(org.apache.dubbo.config.ReferenceConfigBase,boolean)
     */
    @Override
    public <T> T get(ReferenceConfigBase<T> referenceConfig, boolean check) {

        Class<?> type = referenceConfig.getInterfaceClass();
        String key = BaseServiceMetadata.buildServiceKey(
                type.getName(), referenceConfig.getGroup(), referenceConfig.getVersion());

        boolean singleton = referenceConfig.getSingleton() == null || referenceConfig.getSingleton();
        T proxy = null;
        if (singleton) {
            proxy = get(key, (Class<T>) type);
        } else {
            logger.warn(
                    CONFIG_API_WRONG_USE,
                    "the api method is being used incorrectly",
                    "",
                    "Using non-singleton ReferenceConfig and ReferenceCache at the same time may cause memory leak. "
                            + "Call ReferenceConfig#get() directly for non-singleton ReferenceConfig instead of using ReferenceCache#get(ReferenceConfig)");
        }
        if (proxy == null) {
            proxy = referenceConfig.get(check);
        }
        return proxy;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param key 键
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#get(String,Class)
     */
    @Override
    public <T> T get(String key, Class<T> type) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            T proxy = moduleModel.getDeployer().getReferenceCache().get(key, type);
            if (proxy != null) {
                return proxy;
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.ReferenceCache#get(String)
     */
    @Override
    public <T> T get(String key) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            T proxy = moduleModel.getDeployer().getReferenceCache().get(key);
            if (proxy != null) {
                return proxy;
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code proxies.addAll}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#getAll
     */
    @Override
    public <T> List<T> getAll(Class<T> type) {
        List<T> proxies = new ArrayList<>();
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            proxies.addAll(moduleModel.getDeployer().getReferenceCache().getAll(type));
        }
        return proxies;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#get(Class)
     */
    @Override
    public <T> T get(Class<T> type) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            T proxy = moduleModel.getDeployer().getReferenceCache().get(type);
            if (proxy != null) {
                return proxy;
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param key 键
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(String,Class)
     */
    @Override
    public void destroy(String key, Class<?> type) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            moduleModel.getDeployer().getReferenceCache().destroy(key, type);
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param key 键
     * @param type 类型
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.ReferenceCache#check(String,Class,long)
     */
    @Override
    public void check(String key, Class<?> type, long timeout) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            moduleModel.getDeployer().getReferenceCache().check(key, type, timeout);
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param referenceConfig 消费者引用配置
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.ReferenceCache#check(org.apache.dubbo.config.ReferenceConfigBase,long)
     */
    @Override
    public <T> void check(ReferenceConfigBase<T> referenceConfig, long timeout) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            moduleModel.getDeployer().getReferenceCache().check(referenceConfig, timeout);
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(Class)
     */
    @Override
    public void destroy(Class<?> type) {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            moduleModel.getDeployer().getReferenceCache().destroy(type);
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code referenceConfig.getScopeModel().getDeployer().getReferenceCache().destroy(referenceConfig)}。
     *
     * @param referenceConfig 消费者引用配置
     * @see org.apache.dubbo.common.config.ReferenceCache#destroy(org.apache.dubbo.config.ReferenceConfigBase)
     */
    @Override
    public <T> void destroy(ReferenceConfigBase<T> referenceConfig) {
        referenceConfig.getScopeModel().getDeployer().getReferenceCache().destroy(referenceConfig);
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModuleModels}。
     *
     * @see org.apache.dubbo.common.config.ReferenceCache#destroyAll
     */
    @Override
    public void destroyAll() {
        for (ModuleModel moduleModel : applicationModel.getModuleModels()) {
            moduleModel.getDeployer().getReferenceCache().destroyAll();
        }
    }
}
