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
import org.apache.dubbo.common.utils.Holder;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.router.RouterSnapshotNode;

/**
 * 消费者的候选地址路由中的 {@code TailStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.state.StateRouter} 的约定。
 * 主要处理入口为 {@code route}。
 */
public class TailStateRouter<T> implements StateRouter<T> {
    private static final TailStateRouter INSTANCE = new TailStateRouter();

    /**
     * 读取实例。
     *
     * @return 实例
     */
    @SuppressWarnings("unchecked")
    public static <T> TailStateRouter<T> getInstance() {
        return INSTANCE;
    }

    private TailStateRouter() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param nextRouter 下一项路由器
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#setNextRouter
     */
    @Override
    public void setNextRouter(StateRouter<T> nextRouter) {}

    /**
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#getUrl
     */
    @Override
    public URL getUrl() {
        return null;
    }

    /**
     * 返回路径中使用 {@code invokers} 作为结果。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @param nodeHolder 节点持有者
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#route
     */
    @Override
    public BitList<Invoker<T>> route(
            BitList<Invoker<T>> invokers,
            URL url,
            Invocation invocation,
            boolean needToPrintMessage,
            Holder<RouterSnapshotNode<T>> nodeHolder)
            throws RpcException {
        return invokers;
    }

    /**
     * 判断运行时条件是否成立。该实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#isRuntime
     */
    @Override
    public boolean isRuntime() {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#isForce
     */
    @Override
    public boolean isForce() {
        return false;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invokers 候选调用器集合
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#notify
     */
    @Override
    public void notify(BitList<Invoker<T>> invokers) {}

    /**
     * 该实现固定返回 {@code "TailStateRouter End"}。
     *
     * @see org.apache.dubbo.rpc.cluster.router.state.StateRouter#buildSnapshot
     */
    @Override
    public String buildSnapshot() {
        return "TailStateRouter End";
    }
}
