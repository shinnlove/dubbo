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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.StringUtils;

import java.net.UnknownHostException;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.CommonConstants.ANY_VALUE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_EXEC_CONDITION_ROUTER;
import static org.apache.dubbo.common.utils.NetUtils.matchIpExpression;
import static org.apache.dubbo.common.utils.UrlUtils.isMatchGlobPattern;

/**
 * 保存服务网格路由规则所需的{@code wildcard}、{@code cird}、{@code exact}。
 */
public class AddressMatch {
    /** 记录 AddressMatch 的运行日志。 */
    public static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AddressMatch.class);

    /** 由 {@link #setWildcard} 更新，{@link #getWildcard} 读取。 */
    private String wildcard;

    /** 由 {@link #setCird} 更新，{@link #getCird} 读取。 */
    private String cird;

    /** 由 {@link #setExact} 更新，{@link #getExact} 读取。 */
    private String exact;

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
     * 返回字段 {@code cird}。
     */
    public String getCird() {
        return cird;
    }

    /**
     * 将 {@code cird} 保存到字段 {@code cird}。
     */
    public void setCird(String cird) {
        this.cird = cird;
    }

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
     * 判断匹配条件是否成立。
     * {@code getExact() != null && input != null} 成立时返回 {@code input.equals(getExact())}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(String input) {
        if (getCird() != null && input != null) {
            try {
                return input.equals(getCird()) || matchCird(input);
            } catch (UnknownHostException e) {
                logger.error(
                        CLUSTER_FAILED_EXEC_CONDITION_ROUTER,
                        "Executing routing rule match expression error.",
                        "",
                        String.format(
                                "Error trying to match cird formatted address %s with input %s in AddressMatch.",
                                getCird(), input),
                        e);
            }
        }
        if (getWildcard() != null && input != null) {
            if (ANYHOST_VALUE.equals(getWildcard()) || ANY_VALUE.equals(getWildcard())) {
                return true;
            }
            // FIXME
            return isMatchGlobPattern(getWildcard(), input);
        }
        if (getExact() != null && input != null) {
            return input.equals(getExact());
        }
        return false;
    }

    /**
     * 内部调用 {@link #getCird}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    private boolean matchCird(String input) throws UnknownHostException {
        String host = input;
        int port = 0;
        int colonIndex = input.indexOf(':');
        if (colonIndex > 0 && colonIndex == input.lastIndexOf(':')) {
            host = input.substring(0, colonIndex);
            port = StringUtils.parseInteger(input.substring(colonIndex + 1));
        }
        return matchIpExpression(getCird(), host, port);
    }
}
