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

import java.util.Objects;

/**
 * Dubbo URL 参数模型中的 {@code PathURLAddress}。
 * 承接 {@link org.apache.dubbo.common.url.component.URLAddress} 的约定。
 */
public class PathURLAddress extends URLAddress {
    /** 协议。保存 {@link #getProtocol} 返回的值。 */
    private String protocol;

    /** 保存 {@link #getUsername} 返回的值。 */
    private String username;

    /** 保存 {@link #getPassword} 返回的值。 */
    private String password;

    /** 路径。保存 {@link #getPath} 返回的值。 */
    private String path;

    /** 地址。保存 {@link #getAddress} 返回的值。 */
    private transient String address;

    /** 保存 {@link #getIp} 返回的值。 */
    private transient String ip;

    /**
     * 沿用本类的构造流程，以 {@code protocol, username, password, path, host, port, null} 作为委托参数。
     */
    public PathURLAddress(String protocol, String username, String password, String path, String host, int port) {
        this(protocol, username, password, path, host, port, null);
    }

    /**
     * 构造时保存协议、{@code username}、{@code password}。
     */
    public PathURLAddress(
            String protocol, String username, String password, String path, String host, int port, String rawAddress) {
        super(host, port, rawAddress);

        this.protocol = protocol;
        this.username = username;
        this.password = password;

        // trim the beginning "/"
        while (path != null && path.startsWith("/")) {
            path = path.substring(1);
        }
        if (path != null) {
            path = path.intern();
        }
        this.path = path;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public String getProtocol() {
        return protocol;
    }

    /**
     * 新建并返回 {@code PathURLAddress}。设置协议。
     *
     * @param protocol 协议
     */
    public URLAddress setProtocol(String protocol) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 返回字段 {@code username}。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 新建并返回 {@code PathURLAddress}。
     */
    public URLAddress setUsername(String username) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 返回字段 {@code password}。
     */
    public String getPassword() {
        return password;
    }

    /**
     * 新建并返回 {@code PathURLAddress}。
     */
    public PathURLAddress setPassword(String password) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 读取路径。
     *
     * @return 路径
     */
    public String getPath() {
        return path;
    }

    /**
     * 新建并返回 {@code PathURLAddress}。设置路径。
     *
     * @param path 路径
     */
    public PathURLAddress setPath(String path) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 新建并返回 {@code PathURLAddress}。设置主机名。
     *
     * @param host 主机名
     * @see org.apache.dubbo.common.url.component.URLAddress#setHost
     */
    @Override
    public URLAddress setHost(String host) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 新建并返回 {@code PathURLAddress}。设置端口。
     *
     * @param port 端口
     * @see org.apache.dubbo.common.url.component.URLAddress#setPort
     */
    @Override
    public URLAddress setPort(int port) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 新建并返回 {@code PathURLAddress}。设置地址。
     *
     * @param host 主机名
     * @param port 端口
     * @see org.apache.dubbo.common.url.component.URLAddress#setAddress
     */
    @Override
    public URLAddress setAddress(String host, int port) {
        return new PathURLAddress(protocol, username, password, path, host, port, rawAddress);
    }

    /**
     * 读取地址。
     *
     * @return 地址
     */
    public String getAddress() {
        if (address == null) {
            address = getAddress(getHost(), getPort());
        }
        return address;
    }

    /**
     * 相关处理委托给 {@code NetUtils.getIpByHost}。
     *
     * Fetch IP address for this URL.
     * <p>
     * Pls. note that IP should be used instead of Host when to compare with socket's address or to search in a map
     * which use address as its key.
     *
     * @return ip in string format
     */
    public String getIp() {
        if (ip == null) {
            ip = NetUtils.getIpByHost(getHost());
        }
        return ip;
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(protocol, username, password, path, host, port)}。
     *
     * @see org.apache.dubbo.common.url.component.URLAddress#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(protocol, username, password, path, host, port);
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param obj 对象
     * @see org.apache.dubbo.common.url.component.URLAddress#equals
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
     *
     * @see org.apache.dubbo.common.url.component.URLAddress#toString
     */
    @Override
    public String toString() {
        if (rawAddress != null) {
            return rawAddress;
        }

        StringBuilder buf = new StringBuilder();
        if (StringUtils.isNotEmpty(protocol)) {
            buf.append(protocol);
            buf.append("://");
        }
        //
        //        if (StringUtils.isNotEmpty(username)) {
        //            buf.append(username);
        //            if (StringUtils.isNotEmpty(password)) {
        //                buf.append(":");
        //                buf.append(password);
        //            }
        //            buf.append("@");
        //        }

        if (StringUtils.isNotEmpty(host)) {
            buf.append(host);
            if (port > 0) {
                buf.append(':');
                buf.append(port);
            }
        }

        if (StringUtils.isNotEmpty(path)) {
            buf.append('/');
            buf.append(path);
        }

        return buf.toString();
    }
}
