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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.VsDestinationGroup;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.destination.DestinationRule;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.destination.DestinationRuleSpec;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.destination.Subset;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleConstants.INVALID_APP_NAME;

/**
 * 保存服务网格路由规则所需的应用列表、{@code appToVDGroup}、{@code totalSubsetMap}。
 * 相关操作从 {@code build} 进入。
 */
public class MeshRuleCache<T> {
    /** 应用列表。保存 {@link #getAppList} 返回的值。 */
    private final List<String> appList;

    /** {@code appToVDGroup}的索引，映射类型为 {@code Map<String, VsDestinationGroup>}。 */
    private final Map<String, VsDestinationGroup> appToVDGroup;

    /** {@code totalSubsetMap}的索引，映射类型为 {@code Map<String, Map<String, BitList<Invoker<T>>>>}。 */
    private final Map<String, Map<String, BitList<Invoker<T>>>> totalSubsetMap;

    /** 保存 {@link #getUnmatchedInvokers} 返回的值。 */
    private final BitList<Invoker<T>> unmatchedInvokers;

    /**
     * 构造时保存应用列表、{@code appToVDGroup}、{@code totalSubsetMap}。
     *
     * @param appList 应用列表
     */
    private MeshRuleCache(
            List<String> appList,
            Map<String, VsDestinationGroup> appToVDGroup,
            Map<String, Map<String, BitList<Invoker<T>>>> totalSubsetMap,
            BitList<Invoker<T>> unmatchedInvokers) {
        this.appList = appList;
        this.appToVDGroup = appToVDGroup;
        this.totalSubsetMap = totalSubsetMap;
        this.unmatchedInvokers = unmatchedInvokers;
    }

    /**
     * 读取应用列表。
     *
     * @return 应用列表
     */
    public List<String> getAppList() {
        return appList;
    }

    /**
     * 返回字段 {@code appToVDGroup}。
     */
    public Map<String, VsDestinationGroup> getAppToVDGroup() {
        return appToVDGroup;
    }

    /**
     * 返回字段 {@code totalSubsetMap}。
     */
    public Map<String, Map<String, BitList<Invoker<T>>>> getTotalSubsetMap() {
        return totalSubsetMap;
    }

    /**
     * 返回字段 {@code unmatchedInvokers}。
     */
    public BitList<Invoker<T>> getUnmatchedInvokers() {
        return unmatchedInvokers;
    }

    /**
     * 结果取自 {@code appToVDGroup.get(appName)}。
     *
     * @param appName 应用名称
     */
    public VsDestinationGroup getVsDestinationGroup(String appName) {
        return appToVDGroup.get(appName);
    }

    /**
     * 相关处理委托给 {@code BitList.emptyList}。
     *
     * @param appName 应用名称
     */
    public BitList<Invoker<T>> getSubsetInvokers(String appName, String subset) {
        Map<String, BitList<Invoker<T>>> appToSubSets = totalSubsetMap.get(appName);
        if (CollectionUtils.isNotEmptyMap(appToSubSets)) {
            BitList<Invoker<T>> subsetInvokers = appToSubSets.get(subset);
            if (CollectionUtils.isNotEmpty(subsetInvokers)) {
                return subsetInvokers;
            }
        }
        return BitList.emptyList();
    }

    /**
     * 检查是否包含规则。判定条件为 {@code !totalSubsetMap.isEmpty()}。
     *
     * @return 条件是否成立
     */
    public boolean containsRule() {
        return !totalSubsetMap.isEmpty();
    }

    /**
     * 内部调用 {@link #isLabelMatch}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param invokers 候选调用器集合
     */
    public static <T> MeshRuleCache<T> build(
            String protocolServiceKey,
            BitList<Invoker<T>> invokers,
            Map<String, VsDestinationGroup> vsDestinationGroupMap) {
        if (CollectionUtils.isNotEmptyMap(vsDestinationGroupMap)) {
            BitList<Invoker<T>> unmatchedInvokers = new BitList<>(invokers.getOriginList(), true);
            Map<String, Map<String, BitList<Invoker<T>>>> totalSubsetMap = new HashMap<>();

            for (Invoker<T> invoker : invokers) {
                String remoteApplication = invoker.getUrl().getRemoteApplication();
                if (StringUtils.isEmpty(remoteApplication) || INVALID_APP_NAME.equals(remoteApplication)) {
                    unmatchedInvokers.add(invoker);
                    continue;
                }
                VsDestinationGroup vsDestinationGroup = vsDestinationGroupMap.get(remoteApplication);
                if (vsDestinationGroup == null) {
                    unmatchedInvokers.add(invoker);
                    continue;
                }
                Map<String, BitList<Invoker<T>>> subsetMap =
                        totalSubsetMap.computeIfAbsent(remoteApplication, (k) -> new HashMap<>());

                boolean matched = false;
                for (DestinationRule destinationRule : vsDestinationGroup.getDestinationRuleList()) {
                    DestinationRuleSpec destinationRuleSpec = destinationRule.getSpec();
                    List<Subset> subsetList = destinationRuleSpec.getSubsets();
                    for (Subset subset : subsetList) {
                        String subsetName = subset.getName();
                        List<Invoker<T>> subsetInvokers = subsetMap.computeIfAbsent(
                                subsetName, (k) -> new BitList<>(invokers.getOriginList(), true));

                        Map<String, String> labels = subset.getLabels();
                        if (isLabelMatch(invoker.getUrl(), protocolServiceKey, labels)) {
                            subsetInvokers.add(invoker);
                            matched = true;
                        }
                    }
                }
                if (!matched) {
                    unmatchedInvokers.add(invoker);
                }
            }

            return new MeshRuleCache<>(
                    new LinkedList<>(vsDestinationGroupMap.keySet()),
                    Collections.unmodifiableMap(vsDestinationGroupMap),
                    Collections.unmodifiableMap(totalSubsetMap),
                    unmatchedInvokers);
        } else {
            return new MeshRuleCache<>(
                    Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap(), invokers);
        }
    }

    /**
     * 新建并返回 {@code MeshRuleCache}。
     */
    public static <T> MeshRuleCache<T> emptyCache() {
        return new MeshRuleCache<>(
                Collections.emptyList(), Collections.emptyMap(), Collections.emptyMap(), BitList.emptyList());
    }

    /**
     * {@code inputMap == null || inputMap.size() == 0} 成立时返回 {@code true}。
     * 相关处理委托给 {@code inputMap.entrySet}。
     *
     * @param url 本次操作使用的 URL
     * @param protocolServiceKey 带协议的服务键
     * @param inputMap 输入映射表
     * @return 条件是否成立
     */
    protected static boolean isLabelMatch(URL url, String protocolServiceKey, Map<String, String> inputMap) {
        if (inputMap == null || inputMap.size() == 0) {
            return true;
        }

        for (Map.Entry<String, String> entry : inputMap.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();

            String originMapValue = url.getOriginalServiceParameter(protocolServiceKey, key);
            if (!value.equals(originMapValue)) {
                return false;
            }
        }

        return true;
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
        MeshRuleCache<?> ruleCache = (MeshRuleCache<?>) o;
        return Objects.equals(appList, ruleCache.appList)
                && Objects.equals(appToVDGroup, ruleCache.appToVDGroup)
                && Objects.equals(totalSubsetMap, ruleCache.totalSubsetMap)
                && Objects.equals(unmatchedInvokers, ruleCache.unmatchedInvokers);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(appList, appToVDGroup, totalSubsetMap, unmatchedInvokers)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(appList, appToVDGroup, totalSubsetMap, unmatchedInvokers);
    }
}
