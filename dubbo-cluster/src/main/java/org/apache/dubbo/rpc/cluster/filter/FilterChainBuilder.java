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
package org.apache.dubbo.rpc.cluster.filter;

import org.apache.dubbo.common.Experimental;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.BaseFilter;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.InvocationProfilerUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.ListenableFilter;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;

import java.util.List;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_EXECUTE_FILTER_EXCEPTION;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.extension.ExtensionScope.APPLICATION;

/**
 * 过滤器链组装的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(value = "default", scope = APPLICATION)
public interface FilterChainBuilder {
    /**
     * 构造调用器链。
     *
     * build consumer/provider filter chain
     *
     * @param invoker 调用器
     * @param key 键
     * @param group 分组
     * @return 供上层发起调用的 Invoker
     */
    <T> Invoker<T> buildInvokerChain(final Invoker<T> invoker, String key, String group);

    /**
     * 构造集群调用器链。
     *
     * build consumer cluster filter chain
     *
     * @param invoker 调用器
     * @param key 键
     * @param group 分组
     */
    <T> ClusterInvoker<T> buildClusterInvokerChain(final ClusterInvoker<T> invoker, String key, String group);

    /**
     * 过滤器链组装中的 {@code FilterChainNode}。
     * 承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
     *
     * Works on provider side
     *
     * @param <T>
     * @param <TYPE>
     */
    class FilterChainNode<T, TYPE extends Invoker<T>, FILTER extends BaseFilter> implements Invoker<T> {
        /** 原始调用器。保存 {@link #getOriginalInvoker} 返回的值。 */
        TYPE originalInvoker;

        /** 下一项节点。 */
        Invoker<T> nextNode;

        /** 过滤器。 */
        FILTER filter;

        /**
         * 构造时保存原始调用器、下一项节点、过滤器。
         *
         * @param originalInvoker 原始调用器
         * @param nextNode 下一项节点
         * @param filter 过滤器
         */
        public FilterChainNode(TYPE originalInvoker, Invoker<T> nextNode, FILTER filter) {
            this.originalInvoker = originalInvoker;
            this.nextNode = nextNode;
            this.filter = filter;
        }

        /**
         * 读取原始调用器。
         *
         * @return 原始调用器
         */
        public TYPE getOriginalInvoker() {
            return originalInvoker;
        }

        /**
         * 读取接口。结果取自 {@code originalInvoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.Invoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return originalInvoker.getInterface();
        }

        /**
         * 读取URL。结果取自 {@code originalInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.common.Node#getUrl
         */
        @Override
        public URL getUrl() {
            return originalInvoker.getUrl();
        }

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code originalInvoker.isAvailable()}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return originalInvoker.isAvailable();
        }

        /**
         * 通过 {@code filter} 委托执行调用。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.Invoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            Result asyncResult;
            try {
                InvocationProfilerUtils.enterDetailProfiler(
                        invocation, () -> "Filter " + filter.getClass().getName() + " invoke.");
                asyncResult = filter.invoke(nextNode, invocation);
            } catch (Exception e) {
                InvocationProfilerUtils.releaseDetailProfiler(invocation);
                if (filter instanceof ListenableFilter) {
                    ListenableFilter listenableFilter = ((ListenableFilter) filter);
                    try {
                        Filter.Listener listener = listenableFilter.listener(invocation);
                        if (listener != null) {
                            listener.onError(e, originalInvoker, invocation);
                        }
                    } finally {
                        listenableFilter.removeListener(invocation);
                    }
                } else if (filter instanceof FILTER.Listener) {
                    FILTER.Listener listener = (FILTER.Listener) filter;
                    listener.onError(e, originalInvoker, invocation);
                }
                throw e;
            } finally {

            }
            return asyncResult.whenCompleteWithContext((r, t) -> {
                InvocationProfilerUtils.releaseDetailProfiler(invocation);
                if (filter instanceof ListenableFilter) {
                    ListenableFilter listenableFilter = ((ListenableFilter) filter);
                    Filter.Listener listener = listenableFilter.listener(invocation);
                    try {
                        if (listener != null) {
                            if (t == null) {
                                listener.onResponse(r, originalInvoker, invocation);
                            } else {
                                listener.onError(t, originalInvoker, invocation);
                            }
                        }
                    } finally {
                        listenableFilter.removeListener(invocation);
                    }
                } else if (filter instanceof FILTER.Listener) {
                    FILTER.Listener listener = (FILTER.Listener) filter;
                    if (t == null) {
                        listener.onResponse(r, originalInvoker, invocation);
                    } else {
                        listener.onError(t, originalInvoker, invocation);
                    }
                }
            });
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code originalInvoker.destroy()}。
         *
         * @see org.apache.dubbo.common.Node#destroy
         */
        @Override
        public void destroy() {
            originalInvoker.destroy();
        }

        /**
         * 转换为字符串。结果取自 {@code originalInvoker.toString()}。
         */
        @Override
        public String toString() {
            return originalInvoker.toString();
        }
    }

    /**
     * 过滤器链组装中的 {@code ClusterFilterChainNode}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.filter.FilterChainBuilder.FilterChainNode} 的约定。
     *
     * Works on consumer side
     *
     * @param <T>
     * @param <TYPE>
     */
    class ClusterFilterChainNode<T, TYPE extends ClusterInvoker<T>, FILTER extends BaseFilter>
            extends FilterChainNode<T, TYPE, FILTER> implements ClusterInvoker<T> {
        /**
         * 将 {@code originalInvoker, nextNode, filter} 传给父类构造器。
         *
         * @param originalInvoker 原始调用器
         * @param nextNode 下一项节点
         * @param filter 过滤器
         */
        public ClusterFilterChainNode(TYPE originalInvoker, Invoker<T> nextNode, FILTER filter) {
            super(originalInvoker, nextNode, filter);
        }

        /**
         * 读取注册中心URL。结果取自 {@code getOriginalInvoker().getRegistryUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
         */
        @Override
        public URL getRegistryUrl() {
            return getOriginalInvoker().getRegistryUrl();
        }

        /**
         * 读取调用目录。结果取自 {@code getOriginalInvoker().getDirectory()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
         */
        @Override
        public Directory<T> getDirectory() {
            return getOriginalInvoker().getDirectory();
        }

        /**
         * 判断销毁条件是否成立。判定条件为 {@code getOriginalInvoker().isDestroyed()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
         */
        @Override
        public boolean isDestroyed() {
            return getOriginalInvoker().isDestroyed();
        }
    }

    /**
     * 过滤器链组装中的 {@code CallbackRegistrationInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
     */
    class CallbackRegistrationInvoker<T, FILTER extends BaseFilter> implements Invoker<T> {
        /** 记录 CallbackRegistrationInvoker 的运行日志。 */
        private static final ErrorTypeAwareLogger LOGGER =
                LoggerFactory.getErrorTypeAwareLogger(CallbackRegistrationInvoker.class);

        /** 过滤器调用器。保存 {@link #getFilterInvoker} 返回的值。 */
        final Invoker<T> filterInvoker;

        final List<FILTER> filters;

        /**
         * 构造时保存过滤器调用器、{@code filters}。
         *
         * @param filterInvoker 过滤器调用器
         */
        public CallbackRegistrationInvoker(Invoker<T> filterInvoker, List<FILTER> filters) {
            this.filterInvoker = filterInvoker;
            this.filters = filters;
        }

        /**
         * 通过 {@code filterInvoker} 委托执行调用。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.Invoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            Result asyncResult = filterInvoker.invoke(invocation);
            asyncResult.whenCompleteWithContext((r, t) -> {
                RuntimeException filterRuntimeException = null;
                for (int i = filters.size() - 1; i >= 0; i--) {
                    FILTER filter = filters.get(i);
                    try {
                        InvocationProfilerUtils.releaseDetailProfiler(invocation);
                        if (filter instanceof ListenableFilter) {
                            ListenableFilter listenableFilter = ((ListenableFilter) filter);
                            Filter.Listener listener = listenableFilter.listener(invocation);
                            try {
                                if (listener != null) {
                                    if (t == null) {
                                        listener.onResponse(r, filterInvoker, invocation);
                                    } else {
                                        listener.onError(t, filterInvoker, invocation);
                                    }
                                }
                            } finally {
                                listenableFilter.removeListener(invocation);
                            }
                        } else if (filter instanceof FILTER.Listener) {
                            FILTER.Listener listener = (FILTER.Listener) filter;
                            if (t == null) {
                                listener.onResponse(r, filterInvoker, invocation);
                            } else {
                                listener.onError(t, filterInvoker, invocation);
                            }
                        }
                    } catch (RuntimeException runtimeException) {
                        LOGGER.error(
                                CLUSTER_EXECUTE_FILTER_EXCEPTION,
                                "the custom filter is abnormal",
                                "",
                                String.format(
                                        "Exception occurred while executing the %s filter named %s.",
                                        i, filter.getClass().getSimpleName()));
                        if (LOGGER.isDebugEnabled()) {
                            LOGGER.debug(String.format(
                                    "Whole filter list is: %s",
                                    filters.stream()
                                            .map(tmpFilter ->
                                                    tmpFilter.getClass().getSimpleName())
                                            .collect(Collectors.toList())));
                        }
                        filterRuntimeException = runtimeException;
                        t = runtimeException;
                    }
                }
                if (filterRuntimeException != null) {
                    throw filterRuntimeException;
                }
            });

            return asyncResult;
        }

        /**
         * 读取过滤器调用器。
         *
         * @return 过滤器调用器
         */
        public Invoker<T> getFilterInvoker() {
            return filterInvoker;
        }

        /**
         * 读取接口。结果取自 {@code filterInvoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.Invoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return filterInvoker.getInterface();
        }

        /**
         * 读取URL。结果取自 {@code filterInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.common.Node#getUrl
         */
        @Override
        public URL getUrl() {
            return filterInvoker.getUrl();
        }

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code filterInvoker.isAvailable()}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return filterInvoker.isAvailable();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code filterInvoker.destroy()}。
         *
         * @see org.apache.dubbo.common.Node#destroy
         */
        @Override
        public void destroy() {
            filterInvoker.destroy();
        }
    }

    /**
     * 过滤器链组装中的 {@code ClusterCallbackRegistrationInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.filter.FilterChainBuilder.CallbackRegistrationInvoker} 的约定。
     */
    class ClusterCallbackRegistrationInvoker<T, FILTER extends BaseFilter>
            extends CallbackRegistrationInvoker<T, FILTER> implements ClusterInvoker<T> {
        /** 原始调用器。保存 {@link #getOriginalInvoker} 返回的值。 */
        private ClusterInvoker<T> originalInvoker;

        /**
         * 构造时保存原始调用器。
         *
         * @param originalInvoker 原始调用器
         * @param filterInvoker 过滤器调用器
         */
        public ClusterCallbackRegistrationInvoker(
                ClusterInvoker<T> originalInvoker, Invoker<T> filterInvoker, List<FILTER> filters) {
            super(filterInvoker, filters);
            this.originalInvoker = originalInvoker;
        }

        /**
         * 读取原始调用器。
         *
         * @return 原始调用器
         */
        public ClusterInvoker<T> getOriginalInvoker() {
            return originalInvoker;
        }

        /**
         * 读取注册中心URL。结果取自 {@code getOriginalInvoker().getRegistryUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
         */
        @Override
        public URL getRegistryUrl() {
            return getOriginalInvoker().getRegistryUrl();
        }

        /**
         * 读取调用目录。结果取自 {@code getOriginalInvoker().getDirectory()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
         */
        @Override
        public Directory<T> getDirectory() {
            return getOriginalInvoker().getDirectory();
        }

        /**
         * 判断销毁条件是否成立。判定条件为 {@code getOriginalInvoker().isDestroyed()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
         */
        @Override
        public boolean isDestroyed() {
            return getOriginalInvoker().isDestroyed();
        }
    }

    /**
     * 过滤器链组装中的 {@code CopyOfFilterChainNode}。
     * 承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
     */
    @Experimental(
            "Works for the same purpose as FilterChainNode, replace FilterChainNode with this one when proved stable enough")
    class CopyOfFilterChainNode<T, TYPE extends Invoker<T>, FILTER extends BaseFilter> implements Invoker<T> {
        /** 记录 CopyOfFilterChainNode 的运行日志。 */
        private static final ErrorTypeAwareLogger LOGGER =
                LoggerFactory.getErrorTypeAwareLogger(CopyOfFilterChainNode.class);

        /** 原始调用器。保存 {@link #getOriginalInvoker} 返回的值。 */
        TYPE originalInvoker;

        /** 下一项节点。 */
        Invoker<T> nextNode;

        /** 过滤器。 */
        FILTER filter;

        /**
         * 构造时保存原始调用器、下一项节点、过滤器。
         *
         * @param originalInvoker 原始调用器
         * @param nextNode 下一项节点
         * @param filter 过滤器
         */
        public CopyOfFilterChainNode(TYPE originalInvoker, Invoker<T> nextNode, FILTER filter) {
            this.originalInvoker = originalInvoker;
            this.nextNode = nextNode;
            this.filter = filter;
        }

        /**
         * 读取原始调用器。
         *
         * @return 原始调用器
         */
        public TYPE getOriginalInvoker() {
            return originalInvoker;
        }

        /**
         * 读取接口。结果取自 {@code originalInvoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.Invoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return originalInvoker.getInterface();
        }

        /**
         * 读取URL。结果取自 {@code originalInvoker.getUrl()}。
         *
         * @see org.apache.dubbo.common.Node#getUrl
         */
        @Override
        public URL getUrl() {
            return originalInvoker.getUrl();
        }

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code originalInvoker.isAvailable()}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return originalInvoker.isAvailable();
        }

        /**
         * 通过 {@code filter} 委托执行调用。
         *
         * @param invocation 本次调用描述
         * @see org.apache.dubbo.rpc.Invoker#invoke
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            Result asyncResult;
            try {
                InvocationProfilerUtils.enterDetailProfiler(
                        invocation, () -> "Filter " + filter.getClass().getName() + " invoke.");
                asyncResult = filter.invoke(nextNode, invocation);
                if (!(asyncResult instanceof AsyncRpcResult)) {
                    String msg =
                            "The result of filter invocation must be AsyncRpcResult. (If you want to recreate a result, please use AsyncRpcResult.newDefaultAsyncResult.) "
                                    + "Filter class: " + filter.getClass().getName() + ". Result class: "
                                    + asyncResult.getClass().getName() + ".";
                    LOGGER.error(INTERNAL_ERROR, "", "", msg);
                    throw new RpcException(msg);
                }
            } catch (Exception e) {
                InvocationProfilerUtils.releaseDetailProfiler(invocation);
                if (filter instanceof ListenableFilter) {
                    ListenableFilter listenableFilter = ((ListenableFilter) filter);
                    try {
                        Filter.Listener listener = listenableFilter.listener(invocation);
                        if (listener != null) {
                            listener.onError(e, originalInvoker, invocation);
                        }
                    } finally {
                        listenableFilter.removeListener(invocation);
                    }
                } else if (filter instanceof FILTER.Listener) {
                    FILTER.Listener listener = (FILTER.Listener) filter;
                    listener.onError(e, originalInvoker, invocation);
                }
                throw e;
            } finally {

            }
            return asyncResult;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code originalInvoker.destroy()}。
         *
         * @see org.apache.dubbo.common.Node#destroy
         */
        @Override
        public void destroy() {
            originalInvoker.destroy();
        }

        /**
         * 转换为字符串。结果取自 {@code originalInvoker.toString()}。
         */
        @Override
        public String toString() {
            return originalInvoker.toString();
        }
    }

    /**
     * 过滤器链组装中的 {@code CopyOfClusterFilterChainNode}。
     * 承接 {@link org.apache.dubbo.rpc.cluster.filter.FilterChainBuilder.CopyOfFilterChainNode} 的约定。
     */
    @Experimental(
            "Works for the same purpose as ClusterFilterChainNode, replace ClusterFilterChainNode with this one when proved stable enough")
    class CopyOfClusterFilterChainNode<T, TYPE extends ClusterInvoker<T>, FILTER extends BaseFilter>
            extends CopyOfFilterChainNode<T, TYPE, FILTER> implements ClusterInvoker<T> {
        /**
         * 将 {@code originalInvoker, nextNode, filter} 传给父类构造器。
         *
         * @param originalInvoker 原始调用器
         * @param nextNode 下一项节点
         * @param filter 过滤器
         */
        public CopyOfClusterFilterChainNode(TYPE originalInvoker, Invoker<T> nextNode, FILTER filter) {
            super(originalInvoker, nextNode, filter);
        }

        /**
         * 读取注册中心URL。结果取自 {@code getOriginalInvoker().getRegistryUrl()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
         */
        @Override
        public URL getRegistryUrl() {
            return getOriginalInvoker().getRegistryUrl();
        }

        /**
         * 读取调用目录。结果取自 {@code getOriginalInvoker().getDirectory()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
         */
        @Override
        public Directory<T> getDirectory() {
            return getOriginalInvoker().getDirectory();
        }

        /**
         * 判断销毁条件是否成立。判定条件为 {@code getOriginalInvoker().isDestroyed()}。
         *
         * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
         */
        @Override
        public boolean isDestroyed() {
            return getOriginalInvoker().isDestroyed();
        }
    }
}
