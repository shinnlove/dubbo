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
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Dubbo URL 参数模型中的 {@code ServiceConfigURL}。
 * 承接 {@link org.apache.dubbo.common.URL} 的约定。
 */
public class ServiceConfigURL extends URL {

    /** URL集合的索引，映射类型为 {@code ConcurrentMap<String, URL>}。 */
    private transient volatile ConcurrentMap<String, URL> urls;

    /** {@code numbers}的索引，映射类型为 {@code ConcurrentMap<String, Number>}。 */
    private transient volatile ConcurrentMap<String, Number> numbers;

    /** {@code methodNumbers}的索引，映射类型为 {@code ConcurrentMap<String, Map<String, Number>>}。 */
    private transient volatile ConcurrentMap<String, Map<String, Number>> methodNumbers;

    /** 完整。保存 {@link #toFullString} 返回的值。 */
    private transient volatile String full;

    /** 字符串。保存 {@link #toString} 返回的值。 */
    private transient volatile String string;

    /** 保存 {@link #toIdentityString} 返回的值。 */
    private transient volatile String identity;

    /** 参数。保存 {@link #toParameterString} 返回的值。 */
    private transient volatile String parameter;

    /**
     * 初始化 {@code ServiceConfigURL}。
     */
    public ServiceConfigURL() {
        super();
    }

    /**
     * 将 {@code urlAddress, urlParam, attributes} 传给父类构造器。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @param attributes 属性集合
     */
    public ServiceConfigURL(URLAddress urlAddress, URLParam urlParam, Map<String, Object> attributes) {
        super(urlAddress, urlParam, attributes);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, (Map<String, String>) null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public ServiceConfigURL(String protocol, String host, int port) {
        this(protocol, null, null, host, port, null, (Map<String, String>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public ServiceConfigURL(
            String protocol,
            String host,
            int port,
            String[] pairs) { // varargs ... conflict with the following path argument, use array instead.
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
    public ServiceConfigURL(String protocol, String host, int port, Map<String, String> parameters) {
        this(protocol, null, null, host, port, null, parameters);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, path, (Map<String, String>) null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public ServiceConfigURL(String protocol, String host, int port, String path) {
        this(protocol, null, null, host, port, path, (Map<String, String>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, path, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public ServiceConfigURL(String protocol, String host, int port, String path, String... pairs) {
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
    public ServiceConfigURL(String protocol, String host, int port, String path, Map<String, String> parameters) {
        this(protocol, null, null, host, port, path, parameters);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, host, port, path, (Map<String, String>) null} 作为委托参数。
     */
    public ServiceConfigURL(String protocol, String username, String password, String host, int port, String path) {
        this(protocol, username, password, host, port, path, (Map<String, String>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     */
    public ServiceConfigURL(
            String protocol, String username, String password, String host, int port, String path, String... pairs) {
        this(protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 将初始化委托给另一构造重载。
     */
    public ServiceConfigURL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters) {
        this(new PathURLAddress(protocol, username, password, path, host, port), URLParam.parse(parameters), null);
    }

    /**
     * 将初始化委托给另一构造重载。
     */
    public ServiceConfigURL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters,
            Map<String, Object> attributes) {
        this(
                new PathURLAddress(protocol, username, password, path, host, port),
                URLParam.parse(parameters),
                attributes);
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
        return (T) new ServiceConfigURL(urlAddress, urlParam, attributes);
    }

    /**
     * 添加属性集合。相关处理委托给 {@code newAttributes.putAll}。
     *
     * @param attributeMap 属性映射表
     * @see org.apache.dubbo.common.URL#addAttributes
     */
    @Override
    public URL addAttributes(Map<String, Object> attributeMap) {
        Map<String, Object> newAttributes = new HashMap<>();
        if (this.attributes != null) {
            newAttributes.putAll(this.attributes);
        }
        newAttributes.putAll(attributeMap);
        return new ServiceConfigURL(getUrlAddress(), getUrlParam(), newAttributes);
    }

    /**
     * 写入属性。相关处理委托给 {@code newAttributes.putAll}。
     *
     * @param key 键
     * @param obj 对象
     * @see org.apache.dubbo.common.URL#putAttribute
     */
    @Override
    public ServiceConfigURL putAttribute(String key, Object obj) {
        Map<String, Object> newAttributes = new HashMap<>();
        if (attributes != null) {
            newAttributes.putAll(attributes);
        }
        newAttributes.put(key, obj);
        return new ServiceConfigURL(getUrlAddress(), getUrlParam(), newAttributes);
    }

    /**
     * 移除属性。相关处理委托给 {@code newAttributes.putAll}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#removeAttribute
     */
    @Override
    public URL removeAttribute(String key) {
        Map<String, Object> newAttributes = new HashMap<>();
        if (attributes != null) {
            newAttributes.putAll(attributes);
        }
        newAttributes.remove(key);
        return new ServiceConfigURL(getUrlAddress(), getUrlParam(), newAttributes);
    }

    /**
     * 转换为字符串。字符串有值时返回 {@code string}。
     *
     * @see org.apache.dubbo.common.URL#toString()
     */
    @Override
    public String toString() {
        if (string != null) {
            return string;
        }
        return string = super.toString();
    }

    /**
     * 转换为完整字符串。完整有值时返回 {@code full}。
     *
     * @see org.apache.dubbo.common.URL#toFullString()
     */
    @Override
    public String toFullString() {
        if (full != null) {
            return full;
        }
        return full = super.toFullString();
    }

    /**
     * {@code identity}有值时返回 {@code identity}。
     * 相关处理委托给 {@code super.toIdentityString}。
     *
     * @see org.apache.dubbo.common.URL#toIdentityString()
     */
    @Override
    public String toIdentityString() {
        if (identity != null) {
            return identity;
        }
        return identity = super.toIdentityString();
    }

    /**
     * 转换为参数字符串。参数有值时返回 {@code parameter}。
     *
     * @see org.apache.dubbo.common.URL#toParameterString()
     */
    @Override
    public String toParameterString() {
        if (parameter != null) {
            return parameter;
        }
        return parameter = super.toParameterString();
    }

    /**
     * 读取URL参数。{@code u}有值时返回 {@code u}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getUrlParameter
     */
    @Override
    public URL getUrlParameter(String key) {
        URL u = getUrls().get(key);
        if (u != null) {
            return u;
        }
        String value = getParameterAndDecoded(key);
        if (StringUtils.isEmpty(value)) {
            return null;
        }
        u = URL.valueOf(value);
        getUrls().put(key, u);
        return u;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.doubleValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,double)
     */
    @Override
    public double getParameter(String key, double defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.doubleValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        double d = Double.parseDouble(value);
        getNumbers().put(key, d);
        return d;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.floatValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,float)
     */
    @Override
    public float getParameter(String key, float defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.floatValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        float f = Float.parseFloat(value);
        getNumbers().put(key, f);
        return f;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.longValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,long)
     */
    @Override
    public long getParameter(String key, long defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.longValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        long l = Long.parseLong(value);
        getNumbers().put(key, l);
        return l;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.intValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,int)
     */
    @Override
    public int getParameter(String key, int defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.intValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        int i = Integer.parseInt(value);
        getNumbers().put(key, i);
        return i;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.shortValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,short)
     */
    @Override
    public short getParameter(String key, short defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.shortValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        short s = Short.parseShort(value);
        getNumbers().put(key, s);
        return s;
    }

    /**
     * 读取参数。{@code n}有值时返回 {@code n.byteValue()}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,byte)
     */
    @Override
    public byte getParameter(String key, byte defaultValue) {
        Number n = getNumbers().get(key);
        if (n != null) {
            return n.byteValue();
        }
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        byte b = Byte.parseByte(value);
        getNumbers().put(key, b);
        return b;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.doubleValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,double)
     */
    @Override
    public double getMethodParameter(String method, String key, double defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.doubleValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        double d = Double.parseDouble(value);
        updateCachedNumber(method, key, d);
        return d;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.floatValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,float)
     */
    @Override
    public float getMethodParameter(String method, String key, float defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.floatValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        float f = Float.parseFloat(value);
        updateCachedNumber(method, key, f);
        return f;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.longValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,long)
     */
    @Override
    public long getMethodParameter(String method, String key, long defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.longValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        long l = Long.parseLong(value);
        updateCachedNumber(method, key, l);
        return l;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.intValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,int)
     */
    @Override
    public int getMethodParameter(String method, String key, int defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.intValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        int i = Integer.parseInt(value);
        updateCachedNumber(method, key, i);
        return i;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.shortValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,short)
     */
    @Override
    public short getMethodParameter(String method, String key, short defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.shortValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        short s = Short.parseShort(value);
        updateCachedNumber(method, key, s);
        return s;
    }

    /**
     * 读取方法参数。{@code n}有值时返回 {@code n.byteValue()}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,byte)
     */
    @Override
    public byte getMethodParameter(String method, String key, byte defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.byteValue();
        }
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        byte b = Byte.parseByte(value);
        updateCachedNumber(method, key, b);
        return b;
    }

    /**
     * 读取服务参数。{@code n}有值时返回 {@code n.doubleValue()}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,double)
     */
    @Override
    public double getServiceParameter(String service, String key, double defaultValue) {
        Number n = getServiceNumbers(service).get(key);
        if (n != null) {
            return n.doubleValue();
        }
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        double d = Double.parseDouble(value);
        getNumbers().put(key, d);
        return d;
    }

    /**
     * 读取服务参数。{@code n}有值时返回 {@code n.floatValue()}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,float)
     */
    @Override
    public float getServiceParameter(String service, String key, float defaultValue) {
        Number n = getServiceNumbers(service).get(key);
        if (n != null) {
            return n.floatValue();
        }
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        float f = Float.parseFloat(value);
        getNumbers().put(key, f);
        return f;
    }

    /**
     * 读取服务参数。{@code n}有值时返回 {@code n.longValue()}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,long)
     */
    @Override
    public long getServiceParameter(String service, String key, long defaultValue) {
        Number n = getServiceNumbers(service).get(key);
        if (n != null) {
            return n.longValue();
        }
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        long l = Long.parseLong(value);
        getNumbers().put(key, l);
        return l;
    }

    /**
     * 读取服务参数。{@code n}有值时返回 {@code n.shortValue()}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,short)
     */
    @Override
    public short getServiceParameter(String service, String key, short defaultValue) {
        Number n = getServiceNumbers(service).get(key);
        if (n != null) {
            return n.shortValue();
        }
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        short s = Short.parseShort(value);
        getNumbers().put(key, s);
        return s;
    }

    /**
     * 读取服务参数。{@code n}有值时返回 {@code n.byteValue()}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,byte)
     */
    @Override
    public byte getServiceParameter(String service, String key, byte defaultValue) {
        Number n = getServiceNumbers(service).get(key);
        if (n != null) {
            return n.byteValue();
        }
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        byte b = Byte.parseByte(value);
        getNumbers().put(key, b);
        return b;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.doubleValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,double)
     */
    @Override
    public double getServiceMethodParameter(String service, String method, String key, double defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.doubleValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        double d = Double.parseDouble(value);
        updateCachedNumber(method, key, d);
        return d;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.floatValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,float)
     */
    @Override
    public float getServiceMethodParameter(String service, String method, String key, float defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.floatValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        float f = Float.parseFloat(value);
        updateCachedNumber(method, key, f);
        return f;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.longValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,long)
     */
    @Override
    public long getServiceMethodParameter(String service, String method, String key, long defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.longValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        long l = Long.parseLong(value);
        updateCachedNumber(method, key, l);
        return l;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.intValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,int)
     */
    @Override
    public int getServiceMethodParameter(String service, String method, String key, int defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.intValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        int i = Integer.parseInt(value);
        updateCachedNumber(method, key, i);
        return i;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.shortValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,short)
     */
    @Override
    public short getServiceMethodParameter(String service, String method, String key, short defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.shortValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        short s = Short.parseShort(value);
        updateCachedNumber(method, key, s);
        return s;
    }

    /**
     * 读取服务方法参数。{@code n}有值时返回 {@code n.byteValue()}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,byte)
     */
    @Override
    public byte getServiceMethodParameter(String service, String method, String key, byte defaultValue) {
        Number n = getCachedNumber(method, key);
        if (n != null) {
            return n.byteValue();
        }
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        byte b = Byte.parseByte(value);
        updateCachedNumber(method, key, b);
        return b;
    }

    /**
     * 读取URL集合。
     *
     * @return URL集合
     */
    private Map<String, URL> getUrls() {
        // concurrent initialization is tolerant
        if (urls == null) {
            urls = new ConcurrentHashMap<>();
        }
        return urls;
    }

    /**
     * 返回路径中使用 {@code numbers} 作为结果。
     */
    protected Map<String, Number> getNumbers() {
        // concurrent initialization is tolerant
        if (numbers == null) {
            numbers = new ConcurrentHashMap<>();
        }
        return numbers;
    }

    /**
     * 读取缓存的数值。键数值有值时返回 {@code keyNumber.get(key)}。
     *
     * @param method 方法
     * @param key 键
     * @return 缓存的数值
     */
    private Number getCachedNumber(String method, String key) {
        Map<String, Number> keyNumber = getMethodNumbers().get(method);
        if (keyNumber != null) {
            return keyNumber.get(key);
        }
        return null;
    }

    /**
     * 更新缓存的数值。内部调用 {@link #getMethodNumbers}。
     *
     * @param method 方法
     * @param key 键
     */
    private void updateCachedNumber(String method, String key, Number n) {
        Map<String, Number> keyNumber =
                ConcurrentHashMapUtils.computeIfAbsent(getMethodNumbers(), method, m -> new HashMap<>());
        keyNumber.put(key, n);
    }

    /**
     * 返回路径中使用 {@code methodNumbers} 作为结果。
     */
    protected ConcurrentMap<String, Map<String, Number>> getMethodNumbers() {
        if (methodNumbers == null) { // concurrent initialization is tolerant
            methodNumbers = new ConcurrentHashMap<>();
        }
        return methodNumbers;
    }

    /**
     * 结果取自 {@code getNumbers()}。
     *
     * @param service 服务
     */
    protected Map<String, Number> getServiceNumbers(String service) {
        return getNumbers();
    }

    /**
     * 结果取自 {@code getMethodNumbers()}。
     *
     * @param service 服务
     */
    protected Map<String, Map<String, Number>> getServiceMethodNumbers(String service) {
        return getMethodNumbers();
    }
}
