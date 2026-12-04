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
package org.apache.dubbo.qos.api;

import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.function.Predicate;

/**
 * 保存QoS 管理命令所需的{@code welcome}、{@code acceptForeignIp}、{@code acceptForeignIpWhitelist}。
 * 相关操作从 {@code buildPredicate} 进入。
 */
public class QosConfiguration {
    /** 保存 {@link #getWelcome} 返回的值。 */
    private String welcome;

    /** 保存 {@link #isAcceptForeignIp} 返回的值。 */
    private boolean acceptForeignIp;

    // the whitelist of foreign IP when acceptForeignIp = false, the delimiter is colon(,)
    // support specific ip and an ip range from CIDR specification
    /** 保存 {@link #getAcceptForeignIpWhitelist} 返回的值。 */
    private String acceptForeignIpWhitelist;

    /** 保存 {@link #getAcceptForeignIpWhitelistPredicate} 返回的值。 */
    private Predicate<String> acceptForeignIpWhitelistPredicate;

    // this permission level for anonymous access, it will ignore the acceptForeignIp and acceptForeignIpWhitelist
    // configurations
    // Access permission depends on the config anonymousAccessPermissionLevel and the cmd required permission level
    // the default value is Cmd.PermissionLevel.PUBLIC, can only access PUBLIC level cmd
    /** 保存 {@link #getAnonymousAccessPermissionLevel} 返回的值。 */
    private PermissionLevel anonymousAccessPermissionLevel = PermissionLevel.PUBLIC;

    // the allow commands for anonymous access, the delimiter is colon(,)
    /** 保存 {@link #getAnonymousAllowCommands} 返回的值。 */
    private String anonymousAllowCommands;

    private QosConfiguration() {}

    /**
     * 使用构建器 创建 {@code QosConfiguration}。
     *
     * @param builder 构建器
     */
    public QosConfiguration(Builder builder) {
        this.welcome = builder.getWelcome();
        this.acceptForeignIp = builder.isAcceptForeignIp();
        this.acceptForeignIpWhitelist = builder.getAcceptForeignIpWhitelist();
        this.anonymousAccessPermissionLevel = builder.getAnonymousAccessPermissionLevel();
        this.anonymousAllowCommands = builder.getAnonymousAllowCommands();
        buildPredicate();
    }

    /**
     * 相关处理委托给 {@code acceptForeignIpWhitelist.split}。
     */
    private void buildPredicate() {
        if (StringUtils.isNotEmpty(acceptForeignIpWhitelist)) {
            this.acceptForeignIpWhitelistPredicate = Arrays.stream(acceptForeignIpWhitelist.split(","))
                    .map(String::trim)
                    .filter(StringUtils::isNotEmpty)
                    .map(foreignIpPattern -> (Predicate<String>) foreignIp -> {
                        try {
                            // hard code port to -1
                            return NetUtils.matchIpExpression(foreignIpPattern, foreignIp, -1);
                        } catch (UnknownHostException ignore) {
                            // ignore illegal CIDR specification
                        }
                        return false;
                    })
                    .reduce(Predicate::or)
                    .orElse(s -> false);
        } else {
            this.acceptForeignIpWhitelistPredicate = foreignIp -> false;
        }
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code PermissionLevel.NONE != anonymousAccessPermissionLevel}。
     *
     * @return 条件是否成立
     */
    public boolean isAllowAnonymousAccess() {
        return PermissionLevel.NONE != anonymousAccessPermissionLevel;
    }

    /**
     * 返回字段 {@code welcome}。
     */
    public String getWelcome() {
        return welcome;
    }

    /**
     * 返回字段 {@code anonymousAccessPermissionLevel}。
     */
    public PermissionLevel getAnonymousAccessPermissionLevel() {
        return anonymousAccessPermissionLevel;
    }

    /**
     * 返回字段 {@code acceptForeignIpWhitelist}。
     */
    public String getAcceptForeignIpWhitelist() {
        return acceptForeignIpWhitelist;
    }

    /**
     * 返回字段 {@code acceptForeignIpWhitelistPredicate}。
     */
    public Predicate<String> getAcceptForeignIpWhitelistPredicate() {
        return acceptForeignIpWhitelistPredicate;
    }

    /**
     * 返回字段 {@code acceptForeignIp}。
     *
     * @return 条件是否成立
     */
    public boolean isAcceptForeignIp() {
        return acceptForeignIp;
    }

    /**
     * 返回字段 {@code anonymousAllowCommands}。
     */
    public String getAnonymousAllowCommands() {
        return anonymousAllowCommands;
    }

    /**
     * 新建并返回 {@code Builder}。
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * QoS 管理命令中的构建器。处理入口为 {@code build}。
     */
    public static class Builder {
        /** 由 {@link #welcome} 更新，{@link #getWelcome} 读取。 */
        private String welcome;

        /** 由 {@link #acceptForeignIp} 更新，{@link #isAcceptForeignIp} 读取。 */
        private boolean acceptForeignIp;

        /** 由 {@link #acceptForeignIpWhitelist} 更新，{@link #getAcceptForeignIpWhitelist} 读取。 */
        private String acceptForeignIpWhitelist;

        /** 由 {@link #anonymousAccessPermissionLevel} 更新，{@link #getAnonymousAccessPermissionLevel} 读取。 */
        private PermissionLevel anonymousAccessPermissionLevel = PermissionLevel.PUBLIC;

        /** 由 {@link #anonymousAllowCommands} 更新，{@link #getAnonymousAllowCommands} 读取。 */
        private String anonymousAllowCommands;

        private Builder() {}

        /**
         * 将 {@code welcome} 保存到字段 {@code welcome}。返回当前对象以便连续配置。
         */
        public Builder welcome(String welcome) {
            this.welcome = welcome;
            return this;
        }

        /**
         * 将 {@code acceptForeignIp} 保存到字段 {@code acceptForeignIp}。返回当前对象以便连续配置。
         */
        public Builder acceptForeignIp(boolean acceptForeignIp) {
            this.acceptForeignIp = acceptForeignIp;
            return this;
        }

        /**
         * 将 {@code acceptForeignIpWhitelist} 保存到字段 {@code acceptForeignIpWhitelist}。
         * 返回当前对象以便连续配置。
         */
        public Builder acceptForeignIpWhitelist(String acceptForeignIpWhitelist) {
            this.acceptForeignIpWhitelist = acceptForeignIpWhitelist;
            return this;
        }

        /**
         * 将 {@code PermissionLevel.from(anonymousAccessPermissionLevel)} 保存到字段 {@code anonymousAccessPermissionLevel}。
         * 返回当前对象以便连续配置。
         */
        public Builder anonymousAccessPermissionLevel(String anonymousAccessPermissionLevel) {
            this.anonymousAccessPermissionLevel = PermissionLevel.from(anonymousAccessPermissionLevel);
            return this;
        }

        /**
         * 将 {@code anonymousAllowCommands} 保存到字段 {@code anonymousAllowCommands}。
         * 返回当前对象以便连续配置。
         */
        public Builder anonymousAllowCommands(String anonymousAllowCommands) {
            this.anonymousAllowCommands = anonymousAllowCommands;
            return this;
        }

        /**
         * 新建并返回 {@code QosConfiguration}。
         */
        public QosConfiguration build() {
            return new QosConfiguration(this);
        }

        /**
         * 返回字段 {@code welcome}。
         */
        public String getWelcome() {
            return welcome;
        }

        /**
         * 返回字段 {@code acceptForeignIp}。
         *
         * @return 条件是否成立
         */
        public boolean isAcceptForeignIp() {
            return acceptForeignIp;
        }

        /**
         * 返回字段 {@code acceptForeignIpWhitelist}。
         */
        public String getAcceptForeignIpWhitelist() {
            return acceptForeignIpWhitelist;
        }

        /**
         * 返回字段 {@code anonymousAccessPermissionLevel}。
         */
        public PermissionLevel getAnonymousAccessPermissionLevel() {
            return anonymousAccessPermissionLevel;
        }

        /**
         * 返回字段 {@code anonymousAllowCommands}。
         */
        public String getAnonymousAllowCommands() {
            return anonymousAllowCommands;
        }
    }
}
