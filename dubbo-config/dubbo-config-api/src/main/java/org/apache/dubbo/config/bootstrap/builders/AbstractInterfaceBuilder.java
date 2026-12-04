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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.AbstractInterfaceConfig;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ConfigCenterConfig;
import org.apache.dubbo.config.MetadataReportConfig;
import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.rpc.Filter;

import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractMethodBuilder} 的约定。
 *
 * AbstractBuilder
 *
 * @since 2.7
 */
public abstract class AbstractInterfaceBuilder<
                T extends AbstractInterfaceConfig, B extends AbstractInterfaceBuilder<T, B>>
        extends AbstractMethodBuilder<T, B> {
    /**
     * 本地。由 {@code local} 更新的状态。
     *
     * Local impl class name for the service interface
     */
    protected String local;

    /**
     * 由 {@code stub} 更新的状态。
     *
     * Local stub class name for the service interface
     */
    protected String stub;

    /**
     * 监控器。由 {@code monitor} 更新的状态。
     *
     * Service monitor
     */
    protected MonitorConfig monitor;

    /**
     * 代理对象。由 {@link #proxy} 更新的状态。
     *
     * Strategies for generating dynamic agents，there are two strategies can be chosen: jdk and javassist
     */
    protected String proxy;

    /**
     * 集群。由 {@link #cluster} 更新的状态。
     *
     * Cluster type
     */
    protected String cluster;

    /**
     * 过滤器。由 {@link #filter} 更新的状态。
     *
     * The {@link Filter} when the provider side exposed a service or the customer side references a remote service used,
     * if there are more than one, you can use commas to separate them
     */
    protected String filter;

    /**
     * 监听器。由 {@link #listener} 更新的状态。
     *
     * The Listener when the provider side exposes a service or the customer side references a remote service used
     * if there are more than one, you can use commas to separate them
     */
    protected String listener;

    /**
     * 由 {@link #owner} 更新的状态。
     *
     * The owner of the service providers
     */
    protected String owner;

    /**
     * 由 {@link #connections} 更新的状态。
     *
     * Connection limits, 0 means shared connection, otherwise it defines the connections delegated to the current service
     */
    protected Integer connections;

    /**
     * 由 {@link #layer} 更新的状态。
     *
     * The layer of service providers
     */
    protected String layer;

    /**
     * 应用。由 {@link #application} 更新的状态。
     *
     * The application info
     */
    protected ApplicationConfig application;

    /**
     * 模块。由 {@link #module} 更新的状态。
     *
     * The module info
     */
    protected ModuleConfig module;

    /**
     * 由 {@link #addRegistry} 添加元素的列表注册中心配置。
     *
     * Registry centers
     */
    protected List<RegistryConfig> registries;

    /** 由 {@link #registryIds} 更新的状态。 */
    protected String registryIds;

    // connection events
    /** 由 {@link #onconnect} 更新的状态。 */
    protected String onconnect;

    /**
     * 由 {@link #ondisconnect} 更新的状态。
     *
     * Disconnection events
     */
    protected String ondisconnect;

    /** 由 {@link #metadataReportConfig} 更新的状态。 */
    protected MetadataReportConfig metadataReportConfig;

    /** 配置中心。由 {@link #configCenter} 更新的状态。 */
    protected ConfigCenterConfig configCenter;

    // callback limits
    /** 由 {@link #callbacks} 更新的状态。 */
    private Integer callbacks;
    // the scope for referring/exporting a service, if it's local, it means searching in current JVM only.
    /** 作用域。由 {@link #scope} 更新的状态。 */
    private String scope;

    /** 标签。由 {@link #tag} 更新的状态。 */
    private String tag;

    /**
     * 设置本地。
     *
     * @param local
     * @see AbstractInterfaceBuilder#stub(String)
     * @deprecated Replace to <code>stub(String)</code>
     */
    @Deprecated
    public B local(String local) {
        this.local = local;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     *
     * @param local
     * @see AbstractInterfaceBuilder#stub(Boolean)
     * @deprecated Replace to <code>stub(Boolean)</code>
     */
    @Deprecated
    public B local(Boolean local) {
        if (local != null) {
            this.local = local.toString();
        } else {
            this.local = null;
        }
        return getThis();
    }

    /**
     * 将 {@code stub} 保存到字段 {@code stub}。
     */
    public B stub(String stub) {
        this.stub = stub;
        return getThis();
    }

    /**
     * 返回路径中使用 {@code getThis()} 作为结果。
     */
    public B stub(Boolean stub) {
        if (stub != null) {
            this.stub = stub.toString();
        } else {
            this.stub = null;
        }
        return getThis();
    }

    /**
     * 设置监控器。
     *
     * @param monitor 监控器
     */
    public B monitor(MonitorConfig monitor) {
        this.monitor = monitor;
        return getThis();
    }

    /**
     * 将 {@code new MonitorConfig(monitor)} 保存到字段 {@code monitor}。
     *
     * @param monitor 监控器
     */
    public B monitor(String monitor) {
        this.monitor = new MonitorConfig(monitor);
        return getThis();
    }

    /**
     * 设置代理对象。
     *
     * @param proxy 代理对象
     */
    public B proxy(String proxy) {
        this.proxy = proxy;
        return getThis();
    }

    /**
     * 设置集群。
     *
     * @param cluster 集群
     */
    public B cluster(String cluster) {
        this.cluster = cluster;
        return getThis();
    }

    /**
     * 设置过滤器。
     *
     * @param filter 过滤器
     */
    public B filter(String filter) {
        this.filter = filter;
        return getThis();
    }

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     */
    public B listener(String listener) {
        this.listener = listener;
        return getThis();
    }

    /**
     * 将 {@code owner} 保存到字段 {@code owner}。
     */
    public B owner(String owner) {
        this.owner = owner;
        return getThis();
    }

    /**
     * 将 {@code connections} 保存到字段 {@code connections}。
     */
    public B connections(Integer connections) {
        this.connections = connections;
        return getThis();
    }

    /**
     * 将 {@code layer} 保存到字段 {@code layer}。
     */
    public B layer(String layer) {
        this.layer = layer;
        return getThis();
    }

    /**
     * 设置应用。
     *
     * @param application 应用
     */
    public B application(ApplicationConfig application) {
        this.application = application;
        return getThis();
    }

    /**
     * 设置模块。
     *
     * @param module 模块
     */
    public B module(ModuleConfig module) {
        this.module = module;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code this.registries.addAll}。
     */
    public B addRegistries(List<RegistryConfig> registries) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.addAll(registries);
        return getThis();
    }

    /**
     * 添加注册中心。通过 {@code this.registries} 追加条目。
     *
     * @param registry 注册中心
     */
    public B addRegistry(RegistryConfig registry) {
        if (this.registries == null) {
            this.registries = new ArrayList<>();
        }
        this.registries.add(registry);
        return getThis();
    }

    /**
     * 将 {@code registryIds} 保存到字段 {@code registryIds}。
     */
    public B registryIds(String registryIds) {
        this.registryIds = registryIds;
        return getThis();
    }

    /**
     * 将 {@code onconnect} 保存到字段 {@code onconnect}。
     */
    public B onconnect(String onconnect) {
        this.onconnect = onconnect;
        return getThis();
    }

    /**
     * 将 {@code ondisconnect} 保存到字段 {@code ondisconnect}。
     */
    public B ondisconnect(String ondisconnect) {
        this.ondisconnect = ondisconnect;
        return getThis();
    }

    /**
     * 将 {@code metadataReportConfig} 保存到字段 {@code metadataReportConfig}。
     */
    public B metadataReportConfig(MetadataReportConfig metadataReportConfig) {
        this.metadataReportConfig = metadataReportConfig;
        return getThis();
    }

    /**
     * 设置配置中心。
     *
     * @param configCenter 配置中心
     */
    public B configCenter(ConfigCenterConfig configCenter) {
        this.configCenter = configCenter;
        return getThis();
    }

    /**
     * 将 {@code callbacks} 保存到字段 {@code callbacks}。
     */
    public B callbacks(Integer callbacks) {
        this.callbacks = callbacks;
        return getThis();
    }

    /**
     * 设置作用域。
     *
     * @param scope 作用域
     */
    public B scope(String scope) {
        this.scope = scope;
        return getThis();
    }

    /**
     * 设置标签。
     *
     * @param tag 标签
     */
    public B tag(String tag) {
        this.tag = tag;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code instance.setLocal}。
     *
     * @param instance 实例
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractMethodBuilder#build
     */
    @Override
    public void build(T instance) {
        super.build(instance);

        if (!StringUtils.isEmpty(local)) {
            instance.setLocal(local);
        }
        if (!StringUtils.isEmpty(stub)) {
            instance.setStub(stub);
        }
        if (monitor != null) {
            instance.setMonitor(monitor);
        }
        if (!StringUtils.isEmpty(proxy)) {
            instance.setProxy(proxy);
        }
        if (!StringUtils.isEmpty(cluster)) {
            instance.setCluster(cluster);
        }
        if (!StringUtils.isEmpty(filter)) {
            instance.setFilter(filter);
        }
        if (!StringUtils.isEmpty(listener)) {
            instance.setListener(listener);
        }
        if (!StringUtils.isEmpty(owner)) {
            instance.setOwner(owner);
        }
        if (connections != null) {
            instance.setConnections(connections);
        }
        if (!StringUtils.isEmpty(layer)) {
            instance.setLayer(layer);
        }
        if (application != null) {
            instance.setApplication(application);
        }
        if (module != null) {
            instance.setModule(module);
        }
        if (registries != null) {
            instance.setRegistries(registries);
        }
        if (!StringUtils.isEmpty(registryIds)) {
            instance.setRegistryIds(registryIds);
        }
        if (!StringUtils.isEmpty(onconnect)) {
            instance.setOnconnect(onconnect);
        }
        if (!StringUtils.isEmpty(ondisconnect)) {
            instance.setOndisconnect(ondisconnect);
        }
        if (metadataReportConfig != null) {
            instance.setMetadataReportConfig(metadataReportConfig);
        }
        if (configCenter != null) {
            instance.setConfigCenter(configCenter);
        }
        if (callbacks != null) {
            instance.setCallbacks(callbacks);
        }
        if (!StringUtils.isEmpty(scope)) {
            instance.setScope(scope);
        }
        if (StringUtils.isNotEmpty(tag)) {
            instance.setTag(tag);
        }
    }
}
