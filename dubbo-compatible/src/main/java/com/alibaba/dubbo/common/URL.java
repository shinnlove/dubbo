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
package com.alibaba.dubbo.common;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.Map;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.common.URL}。
 */
@Deprecated
public class URL extends org.apache.dubbo.common.URL {

    /**
     * 初始化 {@code URL}。
     */
    protected URL() {
        super();
    }

    /**
     * 使用URL 创建 {@code URL}。
     *
     * @param url 本次操作使用的 URL
     */
    public URL(org.apache.dubbo.common.URL url) {
        super(
                url.getProtocol(),
                url.getUsername(),
                url.getPassword(),
                url.getHost(),
                url.getPort(),
                url.getPath(),
                url.getParameters());
    }

    /**
     * 将 {@code protocol, null, null, host, port, null, (Map<String, String>) null} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URL(String protocol, String host, int port) {
        super(protocol, null, null, host, port, null, (Map<String, String>) null);
    }

    /**
     * 将 {@code protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs)} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URL(String protocol, String host, int port, String[] pairs) {
        super(protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 将 {@code protocol, null, null, host, port, null, parameters} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param parameters 参数集合
     */
    public URL(String protocol, String host, int port, Map<String, String> parameters) {
        super(protocol, null, null, host, port, null, parameters);
    }

    /**
     * 将 {@code protocol, null, null, host, port, path, (Map<String, String>) null} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URL(String protocol, String host, int port, String path) {
        super(protocol, null, null, host, port, path, (Map<String, String>) null);
    }

    /**
     * 将 {@code protocol, null, null, host, port, path, CollectionUtils.toStringMap(pairs)} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URL(String protocol, String host, int port, String path, String... pairs) {
        super(protocol, null, null, host, port, path, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 将 {@code protocol, null, null, host, port, path, parameters} 传给父类构造器。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     * @param parameters 参数集合
     */
    public URL(String protocol, String host, int port, String path, Map<String, String> parameters) {
        super(protocol, null, null, host, port, path, parameters);
    }

    /**
     * 将 {@code protocol, username, password, host, port, path, (Map<String, String>) null} 传给父类构造器。
     */
    public URL(String protocol, String username, String password, String host, int port, String path) {
        super(protocol, username, password, host, port, path, (Map<String, String>) null);
    }

    /**
     * 将 {@code protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs)} 传给父类构造器。
     */
    public URL(String protocol, String username, String password, String host, int port, String path, String... pairs) {
        super(protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 将 {@code protocol, username, password, host, port, path, parameters} 传给父类构造器。
     */
    public URL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters) {
        super(protocol, username, password, host, port, path, parameters);
    }

    /**
     * 相关处理委托给 {@code org.apache.dubbo.common.URL.valueOf}。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    public static URL valueOf(String url) {
        org.apache.dubbo.common.URL result = org.apache.dubbo.common.URL.valueOf(url);
        return new DelegateURL(result);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.URL.encode(value)}。
     *
     * @param value 值
     */
    public static String encode(String value) {
        return org.apache.dubbo.common.URL.encode(value);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.URL.decode(value)}。
     *
     * @param value 值
     */
    public static String decode(String value) {
        return org.apache.dubbo.common.URL.decode(value);
    }

    /**
     * 读取协议。结果取自 {@code super.getProtocol()}。
     *
     * @see org.apache.dubbo.common.URL#getProtocol
     */
    @Override
    public String getProtocol() {
        return super.getProtocol();
    }

    /**
     * 设置协议。相关处理委托给 {@code super.getUsername}。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.common.URL#setProtocol
     */
    @Override
    public URL setProtocol(String protocol) {
        return new URL(
                protocol,
                super.getUsername(),
                super.getPassword(),
                super.getHost(),
                super.getPort(),
                super.getPath(),
                super.getParameters());
    }

    /**
     * 结果取自 {@code super.getUsername()}。
     *
     * @see org.apache.dubbo.common.URL#getUsername
     */
    @Override
    public String getUsername() {
        return super.getUsername();
    }

    /**
     * 相关处理委托给 {@code super.getProtocol}。
     *
     * @see org.apache.dubbo.common.URL#setUsername
     */
    @Override
    public URL setUsername(String username) {
        return new URL(
                super.getProtocol(),
                username,
                super.getPassword(),
                super.getHost(),
                super.getPort(),
                super.getPath(),
                super.getParameters());
    }

    /**
     * 结果取自 {@code super.getPassword()}。
     *
     * @see org.apache.dubbo.common.URL#getPassword
     */
    @Override
    public String getPassword() {
        return super.getPassword();
    }

    /**
     * 相关处理委托给 {@code super.getProtocol}。
     *
     * @see org.apache.dubbo.common.URL#setPassword
     */
    @Override
    public URL setPassword(String password) {
        return new URL(
                super.getProtocol(),
                super.getUsername(),
                password,
                super.getHost(),
                super.getPort(),
                super.getPath(),
                super.getParameters());
    }

    /**
     * 结果取自 {@code super.getUserInformation()}。
     *
     * @see org.apache.dubbo.common.URL#getAuthority
     */
    @Override
    public String getAuthority() {
        // Compatible with old version logic：The previous Authority only contained username and password information.
        return super.getUserInformation();
    }

    /**
     * 读取主机名。结果取自 {@code super.getHost()}。
     *
     * @see org.apache.dubbo.common.URL#getHost
     */
    @Override
    public String getHost() {
        return super.getHost();
    }

    /**
     * 设置主机名。相关处理委托给 {@code super.getProtocol}。
     *
     * @param host 主机名
     * @see org.apache.dubbo.common.URL#setHost
     */
    @Override
    public URL setHost(String host) {
        return new URL(
                super.getProtocol(),
                super.getUsername(),
                super.getPassword(),
                host,
                super.getPort(),
                super.getPath(),
                super.getParameters());
    }

    /**
     * 结果取自 {@code super.getIp()}。
     *
     * @see org.apache.dubbo.common.URL#getIp
     */
    @Override
    public String getIp() {
        return super.getIp();
    }

    /**
     * 读取端口。结果取自 {@code super.getPort()}。
     *
     * @see org.apache.dubbo.common.URL#getPort()
     */
    @Override
    public int getPort() {
        return super.getPort();
    }

    /**
     * 设置端口。相关处理委托给 {@code super.getProtocol}。
     *
     * @param port 端口
     * @see org.apache.dubbo.common.URL#setPort
     */
    @Override
    public URL setPort(int port) {
        return new URL(
                super.getProtocol(),
                super.getUsername(),
                super.getPassword(),
                super.getHost(),
                port,
                super.getPath(),
                super.getParameters());
    }

    /**
     * 读取端口。结果取自 {@code super.getPort()}。
     *
     * @param defaultPort 默认端口
     * @see org.apache.dubbo.common.URL#getPort(int)
     */
    @Override
    public int getPort(int defaultPort) {
        return super.getPort();
    }

    /**
     * 读取地址。结果取自 {@code super.getAddress()}。
     *
     * @see org.apache.dubbo.common.URL#getAddress
     */
    @Override
    public String getAddress() {
        return super.getAddress();
    }

    /**
     * 设置地址。相关处理委托给 {@code super.setAddress}。
     *
     * @param address 地址
     * @see org.apache.dubbo.common.URL#setAddress
     */
    @Override
    public URL setAddress(String address) {
        org.apache.dubbo.common.URL result = super.setAddress(address);
        return new URL(result);
    }

    /**
     * 结果取自 {@code super.getBackupAddress()}。
     *
     * @see org.apache.dubbo.common.URL#getBackupAddress()
     */
    @Override
    public String getBackupAddress() {
        return super.getBackupAddress();
    }

    /**
     * 结果取自 {@code super.getBackupAddress(defaultPort)}。
     *
     * @param defaultPort 默认端口
     * @see org.apache.dubbo.common.URL#getBackupAddress(int)
     */
    @Override
    public String getBackupAddress(int defaultPort) {
        return super.getBackupAddress(defaultPort);
    }

    //    public List<URL> getBackupUrls() {
    //        List<org.apache.dubbo.common.URL> res = super.getBackupUrls();
    //        return res.stream().map(url -> new URL(url)).collect(Collectors.toList());
    //    }

    /**
     * 读取路径。结果取自 {@code super.getPath()}。
     *
     * @see org.apache.dubbo.common.URL#getPath
     */
    @Override
    public String getPath() {
        return super.getPath();
    }

    /**
     * 设置路径。相关处理委托给 {@code super.getProtocol}。
     *
     * @param path 路径
     * @see org.apache.dubbo.common.URL#setPath
     */
    @Override
    public URL setPath(String path) {
        return new URL(
                super.getProtocol(),
                super.getUsername(),
                super.getPassword(),
                super.getHost(),
                super.getPort(),
                path,
                super.getParameters());
    }

    /**
     * 结果取自 {@code super.getAbsolutePath()}。
     *
     * @see org.apache.dubbo.common.URL#getAbsolutePath
     */
    @Override
    public String getAbsolutePath() {
        return super.getAbsolutePath();
    }

    /**
     * 读取参数集合。结果取自 {@code super.getParameters()}。
     *
     * @see org.apache.dubbo.common.URL#getParameters()
     */
    @Override
    public Map<String, String> getParameters() {
        return super.getParameters();
    }

    /**
     * 结果取自 {@code super.getParameterAndDecoded(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getParameterAndDecoded(String)
     */
    @Override
    public String getParameterAndDecoded(String key) {
        return super.getParameterAndDecoded(key);
    }

    /**
     * 结果取自 {@code org.apache.dubbo.common.URL.decode(getParameter(key, defaultValue))}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameterAndDecoded(String,String)
     */
    @Override
    public String getParameterAndDecoded(String key, String defaultValue) {
        return org.apache.dubbo.common.URL.decode(getParameter(key, defaultValue));
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        return super.getParameter(key);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,String)
     */
    @Override
    public String getParameter(String key, String defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,String)
     */
    @Override
    public String[] getParameter(String key, String[] defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取URL参数。相关处理委托给 {@code super.getUrlParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getUrlParameter
     */
    @Override
    public URL getUrlParameter(String key) {
        org.apache.dubbo.common.URL result = super.getUrlParameter(key);
        return new URL(result);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,double)
     */
    @Override
    public double getParameter(String key, double defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,float)
     */
    @Override
    public float getParameter(String key, float defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,long)
     */
    @Override
    public long getParameter(String key, long defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,int)
     */
    @Override
    public int getParameter(String key, int defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,short)
     */
    @Override
    public short getParameter(String key, short defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,byte)
     */
    @Override
    public byte getParameter(String key, byte defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,float)
     */
    @Override
    public float getPositiveParameter(String key, float defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,double)
     */
    @Override
    public double getPositiveParameter(String key, double defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,long)
     */
    @Override
    public long getPositiveParameter(String key, long defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,int)
     */
    @Override
    public int getPositiveParameter(String key, int defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,short)
     */
    @Override
    public short getPositiveParameter(String key, short defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveParameter(String,byte)
     */
    @Override
    public byte getPositiveParameter(String key, byte defaultValue) {
        return super.getPositiveParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,char)
     */
    @Override
    public char getParameter(String key, char defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。判定条件为 {@code super.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,boolean)
     */
    @Override
    public boolean getParameter(String key, boolean defaultValue) {
        return super.getParameter(key, defaultValue);
    }

    /**
     * 检查当前对象是否包含参数。判定条件为 {@code super.hasParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasParameter
     */
    @Override
    public boolean hasParameter(String key) {
        return super.hasParameter(key);
    }

    /**
     * 结果取自 {@code super.getMethodParameterAndDecoded(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameterAndDecoded(String,String)
     */
    @Override
    public String getMethodParameterAndDecoded(String method, String key) {
        return super.getMethodParameterAndDecoded(method, key);
    }

    /**
     * 结果取自 {@code super.getMethodParameterAndDecoded(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameterAndDecoded(String,String,String)
     */
    @Override
    public String getMethodParameterAndDecoded(String method, String key, String defaultValue) {
        return super.getMethodParameterAndDecoded(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String)
     */
    @Override
    public String getMethodParameter(String method, String key) {
        return super.getMethodParameter(method, key);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,String)
     */
    @Override
    public String getMethodParameter(String method, String key, String defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,double)
     */
    @Override
    public double getMethodParameter(String method, String key, double defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,float)
     */
    @Override
    public float getMethodParameter(String method, String key, float defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,long)
     */
    @Override
    public long getMethodParameter(String method, String key, long defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,int)
     */
    @Override
    public int getMethodParameter(String method, String key, int defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,short)
     */
    @Override
    public short getMethodParameter(String method, String key, short defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,byte)
     */
    @Override
    public byte getMethodParameter(String method, String key, byte defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,double)
     */
    @Override
    public double getMethodPositiveParameter(String method, String key, double defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,float)
     */
    @Override
    public float getMethodPositiveParameter(String method, String key, float defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,long)
     */
    @Override
    public long getMethodPositiveParameter(String method, String key, long defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,int)
     */
    @Override
    public int getMethodPositiveParameter(String method, String key, int defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,short)
     */
    @Override
    public short getMethodPositiveParameter(String method, String key, short defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code super.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveParameter(String,String,byte)
     */
    @Override
    public byte getMethodPositiveParameter(String method, String key, byte defaultValue) {
        return super.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,char)
     */
    @Override
    public char getMethodParameter(String method, String key, char defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。判定条件为 {@code super.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodParameter(String,String,boolean)
     */
    @Override
    public boolean getMethodParameter(String method, String key, boolean defaultValue) {
        return super.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 检查当前对象是否包含方法参数。判定条件为 {@code super.hasMethodParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasMethodParameter(String,String)
     */
    @Override
    public boolean hasMethodParameter(String method, String key) {
        return super.hasMethodParameter(method, key);
    }

    /**
     * 判断本地主机名条件是否成立。判定条件为 {@code super.isLocalHost()}。
     *
     * @see org.apache.dubbo.common.URL#isLocalHost
     */
    @Override
    public boolean isLocalHost() {
        return super.isLocalHost();
    }

    /**
     * 检查当前状态。判定条件为 {@code super.isAnyHost()}。
     *
     * @see org.apache.dubbo.common.URL#isAnyHost
     */
    @Override
    public boolean isAnyHost() {
        return super.isAnyHost();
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
    public URL addParameterAndEncoded(String key, String value) {
        if (StringUtils.isEmpty(value)) {
            return this;
        }
        return addParameter(key, encode(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,boolean)
     */
    @Override
    public URL addParameter(String key, boolean value) {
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
    public URL addParameter(String key, char value) {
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
    public URL addParameter(String key, byte value) {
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
    public URL addParameter(String key, short value) {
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
    public URL addParameter(String key, int value) {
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
    public URL addParameter(String key, long value) {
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
    public URL addParameter(String key, float value) {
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
    public URL addParameter(String key, double value) {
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
    public URL addParameter(String key, Enum<?> value) {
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
    public URL addParameter(String key, Number value) {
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
    public URL addParameter(String key, CharSequence value) {
        if (value == null || value.length() == 0) {
            return this;
        }
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。相关处理委托给 {@code super.addParameter}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameter(String,String)
     */
    @Override
    public URL addParameter(String key, String value) {
        org.apache.dubbo.common.URL result = super.addParameter(key, value);
        return new URL(result);
    }

    /**
     * 相关处理委托给 {@code super.addParameterIfAbsent}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL#addParameterIfAbsent
     */
    @Override
    public URL addParameterIfAbsent(String key, String value) {
        org.apache.dubbo.common.URL result = super.addParameterIfAbsent(key, value);
        return new URL(result);
    }

    /**
     * 添加参数集合。相关处理委托给 {@code super.addParameters}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParameters(java.util.Map)
     */
    @Override
    public URL addParameters(Map<String, String> parameters) {
        org.apache.dubbo.common.URL result = super.addParameters(parameters);
        return new URL(result);
    }

    /**
     * 相关处理委托给 {@code super.addParametersIfAbsent}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#addParametersIfAbsent
     */
    @Override
    public URL addParametersIfAbsent(Map<String, String> parameters) {
        org.apache.dubbo.common.URL result = super.addParametersIfAbsent(parameters);
        return new URL(result);
    }

    /**
     * 添加参数集合。相关处理委托给 {@code super.addParameters}。
     *
     * @see org.apache.dubbo.common.URL#addParameters(String[])
     */
    @Override
    public URL addParameters(String... pairs) {
        org.apache.dubbo.common.URL result = super.addParameters(pairs);
        return new URL(result);
    }

    /**
     * 添加参数字符串。相关处理委托给 {@code super.addParameterString}。
     *
     * @param query 查询参数
     * @see org.apache.dubbo.common.URL#addParameterString
     */
    @Override
    public URL addParameterString(String query) {
        org.apache.dubbo.common.URL result = super.addParameterString(query);
        return new URL(result);
    }

    /**
     * 移除参数。相关处理委托给 {@code super.removeParameter}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#removeParameter
     */
    @Override
    public URL removeParameter(String key) {
        org.apache.dubbo.common.URL result = super.removeParameter(key);
        return new URL(result);
    }

    /**
     * 移除参数集合。相关处理委托给 {@code super.removeParameters}。
     *
     * @param keys 键集合
     * @see org.apache.dubbo.common.URL#removeParameters(java.util.Collection)
     */
    @Override
    public URL removeParameters(Collection<String> keys) {
        org.apache.dubbo.common.URL result = super.removeParameters(keys);
        return new URL(result);
    }

    /**
     * 移除参数集合。相关处理委托给 {@code super.removeParameters}。
     *
     * @param keys 键集合
     * @see org.apache.dubbo.common.URL#removeParameters(String[])
     */
    @Override
    public URL removeParameters(String... keys) {
        org.apache.dubbo.common.URL result = super.removeParameters(keys);
        return new URL(result);
    }

    /**
     * 清除参数集合。相关处理委托给 {@code super.clearParameters}。
     *
     * @see org.apache.dubbo.common.URL#clearParameters
     */
    @Override
    public URL clearParameters() {
        org.apache.dubbo.common.URL result = super.clearParameters();
        return new URL(result);
    }

    /**
     * 读取原始内容参数。结果取自 {@code super.getRawParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getRawParameter
     */
    @Override
    public String getRawParameter(String key) {
        return super.getRawParameter(key);
    }

    /**
     * 转换为映射表。结果取自 {@code super.toMap()}。
     *
     * @see org.apache.dubbo.common.URL#toMap
     */
    @Override
    public Map<String, String> toMap() {
        return super.toMap();
    }

    /**
     * 转换为字符串。结果取自 {@code super.toString()}。
     *
     * @see org.apache.dubbo.common.URL#toString()
     */
    @Override
    public String toString() {
        return super.toString();
    }

    /**
     * 转换为字符串。结果取自 {@code super.toString(parameters)}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#toString(String[])
     */
    @Override
    public String toString(String... parameters) {
        return super.toString(parameters);
    }

    /**
     * 结果取自 {@code super.toIdentityString()}。
     *
     * @see org.apache.dubbo.common.URL#toIdentityString()
     */
    @Override
    public String toIdentityString() {
        return super.toIdentityString();
    }

    /**
     * 结果取自 {@code super.toIdentityString(parameters)}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#toIdentityString(String[])
     */
    @Override
    public String toIdentityString(String... parameters) {
        return super.toIdentityString(parameters);
    }

    /**
     * 转换为完整字符串。结果取自 {@code super.toFullString()}。
     *
     * @see org.apache.dubbo.common.URL#toFullString()
     */
    @Override
    public String toFullString() {
        return super.toFullString();
    }

    /**
     * 转换为完整字符串。结果取自 {@code super.toFullString(parameters)}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#toFullString(String[])
     */
    @Override
    public String toFullString(String... parameters) {
        return super.toFullString(parameters);
    }

    /**
     * 转换为参数字符串。结果取自 {@code super.toParameterString()}。
     *
     * @see org.apache.dubbo.common.URL#toParameterString()
     */
    @Override
    public String toParameterString() {
        return super.toParameterString();
    }

    /**
     * 转换为参数字符串。结果取自 {@code super.toParameterString(parameters)}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.common.URL#toParameterString(String[])
     */
    @Override
    public String toParameterString(String... parameters) {
        return super.toParameterString(parameters);
    }

    /**
     * 结果取自 {@code super.toJavaURL()}。
     *
     * @see org.apache.dubbo.common.URL#toJavaURL
     */
    @Override
    public java.net.URL toJavaURL() {
        return super.toJavaURL();
    }

    /**
     * 结果取自 {@code super.toInetSocketAddress()}。
     *
     * @see org.apache.dubbo.common.URL#toInetSocketAddress
     */
    @Override
    public InetSocketAddress toInetSocketAddress() {
        return super.toInetSocketAddress();
    }

    /**
     * 读取服务键。结果取自 {@code super.getServiceKey()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceKey
     */
    @Override
    public String getServiceKey() {
        return super.getServiceKey();
    }

    /**
     * 结果取自 {@code super.toServiceStringWithoutResolving()}。
     *
     * @see org.apache.dubbo.common.URL#toServiceStringWithoutResolving
     */
    @Override
    public String toServiceStringWithoutResolving() {
        return super.toServiceStringWithoutResolving();
    }

    /**
     * 转换为服务字符串。结果取自 {@code super.toServiceString()}。
     *
     * @see org.apache.dubbo.common.URL#toServiceString()
     */
    @Override
    public String toServiceString() {
        return super.toServiceString();
    }

    /**
     * 读取服务接口。结果取自 {@code super.getServiceInterface()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceInterface
     */
    @Override
    public String getServiceInterface() {
        return super.getServiceInterface();
    }

    /**
     * 设置服务接口。相关处理委托给 {@code super.setServiceInterface}。
     *
     * @param service 服务
     * @see org.apache.dubbo.common.URL#setServiceInterface
     */
    @Override
    public URL setServiceInterface(String service) {
        org.apache.dubbo.common.URL result = super.setServiceInterface(service);
        return new URL(result);
    }

    /**
     * 读取原始URL。相关处理委托给 {@code super.getProtocol}。
     *
     * @return 原始URL
     */
    public org.apache.dubbo.common.URL getOriginalURL() {
        return new org.apache.dubbo.common.URL(
                super.getProtocol(),
                super.getUsername(),
                super.getPassword(),
                super.getHost(),
                super.getPort(),
                super.getPath(),
                super.getParameters());
    }
}
