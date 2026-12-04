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
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.url.component.URLAddress;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.MetadataInfo;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REMOTE_APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.common.utils.StringUtils.isEmpty;
import static org.apache.dubbo.common.utils.StringUtils.isEquals;

/**
 * 应用级服务发现中的 {@code InstanceAddressURL}。
 * 承接 {@link org.apache.dubbo.common.URL} 的约定。
 */
public class InstanceAddressURL extends URL {
    /** 实例。保存 {@link #getInstance} 返回的值。 */
    private final ServiceInstance instance;

    /** 服务元数据。保存 {@link #getMetadataInfo} 返回的值。 */
    private final MetadataInfo metadataInfo;

    // cached numbers
    /** 提供者首项参数集合。由 {@link #setProviderFirstParams} 更新，{@link #getProviderFirstParams} 读取。 */
    private transient volatile Set<String> providerFirstParams;
    // one instance address url serves only one protocol.
    /** 协议。保存 {@link #getProtocol} 返回的值。 */
    private final transient String protocol;

    /**
     * 沿用本类的构造流程，以 {@code null, null, null} 作为委托参数。
     */
    protected InstanceAddressURL() {
        this(null, null, null);
    }

    /**
     * 构造时保存实例、服务元数据。
     *
     * @param instance 实例
     * @param metadataInfo 服务元数据
     */
    public InstanceAddressURL(ServiceInstance instance, MetadataInfo metadataInfo) {
        this.instance = instance;
        this.metadataInfo = metadataInfo;
        this.protocol = DUBBO;
    }

    /**
     * 构造时保存实例、服务元数据、协议。
     *
     * @param instance 实例
     * @param metadataInfo 服务元数据
     * @param protocol 协议
     */
    public InstanceAddressURL(ServiceInstance instance, MetadataInfo metadataInfo, String protocol) {
        this.instance = instance;
        this.metadataInfo = metadataInfo;
        this.protocol = protocol;
    }

    /**
     * 读取实例。
     *
     * @return 实例
     */
    public ServiceInstance getInstance() {
        return instance;
    }

    /**
     * 读取服务元数据。
     *
     * @return 服务元数据
     */
    public MetadataInfo getMetadataInfo() {
        return metadataInfo;
    }

    /**
     * 读取服务接口。结果取自 {@code RpcContext.getServiceContext().getInterfaceName()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceInterface
     */
    @Override
    public String getServiceInterface() {
        return RpcContext.getServiceContext().getInterfaceName();
    }

    /**
     * 读取分组。结果取自 {@code RpcContext.getServiceContext().getGroup()}。
     *
     * @see org.apache.dubbo.common.URL#getGroup()
     */
    @Override
    public String getGroup() {
        return RpcContext.getServiceContext().getGroup();
    }

    /**
     * 读取版本。结果取自 {@code RpcContext.getServiceContext().getVersion()}。
     *
     * @see org.apache.dubbo.common.URL#getVersion()
     */
    @Override
    public String getVersion() {
        return RpcContext.getServiceContext().getVersion();
    }

    /**
     * 读取协议。
     *
     * @see org.apache.dubbo.common.URL#getProtocol
     */
    @Override
    public String getProtocol() {
        return protocol;
    }

    /**
     * 读取带协议的服务键。
     * {@code isEquals(consumerProtocol, CONSUMER)} 成立时返回 {@code RpcContext.getServiceContext().getServiceKey()}。
     *
     * @see org.apache.dubbo.common.URL#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        // if protocol is not specified on consumer side, return serviceKey.
        URL consumerURL = RpcContext.getServiceContext().getConsumerUrl();
        String consumerProtocol = consumerURL == null ? null : consumerURL.getProtocol();
        if (isEquals(consumerProtocol, CONSUMER)) {
            return RpcContext.getServiceContext().getServiceKey();
        }
        // if protocol is specified on consumer side, return accurate protocolServiceKey
        else {
            return RpcContext.getServiceContext().getProtocolServiceKey();
        }
    }

    /**
     * 读取服务键。结果取自 {@code RpcContext.getServiceContext().getServiceKey()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceKey
     */
    @Override
    public String getServiceKey() {
        return RpcContext.getServiceContext().getServiceKey();
    }

    /**
     * 新建并返回 {@code ServiceConfigURL}。设置协议。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.common.URL#setProtocol
     */
    @Override
    public URL setProtocol(String protocol) {
        return new ServiceConfigURL(
                protocol, getUsername(), getPassword(), getHost(), getPort(), getPath(), getParameters(), attributes);
    }

    /**
     * 新建并返回 {@code ServiceConfigURL}。设置主机名。
     *
     * @param host 主机名
     * @see org.apache.dubbo.common.URL#setHost
     */
    @Override
    public URL setHost(String host) {
        return new ServiceConfigURL(
                getProtocol(), getUsername(), getPassword(), host, getPort(), getPath(), getParameters(), attributes);
    }

    /**
     * 新建并返回 {@code ServiceConfigURL}。设置端口。
     *
     * @param port 端口
     * @see org.apache.dubbo.common.URL#setPort
     */
    @Override
    public URL setPort(int port) {
        return new ServiceConfigURL(
                getProtocol(), getUsername(), getPassword(), getHost(), port, getPath(), getParameters(), attributes);
    }

    /**
     * 新建并返回 {@code ServiceConfigURL}。设置路径。
     *
     * @param path 路径
     * @see org.apache.dubbo.common.URL#setPath
     */
    @Override
    public URL setPath(String path) {
        return new ServiceConfigURL(
                getProtocol(), getUsername(), getPassword(), getHost(), getPort(), path, getParameters(), attributes);
    }

    /**
     * 读取地址。结果取自 {@code instance.getAddress()}。
     *
     * @see org.apache.dubbo.common.URL#getAddress
     */
    @Override
    public String getAddress() {
        return instance.getAddress();
    }

    /**
     * 读取主机名。结果取自 {@code instance.getHost()}。
     *
     * @see org.apache.dubbo.common.URL#getHost
     */
    @Override
    public String getHost() {
        return instance.getHost();
    }

    /**
     * 读取端口。结果取自 {@code instance.getPort()}。
     *
     * @see org.apache.dubbo.common.URL#getPort()
     */
    @Override
    public int getPort() {
        return instance.getPort();
    }

    /**
     * 结果取自 {@code instance.getHost()}。
     *
     * @see org.apache.dubbo.common.URL#getIp
     */
    @Override
    public String getIp() {
        return instance.getHost();
    }

    /**
     * 读取远端应用。结果取自 {@code instance.getServiceName()}。
     *
     * @see org.apache.dubbo.common.URL#getRemoteApplication
     */
    @Override
    public String getRemoteApplication() {
        return instance.getServiceName();
    }

    /**
     * 返回路径中使用 {@code CONSUMER_SIDE} 作为结果。
     *
     * @see org.apache.dubbo.common.URL#getSide()
     */
    @Override
    public String getSide() {
        return CONSUMER_SIDE;
    }

    /**
     * 读取路径。服务信息为空时返回 {@code getServiceInterface()}。
     *
     * @see org.apache.dubbo.common.URL#getPath
     */
    @Override
    public String getPath() {
        MetadataInfo.ServiceInfo serviceInfo = null;
        String protocolServiceKey = getProtocolServiceKey();
        if (StringUtils.isNotEmpty(protocolServiceKey)) {
            serviceInfo = getServiceInfo(protocolServiceKey);
        }
        if (serviceInfo == null) {
            return getServiceInterface();
        }
        return serviceInfo.getPath();
    }

    /**
     * 读取原始参数。{@code VERSION_KEY.equals(key)} 成立时返回 {@code getVersion()}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getOriginalParameter
     */
    @Override
    public String getOriginalParameter(String key) {
        if (VERSION_KEY.equals(key)) {
            return getVersion();
        } else if (GROUP_KEY.equals(key)) {
            return getGroup();
        } else if (INTERFACE_KEY.equals(key)) {
            return getServiceInterface();
        } else if (REMOTE_APPLICATION_KEY.equals(key)) {
            return instance.getServiceName();
        } else if (SIDE_KEY.equals(key)) {
            return getSide();
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return getInstanceParameter(key);
        }
        return getServiceParameter(protocolServiceKey, key);
    }

    /**
     * 读取参数。{@code VERSION_KEY.equals(key)} 成立时返回 {@code getVersion()}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        if (VERSION_KEY.equals(key)) {
            return getVersion();
        } else if (GROUP_KEY.equals(key)) {
            return getGroup();
        } else if (INTERFACE_KEY.equals(key)) {
            return getServiceInterface();
        } else if (REMOTE_APPLICATION_KEY.equals(key)) {
            return instance.getServiceName();
        } else if (SIDE_KEY.equals(key)) {
            return getSide();
        }

        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                String v = consumerUrl.getParameter(key);
                if (StringUtils.isNotEmpty(v)) {
                    return v;
                }
            }
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return getInstanceParameter(key);
        }
        return getServiceParameter(protocolServiceKey, key);
    }

    /**
     * 读取原始服务参数。其中读取实例参数的步骤交给 {@link #getInstanceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.common.URL#getOriginalServiceParameter
     */
    @Override
    public String getOriginalServiceParameter(String service, String key) {
        if (metadataInfo != null) {
            String value = metadataInfo.getParameter(key, service);
            if (StringUtils.isNotEmpty(value)) {
                return value;
            }
        }

        return getInstanceParameter(key);
    }

    /**
     * 读取服务参数。内部调用 {@link #consumerParamFirst}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String)
     */
    @Override
    public String getServiceParameter(String service, String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                String v = consumerUrl.getServiceParameter(service, key);
                if (StringUtils.isNotEmpty(v)) {
                    return v;
                }
            }
        }

        if (metadataInfo != null) {
            String value = metadataInfo.getParameter(key, service);
            if (StringUtils.isNotEmpty(value)) {
                return value;
            }
        }

        return getInstanceParameter(key);
    }

    /**
     * 读取服务方法参数。{@code null == serviceInfo} 成立时返回 {@code getParameter(key)}。
     *
     * method parameter only exists in ServiceInfo
     *
     * @param method
     * @param key
     * @return
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String)
     */
    @Override
    public String getServiceMethodParameter(String protocolServiceKey, String method, String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                String v = consumerUrl.getServiceMethodParameter(protocolServiceKey, method, key);
                if (StringUtils.isNotEmpty(v)) {
                    return v;
                }
            }
        }

        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
        if (null == serviceInfo) {
            return getParameter(key);
        }

        String value = serviceInfo.getMethodParameter(method, key, null);
        if (StringUtils.isNotEmpty(value)) {
            return value;
        }
        return getParameter(key);
    }

    /**
     * 读取方法参数。{@code isEmpty(protocolServiceKey)} 成立时返回 {@code null}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String)
     */
    @Override
    public String getMethodParameter(String method, String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                String v = consumerUrl.getMethodParameter(method, key);
                if (StringUtils.isNotEmpty(v)) {
                    return v;
                }
            }
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return null;
        }
        return getServiceMethodParameter(protocolServiceKey, method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。{@code null == serviceInfo} 成立时返回 {@code false}。
     *
     * method parameter only exists in ServiceInfo
     *
     * @param method
     * @param key
     * @return
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.common.URL#hasServiceMethodParameter(String,String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String protocolServiceKey, String method, String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                if (consumerUrl.hasServiceMethodParameter(protocolServiceKey, method, key)) {
                    return true;
                }
            }
        }

        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);

        if (isEmpty(method)) {
            String suffix = "." + key;
            for (String fullKey : getParameters().keySet()) {
                if (fullKey.endsWith(suffix)) {
                    return true;
                }
            }
            return false;
        }
        if (isEmpty(key)) {
            String prefix = method + ".";
            for (String fullKey : getParameters().keySet()) {
                if (fullKey.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }

        if (null == serviceInfo) {
            return false;
        }

        return serviceInfo.hasMethodParameter(method, key);
    }

    /**
     * 检查当前对象是否包含方法参数。{@code isEmpty(protocolServiceKey)} 成立时返回 {@code false}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasMethodParameter(String,String)
     */
    @Override
    public boolean hasMethodParameter(String method, String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                if (consumerUrl.hasMethodParameter(method, key)) {
                    return true;
                }
            }
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return false;
        }
        return hasServiceMethodParameter(protocolServiceKey, method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。{@code null == serviceInfo} 成立时返回 {@code false}。
     *
     * method parameter only exists in ServiceInfo
     *
     * @param method
     * @return
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.common.URL#hasServiceMethodParameter(String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String protocolServiceKey, String method) {
        URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
        if (consumerUrl != null) {
            if (consumerUrl.hasServiceMethodParameter(protocolServiceKey, method)) {
                return true;
            }
        }

        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
        if (null == serviceInfo) {
            return false;
        }

        return serviceInfo.hasMethodParameter(method);
    }

    /**
     * 检查当前对象是否包含方法参数。{@code isEmpty(protocolServiceKey)} 成立时返回 {@code false}。
     *
     * @param method 方法
     * @see org.apache.dubbo.common.URL#hasMethodParameter(String)
     */
    @Override
    public boolean hasMethodParameter(String method) {
        URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
        if (consumerUrl != null) {
            if (consumerUrl.hasMethodParameter(method)) {
                return true;
            }
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return false;
        }
        return hasServiceMethodParameter(protocolServiceKey, method);
    }

    /**
     * 读取原始服务参数集合。其中读取实例的步骤交给 {@link #getInstance}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.common.URL#getOriginalServiceParameters
     */
    @Override
    public Map<String, String> getOriginalServiceParameters(String protocolServiceKey) {
        Map<String, String> instanceParams = getInstance().getAllParams();
        Map<String, String> metadataParams =
                (metadataInfo == null ? new HashMap<>() : metadataInfo.getParameters(protocolServiceKey));
        int i = instanceParams == null ? 0 : instanceParams.size();
        int j = metadataParams == null ? 0 : metadataParams.size();
        Map<String, String> params = new HashMap<>((int) ((i + j) / 0.75) + 1);
        if (instanceParams != null) {
            params.putAll(instanceParams);
        }
        if (metadataParams != null) {
            params.putAll(metadataParams);
        }

        return params;
    }

    /**
     * 读取服务参数集合。其中读取实例的步骤交给 {@link #getInstance}。
     *
     * Avoid calling this method in RPC call.
     *
     * @return
     * @param protocolServiceKey 带协议的服务键
     * @see org.apache.dubbo.common.URL#getServiceParameters
     */
    @Override
    public Map<String, String> getServiceParameters(String protocolServiceKey) {
        Map<String, String> instanceParams = getInstance().getAllParams();
        Map<String, String> metadataParams =
                (metadataInfo == null ? new HashMap<>() : metadataInfo.getParameters(protocolServiceKey));
        int i = instanceParams == null ? 0 : instanceParams.size();
        int j = metadataParams == null ? 0 : metadataParams.size();
        Map<String, String> params = new HashMap<>((int) ((i + j) / 0.75) + 1);
        if (instanceParams != null) {
            params.putAll(instanceParams);
        }
        if (metadataParams != null) {
            params.putAll(metadataParams);
        }

        URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
        if (consumerUrl != null) {
            Map<String, String> consumerParams = new HashMap<>(consumerUrl.getParameters());
            if (CollectionUtils.isNotEmpty(providerFirstParams)) {
                providerFirstParams.forEach(consumerParams::remove);
            }
            params.putAll(consumerParams);
        }
        return params;
    }

    /**
     * 读取原始参数集合。
     * {@code isEmpty(protocolServiceKey)} 成立时返回 {@code getInstance().getAllParams()}。
     *
     * @see org.apache.dubbo.common.URL#getOriginalParameters
     */
    @Override
    public Map<String, String> getOriginalParameters() {
        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return getInstance().getAllParams();
        }
        return getOriginalServiceParameters(protocolServiceKey);
    }

    /**
     * 读取参数集合。
     * {@code isEmpty(protocolServiceKey)} 成立时返回 {@code getInstance().getAllParams()}。
     *
     * @see org.apache.dubbo.common.URL#getParameters()
     */
    @Override
    public Map<String, String> getParameters() {
        String protocolServiceKey = getProtocolServiceKey();
        if (isEmpty(protocolServiceKey)) {
            return getInstance().getAllParams();
        }
        return getServiceParameters(protocolServiceKey);
    }

    /**
     * 添加参数。{@code isEmpty(key) || isEmpty(value)} 成立时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,String)
     */
    @Override
    public URL addParameter(String key, String value) {
        if (isEmpty(key) || isEmpty(value)) {
            return this;
        }

        getInstance().putExtendParam(key, value);
        return this;
    }

    /**
     * {@code isEmpty(key) || isEmpty(value)} 成立时返回 {@code this}。
     * 其中读取实例的步骤交给 {@link #getInstance}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameterIfAbsent
     */
    @Override
    public URL addParameterIfAbsent(String key, String value) {
        if (isEmpty(key) || isEmpty(value)) {
            return this;
        }

        getInstance().putExtendParamIfAbsent(key, value);
        return this;
    }

    /**
     * 添加服务参数。{@code isEmpty(key) || isEmpty(value)} 成立时返回 {@code this}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addServiceParameter(String protocolServiceKey, String key, String value) {
        if (isEmpty(key) || isEmpty(value)) {
            return this;
        }

        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
        if (null != serviceInfo) {
            serviceInfo.addParameter(key, value);
        }

        return this;
    }

    /**
     * {@code isEmpty(key) || isEmpty(value)} 成立时返回 {@code this}。
     * 其中读取服务信息的步骤交给 {@link #getServiceInfo}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addServiceParameterIfAbsent(String protocolServiceKey, String key, String value) {
        if (isEmpty(key) || isEmpty(value)) {
            return this;
        }

        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
        if (null != serviceInfo) {
            serviceInfo.addParameterIfAbsent(key, value);
        }

        return this;
    }

    /**
     * 添加消费者参数集合。其中读取服务信息的步骤交给 {@link #getServiceInfo}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param params 参数集合
     * @return 本次操作得到的 URL
     */
    public URL addConsumerParams(String protocolServiceKey, Map<String, String> params) {
        MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
        if (null != serviceInfo) {
            serviceInfo.addConsumerParams(params);
        }

        return this;
    }

    /**
     * 内部调用 {@link #consumerParamFirst}。
     *
     * Gets method level value of the specified key.
     *
     * @param key
     * @return
     * @see org.apache.dubbo.common.URL#getAnyMethodParameter
     */
    @Override
    public String getAnyMethodParameter(String key) {
        if (consumerParamFirst(key)) {
            URL consumerUrl = RpcContext.getServiceContext().getConsumerUrl();
            if (consumerUrl != null) {
                String v = consumerUrl.getAnyMethodParameter(key);
                if (StringUtils.isNotEmpty(v)) {
                    return v;
                }
            }
        }

        String suffix = "." + key;
        String protocolServiceKey = getProtocolServiceKey();
        if (StringUtils.isNotEmpty(protocolServiceKey)) {
            MetadataInfo.ServiceInfo serviceInfo = getServiceInfo(protocolServiceKey);
            if (null == serviceInfo) {
                return null;
            }

            for (String fullKey : serviceInfo.getAllParams().keySet()) {
                if (fullKey.endsWith(suffix)) {
                    return getParameter(fullKey);
                }
            }
        }
        return null;
    }

    /**
     * 读取URL参数。
     *
     * @see org.apache.dubbo.common.URL#getUrlParam
     */
    @Override
    public URLParam getUrlParam() {
        throw new UnsupportedOperationException("URLParam is replaced with MetadataInfo in instance url");
    }

    /**
     * 读取URL地址。
     *
     * @see org.apache.dubbo.common.URL#getUrlAddress
     */
    @Override
    public URLAddress getUrlAddress() {
        throw new UnsupportedOperationException("URLAddress is replaced with ServiceInstance in instance url");
    }

    /**
     * 读取服务信息。结果取自 {@code metadataInfo.getValidServiceInfo(protocolServiceKey)}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @return 服务信息
     */
    private MetadataInfo.ServiceInfo getServiceInfo(String protocolServiceKey) {
        return metadataInfo.getValidServiceInfo(protocolServiceKey);
    }

    /**
     * 读取实例参数。{@code StringUtils.isNotEmpty(value)} 成立时返回 {@code value}。
     *
     * @param key 键
     * @return 实例参数
     */
    private String getInstanceParameter(String key) {
        String value = this.instance.getMetadata().get(key);
        if (StringUtils.isNotEmpty(value)) {
            return value;
        }
        return this.instance.getExtendParam(key);
    }

    /**
     * 读取实例元数据。结果取自 {@code this.instance.getMetadata()}。
     *
     * @return 实例元数据
     */
    private Map<String, String> getInstanceMetadata() {
        return this.instance.getMetadata();
    }

    /**
     * 结果取自 {@code instance.getOrDefaultApplicationModel().getFrameworkModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultFrameworkModel
     */
    @Override
    public FrameworkModel getOrDefaultFrameworkModel() {
        return instance.getOrDefaultApplicationModel().getFrameworkModel();
    }

    /**
     * 结果取自 {@code instance.getOrDefaultApplicationModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultApplicationModel
     */
    @Override
    public ApplicationModel getOrDefaultApplicationModel() {
        return instance.getOrDefaultApplicationModel();
    }

    /**
     * 读取应用作用域模型。结果取自 {@code instance.getApplicationModel()}。
     *
     * @see org.apache.dubbo.common.URL#getApplicationModel
     */
    @Override
    public ApplicationModel getApplicationModel() {
        return instance.getApplicationModel();
    }

    /**
     * 读取当前作用域模型。相关处理委托给 {@code Optional.ofNullable}。
     *
     * @see org.apache.dubbo.common.URL#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return Optional.ofNullable(RpcContext.getServiceContext().getConsumerUrl())
                .map(URL::getScopeModel)
                .orElse(super.getScopeModel());
    }

    /**
     * 读取服务模型。
     * 结果取自 {@code RpcContext.getServiceContext().getConsumerUrl().getServiceModel()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return RpcContext.getServiceContext().getConsumerUrl().getServiceModel();
    }

    /**
     * 读取提供者首项参数集合。
     *
     * @return 提供者首项参数集合
     */
    public Set<String> getProviderFirstParams() {
        return providerFirstParams;
    }

    /**
     * 设置提供者首项参数集合。
     *
     * @param providerFirstParams 提供者首项参数集合
     */
    public void setProviderFirstParams(Set<String> providerFirstParams) {
        this.providerFirstParams = providerFirstParams;
    }

    /**
     * {@code CollectionUtils.isNotEmpty(providerFirstParams)} 成立时返回 {@code !providerFirstParams.contains(key)}。
     * 相关处理委托给 {@code providerFirstParams.contains}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    private boolean consumerParamFirst(String key) {
        if (CollectionUtils.isNotEmpty(providerFirstParams)) {
            return !providerFirstParams.contains(key);
        } else {
            return true;
        }
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.URL#equals
     */
    @Override
    public boolean equals(Object obj) {
        // instance metadata equals
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof InstanceAddressURL)) {
            return false;
        }

        InstanceAddressURL that = (InstanceAddressURL) obj;

        return this.getInstance().equals(that.getInstance());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code getInstance().hashCode()}。
     *
     * @see org.apache.dubbo.common.URL#hashCode
     */
    @Override
    public int hashCode() {
        return getInstance().hashCode();
    }

    /**
     * 转换为字符串。服务元数据为空时返回 {@code instance.toString()}。
     *
     * @see org.apache.dubbo.common.URL#toString()
     */
    @Override
    public String toString() {
        if (instance == null) {
            return "{}";
        }
        if (metadataInfo == null) {
            return instance.toString();
        }

        String protocolServiceKey = getProtocolServiceKey();
        if (StringUtils.isNotEmpty(protocolServiceKey)) {
            return instance.toString() + ", " + metadataInfo.getServiceString(protocolServiceKey);
        }

        return instance.toString();
    }
}
