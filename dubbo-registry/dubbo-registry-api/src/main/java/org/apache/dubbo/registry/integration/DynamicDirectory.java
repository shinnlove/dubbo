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
package org.apache.dubbo.registry.integration;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.AddressListener;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener;
import org.apache.dubbo.registry.client.migration.InvokersChangedListener;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.Configurator;
import org.apache.dubbo.rpc.cluster.Constants;
import org.apache.dubbo.rpc.cluster.RouterChain;
import org.apache.dubbo.rpc.cluster.RouterFactory;
import org.apache.dubbo.rpc.cluster.SingleRouterChain;
import org.apache.dubbo.rpc.cluster.directory.AbstractDirectory;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.List;

import static org.apache.dubbo.common.constants.CommonConstants.ANY_VALUE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_SITE_SELECTION;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_DESTROY_SERVICE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_DESTROY_UNREGISTER_URL;
import static org.apache.dubbo.common.constants.RegistryConstants.CATEGORY_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.CONSUMERS_CATEGORY;
import static org.apache.dubbo.registry.Constants.REGISTER_KEY;
import static org.apache.dubbo.registry.Constants.SIMPLIFIED_KEY;
import static org.apache.dubbo.registry.integration.InterfaceCompatibleRegistryProtocol.DEFAULT_REGISTER_CONSUMER_KEYS;
import static org.apache.dubbo.remoting.Constants.CHECK_KEY;

/**
 * 注册中心与协议的衔接中的 {@code DynamicDirectory}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.directory.AbstractDirectory} 的约定。
 * 主要处理入口为 {@code buildRouterChain}。
 *
 * DynamicDirectory
 */
public abstract class DynamicDirectory<T> extends AbstractDirectory<T> implements NotifyListener {

    /** 记录 DynamicDirectory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(DynamicDirectory.class);

    /** 集群。 */
    protected final Cluster cluster;

    /** 路由器工厂。 */
    protected final RouterFactory routerFactory;

    /**
     * 服务键。
     *
     * Initialization at construction time, assertion not null
     */
    protected final String serviceKey;

    /**
     * 服务接口类型。保存 {@link #getInterface} 返回的值。
     *
     * Initialization at construction time, assertion not null
     */
    protected final Class<T> serviceType;

    /**
     * 调用目录URL。保存 {@link #getConsumerUrl} 返回的值。
     *
     * Initialization at construction time, assertion not null, and always assign non-null value
     */
    protected volatile URL directoryUrl;

    protected final boolean multiGroup;

    /**
     * 协议。由 {@link #setProtocol} 更新的状态。
     *
     * Initialization at the time of injection, the assertion is not null
     */
    protected Protocol protocol;

    /**
     * 注册中心。由 {@link #setRegistry} 更新，{@link #getRegistry} 读取。
     *
     * Initialization at the time of injection, the assertion is not null
     */
    protected Registry registry;

    protected volatile boolean forbidden = false;

    /** 保存 {@link #isShouldRegister} 返回的值。 */
    protected boolean shouldRegister;

    protected boolean shouldSimplified;

    /**
     * 订阅URL。由 {@link #setSubscribeUrl} 更新，{@link #getSubscribeUrl} 读取。
     *
     * Initialization at construction time, assertion not null, and always assign not null value
     */
    protected volatile URL subscribeUrl;

    /** 已注册消费者URL。保存 {@link #getRegisteredConsumerUrl} 返回的值。 */
    protected volatile URL registeredConsumerUrl;

    /**
     * The initial value is null and the midway may be assigned to null, please use the local variable reference
     * override rules
     * Priority: override>-D>consumer>provider
     * Rule one: for a certain provider <ip:port,timeout=100>
     * Rule two: for all providers <* ,timeout=5000>
     */
    protected volatile List<Configurator> configurators;

    /** 服务监听器。由 {@link #addServiceListener} 更新，{@link #getServiceListener} 读取。 */
    protected ServiceInstancesChangedListener serviceListener;

    /**
     * Should continue route if directory is empty
     */
    private final boolean shouldFailFast;

    /** 候选调用器集合变化监听器。由 {@link #setInvokersChangedListener} 更新的状态。 */
    private volatile InvokersChangedListener invokersChangedListener;

    /** 候选调用器集合变化。由 {@link #invokersChanged} 更新，{@link #isNotificationReceived} 读取。 */
    private volatile boolean invokersChanged;

    /**
     * 构造时保存服务接口类型。
     *
     * @param serviceType 服务接口类型
     * @param url 本次操作使用的 URL
     */
    public DynamicDirectory(Class<T> serviceType, URL url) {
        super(url, true);

        ModuleModel moduleModel = url.getOrDefaultModuleModel();

        this.cluster = moduleModel.getExtensionLoader(Cluster.class).getAdaptiveExtension();
        this.routerFactory = moduleModel.getExtensionLoader(RouterFactory.class).getAdaptiveExtension();

        if (serviceType == null) {
            throw new IllegalArgumentException("service type is null.");
        }

        if (StringUtils.isEmpty(url.getServiceKey())) {
            throw new IllegalArgumentException("registry serviceKey is null.");
        }

        this.shouldRegister = !ANY_VALUE.equals(url.getServiceInterface()) && url.getParameter(REGISTER_KEY, true);
        this.shouldSimplified = url.getParameter(SIMPLIFIED_KEY, false);

        this.serviceType = serviceType;
        this.serviceKey = super.getConsumerUrl().getServiceKey();

        this.directoryUrl = consumerUrl;
        String group = directoryUrl.getGroup("");
        this.multiGroup = group != null && (ANY_VALUE.equals(group) || group.contains(","));

        this.shouldFailFast = Boolean.parseBoolean(
                ConfigurationUtils.getProperty(moduleModel, Constants.SHOULD_FAIL_FAST_KEY, "true"));
    }

    /**
     * 将 {@code instanceListener} 保存到字段 {@code serviceListener}。
     *
     * @param instanceListener 实例监听器
     * @see org.apache.dubbo.registry.NotifyListener#addServiceListener
     */
    @Override
    public void addServiceListener(ServiceInstancesChangedListener instanceListener) {
        this.serviceListener = instanceListener;
    }

    /**
     * 读取服务监听器。
     *
     * @see org.apache.dubbo.registry.NotifyListener#getServiceListener
     */
    @Override
    public ServiceInstancesChangedListener getServiceListener() {
        return this.serviceListener;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(Protocol protocol) {
        this.protocol = protocol;
    }

    /**
     * 设置注册中心。
     *
     * @param registry 注册中心
     */
    public void setRegistry(Registry registry) {
        this.registry = registry;
    }

    /**
     * 读取注册中心。
     *
     * @return 注册中心
     */
    public Registry getRegistry() {
        return registry;
    }

    /**
     * 返回字段 {@code shouldRegister}。
     *
     * @return 条件是否成立
     */
    public boolean isShouldRegister() {
        return shouldRegister;
    }

    /**
     * 其中设置订阅URL的步骤交给 {@link #setSubscribeUrl}。
     *
     * @param url 本次操作使用的 URL
     */
    public void subscribe(URL url) {
        setSubscribeUrl(url);
        registry.subscribe(url, this);
    }

    /**
     * 其中设置订阅URL的步骤交给 {@link #setSubscribeUrl}。
     *
     * @param url 本次操作使用的 URL
     */
    public void unSubscribe(URL url) {
        setSubscribeUrl(null);
        registry.unsubscribe(url, this);
    }

    /**
     * {@code forbidden && shouldFailFast} 成立时抛出 {@code RpcException}。
     * 其中读取消费者URL的步骤交给 {@link #getConsumerUrl}。
     *
     * @param invokers 候选调用器集合
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#doList
     */
    @Override
    public List<Invoker<T>> doList(
            SingleRouterChain<T> singleRouterChain, BitList<Invoker<T>> invokers, Invocation invocation) {
        if (forbidden && shouldFailFast) {
            // 1. No service provider 2. Service providers are disabled
            throw new RpcException(
                    RpcException.FORBIDDEN_EXCEPTION,
                    "No provider available from registry " + this
                            + " for service " + getConsumerUrl().getServiceKey() + " on consumer "
                            + NetUtils.getLocalHost()
                            + " use dubbo version " + Version.getVersion()
                            + ", please check status of providers(disabled, not registered or in blocklist).");
        }

        if (multiGroup) {
            return this.getInvokers();
        }

        try {
            // Get invokers from cache, only runtime routers will be executed.
            List<Invoker<T>> result = singleRouterChain.route(getConsumerUrl(), invokers, invocation);
            return result == null ? BitList.emptyList() : result;
        } catch (Throwable t) {
            // 2-1 - Failed to execute routing.
            logger.error(
                    CLUSTER_FAILED_SITE_SELECTION,
                    "",
                    "",
                    "Failed to execute router: " + getUrl() + ", cause: " + t.getMessage(),
                    t);

            return BitList.emptyList();
        }
    }

    /**
     * 读取服务接口类型。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return serviceType;
    }

    /**
     * 结果取自 {@code this.getInvokers()}。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#getAllInvokers
     */
    @Override
    public List<Invoker<T>> getAllInvokers() {
        return this.getInvokers();
    }

    /**
     * 读取调用目录URL。
     *
     * The currently effective consumer url
     *
     * @return URL
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#getConsumerUrl
     */
    @Override
    public URL getConsumerUrl() {
        return this.directoryUrl;
    }

    /**
     * 读取原始消费者URL。
     *
     * The original consumer url
     *
     * @return URL
     */
    public URL getOriginalConsumerUrl() {
        return this.consumerUrl;
    }

    /**
     * 读取已注册消费者URL。
     *
     * The url registered to registry or metadata center
     *
     * @return URL
     */
    public URL getRegisteredConsumerUrl() {
        return registeredConsumerUrl;
    }

    /**
     * 读取订阅URL。
     *
     * The url used to subscribe from registry
     *
     * @return URL
     */
    public URL getSubscribeUrl() {
        return subscribeUrl;
    }

    /**
     * 设置订阅URL。
     *
     * @param subscribeUrl 订阅URL
     */
    public void setSubscribeUrl(URL subscribeUrl) {
        this.subscribeUrl = subscribeUrl;
    }

    /**
     * 设置已注册消费者URL。相关处理委托给 {@code url.addParameters}。
     *
     * @param url 本次操作使用的 URL
     */
    public void setRegisteredConsumerUrl(URL url) {
        if (!shouldSimplified) {
            this.registeredConsumerUrl =
                    url.addParameters(CATEGORY_KEY, CONSUMERS_CATEGORY, CHECK_KEY, String.valueOf(false));
        } else {
            this.registeredConsumerUrl = URL.valueOf(url, DEFAULT_REGISTER_CONSUMER_KEYS, null)
                    .addParameters(CATEGORY_KEY, CONSUMERS_CATEGORY, CHECK_KEY, String.valueOf(false));
        }
    }

    /**
     * 构造路由链。
     * 具体调用 {@code this.setRouterChain(RouterChain.buildChain(getInterface(), url))}。
     *
     * @param url 本次操作使用的 URL
     */
    public void buildRouterChain(URL url) {
        this.setRouterChain(RouterChain.buildChain(getInterface(), url));
    }

    /**
     * 判断可用状态条件是否成立。{@code isDestroyed() || this.forbidden} 成立时返回 {@code false}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        if (isDestroyed() || this.forbidden) {
            return false;
        }
        for (Invoker<T> validInvoker : getValidInvokers()) {
            if (validInvoker.isAvailable()) {
                return true;
            } else {
                addInvalidateInvoker(validInvoker);
            }
        }
        return false;
    }

    /**
     * {@code isDestroyed()} 成立时直接结束处理。
     * 其中读取已注册消费者URL的步骤交给 {@link #getRegisteredConsumerUrl}。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#destroy
     */
    @Override
    public void destroy() {
        if (isDestroyed()) {
            return;
        }

        // unregister.
        try {
            if (getRegisteredConsumerUrl() != null && registry != null && registry.isAvailable()) {
                registry.unregister(getRegisteredConsumerUrl());
            }
        } catch (Throwable t) {
            // 1-8: Failed to unregister / unsubscribe url on destroy.
            logger.warn(
                    REGISTRY_FAILED_DESTROY_UNREGISTER_URL,
                    "",
                    "",
                    "unexpected error when unregister service " + serviceKey + " from registry: " + registry.getUrl(),
                    t);
        }

        // unsubscribe.
        try {
            if (getSubscribeUrl() != null && registry != null && registry.isAvailable()) {
                registry.unsubscribe(getSubscribeUrl(), this);
            }
        } catch (Throwable t) {
            // 1-8: Failed to unregister / unsubscribe url on destroy.
            logger.warn(
                    REGISTRY_FAILED_DESTROY_UNREGISTER_URL,
                    "",
                    "",
                    "unexpected error when unsubscribe service " + serviceKey + " from registry: " + registry.getUrl(),
                    t);
        }

        ExtensionLoader<AddressListener> addressListenerExtensionLoader =
                getUrl().getOrDefaultModuleModel().getExtensionLoader(AddressListener.class);
        List<AddressListener> supportedListeners =
                addressListenerExtensionLoader.getActivateExtension(getUrl(), (String[]) null);
        if (CollectionUtils.isNotEmpty(supportedListeners)) {
            for (AddressListener addressListener : supportedListeners) {
                addressListener.destroy(getConsumerUrl(), this);
            }
        }

        synchronized (this) {
            try {
                destroyAllInvokers();
            } catch (Throwable t) {
                // 1-15 - Failed to destroy service.
                logger.warn(REGISTRY_FAILED_DESTROY_SERVICE, "", "", "Failed to destroy service " + serviceKey, t);
            }
            routerChain.destroy();
            invokersChangedListener = null;
            serviceListener = null;

            super.destroy(); // must be executed after unsubscribing
        }
    }

    /**
     * 内部调用 {@link #destroyAllInvokers}。
     *
     * @see org.apache.dubbo.rpc.cluster.directory.AbstractDirectory#discordAddresses
     */
    @Override
    public void discordAddresses() {
        try {
            destroyAllInvokers();
        } catch (Throwable t) {
            // 1-15 - Failed to destroy service.
            logger.warn(REGISTRY_FAILED_DESTROY_SERVICE, "", "", "Failed to destroy service " + serviceKey, t);
        }
    }

    /**
     * 将 {@code listener} 保存到字段 {@code invokersChangedListener}。
     *
     * @param listener 监听器
     */
    public synchronized void setInvokersChangedListener(InvokersChangedListener listener) {
        this.invokersChangedListener = listener;
        if (invokersChangedListener != null && invokersChanged) {
            invokersChangedListener.onChange();
        }
    }

    /**
     * 相关处理委托给 {@code invokersChangedListener.onChange}。
     */
    protected synchronized void invokersChanged() {
        refreshInvoker();
        invokersChanged = true;
        if (invokersChangedListener != null) {
            invokersChangedListener.onChange();
            invokersChanged = false;
        }
    }

    /**
     * 读取候选调用器集合变化。
     *
     * @see org.apache.dubbo.rpc.cluster.Directory#isNotificationReceived
     */
    @Override
    public boolean isNotificationReceived() {
        return invokersChanged;
    }

    protected abstract void destroyAllInvokers();

    /**
     * 实现 {@code refreshOverrideAndInvoker} 时以URL集合为输入。
     *
     * @param urls URL集合
     */
    protected abstract void refreshOverrideAndInvoker(List<URL> urls);
}
