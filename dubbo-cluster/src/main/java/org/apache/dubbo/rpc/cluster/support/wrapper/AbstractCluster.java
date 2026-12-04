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
package org.apache.dubbo.rpc.cluster.support.wrapper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Cluster;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.LoadBalance;
import org.apache.dubbo.rpc.cluster.filter.FilterChainBuilder;
import org.apache.dubbo.rpc.cluster.filter.InvocationInterceptorBuilder;
import org.apache.dubbo.rpc.cluster.interceptor.ClusterInterceptor;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import java.util.List;

import static org.apache.dubbo.common.constants.CommonConstants.CLUSTER_INTERCEPTOR_COMPATIBLE_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.INVOCATION_INTERCEPTOR_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.REFERENCE_FILTER_KEY;

/**
 * 集群调用与容错中的 {@code AbstractCluster}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.Cluster} 的约定。
 * 主要处理入口为 {@code buildClusterInterceptors}。
 */
public abstract class AbstractCluster implements Cluster {

    /**
     * 内部调用 {@link #buildInterceptorInvoker}。
     *
     * @param clusterInvoker 集群调用器
     * @return 供上层发起调用的 Invoker
     */
    private <T> Invoker<T> buildClusterInterceptors(AbstractClusterInvoker<T> clusterInvoker) {
        AbstractClusterInvoker<T> last = buildInterceptorInvoker(new ClusterFilterInvoker<>(clusterInvoker));

        if (Boolean.parseBoolean(ConfigurationUtils.getProperty(
                clusterInvoker.getDirectory().getConsumerUrl().getScopeModel(),
                CLUSTER_INTERCEPTOR_COMPATIBLE_KEY,
                "false"))) {
            return build27xCompatibleClusterInterceptors(clusterInvoker, last);
        }
        return last;
    }

    /**
     * {@code buildFilterChain} 成立时返回 {@code buildClusterInterceptors(doJoin(directory))}。
     * 内部调用 {@link #buildClusterInterceptors}。
     *
     * @param directory 调用目录
     * @see org.apache.dubbo.rpc.cluster.Cluster#join
     */
    @Override
    public <T> Invoker<T> join(Directory<T> directory, boolean buildFilterChain) throws RpcException {
        if (buildFilterChain) {
            return buildClusterInterceptors(doJoin(directory));
        } else {
            return doJoin(directory);
        }
    }

    /**
     * {@code CollectionUtils.isEmpty(builders)} 成立时返回 {@code invoker}。
     * 相关处理委托给 {@code ScopeModelUtil.getApplicationModel}。
     *
     * @param invoker 调用器
     */
    private <T> AbstractClusterInvoker<T> buildInterceptorInvoker(AbstractClusterInvoker<T> invoker) {
        List<InvocationInterceptorBuilder> builders = ScopeModelUtil.getApplicationModel(
                        invoker.getUrl().getScopeModel())
                .getExtensionLoader(InvocationInterceptorBuilder.class)
                .getActivateExtensions();
        if (CollectionUtils.isEmpty(builders)) {
            return invoker;
        }
        return new InvocationInterceptorInvoker<>(invoker, builders);
    }

    /**
     * 实现 {@code doJoin} 时以调用目录为输入，返回 {@code AbstractClusterInvoker<T>} 类型的结果。
     *
     * @param directory 调用目录
     */
    protected abstract <T> AbstractClusterInvoker<T> doJoin(Directory<T> directory) throws RpcException;

    /**
     * 集群调用与容错中的 {@code ClusterFilterInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     */
    static class ClusterFilterInvoker<T> extends AbstractClusterInvoker<T> {
        /** 过滤器调用器。保存 {@link #getFilterInvoker} 返回的值。 */
        private final ClusterInvoker<T> filterInvoker;

        /**
         * 使用调用器 创建 {@code ClusterFilterInvoker}。
         *
         * @param invoker 调用器
         */
        public ClusterFilterInvoker(AbstractClusterInvoker<T> invoker) {
            List<FilterChainBuilder> builders = ScopeModelUtil.getApplicationModel(
                            invoker.getUrl().getScopeModel())
                    .getExtensionLoader(FilterChainBuilder.class)
                    .getActivateExtensions();
            if (CollectionUtils.isEmpty(builders)) {
                filterInvoker = invoker;
            } else {
                ClusterInvoker<T> tmpInvoker = invoker;
                for (FilterChainBuilder builder : builders) {
                    tmpInvoker = builder.buildClusterInvokerChain(
                            tmpInvoker, REFERENCE_FILTER_KEY, CommonConstants.CONSUMER);
                }
                filterInvoker = tmpInvoker;
            }
        }

        /**
         * 结果取自 {@code filterInvoker.invoke(invocation)}。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            return filterInvoker.invoke(invocation);
        }

        /**
         * 读取调用目录。结果取自 {@code filterInvoker.getDirectory()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getDirectory
         */
        @Override
        public Directory<T> getDirectory() {
            return filterInvoker.getDirectory();
        }

        /**
         * 读取注册中心URL。结果取自 {@code filterInvoker.getRegistryUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getRegistryUrl
         */
        @Override
        public URL getRegistryUrl() {
            return filterInvoker.getRegistryUrl();
        }

        /**
         * 判断销毁条件是否成立。判定条件为 {@code filterInvoker.isDestroyed()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#isDestroyed
         */
        @Override
        public boolean isDestroyed() {
            return filterInvoker.isDestroyed();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code filterInvoker.destroy()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#destroy
         */
        @Override
        public void destroy() {
            filterInvoker.destroy();
        }

        /**
         * 读取URL。结果取自 {@code filterInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getUrl
         */
        @Override
        public URL getUrl() {
            return filterInvoker.getUrl();
        }

        /**
         * 此实现固定返回 {@code null}。
         *
         * The only purpose is to build a interceptor chain, so the cluster related logic doesn't matter.
         * Use ClusterInvoker<T> to replace AbstractClusterInvoker<T> in the future.
         *
         * @param invocation 本次调用描述
         * @param invokers 候选调用器集合
         * @param loadbalance 负载均衡策略
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#doInvoke
         */
        @Override
        protected Result doInvoke(Invocation invocation, List<Invoker<T>> invokers, LoadBalance loadbalance)
                throws RpcException {
            return null;
        }

        /**
         * 读取过滤器调用器。
         *
         * @return 过滤器调用器
         */
        public ClusterInvoker<T> getFilterInvoker() {
            return filterInvoker;
        }
    }

    /**
     * 集群调用与容错中的 {@code InvocationInterceptorInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     */
    static class InvocationInterceptorInvoker<T> extends AbstractClusterInvoker<T> {
        /** 由 {@link #invoke} 执行调用的{@code ClusterInvoker<T>}。 */
        private ClusterInvoker<T> interceptorInvoker;

        /**
         * 使用调用器、{@code builders} 创建 {@code InvocationInterceptorInvoker}。
         *
         * @param invoker 调用器
         */
        public InvocationInterceptorInvoker(
                AbstractClusterInvoker<T> invoker, List<InvocationInterceptorBuilder> builders) {
            ClusterInvoker<T> tmpInvoker = invoker;
            for (InvocationInterceptorBuilder builder : builders) {
                tmpInvoker = builder.buildClusterInterceptorChain(
                        tmpInvoker, INVOCATION_INTERCEPTOR_KEY, CommonConstants.CONSUMER);
            }
            interceptorInvoker = tmpInvoker;
        }

        /**
         * 结果取自 {@code interceptorInvoker.invoke(invocation)}。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            return interceptorInvoker.invoke(invocation);
        }

        /**
         * 读取调用目录。结果取自 {@code interceptorInvoker.getDirectory()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getDirectory
         */
        @Override
        public Directory<T> getDirectory() {
            return interceptorInvoker.getDirectory();
        }

        /**
         * 读取注册中心URL。结果取自 {@code interceptorInvoker.getRegistryUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getRegistryUrl
         */
        @Override
        public URL getRegistryUrl() {
            return interceptorInvoker.getRegistryUrl();
        }

        /**
         * 判断销毁条件是否成立。判定条件为 {@code interceptorInvoker.isDestroyed()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#isDestroyed
         */
        @Override
        public boolean isDestroyed() {
            return interceptorInvoker.isDestroyed();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code interceptorInvoker.destroy()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#destroy
         */
        @Override
        public void destroy() {
            interceptorInvoker.destroy();
        }

        /**
         * 读取URL。结果取自 {@code interceptorInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getUrl
         */
        @Override
        public URL getUrl() {
            return interceptorInvoker.getUrl();
        }

        /**
         * 此实现固定返回 {@code null}。
         *
         * The only purpose is to build a interceptor chain, so the cluster related logic doesn't matter.
         * Use ClusterInvoker<T> to replace AbstractClusterInvoker<T> in the future.
         *
         * @param invocation 本次调用描述
         * @param invokers 候选调用器集合
         * @param loadbalance 负载均衡策略
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#doInvoke
         */
        @Override
        protected Result doInvoke(Invocation invocation, List<Invoker<T>> invokers, LoadBalance loadbalance)
                throws RpcException {
            return null;
        }
    }

    /**
     * 相关处理委托给 {@code ScopeModelUtil.getApplicationModel}。
     *
     * @param clusterInvoker 集群调用器
     * @param last 末项
     */
    @Deprecated
    private <T> ClusterInvoker<T> build27xCompatibleClusterInterceptors(
            AbstractClusterInvoker<T> clusterInvoker, AbstractClusterInvoker<T> last) {
        List<ClusterInterceptor> interceptors = ScopeModelUtil.getApplicationModel(
                        clusterInvoker.getUrl().getScopeModel())
                .getExtensionLoader(ClusterInterceptor.class)
                .getActivateExtensions();

        if (!interceptors.isEmpty()) {
            for (int i = interceptors.size() - 1; i >= 0; i--) {
                final ClusterInterceptor interceptor = interceptors.get(i);
                final AbstractClusterInvoker<T> next = last;
                last = new InterceptorInvokerNode<>(clusterInvoker, interceptor, next);
            }
        }
        return last;
    }

    /**
     * 集群调用与容错中的 {@code InterceptorInvokerNode}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     */
    @Deprecated
    static class InterceptorInvokerNode<T> extends AbstractClusterInvoker<T> {

        /** 集群调用器。 */
        private final AbstractClusterInvoker<T> clusterInvoker;

        /** 在 {@link #invoke} 中通过 {@code before} 访问的 {@code ClusterInterceptor}。 */
        private final ClusterInterceptor interceptor;

        /** 下一项。 */
        private final AbstractClusterInvoker<T> next;

        /**
         * 构造时保存集群调用器、{@code interceptor}、下一项。
         *
         * @param clusterInvoker 集群调用器
         * @param next 下一项
         */
        public InterceptorInvokerNode(
                AbstractClusterInvoker<T> clusterInvoker,
                ClusterInterceptor interceptor,
                AbstractClusterInvoker<T> next) {
            this.clusterInvoker = clusterInvoker;
            this.interceptor = interceptor;
            this.next = next;
        }

        /**
         * 读取接口。结果取自 {@code clusterInvoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return clusterInvoker.getInterface();
        }

        /**
         * 读取URL。结果取自 {@code clusterInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#getUrl
         */
        @Override
        public URL getUrl() {
            return clusterInvoker.getUrl();
        }

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code clusterInvoker.isAvailable()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return clusterInvoker.isAvailable();
        }

        /**
         * 相关处理委托给 {@code interceptor.before}。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            Result asyncResult;
            try {
                interceptor.before(next, invocation);
                asyncResult = interceptor.intercept(next, invocation);
            } catch (Exception e) {
                // onError callback
                if (interceptor instanceof ClusterInterceptor.Listener) {
                    ClusterInterceptor.Listener listener = (ClusterInterceptor.Listener) interceptor;
                    listener.onError(e, clusterInvoker, invocation);
                }
                throw e;
            } finally {
                interceptor.after(next, invocation);
            }
            return asyncResult.whenCompleteWithContext((r, t) -> {
                // onResponse callback
                if (interceptor instanceof ClusterInterceptor.Listener) {
                    ClusterInterceptor.Listener listener = (ClusterInterceptor.Listener) interceptor;
                    if (t == null) {
                        listener.onMessage(r, clusterInvoker, invocation);
                    } else {
                        listener.onError(t, clusterInvoker, invocation);
                    }
                }
            });
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code clusterInvoker.destroy()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#destroy
         */
        @Override
        public void destroy() {
            clusterInvoker.destroy();
        }

        /**
         * 转换为字符串。结果取自 {@code clusterInvoker.toString()}。
         *
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#toString
         */
        @Override
        public String toString() {
            return clusterInvoker.toString();
        }

        /**
         * 此实现固定返回 {@code null}。
         *
         * @param invocation 本次调用描述
         * @param invokers 候选调用器集合
         * @param loadbalance 负载均衡策略
         * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#doInvoke
         */
        @Override
        protected Result doInvoke(Invocation invocation, List<Invoker<T>> invokers, LoadBalance loadbalance)
                throws RpcException {
            // The only purpose is to build an interceptor chain, so the cluster related logic doesn't matter.
            return null;
        }
    }
}
