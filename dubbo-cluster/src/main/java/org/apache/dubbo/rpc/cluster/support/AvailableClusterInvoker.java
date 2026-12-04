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
package org.apache.dubbo.rpc.cluster.support;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.cluster.LoadBalance;

import java.util.List;

/**
 * 集群调用与容错中的 {@code AvailableClusterInvoker}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker} 的约定。
 * 主要处理入口为 {@code doInvoke}。
 *
 * AvailableClusterInvoker
 *
 */
public class AvailableClusterInvoker<T> extends AbstractClusterInvoker<T> {

    /**
     * 将 {@code directory} 传给父类构造器。
     *
     * @param directory 调用目录
     */
    public AvailableClusterInvoker(Directory<T> directory) {
        super(directory);
    }

    /**
     * 相关处理委托给 {@code invoker.isAvailable}。
     *
     * @param invocation 本次调用描述
     * @param invokers 候选调用器集合
     * @param loadbalance 负载均衡策略
     * @see org.apache.dubbo.rpc.cluster.support.AbstractClusterInvoker#doInvoke
     */
    @Override
    public Result doInvoke(Invocation invocation, List<Invoker<T>> invokers, LoadBalance loadbalance)
            throws RpcException {
        for (Invoker<T> invoker : invokers) {
            if (invoker.isAvailable()) {
                return invokeWithContext(invoker, invocation);
            }
        }
        throw new RpcException("No provider available in " + invokers);
    }
}
