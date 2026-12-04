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
package org.apache.dubbo.registry.client.migration.model;

import java.util.Map;

import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_DELAY_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_FORCE_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_PROPORTION_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_STEP_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_THRESHOLD_KEY;

/**
 * 保存服务发现模式迁移所需的服务键、{@code step}、{@code threshold}。
 * 相关操作从 {@code parseFromMap} 进入。
 */
public class SubMigrationRule {
    /** 服务键。由 {@link #setServiceKey} 更新，{@link #getServiceKey} 读取。 */
    private String serviceKey;

    /** 由 {@link #setStep} 更新，{@link #getStep} 读取。 */
    private MigrationStep step;

    /** 由 {@link #setThreshold} 更新，{@link #getThreshold} 读取。 */
    private Float threshold;

    /** 由 {@link #setProportion} 更新，{@link #getProportion} 读取。 */
    private Integer proportion;

    /** 延迟。由 {@link #setDelay} 更新，{@link #getDelay} 读取。 */
    private Integer delay;

    /** 由 {@link #setForce} 更新，{@link #getForce} 读取。 */
    private Boolean force;

    /**
     * 相关处理委托给 {@code interfaceMigrationRule.setServiceKey}。
     *
     * @param map 映射表
     */
    public static SubMigrationRule parseFromMap(Map<String, Object> map) {
        SubMigrationRule interfaceMigrationRule = new SubMigrationRule();
        interfaceMigrationRule.setServiceKey((String) map.get("serviceKey"));

        Object step = map.get(MIGRATION_RULE_STEP_KEY);
        if (step != null) {
            interfaceMigrationRule.setStep(MigrationStep.valueOf(step.toString()));
        }

        Object threshold = map.get(MIGRATION_RULE_THRESHOLD_KEY);
        if (threshold != null) {
            interfaceMigrationRule.setThreshold(Float.valueOf(threshold.toString()));
        }

        Object proportion = map.get(MIGRATION_RULE_PROPORTION_KEY);
        if (proportion != null) {
            interfaceMigrationRule.setProportion(Integer.valueOf(proportion.toString()));
        }

        Object delay = map.get(MIGRATION_RULE_DELAY_KEY);
        if (delay != null) {
            interfaceMigrationRule.setDelay(Integer.valueOf(delay.toString()));
        }

        Object force = map.get(MIGRATION_RULE_FORCE_KEY);
        if (force != null) {
            interfaceMigrationRule.setForce(Boolean.valueOf(force.toString()));
        }

        return interfaceMigrationRule;
    }

    public SubMigrationRule() {}

    /**
     * 构造时保存服务键、{@code step}、{@code threshold}。
     *
     * @param serviceKey 服务键
     */
    public SubMigrationRule(String serviceKey, MigrationStep step, Float threshold, Integer proportion) {
        this.serviceKey = serviceKey;
        this.step = step;
        this.threshold = threshold;
        this.proportion = proportion;
    }

    /**
     * 读取服务键。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 设置服务键。
     *
     * @param serviceKey 服务键
     */
    public void setServiceKey(String serviceKey) {
        this.serviceKey = serviceKey;
    }

    /**
     * 返回字段 {@code step}。
     */
    public MigrationStep getStep() {
        return step;
    }

    /**
     * 将 {@code step} 保存到字段 {@code step}。
     */
    public void setStep(MigrationStep step) {
        this.step = step;
    }

    /**
     * 返回字段 {@code threshold}。
     */
    public Float getThreshold() {
        return threshold;
    }

    /**
     * 将 {@code threshold} 保存到字段 {@code threshold}。
     */
    public void setThreshold(Float threshold) {
        this.threshold = threshold;
    }

    /**
     * 返回字段 {@code proportion}。
     */
    public Integer getProportion() {
        return proportion;
    }

    /**
     * 将 {@code proportion} 保存到字段 {@code proportion}。
     */
    public void setProportion(Integer proportion) {
        this.proportion = proportion;
    }

    /**
     * 读取延迟。
     *
     * @return 延迟
     */
    public Integer getDelay() {
        return delay;
    }

    /**
     * 设置延迟。
     *
     * @param delay 延迟
     */
    public void setDelay(Integer delay) {
        this.delay = delay;
    }

    /**
     * 返回字段 {@code force}。
     *
     * @return 布尔结果
     */
    public Boolean getForce() {
        return force;
    }

    /**
     * 将 {@code force} 保存到字段 {@code force}。
     */
    public void setForce(Boolean force) {
        this.force = force;
    }
}
