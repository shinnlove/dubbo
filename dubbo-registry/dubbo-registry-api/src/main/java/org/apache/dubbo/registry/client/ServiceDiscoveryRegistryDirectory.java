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
package org.apache.dubbo.registry.client;

import org.apache.dubbo.common.ProtocolServiceKey;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.URLBuilder;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.constants.RegistryConstants;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.url.component.DubboServiceAddressURL;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.registry.AddressListener;
import org.apache.dubbo.registry.Constants;
import org.apache.dubbo.registry.ProviderFirstParams;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.integration.AbstractConfiguratorListener;
import org.apache.dubbo.registry.integration.DynamicDirectory;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.RpcServiceContext;
import org.apache.dubbo.rpc.cluster.Configurator;
import org.apache.dubbo.rpc.cluster.RouterChain;
import org.apache.dubbo.rpc.cluster.SingleRouterChain;
import org.apache.dubbo.rpc.cluster.directory.StaticDirectory;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DISABLED_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ENABLED_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INSTANCE_REGISTER_MODE;
import static org.apache.dubbo.common.constants.CommonConstants.IS_EXTRA;
import static org.apache.dubbo.common.constants.CommonConstants.PREFERRED_PROTOCOL;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_DESTROY_INVOKER;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_REFER_INVOKER;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_UNSUPPORTED;
import static org.apache.dubbo.common.constants.RegistryConstants.DEFAULT_HASHMAP_LOAD_FACTOR;
import static org.apache.dubbo.common.constants.RegistryConstants.EMPTY_PROTOCOL;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTER_MODE_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_TYPE_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.SERVICE_REGISTRY_TYPE;
import static org.apache.dubbo.registry.Constants.CONFIGURATORS_SUFFIX;
import static org.apache.dubbo.rpc.model.ScopeModelUtil.getModuleModel;

/**
 * 消费端保存应用级发现的地址快照。它将实例端点转换为可复用的协议 Invoker，并以一次目录刷新把新的候选集合提供给后续调用。
 */
public class ServiceDiscoveryRegistryDirectory<T> extends DynamicDirectory<T> {
    /** 记录 ServiceDiscoveryRegistryDirectory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ServiceDiscoveryRegistryDirectory.class);

    /**
     * 按协议服务键和地址索引的已建调用器。连续两批通知之间可复用连接与引用。
     *
     * instance address to invoker mapping.
     * The initial value is null and the midway may be assigned to null, please use the local variable reference
     */
    private volatile Map<ProtocolServiceKeyWithAddress, Invoker<T>> urlInvokerMap;

    /** 服务引用配置监听器。 */
    private volatile ReferenceConfigurationListener referenceConfigurationListener;

    private volatile boolean enableConfigurationListen = true;

    /** 原始URL集合。由 {@link #unSubscribe} 更新的状态。 */
    private volatile List<URL> originalUrls = null;

    /** {@code overrideQueryMap}的索引，映射类型为 {@code Map<String, String>}。 */
    private volatile Map<String, String> overrideQueryMap;

    /** 提供者首项参数集合。 */
    private final Set<String> providerFirstParams;

    /** 模块作用域模型。 */
    private final ModuleModel moduleModel;

    /** 消费者协议服务键。 */
    private final ProtocolServiceKey consumerProtocolServiceKey;

    /** {@code customizedConsumerUrlMap}的索引，映射类型为 {@code ConcurrentMap<ProtocolServiceKey, URL>}。 */
    private final ConcurrentMap<ProtocolServiceKey, URL> customizedConsumerUrlMap = new ConcurrentHashMap<>();

    /**
     * 使用服务接口类型、URL 创建 {@code ServiceDiscoveryRegistryDirectory}。
     *
     * @param serviceType 服务接口类型
     * @param url 本次操作使用的 URL
     */
    public ServiceDiscoveryRegistryDirectory(Class<T> serviceType, URL url) {
        super(serviceType, url);
        moduleModel = getModuleModel(url.getScopeModel());

        Set<ProviderFirstParams> providerFirstParams = url.getOrDefaultApplicationModel()
                .getExtensionLoader(ProviderFirstParams.class)
                .getSupportedExtensionInstances();
        if (CollectionUtils.isEmpty(providerFirstParams)) {
            this.providerFirstParams = null;
        } else {
            if (providerFirstParams.size() == 1) {
                this.providerFirstParams = Collections.unmodifiableSet(
                        providerFirstParams.iterator().next().params());
            } else {
                Set<String> params = new HashSet<>();
                for (ProviderFirstParams paramsFilter : providerFirstParams) {
                    if (paramsFilter.params() == null) {
                        break;
                    }
                    params.addAll(paramsFilter.params());
                }
                this.providerFirstParams = Collections.unmodifiableSet(params);
            }
        }

        String protocol = consumerUrl.getParameter(PROTOCOL_KEY, consumerUrl.getProtocol());
        consumerProtocolServiceKey = new ProtocolServiceKey(
                consumerUrl.getServiceInterface(),
                consumerUrl.getVersion(),
                consumerUrl.getGroup(),
                !CommonConstants.CONSUMER.equals(protocol) ? protocol : null);
    }

    /**
     * 相关处理委托给 {@code super.doList}。
     *
     * @param invokers 候选调用器集合
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#doList
     */
    @Override
    public List<Invoker<T>> doList(
            SingleRouterChain<T> singleRouterChain, BitList<Invoker<T>> invokers, Invocation invocation) {
        try {
            return super.doList(singleRouterChain, invokers, invocation);
        } catch (RpcException error) {
            URL registryUrl = getUrl();
            URL reference = getConsumerUrl();
            boolean nativeRegistry =
                    "xds".equals(registryUrl.getProtocol()) || "xds".equals(registryUrl.getParameter(REGISTRY_KEY));
            if (nativeRegistry
                    && "dubbo".equals(reference.getParameter(PROTOCOL_KEY, reference.getProtocol()))
                    && error.isForbidden()
                    && forbidden
                    && isEmpty()) {
                // Binary discovery keeps its ordinary Cluster policy. Classify only the directory
                // failure before dispatch; a provider authorization failure is never caught here.
                throw new RpcException(
                        RpcException.NETWORK_EXCEPTION, "Native xDS has no discovered binary providers", error);
            }
            throw error;
        }
    }

    /**
     * 其中读取消费者配置监听器的步骤交给 {@link #getConsumerConfigurationListener}。
     *
     * @param url 描述本次注册或订阅对象的 URL
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#subscribe
     */
    @Override
    public void subscribe(URL url) {
        if (moduleModel
                .modelEnvironment()
                .getConfiguration()
                .convert(Boolean.class, Constants.ENABLE_CONFIGURATION_LISTEN, true)) {
            enableConfigurationListen = true;
            getConsumerConfigurationListener(moduleModel).addNotifyListener(this);
            referenceConfigurationListener = new ReferenceConfigurationListener(this.moduleModel, this, url);
        } else {
            enableConfigurationListen = false;
        }
        super.subscribe(url);
    }

    /**
     * 读取消费者配置监听器。
     *
     * @param moduleModel 模块作用域模型
     * @return 消费者配置监听器
     */
    private ConsumerConfigurationListener getConsumerConfigurationListener(ModuleModel moduleModel) {
        return moduleModel
                .getBeanFactory()
                .getOrRegisterBean(
                        ConsumerConfigurationListener.class, type -> new ConsumerConfigurationListener(moduleModel));
    }

    /**
     * 其中读取消费者配置监听器的步骤交给 {@link #getConsumerConfigurationListener}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#unSubscribe
     */
    @Override
    public void unSubscribe(URL url) {
        super.unSubscribe(url);
        this.originalUrls = null;
        if (moduleModel
                .modelEnvironment()
                .getConfiguration()
                .convert(Boolean.class, Constants.ENABLE_CONFIGURATION_LISTEN, true)) {
            getConsumerConfigurationListener(moduleModel).removeNotifyListener(this);
            referenceConfigurationListener.stop();
        }
    }

    /**
     * 其中读取消费者配置监听器的步骤交给 {@link #getConsumerConfigurationListener}。
     *
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#destroy
     */
    @Override
    public void destroy() {
        super.destroy();
        if (moduleModel
                .modelEnvironment()
                .getConfiguration()
                .convert(Boolean.class, Constants.ENABLE_CONFIGURATION_LISTEN, true)) {
            getConsumerConfigurationListener(moduleModel).removeNotifyListener(this);
            referenceConfigurationListener.stop();
        }
    }

    /**
     * 构造路由链。相关处理委托给 {@code this.setRouterChain}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#buildRouterChain
     */
    @Override
    public void buildRouterChain(URL url) {
        this.setRouterChain(
                RouterChain.buildChain(getInterface(), url.addParameter(REGISTRY_TYPE_KEY, SERVICE_REGISTRY_TYPE)));
    }

    /**
     * 串行消费地址通知，按扩展点调整实例 URL 后刷新目录。
     *
     * @param instanceUrls 本次推送的实例地址
     * @see org.apache.dubbo.registry.NotifyListener#notify
     */
    @Override
    public synchronized void notify(List<URL> instanceUrls) {
        if (isDestroyed()) {
            return;
        }
        diagnostics.received(instanceUrls, "application");
        // Set the context of the address notification thread.
        RpcServiceContext.getServiceContext().setConsumerUrl(getConsumerUrl());

        //  3.x added for extend URL address
        ExtensionLoader<AddressListener> addressListenerExtensionLoader =
                getUrl().getOrDefaultModuleModel().getExtensionLoader(AddressListener.class);
        List<AddressListener> supportedListeners =
                addressListenerExtensionLoader.getActivateExtension(getUrl(), (String[]) null);
        if (supportedListeners != null && !supportedListeners.isEmpty()) {
            for (AddressListener addressListener : supportedListeners) {
                instanceUrls = addressListener.notify(instanceUrls, getConsumerUrl(), this);
            }
        }

        refreshOverrideAndInvoker(instanceUrls);
    }

    // RefreshOverrideAndInvoker will be executed by registryCenter and configCenter, so it should be synchronized.
    /**
     * 内部调用 {@link #overrideDirectoryWithConfigurator}。
     *
     * @param instanceUrls 本次推送的实例地址
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#refreshOverrideAndInvoker
     */
    @Override
    protected synchronized void refreshOverrideAndInvoker(List<URL> instanceUrls) {
        // mock zookeeper://xxx?mock=return null
        this.directoryUrl = overrideDirectoryWithConfigurator(getOriginalConsumerUrl());
        refreshInvoker(instanceUrls);
    }

    /**
     * 内部调用 {@code overrideWithConfigurators}。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    protected URL overrideDirectoryWithConfigurator(URL url) {
        // override url with configurator from "app-name.configurators"
        url = overrideWithConfigurators(
                getConsumerConfigurationListener(moduleModel).getConfigurators(), url);

        // override url with configurator from configurators from "service-name.configurators"
        if (referenceConfigurationListener != null) {
            url = overrideWithConfigurators(referenceConfigurationListener.getConfigurators(), url);
        }

        return url;
    }

    /**
     * 相关处理委托给 {@code interfaceAddressURL.getOverrideURL}。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    private URL overrideWithConfigurators(List<Configurator> configurators, URL url) {
        if (CollectionUtils.isNotEmpty(configurators)) {
            if (url instanceof DubboServiceAddressURL) {
                DubboServiceAddressURL interfaceAddressURL = (DubboServiceAddressURL) url;
                URL overriddenURL = interfaceAddressURL.getOverrideURL();
                if (overriddenURL == null) {
                    String appName = interfaceAddressURL.getApplication();
                    String side = interfaceAddressURL.getSide();
                    overriddenURL = URLBuilder.from(interfaceAddressURL)
                            .clearParameters()
                            .addParameter(APPLICATION_KEY, appName)
                            .addParameter(SIDE_KEY, side)
                            .build();
                }
                for (Configurator configurator : configurators) {
                    overriddenURL = configurator.configure(overriddenURL);
                }
                url = new DubboServiceAddressURL(
                        interfaceAddressURL.getUrlAddress(),
                        interfaceAddressURL.getUrlParam(),
                        interfaceAddressURL.getConsumerURL(),
                        (ServiceConfigURL) overriddenURL);
            } else {
                for (Configurator configurator : configurators) {
                    url = configurator.configure(url);
                }
            }
        }
        return url;
    }

    /**
     * 内部调用 {@code overrideWithConfigurators}。
     *
     * @param providerUrl 提供者URL
     */
    protected InstanceAddressURL overrideWithConfigurator(InstanceAddressURL providerUrl) {
        // override url with configurator from "app-name.configurators"
        providerUrl = overrideWithConfigurators(
                getConsumerConfigurationListener(moduleModel).getConfigurators(), providerUrl);

        // override url with configurator from configurators from "service-name.configurators"
        if (referenceConfigurationListener != null) {
            providerUrl = overrideWithConfigurators(referenceConfigurationListener.getConfigurators(), providerUrl);
        }

        return providerUrl;
    }

    /**
     * 相关处理委托给 {@code overrideInstanceAddressURL.addParameters}。
     *
     * @param url 本次操作使用的 URL
     */
    private InstanceAddressURL overrideWithConfigurators(List<Configurator> configurators, InstanceAddressURL url) {
        if (CollectionUtils.isNotEmpty(configurators)) {
            // wrap url
            OverrideInstanceAddressURL overrideInstanceAddressURL = new OverrideInstanceAddressURL(url);
            if (overrideQueryMap != null) {
                // override app-level configs
                overrideInstanceAddressURL =
                        (OverrideInstanceAddressURL) overrideInstanceAddressURL.addParameters(overrideQueryMap);
            }
            for (Configurator configurator : configurators) {
                overrideInstanceAddressURL =
                        (OverrideInstanceAddressURL) configurator.configure(overrideInstanceAddressURL);
            }
            return overrideInstanceAddressURL;
        }
        return url;
    }

    /**
     * 判断服务发现组件条件是否成立。该实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.cluster.Directory#isServiceDiscovery
     */
    @Override
    public boolean isServiceDiscovery() {
        return true;
    }

    /**
     * 相关处理委托给 {@code serviceListener.isDestroyed}。
     *
     * This implementation makes sure all application names related to serviceListener received address notification.
     * <p>
     * FIXME, make sure deprecated "interface-application" mapping item be cleared in time.
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#isNotificationReceived
     */
    @Override
    public boolean isNotificationReceived() {
        return serviceListener == null
                || serviceListener.isDestroyed()
                || serviceListener.getAllInstances().size()
                        == serviceListener.getServiceNames().size();
    }

    /**
     * 区分显式 empty 协议、普通空列表和有效地址。显式清空撤销旧 Invoker，普通空列表保留已有集合。
     * 正常更新先构建新表，再切换列表并清理过期项。
     *
     * @param invokerUrls 本次推送的提供者地址
     */
    private void refreshInvoker(List<URL> invokerUrls) {
        Assert.notNull(invokerUrls, "invokerUrls should not be null, use EMPTY url to clear current addresses.");
        this.originalUrls = invokerUrls;

        // 单个 empty 协议地址明确要求撤销旧候选。普通空推送稍后走保护分支。
        if (invokerUrls.size() == 1 && EMPTY_PROTOCOL.equals(invokerUrls.get(0).getProtocol())) {
            logger.warn(
                    PROTOCOL_UNSUPPORTED,
                    "",
                    "",
                    String.format(
                            "Received url with EMPTY protocol from registry %s, will clear all available addresses.",
                            this));
            refreshRouter(
                    BitList.emptyList(), () -> this.forbidden = true // Forbid to access
                    );
            destroyAllInvokers(); // Close all invokers
        } else {
            this.forbidden = false; // Allow accessing
            // 普通空集合可能是一次不完整推送，因此保留现有调用器。
            if (CollectionUtils.isEmpty(invokerUrls)) {
                diagnostics.rejected("EMPTY_PROTECTION", 0);
                logger.warn(
                        PROTOCOL_UNSUPPORTED,
                        "",
                        "",
                        String.format(
                                "Received empty url list from registry %s, will ignore for protection purpose.", this));
                return;
            }

            int originSize = invokerUrls.size();
            invokerUrls = invokerUrls.stream().distinct().collect(Collectors.toList());
            if (invokerUrls.size() != originSize) {
                logger.info("Received duplicated invoker urls changed event from registry. "
                        + "Registry type: instance. "
                        + "Service Key: "
                        + getConsumerUrl().getServiceKey() + ". "
                        + "Notify Urls Size : " + originSize + ". "
                        + "Distinct Urls Size: " + invokerUrls.size() + ".");
            }

            // use local reference to avoid NPE as this.urlInvokerMap will be set null concurrently at
            // destroyAllInvokers().
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> localUrlInvokerMap = this.urlInvokerMap;
            // can't use local reference as oldUrlInvokerMap's mappings might be removed directly at toInvokers().
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> oldUrlInvokerMap = null;
            if (localUrlInvokerMap != null) {
                // the initial capacity should be set greater than the maximum number of entries divided by the load
                // factor to avoid resizing.
                oldUrlInvokerMap =
                        new LinkedHashMap<>(Math.round(1 + localUrlInvokerMap.size() / DEFAULT_HASHMAP_LOAD_FACTOR));
                localUrlInvokerMap.forEach(oldUrlInvokerMap::put);
            }
            long conversionStarted = System.nanoTime();
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> newUrlInvokerMap =
                    toInvokers(oldUrlInvokerMap, invokerUrls); // Translate url list to Invoker map
            diagnostics.converted(invokerUrls.size(), newUrlInvokerMap.size(), conversionStarted);
            logger.info(String.format("Refreshed invoker size %s from registry %s", newUrlInvokerMap.size(), this));

            if (CollectionUtils.isEmptyMap(newUrlInvokerMap)) {
                diagnostics.rejected("NO_INVOKER_CREATED", invokerUrls.size());
                logger.error(
                        PROTOCOL_UNSUPPORTED,
                        "",
                        "",
                        "Unsupported protocol.",
                        new IllegalStateException(String.format(
                                "Cannot create invokers from url address list (total %s)", invokerUrls.size())));
                return;
            }
            List<Invoker<T>> newInvokers = Collections.unmodifiableList(new ArrayList<>(newUrlInvokerMap.values()));
            BitList<Invoker<T>> finalInvokers =
                    multiGroup ? new BitList<>(toMergeInvokerList(newInvokers)) : new BitList<>(newInvokers);
            // pre-route and build cache
            refreshRouter(finalInvokers.clone(), () -> this.setInvokers(finalInvokers));
            // 新地址与调用器的索引已就位，之后再清理旧表中不再使用的对象。
            this.urlInvokerMap = newUrlInvokerMap;

            if (oldUrlInvokerMap != null) {
                try {
                    destroyUnusedInvokers(oldUrlInvokerMap, newUrlInvokerMap); // Close the unused Invoker
                } catch (Exception e) {
                    logger.warn(PROTOCOL_FAILED_DESTROY_INVOKER, "", "", "destroyUnusedInvokers error. ", e);
                }
            }
        }

        // notify invokers refreshed
        this.invokersChanged();

        logger.info("Received invokers changed event from registry. " + "Registry type: instance. "
                + "Service Key: "
                + getConsumerUrl().getServiceKey() + ". " + "Urls Size : "
                + invokerUrls.size() + ". " + "Invokers Size : "
                + getInvokers().size() + ". " + "Available Size: "
                + getValidInvokers().size() + ". " + "Available Invokers : "
                + joinValidInvokerAddresses());
    }

    /**
     * 匹配消费者需要的协议与服务键，复用仍有效的 Invoker。需要新端点时通过协议引用创建，供新目录快照使用。
     *
     * Turn urls into invokers, and if url has been refer, will not re-reference.
     * the items that will be put into newUrlInvokeMap will be removed from oldUrlInvokerMap.
     *
     * @param oldUrlInvokerMap it might be modified during the process.
     * @param urls
     * @return invokers
     */
    private Map<ProtocolServiceKeyWithAddress, Invoker<T>> toInvokers(
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> oldUrlInvokerMap, List<URL> urls) {
        Map<ProtocolServiceKeyWithAddress, Invoker<T>> newUrlInvokerMap =
                new ConcurrentHashMap<>(urls == null ? 1 : (int) (urls.size() / 0.75f + 1));
        if (urls == null || urls.isEmpty()) {
            return newUrlInvokerMap;
        }

        for (URL url : urls) {
            InstanceAddressURL instanceAddressURL = (InstanceAddressURL) url;
            if (EMPTY_PROTOCOL.equals(instanceAddressURL.getProtocol())) {
                continue;
            }
            if (!getUrl().getOrDefaultFrameworkModel()
                    .getExtensionLoader(Protocol.class)
                    .hasExtension(instanceAddressURL.getProtocol())) {

                // 4-1 - Unsupported protocol

                logger.error(
                        PROTOCOL_UNSUPPORTED,
                        "protocol extension does not installed",
                        "",
                        "Unsupported protocol.",
                        new IllegalStateException("Unsupported protocol " + instanceAddressURL.getProtocol()
                                + " in notified url: "
                                + instanceAddressURL + " from registry " + getUrl().getAddress() + " to consumer "
                                + NetUtils.getLocalHost() + ", supported protocol: "
                                + getUrl().getOrDefaultFrameworkModel()
                                        .getExtensionLoader(Protocol.class)
                                        .getSupportedExtensions()));

                continue;
            }

            instanceAddressURL.setProviderFirstParams(providerFirstParams);

            // Override provider urls if needed
            if (enableConfigurationListen) {
                instanceAddressURL = overrideWithConfigurator(instanceAddressURL);
            }

            // filter all the service available (version wildcard, group wildcard, protocol wildcard)
            List<ProtocolServiceKey> matchedProtocolServiceKeys =
                    getMatchedProtocolServiceKeys(instanceAddressURL, true);
            if (CollectionUtils.isEmpty(matchedProtocolServiceKeys)) {
                // if preferred protocol is not specified, use the default main protocol
                matchedProtocolServiceKeys = getMatchedProtocolServiceKeys(instanceAddressURL, false);
            }

            // see org.apache.dubbo.common.ProtocolServiceKey.isSameWith
            // check if needed to override the consumer url
            boolean shouldWrap = matchedProtocolServiceKeys.size() != 1
                    || !consumerProtocolServiceKey.isSameWith(matchedProtocolServiceKeys.get(0));

            for (ProtocolServiceKey matchedProtocolServiceKey : matchedProtocolServiceKeys) {
                ProtocolServiceKeyWithAddress protocolServiceKeyWithAddress = new ProtocolServiceKeyWithAddress(
                        matchedProtocolServiceKey,
                        instanceAddressURL.getInstance().getAddressIdentity());
                Invoker<T> invoker =
                        oldUrlInvokerMap == null ? null : oldUrlInvokerMap.get(protocolServiceKeyWithAddress);
                if (invoker == null
                        || urlChanged(
                                invoker,
                                instanceAddressURL,
                                matchedProtocolServiceKey)) { // Not in the cache, refer again
                    try {
                        boolean enabled;
                        if (instanceAddressURL.hasParameter(DISABLED_KEY)) {
                            enabled = !instanceAddressURL.getParameter(DISABLED_KEY, false);
                        } else {
                            enabled = instanceAddressURL.getParameter(ENABLED_KEY, true);
                        }
                        if (enabled) {
                            if (shouldWrap) {
                                URL newConsumerUrl = ConcurrentHashMapUtils.computeIfAbsent(
                                        customizedConsumerUrlMap, matchedProtocolServiceKey, k -> consumerUrl
                                                .setProtocol(k.getProtocol())
                                                .addParameter(CommonConstants.GROUP_KEY, k.getGroup())
                                                .addParameter(CommonConstants.VERSION_KEY, k.getVersion()));
                                RpcContext.getServiceContext().setConsumerUrl(newConsumerUrl);
                                invoker = new InstanceWrappedInvoker<>(
                                        protocol.refer(serviceType, instanceAddressURL),
                                        newConsumerUrl,
                                        matchedProtocolServiceKey);
                            } else {
                                invoker = protocol.refer(serviceType, instanceAddressURL);
                            }
                        }
                    } catch (Throwable t) {
                        logger.error(
                                PROTOCOL_FAILED_REFER_INVOKER,
                                "",
                                "",
                                "Failed to refer invoker for interface:" + serviceType + ",url:(" + instanceAddressURL
                                        + ")" + t.getMessage(),
                                t);
                    }
                    if (invoker != null) { // Put new invoker in cache
                        newUrlInvokerMap.put(protocolServiceKeyWithAddress, invoker);
                    }
                } else {
                    newUrlInvokerMap.put(protocolServiceKeyWithAddress, invoker);
                    oldUrlInvokerMap.remove(protocolServiceKeyWithAddress, invoker);
                }
            }
        }
        return newUrlInvokerMap;
    }

    /**
     * 相关处理委托给 {@code instanceAddressURL.getPort}。
     *
     * @param instanceAddressURL 实例地址URL
     */
    private List<ProtocolServiceKey> getMatchedProtocolServiceKeys(
            InstanceAddressURL instanceAddressURL, boolean needPreferred) {
        int port = instanceAddressURL.getPort();
        return instanceAddressURL.getMetadataInfo().getMatchedServiceInfos(consumerProtocolServiceKey).stream()
                .filter(serviceInfo -> serviceInfo.getPort() <= 0 || serviceInfo.getPort() == port)
                // special filter for extra protocols.
                .filter(serviceInfo -> {
                    if (StringUtils.isNotEmpty(
                            consumerProtocolServiceKey
                                    .getProtocol())) { // if consumer side protocol is specified, use all
                        // the protocols we got in hand now directly
                        return true;
                    } else {
                        // if consumer side protocol is not specified, choose the preferred or default main protocol
                        if (needPreferred) {
                            return serviceInfo.getProtocol().equals(serviceInfo.getParameter(PREFERRED_PROTOCOL));
                        } else {
                            return StringUtils.isEmpty(serviceInfo.getParameter(IS_EXTRA));
                        }
                    }
                })
                .map(MetadataInfo.ServiceInfo::getProtocolServiceKey)
                .collect(Collectors.toList());
    }

    /**
     * {@code !newURL.getInstance().equals(oldURL.getInstance())} 成立时返回 {@code true}。
     * 相关处理委托给 {@code invoker.getUrl}。
     *
     * @param invoker 调用器
     * @param protocolServiceKey 带协议的服务键
     * @return 条件是否成立
     */
    private boolean urlChanged(Invoker<T> invoker, InstanceAddressURL newURL, ProtocolServiceKey protocolServiceKey) {
        InstanceAddressURL oldURL = (InstanceAddressURL) invoker.getUrl();

        if (!newURL.getInstance().equals(oldURL.getInstance())) {
            return true;
        }

        if (oldURL instanceof OverrideInstanceAddressURL || newURL instanceof OverrideInstanceAddressURL) {
            if (!(oldURL instanceof OverrideInstanceAddressURL && newURL instanceof OverrideInstanceAddressURL)) {
                // sub-class changed
                return true;
            } else {
                if (!((OverrideInstanceAddressURL) oldURL)
                        .getOverrideParams()
                        .equals(((OverrideInstanceAddressURL) newURL).getOverrideParams())) {
                    return true;
                }
            }
        }

        MetadataInfo.ServiceInfo oldServiceInfo =
                oldURL.getMetadataInfo().getValidServiceInfo(protocolServiceKey.toString());
        if (null == oldServiceInfo) {
            return false;
        }

        return !oldServiceInfo.equals(newURL.getMetadataInfo().getValidServiceInfo(protocolServiceKey.toString()));
    }

    /**
     * 相关处理委托给 {@code mergedInvokers.addAll}。
     *
     * @param invokers 候选调用器集合
     */
    private List<Invoker<T>> toMergeInvokerList(List<Invoker<T>> invokers) {
        List<Invoker<T>> mergedInvokers = new ArrayList<>();
        Map<String, List<Invoker<T>>> groupMap = new HashMap<>();
        for (Invoker<T> invoker : invokers) {
            String group = invoker.getUrl().getGroup("");
            groupMap.computeIfAbsent(group, k -> new ArrayList<>());
            groupMap.get(group).add(invoker);
        }

        if (groupMap.size() == 1) {
            mergedInvokers.addAll(groupMap.values().iterator().next());
        } else if (groupMap.size() > 1) {
            for (List<Invoker<T>> groupList : groupMap.values()) {
                StaticDirectory<T> staticDirectory = new StaticDirectory<>(groupList);
                staticDirectory.buildRouterChain();
                mergedInvokers.add(cluster.join(staticDirectory, false));
            }
        } else {
            mergedInvokers = invokers;
        }
        return mergedInvokers;
    }

    /**
     * 执行期间释放 {@code invoker}。
     *
     * Close all invokers
     *
     * @see org.apache.dubbo.registry.integration.DynamicDirectory#destroyAllInvokers
     */
    @Override
    protected void destroyAllInvokers() {
        Map<ProtocolServiceKeyWithAddress, Invoker<T>> localUrlInvokerMap = this.urlInvokerMap; // local reference
        if (localUrlInvokerMap != null) {
            for (Invoker<T> invoker : new ArrayList<>(localUrlInvokerMap.values())) {
                try {
                    invoker.destroy();
                } catch (Throwable t) {
                    logger.warn(
                            PROTOCOL_FAILED_DESTROY_INVOKER,
                            "",
                            "",
                            "Failed to destroy service " + serviceKey + " to provider " + invoker.getUrl(),
                            t);
                }
            }
            localUrlInvokerMap.clear();
        }

        this.urlInvokerMap = null;
        this.destroyInvokers();
    }

    /**
     * 通过 {@code metas} 记录键值映射。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#getDirectoryMeta
     */
    @Override
    protected Map<String, String> getDirectoryMeta() {
        String registryKey = Optional.ofNullable(getRegistry())
                .map(Registry::getUrl)
                .map(url -> url.getParameter(
                        RegistryConstants.REGISTRY_CLUSTER_KEY,
                        url.getParameter(RegistryConstants.REGISTRY_KEY, url.getProtocol())))
                .orElse("unknown");
        Map<String, String> metas = new HashMap<>();
        metas.put(REGISTRY_KEY, registryKey);
        metas.put(REGISTER_MODE_KEY, INSTANCE_REGISTER_MODE);
        return metas;
    }

    /**
     * {@code oldUrlInvokerMap == null || oldUrlInvokerMap.size() == 0} 成立时直接结束处理。
     * 内部调用 {@link #destroyAllInvokers}。
     *
     * Check whether the invoker in the cache needs to be destroyed
     * If set attribute of url: refer.autodestroy=false, the invokers will only increase without decreasing,there may be a refer leak
     *
     * @param oldUrlInvokerMap
     * @param newUrlInvokerMap
     */
    private void destroyUnusedInvokers(
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> oldUrlInvokerMap,
            Map<ProtocolServiceKeyWithAddress, Invoker<T>> newUrlInvokerMap) {
        if (newUrlInvokerMap == null || newUrlInvokerMap.size() == 0) {
            destroyAllInvokers();
            return;
        }

        if (oldUrlInvokerMap == null || oldUrlInvokerMap.size() == 0) {
            return;
        }

        for (Map.Entry<ProtocolServiceKeyWithAddress, Invoker<T>> entry : oldUrlInvokerMap.entrySet()) {
            Invoker<T> invoker = entry.getValue();
            if (invoker != null) {
                try {
                    invoker.destroy();
                    if (logger.isDebugEnabled()) {
                        logger.debug("destroy invoker[" + invoker.getUrl() + "] success. ");
                    }
                } catch (Exception e) {
                    logger.warn(
                            PROTOCOL_FAILED_DESTROY_INVOKER,
                            "",
                            "",
                            "destroy invoker[" + invoker.getUrl() + "]failed." + e.getMessage(),
                            e);
                }
            }
        }
        logger.info(oldUrlInvokerMap.size() + " deprecated invokers deleted.");
    }

    /**
     * 应用级服务发现中的监听器。
     * 承接 {@link org.apache.dubbo.registry.integration.AbstractConfiguratorListener} 的约定。
     */
    private class ReferenceConfigurationListener extends AbstractConfiguratorListener {
        /** 调用目录。 */
        private final ServiceDiscoveryRegistryDirectory<?> directory;

        private final URL url;

        /**
         * 构造时保存调用目录、URL。
         *
         * @param moduleModel 模块作用域模型
         * @param directory 调用目录
         * @param url 本次操作使用的 URL
         */
        ReferenceConfigurationListener(
                ModuleModel moduleModel, ServiceDiscoveryRegistryDirectory<?> directory, URL url) {
            super(moduleModel);
            this.directory = directory;
            this.url = url;
            this.initWith(DynamicConfiguration.getRuleKey(url) + CONFIGURATORS_SUFFIX);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code this.stopListen(DynamicConfiguration.getRuleKey(url) + CONFIGURATORS_SUFFIX)}。
         */
        void stop() {
            this.stopListen(DynamicConfiguration.getRuleKey(url) + CONFIGURATORS_SUFFIX);
        }

        /**
         * 相关处理委托给 {@code directory.refreshOverrideAndInvoker}。
         *
         * @see org.apache.dubbo.registry.integration.AbstractConfiguratorListener#notifyOverrides
         */
        @Override
        protected void notifyOverrides() {
            // to notify configurator/router changes
            if (directory.originalUrls != null) {
                URL backup = RpcContext.getServiceContext().getConsumerUrl();
                RpcContext.getServiceContext().setConsumerUrl(directory.getConsumerUrl());
                directory.refreshOverrideAndInvoker(directory.originalUrls);
                RpcContext.getServiceContext().setConsumerUrl(backup);
            }
        }
    }

    /**
     * 应用级服务发现中的监听器。
     * 承接 {@link org.apache.dubbo.registry.integration.AbstractConfiguratorListener} 的约定。
     */
    private static class ConsumerConfigurationListener extends AbstractConfiguratorListener {
        /** 监听器集合。 */
        private final List<ServiceDiscoveryRegistryDirectory<?>> listeners = new CopyOnWriteArrayList<>();

        /**
         * 将 {@code moduleModel} 传给父类构造器。
         *
         * @param moduleModel 模块作用域模型
         */
        ConsumerConfigurationListener(ModuleModel moduleModel) {
            super(moduleModel);
        }

        /**
         * 添加地址通知监听器。通过 {@code this.listeners} 追加条目。
         *
         * @param listener 监听器
         */
        void addNotifyListener(ServiceDiscoveryRegistryDirectory<?> listener) {
            if (listeners.isEmpty()) {
                this.initWith(moduleModel.getApplicationModel().getApplicationName() + CONFIGURATORS_SUFFIX);
            }
            this.listeners.add(listener);
        }

        /**
         * 移除地址通知监听器。通过 {@code this.listeners} 移除相应条目。
         *
         * @param listener 监听器
         */
        void removeNotifyListener(ServiceDiscoveryRegistryDirectory<?> listener) {
            this.listeners.remove(listener);
            if (listeners.isEmpty()) {
                this.stopListen(moduleModel.getApplicationModel().getApplicationName() + CONFIGURATORS_SUFFIX);
            }
        }

        /**
         * 相关处理委托给 {@code listeners.forEach}。
         *
         * @see org.apache.dubbo.registry.integration.AbstractConfiguratorListener#notifyOverrides
         */
        @Override
        protected void notifyOverrides() {
            listeners.forEach(listener -> {
                if (listener.originalUrls != null) {
                    URL backup = RpcContext.getServiceContext().getConsumerUrl();
                    RpcContext.getServiceContext().setConsumerUrl(listener.getConsumerUrl());
                    listener.refreshOverrideAndInvoker(listener.originalUrls);
                    RpcContext.getServiceContext().setConsumerUrl(backup);
                }
            });
        }
    }

    /**
     * 应用级服务发现中的 {@code ProtocolServiceKeyWithAddress}。
     * 承接 {@link org.apache.dubbo.common.ProtocolServiceKey} 的约定。
     */
    public static final class ProtocolServiceKeyWithAddress extends ProtocolServiceKey {
        /** 地址。保存 {@link #getAddress} 返回的值。 */
        private final String address;

        /**
         * 构造时保存地址。
         *
         * @param protocolServiceKey 带协议的服务键
         * @param address 地址
         */
        public ProtocolServiceKeyWithAddress(ProtocolServiceKey protocolServiceKey, String address) {
            super(
                    protocolServiceKey.getInterfaceName(),
                    protocolServiceKey.getVersion(),
                    protocolServiceKey.getGroup(),
                    protocolServiceKey.getProtocol());
            this.address = address;
        }

        /**
         * 读取地址。
         *
         * @return 地址
         */
        public String getAddress() {
            return address;
        }

        /**
         * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
         *
         * @see org.apache.dubbo.common.ProtocolServiceKey#equals
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            if (!super.equals(o)) {
                return false;
            }
            ProtocolServiceKeyWithAddress that = (ProtocolServiceKeyWithAddress) o;
            return Objects.equals(address, that.address);
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(super.hashCode(), address)}。
         *
         * @see org.apache.dubbo.common.ProtocolServiceKey#hashCode
         */
        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), address);
        }
    }

    /**
     * 应用级服务发现中的 {@code InstanceWrappedInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
     */
    public static final class InstanceWrappedInvoker<T> implements Invoker<T> {
        /** 持有原始发布配置的调用器。 */
        private final Invoker<T> originInvoker;

        private final URL newConsumerUrl;

        /** 带协议的服务键。 */
        private final ProtocolServiceKey protocolServiceKey;

        /**
         * 构造时保存持有原始发布配置的调用器、{@code newConsumerUrl}、带协议的服务键。
         *
         * @param originInvoker 持有原始发布配置的调用器
         * @param protocolServiceKey 带协议的服务键
         */
        public InstanceWrappedInvoker(
                Invoker<T> originInvoker, URL newConsumerUrl, ProtocolServiceKey protocolServiceKey) {
            this.originInvoker = originInvoker;
            this.newConsumerUrl = newConsumerUrl;
            this.protocolServiceKey = protocolServiceKey;
        }

        /**
         * 读取接口。结果取自 {@code originInvoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.Invoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return originInvoker.getInterface();
        }

        /**
         * 相关处理委托给 {@code copiedInvocation.setObjectAttachment}。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.Invoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            // override consumer url with real protocol service key
            RpcContext.getServiceContext().setConsumerUrl(newConsumerUrl);
            // recreate invocation due to the protocol service key changed
            RpcInvocation copiedInvocation = new RpcInvocation(
                    invocation.getTargetServiceUniqueName(),
                    invocation.getServiceModel(),
                    invocation.getMethodName(),
                    invocation.getServiceName(),
                    protocolServiceKey.toString(),
                    invocation.getParameterTypes(),
                    invocation.getArguments(),
                    invocation.getObjectAttachments(),
                    invocation.getInvoker(),
                    invocation.getAttributes(),
                    invocation instanceof RpcInvocation ? ((RpcInvocation) invocation).getInvokeMode() : null);
            copiedInvocation.setObjectAttachment(CommonConstants.GROUP_KEY, protocolServiceKey.getGroup());
            copiedInvocation.setObjectAttachment(CommonConstants.VERSION_KEY, protocolServiceKey.getVersion());
            // When there are multiple MethodDescriptors with the same method name, the return type will be wrong
            // same with org.apache.dubbo.rpc.stub.StubInvocationUtil.call
            // fix https://github.com/apache/dubbo/issues/13931
            if (invocation instanceof RpcInvocation) {
                copiedInvocation.setReturnType(((RpcInvocation) invocation).getReturnType());
            }
            return originInvoker.invoke(copiedInvocation);
        }

        /**
         * 读取URL。相关处理委托给 {@code RpcContext.getServiceContext}。
         *
         * @see org.apache.dubbo.common.Node#getUrl
         */
        @Override
        public URL getUrl() {
            RpcContext.getServiceContext().setConsumerUrl(newConsumerUrl);
            return originInvoker.getUrl();
        }

        /**
         * 判断可用状态条件是否成立。相关处理委托给 {@code RpcContext.getServiceContext}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            RpcContext.getServiceContext().setConsumerUrl(newConsumerUrl);
            return originInvoker.isAvailable();
        }

        /**
         * 执行期间释放 {@code originInvoker}。
         *
         * @see org.apache.dubbo.common.Node#destroy
         */
        @Override
        public void destroy() {
            RpcContext.getServiceContext().setConsumerUrl(newConsumerUrl);
            originInvoker.destroy();
        }
    }

    /**
     * 转换为字符串。相关处理委托给 {@code serviceListener.getServiceNames}。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#toString
     */
    @Override
    public String toString() {
        return "ServiceDiscoveryRegistryDirectory(" + "registry: "
                + getUrl().getAddress() + ", subscribed key: "
                + (serviceListener == null || CollectionUtils.isEmpty(serviceListener.getServiceNames())
                        ? getConsumerUrl().getServiceKey()
                        : serviceListener.getServiceNames().toString())
                + ")-"
                + super.toString();
    }
}
