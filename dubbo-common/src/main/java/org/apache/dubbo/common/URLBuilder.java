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
package org.apache.dubbo.common;

import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static org.apache.dubbo.common.constants.CommonConstants.SCOPE_MODEL;

/**
 * Dubbo 公共组件中的构建器。
 * 承接 {@link org.apache.dubbo.common.url.component.ServiceConfigURL} 的约定。
 */
public final class URLBuilder extends ServiceConfigURL {
    /** 协议。由 {@link #setProtocol} 更新的状态。 */
    private String protocol;

    /** 由 {@link #setUsername} 更新的状态。 */
    private String username;

    /** 由 {@link #setPassword} 更新的状态。 */
    private String password;

    // by default, host to registry
    /** 主机名。由 {@link #setHost} 更新的状态。 */
    private String host;

    // by default, port to registry
    /** 端口。由 {@link #build} 更新的状态。 */
    private int port;

    /** 路径。由 {@link #setPath} 更新的状态。 */
    private String path;

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private final Map<String, String> parameters;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes;

    /** 方法参数集合的索引，映射类型为 {@code Map<String, Map<String, String>>}。 */
    private Map<String, Map<String, String>> methodParameters;

    /**
     * 初始化 {@code URLBuilder}。
     */
    public URLBuilder() {
        protocol = null;
        username = null;
        password = null;
        host = null;
        port = 0;
        path = null;
        parameters = new HashMap<>();
        attributes = new HashMap<>();
        methodParameters = new HashMap<>();
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URLBuilder(String protocol, String host, int port) {
        this(protocol, null, null, host, port, null, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URLBuilder(String protocol, String host, int port, String[] pairs) {
        this(protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, parameters} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param parameters 参数集合
     */
    public URLBuilder(String protocol, String host, int port, Map<String, String> parameters) {
        this(protocol, null, null, host, port, null, parameters);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, path, null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URLBuilder(String protocol, String host, int port, String path) {
        this(protocol, null, null, host, port, path, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, path, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URLBuilder(String protocol, String host, int port, String path, String... pairs) {
        this(protocol, null, null, host, port, path, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, path, parameters} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     * @param parameters 参数集合
     */
    public URLBuilder(String protocol, String host, int port, String path, Map<String, String> parameters) {
        this(protocol, null, null, host, port, path, parameters);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, host, port, path, parameters, null} 作为委托参数。
     */
    public URLBuilder(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters) {
        this(protocol, username, password, host, port, path, parameters, null);
    }

    /**
     * 构造时保存协议、{@code username}、{@code password}。
     */
    public URLBuilder(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters,
            Map<String, Object> attributes) {
        this.protocol = protocol;
        this.username = username;
        this.password = password;
        this.host = host;
        this.port = port;
        this.path = path;
        this.parameters = parameters != null ? parameters : new HashMap<>();
        this.attributes = attributes != null ? attributes : new HashMap<>();
    }

    /**
     * 相关处理委托给 {@code url.getProtocol}。
     *
     * @param url 本次操作使用的 URL
     */
    public static URLBuilder from(URL url) {
        String protocol = url.getProtocol();
        String username = url.getUsername();
        String password = url.getPassword();
        String host = url.getHost();
        int port = url.getPort();
        String path = url.getPath();
        Map<String, String> parameters = new HashMap<>(url.getParameters());
        Map<String, Object> attributes = new HashMap<>(url.getAttributes());
        return new URLBuilder(protocol, username, password, host, port, path, parameters, attributes);
    }

    /**
     * {@code StringUtils.isEmpty(username) && StringUtils.isNotEmpty(password)} 成立时抛出 {@code IllegalArgumentException}。
     * 相关处理委托给 {@code path.length}。
     */
    public ServiceConfigURL build() {
        if (StringUtils.isEmpty(username) && StringUtils.isNotEmpty(password)) {
            throw new IllegalArgumentException("Invalid url, password without username!");
        }
        port = Math.max(port, 0);
        // trim the leading "/"
        int firstNonSlash = 0;
        if (path != null) {
            while (firstNonSlash < path.length() && path.charAt(firstNonSlash) == '/') {
                firstNonSlash++;
            }
            if (firstNonSlash >= path.length()) {
                path = "";
            } else if (firstNonSlash > 0) {
                path = path.substring(firstNonSlash);
            }
        }
        return new ServiceConfigURL(protocol, username, password, host, port, path, parameters, attributes);
    }

    /**
     * 写入属性。通过 {@code attributes} 记录键值映射。
     *
     * @param key 键
     * @param obj 对象
     * @see org.apache.dubbo.common.url.component.ServiceConfigURL#putAttribute
     */
    @Override
    public URLBuilder putAttribute(String key, Object obj) {
        attributes.put(key, obj);
        return this;
    }

    /**
     * 移除属性。通过 {@code attributes} 移除相应条目。
     *
     * @param key 键
     * @see org.apache.dubbo.common.url.component.ServiceConfigURL#removeAttribute
     */
    @Override
    public URLBuilder removeAttribute(String key) {
        attributes.remove(key);
        return this;
    }

    /**
     * 设置协议。返回当前对象以便连续配置。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.common.URL#setProtocol
     */
    @Override
    public URLBuilder setProtocol(String protocol) {
        this.protocol = protocol;
        return this;
    }

    /**
     * 将 {@code username} 保存到字段 {@code username}。返回当前对象以便连续配置。
     *
     * @see org.apache.dubbo.common.URL#setUsername
     */
    @Override
    public URLBuilder setUsername(String username) {
        this.username = username;
        return this;
    }

    /**
     * 将 {@code password} 保存到字段 {@code password}。返回当前对象以便连续配置。
     *
     * @see org.apache.dubbo.common.URL#setPassword
     */
    @Override
    public URLBuilder setPassword(String password) {
        this.password = password;
        return this;
    }

    /**
     * 设置主机名。返回当前对象以便连续配置。
     *
     * @param host 主机名
     * @see org.apache.dubbo.common.URL#setHost
     */
    @Override
    public URLBuilder setHost(String host) {
        this.host = host;
        return this;
    }

    /**
     * 设置端口。返回当前对象以便连续配置。
     *
     * @param port 端口
     * @see org.apache.dubbo.common.URL#setPort
     */
    @Override
    public URLBuilder setPort(int port) {
        this.port = port;
        return this;
    }

    /**
     * 设置地址。相关处理委托给 {@code address.lastIndexOf}。
     *
     * @param address 地址
     * @see org.apache.dubbo.common.URL#setAddress
     */
    @Override
    public URLBuilder setAddress(String address) {
        int i = address.lastIndexOf(':');
        String host;
        int port = this.port;
        if (i >= 0) {
            host = address.substring(0, i);
            port = Integer.parseInt(address.substring(i + 1));
        } else {
            host = address;
        }
        this.host = host;
        this.port = port;
        return this;
    }

    /**
     * 设置路径。返回当前对象以便连续配置。
     *
     * @param path 路径
     * @see org.apache.dubbo.common.URL#setPath
     */
    @Override
    public URLBuilder setPath(String path) {
        this.path = path;
        return this;
    }

    /**
     * 设置当前作用域模型。通过 {@code this.attributes} 记录键值映射。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.URL#setScopeModel
     */
    @Override
    public URLBuilder setScopeModel(ScopeModel scopeModel) {
        this.attributes.put(SCOPE_MODEL, scopeModel);
        return this;
    }

    /**
     * {@code StringUtils.isEmpty(value)} 成立时返回 {@code this}。
     * 其中添加参数的步骤交给 {@code addParameter}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameterAndEncoded
     */
    @Override
    public URLBuilder addParameterAndEncoded(String key, String value) {
        if (StringUtils.isEmpty(value)) {
            return this;
        }
        return addParameter(key, URL.encode(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,boolean)
     */
    @Override
    public URLBuilder addParameter(String key, boolean value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,char)
     */
    @Override
    public URLBuilder addParameter(String key, char value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,byte)
     */
    @Override
    public URLBuilder addParameter(String key, byte value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,short)
     */
    @Override
    public URLBuilder addParameter(String key, short value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,int)
     */
    @Override
    public URLBuilder addParameter(String key, int value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,long)
     */
    @Override
    public URLBuilder addParameter(String key, long value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,float)
     */
    @Override
    public URLBuilder addParameter(String key, float value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,double)
     */
    @Override
    public URLBuilder addParameter(String key, double value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。值为空时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public URLBuilder addParameter(String key, Enum<?> value) {
        if (value == null) {
            return this;
        }
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。值为空时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public URLBuilder addParameter(String key, Number value) {
        if (value == null) {
            return this;
        }
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。{@code value == null || value.length() == 0} 成立时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public URLBuilder addParameter(String key, CharSequence value) {
        if (value == null || value.length() == 0) {
            return this;
        }
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。
     * {@code StringUtils.isEmpty(key) || StringUtils.isEmpty(value)} 成立时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,String)
     */
    @Override
    public URLBuilder addParameter(String key, String value) {
        if (StringUtils.isEmpty(key) || StringUtils.isEmpty(value)) {
            return this;
        }

        parameters.put(key, value);
        return this;
    }

    /**
     * 添加方法参数。相关处理委托给 {@code URL.putMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param value 值
     */
    public URLBuilder addMethodParameter(String method, String key, String value) {
        if (StringUtils.isEmpty(method) || StringUtils.isEmpty(key) || StringUtils.isEmpty(value)) {
            return this;
        }
        URL.putMethodParameter(method, key, value, methodParameters);
        return this;
    }

    /**
     * {@code StringUtils.isEmpty(key) || StringUtils.isEmpty(value)} 成立时返回 {@code this}。
     * 其中检查当前对象是否包含参数的步骤交给 {@link #hasParameter}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameterIfAbsent
     */
    @Override
    public URLBuilder addParameterIfAbsent(String key, String value) {
        if (StringUtils.isEmpty(key) || StringUtils.isEmpty(value)) {
            return this;
        }
        if (hasParameter(key)) {
            return this;
        }
        parameters.put(key, value);
        return this;
    }

    /**
     * {@code hasMethodParameter(method, key)} 成立时返回 {@code this}。
     * 其中检查当前对象是否包含方法参数的步骤交给 {@link #hasMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param value 值
     */
    public URLBuilder addMethodParameterIfAbsent(String method, String key, String value) {
        if (StringUtils.isEmpty(method) || StringUtils.isEmpty(key) || StringUtils.isEmpty(value)) {
            return this;
        }
        if (hasMethodParameter(method, key)) {
            return this;
        }
        URL.putMethodParameter(method, key, value, methodParameters);
        return this;
    }

    /**
     * 添加参数集合。{@code CollectionUtils.isEmptyMap(parameters)} 成立时返回 {@code this}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParameters(java.util.Map)
     */
    @Override
    public URLBuilder addParameters(Map<String, String> parameters) {
        if (CollectionUtils.isEmptyMap(parameters)) {
            return this;
        }

        boolean hasAndEqual = true;
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            String oldValue = this.parameters.get(entry.getKey());
            String newValue = entry.getValue();
            if (!Objects.equals(oldValue, newValue)) {
                hasAndEqual = false;
                break;
            }
        }
        // return immediately if there's no change
        if (hasAndEqual) {
            return this;
        }

        this.parameters.putAll(parameters);
        return this;
    }

    /**
     * 添加方法参数集合。
     * {@code CollectionUtils.isEmptyMap(methodParameters)} 成立时返回 {@code this}。
     *
     * @param methodParameters 方法参数集合
     */
    public URLBuilder addMethodParameters(Map<String, Map<String, String>> methodParameters) {
        if (CollectionUtils.isEmptyMap(methodParameters)) {
            return this;
        }

        this.methodParameters.putAll(methodParameters);
        return this;
    }

    /**
     * {@code CollectionUtils.isEmptyMap(parameters)} 成立时返回 {@code this}。
     * 通过 {@code this.parameters} 保留先前已登记的值。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParametersIfAbsent
     */
    @Override
    public URLBuilder addParametersIfAbsent(Map<String, String> parameters) {
        if (CollectionUtils.isEmptyMap(parameters)) {
            return this;
        }
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            this.parameters.putIfAbsent(entry.getKey(), entry.getValue());
        }
        return this;
    }

    /**
     * 添加参数集合。{@code ArrayUtils.isEmpty(pairs)} 成立时返回 {@code this}。
     *
     * @see org.apache.dubbo.common.URL#addParameters(String[])
     */
    @Override
    public URLBuilder addParameters(String... pairs) {
        if (ArrayUtils.isEmpty(pairs)) {
            return this;
        }
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("Map pairs can not be odd number.");
        }
        Map<String, String> map = new HashMap<>();
        int len = pairs.length / 2;
        for (int i = 0; i < len; i++) {
            map.put(pairs[2 * i], pairs[2 * i + 1]);
        }
        return addParameters(map);
    }

    /**
     * 添加参数字符串。{@code StringUtils.isEmpty(query)} 成立时返回 {@code this}。
     *
     * @param query 查询参数
     * @see org.apache.dubbo.common.URL#addParameterString
     */
    @Override
    public URLBuilder addParameterString(String query) {
        if (StringUtils.isEmpty(query)) {
            return this;
        }
        return addParameters(StringUtils.parseQueryString(query));
    }

    /**
     * 移除参数。{@code StringUtils.isEmpty(key)} 成立时返回 {@code this}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#removeParameter
     */
    @Override
    public URLBuilder removeParameter(String key) {
        if (StringUtils.isEmpty(key)) {
            return this;
        }
        return removeParameters(key);
    }

    /**
     * 移除参数集合。{@code CollectionUtils.isEmpty(keys)} 成立时返回 {@code this}。
     *
     * @param keys 键集合
     * @see org.apache.dubbo.common.URL#removeParameters(java.util.Collection)
     */
    @Override
    public URLBuilder removeParameters(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return this;
        }
        return removeParameters(keys.toArray(new String[0]));
    }

    /**
     * 移除参数集合。{@code ArrayUtils.isEmpty(keys)} 成立时返回 {@code this}。
     *
     * @param keys 键集合
     * @see org.apache.dubbo.common.URL#removeParameters(String[])
     */
    @Override
    public URLBuilder removeParameters(String... keys) {
        if (ArrayUtils.isEmpty(keys)) {
            return this;
        }
        for (String key : keys) {
            parameters.remove(key);
        }
        return this;
    }

    /**
     * 清除参数集合。执行期间清空 {@code parameters}。
     *
     * @see org.apache.dubbo.common.URL#clearParameters
     */
    @Override
    public URLBuilder clearParameters() {
        parameters.clear();
        return this;
    }

    /**
     * 检查当前对象是否包含参数。其中读取参数的步骤交给 {@link #getParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasParameter
     */
    @Override
    public boolean hasParameter(String key) {
        String value = getParameter(key);
        return StringUtils.isNotEmpty(value);
    }

    /**
     * 检查当前对象是否包含方法参数。其中读取方法参数的步骤交给 {@link #getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasMethodParameter(String,String)
     */
    @Override
    public boolean hasMethodParameter(String method, String key) {
        if (method == null) {
            String suffix = "." + key;
            for (String fullKey : parameters.keySet()) {
                if (fullKey.endsWith(suffix)) {
                    return true;
                }
            }
            return false;
        }
        if (key == null) {
            String prefix = method + ".";
            for (String fullKey : parameters.keySet()) {
                if (fullKey.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }
        String value = getMethodParameter(method, key);
        return StringUtils.isNotEmpty(value);
    }

    /**
     * 读取参数。结果取自 {@code parameters.get(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        return parameters.get(key);
    }

    /**
     * 读取方法参数。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String)
     */
    @Override
    public String getMethodParameter(String method, String key) {
        Map<String, String> keyMap = methodParameters.get(method);
        String value = null;
        if (keyMap != null) {
            value = keyMap.get(key);
        }
        return value;
    }
}
