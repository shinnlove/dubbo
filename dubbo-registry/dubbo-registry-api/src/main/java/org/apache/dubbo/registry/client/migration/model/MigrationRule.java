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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.metadata.ServiceNameMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import static org.apache.dubbo.registry.Constants.MIGRATION_DELAY_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_FORCE_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_PROMOTION_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_APPLICATIONS_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_DELAY_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_FORCE_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_INTERFACES_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_PROPORTION_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_STEP_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_RULE_THRESHOLD_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_STEP_KEY;
import static org.apache.dubbo.registry.Constants.MIGRATION_THRESHOLD_KEY;
import static org.apache.dubbo.registry.client.migration.MigrationRuleHandler.DUBBO_SERVICEDISCOVERY_MIGRATION;

/**
 * 保存服务发现模式迁移所需的键、{@code step}、{@code threshold}。
 * 相关操作从 {@code parseFromMap} 进入。
 *
 * # key = demo-consumer.migration
 * # group = DUBBO_SERVICEDISCOVERY_MIGRATION
 * # content
 * key: demo-consumer
 * step: APPLICATION_FIRST
 * threshold: 1.0
 * proportion: 60
 * delay: 60
 * force: false
 * interfaces:
 *   - serviceKey: DemoService:1.0.0
 *     threshold: 0.5
 *     proportion: 30
 *     delay: 30
 *     force: true
 *     step: APPLICATION_FIRST
 *   - serviceKey: GreetingService:1.0.0
 *     step: FORCE_APPLICATION
 * applications:
 *  - serviceKey: TestApplication
 *    threshold: 0.3
 *    proportion: 20
 *    delay: 10
 *    force: false
 *    step: FORCE_INTERFACE
 */
public class MigrationRule {

    /** 键。由 {@link #setKey} 更新，{@link #getKey} 读取。 */
    private String key;

    /** 由 {@link #setStep} 更新，{@code getStep} 读取。 */
    private MigrationStep step;

    /** 由 {@link #setThreshold} 更新，{@code getThreshold} 读取。 */
    private Float threshold;

    /** 由 {@link #setProportion} 更新，{@code getProportion} 读取。 */
    private Integer proportion;

    /** 延迟。由 {@link #setDelay} 更新，{@code getDelay} 读取。 */
    private Integer delay;

    /** 由 {@link #setForce} 更新，{@code getForce} 读取。 */
    private Boolean force;

    /** 由 {@link #setInterfaces} 更新，{@link #getInterfaces} 读取。 */
    private List<SubMigrationRule> interfaces;

    /** 由 {@link #setApplications} 更新，{@link #getApplications} 读取。 */
    private List<SubMigrationRule> applications;

    /** 接口规则集合的索引，映射类型为 {@code Map<String, SubMigrationRule>}。 */
    private transient Map<String, SubMigrationRule> interfaceRules;

    /** 应用规则集合的索引，映射类型为 {@code Map<String, SubMigrationRule>}。 */
    private transient Map<String, SubMigrationRule> applicationRules;

    /**
     * 新建并返回 {@code MigrationRule}。读取初始化规则。
     *
     * @return 初始化规则
     */
    public static MigrationRule getInitRule() {
        return new MigrationRule();
    }

    /**
     * 相关处理委托给 {@code migrationRule.setKey}。
     *
     * @param map 映射表
     */
    @SuppressWarnings("unchecked")
    private static MigrationRule parseFromMap(Map<String, Object> map) {
        MigrationRule migrationRule = new MigrationRule();
        migrationRule.setKey((String) map.get(MIGRATION_RULE_KEY));

        Object step = map.get(MIGRATION_RULE_STEP_KEY);
        if (step != null) {
            migrationRule.setStep(MigrationStep.valueOf(step.toString()));
        }

        Object threshold = map.get(MIGRATION_RULE_THRESHOLD_KEY);
        if (threshold != null) {
            migrationRule.setThreshold(Float.valueOf(threshold.toString()));
        }

        Object proportion = map.get(MIGRATION_RULE_PROPORTION_KEY);
        if (proportion != null) {
            migrationRule.setProportion(Integer.valueOf(proportion.toString()));
        }

        Object delay = map.get(MIGRATION_RULE_DELAY_KEY);
        if (delay != null) {
            migrationRule.setDelay(Integer.valueOf(delay.toString()));
        }

        Object force = map.get(MIGRATION_RULE_FORCE_KEY);
        if (force != null) {
            migrationRule.setForce(Boolean.valueOf(force.toString()));
        }

        Object interfaces = map.get(MIGRATION_RULE_INTERFACES_KEY);
        if (interfaces != null && List.class.isAssignableFrom(interfaces.getClass())) {
            migrationRule.setInterfaces(((List<Map<String, Object>>) interfaces)
                    .stream().map(SubMigrationRule::parseFromMap).collect(Collectors.toList()));
        }

        Object applications = map.get(MIGRATION_RULE_APPLICATIONS_KEY);
        if (applications != null && List.class.isAssignableFrom(applications.getClass())) {
            migrationRule.setApplications(((List<Map<String, Object>>) applications)
                    .stream().map(SubMigrationRule::parseFromMap).collect(Collectors.toList()));
        }

        return migrationRule;
    }

    public MigrationRule() {}

    /**
     * 构造时保存键。
     *
     * @param key 键
     */
    public MigrationRule(String key) {
        this.key = key;
    }

    /**
     * 读取键。
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置键。
     *
     * @param key 键
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * 值有值时返回 {@code value}。其中读取值的步骤交给 {@link #getValue}。
     *
     * @param consumerURL 消费者URL
     */
    public MigrationStep getStep(URL consumerURL) {
        MigrationStep value = getValue(consumerURL, SubMigrationRule::getStep);
        if (value != null) {
            return value;
        }

        /**
         * FIXME, it's really hard to follow setting default values here.
         */
        if (step == null) {
            // initial step : APPLICATION_FIRST
            return Enum.valueOf(
                    MigrationStep.class,
                    consumerURL.getParameter(
                            MIGRATION_STEP_KEY, getDefaultStep(consumerURL, MigrationStep.APPLICATION_FIRST.name())));
        }

        return step;
    }

    /**
     * 相关处理委托给 {@code ConfigurationUtils.getCachedDynamicProperty}。
     *
     * @param consumerURL 消费者URL
     */
    private String getDefaultStep(URL consumerURL, String defaultStep) {
        String globalDefaultStep = ConfigurationUtils.getCachedDynamicProperty(
                consumerURL.getScopeModel(), DUBBO_SERVICEDISCOVERY_MIGRATION, null);
        if (StringUtils.isEmpty(globalDefaultStep)) {
            // check 'dubbo.application.service-discovery.migration' for compatibility
            globalDefaultStep = ConfigurationUtils.getCachedDynamicProperty(
                    consumerURL.getScopeModel(), "dubbo.application.service-discovery.migration", defaultStep);
        }
        return globalDefaultStep;
    }

    /**
     * 返回字段 {@code step}。
     */
    public MigrationStep getStep() {
        return step;
    }

    /**
     * 值有值时返回 {@code value}。其中读取值的步骤交给 {@link #getValue}。
     *
     * @param consumerURL 消费者URL
     */
    public float getThreshold(URL consumerURL) {
        Float value = getValue(consumerURL, SubMigrationRule::getThreshold);
        if (value != null) {
            return value;
        }

        return threshold == null ? consumerURL.getParameter(MIGRATION_THRESHOLD_KEY, -1f) : threshold;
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
     * 值有值时返回 {@code value}。其中读取值的步骤交给 {@link #getValue}。
     *
     * @param consumerURL 消费者URL
     */
    public int getProportion(URL consumerURL) {
        Integer value = getValue(consumerURL, SubMigrationRule::getProportion);
        if (value != null) {
            return value;
        }

        return proportion == null ? consumerURL.getParameter(MIGRATION_PROMOTION_KEY, 100) : proportion;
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
     * 读取延迟。值有值时返回 {@code value}。
     *
     * @param consumerURL 消费者URL
     * @return 延迟
     */
    public int getDelay(URL consumerURL) {
        Integer value = getValue(consumerURL, SubMigrationRule::getDelay);
        if (value != null) {
            return value;
        }

        return delay == null ? consumerURL.getParameter(MIGRATION_DELAY_KEY, 0) : delay;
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
     * 将 {@code step} 保存到字段 {@code step}。
     */
    public void setStep(MigrationStep step) {
        this.step = step;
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
     * 值有值时返回 {@code value}。其中读取值的步骤交给 {@link #getValue}。
     *
     * @param consumerURL 消费者URL
     * @return 条件是否成立
     */
    public boolean getForce(URL consumerURL) {
        Boolean value = getValue(consumerURL, SubMigrationRule::getForce);
        if (value != null) {
            return value;
        }

        return force == null ? consumerURL.getParameter(MIGRATION_FORCE_KEY, false) : force;
    }

    /**
     * 读取值。相关处理委托给 {@code consumerURL.getDisplayServiceKey}。
     *
     * @param consumerURL 消费者URL
     * @return 值
     */
    public <T> T getValue(URL consumerURL, Function<SubMigrationRule, T> function) {
        if (interfaceRules != null) {
            SubMigrationRule rule = interfaceRules.get(consumerURL.getDisplayServiceKey());
            if (rule != null) {
                T value = function.apply(rule);
                if (value != null) {
                    return value;
                }
            }
        }

        if (applications != null) {
            ServiceNameMapping serviceNameMapping = ServiceNameMapping.getDefaultExtension(consumerURL.getScopeModel());
            Set<String> services = serviceNameMapping.getRemoteMapping(consumerURL);
            if (CollectionUtils.isNotEmpty(services)) {
                for (String service : services) {
                    SubMigrationRule rule = applicationRules.get(service);
                    if (rule != null) {
                        T value = function.apply(rule);
                        if (value != null) {
                            return value;
                        }
                    }
                }
            }
        }
        return null;
    }

    /**
     * 将 {@code force} 保存到字段 {@code force}。
     */
    public void setForce(Boolean force) {
        this.force = force;
    }

    /**
     * 返回字段 {@code interfaces}。
     */
    public List<SubMigrationRule> getInterfaces() {
        return interfaces;
    }

    /**
     * 将 {@code interfaces} 保存到字段 {@code interfaces}。
     */
    public void setInterfaces(List<SubMigrationRule> interfaces) {
        this.interfaces = interfaces;
        if (interfaces != null) {
            this.interfaceRules = new HashMap<>();
            interfaces.forEach(rule -> {
                interfaceRules.put(rule.getServiceKey(), rule);
            });
        }
    }

    /**
     * 返回字段 {@code applications}。
     */
    public List<SubMigrationRule> getApplications() {
        return applications;
    }

    /**
     * 将 {@code applications} 保存到字段 {@code applications}。
     */
    public void setApplications(List<SubMigrationRule> applications) {
        this.applications = applications;
        if (applications != null) {
            this.applicationRules = new HashMap<>();
            applications.forEach(rule -> {
                applicationRules.put(rule.getServiceKey(), rule);
            });
        }
    }

    /**
     * 内部调用 {@link #parseFromMap}。
     *
     * @param rawRule 原始内容规则
     */
    public static MigrationRule parse(String rawRule) {
        Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
        Map<String, Object> map = yaml.load(rawRule);
        return parseFromMap(map);
    }

    /**
     * 相关处理委托给 {@code yaml.dump}。
     *
     * @param rule 规则
     */
    public static String toYaml(MigrationRule rule) {
        Constructor constructor = new Constructor(MigrationRule.class, new LoaderOptions());
        Yaml yaml = new Yaml(constructor);
        return yaml.dump(rule);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MigrationRule that = (MigrationRule) o;
        return Objects.equals(key, that.key)
                && step == that.step
                && Objects.equals(threshold, that.threshold)
                && Objects.equals(proportion, that.proportion)
                && Objects.equals(delay, that.delay)
                && Objects.equals(force, that.force)
                && Objects.equals(interfaces, that.interfaces)
                && Objects.equals(applications, that.applications)
                && Objects.equals(interfaceRules, that.interfaceRules)
                && Objects.equals(applicationRules, that.applicationRules);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                key,
                step,
                threshold,
                proportion,
                delay,
                force,
                interfaces,
                applications,
                interfaceRules,
                applicationRules);
    }
}
