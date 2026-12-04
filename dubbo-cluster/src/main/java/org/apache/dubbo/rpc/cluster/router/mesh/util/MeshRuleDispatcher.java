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
package org.apache.dubbo.rpc.cluster.router.mesh.util;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_NO_RULE_LISTENER;

/**
 * 保存服务网格路由规则所需的应用名称、监听器映射表。
 */
public class MeshRuleDispatcher {
    /** 记录 MeshRuleDispatcher 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(MeshRuleDispatcher.class);

    /** 应用名称。 */
    private final String appName;

    /** 监听器映射表的索引，映射类型为 {@code ConcurrentMap<String, Set<MeshRuleListener>>}。 */
    private final ConcurrentMap<String, Set<MeshRuleListener>> listenerMap = new ConcurrentHashMap<>();

    /**
     * 构造时保存应用名称。
     *
     * @param appName 应用名称
     */
    public MeshRuleDispatcher(String appName) {
        this.appName = appName;
    }

    /**
     * 相关处理委托给 {@code listener.clearRule}。
     *
     * @param ruleMap 规则映射表
     */
    public synchronized void post(Map<String, List<Map<String, Object>>> ruleMap) {
        if (ruleMap.isEmpty()) {
            // clear rule
            for (Map.Entry<String, Set<MeshRuleListener>> entry : listenerMap.entrySet()) {
                for (MeshRuleListener listener : entry.getValue()) {
                    listener.clearRule(appName);
                }
            }
        } else {
            for (Map.Entry<String, List<Map<String, Object>>> entry : ruleMap.entrySet()) {
                String ruleType = entry.getKey();
                Set<MeshRuleListener> listeners = listenerMap.get(ruleType);
                if (CollectionUtils.isNotEmpty(listeners)) {
                    for (MeshRuleListener listener : listeners) {
                        listener.onRuleChange(appName, entry.getValue());
                    }
                } else {
                    logger.warn(
                            CLUSTER_NO_RULE_LISTENER,
                            "Receive mesh rule but none of listener has been registered",
                            "",
                            "Receive rule but none of listener has been registered. Maybe type not matched. Rule Type: "
                                    + ruleType);
                }
            }
            // clear rule listener not being notified in this time
            for (Map.Entry<String, Set<MeshRuleListener>> entry : listenerMap.entrySet()) {
                if (!ruleMap.containsKey(entry.getKey())) {
                    for (MeshRuleListener listener : entry.getValue()) {
                        listener.clearRule(appName);
                    }
                }
            }
        }
    }

    /**
     * 监听器为空时直接结束处理。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param listener 监听器
     */
    public synchronized void register(MeshRuleListener listener) {
        if (listener == null) {
            return;
        }
        ConcurrentHashMapUtils.computeIfAbsent(listenerMap, listener.ruleSuffix(), (k) -> new ConcurrentHashSet<>())
                .add(listener);
    }

    /**
     * 监听器为空时直接结束处理。通过 {@code listeners} 移除相应条目。
     *
     * @param listener 监听器
     */
    public synchronized void unregister(MeshRuleListener listener) {
        if (listener == null) {
            return;
        }
        Set<MeshRuleListener> listeners = listenerMap.get(listener.ruleSuffix());
        if (CollectionUtils.isNotEmpty(listeners)) {
            listeners.remove(listener);
        }
        if (CollectionUtils.isEmpty(listeners)) {
            listenerMap.remove(listener.ruleSuffix());
        }
    }

    /**
     * 判断空值条件是否成立。判定条件为 {@code listenerMap.isEmpty()}。
     *
     * @return 条件是否成立
     */
    public boolean isEmpty() {
        return listenerMap.isEmpty();
    }

    /**
     * 读取监听器映射表。
     *
     * For ut only
     *
     * @return 监听器映射表
     */
    @Deprecated
    public Map<String, Set<MeshRuleListener>> getListenerMap() {
        return listenerMap;
    }
}
