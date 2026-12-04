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
package org.apache.dubbo.rpc.cluster.router.script.config;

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
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.cluster.router.script.ScriptStateRouter;
import org.apache.dubbo.rpc.cluster.router.script.config.model.ScriptRule;
import org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_TAG_ROUTE_EMPTY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_TAG_ROUTE_INVALID;
import static org.apache.dubbo.common.utils.StringUtils.isEmpty;
import static org.apache.dubbo.rpc.cluster.Constants.DEFAULT_SCRIPT_TYPE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.FORCE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RULE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.RUNTIME_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.TYPE_KEY;

/**
 * 消费者的候选地址路由中的 {@code AppScriptStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter} 的约定。
 * 主要处理入口为 {@code process}。
 */
public class AppScriptStateRouter<T> extends AbstractStateRouter<T> implements ConfigurationListener {
    /** 记录 AppScriptStateRouter 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(AppScriptStateRouter.class);

    private static final String RULE_SUFFIX = ".script-router";

    /** 路由器状态。 */
    private volatile RouterState<T> routerState;

    /** 应用。 */
    private String application;

    /**
     * 保存消费者的候选地址路由所需的规则、路由器。
     */
    private static final class RouterState<T> {
        /** 规则。 */
        private final ScriptRule rule;

        /** 路由器。 */
        private final ScriptStateRouter<T> router;

        /**
         * 构造时保存规则、路由器。
         *
         * @param rule 规则
         * @param router 路由器
         */
        private RouterState(ScriptRule rule, ScriptStateRouter<T> router) {
            this.rule = rule;
            this.router = router;
        }
    }

    /**
     * 将 {@code url} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public AppScriptStateRouter(URL url) {
        super(url);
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
            Holder<RouterSnapshotNode<T>> routerSnapshotNodeHolder,
            Holder<String> messageHolder)
            throws RpcException {
        RouterState<T> state = routerState;
        if (state == null || state.router == null || !state.rule.isValid() || !state.rule.isEnabled()) {
            if (needToPrintMessage) {
                messageHolder.set(
                        "Directly return from script router. Reason: Invokers from previous router is empty or script is not enabled. Script rule is: "
                                + (state == null ? "null" : state.rule.getRawRule()));
            }
            return invokers;
        }

        invokers = state.router.route(invokers, url, invocation, needToPrintMessage, routerSnapshotNodeHolder);

        if (needToPrintMessage) {
            messageHolder.set(messageHolder.get());
        }

        return invokers;
    }

    /**
     * 相关处理委托给 {@code event.getChangeType}。
     *
     * @param event 事件
     * @see org.apache.dubbo.common.config.configcenter.ConfigurationListener#process
     */
    @Override
    public synchronized void process(ConfigChangedEvent event) {
        if (logger.isDebugEnabled()) {
            logger.debug("Notification of script rule change, type is: " + event.getChangeType() + ", raw rule is:\n "
                    + event.getContent());
        }

        try {
            if (event.getChangeType().equals(ConfigChangeType.DELETED)) {
                routerState = null;
            } else {
                ScriptRule scriptRule = ScriptRule.parse(event.getContent());
                URL scriptUrl = getUrl().addParameter(
                                TYPE_KEY,
                                isEmpty(scriptRule.getType()) ? DEFAULT_SCRIPT_TYPE_KEY : scriptRule.getType())
                        .addParameterAndEncoded(RULE_KEY, scriptRule.getScript())
                        .addParameter(FORCE_KEY, scriptRule.isForce())
                        .addParameter(RUNTIME_KEY, scriptRule.isRuntime());
                routerState = new RouterState<>(scriptRule, new ScriptStateRouter<>(scriptUrl));
            }
        } catch (Exception e) {
            logger.error(
                    CLUSTER_TAG_ROUTE_INVALID,
                    "Failed to parse the raw tag router rule",
                    "",
                    "Failed to parse the raw tag router rule and it will not take effect, please check if the "
                            + "rule matches with the template, the raw rule is:\n ",
                    e);
        }
    }

    /**
     * {@code CollectionUtils.isEmpty(invokers)} 成立时直接结束处理。内部调用 {@link #process}。
     *
     * @param invokers 候选调用器集合
     * @see org.apache.dubbo.rpc.cluster.router.state.AbstractStateRouter#notify
     */
    @Override
    public void notify(BitList<Invoker<T>> invokers) {
        if (CollectionUtils.isEmpty(invokers)) {
            return;
        }

        Invoker<T> invoker = invokers.get(0);
        URL url = invoker.getUrl();
        String providerApplication = url.getRemoteApplication();

        if (isEmpty(providerApplication)) {
            logger.error(
                    CLUSTER_TAG_ROUTE_EMPTY,
                    "tag router get providerApplication is empty",
                    "",
                    "TagRouter must getConfig from or subscribe to a specific application, but the application "
                            + "in this TagRouter is not specified.");
            return;
        }

        synchronized (this) {
            if (!providerApplication.equals(application)) {
                if (StringUtils.isNotEmpty(application)) {
                    this.getRuleRepository().removeListener(application + RULE_SUFFIX, this);
                }
                String key = providerApplication + RULE_SUFFIX;
                this.getRuleRepository().addListener(key, this);
                application = providerApplication;
                String rawRule = this.getRuleRepository().getRule(key, DynamicConfiguration.DEFAULT_GROUP);
                if (StringUtils.isNotEmpty(rawRule)) {
                    this.process(new ConfigChangedEvent(key, DynamicConfiguration.DEFAULT_GROUP, rawRule));
                }
            }
        }
    }

    /**
     * 相关处理委托给 {@code this.getRuleRepository}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#stop
     */
    @Override
    public void stop() {
        if (StringUtils.isNotEmpty(application)) {
            this.getRuleRepository().removeListener(application + RULE_SUFFIX, this);
        }
    }

    // for testing purpose
    public void setScriptRule(ScriptRule scriptRule) {
        RouterState<T> state = routerState;
        routerState = scriptRule == null ? null : new RouterState<>(scriptRule, state == null ? null : state.router);
    }
}
