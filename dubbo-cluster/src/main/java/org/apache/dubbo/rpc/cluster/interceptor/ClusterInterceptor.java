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
package org.apache.dubbo.rpc.cluster.interceptor;

import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker;

/**
 * 消费端集群调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Different from {@link Filter}, ClusterInterceptor works at the outmost layer, before one specific address/invoker is picked.
 */
@Deprecated
@SPI
public interface ClusterInterceptor {

    /**
     * 实现 {@code before} 时以集群调用器、本次调用描述为输入。
     *
     * @param clusterInvoker 集群调用器
     * @param invocation 本次调用描述
     */
    void before(AbstractClusterInvoker<?> clusterInvoker, Invocation invocation);

    /**
     * 实现 {@code after} 时以集群调用器、本次调用描述为输入。
     *
     * @param clusterInvoker 集群调用器
     * @param invocation 本次调用描述
     */
    void after(AbstractClusterInvoker<?> clusterInvoker, Invocation invocation);

    /**
     * 结果取自 {@code clusterInvoker.invoke(invocation)}。
     *
     * Override this method or {@link #before(AbstractClusterInvoker, Invocation)}
     * and {@link #after(AbstractClusterInvoker, Invocation)} methods to add your own logic expected to be
     * executed before and after invoke.
     *
     * @param clusterInvoker
     * @param invocation
     * @return
     * @throws RpcException
     */
    default Result intercept(AbstractClusterInvoker<?> clusterInvoker, Invocation invocation) throws RpcException {
        return clusterInvoker.invoke(invocation);
    }

    /**
     * 消费端集群调用的接口。调用方可通过 {@code onMessage} 使用这一契约。
     */
    interface Listener {

        /**
         * 处理消息。
         *
         * @param appResponse 应用响应
         * @param clusterInvoker 集群调用器
         * @param invocation 本次调用描述
         */
        void onMessage(Result appResponse, AbstractClusterInvoker<?> clusterInvoker, Invocation invocation);

        /**
         * 处理错误。
         *
         * @param clusterInvoker 集群调用器
         * @param invocation 本次调用描述
         */
        void onError(Throwable t, AbstractClusterInvoker<?> clusterInvoker, Invocation invocation);
    }
}
