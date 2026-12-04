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
package org.apache.dubbo.metadata.store.nacos;

import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;

import static org.apache.dubbo.common.utils.StringUtils.HYPHEN_CHAR;
import static org.apache.dubbo.common.utils.StringUtils.SLASH_CHAR;

/**
 * 服务元数据中的包装器。处理入口为 {@code handleInnerSymbol}。
 */
public class NacosConfigServiceWrapper {

    private static final String INNERCLASS_SYMBOL = "$";

    private static final String INNERCLASS_COMPATIBLE_SYMBOL = "___";

    /** 默认超时时间的取值为 {@code 3000L}。 */
    private static final long DEFAULT_TIMEOUT = 3000L;

    /** 配置服务。保存 {@link #getConfigService} 返回的值。 */
    private ConfigService configService;

    /**
     * 构造时保存配置服务。
     *
     * @param configService 配置服务
     */
    public NacosConfigServiceWrapper(ConfigService configService) {
        this.configService = configService;
    }

    /**
     * 读取配置服务。
     *
     * @return 配置服务
     */
    public ConfigService getConfigService() {
        return configService;
    }

    /**
     * 添加监听器。
     * 具体调用 {@code configService.addListener(handleInnerSymbol(dataId), handleInnerSymbol(group), listener)}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param listener 监听器
     */
    public void addListener(String dataId, String group, Listener listener) throws NacosException {
        configService.addListener(handleInnerSymbol(dataId), handleInnerSymbol(group), listener);
    }

    /**
     * 移除监听器。
     * 具体调用 {@code configService.removeListener(handleInnerSymbol(dataId), handleInnerSymbol(group), listener)}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param listener 监听器
     */
    public void removeListener(String dataId, String group, Listener listener) throws NacosException {
        configService.removeListener(handleInnerSymbol(dataId), handleInnerSymbol(group), listener);
    }

    /**
     * 读取配置。内部调用 {@link #handleInnerSymbol}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @return 配置
     */
    public String getConfig(String dataId, String group) throws NacosException {
        return configService.getConfig(handleInnerSymbol(dataId), handleInnerSymbol(group), DEFAULT_TIMEOUT);
    }

    /**
     * 读取配置。内部调用 {@link #handleInnerSymbol}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param timeout 超时时间
     * @return 配置
     */
    public String getConfig(String dataId, String group, long timeout) throws NacosException {
        return configService.getConfig(handleInnerSymbol(dataId), handleInnerSymbol(group), timeout);
    }

    /**
     * 发布配置。内部调用 {@link #handleInnerSymbol}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @return 条件是否成立
     */
    public boolean publishConfig(String dataId, String group, String content) throws NacosException {
        return configService.publishConfig(handleInnerSymbol(dataId), handleInnerSymbol(group), content);
    }

    /**
     * 内部调用 {@link #handleInnerSymbol}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @return 条件是否成立
     */
    public boolean publishConfigCas(String dataId, String group, String content, String casMd5) throws NacosException {
        return configService.publishConfigCas(handleInnerSymbol(dataId), handleInnerSymbol(group), content, casMd5);
    }

    /**
     * 移除配置。
     * 判定条件为 {@code configService.removeConfig(handleInnerSymbol(dataId), handleInnerSymbol(group))}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @return 条件是否成立
     */
    public boolean removeConfig(String dataId, String group) throws NacosException {
        return configService.removeConfig(handleInnerSymbol(dataId), handleInnerSymbol(group));
    }

    /**
     * 数据为空时返回 {@code null}。相关处理委托给 {@code data.replace}。
     *
     * see {@link com.alibaba.nacos.client.config.utils.ParamUtils#isValid(java.lang.String)}
     *
     * @param data 数据
     */
    private String handleInnerSymbol(String data) {
        if (data == null) {
            return null;
        }
        return data.replace(INNERCLASS_SYMBOL, INNERCLASS_COMPATIBLE_SYMBOL).replace(SLASH_CHAR, HYPHEN_CHAR);
    }
}
