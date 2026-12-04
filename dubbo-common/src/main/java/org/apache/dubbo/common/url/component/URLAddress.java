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

import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Objects;

import static org.apache.dubbo.common.constants.CommonConstants.PATH_SEPARATOR;

/**
 * Dubbo URL 参数模型中的 {@code URLAddress}。承接 {@code Serializable} 的约定。
 * 主要处理入口为 {@code parse}。
 */
public class URLAddress implements Serializable {
    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1985165475234910535L;

    /** 主机名。保存 {@link #getHost} 返回的值。 */
    protected String host;

    /** 端口。保存 {@link #getPort} 返回的值。 */
    protected int port;

    // cache
    /** 原始内容地址。保存 {@code getAddress} 返回的值。 */
    protected transient String rawAddress;

    /** 时间戳。由 {@link #setTimestamp} 更新，{@link #getTimestamp} 读取。 */
    protected transient long timestamp;

    /**
     * 沿用本类的构造流程，以 {@code host, port, null} 作为委托参数。
     *
     * @param host 主机名
     * @param port 端口
     */
    public URLAddress(String host, int port) {
        this(host, port, null);
    }

    /**
     * 构造时保存主机名、端口、原始内容地址。
     *
     * @param host 主机名
     * @param port 端口
     * @param rawAddress 原始内容地址
     */
    public URLAddress(String host, int port, String rawAddress) {
        this.host = host;
        port = Math.max(port, 0);
        this.port = port;

        this.rawAddress = rawAddress;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 读取协议。该实现固定返回 {@code ""}。
     *
     * @return 协议
     */
    public String getProtocol() {
        return "";
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @param protocol 协议
     */
    public URLAddress setProtocol(String protocol) {
        return this;
    }

    /**
     * 该实现固定返回 {@code ""}。
     */
    public String getUsername() {
        return "";
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    public URLAddress setUsername(String username) {
        return this;
    }

    /**
     * 该实现固定返回 {@code ""}。
     */
    public String getPassword() {
        return "";
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    public URLAddress setPassword(String password) {
        return this;
    }

    /**
     * 读取路径。该实现固定返回 {@code ""}。
     *
     * @return 路径
     */
    public String getPath() {
        return "";
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @param path 路径
     */
    public URLAddress setPath(String path) {
        return this;
    }

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    public String getHost() {
        return host;
    }

    /**
     * 新建并返回 {@code URLAddress}。设置主机名。
     *
     * @param host 主机名
     */
    public URLAddress setHost(String host) {
        return new URLAddress(host, port, null);
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 新建并返回 {@code URLAddress}。设置端口。
     *
     * @param port 端口
     */
    public URLAddress setPort(int port) {
        return new URLAddress(host, port, null);
    }

    /**
     * 读取地址。其中读取主机名的步骤交给 {@link #getHost}。
     *
     * @return 地址
     */
    public String getAddress() {
        if (rawAddress == null) {
            rawAddress = getAddress(getHost(), getPort());
        }
        return rawAddress;
    }

    /**
     * 新建并返回 {@code URLAddress}。设置地址。
     *
     * @param host 主机名
     * @param port 端口
     */
    public URLAddress setAddress(String host, int port) {
        return new URLAddress(host, port, rawAddress);
    }

    /**
     * 结果取自 {@code NetUtils.getIpByHost(getHost())}。
     */
    public String getIp() {
        return NetUtils.getIpByHost(getHost());
    }

    /**
     * 读取原始内容地址。
     *
     * @return 原始内容地址
     */
    public String getRawAddress() {
        return rawAddress;
    }

    /**
     * 读取地址。
     *
     * @param host 主机名
     * @param port 端口
     * @return 地址
     */
    protected String getAddress(String host, int port) {
        return port <= 0 ? host : host + ':' + port;
    }

    /**
     * 读取时间戳。
     *
     * @return 时间戳
     */
    public long getTimestamp() {
        return timestamp;
    }

    /**
     * 设置时间戳。
     *
     * @param timestamp 时间戳
     */
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return host.hashCode() * 31 + port;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof URLAddress)) return false;
        URLAddress that = (URLAddress) obj;
        return Objects.equals(this.getProtocol(), that.getProtocol())
                && Objects.equals(this.getUsername(), that.getUsername())
                && Objects.equals(this.getPassword(), that.getPassword())
                && Objects.equals(this.getPath(), that.getPath())
                && Objects.equals(this.getHost(), that.getHost())
                && Objects.equals(this.getPort(), that.getPort());
    }

    /**
     * 转换为字符串。原始内容地址有值时返回 {@code rawAddress}。
     */
    @Override
    public String toString() {
        if (rawAddress != null) {
            return rawAddress;
        }

        StringBuilder buf = new StringBuilder();
        if (StringUtils.isNotEmpty(host)) {
            buf.append(host);
            if (port > 0) {
                buf.append(':');
                buf.append(port);
            }
        }
        return buf.toString();
    }

    /**
     * 其中创建路径URL地址的步骤交给 {@link #createPathURLAddress}。
     *
     * @param rawAddress 原始内容地址
     * @param defaultProtocol 默认协议
     */
    public static URLAddress parse(String rawAddress, String defaultProtocol, boolean encoded) {
        try {
            String decodeStr = rawAddress;
            if (encoded) {
                decodeStr = URLDecoder.decode(rawAddress, "UTF-8");
            }

            boolean isPathAddress = decodeStr.contains(PATH_SEPARATOR);
            if (isPathAddress) {
                return createPathURLAddress(decodeStr, rawAddress, defaultProtocol);
            }
            return createURLAddress(decodeStr, rawAddress, defaultProtocol);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * 创建URL地址。相关处理委托给 {@code decodeStr.lastIndexOf}。
     *
     * @param rawAddress 原始内容地址
     * @param defaultProtocol 默认协议
     */
    private static URLAddress createURLAddress(String decodeStr, String rawAddress, String defaultProtocol) {
        String host = null;
        int port = 0;

        int i = decodeStr.lastIndexOf(':');
        if (i >= 0 && i < decodeStr.length() - 1) {
            if (decodeStr.lastIndexOf('%') > i) {
                // ipv6 address with scope id
                // e.g. fe80:0:0:0:894:aeec:f37d:23e1%en0
                // see https://howdoesinternetwork.com/2013/ipv6-zone-id
                // ignore
            } else {
                port = Integer.parseInt(decodeStr.substring(i + 1));
                host = decodeStr.substring(0, i);
            }
        } else {
            host = decodeStr;
        }

        return new URLAddress(host, port, rawAddress);
    }

    /**
     * 创建路径URL地址。相关处理委托给 {@code decodeStr.indexOf}。
     *
     * @param rawAddress 原始内容地址
     * @param defaultProtocol 默认协议
     */
    private static PathURLAddress createPathURLAddress(String decodeStr, String rawAddress, String defaultProtocol) {
        String protocol = defaultProtocol;
        String path = null, username = null, password = null, host = null;
        int port = 0;
        int i = decodeStr.indexOf("://");
        if (i >= 0) {
            if (i == 0) {
                throw new IllegalStateException("url missing protocol: \"" + decodeStr + "\"");
            }
            protocol = decodeStr.substring(0, i);
            decodeStr = decodeStr.substring(i + 3);
        } else {
            // case: file:/path/to/file.txt
            i = decodeStr.indexOf(":/");
            if (i >= 0) {
                if (i == 0) {
                    throw new IllegalStateException("url missing protocol: \"" + decodeStr + "\"");
                }
                protocol = decodeStr.substring(0, i);
                decodeStr = decodeStr.substring(i + 1);
            }
        }

        i = decodeStr.indexOf('/');
        if (i >= 0) {
            path = decodeStr.substring(i + 1);
            decodeStr = decodeStr.substring(0, i);
        }
        i = decodeStr.lastIndexOf('@');
        if (i >= 0) {
            username = decodeStr.substring(0, i);
            int j = username.indexOf(':');
            if (j >= 0) {
                password = username.substring(j + 1);
                username = username.substring(0, j);
            }
            decodeStr = decodeStr.substring(i + 1);
        }
        i = decodeStr.lastIndexOf(':');
        if (i >= 0 && i < decodeStr.length() - 1) {
            if (decodeStr.lastIndexOf('%') > i) {
                // ipv6 address with scope id
                // e.g. fe80:0:0:0:894:aeec:f37d:23e1%en0
                // see https://howdoesinternetwork.com/2013/ipv6-zone-id
                // ignore
            } else {
                port = Integer.parseInt(decodeStr.substring(i + 1));
                host = decodeStr.substring(0, i);
            }
        }

        // check cache
        protocol = URLItemCache.intern(protocol);
        path = URLItemCache.checkPath(path);

        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }
}
