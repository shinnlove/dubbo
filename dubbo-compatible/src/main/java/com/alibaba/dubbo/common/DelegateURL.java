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

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.url.component.URLAddress;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Dubbo 公共组件中的 {@code DelegateURL}。
 * 承接 {@link com.alibaba.dubbo.common.URL} 的约定。主要处理入口为 {@code buildKey}。
 */
@Deprecated
public class DelegateURL extends com.alibaba.dubbo.common.URL {
    /** 保存 {@link #getOriginalURL} 返回的值。 */
    protected final org.apache.dubbo.common.URL apacheUrl;

    /**
     * 构造时保存{@code apacheUrl}。
     */
    public DelegateURL(org.apache.dubbo.common.URL apacheUrl) {
        this.apacheUrl = apacheUrl;
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @param url 本次操作使用的 URL
     */
    public static com.alibaba.dubbo.common.URL valueOf(String url) {
        return new DelegateURL(org.apache.dubbo.common.URL.valueOf(url));
    }

    /**
     * 读取协议。结果取自 {@code apacheUrl.getProtocol()}。
     *
     * @see com.alibaba.dubbo.common.URL#getProtocol
     */
    @Override
    public String getProtocol() {
        return apacheUrl.getProtocol();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置协议。
     *
     * @param protocol 协议
     * @see com.alibaba.dubbo.common.URL#setProtocol
     */
    @Override
    public com.alibaba.dubbo.common.URL setProtocol(String protocol) {
        return new DelegateURL(apacheUrl.setProtocol(protocol));
    }

    /**
     * 结果取自 {@code apacheUrl.getUsername()}。
     *
     * @see com.alibaba.dubbo.common.URL#getUsername
     */
    @Override
    public String getUsername() {
        return apacheUrl.getUsername();
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @see com.alibaba.dubbo.common.URL#setUsername
     */
    @Override
    public com.alibaba.dubbo.common.URL setUsername(String username) {
        return new DelegateURL(apacheUrl.setUsername(username));
    }

    /**
     * 结果取自 {@code apacheUrl.getPassword()}。
     *
     * @see com.alibaba.dubbo.common.URL#getPassword
     */
    @Override
    public String getPassword() {
        return apacheUrl.getPassword();
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @see com.alibaba.dubbo.common.URL#setPassword
     */
    @Override
    public com.alibaba.dubbo.common.URL setPassword(String password) {
        return new DelegateURL(apacheUrl.setPassword(password));
    }

    /**
     * 结果取自 {@code apacheUrl.getAuthority()}。
     *
     * @see com.alibaba.dubbo.common.URL#getAuthority
     */
    @Override
    public String getAuthority() {
        return apacheUrl.getAuthority();
    }

    /**
     * 读取主机名。结果取自 {@code apacheUrl.getHost()}。
     *
     * @see com.alibaba.dubbo.common.URL#getHost
     */
    @Override
    public String getHost() {
        return apacheUrl.getHost();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置主机名。
     *
     * @param host 主机名
     * @see com.alibaba.dubbo.common.URL#setHost
     */
    @Override
    public com.alibaba.dubbo.common.URL setHost(String host) {
        return new DelegateURL(apacheUrl.setHost(host));
    }

    /**
     * 结果取自 {@code apacheUrl.getIp()}。
     *
     * @see com.alibaba.dubbo.common.URL#getIp
     */
    @Override
    public String getIp() {
        return apacheUrl.getIp();
    }

    /**
     * 读取端口。结果取自 {@code apacheUrl.getPort()}。
     *
     * @see com.alibaba.dubbo.common.URL#getPort()
     */
    @Override
    public int getPort() {
        return apacheUrl.getPort();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置端口。
     *
     * @param port 端口
     * @see com.alibaba.dubbo.common.URL#setPort
     */
    @Override
    public com.alibaba.dubbo.common.URL setPort(int port) {
        return new DelegateURL(apacheUrl.setPort(port));
    }

    /**
     * 读取端口。结果取自 {@code apacheUrl.getPort(defaultPort)}。
     *
     * @param defaultPort 默认端口
     * @see com.alibaba.dubbo.common.URL#getPort(int)
     */
    @Override
    public int getPort(int defaultPort) {
        return apacheUrl.getPort(defaultPort);
    }

    /**
     * 读取地址。结果取自 {@code apacheUrl.getAddress()}。
     *
     * @see com.alibaba.dubbo.common.URL#getAddress
     */
    @Override
    public String getAddress() {
        return apacheUrl.getAddress();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置地址。
     *
     * @param address 地址
     * @see com.alibaba.dubbo.common.URL#setAddress
     */
    @Override
    public com.alibaba.dubbo.common.URL setAddress(String address) {
        return new DelegateURL(apacheUrl.setAddress(address));
    }

    /**
     * 结果取自 {@code apacheUrl.getBackupAddress()}。
     *
     * @see com.alibaba.dubbo.common.URL#getBackupAddress()
     */
    @Override
    public String getBackupAddress() {
        return apacheUrl.getBackupAddress();
    }

    /**
     * 结果取自 {@code apacheUrl.getBackupAddress(defaultPort)}。
     *
     * @param defaultPort 默认端口
     * @see com.alibaba.dubbo.common.URL#getBackupAddress(int)
     */
    @Override
    public String getBackupAddress(int defaultPort) {
        return apacheUrl.getBackupAddress(defaultPort);
    }

    /**
     * 读取路径。结果取自 {@code apacheUrl.getPath()}。
     *
     * @see com.alibaba.dubbo.common.URL#getPath
     */
    @Override
    public String getPath() {
        return apacheUrl.getPath();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置路径。
     *
     * @param path 路径
     * @see com.alibaba.dubbo.common.URL#setPath
     */
    @Override
    public com.alibaba.dubbo.common.URL setPath(String path) {
        return new DelegateURL(apacheUrl.setPath(path));
    }

    /**
     * 结果取自 {@code apacheUrl.getAbsolutePath()}。
     *
     * @see com.alibaba.dubbo.common.URL#getAbsolutePath
     */
    @Override
    public String getAbsolutePath() {
        return apacheUrl.getAbsolutePath();
    }

    /**
     * 读取参数集合。结果取自 {@code apacheUrl.getParameters()}。
     *
     * @see com.alibaba.dubbo.common.URL#getParameters
     */
    @Override
    public Map<String, String> getParameters() {
        return apacheUrl.getParameters();
    }

    /**
     * 结果取自 {@code apacheUrl.getParameterAndDecoded(key)}。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getParameterAndDecoded(String)
     */
    @Override
    public String getParameterAndDecoded(String key) {
        return apacheUrl.getParameterAndDecoded(key);
    }

    /**
     * 结果取自 {@code apacheUrl.getParameterAndDecoded(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameterAndDecoded(String,String)
     */
    @Override
    public String getParameterAndDecoded(String key, String defaultValue) {
        return apacheUrl.getParameterAndDecoded(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key)}。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getParameter(String)
     */
    @Override
    public String getParameter(String key) {
        return apacheUrl.getParameter(key);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,String)
     */
    @Override
    public String getParameter(String key, String defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,String)
     */
    @Override
    public String[] getParameter(String key, String[] defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 新建并返回 {@code DelegateURL}。读取URL参数。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getUrlParameter
     */
    @Override
    public com.alibaba.dubbo.common.URL getUrlParameter(String key) {
        return new DelegateURL(apacheUrl.getUrlParameter(key));
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,double)
     */
    @Override
    public double getParameter(String key, double defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,float)
     */
    @Override
    public float getParameter(String key, float defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,long)
     */
    @Override
    public long getParameter(String key, long defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,int)
     */
    @Override
    public int getParameter(String key, int defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,short)
     */
    @Override
    public short getParameter(String key, short defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,byte)
     */
    @Override
    public byte getParameter(String key, byte defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,float)
     */
    @Override
    public float getPositiveParameter(String key, float defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,double)
     */
    @Override
    public double getPositiveParameter(String key, double defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,long)
     */
    @Override
    public long getPositiveParameter(String key, long defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,int)
     */
    @Override
    public int getPositiveParameter(String key, int defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,short)
     */
    @Override
    public short getPositiveParameter(String key, short defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getPositiveParameter(String,byte)
     */
    @Override
    public byte getPositiveParameter(String key, byte defaultValue) {
        return apacheUrl.getPositiveParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,char)
     */
    @Override
    public char getParameter(String key, char defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。判定条件为 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getParameter(String,boolean)
     */
    @Override
    public boolean getParameter(String key, boolean defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 检查当前对象是否包含参数。判定条件为 {@code apacheUrl.hasParameter(key)}。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#hasParameter
     */
    @Override
    public boolean hasParameter(String key) {
        return apacheUrl.hasParameter(key);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodParameterAndDecoded(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getMethodParameterAndDecoded(String,String)
     */
    @Override
    public String getMethodParameterAndDecoded(String method, String key) {
        return apacheUrl.getMethodParameterAndDecoded(method, key);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodParameterAndDecoded(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameterAndDecoded(String,String,String)
     */
    @Override
    public String getMethodParameterAndDecoded(String method, String key, String defaultValue) {
        return apacheUrl.getMethodParameterAndDecoded(method, key, defaultValue);
    }

    /**
     * 读取方法参数。结果取自 {@code apacheUrl.getMethodParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String)
     */
    @Override
    public String getMethodParameter(String method, String key) {
        return apacheUrl.getMethodParameter(method, key);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,String)
     */
    @Override
    public String getMethodParameter(String method, String key, String defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,double)
     */
    @Override
    public double getMethodParameter(String method, String key, double defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,float)
     */
    @Override
    public float getMethodParameter(String method, String key, float defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,long)
     */
    @Override
    public long getMethodParameter(String method, String key, long defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,int)
     */
    @Override
    public int getMethodParameter(String method, String key, int defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,short)
     */
    @Override
    public short getMethodParameter(String method, String key, short defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,byte)
     */
    @Override
    public byte getMethodParameter(String method, String key, byte defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,double)
     */
    @Override
    public double getMethodPositiveParameter(String method, String key, double defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,float)
     */
    @Override
    public float getMethodPositiveParameter(String method, String key, float defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,long)
     */
    @Override
    public long getMethodPositiveParameter(String method, String key, long defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,int)
     */
    @Override
    public int getMethodPositiveParameter(String method, String key, int defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,short)
     */
    @Override
    public short getMethodPositiveParameter(String method, String key, short defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodPositiveParameter(String,String,byte)
     */
    @Override
    public byte getMethodPositiveParameter(String method, String key, byte defaultValue) {
        return apacheUrl.getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 结果取自 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,char)
     */
    @Override
    public char getMethodParameter(String method, String key, char defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 读取方法参数。
     * 判定条件为 {@code apacheUrl.getMethodParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see com.alibaba.dubbo.common.URL#getMethodParameter(String,String,boolean)
     */
    @Override
    public boolean getMethodParameter(String method, String key, boolean defaultValue) {
        return apacheUrl.getMethodParameter(method, key, defaultValue);
    }

    /**
     * 检查当前对象是否包含方法参数。判定条件为 {@code apacheUrl.hasMethodParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#hasMethodParameter
     */
    @Override
    public boolean hasMethodParameter(String method, String key) {
        return apacheUrl.hasMethodParameter(method, key);
    }

    /**
     * 判断本地主机名条件是否成立。判定条件为 {@code apacheUrl.isLocalHost()}。
     *
     * @see com.alibaba.dubbo.common.URL#isLocalHost
     */
    @Override
    public boolean isLocalHost() {
        return apacheUrl.isLocalHost();
    }

    /**
     * 检查当前状态。判定条件为 {@code apacheUrl.isAnyHost()}。
     *
     * @see com.alibaba.dubbo.common.URL#isAnyHost
     */
    @Override
    public boolean isAnyHost() {
        return apacheUrl.isAnyHost();
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameterAndEncoded
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameterAndEncoded(String key, String value) {
        return new DelegateURL(apacheUrl.addParameterAndEncoded(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,boolean)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, boolean value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,char)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, char value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,byte)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, byte value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,short)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, short value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,int)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, int value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,long)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, long value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,float)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, float value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,double)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, double value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, Enum<?> value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, Number value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, CharSequence value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameter(String,String)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameter(String key, String value) {
        return new DelegateURL(apacheUrl.addParameter(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @param key 键
     * @param value 值
     * @see com.alibaba.dubbo.common.URL#addParameterIfAbsent
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameterIfAbsent(String key, String value) {
        return new DelegateURL(apacheUrl.addParameterIfAbsent(key, value));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数集合。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#addParameters(java.util.Map)
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameters(Map<String, String> parameters) {
        return new DelegateURL(apacheUrl.addParameters(parameters));
    }

    /**
     * 新建并返回 {@code DelegateURL}。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#addParametersIfAbsent
     */
    @Override
    public com.alibaba.dubbo.common.URL addParametersIfAbsent(Map<String, String> parameters) {
        return new DelegateURL(apacheUrl.addParametersIfAbsent(parameters));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数集合。
     *
     * @see com.alibaba.dubbo.common.URL#addParameters(String[])
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameters(String... pairs) {
        return new DelegateURL(apacheUrl.addParameters(pairs));
    }

    /**
     * 新建并返回 {@code DelegateURL}。添加参数字符串。
     *
     * @param query 查询参数
     * @see com.alibaba.dubbo.common.URL#addParameterString
     */
    @Override
    public com.alibaba.dubbo.common.URL addParameterString(String query) {
        return new DelegateURL(apacheUrl.addParameterString(query));
    }

    /**
     * 新建并返回 {@code DelegateURL}。移除参数。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#removeParameter
     */
    @Override
    public com.alibaba.dubbo.common.URL removeParameter(String key) {
        return new DelegateURL(apacheUrl.removeParameter(key));
    }

    /**
     * 新建并返回 {@code DelegateURL}。移除参数集合。
     *
     * @param keys 键集合
     * @see com.alibaba.dubbo.common.URL#removeParameters(java.util.Collection)
     */
    @Override
    public com.alibaba.dubbo.common.URL removeParameters(Collection<String> keys) {
        return new DelegateURL(apacheUrl.removeParameters(keys));
    }

    /**
     * 新建并返回 {@code DelegateURL}。移除参数集合。
     *
     * @param keys 键集合
     * @see com.alibaba.dubbo.common.URL#removeParameters(String[])
     */
    @Override
    public com.alibaba.dubbo.common.URL removeParameters(String... keys) {
        return new DelegateURL(apacheUrl.removeParameters(keys));
    }

    /**
     * 新建并返回 {@code DelegateURL}。清除参数集合。
     *
     * @see com.alibaba.dubbo.common.URL#clearParameters
     */
    @Override
    public com.alibaba.dubbo.common.URL clearParameters() {
        return new DelegateURL(apacheUrl.clearParameters());
    }

    /**
     * 读取原始内容参数。结果取自 {@code apacheUrl.getRawParameter(key)}。
     *
     * @param key 键
     * @see com.alibaba.dubbo.common.URL#getRawParameter
     */
    @Override
    public String getRawParameter(String key) {
        return apacheUrl.getRawParameter(key);
    }

    /**
     * 转换为映射表。结果取自 {@code apacheUrl.toMap()}。
     *
     * @see com.alibaba.dubbo.common.URL#toMap
     */
    @Override
    public Map<String, String> toMap() {
        return apacheUrl.toMap();
    }

    /**
     * 转换为字符串。结果取自 {@code apacheUrl.toString()}。
     *
     * @see com.alibaba.dubbo.common.URL#toString()
     */
    @Override
    public String toString() {
        return apacheUrl.toString();
    }

    /**
     * 转换为字符串。结果取自 {@code apacheUrl.toString(parameters)}。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#toString(String[])
     */
    @Override
    public String toString(String... parameters) {
        return apacheUrl.toString(parameters);
    }

    /**
     * 结果取自 {@code apacheUrl.toIdentityString()}。
     *
     * @see com.alibaba.dubbo.common.URL#toIdentityString()
     */
    @Override
    public String toIdentityString() {
        return apacheUrl.toIdentityString();
    }

    /**
     * 结果取自 {@code apacheUrl.toIdentityString(parameters)}。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#toIdentityString(String[])
     */
    @Override
    public String toIdentityString(String... parameters) {
        return apacheUrl.toIdentityString(parameters);
    }

    /**
     * 转换为完整字符串。结果取自 {@code apacheUrl.toFullString()}。
     *
     * @see com.alibaba.dubbo.common.URL#toFullString()
     */
    @Override
    public String toFullString() {
        return apacheUrl.toFullString();
    }

    /**
     * 转换为完整字符串。结果取自 {@code apacheUrl.toFullString(parameters)}。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#toFullString(String[])
     */
    @Override
    public String toFullString(String... parameters) {
        return apacheUrl.toFullString(parameters);
    }

    /**
     * 转换为参数字符串。结果取自 {@code apacheUrl.toParameterString()}。
     *
     * @see com.alibaba.dubbo.common.URL#toParameterString()
     */
    @Override
    public String toParameterString() {
        return apacheUrl.toParameterString();
    }

    /**
     * 转换为参数字符串。结果取自 {@code apacheUrl.toParameterString(parameters)}。
     *
     * @param parameters 参数集合
     * @see com.alibaba.dubbo.common.URL#toParameterString(String[])
     */
    @Override
    public String toParameterString(String... parameters) {
        return apacheUrl.toParameterString(parameters);
    }

    /**
     * 结果取自 {@code apacheUrl.toJavaURL()}。
     *
     * @see com.alibaba.dubbo.common.URL#toJavaURL
     */
    @Override
    public java.net.URL toJavaURL() {
        return apacheUrl.toJavaURL();
    }

    /**
     * 结果取自 {@code apacheUrl.toInetSocketAddress()}。
     *
     * @see com.alibaba.dubbo.common.URL#toInetSocketAddress
     */
    @Override
    public InetSocketAddress toInetSocketAddress() {
        return apacheUrl.toInetSocketAddress();
    }

    /**
     * 读取服务键。结果取自 {@code apacheUrl.getServiceKey()}。
     *
     * @see com.alibaba.dubbo.common.URL#getServiceKey
     */
    @Override
    public String getServiceKey() {
        return apacheUrl.getServiceKey();
    }

    /**
     * 结果取自 {@code apacheUrl.toServiceStringWithoutResolving()}。
     *
     * @see com.alibaba.dubbo.common.URL#toServiceStringWithoutResolving
     */
    @Override
    public String toServiceStringWithoutResolving() {
        return apacheUrl.toServiceStringWithoutResolving();
    }

    /**
     * 转换为服务字符串。结果取自 {@code apacheUrl.toServiceString()}。
     *
     * @see com.alibaba.dubbo.common.URL#toServiceString
     */
    @Override
    public String toServiceString() {
        return apacheUrl.toServiceString();
    }

    /**
     * 读取服务接口。结果取自 {@code apacheUrl.getServiceInterface()}。
     *
     * @see com.alibaba.dubbo.common.URL#getServiceInterface
     */
    @Override
    public String getServiceInterface() {
        return apacheUrl.getServiceInterface();
    }

    /**
     * 新建并返回 {@code DelegateURL}。设置服务接口。
     *
     * @param service 服务
     * @see com.alibaba.dubbo.common.URL#setServiceInterface
     */
    @Override
    public com.alibaba.dubbo.common.URL setServiceInterface(String service) {
        return new DelegateURL(apacheUrl.setServiceInterface(service));
    }

    /**
     * 返回字段 {@code apacheUrl}。
     *
     * @see com.alibaba.dubbo.common.URL#getOriginalURL
     */
    @Override
    public org.apache.dubbo.common.URL getOriginalURL() {
        return apacheUrl;
    }

    /**
     * 读取URL地址。结果取自 {@code apacheUrl.getUrlAddress()}。
     *
     * @see org.apache.dubbo.common.URL#getUrlAddress
     */
    @Override
    public URLAddress getUrlAddress() {
        return apacheUrl.getUrlAddress();
    }

    /**
     * 读取URL参数。结果取自 {@code apacheUrl.getUrlParam()}。
     *
     * @see org.apache.dubbo.common.URL#getUrlParam
     */
    @Override
    public URLParam getUrlParam() {
        return apacheUrl.getUrlParam();
    }

    /**
     * 结果取自 {@code apacheUrl.getUserInformation()}。
     *
     * @see org.apache.dubbo.common.URL#getUserInformation
     */
    @Override
    public String getUserInformation() {
        return apacheUrl.getUserInformation();
    }

    /**
     * 结果取自 {@code apacheUrl.getBackupUrls()}。
     *
     * @see org.apache.dubbo.common.URL#getBackupUrls
     */
    @Override
    public List<org.apache.dubbo.common.URL> getBackupUrls() {
        return apacheUrl.getBackupUrls();
    }

    /**
     * 读取原始参数集合。结果取自 {@code apacheUrl.getOriginalParameters()}。
     *
     * @see org.apache.dubbo.common.URL#getOriginalParameters
     */
    @Override
    public Map<String, String> getOriginalParameters() {
        return apacheUrl.getOriginalParameters();
    }

    /**
     * 结果取自 {@code apacheUrl.getAllParameters()}。
     *
     * @see org.apache.dubbo.common.URL#getAllParameters
     */
    @Override
    public Map<String, String> getAllParameters() {
        return apacheUrl.getAllParameters();
    }

    /**
     * 读取参数集合。结果取自 {@code apacheUrl.getParameters(nameToSelect)}。
     *
     * @see org.apache.dubbo.common.URL#getParameters(java.util.function.Predicate)
     */
    @Override
    public Map<String, String> getParameters(Predicate<String> nameToSelect) {
        return apacheUrl.getParameters(nameToSelect);
    }

    /**
     * 读取原始参数。结果取自 {@code apacheUrl.getOriginalParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getOriginalParameter
     */
    @Override
    public String getOriginalParameter(String key) {
        return apacheUrl.getOriginalParameter(key);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getParameter(String,java.util.List)
     */
    @Override
    public List<String> getParameter(String key, List<String> defaultValue) {
        return apacheUrl.getParameter(key, defaultValue);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, valueType)}。
     *
     * @param key 键
     * @param valueType 值类型
     * @see org.apache.dubbo.common.URL#getParameter(String,Class)
     */
    @Override
    public <T> T getParameter(String key, Class<T> valueType) {
        return apacheUrl.getParameter(key, valueType);
    }

    /**
     * 读取参数。结果取自 {@code apacheUrl.getParameter(key, valueType, defaultValue)}。
     *
     * @param key 键
     * @param valueType 值类型
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL
     */
    @Override
    public <T> T getParameter(String key, Class<T> valueType, T defaultValue) {
        return apacheUrl.getParameter(key, valueType, defaultValue);
    }

    /**
     * 设置当前作用域模型。结果取自 {@code apacheUrl.setScopeModel(scopeModel)}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.URL#setScopeModel
     */
    @Override
    public org.apache.dubbo.common.URL setScopeModel(ScopeModel scopeModel) {
        return apacheUrl.setScopeModel(scopeModel);
    }

    /**
     * 读取当前作用域模型。结果取自 {@code apacheUrl.getScopeModel()}。
     *
     * @see org.apache.dubbo.common.URL#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return apacheUrl.getScopeModel();
    }

    /**
     * 结果取自 {@code apacheUrl.getOrDefaultFrameworkModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultFrameworkModel
     */
    @Override
    public FrameworkModel getOrDefaultFrameworkModel() {
        return apacheUrl.getOrDefaultFrameworkModel();
    }

    /**
     * 结果取自 {@code apacheUrl.getOrDefaultApplicationModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultApplicationModel
     */
    @Override
    public ApplicationModel getOrDefaultApplicationModel() {
        return apacheUrl.getOrDefaultApplicationModel();
    }

    /**
     * 读取应用作用域模型。结果取自 {@code apacheUrl.getApplicationModel()}。
     *
     * @see org.apache.dubbo.common.URL#getApplicationModel
     */
    @Override
    public ApplicationModel getApplicationModel() {
        return apacheUrl.getApplicationModel();
    }

    /**
     * 结果取自 {@code apacheUrl.getOrDefaultModuleModel()}。
     *
     * @see org.apache.dubbo.common.URL#getOrDefaultModuleModel
     */
    @Override
    public ModuleModel getOrDefaultModuleModel() {
        return apacheUrl.getOrDefaultModuleModel();
    }

    /**
     * 设置服务模型。结果取自 {@code apacheUrl.setServiceModel(serviceModel)}。
     *
     * @param serviceModel 服务模型
     * @see org.apache.dubbo.common.URL#setServiceModel
     */
    @Override
    public org.apache.dubbo.common.URL setServiceModel(ServiceModel serviceModel) {
        return apacheUrl.setServiceModel(serviceModel);
    }

    /**
     * 读取服务模型。结果取自 {@code apacheUrl.getServiceModel()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceModel
     */
    @Override
    public ServiceModel getServiceModel() {
        return apacheUrl.getServiceModel();
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodParameterStrict(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodParameterStrict
     */
    @Override
    public String getMethodParameterStrict(String method, String key) {
        return apacheUrl.getMethodParameterStrict(method, key);
    }

    /**
     * 结果取自 {@code apacheUrl.getAnyMethodParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getAnyMethodParameter
     */
    @Override
    public String getAnyMethodParameter(String key) {
        return apacheUrl.getAnyMethodParameter(key);
    }

    /**
     * 检查当前对象是否包含方法参数。判定条件为 {@code apacheUrl.hasMethodParameter(method)}。
     *
     * @param method 方法
     * @see org.apache.dubbo.common.URL#hasMethodParameter(String)
     */
    @Override
    public boolean hasMethodParameter(String method) {
        return apacheUrl.hasMethodParameter(method);
    }

    /**
     * 转换为原始映射表。结果取自 {@code apacheUrl.toOriginalMap()}。
     *
     * @see org.apache.dubbo.common.URL#toOriginalMap
     */
    @Override
    public Map<String, String> toOriginalMap() {
        return apacheUrl.toOriginalMap();
    }

    /**
     * 结果取自 {@code apacheUrl.getColonSeparatedKey()}。
     *
     * @see org.apache.dubbo.common.URL#getColonSeparatedKey
     */
    @Override
    public String getColonSeparatedKey() {
        return apacheUrl.getColonSeparatedKey();
    }

    /**
     * 结果取自 {@code apacheUrl.getDisplayServiceKey()}。
     *
     * @see org.apache.dubbo.common.URL#getDisplayServiceKey
     */
    @Override
    public String getDisplayServiceKey() {
        return apacheUrl.getDisplayServiceKey();
    }

    /**
     * 读取路径键。结果取自 {@code apacheUrl.getPathKey()}。
     *
     * @see org.apache.dubbo.common.URL#getPathKey
     */
    @Override
    public String getPathKey() {
        return apacheUrl.getPathKey();
    }

    /**
     * 构造键。
     * 结果取自 {@code org.apache.dubbo.common.URL.buildKey(path, group, version)}。
     *
     * @param path 路径
     * @param group 分组
     * @param version 版本
     */
    public static String buildKey(String path, String group, String version) {
        return org.apache.dubbo.common.URL.buildKey(path, group, version);
    }

    /**
     * 读取带协议的服务键。结果取自 {@code apacheUrl.getProtocolServiceKey()}。
     *
     * @see org.apache.dubbo.common.URL#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        return apacheUrl.getProtocolServiceKey();
    }

    /**
     * 读取服务名。结果取自 {@code apacheUrl.getServiceName()}。
     *
     * @see org.apache.dubbo.common.URL#getServiceName
     */
    @Override
    @Deprecated
    public String getServiceName() {
        return apacheUrl.getServiceName();
    }

    /**
     * 读取整数参数。结果取自 {@code apacheUrl.getIntParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getIntParameter(String)
     */
    @Override
    @Deprecated
    public int getIntParameter(String key) {
        return apacheUrl.getIntParameter(key);
    }

    /**
     * 读取整数参数。结果取自 {@code apacheUrl.getIntParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getIntParameter(String,int)
     */
    @Override
    @Deprecated
    public int getIntParameter(String key, int defaultValue) {
        return apacheUrl.getIntParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveIntParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveIntParameter
     */
    @Override
    @Deprecated
    public int getPositiveIntParameter(String key, int defaultValue) {
        return apacheUrl.getPositiveIntParameter(key, defaultValue);
    }

    /**
     * 读取布尔值参数。判定条件为 {@code apacheUrl.getBooleanParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getBooleanParameter(String)
     */
    @Override
    @Deprecated
    public boolean getBooleanParameter(String key) {
        return apacheUrl.getBooleanParameter(key);
    }

    /**
     * 读取布尔值参数。判定条件为 {@code apacheUrl.getBooleanParameter(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getBooleanParameter(String,boolean)
     */
    @Override
    @Deprecated
    public boolean getBooleanParameter(String key, boolean defaultValue) {
        return apacheUrl.getBooleanParameter(key, defaultValue);
    }

    /**
     * 读取方法整数参数。结果取自 {@code apacheUrl.getMethodIntParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodIntParameter(String,String)
     */
    @Override
    @Deprecated
    public int getMethodIntParameter(String method, String key) {
        return apacheUrl.getMethodIntParameter(method, key);
    }

    /**
     * 读取方法整数参数。
     * 结果取自 {@code apacheUrl.getMethodIntParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodIntParameter(String,String,int)
     */
    @Override
    @Deprecated
    public int getMethodIntParameter(String method, String key, int defaultValue) {
        return apacheUrl.getMethodIntParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getMethodPositiveIntParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodPositiveIntParameter
     */
    @Override
    @Deprecated
    public int getMethodPositiveIntParameter(String method, String key, int defaultValue) {
        return apacheUrl.getMethodPositiveIntParameter(method, key, defaultValue);
    }

    /**
     * 读取方法布尔值参数。判定条件为 {@code apacheUrl.getMethodBooleanParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getMethodBooleanParameter(String,String)
     */
    @Override
    @Deprecated
    public boolean getMethodBooleanParameter(String method, String key) {
        return apacheUrl.getMethodBooleanParameter(method, key);
    }

    /**
     * 读取方法布尔值参数。
     * 判定条件为 {@code apacheUrl.getMethodBooleanParameter(method, key, defaultValue)}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getMethodBooleanParameter(String,String,boolean)
     */
    @Override
    @Deprecated
    public boolean getMethodBooleanParameter(String method, String key, boolean defaultValue) {
        return apacheUrl.getMethodBooleanParameter(method, key, defaultValue);
    }

    /**
     * 转换为配置。结果取自 {@code apacheUrl.toConfiguration()}。
     *
     * @see org.apache.dubbo.common.URL#toConfiguration
     */
    @Override
    public Configuration toConfiguration() {
        return apacheUrl.toConfiguration();
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code apacheUrl.hashCode()}。
     *
     * @see org.apache.dubbo.common.URL#hashCode
     */
    @Override
    public int hashCode() {
        return apacheUrl.hashCode();
    }

    /**
     * 按本类型的相等规则比较两个对象。判定条件为 {@code apacheUrl.equals(obj)}。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.URL#equals
     */
    @Override
    public boolean equals(Object obj) {
        return apacheUrl.equals(obj);
    }

    /**
     * 写入方法参数。
     * 具体调用 {@code org.apache.dubbo.common.URL.putMethodParameter(method, key, value, methodParameters)}。
     *
     * @param method 方法
     * @param key 键
     * @param value 值
     * @param methodParameters 方法参数集合
     */
    public static void putMethodParameter(
            String method, String key, String value, Map<String, Map<String, String>> methodParameters) {
        org.apache.dubbo.common.URL.putMethodParameter(method, key, value, methodParameters);
    }

    /**
     * 读取应用。结果取自 {@code apacheUrl.getApplication(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getApplication(String)
     */
    @Override
    public String getApplication(String defaultValue) {
        return apacheUrl.getApplication(defaultValue);
    }

    /**
     * 读取应用。结果取自 {@code apacheUrl.getApplication()}。
     *
     * @see org.apache.dubbo.common.URL#getApplication()
     */
    @Override
    public String getApplication() {
        return apacheUrl.getApplication();
    }

    /**
     * 读取远端应用。结果取自 {@code apacheUrl.getRemoteApplication()}。
     *
     * @see org.apache.dubbo.common.URL#getRemoteApplication
     */
    @Override
    public String getRemoteApplication() {
        return apacheUrl.getRemoteApplication();
    }

    /**
     * 读取分组。结果取自 {@code apacheUrl.getGroup()}。
     *
     * @see org.apache.dubbo.common.URL#getGroup()
     */
    @Override
    public String getGroup() {
        return apacheUrl.getGroup();
    }

    /**
     * 读取分组。结果取自 {@code apacheUrl.getGroup(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getGroup(String)
     */
    @Override
    public String getGroup(String defaultValue) {
        return apacheUrl.getGroup(defaultValue);
    }

    /**
     * 读取版本。结果取自 {@code apacheUrl.getVersion()}。
     *
     * @see org.apache.dubbo.common.URL#getVersion()
     */
    @Override
    public String getVersion() {
        return apacheUrl.getVersion();
    }

    /**
     * 读取版本。结果取自 {@code apacheUrl.getVersion(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getVersion(String)
     */
    @Override
    public String getVersion(String defaultValue) {
        return apacheUrl.getVersion(defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getConcatenatedParameter(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getConcatenatedParameter
     */
    @Override
    public String getConcatenatedParameter(String key) {
        return apacheUrl.getConcatenatedParameter(key);
    }

    /**
     * 结果取自 {@code apacheUrl.getCategory(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getCategory(String)
     */
    @Override
    public String getCategory(String defaultValue) {
        return apacheUrl.getCategory(defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getCategory(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getCategory(String)
     */
    @Override
    public String[] getCategory(String[] defaultValue) {
        return apacheUrl.getCategory(defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getCategory()}。
     *
     * @see org.apache.dubbo.common.URL#getCategory()
     */
    @Override
    public String getCategory() {
        return apacheUrl.getCategory();
    }

    /**
     * 结果取自 {@code apacheUrl.getSide(defaultValue)}。
     *
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getSide(String)
     */
    @Override
    public String getSide(String defaultValue) {
        return apacheUrl.getSide(defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getSide()}。
     *
     * @see org.apache.dubbo.common.URL#getSide()
     */
    @Override
    public String getSide() {
        return apacheUrl.getSide();
    }

    /**
     * 读取属性集合。结果取自 {@code apacheUrl.getAttributes()}。
     *
     * @see org.apache.dubbo.common.URL#getAttributes
     */
    @Override
    public Map<String, Object> getAttributes() {
        return apacheUrl.getAttributes();
    }

    /**
     * 添加属性集合。结果取自 {@code apacheUrl.addAttributes(attributeMap)}。
     *
     * @param attributeMap 属性映射表
     * @see org.apache.dubbo.common.URL#addAttributes
     */
    @Override
    public org.apache.dubbo.common.URL addAttributes(Map<String, Object> attributeMap) {
        return apacheUrl.addAttributes(attributeMap);
    }

    /**
     * 读取属性。结果取自 {@code apacheUrl.getAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#getAttribute(String)
     */
    @Override
    public Object getAttribute(String key) {
        return apacheUrl.getAttribute(key);
    }

    /**
     * 读取属性。结果取自 {@code apacheUrl.getAttribute(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getAttribute(String,Object)
     */
    @Override
    public Object getAttribute(String key, Object defaultValue) {
        return apacheUrl.getAttribute(key, defaultValue);
    }

    /**
     * 写入属性。结果取自 {@code apacheUrl.putAttribute(key, obj)}。
     *
     * @param key 键
     * @param obj 对象
     * @see org.apache.dubbo.common.URL#putAttribute
     */
    @Override
    public org.apache.dubbo.common.URL putAttribute(String key, Object obj) {
        return apacheUrl.putAttribute(key, obj);
    }

    /**
     * 移除属性。结果取自 {@code apacheUrl.removeAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#removeAttribute
     */
    @Override
    public org.apache.dubbo.common.URL removeAttribute(String key) {
        return apacheUrl.removeAttribute(key);
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code apacheUrl.hasAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return apacheUrl.hasAttribute(key);
    }

    /**
     * 读取原始服务参数集合。结果取自 {@code apacheUrl.getOriginalServiceParameters(service)}。
     *
     * @param service 服务
     * @see org.apache.dubbo.common.URL#getOriginalServiceParameters
     */
    @Override
    public Map<String, String> getOriginalServiceParameters(String service) {
        return apacheUrl.getOriginalServiceParameters(service);
    }

    /**
     * 读取服务参数集合。结果取自 {@code apacheUrl.getServiceParameters(service)}。
     *
     * @param service 服务
     * @see org.apache.dubbo.common.URL#getServiceParameters
     */
    @Override
    public Map<String, String> getServiceParameters(String service) {
        return apacheUrl.getServiceParameters(service);
    }

    /**
     * 读取原始服务参数。结果取自 {@code apacheUrl.getOriginalServiceParameter(service, key)}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.common.URL#getOriginalServiceParameter
     */
    @Override
    public String getOriginalServiceParameter(String service, String key) {
        return apacheUrl.getOriginalServiceParameter(service, key);
    }

    /**
     * 读取服务参数。结果取自 {@code apacheUrl.getServiceParameter(service, key)}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String)
     */
    @Override
    public String getServiceParameter(String service, String key) {
        return apacheUrl.getServiceParameter(service, key);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,String)
     */
    @Override
    public String getServiceParameter(String service, String key, String defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,int)
     */
    @Override
    public int getServiceParameter(String service, String key, int defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,double)
     */
    @Override
    public double getServiceParameter(String service, String key, double defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,float)
     */
    @Override
    public float getServiceParameter(String service, String key, float defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,long)
     */
    @Override
    public long getServiceParameter(String service, String key, long defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,short)
     */
    @Override
    public short getServiceParameter(String service, String key, short defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,byte)
     */
    @Override
    public byte getServiceParameter(String service, String key, byte defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 结果取自 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,char)
     */
    @Override
    public char getServiceParameter(String service, String key, char defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 读取服务参数。
     * 判定条件为 {@code apacheUrl.getServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceParameter(String,String,boolean)
     */
    @Override
    public boolean getServiceParameter(String service, String key, boolean defaultValue) {
        return apacheUrl.getServiceParameter(service, key, defaultValue);
    }

    /**
     * 检查当前对象是否包含服务参数。判定条件为 {@code apacheUrl.hasServiceParameter(service, key)}。
     *
     * @param service 服务
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasServiceParameter
     */
    @Override
    public boolean hasServiceParameter(String service, String key) {
        return apacheUrl.hasServiceParameter(service, key);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,float)
     */
    @Override
    public float getPositiveServiceParameter(String service, String key, float defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,double)
     */
    @Override
    public double getPositiveServiceParameter(String service, String key, double defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,long)
     */
    @Override
    public long getPositiveServiceParameter(String service, String key, long defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,int)
     */
    @Override
    public int getPositiveServiceParameter(String service, String key, int defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,short)
     */
    @Override
    public short getPositiveServiceParameter(String service, String key, short defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getPositiveServiceParameter(service, key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getPositiveServiceParameter(String,String,byte)
     */
    @Override
    public byte getPositiveServiceParameter(String service, String key, byte defaultValue) {
        return apacheUrl.getPositiveServiceParameter(service, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getServiceMethodParameterAndDecoded(service, method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getServiceMethodParameterAndDecoded(String,String,String)
     */
    @Override
    public String getServiceMethodParameterAndDecoded(String service, String method, String key) {
        return apacheUrl.getServiceMethodParameterAndDecoded(service, method, key);
    }

    /**
     * 相关处理委托给 {@code apacheUrl.getServiceMethodParameterAndDecoded}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameterAndDecoded(String,String,String,String)
     */
    @Override
    public String getServiceMethodParameterAndDecoded(String service, String method, String key, String defaultValue) {
        return apacheUrl.getServiceMethodParameterAndDecoded(service, method, key, defaultValue);
    }

    /**
     * 结果取自 {@code apacheUrl.getServiceMethodParameterStrict(service, method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getServiceMethodParameterStrict
     */
    @Override
    public String getServiceMethodParameterStrict(String service, String method, String key) {
        return apacheUrl.getServiceMethodParameterStrict(service, method, key);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String)
     */
    @Override
    public String getServiceMethodParameter(String service, String method, String key) {
        return apacheUrl.getServiceMethodParameter(service, method, key);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,String)
     */
    @Override
    public String getServiceMethodParameter(String service, String method, String key, String defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,double)
     */
    @Override
    public double getServiceMethodParameter(String service, String method, String key, double defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,float)
     */
    @Override
    public float getServiceMethodParameter(String service, String method, String key, float defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,long)
     */
    @Override
    public long getServiceMethodParameter(String service, String method, String key, long defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,int)
     */
    @Override
    public int getServiceMethodParameter(String service, String method, String key, int defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,short)
     */
    @Override
    public short getServiceMethodParameter(String service, String method, String key, short defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 读取服务方法参数。
     * 结果取自 {@code apacheUrl.getServiceMethodParameter(service, method, key, defaultValue)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.common.URL#getServiceMethodParameter(String,String,String,byte)
     */
    @Override
    public byte getServiceMethodParameter(String service, String method, String key, byte defaultValue) {
        return apacheUrl.getServiceMethodParameter(service, method, key, defaultValue);
    }

    /**
     * 检查当前对象是否包含服务方法参数。
     * 判定条件为 {@code apacheUrl.hasServiceMethodParameter(service, method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @see org.apache.dubbo.common.URL#hasServiceMethodParameter(String,String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String service, String method, String key) {
        return apacheUrl.hasServiceMethodParameter(service, method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。
     * 判定条件为 {@code apacheUrl.hasServiceMethodParameter(service, method)}。
     *
     * @param service 服务
     * @param method 方法
     * @see org.apache.dubbo.common.URL#hasServiceMethodParameter(String,String)
     */
    @Override
    public boolean hasServiceMethodParameter(String service, String method) {
        return apacheUrl.hasServiceMethodParameter(service, method);
    }

    /**
     * 结果取自 {@code apacheUrl.toSerializableURL()}。
     *
     * @see org.apache.dubbo.common.URL#toSerializableURL
     */
    @Override
    public org.apache.dubbo.common.URL toSerializableURL() {
        return apacheUrl.toSerializableURL();
    }
}
