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
package org.apache.dubbo.rpc.cluster.governance;

import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.rpc.model.ModuleModel;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository}。
 * 所在模块负责消费端集群调用。
 */
public class DefaultGovernanceRuleRepositoryImpl implements GovernanceRuleRepository {

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /**
     * 构造时保存模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    public DefaultGovernanceRuleRepositoryImpl(ModuleModel moduleModel) {
        this.moduleModel = moduleModel;
    }

    /**
     * 添加监听器。其中读取动态配置的步骤交给 {@link #getDynamicConfiguration}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {
        DynamicConfiguration dynamicConfiguration = getDynamicConfiguration();
        if (dynamicConfiguration != null) {
            dynamicConfiguration.addListener(key, group, listener);
        }
    }

    /**
     * 移除监听器。其中读取动态配置的步骤交给 {@link #getDynamicConfiguration}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {
        DynamicConfiguration dynamicConfiguration = getDynamicConfiguration();
        if (dynamicConfiguration != null) {
            dynamicConfiguration.removeListener(key, group, listener);
        }
    }

    /**
     * 读取规则。
     * 动态配置有值时返回 {@code dynamicConfiguration.getConfig(key, group, timeout)}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository#getRule(String,String,long)
     */
    @Override
    public String getRule(String key, String group, long timeout) throws IllegalStateException {
        DynamicConfiguration dynamicConfiguration = getDynamicConfiguration();
        if (dynamicConfiguration != null) {
            return dynamicConfiguration.getConfig(key, group, timeout);
        }
        return null;
    }

    /**
     * 读取动态配置。
     * 结果取自 {@code moduleModel.modelEnvironment().getDynamicConfiguration().orElse(null)}。
     *
     * @return 动态配置
     */
    private DynamicConfiguration getDynamicConfiguration() {
        return moduleModel.modelEnvironment().getDynamicConfiguration().orElse(null);
    }
}
