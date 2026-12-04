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
package org.apache.dubbo.configcenter.support.apollo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.metrics.config.event.ConfigCenterEvent;
import org.apache.dubbo.metrics.event.MetricsEventBus;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

import com.ctrip.framework.apollo.Config;
import com.ctrip.framework.apollo.ConfigChangeListener;
import com.ctrip.framework.apollo.ConfigFile;
import com.ctrip.framework.apollo.ConfigService;
import com.ctrip.framework.apollo.core.enums.ConfigFileFormat;
import com.ctrip.framework.apollo.enums.ConfigSourceType;
import com.ctrip.framework.apollo.enums.PropertyChangeType;
import com.ctrip.framework.apollo.model.ConfigChange;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.CHECK_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.CLUSTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SPLIT_PATTERN;
import static org.apache.dubbo.common.constants.CommonConstants.CONFIG_NAMESPACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ThirdPartyProperty.APOLLO_ADDR_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ThirdPartyProperty.APOLLO_APPID_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ThirdPartyProperty.APOLLO_CLUSTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ThirdPartyProperty.APOLLO_ENV_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_FAILED_CLOSE_CONNECT_APOLLO;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_FAILED_CONNECT_REGISTRY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_NOT_EFFECT_EMPTY_RULE_APOLLO;
import static org.apache.dubbo.metrics.MetricsConstants.SELF_INCREMENT_SIZE;

/**
 * Dubbo 配置中的 {@code ApolloDynamicConfiguration}。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.DynamicConfiguration} 的约定。
 * 主要处理入口为 {@code createTargetListener}。
 *
 * Apollo implementation, https://github.com/ctripcorp/apollo
 * <p>
 * Apollo will be used for management of both governance rules and .properties files, by default, these two different
 * kinds of data share the same namespace 'dubbo'. To gain better performance, we recommend separate them by giving
 * namespace and group different values, for example:
 * <p>
 * <dubbo:config-center namespace="governance" group="dubbo" />, 'dubbo=governance' is for governance rules while
 * 'group=dubbo' is for properties files.
 * <p>
 * Please see http://dubbo.apache.org/zh-cn/docs/user/configuration/config-center.html for details.
 */
public class ApolloDynamicConfiguration implements DynamicConfiguration {
    /** 记录 ApolloDynamicConfiguration 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ApolloDynamicConfiguration.class);

    /** 字符串常量，取值为 {@code "http://"}。 */
    private static final String APOLLO_PROTOCOL_PREFIX = "http://";

    /** 参数键，取值为 {@code "application"}。 */
    private static final String APOLLO_APPLICATION_KEY = "application";

    private final URL url;

    /** Dubbo配置。 */
    private final Config dubboConfig;

    /** Dubbo配置文件。 */
    private final ConfigFile dubboConfigFile;

    /** 监听器集合的索引，映射类型为 {@code ConcurrentMap<String, ApolloListener>}。 */
    private final ConcurrentMap<String, ApolloListener> listeners = new ConcurrentHashMap<>();

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存URL、应用作用域模型。
     *
     * @param url 本次操作使用的 URL
     * @param applicationModel 应用作用域模型
     */
    ApolloDynamicConfiguration(URL url, ApplicationModel applicationModel) {
        this.url = url;
        this.applicationModel = applicationModel;
        // Instead of using Dubbo's configuration, I would suggest use the original configuration method Apollo
        // provides.
        String configEnv = url.getParameter(APOLLO_ENV_KEY);
        String configAddr = getAddressWithProtocolPrefix(url);
        String configCluster = url.getParameter(CLUSTER_KEY);
        String configAppId = url.getParameter(APOLLO_APPID_KEY);
        if (StringUtils.isEmpty(SystemPropertyConfigUtils.getSystemProperty(APOLLO_ENV_KEY)) && configEnv != null) {
            SystemPropertyConfigUtils.getSystemProperty(APOLLO_ENV_KEY, configEnv);
        }
        if (StringUtils.isEmpty(SystemPropertyConfigUtils.getSystemProperty(APOLLO_ADDR_KEY))
                && !ANYHOST_VALUE.equals(url.getHost())) {
            SystemPropertyConfigUtils.setSystemProperty(APOLLO_ADDR_KEY, configAddr);
        }
        if (StringUtils.isEmpty(SystemPropertyConfigUtils.getSystemProperty(APOLLO_CLUSTER_KEY))
                && configCluster != null) {
            SystemPropertyConfigUtils.getSystemProperty(APOLLO_CLUSTER_KEY, configCluster);
        }
        if (StringUtils.isEmpty(SystemPropertyConfigUtils.getSystemProperty(APOLLO_APPID_KEY)) && configAppId != null) {
            SystemPropertyConfigUtils.getSystemProperty(APOLLO_APPID_KEY, configAppId);
        }

        String namespace = url.getParameter(CONFIG_NAMESPACE_KEY, DEFAULT_GROUP);
        String apolloNamespace = StringUtils.isEmpty(namespace) ? url.getGroup(DEFAULT_GROUP) : namespace;
        dubboConfig = ConfigService.getConfig(apolloNamespace);
        dubboConfigFile = ConfigService.getConfigFile(apolloNamespace, ConfigFileFormat.Properties);

        // Decide to fail or to continue when failed to connect to remote server.
        boolean check = url.getParameter(CHECK_KEY, true);
        if (dubboConfig.getSourceType() != ConfigSourceType.REMOTE) {
            if (check) {
                throw new IllegalStateException("Failed to connect to config center, the config center is Apollo, "
                        + "the address is: " + (StringUtils.isNotEmpty(configAddr) ? configAddr : configEnv));
            } else {
                // 5-1 Failed to connect to configuration center.

                logger.warn(
                        CONFIG_FAILED_CONNECT_REGISTRY,
                        "configuration server offline",
                        "",
                        "Failed to connect to config center, the config center is Apollo, " + "the address is: "
                                + (StringUtils.isNotEmpty(configAddr) ? configAddr : configEnv)
                                + ", will use the local cache value instead before eventually the connection is established.");
            }
        }
    }

    /**
     * 执行期间清空 {@code listeners}。
     *
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#close
     */
    @Override
    public void close() {
        try {
            listeners.clear();
        } catch (UnsupportedOperationException e) {
            logger.warn(
                    CONFIG_FAILED_CLOSE_CONNECT_APOLLO,
                    "",
                    "",
                    "Failed to close connect from config center, the config center is Apollo");
        }
    }

    /**
     * 相关处理委托给 {@code url.getBackupAddress}。
     *
     * @param url 本次操作使用的 URL
     */
    private String getAddressWithProtocolPrefix(URL url) {
        String address = url.getBackupAddress();
        if (StringUtils.isNotEmpty(address)) {
            address = Arrays.stream(COMMA_SPLIT_PATTERN.split(address))
                    .map(addr -> {
                        if (addr.startsWith(APOLLO_PROTOCOL_PREFIX)) {
                            return addr;
                        }
                        return APOLLO_PROTOCOL_PREFIX + addr;
                    })
                    .collect(Collectors.joining(","));
        }
        return address;
    }

    /**
     * 添加监听器。相关处理委托给 {@code apolloListener.addListener}。
     *
     * Since all governance rules will lay under dubbo group, this method now always uses the default dubboConfig and
     * ignores the group parameter.
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#addListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void addListener(String key, String group, ConfigurationListener listener) {
        ApolloListener apolloListener =
                ConcurrentHashMapUtils.computeIfAbsent(listeners, group + key, k -> createTargetListener(key, group));
        apolloListener.addListener(listener);
        dubboConfig.addChangeListener(apolloListener, Collections.singleton(key));
    }

    /**
     * 移除监听器。相关处理委托给 {@code apolloListener.removeListener}。
     *
     * @param key 键
     * @param group 分组
     * @param listener 监听器
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#removeListener(String,String,org.apache.dubbo.common.config.configcenter.ConfigurationListener)
     */
    @Override
    public void removeListener(String key, String group, ConfigurationListener listener) {
        ApolloListener apolloListener = listeners.get(group + key);
        if (apolloListener != null) {
            apolloListener.removeListener(listener);
            if (!apolloListener.hasInternalListener()) {
                dubboConfig.removeChangeListener(apolloListener);
            }
        }
    }

    /**
     * 读取配置。相关处理委托给 {@code url.getApplication}。
     *
     * @param key 键
     * @param group 分组
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getConfig(String,String,long)
     */
    @Override
    public String getConfig(String key, String group, long timeout) throws IllegalStateException {
        if (StringUtils.isNotEmpty(group)) {
            if (group.equals(url.getApplication())) {
                return ConfigService.getAppConfig().getProperty(key, null);
            } else {
                return ConfigService.getConfig(group).getProperty(key, null);
            }
        }
        return dubboConfig.getProperty(key, null);
    }

    /**
     * 读取属性集合。
     * {@code StringUtils.isEmpty(group)} 成立时返回 {@code dubboConfigFile.getContent()}。
     *
     * Recommend specify namespace and group when using Apollo.
     * <p>
     * <dubbo:config-center namespace="governance" group="dubbo" />, 'dubbo=governance' is for governance rules while
     * 'group=dubbo' is for properties files.
     *
     * @param key     default value is 'dubbo.properties', currently useless for Apollo.
     * @param group
     * @param timeout
     * @return
     * @throws IllegalStateException
     * @see org.apache.dubbo.common.config.configcenter.DynamicConfiguration#getProperties(String,String,long)
     */
    @Override
    public String getProperties(String key, String group, long timeout) throws IllegalStateException {
        if (StringUtils.isEmpty(group)) {
            return dubboConfigFile.getContent();
        }
        if (group.equals(url.getApplication())) {
            return ConfigService.getConfigFile(APOLLO_APPLICATION_KEY, ConfigFileFormat.Properties)
                    .getContent();
        }

        ConfigFile configFile = ConfigService.getConfigFile(group, ConfigFileFormat.Properties);
        if (configFile == null) {
            throw new IllegalStateException("There is no namespace named " + group + " in Apollo.");
        }
        return configFile.getContent();
    }

    /**
     * 读取内部属性。结果取自 {@code dubboConfig.getProperty(key, null)}。
     *
     * This method will be used by Configuration to get valid value at runtime.
     * The group is expected to be 'app level', which can be fetched from the 'config.appnamespace' in url if necessary.
     * But I think Apollo's inheritance feature of namespace can solve the problem .
     *
     * @param key 键
     * @see org.apache.dubbo.common.config.Configuration#getInternalProperty
     */
    @Override
    public String getInternalProperty(String key) {
        return dubboConfig.getProperty(key, null);
    }

    /**
     * 新建并返回 {@code ApolloListener}。
     *
     * Ignores the group parameter.
     *
     * @param key   property key the native listener will listen on
     * @param group to distinguish different set of properties
     * @return
     */
    private ApolloListener createTargetListener(String key, String group) {
        return new ApolloListener();
    }

    /**
     * Dubbo 配置中的监听器。承接 {@code ConfigChangeListener} 的约定。
     */
    public class ApolloListener implements ConfigChangeListener {

        /** 监听器集合。 */
        private Set<ConfigurationListener> listeners = new CopyOnWriteArraySet<>();

        ApolloListener() {}

        /**
         * 处理变更。其中读取变更类型的步骤交给 {@link #getChangeType}。
         *
         * @param changeEvent 变更事件
         */
        @Override
        public void onChange(com.ctrip.framework.apollo.model.ConfigChangeEvent changeEvent) {
            for (String key : changeEvent.changedKeys()) {
                ConfigChange change = changeEvent.getChange(key);
                if ("".equals(change.getNewValue())) {
                    logger.warn(
                            CONFIG_NOT_EFFECT_EMPTY_RULE_APOLLO,
                            "",
                            "",
                            "an empty rule is received for " + key + ", the current working rule is "
                                    + change.getOldValue() + ", the empty rule will not take effect.");
                    return;
                }

                ConfigChangedEvent event =
                        new ConfigChangedEvent(key, change.getNamespace(), change.getNewValue(), getChangeType(change));
                listeners.forEach(listener -> listener.process(event));

                MetricsEventBus.publish(ConfigCenterEvent.toChangeEvent(
                        applicationModel,
                        event.getKey(),
                        event.getGroup(),
                        ConfigCenterEvent.APOLLO_PROTOCOL,
                        ConfigChangeType.ADDED.name(),
                        SELF_INCREMENT_SIZE));
            }
        }

        /**
         * 读取变更类型。
         * {@code change.getChangeType() == PropertyChangeType.DELETED} 成立时返回 {@code ConfigChangeType.DELETED}。
         *
         * @param change 变更
         * @return 变更类型
         */
        private ConfigChangeType getChangeType(ConfigChange change) {
            if (change.getChangeType() == PropertyChangeType.DELETED) {
                return ConfigChangeType.DELETED;
            }
            return ConfigChangeType.MODIFIED;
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
         * 检查当前对象是否包含内部监听器。判定条件为 {@code listeners != null && listeners.size() > 0}。
         *
         * @return 条件是否成立
         */
        boolean hasInternalListener() {
            return listeners != null && listeners.size() > 0;
        }
    }
}
