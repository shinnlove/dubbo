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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration;
import org.apache.dubbo.common.threadpool.support.AbortPolicyWithReport;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClient;
import org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClientManager;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.apache.zookeeper.data.Stat;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_FAILED_CONNECT_REGISTRY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_ZOOKEEPER_EXCEPTION;

/**
 * Dubbo 配置中的 {@code ZookeeperDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration} 的约定。
 */
public class ZookeeperDynamicConfiguration extends TreePathDynamicConfiguration {

    /** 执行器。 */
    private final Executor executor;

    /** 由 {@link #doClose} 更新的状态。 */
    private ZookeeperClient zkClient;

    /** 缓存监听器。 */
    private final CacheListener cacheListener;

    private static final int DEFAULT_ZK_EXECUTOR_THREADS_NUM = 1;
    private static final int DEFAULT_QUEUE = 10000;
    private static final Long THREAD_KEEP_ALIVE_TIME = 0L;

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param url 本次操作使用的 URL
     * @param zookeeperClientManager ZooKeeper客户端管理器
     * @param applicationModel 应用作用域模型
     */
    ZookeeperDynamicConfiguration(
            URL url, ZookeeperClientManager zookeeperClientManager, ApplicationModel applicationModel) {
        super(url);

        this.cacheListener = new CacheListener();
        this.applicationModel = applicationModel;

        final String threadName = this.getClass().getSimpleName();
        this.executor = new ThreadPoolExecutor(
                DEFAULT_ZK_EXECUTOR_THREADS_NUM,
                DEFAULT_ZK_EXECUTOR_THREADS_NUM,
                THREAD_KEEP_ALIVE_TIME,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(DEFAULT_QUEUE),
                new NamedThreadFactory(threadName, true),
                new AbortPolicyWithReport(threadName, url));

        zkClient = zookeeperClientManager.connect(url);
        boolean isConnected = zkClient.isConnected();
        if (!isConnected) {

            IllegalStateException illegalStateException = new IllegalStateException(
                    "Failed to connect with zookeeper, pls check if url " + url + " is correct.");

            if (logger != null) {
                logger.error(
                        CONFIG_FAILED_CONNECT_REGISTRY,
                        "configuration server offline",
                        "",
                        "Failed to connect with zookeeper",
                        illegalStateException);
            }

            throw illegalStateException;
        }
    }

    /**
     * 读取内部属性。结果取自 {@code zkClient.getContent(buildPathKey("", key))}。
     *
     * @param key e.g., {service}.configurators, {service}.tagrouters, {group}.dubbo.properties
     * @return
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#getInternalProperty
     */
    @Override
    public String getInternalProperty(String key) {
        return zkClient.getContent(buildPathKey("", key));
    }

    /**
     * 相关处理委托给 {@code zkClient.removeDataListener}。
     *
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#doClose
     */
    @Override
    protected void doClose() throws Exception {
        // remove data listener
        Map<String, ZookeeperDataListener> pathKeyListeners = cacheListener.getPathKeyListeners();
        for (Map.Entry<String, ZookeeperDataListener> entry : pathKeyListeners.entrySet()) {
            zkClient.removeDataListener(entry.getKey(), entry.getValue());
        }
        cacheListener.clear();

        // zkClient is shared in framework, should not close it here
        // zkClient.close();
        // See: org.apache.dubbo.remoting.zookeeper.AbstractZookeeperTransporter#destroy()
        // All zk clients is created and destroyed in ZookeeperTransporter.
        zkClient = null;
    }

    /**
     * 发布配置。相关处理委托给 {@code zkClient.createOrUpdate}。
     *
     * @param pathKey 路径键
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doPublishConfig
     */
    @Override
    protected boolean doPublishConfig(String pathKey, String content) throws Exception {
        zkClient.createOrUpdate(pathKey, content, false);
        return true;
    }

    /**
     * 相关处理委托给 {@code zkClient.createOrUpdate}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfigCas
     */
    @Override
    public boolean publishConfigCas(String key, String group, String content, Object ticket) {
        try {
            if (ticket != null && !(ticket instanceof Stat)) {
                throw new IllegalArgumentException("zookeeper publishConfigCas requires stat type ticket");
            }
            String pathKey = buildPathKey(group, key);
            zkClient.createOrUpdate(pathKey, content, false, ticket == null ? 0 : ((Stat) ticket).getVersion());
            return true;
        } catch (Exception e) {
            logger.warn(REGISTRY_ZOOKEEPER_EXCEPTION, "", "", "zookeeper publishConfigCas failed.", e);
            return false;
        }
    }

    /**
     * 读取配置。结果取自 {@code zkClient.getContent(pathKey)}。
     *
     * @param pathKey 路径键
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doGetConfig(String)
     */
    @Override
    protected String doGetConfig(String pathKey) throws Exception {
        return zkClient.getContent(pathKey);
    }

    /**
     * 相关处理委托给 {@code zkClient.getConfigItem}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfigItem
     */
    @Override
    public ConfigItem getConfigItem(String key, String group) {
        String pathKey = buildPathKey(group, key);
        return zkClient.getConfigItem(pathKey);
    }

    /**
     * 移除配置。相关处理委托给 {@code zkClient.delete}。
     *
     * @param pathKey 路径键
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doRemoveConfig(String)
     */
    @Override
    protected boolean doRemoveConfig(String pathKey) throws Exception {
        zkClient.delete(pathKey);
        return true;
    }

    /**
     * 读取配置键集合。结果取自 {@code zkClient.getChildren(groupPath)}。
     *
     * @param groupPath 分组路径
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doGetConfigKeys
     */
    @Override
    protected Collection<String> doGetConfigKeys(String groupPath) {
        return zkClient.getChildren(groupPath);
    }

    /**
     * 添加监听器。相关处理委托给 {@code cachedListener.addListener}。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doAddListener
     */
    @Override
    protected void doAddListener(String pathKey, ConfigurationListener listener, String key, String group) {
        ZookeeperDataListener cachedListener = cacheListener.getCachedListener(pathKey);
        if (cachedListener != null) {
            cachedListener.addListener(listener);
        } else {
            ZookeeperDataListener addedListener =
                    cacheListener.addListener(pathKey, listener, key, group, applicationModel);
            zkClient.addDataListener(pathKey, addedListener, executor);
        }
    }

    /**
     * 移除监听器。相关处理委托给 {@code cacheListener.removeListener}。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.TreePathDynamicConfiguration#doRemoveListener
     */
    @Override
    protected void doRemoveListener(String pathKey, ConfigurationListener listener) {
        ZookeeperDataListener zookeeperDataListener = cacheListener.removeListener(pathKey, listener);
        if (zookeeperDataListener != null && CollectionUtils.isEmpty(zookeeperDataListener.getListeners())) {
            zkClient.removeDataListener(pathKey, zookeeperDataListener);
        }
    }
}
