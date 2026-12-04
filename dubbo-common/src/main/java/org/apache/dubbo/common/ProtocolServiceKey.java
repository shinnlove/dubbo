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

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Objects;

/**
 * Dubbo 公共组件中的 {@code ProtocolServiceKey}。
 * 承接 {@link org.apache.dubbo.common.ServiceKey} 的约定。
 */
public class ProtocolServiceKey extends ServiceKey {
    /** 协议。保存 {@link #getProtocol} 返回的值。 */
    private final String protocol;

    /**
     * 构造时保存协议。
     *
     * @param interfaceName 接口全名
     * @param version 版本
     * @param group 分组
     * @param protocol 协议
     */
    public ProtocolServiceKey(String interfaceName, String version, String group, String protocol) {
        super(interfaceName, version, group);
        this.protocol = protocol;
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
     * 读取服务键字符串。结果取自 {@code super.toString()}。
     *
     * @return 服务键字符串
     */
    public String getServiceKeyString() {
        return super.toString();
    }

    /**
     * {@code !super.equals(protocolServiceKey)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code protocolServiceKey.getProtocol}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @return 条件是否成立
     */
    public boolean isSameWith(ProtocolServiceKey protocolServiceKey) {
        // interface version group should be the same
        if (!super.equals(protocolServiceKey)) {
            return false;
        }

        // origin protocol is *, can not match any protocol
        if (CommonConstants.ANY_VALUE.equals(protocol)) {
            return false;
        }

        // origin protocol is null, can match any protocol
        if (StringUtils.isEmpty(protocol) || StringUtils.isEmpty(protocolServiceKey.getProtocol())) {
            return true;
        }

        // origin protocol is not *, match itself
        return Objects.equals(protocol, protocolServiceKey.getProtocol());
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @see org.apache.dubbo.common.ServiceKey#equals
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        ProtocolServiceKey that = (ProtocolServiceKey) o;
        return Objects.equals(protocol, that.protocol);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code Objects.hash(super.hashCode(), protocol)}。
     *
     * @see org.apache.dubbo.common.ServiceKey#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), protocol);
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.common.ServiceKey#toString
     */
    @Override
    public String toString() {
        return super.toString() + CommonConstants.GROUP_CHAR_SEPARATOR + protocol;
    }

    /**
     * Dubbo 公共组件中的 {@code Matcher}。可从 {@code isMatch} 查看具体处理。
     */
    public static class Matcher {
        /**
         * 判断匹配条件是否成立。
         * {@code !ServiceKey.Matcher.isMatch(rule, target)} 成立时返回 {@code false}。
         *
         * @param rule 规则
         * @param target 目标
         * @return 条件是否成立
         */
        public static boolean isMatch(ProtocolServiceKey rule, ProtocolServiceKey target) {
            // 1. 2. 3. match interface / version / group
            if (!ServiceKey.Matcher.isMatch(rule, target)) {
                return false;
            }

            // 4.match protocol
            // 4.1. if rule protocol is *, match all
            if (!CommonConstants.ANY_VALUE.equals(rule.getProtocol())) {
                // 4.2. if rule protocol is null, match all
                if (StringUtils.isNotEmpty(rule.getProtocol())) {
                    // 4.3. if rule protocol contains ',', split and match each
                    if (rule.getProtocol().contains(CommonConstants.COMMA_SEPARATOR)) {
                        String[] protocols = rule.getProtocol().split("\\" + CommonConstants.COMMA_SEPARATOR, -1);
                        boolean match = false;
                        for (String protocol : protocols) {
                            protocol = protocol.trim();
                            if (StringUtils.isEmpty(protocol) && StringUtils.isEmpty(target.getProtocol())) {
                                match = true;
                                break;
                            } else if (protocol.equals(target.getProtocol())) {
                                match = true;
                                break;
                            }
                        }
                        if (!match) {
                            return false;
                        }
                    }
                    // 4.3. if rule protocol is not contains ',', match directly
                    else if (!Objects.equals(rule.getProtocol(), target.getProtocol())) {
                        return false;
                    }
                }
            }
            return true;
        }
    }
}
