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
package org.apache.dubbo.rpc.cluster.router;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.Router;
import org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository;

/**
 * 消费者的候选地址路由中的 {@code AbstractRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.Router} 的约定。
 */
public abstract class AbstractRouter implements Router {
    /** 优先级。由 {@link #setPriority} 更新，{@link #getPriority} 读取。 */
    private int priority = DEFAULT_PRIORITY;

    /** 由 {@link #setForce} 更新，{@link #isForce} 读取。 */
    private boolean force = false;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private URL url;

    /** 规则仓库。保存 {@link #getRuleRepository} 返回的值。 */
    private GovernanceRuleRepository ruleRepository;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractRouter(URL url) {
        this.ruleRepository = url.getOrDefaultModuleModel()
                .getExtensionLoader(GovernanceRuleRepository.class)
                .getDefaultExtension();
        this.url = url;
    }

    public AbstractRouter() {}

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    public void setUrl(URL url) {
        this.url = url;
    }

    /**
     * 判断运行时条件是否成立。该实现固定返回 {@code true}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#isRuntime
     */
    @Override
    public boolean isRuntime() {
        return true;
    }

    /**
     * 返回字段 {@code force}。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#isForce
     */
    @Override
    public boolean isForce() {
        return force;
    }

    /**
     * 将 {@code force} 保存到字段 {@code force}。
     */
    public void setForce(boolean force) {
        this.force = force;
    }

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.rpc.cluster.Router#getPriority
     */
    @Override
    public int getPriority() {
        return priority;
    }

    /**
     * 设置优先级。
     *
     * @param priority 优先级
     */
    public void setPriority(int priority) {
        this.priority = priority;
    }

    /**
     * 读取规则仓库。
     *
     * @return 规则仓库
     */
    public GovernanceRuleRepository getRuleRepository() {
        return this.ruleRepository;
    }
}
