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
package org.apache.dubbo.configcenter.support.nacos;

import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.filter.IConfigFilter;
import com.alibaba.nacos.api.config.listener.Listener;
import com.alibaba.nacos.api.exception.NacosException;

/**
 * 测试使用的 {@code MockConfigService}，以 {@code ConfigService} 作为协作契约。
 */
public class MockConfigService implements ConfigService {
    /**
     * 读取配置。该实现固定返回 {@code null}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @return 配置
     */
    @Override
    public String getConfig(String dataId, String group, long timeoutMs) throws NacosException {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param listener 监听器
     */
    @Override
    public String getConfigAndSignListener(String dataId, String group, long timeoutMs, Listener listener)
            throws NacosException {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param listener 监听器
     */
    @Override
    public void addListener(String dataId, String group, Listener listener) throws NacosException {}

    /**
     * 发布配置。该实现固定返回 {@code false}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @return 条件是否成立
     */
    @Override
    public boolean publishConfig(String dataId, String group, String content) throws NacosException {
        return false;
    }

    /**
     * 发布配置。该实现固定返回 {@code false}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @param type 类型
     * @return 条件是否成立
     */
    @Override
    public boolean publishConfig(String dataId, String group, String content, String type) throws NacosException {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @return 条件是否成立
     */
    @Override
    public boolean publishConfigCas(String dataId, String group, String content, String casMd5) throws NacosException {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param content 内容
     * @param type 类型
     * @return 条件是否成立
     */
    @Override
    public boolean publishConfigCas(String dataId, String group, String content, String casMd5, String type)
            throws NacosException {
        return false;
    }

    /**
     * 移除配置。该实现固定返回 {@code false}。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @return 条件是否成立
     */
    @Override
    public boolean removeConfig(String dataId, String group) throws NacosException {
        return false;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param dataId 数据标识
     * @param group 分组
     * @param listener 监听器
     */
    @Override
    public void removeListener(String dataId, String group, Listener listener) {}

    /**
     * 读取服务端状态。该实现固定返回 {@code null}。
     *
     * @return 服务端状态
     */
    @Override
    public String getServerStatus() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void shutDown() throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void addConfigFilter(IConfigFilter iConfigFilter) {}
}
