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
package org.apache.dubbo.rpc.cluster.router.condition.config;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.router.AbstractRouterRule;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.cluster.router.condition.ConditionStateRouter;
import org.apache.dubbo.rpc.cluster.router.condition.MultiDestConditionRouter;
import org.apache.dubbo.rpc.cluster.router.condition.config.model.ConditionRouterRule;
import org.apache.dubbo.rpc.cluster.router.condition.config.model.ConditionRuleParser;
import org.apache.dubbo.rpc.cluster.router.condition.config.model.MultiDestConditionRouterRule;
import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;
import org.apache.dubbo.rpc.cluster.router.state.TailStateRouter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_RULE_PARSING;

/**
 * 消费者的候选地址路由中的 {@code ListenableStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter} 的约定。
 * 主要处理入口为 {@code process}。
 *
 * Abstract router which listens to dynamic configuration
 */
public abstract class ListenableStateRouter<T> extends AbstractStateRouter<T> implements ConfigurationListener {
    /** 字符串常量，取值为 {@code "LISTENABLE_ROUTER"}。 */
    public static final String NAME = "LISTENABLE_ROUTER";

    public static final String RULE_SUFFIX = ".condition-router";

    /** 记录 ListenableStateRouter 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ListenableStateRouter.class);

    /** 路由器规则。 */
    private volatile AbstractRouterRule routerRule;

    /** 在 {@link #doRoute} 中通过 {@code size} 访问的 {@code List}。 */
    private volatile List<ConditionStateRouter<T>> conditionRouters = Collections.emptyList();

    // for v3.1
    /** 在 {@link #doRoute} 中通过 {@code size} 访问的 {@code List}。 */
    private volatile List<MultiDestConditionRouter<T>> multiDestConditionRouters = Collections.emptyList();

    /** 规则键。 */
    private final String ruleKey;

    /**
     * 构造时保存规则键。
     *
     * @param url 本次操作使用的 URL
     * @param ruleKey 规则键
     */
    public ListenableStateRouter(URL url, String ruleKey) {
        super(url);
        this.setForce(false);
        this.init(ruleKey);
        this.ruleKey = ruleKey;
    }

    /**
     * 内部调用 {@link #generateConditions}。
     *
     * @param event 事件
     * @see org.apache.dubbo.common.config.configcenter.ConfigurationListener#process
     */
    @Override
    public synchronized void process(ConfigChangedEvent event) {
        if (logger.isInfoEnabled()) {
            logger.info("Notification of condition rule, change type is: " + event.getChangeType() + ", raw rule is:\n "
                    + event.getContent());
        }

        if (event.getChangeType().equals(ConfigChangeType.DELETED)) {
            routerRule = null;
            conditionRouters = Collections.emptyList();
            // for v3.1
            multiDestConditionRouters = Collections.emptyList();
        } else {
            try {
                routerRule = ConditionRuleParser.parse(event.getContent());
                generateConditions(routerRule);
            } catch (Exception e) {
                logger.error(
                        CLUSTER_FAILED_RULE_PARSING,
                        "Failed to parse the raw condition rule",
                        "",
                        "Failed to parse the raw condition rule and it will not take effect, please check "
                                + "if the condition rule matches with the template, the raw rule is:\n "
                                + event.getContent(),
                        e);
            }
        }
    }

    /**
     * 相关处理委托给 {@code messageHolder.set}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#doRoute
     */
    @Override
    public BitList<Invoker<T>> doRoute(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder,
            Holder<String> messageHolder)
            throws RpcException {
        if (CollectionUtils.isEmpty(invokers)
                || (conditionRouters.size() == 0 && multiDestConditionRouters.size() == 0)) {
            if (needToPrintMessage) {
                messageHolder.set(
                        "Directly return. Reason: Invokers from previous router is empty or conditionRouters is empty.");
            }
            return invokers;
        }

        // We will check enabled status inside each router.
        StringBuilder resultMessage = null;
        if (needToPrintMessage) {
            resultMessage = new StringBuilder();
        }

        List<? extends AbstractStateRouter<T>> routers;
        if (routerRule instanceof MultiDestConditionRouterRule) {
            routers = multiDestConditionRouters;
        } else {
            routers = conditionRouters;
        }

        for (AbstractStateRouter<T> router : routers) {
            invokers = router.route(invokers, url, invocation, needToPrintMessage, nodeHolder);
            if (needToPrintMessage) {
                resultMessage.append(messageHolder.get());
            }
        }

        if (needToPrintMessage) {
            messageHolder.set(resultMessage.toString());
        }

        return invokers;
    }

    /**
     * 检查当前状态。判定条件为 {@code (routerRule != null && routerRule.isForce())}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#isForce
     */
    @Override
    public boolean isForce() {
        return (routerRule != null && routerRule.isForce());
    }

    /**
     * 判断规则运行时条件是否成立。
     * 判定条件为 {@code routerRule != null && routerRule.isValid() && routerRule.isRuntime()}。
     *
     * @return 条件是否成立
     */
    private boolean isRuleRuntime() {
        return routerRule != null && routerRule.isValid() && routerRule.isRuntime();
    }

    /**
     * {@code rule == null || !rule.isValid()} 成立时直接结束处理。
     * 相关处理委托给 {@code conditionRouter.setNextRouter}。
     *
     * @param rule 规则
     */
    private void generateConditions(AbstractRouterRule rule) {
        if (rule == null || !rule.isValid()) {
            return;
        }

        if (rule instanceof ConditionRouterRule) {
            this.conditionRouters = ((ConditionRouterRule) rule)
                    .getConditions().stream()
                            .map(condition ->
                                    new ConditionStateRouter<T>(getUrl(), condition, rule.isForce(), rule.isEnabled()))
                            .collect(Collectors.toList());

            for (ConditionStateRouter<T> conditionRouter : this.conditionRouters) {
                conditionRouter.setNextRouter(TailStateRouter.getInstance());
            }
        } else if (rule instanceof MultiDestConditionRouterRule) {
            this.multiDestConditionRouters = ((MultiDestConditionRouterRule) rule)
                    .getConditions().stream()
                            .map(condition -> new MultiDestConditionRouter<T>(
                                    getUrl(), condition, rule.isForce(), rule.isEnabled()))
                            .collect(Collectors.toList());

            for (MultiDestConditionRouter<T> conditionRouter : this.multiDestConditionRouters) {
                conditionRouter.setNextRouter(TailStateRouter.getInstance());
            }
        }
    }

    /**
     * {@code StringUtils.isEmpty(ruleKey)} 成立时直接结束处理。内部调用 {@link #process}。
     *
     * @param ruleKey 规则键
     */
    private synchronized void init(String ruleKey) {
        if (StringUtils.isEmpty(ruleKey)) {
            return;
        }
        String routerKey = ruleKey + RULE_SUFFIX;
        this.getRuleRepository().addListener(routerKey, this);
        String rule = this.getRuleRepository().getRule(routerKey, DynamicConfiguration.DEFAULT_GROUP);
        if (StringUtils.isNotEmpty(rule)) {
            this.process(new ConfigChangedEvent(routerKey, DynamicConfiguration.DEFAULT_GROUP, rule));
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.getRuleRepository().removeListener(ruleKey + RULE_SUFFIX, this)}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#stop
     */
    @Override
    public void stop() {
        this.getRuleRepository().removeListener(ruleKey + RULE_SUFFIX, this);
    }
}
