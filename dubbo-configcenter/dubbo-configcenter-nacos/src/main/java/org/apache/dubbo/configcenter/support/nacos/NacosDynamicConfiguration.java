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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigItem;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.MD5Utils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metrics.config.event.ConfigCenterEvent;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.AbstractSharedListener;
import com.alibaba.nacos.api.exception.NacosException;

import static com.alibaba.nacos.api.PropertyKeyConst.PASSWORD;
import static com.alibaba.nacos.api.PropertyKeyConst.SERVER_ADDR;
import static com.alibaba.nacos.api.PropertyKeyConst.USERNAME;
import static com.alibaba.nacos.client.constant.Constants.HealthCheck.UP;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_ERROR_NACOS;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_INTERRUPTED;
import static org.apache.dubbo.common.constants.RemotingConstants.BACKUP_KEY;
import static org.apache.dubbo.common.utils.StringConstantFieldValuePredicate.of;
import static org.apache.dubbo.common.utils.StringUtils.HYPHEN_CHAR;
import static org.apache.dubbo.metrics.MetricsConstants.SELF_INCREMENT_SIZE;

/**
 * Dubbo 配置中的 {@code NacosDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfiguration} 的约定。
 * 主要处理入口为 {@code buildConfigService}。
 *
 * The nacos implementation of {@link DynamicConfiguration}
 */
public class NacosDynamicConfiguration implements DynamicConfiguration {

    private static final String GET_CONFIG_KEYS_PATH = "/v1/cs/configs";

    /** 记录 NacosDynamicConfiguration 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /**
     * 默认超时时间的取值为 {@code 5000L}。
     *
     * the default timeout in millis to get config from nacos
     */
    private static final long DEFAULT_TIMEOUT = 5000L;

    /** Nacos属性集合。 */
    private final Properties nacosProperties;

    /** 参数键，取值为 {@code "nacos.retry"}。 */
    private static final String NACOS_RETRY_KEY = "nacos.retry";

    /** 参数键，取值为 {@code "nacos.retry-wait"}。 */
    private static final String NACOS_RETRY_WAIT_KEY = "nacos.retry-wait";

    /** 参数键，取值为 {@code "nacos.check"}。 */
    private static final String NACOS_CHECK_KEY = "nacos.check";

    /**
     * 配置服务。
     *
     * The nacos configService
     */
    private final NacosConfigServiceWrapper configService;

    /** 应用作用域模型。 */
    private ApplicationModel applicationModel;

    /**
     * {@code watchListenerMap}的索引，映射类型为 {@code ConcurrentMap<String, NacosConfigListener>}。
     *
     * The map store the key to {@link NacosConfigListener} mapping
     */
    private final ConcurrentMap<String, NacosConfigListener> watchListenerMap;

    /** 在 {@link #getConfigItem} 中通过 {@code getMd5} 访问的 {@code MD5Utils}。 */
    private final MD5Utils md5Utils = new MD5Utils();

    /**
     * 构造时保存应用作用域模型。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    NacosDynamicConfiguration(URL url, ApplicationModel applicationModel) {
        this.nacosProperties = buildNacosProperties(url);
        this.configService = buildConfigService(url);
        this.watchListenerMap = new ConcurrentHashMap<>();
        this.applicationModel = applicationModel;
    }

    /**
     * 构造配置服务。内部调用 {@link #testConfigService}。
     *
     * @param url 本次操作使用的 URL
     */
    private NacosConfigServiceWrapper buildConfigService(URL url) {
        int retryTimes = url.getPositiveParameter(NACOS_RETRY_KEY, 10);
        int sleepMsBetweenRetries = url.getPositiveParameter(NACOS_RETRY_WAIT_KEY, 1000);
        boolean check = url.getParameter(NACOS_CHECK_KEY, true);
        ConfigService tmpConfigServices = null;
        try {
            for (int i = 0; i < retryTimes + 1; i++) {
                tmpConfigServices = NacosFactory.createConfigService(nacosProperties);
                String serverStatus = tmpConfigServices.getServerStatus();
                boolean configServiceAvailable = testConfigService(tmpConfigServices);
                if (!check || (UP.equals(serverStatus) && configServiceAvailable)) {
                    break;
                } else {
                    logger.warn(
                            LoggerCodeConstants.CONFIG_ERROR_NACOS,
                            "",
                            "",
                            "Failed to connect to nacos config server. " + "Server status: "
                                    + serverStatus + ". " + "Config Service Available: "
                                    + configServiceAvailable + ". "
                                    + (i < retryTimes
                                            ? "Dubbo will try to retry in " + sleepMsBetweenRetries + ". "
                                            : "Exceed retry max times.")
                                    + "Try times: "
                                    + (i + 1));
                }
                tmpConfigServices.shutDown();
                tmpConfigServices = null;
                Thread.sleep(sleepMsBetweenRetries);
            }
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getErrMsg(), e);
            throw new IllegalStateException(e);
        } catch (InterruptedException e) {
            logger.error(INTERNAL_INTERRUPTED, "", "", "Interrupted when creating nacos config service client.", e);
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        if (tmpConfigServices == null) {
            logger.error(
                    CONFIG_ERROR_NACOS,
                    "",
                    "",
                    "Failed to create nacos config service client. Reason: server status check failed.");
            throw new IllegalStateException(
                    "Failed to create nacos config service client. Reason: server status check failed.");
        }

        return new NacosConfigServiceWrapper(tmpConfigServices);
    }

    /**
     * 相关处理委托给 {@code configService.getConfig}。
     *
     * @param configService 配置服务
     * @return 条件是否成立
     */
    private boolean testConfigService(ConfigService configService) {
        try {
            configService.getConfig("Dubbo-Nacos-Test", "Dubbo-Nacos-Test", DEFAULT_TIMEOUT);
            return true;
        } catch (NacosException e) {
            return false;
        }
    }

    /**
     * 构造Nacos属性集合。内部调用 {@link #setServerAddr}。
     *
     * @param url 本次操作使用的 URL
     */
    private Properties buildNacosProperties(URL url) {
        Properties properties = new Properties();
        setServerAddr(url, properties);
        setProperties(url, properties);
        return properties;
    }

    /**
     * 通过 {@code properties} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     */
    private void setServerAddr(URL url, Properties properties) {
        StringBuilder serverAddrBuilder = new StringBuilder(url.getHost()) // Host
                .append(':')
                .append(url.getPort()); // Port

        // Append backup parameter as other servers
        String backup = url.getParameter(BACKUP_KEY);
        if (backup != null) {
            serverAddrBuilder.append(',').append(backup);
        }
        String serverAddr = serverAddrBuilder.toString();
        properties.put(SERVER_ADDR, serverAddr);
    }

    /**
     * 设置属性集合。相关处理委托给 {@code properties.putAll}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     */
    private static void setProperties(URL url, Properties properties) {
        // Get the parameters from constants
        Map<String, String> parameters = url.getParameters(of(PropertyKeyConst.class));
        // Put all parameters
        properties.putAll(parameters);
        if (StringUtils.isNotEmpty(url.getUsername())) {
            properties.put(USERNAME, url.getUsername());
        }
        if (StringUtils.isNotEmpty(url.getPassword())) {
            properties.put(PASSWORD, url.getPassword());
        }
    }

    /**
     * 相关处理委托给 {@code properties.setProperty}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     * @param propertyName 属性名称
     */
    private static void putPropertyIfAbsent(URL url, Properties properties, String propertyName) {
        String propertyValue = url.getParameter(propertyName);
        if (StringUtils.isNotEmpty(propertyValue)) {
            properties.setProperty(propertyName, propertyValue);
        }
    }

    /**
     * 相关处理委托给 {@code properties.setProperty}。
     *
     * @param url 本次操作使用的 URL
     * @param properties 属性集合
     * @param propertyName 属性名称
     * @param defaultValue 缺省值
     */
    private static void putPropertyIfAbsent(URL url, Properties properties, String propertyName, String defaultValue) {
        String propertyValue = url.getParameter(propertyName);
        if (StringUtils.isNotEmpty(propertyValue)) {
            properties.setProperty(propertyName, propertyValue);
        } else {
            properties.setProperty(propertyName, defaultValue);
        }
    }

    /**
     * 创建目标监听器。相关处理委托给 {@code configListener.fillContext}。
     *
     * Ignores the group parameter.
     *
     * @param key   property key the native listener will listen on
     * @param group to distinguish different set of properties
     * @return
     */
    private NacosConfigListener createTargetListener(String key, String group) {
        NacosConfigListener configListener = new NacosConfigListener();
        configListener.fillContext(key, group);
        return configListener;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code configService.shutdown()}。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#close
     */
    @Override
    public void close() throws Exception {
        configService.shutdown();
    }

    /**
     * 添加监听器。其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {
        String listenerKey = buildListenerKey(key, group);
        NacosConfigListener nacosConfigListener = ConcurrentHashMapUtils.computeIfAbsent(
                watchListenerMap, listenerKey, k -> createTargetListener(key, group));
        nacosConfigListener.addListener(listener);
        try {
            configService.addListener(key, group, nacosConfigListener);
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getMessage(), e);
        }
    }

    /**
     * 移除监听器。其中构造监听器键的步骤交给 {@link #buildListenerKey}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {
        String listenerKey = buildListenerKey(key, group);
        NacosConfigListener eventListener = watchListenerMap.get(listenerKey);
        if (eventListener != null) {
            eventListener.removeListener(listener);
        }
    }

    /**
     * 读取配置。其中读取默认超时时间的步骤交给 {@link #getDefaultTimeout}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfig(String,String,long)
     */
    @Override
    public String getConfig(String key, String group, long timeout) throws IllegalStateException {
        try {
            long nacosTimeout = timeout < 0 ? getDefaultTimeout() : timeout;
            if (StringUtils.isEmpty(group)) {
                group = DEFAULT_GROUP;
            }
            return configService.getConfig(key, group, nacosTimeout);
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 其中读取配置的步骤交给 {@link #getConfig}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfigItem
     */
    @Override
    public ConfigItem getConfigItem(String key, String group) {
        String content = getConfig(key, group);
        String casMd5 = "";
        if (StringUtils.isNotEmpty(content)) {
            casMd5 = md5Utils.getMd5(content);
        }
        return new ConfigItem(content, casMd5);
    }

    /**
     * 读取内部属性。其中读取默认超时时间的步骤交给 {@link #getDefaultTimeout}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public Object getInternalProperty(String key) {
        try {
            return configService.getConfig(key, DEFAULT_GROUP, getDefaultTimeout());
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getMessage(), e);
        }
        return null;
    }

    /**
     * 发布配置。相关处理委托给 {@code configService.publishConfig}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfig(String,String,String)
     */
    @Override
    public boolean publishConfig(String key, String group, String content) {
        boolean published = false;
        try {
            published = configService.publishConfig(key, group, content);
        } catch (NacosException e) {
            logger.error(CONFIG_ERROR_NACOS, "", "", e.getMessage(), e);
        }
        return published;
    }

    /**
     * 相关处理委托给 {@code configService.publishConfigCas}。
     *
     * @param key 键
     * @param group 分组
     * @param content 内容
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#publishConfigCas
     */
    @Override
    public boolean publishConfigCas(String key, String group, String content, Object ticket) {
        try {
            if (!(ticket instanceof String)) {
                throw new IllegalArgumentException("nacos publishConfigCas requires string type ticket");
            }
            return configService.publishConfigCas(key, group, content, (String) ticket);
        } catch (NacosException e) {
            logger.warn(CONFIG_ERROR_NACOS, "nacos publishConfigCas failed.", "", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 读取默认超时时间。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getDefaultTimeout
     */
    @Override
    public long getDefaultTimeout() {
        return DEFAULT_TIMEOUT;
    }

    /**
     * 移除配置。相关处理委托给 {@code configService.removeConfig}。
     *
     * @param key 键
     * @param group 分组
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeConfig
     */
    @Override
    public boolean removeConfig(String key, String group) {
        boolean removed = false;
        try {
            removed = configService.removeConfig(key, group);
        } catch (NacosException e) {
            if (logger.isErrorEnabled()) {
                logger.error(CONFIG_ERROR_NACOS, "", "", e.getMessage(), e);
            }
        }
        return removed;
    }

    /**
     * 读取属性。结果取自 {@code nacosProperties.getProperty(name, defaultValue)}。
     *
     * @param name 名称
     * @param defaultValue 缺省值
     * @return 属性
     */
    private String getProperty(String name, String defaultValue) {
        return nacosProperties.getProperty(name, defaultValue);
    }

    /**
     * Dubbo 配置中的监听器。承接 {@code AbstractSharedListener} 的约定。
     */
    public class NacosConfigListener extends AbstractSharedListener {

        /** 监听器集合。 */
        private Set<ConfigurationListener> listeners = new CopyOnWriteArraySet<>();

        /**
         * 缓存数据的索引，映射类型为 {@code Map<String, String>}。
         *
         * cache data to store old value
         */
        private Map<String, String> cacheData = new ConcurrentHashMap<>();

        /**
         * 读取执行器。该实现固定返回 {@code null}。
         *
         * @return 执行器
         */
        @Override
        public Executor getExecutor() {
            return null;
        }

        /**
         * 其中读取变更类型的步骤交给 {@link #getChangeType}。
         *
         * receive
         *
         * @param dataId     data ID
         * @param group      group
         * @param configInfo content
         */
        @Override
        public void innerReceive(String dataId, String group, String configInfo) {
            String oldValue = cacheData.get(dataId);
            ConfigChangedEvent event =
                    new ConfigChangedEvent(dataId, group, configInfo, getChangeType(configInfo, oldValue));
            if (configInfo == null) {
                cacheData.remove(dataId);
            } else {
                cacheData.put(dataId, configInfo);
            }
            listeners.forEach(listener -> listener.process(event));

            MetricsEventBus.publish(ConfigCenterEvent.toChangeEvent(
                    applicationModel,
                    event.getKey(),
                    event.getGroup(),
                    ConfigCenterEvent.NACOS_PROTOCOL,
                    ConfigChangeType.ADDED.name(),
                    SELF_INCREMENT_SIZE));
        }

        /**
         * 添加监听器。具体调用 {@code this.listeners.add(configurationListener)}。
         *
         * @param configurationListener 配置监听器
         */
        void addListener(ConfigurationListener configurationListener) {

            this.listeners.add(configurationListener);
        }

        /**
         * 移除监听器。具体调用 {@code this.listeners.remove(configurationListener)}。
         *
         * @param configurationListener 配置监听器
         */
        void removeListener(ConfigurationListener configurationListener) {
            this.listeners.remove(configurationListener);
        }

        /**
         * 读取变更类型。
         * {@code StringUtils.isBlank(configInfo)} 成立时返回 {@code ConfigChangeType.DELETED}。
         *
         * @param configInfo 配置信息
         * @return 变更类型
         */
        private ConfigChangeType getChangeType(String configInfo, String oldValue) {
            if (StringUtils.isBlank(configInfo)) {
                return ConfigChangeType.DELETED;
            }
            if (StringUtils.isBlank(oldValue)) {
                return ConfigChangeType.ADDED;
            }
            return ConfigChangeType.MODIFIED;
        }
    }

    /**
     * 构造监听器键。
     *
     * @param key 键
     * @param group 分组
     */
    protected String buildListenerKey(String key, String group) {
        return key + HYPHEN_CHAR + group;
    }
}
