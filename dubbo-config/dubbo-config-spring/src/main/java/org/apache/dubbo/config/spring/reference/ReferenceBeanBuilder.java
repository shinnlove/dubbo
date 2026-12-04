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
package org.apache.dubbo.config.spring.reference;

import org.apache.dubbo.config.ConsumerConfig;
import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.spring.ReferenceBean;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Spring 容器中的服务配置中的构建器。处理入口为 {@code build}。
 *
 * <p>
 * Builder for ReferenceBean, used to return ReferenceBean instance in Java-config @Bean method,
 * equivalent to {@link DubboReference} annotation.
 * </p>
 *
 * <p>
 * <b>It is recommended to use {@link DubboReference} on the @Bean method in the Java-config class.</b>
 * </p>
 *
 * Step 1: Register ReferenceBean in Java-config class:
 * <pre class="code">
 * &#64;Configuration
 * public class ReferenceConfiguration {
 *
 *     &#64;Bean
 *     public ReferenceBean&lt;HelloService&gt; helloService() {
 *         return new ReferenceBeanBuilder()
 *                 .setGroup("demo")
 *                 .build();
 *     }
 *
 *     &#64;Bean
 *     public ReferenceBean&lt;HelloService&gt; helloService2() {
 *         return new ReferenceBean();
 *     }
 *
 *     &#64;Bean
 *     public ReferenceBean&lt;GenericService&gt; genericHelloService() {
 *         return new ReferenceBeanBuilder()
 *                 .setGroup("demo")
 *                 .setInterface(HelloService.class)
 *                 .build();
 *     }
 *
 * }
 * </pre>
 *
 * Step 2: Inject ReferenceBean by @Autowired
 * <pre class="code">
 * public class FooController {
 *     &#64;Autowired
 *     private HelloService helloService;
 *
 *     &#64;Autowired
 *     private GenericService genericHelloService;
 * }
 * </pre>
 *
 * @see org.apache.dubbo.config.annotation.DubboReference
 * @see org.apache.dubbo.config.spring.ReferenceBean
 */
public class ReferenceBeanBuilder {
    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attributes = new HashMap<>();

    /**
     * 新建并返回 {@code ReferenceBean}。
     */
    public <T> ReferenceBean<T> build() {
        return new ReferenceBean(attributes);
    }

    /**
     * 设置服务集合。通过 {@code attributes} 记录键值映射。
     *
     * @param services 服务集合
     */
    public ReferenceBeanBuilder setServices(String services) {
        attributes.put(ReferenceAttributes.SERVICES, services);
        return this;
    }

    /**
     * 设置接口。通过 {@code attributes} 记录键值映射。
     *
     * @param interfaceName 接口全名
     */
    public ReferenceBeanBuilder setInterface(String interfaceName) {
        attributes.put(ReferenceAttributes.INTERFACE_NAME, interfaceName);
        return this;
    }

    /**
     * 设置接口。通过 {@code attributes} 记录键值映射。
     *
     * @param interfaceClass 服务接口类型
     */
    public ReferenceBeanBuilder setInterface(Class interfaceClass) {
        attributes.put(ReferenceAttributes.INTERFACE_CLASS, interfaceClass);
        return this;
    }

    /**
     * 设置客户端。通过 {@code attributes} 记录键值映射。
     *
     * @param client 客户端
     */
    public ReferenceBeanBuilder setClient(String client) {
        attributes.put(ReferenceAttributes.CLIENT, client);
        return this;
    }

    /**
     * 设置URL。通过 {@code attributes} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     */
    public ReferenceBeanBuilder setUrl(String url) {
        attributes.put(ReferenceAttributes.URL, url);
        return this;
    }

    /**
     * 设置消费者。通过 {@code attributes} 记录键值映射。
     *
     * @param consumer 消费者
     */
    public ReferenceBeanBuilder setConsumer(ConsumerConfig consumer) {
        attributes.put(ReferenceAttributes.CONSUMER, consumer);
        return this;
    }

    /**
     * 设置消费者。通过 {@code attributes} 记录键值映射。
     *
     * @param consumer 消费者
     */
    public ReferenceBeanBuilder setConsumer(String consumer) {
        attributes.put(ReferenceAttributes.CONSUMER, consumer);
        return this;
    }

    /**
     * 设置协议。通过 {@code attributes} 记录键值映射。
     *
     * @param protocol 协议
     */
    public ReferenceBeanBuilder setProtocol(String protocol) {
        attributes.put(ReferenceAttributes.PROTOCOL, protocol);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setCheck(Boolean check) {
        attributes.put(ReferenceAttributes.CHECK, check);
        return this;
    }

    /**
     * 设置初始化。通过 {@code attributes} 记录键值映射。
     *
     * @param init 初始化
     */
    public ReferenceBeanBuilder setInit(Boolean init) {
        attributes.put(ReferenceAttributes.INIT, init);
        return this;
    }

    // @Deprecated
    /**
     * 设置泛化调用标记。通过 {@code attributes} 记录键值映射。
     *
     * @param generic 泛化调用标记
     */
    public ReferenceBeanBuilder setGeneric(Boolean generic) {
        attributes.put(ReferenceAttributes.GENERIC, generic);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     *
     * @param injvm
     * @deprecated instead, use the parameter <b>scope</b> to judge if it's in jvm, scope=local
     */
    @Deprecated
    public ReferenceBeanBuilder setInjvm(Boolean injvm) {
        attributes.put(ReferenceAttributes.INJVM, injvm);
        return this;
    }

    /**
     * 设置监听器。通过 {@code attributes} 记录键值映射。
     *
     * @param listener 监听器
     */
    public ReferenceBeanBuilder setListener(String listener) {
        attributes.put(ReferenceAttributes.LISTENER, listener);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setLazy(Boolean lazy) {
        attributes.put(ReferenceAttributes.LAZY, lazy);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setOnconnect(String onconnect) {
        attributes.put(ReferenceAttributes.ONCONNECT, onconnect);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setOndisconnect(String ondisconnect) {
        attributes.put(ReferenceAttributes.ONDISCONNECT, ondisconnect);
        return this;
    }

    /**
     * 设置重连。通过 {@code attributes} 记录键值映射。
     *
     * @param reconnect 重连
     */
    public ReferenceBeanBuilder setReconnect(String reconnect) {
        attributes.put(ReferenceAttributes.RECONNECT, reconnect);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setSticky(Boolean sticky) {
        attributes.put(ReferenceAttributes.STICKY, sticky);
        return this;
    }

    /**
     * 设置版本。通过 {@code attributes} 记录键值映射。
     *
     * @param version 版本
     */
    public ReferenceBeanBuilder setVersion(String version) {
        attributes.put(ReferenceAttributes.VERSION, version);
        return this;
    }

    /**
     * 设置分组。通过 {@code attributes} 记录键值映射。
     *
     * @param group 分组
     */
    public ReferenceBeanBuilder setGroup(String group) {
        attributes.put(ReferenceAttributes.GROUP, group);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setProvidedBy(String providedBy) {
        attributes.put(ReferenceAttributes.PROVIDED_BY, providedBy);
        return this;
    }

    /**
     * 设置提供者端口。通过 {@code attributes} 记录键值映射。
     *
     * @param providerPort 提供者端口
     */
    public ReferenceBeanBuilder setProviderPort(Integer providerPort) {
        attributes.put(ReferenceAttributes.PROVIDER_PORT, providerPort);
        return this;
    }

    //    public ReferenceBeanBuilder setRouter(String router) {
    //        attributes.put(ReferenceAttributes.ROUTER, router);
    //        return this;
    //    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setStub(String stub) {
        attributes.put(ReferenceAttributes.STUB, stub);
        return this;
    }

    /**
     * 设置集群。通过 {@code attributes} 记录键值映射。
     *
     * @param cluster 集群
     */
    public ReferenceBeanBuilder setCluster(String cluster) {
        attributes.put(ReferenceAttributes.CLUSTER, cluster);
        return this;
    }

    /**
     * 设置代理对象。通过 {@code attributes} 记录键值映射。
     *
     * @param proxy 代理对象
     */
    public ReferenceBeanBuilder setProxy(String proxy) {
        attributes.put(ReferenceAttributes.PROXY, proxy);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setConnections(Integer connections) {
        attributes.put(ReferenceAttributes.CONNECTIONS, connections);
        return this;
    }

    /**
     * 设置过滤器。通过 {@code attributes} 记录键值映射。
     *
     * @param filter 过滤器
     */
    public ReferenceBeanBuilder setFilter(String filter) {
        attributes.put(ReferenceAttributes.FILTER, filter);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setLayer(String layer) {
        attributes.put(ReferenceAttributes.LAYER, layer);
        return this;
    }

    //    @Deprecated
    //    public ReferenceBeanBuilder setApplication(ApplicationConfig application) {
    //        attributes.put(ReferenceAttributes.APPLICATION, application);
    //        return this;
    //    }

    //    @Deprecated
    //    public ReferenceBeanBuilder setModule(ModuleConfig module) {
    //        attributes.put(ReferenceAttributes.MODULE, module);
    //        return this;
    //    }

    /**
     * 设置注册中心。通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setRegistry(String[] registryIds) {
        attributes.put(ReferenceAttributes.REGISTRY, registryIds);
        return this;
    }

    /**
     * 设置注册中心。内部调用 {@link #setRegistries}。
     *
     * @param registry 注册中心
     */
    public ReferenceBeanBuilder setRegistry(RegistryConfig registry) {
        setRegistries(Arrays.asList(registry));
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setRegistries(List<? extends RegistryConfig> registries) {
        attributes.put(ReferenceAttributes.REGISTRIES, registries);
        return this;
    }

    /**
     * 设置方法集合。通过 {@code attributes} 记录键值映射。
     *
     * @param methods 方法集合
     */
    public ReferenceBeanBuilder setMethods(List<? extends MethodConfig> methods) {
        attributes.put(ReferenceAttributes.METHODS, methods);
        return this;
    }

    /**
     * 设置监控器。通过 {@code attributes} 记录键值映射。
     *
     * @param monitor 监控器
     */
    @Deprecated
    public ReferenceBeanBuilder setMonitor(MonitorConfig monitor) {
        attributes.put(ReferenceAttributes.MONITOR, monitor);
        return this;
    }

    /**
     * 设置监控器。通过 {@code attributes} 记录键值映射。
     *
     * @param monitor 监控器
     */
    @Deprecated
    public ReferenceBeanBuilder setMonitor(String monitor) {
        attributes.put(ReferenceAttributes.MONITOR, monitor);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setOwner(String owner) {
        attributes.put(ReferenceAttributes.OWNER, owner);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setCallbacks(Integer callbacks) {
        attributes.put(ReferenceAttributes.CALLBACKS, callbacks);
        return this;
    }

    /**
     * 设置作用域。通过 {@code attributes} 记录键值映射。
     *
     * @param scope 作用域
     */
    public ReferenceBeanBuilder setScope(String scope) {
        attributes.put(ReferenceAttributes.SCOPE, scope);
        return this;
    }

    /**
     * 设置标签。通过 {@code attributes} 记录键值映射。
     *
     * @param tag 标签
     */
    public ReferenceBeanBuilder setTag(String tag) {
        attributes.put(ReferenceAttributes.TAG, tag);
        return this;
    }

    /**
     * 设置超时时间。通过 {@code attributes} 记录键值映射。
     *
     * @param timeout 超时时间
     */
    public ReferenceBeanBuilder setTimeout(Integer timeout) {
        attributes.put(ReferenceAttributes.TIMEOUT, timeout);
        return this;
    }

    /**
     * 设置重试次数。通过 {@code attributes} 记录键值映射。
     *
     * @param retries 重试次数
     */
    public ReferenceBeanBuilder setRetries(Integer retries) {
        attributes.put(ReferenceAttributes.RETRIES, retries);
        return this;
    }

    /**
     * 设置负载均衡策略。通过 {@code attributes} 记录键值映射。
     *
     * @param loadbalance 负载均衡策略
     */
    public ReferenceBeanBuilder setLoadBalance(String loadbalance) {
        attributes.put(ReferenceAttributes.LOAD_BALANCE, loadbalance);
        return this;
    }

    /**
     * 设置异步。通过 {@code attributes} 记录键值映射。
     *
     * @param async 异步
     */
    public ReferenceBeanBuilder setAsync(Boolean async) {
        attributes.put(ReferenceAttributes.ASYNC, async);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setActives(Integer actives) {
        attributes.put(ReferenceAttributes.ACTIVES, actives);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setSent(Boolean sent) {
        attributes.put(ReferenceAttributes.SENT, sent);
        return this;
    }

    /**
     * 设置降级模拟。通过 {@code attributes} 记录键值映射。
     *
     * @param mock 降级模拟
     */
    public ReferenceBeanBuilder setMock(String mock) {
        attributes.put(ReferenceAttributes.MOCK, mock);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setMerger(String merger) {
        attributes.put(ReferenceAttributes.MERGER, merger);
        return this;
    }

    /**
     * 设置缓存。通过 {@code attributes} 记录键值映射。
     *
     * @param cache 缓存
     */
    public ReferenceBeanBuilder setCache(String cache) {
        attributes.put(ReferenceAttributes.CACHE, cache);
        return this;
    }

    /**
     * 通过 {@code attributes} 记录键值映射。
     */
    public ReferenceBeanBuilder setValidation(String validation) {
        attributes.put(ReferenceAttributes.VALIDATION, validation);
        return this;
    }

    /**
     * 设置参数集合。通过 {@code attributes} 记录键值映射。
     *
     * @param parameters 参数集合
     */
    public ReferenceBeanBuilder setParameters(Map<String, String> parameters) {
        attributes.put(ReferenceAttributes.PARAMETERS, parameters);
        return this;
    }

    //    public ReferenceBeanBuilder setAuth(Boolean auth) {
    //        attributes.put(ReferenceAttributes.AUTH, auth);
    //        return this;
    //    }
    //
    //    public ReferenceBeanBuilder setForks(Integer forks) {
    //        attributes.put(ReferenceAttributes.FORKS, forks);
    //        return this;
    //    }
    //
    //    @Deprecated
    //    public ReferenceBeanBuilder setConfigCenter(ConfigCenterConfig configCenter) {
    //        attributes.put(ReferenceAttributes.CONFIG_CENTER, configCenter);
    //        return this;
    //    }
    //
    //    @Deprecated
    //    public ReferenceBeanBuilder setMetadataReportConfig(MetadataReportConfig metadataReportConfig) {
    //        attributes.put(ReferenceAttributes.METADATA_REPORT_CONFIG, metadataReportConfig);
    //        return this;
    //    }
    //
    //    @Deprecated
    //    public ReferenceBeanBuilder setMetrics(MetricsConfig metrics) {
    //        attributes.put(ReferenceAttributes.METRICS, metrics);
    //        return this;
    //    }

}
