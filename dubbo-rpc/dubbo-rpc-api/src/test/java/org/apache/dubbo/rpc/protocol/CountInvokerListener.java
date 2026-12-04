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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.InvokerListener;
import org.apache.dubbo.rpc.RpcException;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 测试使用的 {@code CountInvokerListener}，以 {@link org.apache.dubbo.rpc.InvokerListener} 作为协作契约。
 */
public class CountInvokerListener implements InvokerListener {

    /** 测试中创建并持有的 {@code AtomicInteger} 实例。 */
    private static final AtomicInteger counter = new AtomicInteger(0);

    /**
     * 相关处理委托给 {@code counter.set}。
     *
     * @param invoker 调用器
     */
    @Override
    public void referred(Invoker<?> invoker) throws RpcException {
        counter.set(0);
        counter.incrementAndGet();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param invoker 调用器
     */
    @Override
    public void destroyed(Invoker<?> invoker) {}

    /**
     * 结果取自 {@code counter.get()}。
     */
    public static int getCounter() {
        return counter.get();
    }
}
