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
package org.apache.dubbo.rpc.cluster.router.affinity.config.model;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.cluster.router.AbstractRouterRule;

import java.util.Map;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_RULE_PARSING;
import static org.apache.dubbo.rpc.cluster.Constants.AFFINITY_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.DefaultAffinityRatio;

/**
 * 消费者的候选地址路由中的 {@code AffinityRouterRule}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.AbstractRouterRule} 的约定。
 * 主要处理入口为 {@code parseFromMap}。
 */
public class AffinityRouterRule extends AbstractRouterRule {

    /** 记录 AffinityRouterRule 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AffinityRouterRule.class);

    /** 由 {@link #setAffinityKey} 更新，{@link #getAffinityKey} 读取。 */
    private String affinityKey;

    /** 由 {@link #setRatio} 更新，{@link #getRatio} 读取。 */
    private Double ratio;

    /**
     * 相关处理委托给 {@code affinityRouterRule.setAffinityKey}。
     *
     * @param map 映射表
     */
    @SuppressWarnings("unchecked")
    public static AffinityRouterRule parseFromMap(Map<String, Object> map) {
        AffinityRouterRule affinityRouterRule = new AffinityRouterRule();
        affinityRouterRule.parseFromMap0(map);
        Object conditions = map.get(AFFINITY_KEY);

        Map<String, String> conditionMap = (Map<String, String>) conditions;
        affinityRouterRule.setAffinityKey(conditionMap.get("key"));
        Object ratio = conditionMap.getOrDefault("ratio", String.valueOf(DefaultAffinityRatio));
        affinityRouterRule.setRatio(Double.valueOf(String.valueOf(ratio)));

        if (affinityRouterRule.getRatio() > 100 || affinityRouterRule.getRatio() < 0) {
            logger.error(
                    CLUSTER_FAILED_RULE_PARSING,
                    "Invalid affinity router config.",
                    "",
                    "The ratio value must range from 0 to 100");
            affinityRouterRule.setValid(false);
        }
        return affinityRouterRule;
    }

    public AffinityRouterRule() {}

    /**
     * 返回字段 {@code affinityKey}。
     */
    public String getAffinityKey() {
        return affinityKey;
    }

    /**
     * 将 {@code affinityKey} 保存到字段 {@code affinityKey}。
     */
    public void setAffinityKey(String affinityKey) {
        this.affinityKey = affinityKey;
    }

    /**
     * 返回字段 {@code ratio}。
     */
    public Double getRatio() {
        return ratio;
    }

    /**
     * 将 {@code ratio} 保存到字段 {@code ratio}。
     */
    public void setRatio(Double ratio) {
        this.ratio = ratio;
    }
}
