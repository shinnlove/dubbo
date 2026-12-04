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
package org.apache.dubbo.common.url.component;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.CATEGORY_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDERS_CATEGORY;

/**
 * Dubbo URL 参数模型中的 {@code ServiceAddressURL}。
 * 承接 {@link org.apache.dubbo.common.URL} 的约定。
 */
public abstract class ServiceAddressURL extends URL {
    /** 消费者URL。保存 {@link #getConsumerURL} 返回的值。 */
    protected final transient URL consumerURL;

    // cache
    /** {@code concatenatedPrams}的索引，映射类型为 {@code Map<String, String>}。 */
    private transient Map<String, String> concatenatedPrams;
    //    private transient Map<String, String> allParameters;

    /**
     * 构造时保存消费者URL。
     */
    public ServiceAddressURL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters,
            URL consumerURL) {
        super(protocol, username, password, host, port, path, parameters);
        this.consumerURL = consumerURL;
    }

    /**
     * 构造时保存消费者URL。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @param consumerURL 消费者URL
     */
    public ServiceAddressURL(URLAddress urlAddress, URLParam urlParam, URL consumerURL) {
        super(urlAddress, urlParam);
        this.consumerURL = consumerURL;
    }

    /**
     * 读取路径。{@code StringUtils.isNotEmpty(path)} 成立时返回 {@code path}。
     *
     * @see org.apache.dubbo.common.URL#getPath
     */
    @Override
    public String getPath() {
        String path = super.getPath();
        if (StringUtils.isNotEmpty(path)) {
            return path;
        }
        return consumerURL.getPath();
    }

    /**
     * 读取服务接口。结果取自 {@code consumerURL.getServiceInterface()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceInterface
     */
    @Override
    public String getServiceInterface() {
        return consumerURL.getServiceInterface();
    }

    /**
     * 读取应用。结果取自 {@code consumerURL.getApplication()}。
     *
     * @see org.apache.dubbo.common.URL#getApplication()
     */
    @Override
    public String getApplication() {
        return consumerURL.getApplication();
    }

    /**
     * 读取远端应用。结果取自 {@code super.getParameter(APPLICATION_KEY)}。
     *
     * @see org.apache.dubbo.common.URL#getRemoteApplication
     */
    @Override
    public String getRemoteApplication() {
        return super.getParameter(APPLICATION_KEY);
    }

    /**
     * 读取分组。结果取自 {@code super.getParameter(GROUP_KEY)}。
     *
     * @see org.apache.dubbo.common.URL#getGroup()
     */
    @Override
    public String getGroup() {
        return super.getParameter(GROUP_KEY);
    }

    /**
     * 读取版本。结果取自 {@code super.getParameter(VERSION_KEY)}。
     *
     * @see org.apache.dubbo.common.URL#getVersion()
     */
    @Override
    public String getVersion() {
        return super.getParameter(VERSION_KEY);
    }

    /**
     * 读取原始参数。{@code GROUP_KEY.equals(key)} 成立时返回 {@code getGroup()}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getOriginalParameter
     */
    @Override
    public String getOriginalParameter(String key) {
        // call corresponding methods directly, then we can remove the following if branches.
        if (GROUP_KEY.equals(key)) {
            return getGroup();
        } else if (VERSION_KEY.equals(key)) {
            return getVersion();
        } else if (APPLICATION_KEY.equals(key)) {
            return getRemoteApplication();
        } else if (SIDE_KEY.equals(key)) {
            return getSide();
        } else if (CATEGORY_KEY.equals(key)) {
            return getCategory();
        }
        return super.getParameter(key);
    }

    /**
     * 读取参数。{@code GROUP_KEY.equals(key)} 成立时返回 {@code getGroup()}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        // call corresponding methods directly, then we can remove the following if branches.
        if (GROUP_KEY.equals(key)) {
            return getGroup();
        } else if (VERSION_KEY.equals(key)) {
            return getVersion();
        } else if (APPLICATION_KEY.equals(key)) {
            return getRemoteApplication();
        } else if (SIDE_KEY.equals(key)) {
            return getSide();
        } else if (CATEGORY_KEY.equals(key)) {
            return getCategory();
        }
        String value = null;
        if (consumerURL != null) {
            value = consumerURL.getParameter(key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getParameter(key);
        }
        return value;
    }

    /**
     * 读取方法参数。其中读取参数的步骤交给 {@link #getParameter}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String)
     */
    @Override
    public String getMethodParameter(String method, String key) {
        String value = null;
        if (consumerURL != null) {
            value = consumerURL.getMethodParameterStrict(method, key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getMethodParameterStrict(method, key);
        }
        if (StringUtils.isEmpty(value)) {
            value = getParameter(key);
        }
        return value;
    }

    /**
     * 相关处理委托给 {@code consumerURL.getAnyMethodParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getAnyMethodParameter
     */
    @Override
    public String getAnyMethodParameter(String key) {
        String value = null;
        if (consumerURL != null) {
            value = consumerURL.getAnyMethodParameter(key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getAnyMethodParameter(key);
        }
        return value;
    }

    /**
     * {@code StringUtils.isNotEmpty(value)} 成立时返回 {@code value}。
     * 通过 {@code concatenatedPrams} 记录键值映射。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getConcatenatedParameter
     */
    @Override
    public String getConcatenatedParameter(String key) {
        if (concatenatedPrams == null) {
            concatenatedPrams = new HashMap<>(1);
        }
        String value = concatenatedPrams.get(key);
        if (StringUtils.isNotEmpty(value)) {
            return value;
        }

        // Combine filters and listeners on Provider and Consumer
        String remoteValue = super.getParameter(key);
        String localValue = consumerURL.getParameter(key);
        if (remoteValue != null && remoteValue.length() > 0 && localValue != null && localValue.length() > 0) {
            value = remoteValue + "," + localValue;
            concatenatedPrams.put(key, value);
            return value;
        }
        if (localValue != null && localValue.length() > 0) {
            value = localValue;
        } else if (remoteValue != null && remoteValue.length() > 0) {
            value = remoteValue;
        }
        concatenatedPrams.put(key, value);
        return value;
    }

    /**
     * 返回路径中使用 {@code PROVIDERS_CATEGORY} 作为结果。
     *
     * @see org.apache.dubbo.common.URL#getCategory()
     */
    @Override
    public String getCategory() {
        return PROVIDERS_CATEGORY;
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
     * 读取消费者URL。
     *
     * @return 消费者URL
     */
    public URL getConsumerURL() {
        return consumerURL;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code super.hashCode()}。
     *
     * @see org.apache.dubbo.common.URL#hashCode
     */
    @Override
    public int hashCode() {
        return super.hashCode();
    }

    /**
     * 读取当前作用域模型。结果取自 {@code consumerURL.getScopeModel()}。
     *
     * @see org.apache.dubbo.common.URL#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return consumerURL.getScopeModel();
    }

    /**
     * 读取服务模型。结果取自 {@code consumerURL.getServiceModel()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return consumerURL.getServiceModel();
    }

    /**
     * 设置当前作用域模型。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.URL#setScopeModel
     */
    @Override
    public URL setScopeModel(ScopeModel scopeModel) {
        throw new UnsupportedOperationException("setScopeModel is forbidden for ServiceAddressURL");
    }

    /**
     * 设置服务模型。
     *
     * @param serviceModel 服务模型
     * @see org.apache.dubbo.common.URL#setServiceModel
     */
    @Override
    public URL setServiceModel(ServiceModel serviceModel) {
        throw new UnsupportedOperationException("setServiceModel is forbidden for ServiceAddressURL");
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * ignore consumer url compare.
     * It's only meaningful for comparing two address urls related to the same consumerURL.
     *
     * @param obj
     * @return
     * @see org.apache.dubbo.common.URL#equals
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof ServiceAddressURL)) {
            return false;
        }
        return super.equals(obj);
    }

    /**
     * 转换为字符串。相关处理委托给 {@code consumerURL.getParameters}。
     *
     * @see org.apache.dubbo.common.URL#toString()
     */
    @Override
    public String toString() {
        URLParam totalParam = getUrlParam().addParametersIfAbsent(consumerURL.getParameters());
        return new ServiceConfigURL(getUrlAddress(), totalParam, null).toString();
    }
}
