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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.StringUtils;

/**
 * 保存HTTP 消息与传输所需的名称、值、{@code domain}。
 */
public final class HttpCookie {

    /** 名称。保存 {@link #name} 返回的值。 */
    private final String name;

    /** 值。由 {@link #setValue} 更新，{@link #value} 读取。 */
    private String value;

    /** 由 {@link #setDomain} 更新，{@link #domain} 读取。 */
    private String domain;

    /** 路径。由 {@link #setPath} 更新，{@link #path} 读取。 */
    private String path;

    /** 由 {@link #setMaxAge} 更新，{@link #maxAge} 读取。 */
    private long maxAge = Long.MIN_VALUE;

    /** 由 {@link #setSecure} 更新，{@link #secure} 读取。 */
    private boolean secure;

    /** 由 {@link #setHttpOnly} 更新，{@link #httpOnly} 读取。 */
    private boolean httpOnly;

    /** 由 {@link #setSameSite} 更新，{@link #sameSite} 读取。 */
    private String sameSite;

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     * @param value 值
     */
    public HttpCookie(String name, String value) {
        name = StringUtils.trim(name);
        Assert.notEmptyString(name, "name is required");
        this.name = name;
        setValue(value);
    }

    /**
     * 读取名称。
     */
    public String name() {
        return name;
    }

    /**
     * 读取值。
     */
    public String value() {
        return value;
    }

    /**
     * 设置值。
     *
     * @param value 值
     */
    public void setValue(String value) {
        Assert.notNull(name, "value can not be null");
        this.value = value;
    }

    /**
     * 返回字段 {@code domain}。
     */
    public String domain() {
        return domain;
    }

    /**
     * 将 {@code domain} 保存到字段 {@code domain}。
     */
    public void setDomain(String domain) {
        this.domain = domain;
    }

    /**
     * 读取路径。
     */
    public String path() {
        return path;
    }

    /**
     * 设置路径。
     *
     * @param path 路径
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * 返回字段 {@code maxAge}。
     */
    public long maxAge() {
        return maxAge;
    }

    /**
     * 将 {@code maxAge} 保存到字段 {@code maxAge}。
     */
    public void setMaxAge(long maxAge) {
        this.maxAge = maxAge;
    }

    /**
     * 返回字段 {@code secure}。
     *
     * @return 条件是否成立
     */
    public boolean secure() {
        return secure;
    }

    /**
     * 将 {@code secure} 保存到字段 {@code secure}。
     */
    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    /**
     * 返回字段 {@code httpOnly}。
     *
     * @return 条件是否成立
     */
    public boolean httpOnly() {
        return httpOnly;
    }

    /**
     * 将 {@code httpOnly} 保存到字段 {@code httpOnly}。
     */
    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    /**
     * 返回字段 {@code sameSite}。
     */
    public String sameSite() {
        return sameSite;
    }

    /**
     * 将 {@code sameSite} 保存到字段 {@code sameSite}。
     */
    public void setSameSite(String sameSite) {
        this.sameSite = sameSite;
    }

    /**
     * 转换为字符串。相关处理委托给 {@code buf.append}。
     */
    public String toString() {
        StringBuilder buf = new StringBuilder(name).append('=').append(value);
        if (domain != null) {
            buf.append(", domain=").append(domain);
        }
        if (path != null) {
            buf.append(", path=").append(path);
        }
        if (maxAge >= 0) {
            buf.append(", maxAge=").append(maxAge).append('s');
        }
        if (secure) {
            buf.append(", secure");
        }
        if (httpOnly) {
            buf.append(", HTTPOnly");
        }
        if (sameSite != null) {
            buf.append(", SameSite=").append(sameSite);
        }
        return buf.toString();
    }
}
