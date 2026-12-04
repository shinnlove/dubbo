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
package org.apache.dubbo.rpc.cluster.router.mesh.route;

import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.cluster.router.mesh.util.MeshRuleDispatcher;
import org.apache.dubbo.rpc.cluster.router.mesh.util.MeshRuleListener;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.representer.Representer;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_RECEIVE_RULE;
import static org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleConstants.METADATA_KEY;
import static org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleConstants.NAME_KEY;
import static org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleConstants.STANDARD_ROUTER_KEY;

/**
 * 服务网格路由规则中的监听器。
 * 承接 {@link org.apache.dubbo.common.config.configcenter.ConfigurationListener} 的约定。
 */
public class MeshAppRuleListener implements ConfigurationListener {

    /** 记录 MeshAppRuleListener 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(MeshAppRuleListener.class);

    /** 保存 {@link #getMeshRuleDispatcher} 返回的值。 */
    private final MeshRuleDispatcher meshRuleDispatcher;

    /** 应用名称。 */
    private final String appName;

    /** 规则映射表持有者的索引，映射类型为 {@code Map<String, List<Map<String, Object>>>}。 */
    private volatile Map<String, List<Map<String, Object>>> ruleMapHolder;

    /**
     * 构造时保存应用名称。
     *
     * @param appName 应用名称
     */
    public MeshAppRuleListener(String appName) {
        this.appName = appName;
        this.meshRuleDispatcher = new MeshRuleDispatcher(appName);
    }

    /**
     * 其中计算规则类型的步骤交给 {@link #computeRuleType}。
     *
     * @param configInfo 配置信息
     */
    @SuppressWarnings("unchecked")
    public void receiveConfigInfo(String configInfo) {
        if (logger.isDebugEnabled()) {
            logger.debug(MessageFormat.format("[MeshAppRule] Received rule for app [{0}]: {1}.", appName, configInfo));
        }
        try {
            Map<String, List<Map<String, Object>>> groupMap = new HashMap<>();

            Representer representer = new Representer(new DumperOptions());
            representer.getPropertyUtils().setSkipMissingProperties(true);
            Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()), representer);
            Iterable<Object> yamlIterator = yaml.loadAll(configInfo);

            for (Object obj : yamlIterator) {
                if (obj instanceof Map) {
                    Map<String, Object> resultMap = (Map<String, Object>) obj;

                    String ruleType = computeRuleType(resultMap);
                    if (ruleType != null) {
                        groupMap.computeIfAbsent(ruleType, (k) -> new LinkedList<>())
                                .add(resultMap);
                    } else {
                        logger.error(
                                CLUSTER_FAILED_RECEIVE_RULE,
                                "receive mesh app route rule is invalid",
                                "",
                                "Unable to get rule type from raw rule. "
                                        + "Probably the metadata.name is absent. App Name: " + appName + " RawRule: "
                                        + configInfo);
                    }
                } else {
                    logger.error(
                            CLUSTER_FAILED_RECEIVE_RULE,
                            "receive mesh app route rule is invalid",
                            "",
                            "Rule format is unacceptable. App Name: " + appName + " RawRule: " + configInfo);
                }
            }

            ruleMapHolder = groupMap;
        } catch (Exception e) {
            logger.error(
                    CLUSTER_FAILED_RECEIVE_RULE,
                    "failed to receive mesh app route rule",
                    "",
                    "[MeshAppRule] parse failed: " + configInfo,
                    e);
        }
        if (ruleMapHolder != null) {
            meshRuleDispatcher.post(ruleMapHolder);
        }
    }

    /**
     * 计算规则类型。相关处理委托给 {@code name.contains}。
     *
     * @param rule 规则
     */
    @SuppressWarnings("unchecked")
    private String computeRuleType(Map<String, Object> rule) {
        Object obj = rule.get(METADATA_KEY);
        if (obj instanceof Map && CollectionUtils.isNotEmptyMap((Map<String, String>) obj)) {
            Map<String, String> metadata = (Map<String, String>) obj;
            String name = metadata.get(NAME_KEY);
            if (!name.contains(".")) {
                return STANDARD_ROUTER_KEY;
            } else {
                return name.substring(name.indexOf(".") + 1);
            }
        }
        return null;
    }

    /**
     * 通过 {@code meshRuleDispatcher} 登记目标。
     */
    public <T> void register(MeshRuleListener subscriber) {
        if (ruleMapHolder != null) {
            List<Map<String, Object>> rule = ruleMapHolder.get(subscriber.ruleSuffix());
            if (rule != null) {
                subscriber.onRuleChange(appName, rule);
            }
        }
        meshRuleDispatcher.register(subscriber);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code meshRuleDispatcher.unregister(subscriber)}。
     */
    public <T> void unregister(MeshRuleListener subscriber) {
        meshRuleDispatcher.unregister(subscriber);
    }

    /**
     * 内部调用 {@link #receiveConfigInfo}。
     *
     * @param event 事件
     * @see org.apache.dubbo.common.config.configcenter.ConfigurationListener#process
     */
    @Override
    public void process(ConfigChangedEvent event) {
        if (event.getChangeType() == ConfigChangeType.DELETED) {
            receiveConfigInfo("");
            return;
        }
        receiveConfigInfo(event.getContent());
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code meshRuleDispatcher.isEmpty()}。
     *
     * @return 条件是否成立
     */
    public boolean isEmpty() {
        return meshRuleDispatcher.isEmpty();
    }

    /**
     * 返回字段 {@code meshRuleDispatcher}。
     *
     * For ut only
     */
    @Deprecated
    public MeshRuleDispatcher getMeshRuleDispatcher() {
        return meshRuleDispatcher;
    }
}
