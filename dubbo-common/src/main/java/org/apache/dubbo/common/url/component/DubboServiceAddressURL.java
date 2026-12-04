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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;

/**
 * Dubbo URL 参数模型中的 {@code DubboServiceAddressURL}。
 * 承接 {@link org.apache.dubbo.common.url.component.ServiceAddressURL} 的约定。
 */
public class DubboServiceAddressURL extends ServiceAddressURL {

    /**
     * 结果取自 {@code valueOf(rawURL, consumerURL, null)}。
     *
     * @param rawURL 原始内容URL
     * @param consumerURL 消费者URL
     */
    public static DubboServiceAddressURL valueOf(String rawURL, URL consumerURL) {
        return valueOf(rawURL, consumerURL, null);
    }

    /**
     * 相关处理委托给 {@code url.getUrlAddress}。
     *
     * @param rawURL 原始内容URL
     * @param consumerURL 消费者URL
     */
    public static DubboServiceAddressURL valueOf(String rawURL, URL consumerURL, ServiceConfigURL overriddenURL) {
        URL url = valueOf(rawURL, true);
        return new DubboServiceAddressURL(url.getUrlAddress(), url.getUrlParam(), consumerURL, overriddenURL);
    }

    /** 由 {@link #setOverrideURL} 更新，{@link #getOverrideURL} 读取。 */
    private ServiceConfigURL overrideURL;

    /**
     * 构造时保存{@code overrideURL}。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @param consumerURL 消费者URL
     */
    public DubboServiceAddressURL(
            URLAddress urlAddress, URLParam urlParam, URL consumerURL, ServiceConfigURL overrideURL) {
        super(urlAddress, urlParam, consumerURL);
        this.overrideURL = overrideURL;
    }

    /**
     * 新建URL。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @see org.apache.dubbo.common.URL#newURL
     */
    @Override
    protected <T extends URL> T newURL(URLAddress urlAddress, URLParam urlParam) {
        return (T) new DubboServiceAddressURL(urlAddress, urlParam, this.consumerURL, this.overrideURL);
    }

    /**
     * 结果取自 {@code consumerURL.getParameter(SIDE_KEY)}。
     *
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getSide
     */
    @Override
    public String getSide() {
        return consumerURL.getParameter(SIDE_KEY);
    }

    /**
     * 读取参数。相关处理委托给 {@code overrideURL.getParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getParameter
     */
    @Override
    public String getParameter(String key) {
        String value = null;
        if (overrideURL != null) {
            value = overrideURL.getParameter(key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getParameter(key);
        }
        return value;
    }

    /**
     * 读取方法参数。相关处理委托给 {@code overrideURL.getMethodParameterStrict}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getMethodParameter
     */
    @Override
    public String getMethodParameter(String method, String key) {
        String value = null;
        if (overrideURL != null) {
            value = overrideURL.getMethodParameterStrict(method, key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getMethodParameter(method, key);
        }
        return value;
    }

    /**
     * 相关处理委托给 {@code overrideURL.getAnyMethodParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getAnyMethodParameter
     */
    @Override
    public String getAnyMethodParameter(String key) {
        String value = null;
        if (overrideURL != null) {
            value = overrideURL.getAnyMethodParameter(key);
        }
        if (StringUtils.isEmpty(value)) {
            value = super.getAnyMethodParameter(key);
        }
        return value;
    }

    /**
     * 相关处理委托给 {@code allParameters.putAll}。
     *
     * The returned parameters is imprecise regarding override priorities of consumer url and provider url.
     * This method is only used to pass the configuration in the 'client'.
     *
     * @see org.apache.dubbo.common.URL#getAllParameters
     */
    @Override
    public Map<String, String> getAllParameters() {
        Map<String, String> allParameters =
                new HashMap<>((int) (super.getParameters().size() / .75 + 1));
        allParameters.putAll(super.getParameters());
        if (consumerURL != null) {
            allParameters.putAll(consumerURL.getParameters());
        }
        if (overrideURL != null) {
            allParameters.putAll(overrideURL.getParameters());
        }
        return Collections.unmodifiableMap(allParameters);
    }

    /**
     * 返回字段 {@code overrideURL}。
     */
    public ServiceConfigURL getOverrideURL() {
        return overrideURL;
    }

    /**
     * 将 {@code overrideURL} 保存到字段 {@code overrideURL}。
     */
    public void setOverrideURL(ServiceConfigURL overrideURL) {
        this.overrideURL = overrideURL;
    }

    /**
     * 读取当前作用域模型。结果取自 {@code consumerURL.getScopeModel()}。
     *
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return consumerURL.getScopeModel();
    }

    /**
     * 读取服务模型。结果取自 {@code consumerURL.getServiceModel()}。
     *
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return consumerURL.getServiceModel();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     *
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#hashCode
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        return prime * super.hashCode() + (overrideURL == null ? 0 : overrideURL.hashCode());
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * ignore consumer url compare.
     * It's only meaningful for comparing two AddressURLs related to the same consumerURL.
     *
     * @param obj
     * @return
     * @see org.apache.dubbo.common.url.component.ServiceAddressURL#equals
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof DubboServiceAddressURL)) {
            return false;
        }
        if (overrideURL == null) {
            return super.equals(obj);
        } else {
            DubboServiceAddressURL other = (DubboServiceAddressURL) obj;
            boolean overrideEquals = Objects.equals(
                    overrideURL.getParameters(), other.getOverrideURL().getParameters());
            if (!overrideEquals) {
                return false;
            }

            Map<String, String> params = this.getParameters();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                String key = entry.getKey();
                if (overrideURL.getParameters().containsKey(key)) {
                    continue;
                }
                if (!entry.getValue().equals(other.getUrlParam().getParameter(key))) {
                    return false;
                }
            }
        }
        return true;
    }
}
