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
package org.apache.dubbo.rpc.cluster.router.affinity;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcher;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.ConditionMatcherFactory;
import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import java.text.ParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.apache.dubbo.common.constants.CommonConstants.ENABLED_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_CONDITIONAL_ROUTE_LIST_EMPTY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_EXEC_CONDITION_ROUTER;
import static org.apache.dubbo.rpc.cluster.Constants.AFFINITY_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.DefaultAffinityRatio;
import static org.apache.dubbo.rpc.cluster.Constants.RATIO_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RULE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RUNTIME_KEY;

/**
 * 消费者的候选地址路由中的 {@code AffinityStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter} 的约定。
 * 主要处理入口为 {@code parseRule}。
 *
 * # dubbo/config/group/{$name}.affinity-router
 * configVersion: v3.1
 * scope: service # Or application
 * key: service.apache.com
 * enabled: true
 * runtime: true
 * affinityAware:
 *   key: region
 *   ratio: 20
 */
public class AffinityStateRouter<T> extends AbstractStateRouter<T> {
    /** 字符串常量，取值为 {@code "affinity"}。 */
    public static final String NAME = "affinity";

    /** 记录 AffinityStateRouter 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractStateRouter.class);

    protected String affinityKey;
    protected Double ratio;

    /** 匹配匹配器。 */
    protected ConditionMatcher matchMatcher;

    protected List<ConditionMatcherFactory> matcherFactories;

    /** 启用标志。 */
    private final boolean enabled;

    /**
     * 使用URL 创建 {@code AffinityStateRouter}。
     *
     * @param url 本次操作使用的 URL
     */
    public AffinityStateRouter(URL url) {
        super(url);
        this.enabled = url.getParameter(ENABLED_KEY, true);
        this.affinityKey = url.getParameter(AFFINITY_KEY, "");
        this.ratio = url.getParameter(RATIO_KEY, DefaultAffinityRatio);
        this.matcherFactories =
                moduleModel.getExtensionLoader(ConditionMatcherFactory.class).getActivateExtensions();
        if (this.enabled) {
            this.init(affinityKey);
        }
    }

    /**
     * 构造时保存启用标志、{@code affinityKey}、{@code ratio}。
     *
     * @param url 本次操作使用的 URL
     * @param enabled 启用标志
     */
    public AffinityStateRouter(URL url, String affinityKey, Double ratio, boolean enabled) {
        super(url);
        this.enabled = enabled;
        this.affinityKey = affinityKey;
        this.ratio = ratio;
        matcherFactories =
                moduleModel.getExtensionLoader(ConditionMatcherFactory.class).getActivateExtensions();
        if (this.enabled) {
            this.init(affinityKey);
        }
    }

    /**
     * 其中解析规则的步骤交给 {@link #parseRule}。
     *
     * @param rule 规则
     */
    public void init(String rule) {
        try {
            if (rule == null || rule.trim().isEmpty()) {
                throw new IllegalArgumentException("Illegal affinity rule!");
            }
            this.matchMatcher = parseRule(affinityKey);
        } catch (ParseException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    /**
     * 解析规则。其中读取匹配器的步骤交给 {@link #getMatcher}。
     *
     * @param rule 规则
     */
    private ConditionMatcher parseRule(String rule) throws ParseException {
        ConditionMatcher matcher = getMatcher(rule);
        // Multiple values
        Set<String> values = matcher.getMatches();
        values.add(getUrl().getParameter(rule));
        return matcher;
    }

    /**
     * 相关处理委托给 {@code messageHolder.set}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#doRoute
     */
    @Override
    protected BitList<Invoker<T>> doRoute(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder,
            Holder<String> messageHolder)
            throws RpcException {
        if (!enabled) {
            if (needToPrintMessage) {
                messageHolder.set("Directly return. Reason: AffinityRouter disabled.");
            }
            return invokers;
        }

        if (CollectionUtils.isEmpty(invokers)) {
            if (needToPrintMessage) {
                messageHolder.set("Directly return. Reason: Invokers from previous router is empty.");
            }
            return invokers;
        }
        try {
            BitList<Invoker<T>> result = invokers.clone();
            result.removeIf(invoker -> !matchInvoker(invoker.getUrl(), url));

            if (result.size() / (double) invokers.size() >= ratio / (double) 100) {
                if (needToPrintMessage) {
                    messageHolder.set("Match return.");
                }
                return result;
            } else {
                logger.warn(
                        CLUSTER_CONDITIONAL_ROUTE_LIST_EMPTY,
                        "execute affinity state router result is less than defined" + this.ratio,
                        "",
                        "The affinity result is ignored. consumer: " + NetUtils.getLocalHost()
                                + ", service: " + url.getServiceKey() + ", router: "
                                + url.getParameterAndDecoded(RULE_KEY));
                if (needToPrintMessage) {
                    messageHolder.set("Directly return. Reason: Affinity state router result is less than defined.");
                }
                return invokers;
            }
        } catch (Throwable t) {
            logger.error(
                    CLUSTER_FAILED_EXEC_CONDITION_ROUTER,
                    "execute affinity state router exception",
                    "",
                    "Failed to execute affinity router rule: " + getUrl() + ", invokers: " + invokers + ", cause: "
                            + t.getMessage(),
                    t);
        }
        if (needToPrintMessage) {
            messageHolder.set("Directly return. Reason: Error occurred ( or result is empty ).");
        }
        return invokers;
    }

    /**
     * 判断运行时条件是否成立。判定条件为 {@code this.getUrl().getParameter(RUNTIME_KEY, false)}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#isRuntime
     */
    @Override
    public boolean isRuntime() {
        // We always return true for previously defined Router, that is, old Router doesn't support cache anymore.
        //        return true;
        return this.getUrl().getParameter(RUNTIME_KEY, false);
    }

    /**
     * 读取匹配器。
     *
     * @param key 键
     * @return 匹配器
     */
    private ConditionMatcher getMatcher(String key) {
        return moduleModel
                .getExtensionLoader(ConditionMatcherFactory.class)
                .getExtension("param")
                .createMatcher(key, moduleModel);
    }

    /**
     * 匹配调用器。判定条件为 {@code doMatch(url, param, null, matchMatcher)}。
     *
     * @param url 本次操作使用的 URL
     * @param param 参数
     * @return 条件是否成立
     */
    private boolean matchInvoker(URL url, URL param) {
        return doMatch(url, param, null, matchMatcher);
    }

    /**
     * {@code !matcher.isMatch(sample, param, invocation, false)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code url.toOriginalMap}。
     *
     * @param url 本次操作使用的 URL
     * @param param 参数
     * @param invocation 本次调用描述
     * @param matcher 匹配器
     * @return 条件是否成立
     */
    private boolean doMatch(URL url, URL param, Invocation invocation, ConditionMatcher matcher) {
        Map<String, String> sample = url.toOriginalMap();
        if (!matcher.isMatch(sample, param, invocation, false)) {
            return false;
        }
        return true;
    }
}
