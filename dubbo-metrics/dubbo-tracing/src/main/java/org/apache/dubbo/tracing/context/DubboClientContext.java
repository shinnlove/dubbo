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
package org.apache.dubbo.tracing.context;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;

import java.util.Objects;

import io.micrometer.observation.transport.Kind;
import io.micrometer.observation.transport.SenderContext;

/**
 * 分布式追踪中的 {@code DubboClientContext}。承接 {@code SenderContext} 的约定。
 *
 * Provider context for RPC.
 */
public class DubboClientContext extends SenderContext<Invocation> {

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<?> invoker;

    /** 本次调用描述。保存 {@link #getInvocation} 返回的值。 */
    private final Invocation invocation;

    /**
     * 构造时保存调用器、本次调用描述。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     */
    public DubboClientContext(Invoker<?> invoker, Invocation invocation) {
        super((carrier, key, value) -> Objects.requireNonNull(carrier).setAttachment(key, value), Kind.CLIENT);
        this.invoker = invoker;
        this.invocation = invocation;
        setCarrier(invocation);
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 读取本次调用描述。
     *
     * @return 本次调用描述
     */
    public Invocation getInvocation() {
        return invocation;
    }
}
