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
package org.apache.dubbo.rpc.cluster.router.state;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Constants;
import org.apache.dubbo.rpc.cluster.governance.GovernanceRuleRepository;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.ModuleModel;

/**
 * 消费者的候选地址路由中的 {@code AbstractStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.StateRouter} 的约定。
 * 主要处理入口为 {@code route}。
 *
 *
 * The abstract class of StateRoute.
 * @since 3.0
 */
public abstract class AbstractStateRouter<T> implements StateRouter<T> {
    /** 由 {@link #setForce} 更新，{@link #isForce} 读取。 */
    private volatile boolean force = false;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private volatile URL url;

    /** 下一项路由器。由 {@link #setNextRouter} 更新，{@link #getNextRouter} 读取。 */
    private volatile StateRouter<T> nextRouter = null;

    /** 规则仓库。保存 {@link #getRuleRepository} 返回的值。 */
    private final GovernanceRuleRepository ruleRepository;

    /**
     * Should continue route if current router's result is empty
     */
    private final boolean shouldFailFast;

    /** 模块作用域模型。 */
    protected ModuleModel moduleModel;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractStateRouter(URL url) {
        moduleModel = url.getOrDefaultModuleModel();
        this.ruleRepository =
                moduleModel.getExtensionLoader(GovernanceRuleRepository.class).getDefaultExtension();
        this.url = url;
        this.shouldFailFast = Boolean.parseBoolean(
                ConfigurationUtils.getProperty(moduleModel, Constants.SHOULD_FAIL_FAST_KEY, "true"));
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#getUrl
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
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#isRuntime
     */
    @Override
    public boolean isRuntime() {
        return true;
    }

    /**
     * 返回字段 {@code force}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#isForce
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
     * 读取规则仓库。
     *
     * @return 规则仓库
     */
    public GovernanceRuleRepository getRuleRepository() {
        return this.ruleRepository;
    }

    /**
     * 读取下一项路由器。
     *
     * @return 下一项路由器
     */
    public StateRouter<T> getNextRouter() {
        return nextRouter;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invokers 候选调用器集合
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#notify
     */
    @Override
    public void notify(BitList<Invoker<T>> invokers) {
        // default empty implement
    }

    /**
     * 内部调用 {@link #doRoute}。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @param nodeHolder 节点持有者
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#route
     */
    @Override
    public final BitList<Invoker<T>> route(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder)
            throws RpcException {
        if (needToPrintMessage && (nodeHolder == null || nodeHolder.get() == null)) {
            needToPrintMessage = false;
        }

        RouterSnapshotNode<T> currentNode = null;
        RouterSnapshotNode<T> parentNode = null;
        Holder<String> messageHolder = null;

        // pre-build current node
        if (needToPrintMessage) {
            parentNode = nodeHolder.get();
            currentNode = new RouterSnapshotNode<>(this.getClass().getSimpleName(), invokers.clone());
            parentNode.appendNode(currentNode);

            // set parent node's output size in the first child invoke
            // initial node output size is zero, first child will override it
            if (parentNode.getNodeOutputSize() < invokers.size()) {
                parentNode.setNodeOutputInvokers(invokers.clone());
            }

            messageHolder = new Holder<>();
            nodeHolder.set(currentNode);
        }
        BitList<Invoker<T>> routeResult;
        int diagnosticInput = invokers.size();

        routeResult = doRoute(invokers, url, invocation, needToPrintMessage, nodeHolder, messageHolder);
        if (routeResult != invokers) {
            routeResult = invokers.and(routeResult);
        }
        // check if router support call continue route by itself
        if (!supportContinueRoute()) {
            RpcDiagnostics.route(
                    invocation,
                    getClass().getSimpleName(),
                    diagnosticInput,
                    routeResult.size(),
                    isForce(),
                    isRuntime());
            // use current node's result as next node's parameter
            if (!shouldFailFast || !routeResult.isEmpty()) {
                routeResult = continueRoute(routeResult, url, invocation, needToPrintMessage, nodeHolder);
            }
        }

        // post-build current node
        if (needToPrintMessage) {
            currentNode.setRouterMessage(messageHolder.get());
            if (currentNode.getNodeOutputSize() == 0) {
                // no child call
                currentNode.setNodeOutputInvokers(routeResult.clone());
            }
            currentNode.setChainOutputInvokers(routeResult.clone());
            nodeHolder.set(parentNode);
        }
        return routeResult;
    }

    /**
     * 实现 {@code doRoute} 时以候选调用器集合、URL为输入，返回 {@code BitList<Invoker<T>>} 类型的结果。
     *
     * Filter invokers with current routing rule and only return the invokers that comply with the rule.
     *
     * @param invokers all invokers to be routed
     * @param url consumerUrl
     * @param invocation invocation
     * @param needToPrintMessage should current router print message
     * @param nodeHolder RouterSnapshotNode In general, router itself no need to care this param, just pass to continueRoute
     * @param messageHolder message holder when router should current router print message
     * @return routed result
     */
    protected abstract BitList<Invoker<T>> doRoute(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder,
            Holder<String> messageHolder)
            throws RpcException;

    /**
     * 内部调用 {@link #supportContinueRoute}。
     *
     * Call next router to get result
     *
     * @param invokers current router filtered invokers
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @param nodeHolder 节点持有者
     */
    protected final BitList<Invoker<T>> continueRoute(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder) {
        if (supportContinueRoute()) {
            // Custom routers call continueRoute themselves; capture their own output before the next router runs.
            RpcDiagnostics.route(invocation, getClass().getSimpleName(), -1, invokers.size(), isForce(), isRuntime());
        }
        if (nextRouter != null) {
            return nextRouter.route(invokers, url, invocation, needToPrintMessage, nodeHolder);
        } else {
            return invokers;
        }
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * Whether current router's implementation support call
     * {@link AbstractStateRouter#continueRoute(BitList, URL, Invocation, boolean, Holder)}
     * by router itself.
     *
     * @return support or not
     */
    protected boolean supportContinueRoute() {
        return false;
    }

    /**
     * 设置下一项路由器。
     *
     * Next Router node state is maintained by AbstractStateRouter and this method is not allow to override.
     * If a specified router wants to control the behaviour of continue route or not,
     * please override {@link AbstractStateRouter#supportContinueRoute()}
     *
     * @param nextRouter 下一项路由器
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#setNextRouter
     */
    @Override
    public final void setNextRouter(StateRouter<T> nextRouter) {
        this.nextRouter = nextRouter;
    }

    /**
     * 结果取自 {@code doBuildSnapshot() + " v \n" + nextRouter.buildSnapshot()}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#buildSnapshot
     */
    @Override
    public final String buildSnapshot() {
        return doBuildSnapshot() + "            v \n" + nextRouter.buildSnapshot();
    }

    /**
     * 返回路径中使用 {@code this.getClass().getSimpleName() + " not support\n"} 作为结果。
     */
    protected String doBuildSnapshot() {
        return this.getClass().getSimpleName() + " not support\n";
    }
}
