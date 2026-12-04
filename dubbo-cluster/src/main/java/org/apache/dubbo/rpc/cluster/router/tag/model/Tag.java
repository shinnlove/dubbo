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
package org.apache.dubbo.rpc.cluster.router.tag.model;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.PojoUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_RULE_PARSING;
import static org.apache.dubbo.rpc.cluster.Constants.RULE_VERSION_V30;

/**
 * 保存消费者的候选地址路由所需的名称、匹配、地址集合。相关操作从 {@code parseFromMap} 进入。
 */
public class Tag {
    /** 记录 Tag 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(Tag.class);

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 匹配。由 {@link #setMatch} 更新，{@link #getMatch} 读取。 */
    private List<ParamMatch> match;

    /** 地址集合。由 {@link #setAddresses} 更新，{@link #getAddresses} 读取。 */
    private List<String> addresses;

    /**
     * 相关处理委托给 {@code tag.setName}。
     *
     * @param map 映射表
     * @param version 版本
     */
    @SuppressWarnings("unchecked")
    public static Tag parseFromMap(Map<String, Object> map, String version) {
        Tag tag = new Tag();
        tag.setName((String) map.get("name"));

        if (version != null && version.startsWith(RULE_VERSION_V30)) {
            if (map.get("match") != null) {
                tag.setMatch(((List<Map<String, Object>>) map.get("match"))
                        .stream()
                                .map((objectMap) -> {
                                    try {
                                        return PojoUtils.mapToPojo(objectMap, ParamMatch.class);
                                    } catch (ReflectiveOperationException e) {
                                        logger.error(
                                                CLUSTER_FAILED_RULE_PARSING,
                                                " Failed to parse tag rule ",
                                                String.valueOf(objectMap),
                                                "Error occurred when parsing rule component.",
                                                e);
                                    }
                                    return null;
                                })
                                .collect(Collectors.toList()));
            } else {
                logger.warn(
                        CLUSTER_FAILED_RULE_PARSING,
                        "",
                        String.valueOf(map),
                        "It's recommended to use 'match' instead of 'addresses' for v3.0 tag rule.");
            }
        }

        Object addresses = map.get("addresses");
        if (addresses != null && List.class.isAssignableFrom(addresses.getClass())) {
            tag.setAddresses(
                    ((List<Object>) addresses).stream().map(String::valueOf).collect(Collectors.toList()));
        }

        return tag;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取地址集合。
     *
     * @return 地址集合
     */
    public List<String> getAddresses() {
        return addresses;
    }

    /**
     * 设置地址集合。
     *
     * @param addresses 地址集合
     */
    public void setAddresses(List<String> addresses) {
        this.addresses = addresses;
    }

    /**
     * 读取匹配。
     *
     * @return 匹配
     */
    public List<ParamMatch> getMatch() {
        return match;
    }

    /**
     * 设置匹配。
     *
     * @param match 匹配
     */
    public void setMatch(List<ParamMatch> match) {
        this.match = match;
    }
}
