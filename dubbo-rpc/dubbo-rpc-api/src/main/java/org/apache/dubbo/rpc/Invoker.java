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
package org.apache.dubbo.rpc;

import org.apache.dubbo.common.Node;

/**
 * Dubbo 对“可执行目标”的统一抽象。消费端可代表远端节点或整个集群，提供端可代表本地业务实现。上层只传 Invocation、取 Result。
 *
 * Invoker. (API/SPI, Prototype, ThreadSafe)
 *
 * @see org.apache.dubbo.rpc.Protocol#refer(Class, org.apache.dubbo.common.URL)
 * @see org.apache.dubbo.rpc.InvokerListener
 * @see org.apache.dubbo.rpc.protocol.AbstractInvoker
 */
public interface Invoker<T> extends Node {

    /**
     * 读取接口。
     *
     * get service interface.
     *
     * @return service interface.
     */
    Class<T> getInterface();

    /**
     * 执行一次描述在 Invocation 中的调用。
     * 沿消费端 <a href="https://github.com/shinnlove/dubbo/blob/3f7cd67fce4352e3e1c612b5f5f1e8e906adf0cc/dubbo-rpc/dubbo-rpc-dubbo/src/main/java/org/apache/dubbo/rpc/protocol/dubbo/DubboInvoker.java#L64">DubboInvoker</a> 和提供端 {@link org.apache.dubbo.rpc.proxy.AbstractProxyInvoker} 对照，可看到相同契约怎样跨过网络边界。
     *
     * invoke.
     *
     * @param invocation
     * @return result
     * @throws RpcException
     */
    Result invoke(Invocation invocation) throws RpcException;
}
