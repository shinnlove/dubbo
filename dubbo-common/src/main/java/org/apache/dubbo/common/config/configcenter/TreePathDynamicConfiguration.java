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
package org.apache.dubbo.common.config.configcenter;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Collection;

import static org.apache.dubbo.common.constants.CommonConstants.CONFIG_NAMESPACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_SEPARATOR;
import static org.apache.dubbo.common.utils.PathUtils.buildPath;
import static org.apache.dubbo.common.utils.PathUtils.normalize;

/**
 * Dubbo 配置中的 {@code TreePathDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration} 的约定。
 * 主要处理入口为 {@code buildGroupPath}。
 *
 * An abstract implementation of {@link DynamicConfiguration} is like "tree-structure" path :
 * <ul>
 *     <li>{@link org.apache.dubbo.common.config.configcenter.file.FileSystemDynamicConfiguration "file"}</li>
 *     <li>{@link org.apache.dubbo.configcenter.support.zookeeper.ZookeeperDynamicConfiguration "zookeeper"}</li>
 * </ul>
 *
 * @see DynamicConfiguration
 * @see AbstractDynamicConfiguration
 * @since 2.7.8
 */
public abstract class TreePathDynamicConfiguration extends AbstractDynamicConfiguration {

    /**
     * The parameter name of URL for the config root path
     */
    public static final String CONFIG_ROOT_PATH_PARAM_NAME = PARAM_NAME_PREFIX + "root-path";

    /**
     * The parameter name of URL for the config base path
     */
    public static final String CONFIG_BASE_PATH_PARAM_NAME = PARAM_NAME_PREFIX + "base-path";

    /**
     * The default value of parameter of URL for the config base path
     */
    public static final String DEFAULT_CONFIG_BASE_PATH = "/config";

    /** 根节点路径。由 {@link #getRootPath} 更新，{@link #getRootPath} 读取。 */
    protected final String rootPath;

    /**
     * 使用URL 创建 {@code TreePathDynamicConfiguration}。
     *
     * @param url 本次操作使用的 URL
     */
    public TreePathDynamicConfiguration(URL url) {
        super(url);
        this.rootPath = getRootPath(url);
    }

    /**
     * 构造时保存根节点路径。
     */
    public TreePathDynamicConfiguration(
            String rootPath,
            String threadPoolPrefixName,
            int threadPoolSize,
            long keepAliveTime,
            String group,
            long timeout) {
        super(threadPoolPrefixName, threadPoolSize, keepAliveTime, group, timeout);
        this.rootPath = rootPath;
    }

    /**
     * 读取配置。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#doGetConfig
     */
    @Override
    protected final String doGetConfig(String key, String group) throws Exception {
        String pathKey = buildPathKey(group, key);
        return doGetConfig(pathKey);
    }

    /**
     * 发布配置。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfig(String,String,String)
     */
    @Override
    public final boolean publishConfig(String key, String group, String content) {
        String pathKey = buildPathKey(group, key);
        return Boolean.TRUE.equals(execute(() -> doPublishConfig(pathKey, content), getDefaultTimeout()));
    }

    /**
     * 移除配置。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#doRemoveConfig
     */
    @Override
    protected final boolean doRemoveConfig(String key, String group) throws Exception {
        String pathKey = buildPathKey(group, key);
        return doRemoveConfig(pathKey);
    }

    /**
     * 添加监听器。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#addListener
     */
    @Override
    public final void addListener(String key, String group, ConfigurationListener listener) {
        String pathKey = buildPathKey(group, key);
        doAddListener(pathKey, listener, key, group);
    }

    /**
     * 移除监听器。其中构造路径键的步骤交给 {@link #buildPathKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.AbstractDynamicConfiguration#removeListener
     */
    @Override
    public final void removeListener(String key, String group, ConfigurationListener listener) {
        String pathKey = buildPathKey(group, key);
        doRemoveListener(pathKey, listener);
    }

    /**
     * 发布配置。
     *
     * @param pathKey 路径键
     * @param content 内容
     * @return 条件是否成立
     */
    protected abstract boolean doPublishConfig(String pathKey, String content) throws Exception;

    /**
     * 读取配置。
     *
     * @param pathKey 路径键
     */
    protected abstract String doGetConfig(String pathKey) throws Exception;

    /**
     * 移除配置。
     *
     * @param pathKey 路径键
     * @return 条件是否成立
     */
    protected abstract boolean doRemoveConfig(String pathKey) throws Exception;

    /**
     * 读取配置键集合。
     *
     * @param groupPath 分组路径
     */
    protected abstract Collection<String> doGetConfigKeys(String groupPath);

    /**
     * 添加监听器。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     * @param key 键
     * @param group 分组
     */
    protected abstract void doAddListener(String pathKey, ConfigurationListener listener, String key, String group);

    /**
     * 移除监听器。
     *
     * @param pathKey 路径键
     * @param listener 监听器
     */
    protected abstract void doRemoveListener(String pathKey, ConfigurationListener listener);

    /**
     * 构造分组路径。结果取自 {@code buildPath(rootPath, group)}。
     *
     * @param group 分组
     */
    protected String buildGroupPath(String group) {
        return buildPath(rootPath, group);
    }

    /**
     * 构造路径键。结果取自 {@code buildPath(buildGroupPath(group), key)}。
     *
     * @param group 分组
     * @param key 键
     */
    protected String buildPathKey(String group, String key) {
        return buildPath(buildGroupPath(group), key);
    }

    /**
     * 读取根节点路径。其中构造根节点路径的步骤交给 {@link #buildRootPath}。
     *
     * Get the root path from the specified {@link URL connection URl}
     *
     * @param url the specified {@link URL connection URl}
     * @return non-null
     */
    protected String getRootPath(URL url) {

        String rootPath = url.getParameter(CONFIG_ROOT_PATH_PARAM_NAME, buildRootPath(url));

        rootPath = normalize(rootPath);

        int rootPathLength = rootPath.length();

        if (rootPathLength > 1 && rootPath.endsWith(PATH_SEPARATOR)) {
            rootPath = rootPath.substring(0, rootPathLength - 1);
        }

        return rootPath;
    }

    /**
     * 构造根节点路径。其中读取配置命名空间的步骤交给 {@link #getConfigNamespace}。
     *
     * @param url 本次操作使用的 URL
     */
    private String buildRootPath(URL url) {
        return PATH_SEPARATOR + getConfigNamespace(url) + getConfigBasePath(url);
    }

    /**
     * 读取配置命名空间。
     * 结果取自 {@code url.getParameter(CONFIG_NAMESPACE_KEY, DEFAULT_GROUP)}。
     *
     * Get the namespace from the specified {@link URL connection URl}
     *
     * @param url the specified {@link URL connection URl}
     * @return non-null
     */
    protected String getConfigNamespace(URL url) {
        return url.getParameter(CONFIG_NAMESPACE_KEY, DEFAULT_GROUP);
    }

    /**
     * 读取配置基础路径。相关处理委托给 {@code url.getParameter}。
     *
     * Get the config base path from the specified {@link URL connection URl}
     *
     * @param url the specified {@link URL connection URl}
     * @return non-null
     */
    protected String getConfigBasePath(URL url) {
        String configBasePath = url.getParameter(CONFIG_BASE_PATH_PARAM_NAME, DEFAULT_CONFIG_BASE_PATH);
        if (StringUtils.isNotEmpty(configBasePath) && !configBasePath.startsWith(PATH_SEPARATOR)) {
            configBasePath = PATH_SEPARATOR + configBasePath;
        }
        return configBasePath;
    }
}
