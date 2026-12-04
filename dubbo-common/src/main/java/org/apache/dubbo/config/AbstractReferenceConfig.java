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
package org.apache.dubbo.config;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.support.ProtocolUtils;

import java.beans.Transient;

import static org.apache.dubbo.common.constants.CommonConstants.INVOKER_LISTENER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFERENCE_FILTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFER_ASYNC_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ROUTER_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.STUB_EVENT_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDED_BY;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDER_NAMESPACE;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDER_PORT;

/**
 * Dubbo 配置中的 {@code AbstractReferenceConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractInterfaceConfig} 的约定。
 *
 * AbstractConsumerConfig
 *
 * @export
 * @see ReferenceConfigBase
 */
public abstract class AbstractReferenceConfig extends AbstractInterfaceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2786526984373031126L;

    // ======== Reference config default values, will take effect if reference's attribute is not set  ========

    /**
     * 由 {@link #setCheck} 更新，{@link #isCheck} 读取。
     *
     * Check if service provider exists, if not exists, it will be fast fail
     */
    protected Boolean check;

    /**
     * 初始化。由 {@link #setInit} 更新，{@link #isInit} 读取。
     *
     * Whether to eagle-init
     */
    protected Boolean init;

    /**
     * 泛化调用标记。保存 {@link #getGeneric} 返回的值。
     *
     * Whether to use generic interface
     */
    protected String generic;

    /**
     * 由 {@link #setInjvm} 更新，{@link #isInjvm} 读取。
     *
     * Whether to find reference's instance from the current JVM
     */
    protected Boolean injvm;

    /**
     * 由 {@link #setLazy} 更新，{@link #getLazy} 读取。
     *
     * Lazy create connection
     */
    protected Boolean lazy;

    /** 重连。由 {@link #setReconnect} 更新，{@link #getReconnect} 读取。 */
    protected String reconnect;

    /** 由 {@link #setSticky} 更新，{@link #getSticky} 读取。 */
    protected Boolean sticky;

    /**
     * Whether to support event in stub.
     */
    // TODO solve merge problem
    /** 保存 {@link #getStubevent} 返回的值。 */
    protected Boolean stubevent; // = Constants.DEFAULT_STUB_EVENT;

    /**
     * 由 {@link #setProvidedBy} 更新，{@link #getProvidedBy} 读取。
     *
     * declares which app or service this interface belongs to
     */
    protected String providedBy;

    /**
     * 提供者端口。由 {@link #setProviderPort} 更新，{@link #getProviderPort} 读取。
     *
     * By VirtualService and DestinationRule, envoy will generate a new route rule,such as 'demo.default.svc.cluster.local:80',the default port is 80.
     * When you want to specify the provider port,you can use this config.
     *
     * @since 3.1.0
     */
    protected Integer providerPort;

    /**
     * 提供者命名空间。
     * 由 {@link #setProviderNamespace} 更新，{@link #getProviderNamespace} 读取。
     *
     * assign the namespace that provider belong to
     * @since 3.1.1
     */
    protected String providerNamespace;

    /** 路由器。由 {@link #setRouter} 更新，{@link #getRouter} 读取。 */
    protected String router;

    /**
     * 由 {@link #setReferAsync} 更新，{@link #getReferAsync} 读取。
     *
     * Weather the reference is referred asynchronously
     *
     * @see ModuleConfig#referAsync
     * @deprecated
     */
    @Deprecated
    private Boolean referAsync;

    /**
     * 客户端。由 {@link #setClient} 更新，{@link #getClient} 读取。
     *
     * client type
     */
    protected String client;

    /**
     * 协议。由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。
     *
     * Only the service provider of the specified protocol is invoked, and other protocols are ignored.
     */
    protected String protocol;

    public AbstractReferenceConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public AbstractReferenceConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();
        if (sticky == null) {
            sticky = false;
        }
    }

    /**
     * 返回字段 {@code check}。
     *
     * @return 布尔结果
     */
    public Boolean isCheck() {
        return check;
    }

    /**
     * 将 {@code check} 保存到字段 {@code check}。
     */
    public void setCheck(Boolean check) {
        this.check = check;
    }

    /**
     * 读取初始化。
     *
     * @return 布尔结果
     */
    public Boolean isInit() {
        return init;
    }

    /**
     * 设置初始化。
     *
     * @param init 初始化
     */
    public void setInit(Boolean init) {
        this.init = init;
    }

    /**
     * 判断泛化调用标记条件是否成立。
     * 判定条件为 {@code this.generic != null ? ProtocolUtils.isGeneric(generic) : null}。
     *
     * @deprecated Replace to {@link AbstractReferenceConfig#getGeneric()}
     * @return 布尔结果
     */
    @Deprecated
    @Parameter(excluded = true, attribute = false)
    public Boolean isGeneric() {
        return this.generic != null ? ProtocolUtils.isGeneric(generic) : null;
    }

    /**
     * 设置泛化调用标记。
     *
     * @deprecated Replace to {@link AbstractReferenceConfig#setGeneric(String)}
     * @param generic 泛化调用标记
     */
    @Deprecated
    public void setGeneric(Boolean generic) {
        if (generic != null) {
            this.generic = generic.toString();
        }
    }

    /**
     * 读取泛化调用标记。
     *
     * @return 泛化调用标记
     */
    public String getGeneric() {
        return generic;
    }

    /**
     * 设置泛化调用标记。{@code StringUtils.isEmpty(generic)} 成立时直接结束处理。
     *
     * @param generic 泛化调用标记
     */
    public void setGeneric(String generic) {
        if (StringUtils.isEmpty(generic)) {
            return;
        }
        if (ProtocolUtils.isValidGenericValue(generic)) {
            this.generic = generic;
        } else {
            throw new IllegalArgumentException("Unsupported generic type " + generic);
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code StringUtils.isEmpty(getGeneric())}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#isNeedCheckMethod
     */
    @Override
    @Transient
    protected boolean isNeedCheckMethod() {
        return StringUtils.isEmpty(getGeneric());
    }

    /**
     * 返回字段 {@code injvm}。
     *
     * @return
     * @deprecated instead, use the parameter <b>scope</> to judge if it's in jvm, scope=local
     */
    @Deprecated
    public Boolean isInjvm() {
        return injvm;
    }

    /**
     * 将 {@code injvm} 保存到字段 {@code injvm}。
     *
     * @param injvm
     * @deprecated instead, use the parameter <b>scope</b> to judge if it's in jvm, scope=local
     */
    @Deprecated
    public void setInjvm(Boolean injvm) {
        this.injvm = injvm;
    }

    /**
     * 读取过滤器。结果取自 {@code super.getFilter()}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getFilter
     */
    @Override
    @Parameter(key = REFERENCE_FILTER_KEY, append = true)
    public String getFilter() {
        return super.getFilter();
    }

    /**
     * 读取监听器。结果取自 {@code super.getListener()}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#getListener
     */
    @Override
    @Parameter(key = INVOKER_LISTENER_KEY, append = true)
    public String getListener() {
        return super.getListener();
    }

    /**
     * 设置监听器。具体调用 {@code super.setListener(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setListener
     */
    @Override
    public void setListener(String listener) {
        super.setListener(listener);
    }

    /**
     * 返回字段 {@code lazy}。
     *
     * @return 布尔结果
     */
    public Boolean getLazy() {
        return lazy;
    }

    /**
     * 将 {@code lazy} 保存到字段 {@code lazy}。
     */
    public void setLazy(Boolean lazy) {
        this.lazy = lazy;
    }

    /**
     * 相关处理委托给 {@code super.setOnconnect}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setOnconnect
     */
    @Override
    public void setOnconnect(String onconnect) {
        if (onconnect != null && onconnect.length() > 0) {
            this.stubevent = true;
        }
        super.setOnconnect(onconnect);
    }

    /**
     * 相关处理委托给 {@code super.setOndisconnect}。
     *
     * @see org.apache.dubbo.config.AbstractInterfaceConfig#setOndisconnect
     */
    @Override
    public void setOndisconnect(String ondisconnect) {
        if (ondisconnect != null && ondisconnect.length() > 0) {
            this.stubevent = true;
        }
        super.setOndisconnect(ondisconnect);
    }

    /**
     * 返回字段 {@code stubevent}。
     *
     * @return 布尔结果
     */
    @Parameter(key = STUB_EVENT_KEY)
    public Boolean getStubevent() {
        return stubevent;
    }

    /**
     * 读取重连。
     *
     * @return 重连
     */
    public String getReconnect() {
        return reconnect;
    }

    /**
     * 设置重连。
     *
     * @param reconnect 重连
     */
    public void setReconnect(String reconnect) {
        this.reconnect = reconnect;
    }

    /**
     * 返回字段 {@code sticky}。
     *
     * @return 布尔结果
     */
    public Boolean getSticky() {
        return sticky;
    }

    /**
     * 将 {@code sticky} 保存到字段 {@code sticky}。
     */
    public void setSticky(Boolean sticky) {
        this.sticky = sticky;
    }

    /**
     * 返回字段 {@code providedBy}。
     */
    @Parameter(key = PROVIDED_BY)
    public String getProvidedBy() {
        return providedBy;
    }

    /**
     * 将 {@code providedBy} 保存到字段 {@code providedBy}。
     */
    public void setProvidedBy(String providedBy) {
        this.providedBy = providedBy;
    }

    /**
     * 读取提供者端口。
     *
     * @return 提供者端口
     */
    @Parameter(key = PROVIDER_PORT)
    public Integer getProviderPort() {
        return providerPort;
    }

    /**
     * 设置提供者端口。
     *
     * @param providerPort 提供者端口
     */
    public void setProviderPort(Integer providerPort) {
        this.providerPort = providerPort;
    }

    /**
     * 读取提供者命名空间。
     *
     * @return 提供者命名空间
     */
    @Parameter(key = PROVIDER_NAMESPACE)
    public String getProviderNamespace() {
        return providerNamespace;
    }

    /**
     * 设置提供者命名空间。
     *
     * @param providerNamespace 提供者命名空间
     */
    public void setProviderNamespace(String providerNamespace) {
        this.providerNamespace = providerNamespace;
    }

    /**
     * 读取路由器。
     *
     * @return 路由器
     */
    @Parameter(key = ROUTER_KEY, append = true)
    public String getRouter() {
        return router;
    }

    /**
     * 设置路由器。
     *
     * @param router 路由器
     */
    public void setRouter(String router) {
        this.router = router;
    }

    /**
     * 返回字段 {@code referAsync}。
     *
     * @return 布尔结果
     */
    @Deprecated
    @Parameter(key = REFER_ASYNC_KEY)
    public Boolean getReferAsync() {
        return referAsync;
    }

    /**
     * 将 {@code referAsync} 保存到字段 {@code referAsync}。
     */
    @Deprecated
    public void setReferAsync(Boolean referAsync) {
        this.referAsync = referAsync;
    }

    /**
     * 读取客户端。
     *
     * @return 客户端
     */
    public String getClient() {
        return client;
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public void setClient(String client) {
        this.client = client;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }
}
