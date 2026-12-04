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
package org.apache.dubbo.rpc.cluster.router.affinity.config;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.router.condition.config.ListenableStateRouter;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_TAG_ROUTE_EMPTY;
import static org.apache.dubbo.common.utils.StringUtils.isEmpty;

/**
 * 消费者的候选地址路由中的 {@code AffinityProviderAppStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.condition.config.ListenableStateRouter} 的约定。
 *
 * Application level affinity router, "application.affinity-router"
 */
public class AffinityProviderAppStateRouter<T> extends ListenableStateRouter<T> {
    /** 记录 AffinityProviderAppStateRouter 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ListenableStateRouter.class);

    /** 字符串常量，取值为 {@code "AFFINITY_PROVIDER_APP_ROUTER"}。 */
    public static final String NAME = "AFFINITY_PROVIDER_APP_ROUTER";

    /** 应用。 */
    private String application;

    /** 当前应用。 */
    private final String currentApplication;

    /**
     * 使用URL 创建 {@code AffinityProviderAppStateRouter}。
     *
     * @param url 本次操作使用的 URL
     */
    public AffinityProviderAppStateRouter(URL url) {
        super(url, url.getApplication());
        this.currentApplication = url.getApplication();
    }

    /**
     * {@code CollectionUtils.isEmpty(invokers)} 成立时直接结束处理。
     * 相关处理委托给 {@code invoker.getUrl}。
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

        // provider application is empty or equals with the current application
        if (isEmpty(providerApplication)) {
            logger.warn(
                    CLUSTER_TAG_ROUTE_EMPTY,
                    "affinity router get providerApplication is empty, will not subscribe to provider app rules.",
                    "",
                    "");
            return;
        }
        if (providerApplication.equals(currentApplication)) {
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
}
