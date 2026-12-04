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
package org.apache.dubbo.configcenter.support.zookeeper;

import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Dubbo 配置中的监听器。内部持有 {@code pathKeyListeners}。
 *
 * one path has one zookeeperDataListener
 */
public class CacheListener {

    /** 路径键监听器集合的索引，映射类型为 {@code ConcurrentMap<String, ZookeeperDataListener>}。 */
    private final ConcurrentMap<String, ZookeeperDataListener> pathKeyListeners = new ConcurrentHashMap<>();

    public CacheListener() {}

    /**
     * 添加监听器。相关处理委托给 {@code zookeeperDataListener.addListener}。
     *
     * @param pathKey 路径键
     * @param configurationListener 配置监听器
     * @param key 键
     * @param group 分组
     * @param applicationModel 应用作用域模型
     */
    public ZookeeperDataListener addListener(
            String pathKey,
            ConfigurationListener configurationListener,
            String key,
            String group,
            ApplicationModel applicationModel) {
        ZookeeperDataListener zookeeperDataListener = ConcurrentHashMapUtils.computeIfAbsent(
                pathKeyListeners,
                pathKey,
                _pathKey -> new ZookeeperDataListener(_pathKey, key, group, applicationModel));
        zookeeperDataListener.addListener(configurationListener);
        return zookeeperDataListener;
    }

    /**
     * 移除监听器。相关处理委托给 {@code zookeeperDataListener.removeListener}。
     *
     * @param pathKey 路径键
     * @param configurationListener 配置监听器
     */
    public ZookeeperDataListener removeListener(String pathKey, ConfigurationListener configurationListener) {
        ZookeeperDataListener zookeeperDataListener = pathKeyListeners.get(pathKey);
        if (zookeeperDataListener != null) {
            zookeeperDataListener.removeListener(configurationListener);
            if (CollectionUtils.isEmpty(zookeeperDataListener.getListeners())) {
                pathKeyListeners.remove(pathKey);
            }
        }
        return zookeeperDataListener;
    }

    /**
     * 读取缓存的监听器。结果取自 {@code pathKeyListeners.get(pathKey)}。
     *
     * @param pathKey 路径键
     * @return 缓存的监听器
     */
    public ZookeeperDataListener getCachedListener(String pathKey) {
        return pathKeyListeners.get(pathKey);
    }

    /**
     * 读取路径键监听器集合。
     *
     * @return 路径键监听器集合
     */
    public Map<String, ZookeeperDataListener> getPathKeyListeners() {
        return pathKeyListeners;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code pathKeyListeners.clear()}。
     */
    public void clear() {
        pathKeyListeners.clear();
    }
}
