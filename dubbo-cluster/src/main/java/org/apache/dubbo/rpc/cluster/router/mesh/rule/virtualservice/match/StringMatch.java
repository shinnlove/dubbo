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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

import static org.apache.dubbo.common.constants.CommonConstants.ANY_VALUE;

/**
 * 保存服务网格路由规则所需的{@code exact}、前缀、{@code regex}。
 */
public class StringMatch {
    /** 由 {@link #setExact} 更新，{@link #getExact} 读取。 */
    private String exact;

    /** 前缀。由 {@link #setPrefix} 更新，{@link #getPrefix} 读取。 */
    private String prefix;

    /** 由 {@link #setRegex} 更新，{@link #getRegex} 读取。 */
    private String regex;

    /** 由 {@link #setNoempty} 更新，{@link #getNoempty} 读取。 */
    private String noempty;

    /** 空值。由 {@link #setEmpty} 更新，{@link #getEmpty} 读取。 */
    private String empty;

    /** 由 {@link #setWildcard} 更新，{@link #getWildcard} 读取。 */
    private String wildcard;

    /**
     * 返回字段 {@code exact}。
     */
    public String getExact() {
        return exact;
    }

    /**
     * 将 {@code exact} 保存到字段 {@code exact}。
     */
    public void setExact(String exact) {
        this.exact = exact;
    }

    /**
     * 读取前缀。
     *
     * @return 前缀
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * 设置前缀。
     *
     * @param prefix 前缀
     */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    /**
     * 返回字段 {@code regex}。
     */
    public String getRegex() {
        return regex;
    }

    /**
     * 将 {@code regex} 保存到字段 {@code regex}。
     */
    public void setRegex(String regex) {
        this.regex = regex;
    }

    /**
     * 返回字段 {@code noempty}。
     */
    public String getNoempty() {
        return noempty;
    }

    /**
     * 将 {@code noempty} 保存到字段 {@code noempty}。
     */
    public void setNoempty(String noempty) {
        this.noempty = noempty;
    }

    /**
     * 读取空值。
     *
     * @return 空值
     */
    public String getEmpty() {
        return empty;
    }

    /**
     * 设置空值。
     *
     * @param empty 空值
     */
    public void setEmpty(String empty) {
        this.empty = empty;
    }

    /**
     * 返回字段 {@code wildcard}。
     */
    public String getWildcard() {
        return wildcard;
    }

    /**
     * 将 {@code wildcard} 保存到字段 {@code wildcard}。
     */
    public void setWildcard(String wildcard) {
        this.wildcard = wildcard;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code getExact() != null && input != null} 成立时返回 {@code input.equals(getExact())}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(String input) {
        if (getExact() != null && input != null) {
            return input.equals(getExact());
        } else if (getPrefix() != null && input != null) {
            return input.startsWith(getPrefix());
        } else if (getRegex() != null && input != null) {
            return input.matches(getRegex());
        } else if (getWildcard() != null && input != null) {
            // only supports "*"
            return input.equals(getWildcard()) || ANY_VALUE.equals(getWildcard());
        } else if (getEmpty() != null) {
            return input == null || "".equals(input);
        } else if (getNoempty() != null) {
            return input != null && input.length() > 0;
        } else {
            return false;
        }
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "StringMatch{" + "exact='"
                + exact + '\'' + ", prefix='"
                + prefix + '\'' + ", regex='"
                + regex + '\'' + ", noempty='"
                + noempty + '\'' + ", empty='"
                + empty + '\'' + '}';
    }
}
