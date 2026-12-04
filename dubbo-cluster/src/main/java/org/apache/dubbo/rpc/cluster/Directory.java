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
package org.apache.dubbo.rpc.cluster;

import org.apache.dubbo.common.Node;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;

import java.util.List;

/**
 * 为一次 Invocation 给出候选 Invoker 列表。动态目录接收注册中心更新，静态目录则直接持有已知目标。
 *
 * Directory. (SPI, Prototype, ThreadSafe)
 * <p>
 * <a href="http://en.wikipedia.org/wiki/Directory_service">Directory Service</a>
 *
 * @see org.apache.dubbo.rpc.cluster.Cluster#join(Directory)
 */
public interface Directory<T> extends Node {

    /**
     * 读取接口。
     *
     * get service type.
     *
     * @return service type.
     */
    Class<T> getInterface();

    /**
     * 按当前请求列出可供选择的目标。注册中心通知更新目录，调用线程从目录已有的状态做路由。
     *
     * list invokers.
     * filtered by invocation
     *
     * @return invokers
     * @param invocation 本次调用描述
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     */
    List<Invoker<T>> list(Invocation invocation) throws RpcException;

    /**
     * 实现 {@code getAllInvokers} 时返回 {@code List<Invoker<T>>} 类型的结果。
     *
     * list invokers
     * include all invokers from registry
     */
    List<Invoker<T>> getAllInvokers();

    /**
     * 读取消费者URL。
     *
     * @return 消费者URL
     */
    URL getConsumerUrl();

    /**
     * 判断销毁条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isDestroyed();

    /**
     * 判断空值条件是否成立。判定条件为 {@code CollectionUtils.isEmpty(getAllInvokers())}。
     *
     * @return 条件是否成立
     */
    default boolean isEmpty() {
        return CollectionUtils.isEmpty(getAllInvokers());
    }

    /**
     * 判断服务发现组件条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean isServiceDiscovery() {
        return false;
    }

    void discordAddresses();

    /**
     * 读取路由链。
     *
     * @return 路由链
     */
    RouterChain<T> getRouterChain();

    /**
     * 实现 {@code addInvalidateInvoker} 时以调用器为输入。
     *
     * invalidate an invoker, add it into reconnect task, remove from list next time
     * will be recovered by address refresh notification or reconnect success notification
     *
     * @param invoker invoker to invalidate
     */
    void addInvalidateInvoker(Invoker<T> invoker);

    /**
     * 添加已禁用调用器。
     *
     * disable an invoker, remove from list next time
     * will be removed when invoker is removed by address refresh notification
     * using in service offline notification
     *
     * @param invoker invoker to invalidate
     */
    void addDisabledInvoker(Invoker<T> invoker);

    /**
     * 恢复已禁用调用器。
     *
     * recover a disabled invoker
     *
     * @param invoker invoker to invalidate
     */
    void recoverDisabledInvoker(Invoker<T> invoker);

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean isNotificationReceived() {
        return false;
    }
}
