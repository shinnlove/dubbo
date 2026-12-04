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

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.InmemoryConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.constants.RemotingConstants;
import org.apache.dubbo.common.convert.ConverterUtil;
import org.apache.dubbo.common.url.component.PathURLAddress;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.common.url.component.URLAddress;
import org.apache.dubbo.common.url.component.URLParam;
import org.apache.dubbo.common.url.component.URLPlainParam;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.LRUCache;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelUtil;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.InetSocketAddress;
import java.net.MalformedURLException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.function.Predicate;

import static org.apache.dubbo.common.BaseServiceMetadata.COLON_SEPARATOR;
import static org.apache.dubbo.common.constants.CommonConstants.ADDRESS_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.COMMA_SPLIT_PATTERN;
import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_CHAR_SEPARATOR;
import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.HOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INTERFACE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.LOCALHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PASSWORD_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PORT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REMOTE_APPLICATION_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.USERNAME_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.VERSION_KEY;
import static org.apache.dubbo.common.constants.RegistryConstants.CATEGORY_KEY;
import static org.apache.dubbo.common.utils.StringUtils.isBlank;

/**
 * Dubbo 各层传递的端点及配置载体。协议名用于分派 Protocol。
 * 路径、分组、版本描述服务身份，方法级参数会影响某次调用的超时、重试和负载均衡。注意区分返回新 URL 的参数操作和运行时属性。
 *
 * URL - Uniform Resource Locator (Immutable, ThreadSafe)
 * <p>
 * url example:
 * <ul>
 * <li>http://www.facebook.com/friends?param1=value1&amp;param2=value2
 * <li>http://username:password@10.20.130.230:8080/list?version=1.0.0
 * <li>ftp://username:password@192.168.1.7:21/1/read.txt
 * <li>registry://192.168.1.7:9090/org.apache.dubbo.service1?param1=value1&amp;param2=value2
 * </ul>
 * <p>
 * Some strange example below:
 * <ul>
 * <li>192.168.1.3:20880<br>
 * for this case, url protocol = null, url host = 192.168.1.3, port = 20880, url path = null
 * <li>file:///home/user1/router.js?type=script<br>
 * for this case, url protocol = file, url host = null, url path = home/user1/router.js
 * <li>file://home/user1/router.js?type=script<br>
 * for this case, url protocol = file, url host = home, url path = user1/router.js
 * <li>file:///D:/1/router.js?type=script<br>
 * for this case, url protocol = file, url host = null, url path = D:/1/router.js
 * <li>file:/D:/1/router.js?type=script<br>
 * same as above file:///D:/1/router.js?type=script
 * <li>/home/user1/router.js?type=script <br>
 * for this case, url protocol = null, url host = null, url path = home/user1/router.js
 * <li>home/user1/router.js?type=script <br>
 * for this case, url protocol = null, url host = home, url path = user1/router.js
 * </ul>
 *
 * @see java.net.URL
 * @see java.net.URI
 */
public /*final**/ class URL implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1985165475234910535L;

    /** {@code cachedURLs}的索引，映射类型为 {@code Map<String, URL>}。 */
    private static final Map<String, URL> cachedURLs = new LRUCache<>();

    /** URL地址。保存 {@link #getUrlAddress} 返回的值。 */
    private final URLAddress urlAddress;

    /** URL参数。保存 {@link #getUrlParam} 返回的值。 */
    private final URLParam urlParam;

    // ==== cache ====

    /** 服务键。由 {@link #getServiceKey} 更新，{@link #getServiceKey} 读取。 */
    private transient String serviceKey;

    /** 带协议的服务键。由 {@link #getProtocolServiceKey} 更新，{@link #getProtocolServiceKey} 读取。 */
    private transient String protocolServiceKey;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    protected volatile Map<String, Object> attributes;

    /**
     * 初始化 {@code URL}。相关处理委托给 {@code URLParam.parse}。
     */
    protected URL() {
        this.urlAddress = null;
        this.urlParam = URLParam.parse(new HashMap<>());
        this.attributes = null;
    }

    /**
     * 沿用本类的构造流程，以 {@code urlAddress, urlParam, null} 作为委托参数。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     */
    public URL(URLAddress urlAddress, URLParam urlParam) {
        this(urlAddress, urlParam, null);
    }

    /**
     * 构造时保存URL地址。
     *
     * @param urlAddress URL地址
     * @param urlParam URL参数
     * @param attributes 属性集合
     */
    public URL(URLAddress urlAddress, URLParam urlParam, Map<String, Object> attributes) {
        this.urlAddress = urlAddress;
        this.urlParam = null == urlParam ? URLParam.parse(new HashMap<>()) : urlParam;

        if (attributes != null && !attributes.isEmpty()) {
            this.attributes = attributes;
        } else {
            this.attributes = null;
        }
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, (Map<String, String>) null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URL(String protocol, String host, int port) {
        this(protocol, null, null, host, port, null, (Map<String, String>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, null, null, host, port, null, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     */
    public URL(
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
    public URL(String protocol, String host, int port, Map<String, String> parameters) {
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
    public URL(String protocol, String host, int port, String path) {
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
    public URL(String protocol, String host, int port, String path, String... pairs) {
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
    public URL(String protocol, String host, int port, String path, Map<String, String> parameters) {
        this(protocol, null, null, host, port, path, parameters);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, host, port, path, (Map<String, String>) null} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URL(String protocol, String username, String password, String host, int port, String path) {
        this(protocol, username, password, host, port, path, (Map<String, String>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs)} 作为委托参数。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     */
    public URL(String protocol, String username, String password, String host, int port, String path, String... pairs) {
        this(protocol, username, password, host, port, path, CollectionUtils.toStringMap(pairs));
    }

    /**
     * 使用协议、{@code username}、{@code password} 创建 {@code URL}。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     * @param parameters 参数集合
     */
    public URL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters) {
        if (StringUtils.isEmpty(username) && StringUtils.isNotEmpty(password)) {
            throw new IllegalArgumentException("Invalid url, password without username!");
        }

        this.urlAddress = new PathURLAddress(protocol, username, password, path, host, port);
        this.urlParam = URLParam.parse(parameters);
        this.attributes = null;
    }

    /**
     * 使用协议、{@code username}、{@code password} 创建 {@code URL}。
     *
     * @param protocol 协议
     * @param host 主机名
     * @param port 端口
     * @param path 路径
     * @param parameters 参数集合
     */
    protected URL(
            String protocol,
            String username,
            String password,
            String host,
            int port,
            String path,
            Map<String, String> parameters,
            boolean modifiable) {
        if (StringUtils.isEmpty(username) && StringUtils.isNotEmpty(password)) {
            throw new IllegalArgumentException("Invalid url, password without username!");
        }

        this.urlAddress = new PathURLAddress(protocol, username, password, path, host, port);
        this.urlParam = URLParam.parse(parameters);
        this.attributes = null;
    }

    /**
     * 缓存的URL有值时返回 {@code cachedURL}。内部调用 {@code valueOf}。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    public static URL cacheableValueOf(String url) {
        URL cachedURL = cachedURLs.get(url);
        if (cachedURL != null) {
            return cachedURL;
        }
        cachedURL = valueOf(url, false);
        cachedURLs.put(url, cachedURL);
        return cachedURL;
    }

    /**
     * 结果取自 {@code valueOf(url, false)}。
     *
     * parse decoded url string, formatted dubbo://host:port/path?param=value, into strutted URL.
     *
     * @param url, decoded url string
     * @return
     */
    public static URL valueOf(String url) {
        return valueOf(url, false);
    }

    /**
     * 结果取自 {@code valueOf(url).setScopeModel(scopeModel)}。
     *
     * @param url 本次操作使用的 URL
     * @param scopeModel 当前作用域模型
     * @return 本次操作得到的 URL
     */
    public static URL valueOf(String url, ScopeModel scopeModel) {
        return valueOf(url).setScopeModel(scopeModel);
    }

    /**
     * {@code encoded} 成立时返回 {@code URLStrParser.parseEncodedStr(url)}。
     * 相关处理委托给 {@code URLStrParser.parseEncodedStr}。
     *
     * parse normal or encoded url string into strutted URL:
     * - dubbo://host:port/path?param=value
     * - URL.encode("dubbo://host:port/path?param=value")
     *
     * @param url,     url string
     * @param encoded, encoded or decoded
     * @return
     */
    public static URL valueOf(String url, boolean encoded) {
        if (encoded) {
            return URLStrParser.parseEncodedStr(url);
        }
        return URLStrParser.parseDecodedStr(url);
    }

    /**
     * {@code reserveParams == null || reserveParams.length == 0} 成立时返回 {@code result}。
     * 通过 {@code newMap} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    public static URL valueOf(String url, String... reserveParams) {
        URL result = valueOf(url);
        if (reserveParams == null || reserveParams.length == 0) {
            return result;
        }
        Map<String, String> newMap = new HashMap<>(reserveParams.length);
        Map<String, String> oldMap = result.getParameters();
        for (String reserveParam : reserveParams) {
            String tmp = oldMap.get(reserveParam);
            if (StringUtils.isNotEmpty(tmp)) {
                newMap.put(reserveParam, tmp);
            }
        }
        return result.clearParameters().addParameters(newMap);
    }

    /**
     * 通过 {@code newMap} 记录键值映射。
     *
     * @param url 本次操作使用的 URL
     * @return 本次操作得到的 URL
     */
    public static URL valueOf(URL url, String[] reserveParams, String[] reserveParamPrefixes) {
        Map<String, String> newMap = new HashMap<>();
        Map<String, String> oldMap = url.getParameters();
        if (reserveParamPrefixes != null && reserveParamPrefixes.length != 0) {
            for (Map.Entry<String, String> entry : oldMap.entrySet()) {
                for (String reserveParamPrefix : reserveParamPrefixes) {
                    if (entry.getKey().startsWith(reserveParamPrefix) && StringUtils.isNotEmpty(entry.getValue())) {
                        newMap.put(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        if (reserveParams != null) {
            for (String reserveParam : reserveParams) {
                String tmp = oldMap.get(reserveParam);
                if (StringUtils.isNotEmpty(tmp)) {
                    newMap.put(reserveParam, tmp);
                }
            }
        }
        return newMap.isEmpty()
                ? new ServiceConfigURL(
                        url.getProtocol(),
                        url.getUsername(),
                        url.getPassword(),
                        url.getHost(),
                        url.getPort(),
                        url.getPath(),
                        (Map<String, String>) null,
                        url.getAttributes())
                : new ServiceConfigURL(
                        url.getProtocol(),
                        url.getUsername(),
                        url.getPassword(),
                        url.getHost(),
                        url.getPort(),
                        url.getPath(),
                        newMap,
                        url.getAttributes());
    }

    /**
     * {@code StringUtils.isEmpty(value)} 成立时返回 {@code ""}。
     * 相关处理委托给 {@code URLEncoder.encode}。
     *
     * @param value 值
     */
    public static String encode(String value) {
        if (StringUtils.isEmpty(value)) {
            return "";
        }
        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * {@code StringUtils.isEmpty(value)} 成立时返回 {@code ""}。
     * 相关处理委托给 {@code URLDecoder.decode}。
     *
     * @param value 值
     */
    public static String decode(String value) {
        if (StringUtils.isEmpty(value)) {
            return "";
        }
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * 追加默认端口。相关处理委托给 {@code address.indexOf}。
     *
     * @param address 地址
     * @param defaultPort 默认端口
     */
    static String appendDefaultPort(String address, int defaultPort) {
        if (StringUtils.isNotEmpty(address) && defaultPort > 0) {
            int i = address.indexOf(':');
            if (i < 0) {
                return address + ":" + defaultPort;
            } else if (Integer.parseInt(address.substring(i + 1)) == 0) {
                return address.substring(0, i + 1) + defaultPort;
            }
        }
        return address;
    }

    /**
     * 读取URL地址。
     *
     * @return URL地址
     */
    public URLAddress getUrlAddress() {
        return urlAddress;
    }

    /**
     * 读取URL参数。
     *
     * @return URL参数
     */
    public URLParam getUrlParam() {
        return urlParam;
    }

    /**
     * 读取协议。相关处理委托给 {@code urlAddress.getProtocol}。
     *
     * @return 协议
     */
    public String getProtocol() {
        return urlAddress == null ? null : urlAddress.getProtocol();
    }

    /**
     * 设置协议。其中读取主机名的步骤交给 {@link #getHost}。
     *
     * @param protocol 协议
     * @return 本次操作得到的 URL
     */
    public URL setProtocol(String protocol) {
        if (urlAddress == null) {
            return new ServiceConfigURL(protocol, getHost(), getPort(), getPath(), getParameters());
        } else {
            URLAddress newURLAddress = urlAddress.setProtocol(protocol);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 相关处理委托给 {@code urlAddress.getUsername}。
     */
    public String getUsername() {
        return urlAddress == null ? null : urlAddress.getUsername();
    }

    /**
     * 其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @return 本次操作得到的 URL
     */
    public URL setUsername(String username) {
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), getHost(), getPort(), getPath(), getParameters())
                    .setUsername(username);
        } else {
            URLAddress newURLAddress = urlAddress.setUsername(username);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 相关处理委托给 {@code urlAddress.getPassword}。
     */
    public String getPassword() {
        return urlAddress == null ? null : urlAddress.getPassword();
    }

    /**
     * 其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @return 本次操作得到的 URL
     */
    public URL setPassword(String password) {
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), getHost(), getPort(), getPath(), getParameters())
                    .setPassword(password);
        } else {
            URLAddress newURLAddress = urlAddress.setPassword(password);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 内部调用 {@link #getUserInformation}。
     *
     * refer to https://datatracker.ietf.org/doc/html/rfc3986
     *
     * @return authority
     */
    public String getAuthority() {
        StringBuilder ret = new StringBuilder();

        ret.append(getUserInformation());

        if (StringUtils.isNotEmpty(getHost())) {
            if (StringUtils.isNotEmpty(getUsername()) || StringUtils.isNotEmpty(getPassword())) {
                ret.append('@');
            }
            ret.append(getHost());
            if (getPort() != 0) {
                ret.append(':');
                ret.append(getPort());
            }
        }

        return ret.length() == 0 ? null : ret.toString();
    }

    /**
     * 内部调用 {@link #getUsername}。
     *
     * refer to https://datatracker.ietf.org/doc/html/rfc3986
     *
     * @return user information
     */
    public String getUserInformation() {
        StringBuilder ret = new StringBuilder();

        if (StringUtils.isEmpty(getUsername()) && StringUtils.isEmpty(getPassword())) {
            return ret.toString();
        }

        if (StringUtils.isNotEmpty(getUsername())) {
            ret.append(getUsername());
        }

        ret.append(':');

        if (StringUtils.isNotEmpty(getPassword())) {
            ret.append(getPassword());
        }

        return ret.length() == 0 ? null : ret.toString();
    }

    /**
     * 读取主机名。相关处理委托给 {@code urlAddress.getHost}。
     *
     * @return 主机名
     */
    public String getHost() {
        return urlAddress == null ? null : urlAddress.getHost();
    }

    /**
     * 设置主机名。其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @param host 主机名
     * @return 本次操作得到的 URL
     */
    public URL setHost(String host) {
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), host, getPort(), getPath(), getParameters());
        } else {
            URLAddress newURLAddress = urlAddress.setHost(host);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 读取端口。相关处理委托给 {@code urlAddress.getPort}。
     *
     * @return 端口
     */
    public int getPort() {
        return urlAddress == null ? 0 : urlAddress.getPort();
    }

    /**
     * 设置端口。其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @param port 端口
     * @return 本次操作得到的 URL
     */
    public URL setPort(int port) {
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), getHost(), port, getPath(), getParameters());
        } else {
            URLAddress newURLAddress = urlAddress.setPort(port);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 读取端口。
     *
     * @param defaultPort 默认端口
     * @return 端口
     */
    public int getPort(int defaultPort) {
        int port = getPort();
        return port <= 0 ? defaultPort : port;
    }

    /**
     * 读取地址。相关处理委托给 {@code urlAddress.getAddress}。
     *
     * @return 地址
     */
    public String getAddress() {
        return urlAddress == null ? null : urlAddress.getAddress();
    }

    /**
     * 设置地址。其中读取端口的步骤交给 {@code getPort}。
     *
     * @param address 地址
     * @return 本次操作得到的 URL
     */
    public URL setAddress(String address) {
        int i = address.lastIndexOf(':');
        String host;
        int port = this.getPort();
        if (i >= 0) {
            host = address.substring(0, i);
            port = Integer.parseInt(address.substring(i + 1));
        } else {
            host = address;
        }
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), host, port, getPath(), getParameters());
        } else {
            URLAddress newURLAddress = urlAddress.setAddress(host, port);
            return returnURL(newURLAddress);
        }
    }

    /**
     * 相关处理委托给 {@code urlAddress.getIp}。
     */
    public String getIp() {
        return urlAddress == null ? null : urlAddress.getIp();
    }

    /**
     * 结果取自 {@code getBackupAddress(0)}。
     */
    public String getBackupAddress() {
        return getBackupAddress(0);
    }

    /**
     * 其中追加默认端口的步骤交给 {@link #appendDefaultPort}。
     *
     * @param defaultPort 默认端口
     */
    public String getBackupAddress(int defaultPort) {
        StringBuilder address = new StringBuilder(appendDefaultPort(getAddress(), defaultPort));
        String[] backups = getParameter(RemotingConstants.BACKUP_KEY, new String[0]);
        if (ArrayUtils.isNotEmpty(backups)) {
            for (String backup : backups) {
                address.append(',');
                address.append(appendDefaultPort(backup, defaultPort));
            }
        }
        return address.toString();
    }

    /**
     * 其中读取参数的步骤交给 {@code getParameter}。
     */
    public List<URL> getBackupUrls() {
        List<URL> urls = new ArrayList<>();
        urls.add(this);
        String[] backups = getParameter(RemotingConstants.BACKUP_KEY, new String[0]);
        if (ArrayUtils.isNotEmpty(backups)) {
            for (String backup : backups) {
                urls.add(this.setAddress(backup));
            }
        }
        return urls;
    }

    /**
     * 读取路径。相关处理委托给 {@code urlAddress.getPath}。
     *
     * @return 路径
     */
    public String getPath() {
        return urlAddress == null ? null : urlAddress.getPath();
    }

    /**
     * 设置路径。其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @param path 路径
     * @return 本次操作得到的 URL
     */
    public URL setPath(String path) {
        if (urlAddress == null) {
            return new ServiceConfigURL(getProtocol(), getHost(), getPort(), path, getParameters());
        } else {
            URLAddress newURLAddress = urlAddress.setPath(path);
            return returnURL(newURLAddress);
        }
    }

    /**
     * {@code path != null && !path.startsWith("/")} 成立时返回 {@code "/" + path}。
     * 其中读取路径的步骤交给 {@link #getPath}。
     */
    public String getAbsolutePath() {
        String path = getPath();
        if (path != null && !path.startsWith("/")) {
            return "/" + path;
        }
        return path;
    }

    /**
     * 读取原始参数集合。结果取自 {@code this.getParameters()}。
     *
     * @return 原始参数集合
     */
    public Map<String, String> getOriginalParameters() {
        return this.getParameters();
    }

    /**
     * 读取参数集合。结果取自 {@code urlParam.getParameters()}。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return urlParam.getParameters();
    }

    /**
     * 结果取自 {@code this.getParameters()}。
     */
    public Map<String, String> getAllParameters() {
        return this.getParameters();
    }

    /**
     * 读取参数集合。通过 {@code selectedParameters} 记录键值映射。
     *
     * Get the parameters to be selected(filtered)
     *
     * @param nameToSelect the {@link Predicate} to select the parameter name
     * @return non-null {@link Map}
     * @since 2.7.8
     */
    public Map<String, String> getParameters(Predicate<String> nameToSelect) {
        Map<String, String> selectedParameters = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : getParameters().entrySet()) {
            String name = entry.getKey();
            if (nameToSelect.test(name)) {
                selectedParameters.put(name, entry.getValue());
            }
        }
        return Collections.unmodifiableMap(selectedParameters);
    }

    /**
     * 结果取自 {@code getParameterAndDecoded(key, null)}。
     *
     * @param key 键
     */
    public String getParameterAndDecoded(String key) {
        return getParameterAndDecoded(key, null);
    }

    /**
     * 结果取自 {@code decode(getParameter(key, defaultValue))}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public String getParameterAndDecoded(String key, String defaultValue) {
        return decode(getParameter(key, defaultValue));
    }

    /**
     * 读取原始参数。结果取自 {@code getParameter(key)}。
     *
     * @param key 键
     * @return 原始参数
     */
    public String getOriginalParameter(String key) {
        return getParameter(key);
    }

    /**
     * 读取参数。结果取自 {@code urlParam.getParameter(key)}。
     *
     * @param key 键
     * @return 参数
     */
    public String getParameter(String key) {
        return urlParam.getParameter(key);
    }

    /**
     * 读取参数。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public String getParameter(String key, String defaultValue) {
        String value = getParameter(key);
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取参数。相关处理委托给 {@code COMMA_SPLIT_PATTERN.split}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public String[] getParameter(String key, String[] defaultValue) {
        String value = getParameter(key);
        return StringUtils.isEmpty(value) ? defaultValue : COMMA_SPLIT_PATTERN.split(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public List<String> getParameter(String key, List<String> defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        String[] strArray = COMMA_SPLIT_PATTERN.split(value);
        return Arrays.asList(strArray);
    }

    /**
     * 读取参数。结果取自 {@code getParameter(key, valueType, null)}。
     *
     * Get parameter
     *
     * @param key       the key of parameter
     * @param valueType the type of parameter value
     * @param <T>       the type of parameter value
     * @return get the parameter if present, or <code>null</code>
     * @since 2.7.8
     */
    public <T> T getParameter(String key, Class<T> valueType) {
        return getParameter(key, valueType, null);
    }

    /**
     * 读取参数。内部调用 {@link #getOrDefaultFrameworkModel}。
     *
     * Get parameter
     *
     * @param key          the key of parameter
     * @param valueType    the type of parameter value
     * @param defaultValue the default value if parameter is absent
     * @param <T>          the type of parameter value
     * @return get the parameter if present, or <code>defaultValue</code> will be used.
     * @since 2.7.8
     */
    public <T> T getParameter(String key, Class<T> valueType, T defaultValue) {
        String value = getParameter(key);
        T result = null;
        if (!isBlank(value)) {
            result = getOrDefaultFrameworkModel()
                    .getBeanFactory()
                    .getBean(ConverterUtil.class)
                    .convertIfPossible(value, valueType);
        }
        if (result == null) {
            result = defaultValue;
        }
        return result;
    }

    /**
     * 设置当前作用域模型。
     * 结果取自 {@code putAttribute(CommonConstants.SCOPE_MODEL, scopeModel)}。
     *
     * @param scopeModel 当前作用域模型
     * @return 本次操作得到的 URL
     */
    public URL setScopeModel(ScopeModel scopeModel) {
        return putAttribute(CommonConstants.SCOPE_MODEL, scopeModel);
    }

    /**
     * 读取当前作用域模型。其中读取属性的步骤交给 {@code getAttribute}。
     *
     * @return 当前作用域模型
     */
    public ScopeModel getScopeModel() {
        return (ScopeModel) getAttribute(CommonConstants.SCOPE_MODEL);
    }

    /**
     * 结果取自 {@code ScopeModelUtil.getFrameworkModel(getScopeModel())}。
     */
    public FrameworkModel getOrDefaultFrameworkModel() {
        return ScopeModelUtil.getFrameworkModel(getScopeModel());
    }

    /**
     * 结果取自 {@code ScopeModelUtil.getApplicationModel(getScopeModel())}。
     */
    public ApplicationModel getOrDefaultApplicationModel() {
        return ScopeModelUtil.getApplicationModel(getScopeModel());
    }

    /**
     * 读取应用作用域模型。
     * 结果取自 {@code ScopeModelUtil.getOrNullApplicationModel(getScopeModel())}。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return ScopeModelUtil.getOrNullApplicationModel(getScopeModel());
    }

    /**
     * 结果取自 {@code ScopeModelUtil.getModuleModel(getScopeModel())}。
     */
    public ModuleModel getOrDefaultModuleModel() {
        return ScopeModelUtil.getModuleModel(getScopeModel());
    }

    /**
     * 设置服务模型。
     * 结果取自 {@code putAttribute(CommonConstants.SERVICE_MODEL, serviceModel)}。
     *
     * @param serviceModel 服务模型
     * @return 本次操作得到的 URL
     */
    public URL setServiceModel(ServiceModel serviceModel) {
        return putAttribute(CommonConstants.SERVICE_MODEL, serviceModel);
    }

    /**
     * 读取服务模型。其中读取属性的步骤交给 {@code getAttribute}。
     *
     * @return 服务模型
     */
    public ServiceModel getServiceModel() {
        return (ServiceModel) getAttribute(CommonConstants.SERVICE_MODEL);
    }

    /**
     * 读取URL参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code null}。
     *
     * @param key 键
     * @return URL参数
     */
    public URL getUrlParameter(String key) {
        String value = getParameterAndDecoded(key);
        if (StringUtils.isEmpty(value)) {
            return null;
        }
        return URL.valueOf(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public double getParameter(String key, double defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Double.parseDouble(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public float getParameter(String key, float defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Float.parseFloat(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public long getParameter(String key, long defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Long.parseLong(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public int getParameter(String key, int defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public short getParameter(String key, short defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Short.parseShort(value);
    }

    /**
     * 读取参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public byte getParameter(String key, byte defaultValue) {
        String value = getParameter(key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Byte.parseByte(value);
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public float getPositiveParameter(String key, float defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        float value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public double getPositiveParameter(String key, double defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        double value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public long getPositiveParameter(String key, long defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        long value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public int getPositiveParameter(String key, int defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        int value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public short getPositiveParameter(String key, short defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        short value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     */
    public byte getPositiveParameter(String key, byte defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        byte value = getParameter(key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * 读取参数。相关处理委托给 {@code value.charAt}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public char getParameter(String key, char defaultValue) {
        String value = getParameter(key);
        return StringUtils.isEmpty(value) ? defaultValue : value.charAt(0);
    }

    /**
     * 读取参数。相关处理委托给 {@code Boolean.parseBoolean}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 参数
     */
    public boolean getParameter(String key, boolean defaultValue) {
        String value = getParameter(key);
        return StringUtils.isEmpty(value) ? defaultValue : Boolean.parseBoolean(value);
    }

    /**
     * 检查当前对象是否包含参数。其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasParameter(String key) {
        String value = getParameter(key);
        return StringUtils.isNotEmpty(value);
    }

    /**
     * 结果取自 {@code URL.decode(getMethodParameter(method, key))}。
     *
     * @param method 方法
     * @param key 键
     */
    public String getMethodParameterAndDecoded(String method, String key) {
        return URL.decode(getMethodParameter(method, key));
    }

    /**
     * 结果取自 {@code URL.decode(getMethodParameter(method, key, defaultValue))}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public String getMethodParameterAndDecoded(String method, String key, String defaultValue) {
        return URL.decode(getMethodParameter(method, key, defaultValue));
    }

    /**
     * 读取方法参数。结果取自 {@code urlParam.getMethodParameter(method, key)}。
     *
     * @param method 方法
     * @param key 键
     * @return 方法参数
     */
    public String getMethodParameter(String method, String key) {
        return urlParam.getMethodParameter(method, key);
    }

    /**
     * 结果取自 {@code urlParam.getMethodParameterStrict(method, key)}。
     *
     * @param method 方法
     * @param key 键
     */
    public String getMethodParameterStrict(String method, String key) {
        return urlParam.getMethodParameterStrict(method, key);
    }

    /**
     * 读取方法参数。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public String getMethodParameter(String method, String key, String defaultValue) {
        String value = getMethodParameter(method, key);
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public double getMethodParameter(String method, String key, double defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Double.parseDouble(value);
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public float getMethodParameter(String method, String key, float defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Float.parseFloat(value);
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public long getMethodParameter(String method, String key, long defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Long.parseLong(value);
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public int getMethodParameter(String method, String key, int defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public short getMethodParameter(String method, String key, short defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Short.parseShort(value);
    }

    /**
     * 读取方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public byte getMethodParameter(String method, String key, byte defaultValue) {
        String value = getMethodParameter(method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Byte.parseByte(value);
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public double getMethodPositiveParameter(String method, String key, double defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        double value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public float getMethodPositiveParameter(String method, String key, float defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        float value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public long getMethodPositiveParameter(String method, String key, long defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        long value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public int getMethodPositiveParameter(String method, String key, int defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        int value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public short getMethodPositiveParameter(String method, String key, short defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        short value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取方法参数的步骤交给 {@code getMethodParameter}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public byte getMethodPositiveParameter(String method, String key, byte defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        byte value = getMethodParameter(method, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * 读取方法参数。相关处理委托给 {@code value.charAt}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public char getMethodParameter(String method, String key, char defaultValue) {
        String value = getMethodParameter(method, key);
        return StringUtils.isEmpty(value) ? defaultValue : value.charAt(0);
    }

    /**
     * 读取方法参数。相关处理委托给 {@code Boolean.parseBoolean}。
     *
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法参数
     */
    public boolean getMethodParameter(String method, String key, boolean defaultValue) {
        String value = getMethodParameter(method, key);
        return StringUtils.isEmpty(value) ? defaultValue : Boolean.parseBoolean(value);
    }

    /**
     * 检查当前对象是否包含方法参数。其中读取参数集合的步骤交给 {@code getParameters}。
     *
     * @param method 方法
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasMethodParameter(String method, String key) {
        if (method == null) {
            String suffix = "." + key;
            for (String fullKey : getParameters().keySet()) {
                if (fullKey.endsWith(suffix)) {
                    return true;
                }
            }
            return false;
        }
        if (key == null) {
            String prefix = method + ".";
            for (String fullKey : getParameters().keySet()) {
                if (fullKey.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }
        String value = getMethodParameterStrict(method, key);
        return StringUtils.isNotEmpty(value);
    }

    /**
     * 结果取自 {@code urlParam.getAnyMethodParameter(key)}。
     *
     * @param key 键
     */
    public String getAnyMethodParameter(String key) {
        return urlParam.getAnyMethodParameter(key);
    }

    /**
     * 检查当前对象是否包含方法参数。判定条件为 {@code urlParam.hasMethodParameter(method)}。
     *
     * @param method 方法
     * @return 条件是否成立
     */
    public boolean hasMethodParameter(String method) {
        return urlParam.hasMethodParameter(method);
    }

    /**
     * 判断本地主机名条件是否成立。
     * 判定条件为 {@code NetUtils.isLocalHost(getHost()) || getParameter(LOCALHOST_KEY, false)}。
     *
     * @return 条件是否成立
     */
    public boolean isLocalHost() {
        return NetUtils.isLocalHost(getHost()) || getParameter(LOCALHOST_KEY, false);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code ANYHOST_VALUE.equals(getHost()) || getParameter(ANYHOST_KEY, false)}。
     *
     * @return 条件是否成立
     */
    public boolean isAnyHost() {
        return ANYHOST_VALUE.equals(getHost()) || getParameter(ANYHOST_KEY, false);
    }

    /**
     * {@code StringUtils.isEmpty(value)} 成立时返回 {@code this}。
     * 其中添加参数的步骤交给 {@code addParameter}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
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
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, boolean value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, char value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, byte value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, short value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, int value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, long value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, float value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。结果取自 {@code addParameter(key, String.valueOf(value))}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, double value) {
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。值为空时返回 {@code this}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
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
     * @return 本次操作得到的 URL
     */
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
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, CharSequence value) {
        if (value == null || value.length() == 0) {
            return this;
        }
        return addParameter(key, String.valueOf(value));
    }

    /**
     * 添加参数。内部调用 {@code returnURL}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameter(String key, String value) {
        URLParam newParam = urlParam.addParameter(key, value);
        return returnURL(newParam);
    }

    /**
     * 内部调用 {@code returnURL}。
     *
     * @param key 键
     * @param value 值
     * @return 本次操作得到的 URL
     */
    public URL addParameterIfAbsent(String key, String value) {
        URLParam newParam = urlParam.addParameterIfAbsent(key, value);
        return returnURL(newParam);
    }

    /**
     * 添加参数集合。内部调用 {@code returnURL}。
     *
     * Add parameters to a new url.
     *
     * @param parameters parameters in key-value pairs
     * @return A new URL
     */
    public URL addParameters(Map<String, String> parameters) {
        URLParam newParam = urlParam.addParameters(parameters);
        return returnURL(newParam);
    }

    /**
     * 内部调用 {@code returnURL}。
     *
     * @param parameters 参数集合
     * @return 本次操作得到的 URL
     */
    public URL addParametersIfAbsent(Map<String, String> parameters) {
        URLParam newURLParam = urlParam.addParametersIfAbsent(parameters);
        return returnURL(newURLParam);
    }

    /**
     * 添加参数集合。{@code ArrayUtils.isEmpty(pairs)} 成立时返回 {@code this}。
     *
     * @return 本次操作得到的 URL
     */
    public URL addParameters(String... pairs) {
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
     * @return 本次操作得到的 URL
     */
    public URL addParameterString(String query) {
        if (StringUtils.isEmpty(query)) {
            return this;
        }
        return addParameters(StringUtils.parseQueryString(query));
    }

    /**
     * 移除参数。{@code StringUtils.isEmpty(key)} 成立时返回 {@code this}。
     *
     * @param key 键
     * @return 本次操作得到的 URL
     */
    public URL removeParameter(String key) {
        if (StringUtils.isEmpty(key)) {
            return this;
        }
        return removeParameters(key);
    }

    /**
     * 移除参数集合。{@code CollectionUtils.isEmpty(keys)} 成立时返回 {@code this}。
     *
     * @param keys 键集合
     * @return 本次操作得到的 URL
     */
    public URL removeParameters(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return this;
        }
        return removeParameters(keys.toArray(new String[0]));
    }

    /**
     * 移除参数集合。内部调用 {@code returnURL}。
     *
     * @param keys 键集合
     * @return 本次操作得到的 URL
     */
    public URL removeParameters(String... keys) {
        URLParam newURLParam = urlParam.removeParameters(keys);
        return returnURL(newURLParam);
    }

    /**
     * 清除参数集合。内部调用 {@code returnURL}。
     *
     * @return 本次操作得到的 URL
     */
    public URL clearParameters() {
        URLParam newURLParam = urlParam.clearParameters();
        return returnURL(newURLParam);
    }

    /**
     * 读取原始内容参数。
     * {@code PROTOCOL_KEY.equals(key)} 成立时返回 {@code urlAddress.getProtocol()}。
     *
     * @param key 键
     * @return 原始内容参数
     */
    public String getRawParameter(String key) {
        if (PROTOCOL_KEY.equals(key)) {
            return urlAddress.getProtocol();
        }
        if (USERNAME_KEY.equals(key)) {
            return urlAddress.getUsername();
        }
        if (PASSWORD_KEY.equals(key)) {
            return urlAddress.getPassword();
        }
        if (HOST_KEY.equals(key)) {
            return urlAddress.getHost();
        }
        if (PORT_KEY.equals(key)) {
            return String.valueOf(urlAddress.getPort());
        }
        if (PATH_KEY.equals(key)) {
            return urlAddress.getPath();
        }
        return urlParam.getParameter(key);
    }

    /**
     * 转换为原始映射表。其中读取原始参数集合的步骤交给 {@link #getOriginalParameters}。
     */
    public Map<String, String> toOriginalMap() {
        Map<String, String> map = new HashMap<>(getOriginalParameters());
        return addSpecialKeys(map);
    }

    /**
     * 转换为映射表。其中读取参数集合的步骤交给 {@code getParameters}。
     */
    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>(getParameters());
        return addSpecialKeys(map);
    }

    /**
     * 其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @param map 映射表
     */
    private Map<String, String> addSpecialKeys(Map<String, String> map) {
        if (getProtocol() != null) {
            map.put(PROTOCOL_KEY, getProtocol());
        }
        if (getUsername() != null) {
            map.put(USERNAME_KEY, getUsername());
        }
        if (getPassword() != null) {
            map.put(PASSWORD_KEY, getPassword());
        }
        if (getHost() != null) {
            map.put(HOST_KEY, getHost());
        }
        if (getPort() > 0) {
            map.put(PORT_KEY, String.valueOf(getPort()));
        }
        if (getPath() != null) {
            map.put(PATH_KEY, getPath());
        }
        if (getAddress() != null) {
            map.put(ADDRESS_KEY, getAddress());
        }
        return map;
    }

    /**
     * 转换为字符串。结果取自 {@code buildString(false, true)}。
     */
    @Override
    public String toString() {
        return buildString(false, true); // no show username and password
    }

    /**
     * 转换为字符串。结果取自 {@code buildString(false, true, parameters)}。
     *
     * @param parameters 参数集合
     */
    public String toString(String... parameters) {
        return buildString(false, true, parameters); // no show username and password
    }

    /**
     * 结果取自 {@code buildString(true, false)}。
     */
    public String toIdentityString() {
        return buildString(true, false); // only return identity message, see the method "equals" and "hashCode"
    }

    /**
     * 结果取自 {@code buildString( true, false, parameters)}。
     *
     * @param parameters 参数集合
     */
    public String toIdentityString(String... parameters) {
        return buildString(
                true, false, parameters); // only return identity message, see the method "equals" and "hashCode"
    }

    /**
     * 转换为完整字符串。结果取自 {@code buildString(true, true)}。
     */
    public String toFullString() {
        return buildString(true, true);
    }

    /**
     * 转换为完整字符串。结果取自 {@code buildString(true, true, parameters)}。
     *
     * @param parameters 参数集合
     */
    public String toFullString(String... parameters) {
        return buildString(true, true, parameters);
    }

    /**
     * 转换为参数字符串。结果取自 {@code toParameterString(new String[0])}。
     */
    public String toParameterString() {
        return toParameterString(new String[0]);
    }

    /**
     * 转换为参数字符串。其中构造参数集合的步骤交给 {@link #buildParameters}。
     *
     * @param parameters 参数集合
     */
    public String toParameterString(String... parameters) {
        StringBuilder buf = new StringBuilder();
        buildParameters(buf, false, parameters);
        return buf.toString();
    }

    /**
     * 构造参数集合。其中读取参数集合的步骤交给 {@code getParameters}。
     *
     * @param buf 缓冲区
     * @param parameters 参数集合
     */
    protected void buildParameters(StringBuilder buf, boolean concat, String[] parameters) {
        if (CollectionUtils.isNotEmptyMap(getParameters())) {
            List<String> includes = (ArrayUtils.isEmpty(parameters) ? null : Arrays.asList(parameters));
            boolean first = true;
            for (Map.Entry<String, String> entry : new TreeMap<>(getParameters()).entrySet()) {
                if (StringUtils.isNotEmpty(entry.getKey()) && (includes == null || includes.contains(entry.getKey()))) {
                    if (first) {
                        if (concat) {
                            buf.append('?');
                        }
                        first = false;
                    } else {
                        buf.append('&');
                    }
                    buf.append(entry.getKey());
                    buf.append('=');
                    buf.append(entry.getValue() == null ? "" : entry.getValue().trim());
                }
            }
        }
    }

    /**
     * 构造字符串。
     * 结果取自 {@code buildString(appendUser, appendParameter, false, false, parameters)}。
     *
     * @param parameters 参数集合
     */
    private String buildString(boolean appendUser, boolean appendParameter, String... parameters) {
        return buildString(appendUser, appendParameter, false, false, parameters);
    }

    /**
     * 构造字符串。其中读取协议的步骤交给 {@link #getProtocol}。
     *
     * @param parameters 参数集合
     */
    private String buildString(
            boolean appendUser, boolean appendParameter, boolean useIP, boolean useService, String... parameters) {
        StringBuilder buf = new StringBuilder();
        if (StringUtils.isNotEmpty(getProtocol())) {
            buf.append(getProtocol());
            buf.append("://");
        }
        if (appendUser && StringUtils.isNotEmpty(getUsername())) {
            buf.append(getUsername());
            if (StringUtils.isNotEmpty(getPassword())) {
                buf.append(':');
                buf.append(getPassword());
            }
            buf.append('@');
        }
        String host;
        if (useIP) {
            host = urlAddress.getIp();
        } else {
            host = getHost();
        }
        if (StringUtils.isNotEmpty(host)) {
            buf.append(host);
            if (getPort() > 0) {
                buf.append(':');
                buf.append(getPort());
            }
        }
        String path;
        if (useService) {
            path = getServiceKey();
        } else {
            path = getPath();
        }
        if (StringUtils.isNotEmpty(path)) {
            buf.append('/');
            buf.append(path);
        }

        if (appendParameter) {
            buildParameters(buf, true, parameters);
        }
        return buf.toString();
    }

    /**
     * 相关处理委托给 {@code e.getMessage}。
     */
    public java.net.URL toJavaURL() {
        try {
            return new java.net.URL(toString());
        } catch (MalformedURLException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * 新建并返回 {@code InetSocketAddress}。
     */
    public InetSocketAddress toInetSocketAddress() {
        return new InetSocketAddress(getHost(), getPort());
    }

    /**
     * 其中读取服务接口的步骤交给 {@link #getServiceInterface}。
     *
     * The format is "{interface}:[version]:[group]"
     *
     * @return
     */
    public String getColonSeparatedKey() {
        StringBuilder serviceNameBuilder = new StringBuilder();
        serviceNameBuilder.append(this.getServiceInterface());
        append(serviceNameBuilder, VERSION_KEY, false);
        append(serviceNameBuilder, GROUP_KEY, false);
        return serviceNameBuilder.toString();
    }

    /**
     * 其中读取服务接口的步骤交给 {@link #getServiceInterface}。
     *
     * The format is "{interface}:[version]"
     *
     * @return
     */
    public String getCompatibleColonSeparatedKey() {
        StringBuilder serviceNameBuilder = new StringBuilder();
        serviceNameBuilder.append(this.getServiceInterface());
        compatibleAppend(serviceNameBuilder, VERSION_KEY);
        compatibleAppend(serviceNameBuilder, GROUP_KEY);
        return serviceNameBuilder.toString();
    }

    /**
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param target 目标
     * @param parameterName 参数名称
     * @param first 首项
     */
    private void append(StringBuilder target, String parameterName, boolean first) {
        String parameterValue = this.getParameter(parameterName);
        if (!isBlank(parameterValue)) {
            if (!first) {
                target.append(':');
            }
            target.append(parameterValue);
        } else {
            target.append(':');
        }
    }

    /**
     * 其中读取参数的步骤交给 {@code getParameter}。
     *
     * @param target 目标
     * @param parameterName 参数名称
     */
    private void compatibleAppend(StringBuilder target, String parameterName) {
        String parameterValue = this.getParameter(parameterName);
        if (!isBlank(parameterValue)) {
            target.append(':');
            target.append(parameterValue);
        }
    }

    /**
     * 读取服务键。服务键有值时返回 {@code serviceKey}。
     *
     * The format of return value is '{group}/{interfaceName}:{version}'
     *
     * @return
     */
    public String getServiceKey() {
        if (serviceKey != null) {
            return serviceKey;
        }
        String inf = getServiceInterface();
        if (inf == null) {
            return null;
        }
        serviceKey = buildKey(inf, getGroup(), getVersion());
        return serviceKey;
    }

    /**
     * {@code StringUtils.isEmpty(getVersion())} 成立时返回 {@code getServiceInterface()}。
     * 其中读取版本的步骤交给 {@code getVersion}。
     *
     * Format : interface:version
     *
     * @return
     */
    public String getDisplayServiceKey() {
        if (StringUtils.isEmpty(getVersion())) {
            return getServiceInterface();
        }
        return getServiceInterface() + COLON_SEPARATOR + getVersion();
    }

    /**
     * 读取路径键。{@code inf}为空时返回 {@code null}。
     *
     * The format of return value is '{group}/{path/interfaceName}:{version}'
     *
     * @return
     */
    public String getPathKey() {
        String inf = StringUtils.isNotEmpty(getPath()) ? getPath() : getServiceInterface();
        if (inf == null) {
            return null;
        }
        return buildKey(inf, getGroup(), getVersion());
    }

    /**
     * 构造键。
     * 结果取自 {@code BaseServiceMetadata.buildServiceKey(path, group, version)}。
     *
     * @param path 路径
     * @param group 分组
     * @param version 版本
     */
    public static String buildKey(String path, String group, String version) {
        return BaseServiceMetadata.buildServiceKey(path, group, version);
    }

    /**
     * 读取带协议的服务键。带协议的服务键有值时返回 {@code protocolServiceKey}。
     *
     * @return 带协议的服务键
     */
    public String getProtocolServiceKey() {
        if (protocolServiceKey != null) {
            return protocolServiceKey;
        }
        this.protocolServiceKey = getServiceKey();
        /*
        Special treatment for urls begins with 'consumer://', that is, a consumer subscription url instance with no protocol specified.
        If protocol is specified on the consumer side, then this method will return as normal.
        */
        if (!CONSUMER.equals(getProtocol())) {
            this.protocolServiceKey += (GROUP_CHAR_SEPARATOR + getProtocol());
        }
        return protocolServiceKey;
    }

    /**
     * 结果取自 {@code buildString(true, false, false, true)}。
     */
    public String toServiceStringWithoutResolving() {
        return buildString(true, false, false, true);
    }

    /**
     * 转换为服务字符串。结果取自 {@code buildString(true, false, true, true)}。
     */
    public String toServiceString() {
        return buildString(true, false, true, true);
    }

    /**
     * 转换为服务字符串。结果取自 {@code buildString(true, true, true, true, parameters)}。
     *
     * @param parameters 参数集合
     */
    public String toServiceString(String... parameters) {
        return buildString(true, true, true, true, parameters);
    }

    /**
     * 读取服务名。结果取自 {@code getServiceInterface()}。
     *
     * @return 服务名
     */
    @Deprecated
    public String getServiceName() {
        return getServiceInterface();
    }

    /**
     * 读取服务接口。结果取自 {@code getParameter(INTERFACE_KEY, getPath())}。
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return getParameter(INTERFACE_KEY, getPath());
    }

    /**
     * 设置服务接口。结果取自 {@code addParameter(INTERFACE_KEY, service)}。
     *
     * @param service 服务
     * @return 本次操作得到的 URL
     */
    public URL setServiceInterface(String service) {
        return addParameter(INTERFACE_KEY, service);
    }

    /**
     * 读取整数参数。结果取自 {@code getParameter(key, 0)}。
     *
     * @see #getParameter(String, int)
     * @deprecated Replace to <code>getParameter(String, int)</code>
     * @param key 键
     * @return 整数参数
     */
    @Deprecated
    public int getIntParameter(String key) {
        return getParameter(key, 0);
    }

    /**
     * 读取整数参数。结果取自 {@code getParameter(key, defaultValue)}。
     *
     * @see #getParameter(String, int)
     * @deprecated Replace to <code>getParameter(String, int)</code>
     * @param key 键
     * @param defaultValue 缺省值
     * @return 整数参数
     */
    @Deprecated
    public int getIntParameter(String key, int defaultValue) {
        return getParameter(key, defaultValue);
    }

    /**
     * 结果取自 {@code getPositiveParameter(key, defaultValue)}。
     *
     * @see #getPositiveParameter(String, int)
     * @deprecated Replace to <code>getPositiveParameter(String, int)</code>
     * @param key 键
     * @param defaultValue 缺省值
     */
    @Deprecated
    public int getPositiveIntParameter(String key, int defaultValue) {
        return getPositiveParameter(key, defaultValue);
    }

    /**
     * 读取布尔值参数。判定条件为 {@code getParameter(key, false)}。
     *
     * @see #getParameter(String, boolean)
     * @deprecated Replace to <code>getParameter(String, boolean)</code>
     * @param key 键
     * @return 布尔值参数
     */
    @Deprecated
    public boolean getBooleanParameter(String key) {
        return getParameter(key, false);
    }

    /**
     * 读取布尔值参数。判定条件为 {@code getParameter(key, defaultValue)}。
     *
     * @see #getParameter(String, boolean)
     * @deprecated Replace to <code>getParameter(String, boolean)</code>
     * @param key 键
     * @param defaultValue 缺省值
     * @return 布尔值参数
     */
    @Deprecated
    public boolean getBooleanParameter(String key, boolean defaultValue) {
        return getParameter(key, defaultValue);
    }

    /**
     * 读取方法整数参数。结果取自 {@code getMethodParameter(method, key, 0)}。
     *
     * @see #getMethodParameter(String, String, int)
     * @deprecated Replace to <code>getMethodParameter(String, String, int)</code>
     * @param method 方法
     * @param key 键
     * @return 方法整数参数
     */
    @Deprecated
    public int getMethodIntParameter(String method, String key) {
        return getMethodParameter(method, key, 0);
    }

    /**
     * 读取方法整数参数。结果取自 {@code getMethodParameter(method, key, defaultValue)}。
     *
     * @see #getMethodParameter(String, String, int)
     * @deprecated Replace to <code>getMethodParameter(String, String, int)</code>
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法整数参数
     */
    @Deprecated
    public int getMethodIntParameter(String method, String key, int defaultValue) {
        return getMethodParameter(method, key, defaultValue);
    }

    /**
     * 结果取自 {@code getMethodPositiveParameter(method, key, defaultValue)}。
     *
     * @see #getMethodPositiveParameter(String, String, int)
     * @deprecated Replace to <code>getMethodPositiveParameter(String, String, int)</code>
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    @Deprecated
    public int getMethodPositiveIntParameter(String method, String key, int defaultValue) {
        return getMethodPositiveParameter(method, key, defaultValue);
    }

    /**
     * 读取方法布尔值参数。判定条件为 {@code getMethodParameter(method, key, false)}。
     *
     * @see #getMethodParameter(String, String, boolean)
     * @deprecated Replace to <code>getMethodParameter(String, String, boolean)</code>
     * @param method 方法
     * @param key 键
     * @return 方法布尔值参数
     */
    @Deprecated
    public boolean getMethodBooleanParameter(String method, String key) {
        return getMethodParameter(method, key, false);
    }

    /**
     * 读取方法布尔值参数。判定条件为 {@code getMethodParameter(method, key, defaultValue)}。
     *
     * @see #getMethodParameter(String, String, boolean)
     * @deprecated Replace to <code>getMethodParameter(String, String, boolean)</code>
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 方法布尔值参数
     */
    @Deprecated
    public boolean getMethodBooleanParameter(String method, String key, boolean defaultValue) {
        return getMethodParameter(method, key, defaultValue);
    }

    /**
     * 转换为配置。其中读取参数集合的步骤交给 {@code getParameters}。
     */
    public Configuration toConfiguration() {
        InmemoryConfiguration configuration = new InmemoryConfiguration();
        configuration.addProperties(getParameters());
        return configuration;
    }

    /** 保存 {@link #hashCode} 返回的值。 */
    private volatile int hashCodeCache = -1;

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        if (hashCodeCache == -1) {
            hashCodeCache = Objects.hash(urlAddress, urlParam);
        }
        return hashCodeCache;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof URL)) {
            return false;
        }
        URL other = (URL) obj;
        return Objects.equals(this.getUrlAddress(), other.getUrlAddress())
                && Objects.equals(this.getUrlParam(), other.getUrlParam());
    }

    /**
     * 写入方法参数。通过 {@code subParameter} 记录键值映射。
     *
     * @param method 方法
     * @param key 键
     * @param value 值
     * @param methodParameters 方法参数集合
     */
    public static void putMethodParameter(
            String method, String key, String value, Map<String, Map<String, String>> methodParameters) {
        Map<String, String> subParameter = methodParameters.computeIfAbsent(method, k -> new HashMap<>());
        subParameter.put(key, value);
    }

    /**
     * 新建URL。
     *
     * @param <T> 此方法使用的类型参数
     * @param urlAddress URL地址
     * @param urlParam URL参数
     */
    protected <T extends URL> T newURL(URLAddress urlAddress, URLParam urlParam) {
        return (T) new ServiceConfigURL(urlAddress, urlParam, attributes);
    }

    /* methods introduced for CompositeURL, CompositeURL must override to make the implementations meaningful */

    /**
     * 读取应用。
     *
     * @param defaultValue 缺省值
     * @return 应用
     */
    public String getApplication(String defaultValue) {
        String value = getApplication();
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取应用。结果取自 {@code getParameter(APPLICATION_KEY)}。
     *
     * @return 应用
     */
    public String getApplication() {
        return getParameter(APPLICATION_KEY);
    }

    /**
     * 读取远端应用。结果取自 {@code getParameter(REMOTE_APPLICATION_KEY)}。
     *
     * @return 远端应用
     */
    public String getRemoteApplication() {
        return getParameter(REMOTE_APPLICATION_KEY);
    }

    /**
     * 读取分组。结果取自 {@code getParameter(GROUP_KEY)}。
     *
     * @return 分组
     */
    public String getGroup() {
        return getParameter(GROUP_KEY);
    }

    /**
     * 读取分组。
     *
     * @param defaultValue 缺省值
     * @return 分组
     */
    public String getGroup(String defaultValue) {
        String value = getGroup();
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取版本。结果取自 {@code getParameter(VERSION_KEY)}。
     *
     * @return 版本
     */
    public String getVersion() {
        return getParameter(VERSION_KEY);
    }

    /**
     * 读取版本。
     *
     * @param defaultValue 缺省值
     * @return 版本
     */
    public String getVersion(String defaultValue) {
        String value = getVersion();
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 结果取自 {@code getParameter(key)}。
     *
     * @param key 键
     */
    public String getConcatenatedParameter(String key) {
        return getParameter(key);
    }

    /**
     * 返回路径中使用 {@code value} 作为结果。
     *
     * @param defaultValue 缺省值
     */
    public String getCategory(String defaultValue) {
        String value = getCategory();
        if (StringUtils.isEmpty(value)) {
            value = defaultValue;
        }
        return value;
    }

    /**
     * 相关处理委托给 {@code COMMA_SPLIT_PATTERN.split}。
     *
     * @param defaultValue 缺省值
     */
    public String[] getCategory(String[] defaultValue) {
        String value = getCategory();
        return StringUtils.isEmpty(value) ? defaultValue : COMMA_SPLIT_PATTERN.split(value);
    }

    /**
     * 结果取自 {@code getParameter(CATEGORY_KEY)}。
     */
    public String getCategory() {
        return getParameter(CATEGORY_KEY);
    }

    /**
     * 返回路径中使用 {@code StringUtils.isEmpty(value) ? defaultValue : value} 作为结果。
     *
     * @param defaultValue 缺省值
     */
    public String getSide(String defaultValue) {
        String value = getSide();
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 结果取自 {@code getParameter(SIDE_KEY)}。
     */
    public String getSide() {
        return getParameter(SIDE_KEY);
    }

    /* Service Config URL, START*/
    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, Object> getAttributes() {
        return attributes == null ? Collections.emptyMap() : attributes;
    }

    /**
     * 添加属性集合。相关处理委托给 {@code attributes.putAll}。
     *
     * @param attributeMap 属性映射表
     * @return 本次操作得到的 URL
     */
    public URL addAttributes(Map<String, Object> attributeMap) {
        if (attributeMap != null) {
            attributes.putAll(attributeMap);
        }
        return this;
    }

    /**
     * 读取属性。
     *
     * @param key 键
     * @return 属性
     */
    public Object getAttribute(String key) {
        return attributes == null ? null : attributes.get(key);
    }

    /**
     * 读取属性。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 属性
     */
    public Object getAttribute(String key, Object defaultValue) {
        Object val = attributes == null ? null : attributes.get(key);
        return val != null ? val : defaultValue;
    }

    /**
     * 写入属性。通过 {@code attributes} 记录键值映射。
     *
     * @param key 键
     * @param obj 对象
     * @return 本次操作得到的 URL
     */
    public URL putAttribute(String key, Object obj) {
        if (attributes == null) {
            this.attributes = new HashMap<>();
        }
        attributes.put(key, obj);
        return this;
    }

    /**
     * 移除属性。通过 {@code attributes} 移除相应条目。
     *
     * @param key 键
     * @return 本次操作得到的 URL
     */
    public URL removeAttribute(String key) {
        if (attributes != null) {
            attributes.remove(key);
        }
        return this;
    }

    /**
     * 检查当前对象是否包含属性。
     * 判定条件为 {@code attributes != null && attributes.containsKey(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasAttribute(String key) {
        return attributes != null && attributes.containsKey(key);
    }

    /* Service Config URL, END*/

    /**
     * {@code urlAddress == newURLAddress} 成立时返回 {@code this}。
     * 其中新建URL的步骤交给 {@link #newURL}。
     *
     * @return 本次操作得到的 URL
     */
    private URL returnURL(URLAddress newURLAddress) {
        if (urlAddress == newURLAddress) {
            return this;
        }
        return newURL(newURLAddress, urlParam);
    }

    /**
     * {@code urlParam == newURLParam} 成立时返回 {@code this}。
     * 其中新建URL的步骤交给 {@link #newURL}。
     *
     * @return 本次操作得到的 URL
     */
    private URL returnURL(URLParam newURLParam) {
        if (urlParam == newURLParam) {
            return this;
        }
        return newURL(urlAddress, newURLParam);
    }

    /* add service scope operations, see InstanceAddressURL */
    /**
     * 读取原始服务参数集合。结果取自 {@code getServiceParameters(service)}。
     *
     * @param service 服务
     * @return 原始服务参数集合
     */
    public Map<String, String> getOriginalServiceParameters(String service) {
        return getServiceParameters(service);
    }

    /**
     * 读取服务参数集合。结果取自 {@code getParameters()}。
     *
     * @param service 服务
     * @return 服务参数集合
     */
    public Map<String, String> getServiceParameters(String service) {
        return getParameters();
    }

    /**
     * 读取原始服务参数。结果取自 {@code this.getServiceParameter(service, key)}。
     *
     * @param service 服务
     * @param key 键
     * @return 原始服务参数
     */
    public String getOriginalServiceParameter(String service, String key) {
        return this.getServiceParameter(service, key);
    }

    /**
     * 读取服务参数。结果取自 {@code getParameter(key)}。
     *
     * @param service 服务
     * @param key 键
     * @return 服务参数
     */
    public String getServiceParameter(String service, String key) {
        return getParameter(key);
    }

    /**
     * 读取服务参数。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public String getServiceParameter(String service, String key, String defaultValue) {
        String value = getServiceParameter(service, key);
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取服务参数。结果取自 {@code getParameter(key, defaultValue)}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public int getServiceParameter(String service, String key, int defaultValue) {
        return getParameter(key, defaultValue);
    }

    /**
     * 读取服务参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public double getServiceParameter(String service, String key, double defaultValue) {
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Double.parseDouble(value);
    }

    /**
     * 读取服务参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public float getServiceParameter(String service, String key, float defaultValue) {
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Float.parseFloat(value);
    }

    /**
     * 读取服务参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public long getServiceParameter(String service, String key, long defaultValue) {
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Long.parseLong(value);
    }

    /**
     * 读取服务参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public short getServiceParameter(String service, String key, short defaultValue) {
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Short.parseShort(value);
    }

    /**
     * 读取服务参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public byte getServiceParameter(String service, String key, byte defaultValue) {
        String value = getServiceParameter(service, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Byte.parseByte(value);
    }

    /**
     * 读取服务参数。相关处理委托给 {@code value.charAt}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public char getServiceParameter(String service, String key, char defaultValue) {
        String value = getServiceParameter(service, key);
        return StringUtils.isEmpty(value) ? defaultValue : value.charAt(0);
    }

    /**
     * 读取服务参数。相关处理委托给 {@code Boolean.parseBoolean}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务参数
     */
    public boolean getServiceParameter(String service, String key, boolean defaultValue) {
        String value = getServiceParameter(service, key);
        return StringUtils.isEmpty(value) ? defaultValue : Boolean.parseBoolean(value);
    }

    /**
     * 检查当前对象是否包含服务参数。其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasServiceParameter(String service, String key) {
        String value = getServiceParameter(service, key);
        return StringUtils.isNotEmpty(value);
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public float getPositiveServiceParameter(String service, String key, float defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        float value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public double getPositiveServiceParameter(String service, String key, double defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        double value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public long getPositiveServiceParameter(String service, String key, long defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        long value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public int getPositiveServiceParameter(String service, String key, int defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        int value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public short getPositiveServiceParameter(String service, String key, short defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        short value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * {@code defaultValue <= 0} 成立时抛出 {@code IllegalArgumentException}。
     * 其中读取服务参数的步骤交给 {@code getServiceParameter}。
     *
     * @param service 服务
     * @param key 键
     * @param defaultValue 缺省值
     */
    public byte getPositiveServiceParameter(String service, String key, byte defaultValue) {
        if (defaultValue <= 0) {
            throw new IllegalArgumentException("defaultValue <= 0");
        }
        byte value = getServiceParameter(service, key, defaultValue);
        return value <= 0 ? defaultValue : value;
    }

    /**
     * 结果取自 {@code URL.decode(getServiceMethodParameter(service, method, key))}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     */
    public String getServiceMethodParameterAndDecoded(String service, String method, String key) {
        return URL.decode(getServiceMethodParameter(service, method, key));
    }

    /**
     * 结果取自 {@code URL.decode(getServiceMethodParameter(service, method, key, defaultValue))}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     */
    public String getServiceMethodParameterAndDecoded(String service, String method, String key, String defaultValue) {
        return URL.decode(getServiceMethodParameter(service, method, key, defaultValue));
    }

    /**
     * 结果取自 {@code getMethodParameterStrict(method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     */
    public String getServiceMethodParameterStrict(String service, String method, String key) {
        return getMethodParameterStrict(method, key);
    }

    /**
     * 读取服务方法参数。结果取自 {@code getMethodParameter(method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @return 服务方法参数
     */
    public String getServiceMethodParameter(String service, String method, String key) {
        return getMethodParameter(method, key);
    }

    /**
     * 读取服务方法参数。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public String getServiceMethodParameter(String service, String method, String key, String defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        return StringUtils.isEmpty(value) ? defaultValue : value;
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public double getServiceMethodParameter(String service, String method, String key, double defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Double.parseDouble(value);
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public float getServiceMethodParameter(String service, String method, String key, float defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Float.parseFloat(value);
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public long getServiceMethodParameter(String service, String method, String key, long defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Long.parseLong(value);
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public int getServiceMethodParameter(String service, String method, String key, int defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public short getServiceMethodParameter(String service, String method, String key, short defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Short.parseShort(value);
    }

    /**
     * 读取服务方法参数。{@code StringUtils.isEmpty(value)} 成立时返回 {@code defaultValue}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @param defaultValue 缺省值
     * @return 服务方法参数
     */
    public byte getServiceMethodParameter(String service, String method, String key, byte defaultValue) {
        String value = getServiceMethodParameter(service, method, key);
        if (StringUtils.isEmpty(value)) {
            return defaultValue;
        }
        return Byte.parseByte(value);
    }

    /**
     * 检查当前对象是否包含服务方法参数。判定条件为 {@code hasMethodParameter(method, key)}。
     *
     * @param service 服务
     * @param method 方法
     * @param key 键
     * @return 条件是否成立
     */
    public boolean hasServiceMethodParameter(String service, String method, String key) {
        return hasMethodParameter(method, key);
    }

    /**
     * 检查当前对象是否包含服务方法参数。判定条件为 {@code hasMethodParameter(method)}。
     *
     * @param service 服务
     * @param method 方法
     * @return 条件是否成立
     */
    public boolean hasServiceMethodParameter(String service, String method) {
        return hasMethodParameter(method);
    }

    /**
     * 结果取自 {@code returnURL(URLPlainParam.toURLPlainParam(urlParam))}。
     *
     * @return 本次操作得到的 URL
     */
    public URL toSerializableURL() {
        return returnURL(URLPlainParam.toURLPlainParam(urlParam));
    }
}
