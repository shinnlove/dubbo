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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.url.component.URLAddress;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 应用级服务发现中的 {@code OverrideInstanceAddressURL}。
 * 承接 {@link org.apache.dubbo.registry.client.InstanceAddressURL} 的约定。
 * 主要处理入口为 {@code readResolve}。
 */
public class OverrideInstanceAddressURL extends InstanceAddressURL {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1373220432794558426L;

    /** 保存 {@link #getOverrideParams} 返回的值。 */
    private final URLParam overrideParams;

    /** 在 {@link #getInstance} 中通过 {@code getInstance} 访问的 {@code InstanceAddressURL}。 */
    private final InstanceAddressURL originUrl;

    /**
     * 构造时保存{@code originUrl}。
     */
    public OverrideInstanceAddressURL(InstanceAddressURL originUrl) {
        this.originUrl = originUrl;
        this.overrideParams = URLParam.parse("");
    }

    /**
     * 构造时保存{@code originUrl}、{@code overrideParams}。
     */
    public OverrideInstanceAddressURL(InstanceAddressURL originUrl, URLParam overrideParams) {
        this.originUrl = originUrl;
        this.overrideParams = overrideParams;
    }

    /**
     * 读取实例。结果取自 {@code originUrl.getInstance()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getInstance
     */
    @Override
    public ServiceInstance getInstance() {
        return originUrl.getInstance();
    }

    /**
     * 读取服务元数据。结果取自 {@code originUrl.getMetadataInfo()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getMetadataInfo
     */
    @Override
    public MetadataInfo getMetadataInfo() {
        return originUrl.getMetadataInfo();
    }

    /**
     * 读取服务接口。结果取自 {@code originUrl.getServiceInterface()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceInterface
     */
    @Override
    public String getServiceInterface() {
        return originUrl.getServiceInterface();
    }

    /**
     * 读取分组。结果取自 {@code originUrl.getGroup()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getGroup
     */
    @Override
    public String getGroup() {
        return originUrl.getGroup();
    }

    /**
     * 读取版本。结果取自 {@code originUrl.getVersion()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getVersion
     */
    @Override
    public String getVersion() {
        return originUrl.getVersion();
    }

    /**
     * 读取协议。结果取自 {@code originUrl.getProtocol()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getProtocol
     */
    @Override
    public String getProtocol() {
        return originUrl.getProtocol();
    }

    /**
     * 读取带协议的服务键。结果取自 {@code originUrl.getProtocolServiceKey()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        return originUrl.getProtocolServiceKey();
    }

    /**
     * 读取服务键。结果取自 {@code originUrl.getServiceKey()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceKey
     */
    @Override
    public String getServiceKey() {
        return originUrl.getServiceKey();
    }

    /**
     * 读取地址。结果取自 {@code originUrl.getAddress()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getAddress
     */
    @Override
    public String getAddress() {
        return originUrl.getAddress();
    }

    /**
     * 读取主机名。结果取自 {@code originUrl.getHost()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getHost
     */
    @Override
    public String getHost() {
        return originUrl.getHost();
    }

    /**
     * 读取端口。结果取自 {@code originUrl.getPort()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getPort
     */
    @Override
    public int getPort() {
        return originUrl.getPort();
    }

    /**
     * 结果取自 {@code originUrl.getIp()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getIp
     */
    @Override
    public String getIp() {
        return originUrl.getIp();
    }

    /**
     * 读取路径。结果取自 {@code originUrl.getPath()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getPath
     */
    @Override
    public String getPath() {
        return originUrl.getPath();
    }

    /**
     * 读取参数。相关处理委托给 {@code overrideParams.getParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getParameter
     */
    @Override
    public String getParameter(String key) {
        String overrideParam = overrideParams.getParameter(key);
        return StringUtils.isNotEmpty(overrideParam) ? overrideParam : originUrl.getParameter(key);
    }

    /**
     * 读取服务参数。相关处理委托给 {@code overrideParams.getParameter}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceParameter
     */
    @Override
    public String getServiceParameter(String service, String key) {
        String overrideParam = overrideParams.getParameter(key);
        return StringUtils.isNotEmpty(overrideParam) ? overrideParam : originUrl.getServiceParameter(service, key);
    }

    /**
     * 读取服务方法参数。相关处理委托给 {@code overrideParams.getMethodParameter}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceMethodParameter
     */
    @Override
    public String getServiceMethodParameter(String protocolServiceKey, String method, String key) {
        String overrideParam = overrideParams.getMethodParameter(method, key);
        return StringUtils.isNotEmpty(overrideParam)
                ? overrideParam
                : originUrl.getServiceMethodParameter(protocolServiceKey, method, key);
    }

    /**
     * 读取方法参数。相关处理委托给 {@code overrideParams.getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getMethodParameter
     */
    @Override
    public String getMethodParameter(String method, String key) {
        String overrideParam = overrideParams.getMethodParameter(method, key);
        return StringUtils.isNotEmpty(overrideParam) ? overrideParam : originUrl.getMethodParameter(method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。相关处理委托给 {@code overrideParams.getMethodParameter}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#hasServiceMethodParameter(String,String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String protocolServiceKey, String method, String key) {
        return StringUtils.isNotEmpty(overrideParams.getMethodParameter(method, key))
                || originUrl.hasServiceMethodParameter(protocolServiceKey, method, key);
    }

    /**
     * 检查当前对象是否包含方法参数。相关处理委托给 {@code overrideParams.getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#hasMethodParameter(String,String)
     */
    @Override
    public boolean hasMethodParameter(String method, String key) {
        return StringUtils.isNotEmpty(overrideParams.getMethodParameter(method, key))
                || originUrl.hasMethodParameter(method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。相关处理委托给 {@code overrideParams.hasMethodParameter}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param method 方法
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#hasServiceMethodParameter(String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String protocolServiceKey, String method) {
        return overrideParams.hasMethodParameter(method)
                || originUrl.hasServiceMethodParameter(protocolServiceKey, method);
    }

    /**
     * 检查当前对象是否包含方法参数。相关处理委托给 {@code overrideParams.hasMethodParameter}。
     *
     * @param method 方法
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#hasMethodParameter(String)
     */
    @Override
    public boolean hasMethodParameter(String method) {
        return overrideParams.hasMethodParameter(method) || originUrl.hasMethodParameter(method);
    }

    /**
     * 读取服务参数集合。相关处理委托给 {@code result.putAll}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceParameters
     */
    @Override
    public Map<String, String> getServiceParameters(String protocolServiceKey) {
        Map<String, String> parameters = originUrl.getServiceParameters(protocolServiceKey);
        Map<String, String> overrideParameters = overrideParams.getParameters();
        Map<String, String> result = new HashMap<>((int) (parameters.size() + overrideParameters.size() / 0.75f) + 1);
        result.putAll(parameters);
        result.putAll(overrideParameters);
        return result;
    }

    /**
     * 读取参数集合。相关处理委托给 {@code result.putAll}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getParameters
     */
    @Override
    public Map<String, String> getParameters() {
        Map<String, String> parameters = originUrl.getParameters();
        Map<String, String> overrideParameters = overrideParams.getParameters();
        Map<String, String> result = new HashMap<>((int) (parameters.size() + overrideParameters.size() / 0.75f) + 1);
        result.putAll(parameters);
        result.putAll(overrideParameters);
        return result;
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#addParameter
     */
    @Override
    public URL addParameter(String key, String value) {
        return new OverrideInstanceAddressURL(originUrl, overrideParams.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#addParameterIfAbsent
     */
    @Override
    public URL addParameterIfAbsent(String key, String value) {
        return new OverrideInstanceAddressURL(originUrl, overrideParams.addParameterIfAbsent(key, value));
    }

    /**
     * 添加服务参数。
     * 结果取自 {@code originUrl.addServiceParameter(protocolServiceKey, key, value)}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#addServiceParameter
     */
    @Override
    public URL addServiceParameter(String protocolServiceKey, String key, String value) {
        return originUrl.addServiceParameter(protocolServiceKey, key, value);
    }

    /**
     * 结果取自 {@code originUrl.addServiceParameterIfAbsent(protocolServiceKey, key, value)}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#addServiceParameterIfAbsent
     */
    @Override
    public URL addServiceParameterIfAbsent(String protocolServiceKey, String key, String value) {
        return originUrl.addServiceParameterIfAbsent(protocolServiceKey, key, value);
    }

    /**
     * 添加消费者参数集合。
     * 结果取自 {@code originUrl.addConsumerParams(protocolServiceKey, params)}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param params 参数集合
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#addConsumerParams
     */
    @Override
    public URL addConsumerParams(String protocolServiceKey, Map<String, String> params) {
        return originUrl.addConsumerParams(protocolServiceKey, params);
    }

    /**
     * 相关处理委托给 {@code overrideParams.getAnyMethodParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getAnyMethodParameter
     */
    @Override
    public String getAnyMethodParameter(String key) {
        String overrideParam = overrideParams.getAnyMethodParameter(key);
        return StringUtils.isNotEmpty(overrideParam) ? overrideParam : originUrl.getAnyMethodParameter(key);
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。添加参数集合。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParameters(java.util.Map)
     */
    @Override
    public URL addParameters(Map<String, String> parameters) {
        return new OverrideInstanceAddressURL(originUrl, overrideParams.addParameters(parameters));
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParametersIfAbsent
     */
    @Override
    public URL addParametersIfAbsent(Map<String, String> parameters) {
        return new OverrideInstanceAddressURL(originUrl, overrideParams.addParametersIfAbsent(parameters));
    }

    /**
     * 读取URL参数。结果取自 {@code originUrl.getUrlParam()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getUrlParam
     */
    @Override
    public URLParam getUrlParam() {
        return originUrl.getUrlParam();
    }

    /**
     * 读取URL地址。结果取自 {@code originUrl.getUrlAddress()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getUrlAddress
     */
    @Override
    public URLAddress getUrlAddress() {
        return originUrl.getUrlAddress();
    }

    /**
     * 返回字段 {@code overrideParams}。
     */
    public URLParam getOverrideParams() {
        return overrideParams;
    }

    /**
     * 读取远端应用。结果取自 {@code originUrl.getRemoteApplication()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getRemoteApplication
     */
    @Override
    public String getRemoteApplication() {
        return originUrl.getRemoteApplication();
    }

    /**
     * 结果取自 {@code originUrl.getSide()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getSide
     */
    @Override
    public String getSide() {
        return originUrl.getSide();
    }

    /**
     * 读取当前作用域模型。结果取自 {@code originUrl.getScopeModel()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return originUrl.getScopeModel();
    }

    /**
     * 结果取自 {@code originUrl.getOrDefaultFrameworkModel()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getOrDefaultFrameworkModel
     */
    @Override
    public FrameworkModel getOrDefaultFrameworkModel() {
        return originUrl.getOrDefaultFrameworkModel();
    }

    /**
     * 结果取自 {@code originUrl.getOrDefaultApplicationModel()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getOrDefaultApplicationModel
     */
    @Override
    public ApplicationModel getOrDefaultApplicationModel() {
        return originUrl.getOrDefaultApplicationModel();
    }

    /**
     * 读取应用作用域模型。结果取自 {@code originUrl.getApplicationModel()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getApplicationModel
     */
    @Override
    public ApplicationModel getApplicationModel() {
        return originUrl.getApplicationModel();
    }

    /**
     * 结果取自 {@code originUrl.getOrDefaultModuleModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultModuleModel
     */
    @Override
    public ModuleModel getOrDefaultModuleModel() {
        return originUrl.getOrDefaultModuleModel();
    }

    /**
     * 读取服务模型。结果取自 {@code originUrl.getServiceModel()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return originUrl.getServiceModel();
    }

    /**
     * 读取提供者首项参数集合。结果取自 {@code originUrl.getProviderFirstParams()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#getProviderFirstParams
     */
    @Override
    public Set<String> getProviderFirstParams() {
        return originUrl.getProviderFirstParams();
    }

    /**
     * 设置提供者首项参数集合。
     * 具体调用 {@code originUrl.setProviderFirstParams(providerFirstParams)}。
     *
     * @param providerFirstParams 提供者首项参数集合
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#setProviderFirstParams
     */
    @Override
    public void setProviderFirstParams(Set<String> providerFirstParams) {
        originUrl.setProviderFirstParams(providerFirstParams);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#equals
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        OverrideInstanceAddressURL that = (OverrideInstanceAddressURL) o;
        return Objects.equals(overrideParams, that.overrideParams) && Objects.equals(originUrl, that.originUrl);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(super.hashCode(), overrideParams, originUrl)}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), overrideParams, originUrl);
    }

    /**
     * 转换为字符串。
     * 结果取自 {@code originUrl.toString() + ", overrideParams: " + overrideParams.toString()}。
     *
     * @see org.apache.dubbo.registry.client.InstanceAddressURL#toString
     */
    @Override
    public String toString() {
        return originUrl.toString() + ", overrideParams: " + overrideParams.toString();
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。
     */
    private Object readResolve() {
        // create a new object from the deserialized one
        return new OverrideInstanceAddressURL(this.originUrl, this.overrideParams);
    }

    /**
     * 新建并返回 {@code OverrideInstanceAddressURL}。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @see org.apache.dubbo.common.URL#newURL
     */
    @Override
    protected OverrideInstanceAddressURL newURL(URLAddress urlAddress, URLParam urlParam) {
        return new OverrideInstanceAddressURL(originUrl, overrideParams);
    }
}
