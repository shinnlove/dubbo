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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.protocol.tri.observer.ClientCallToObserverAdapter;

/**
 * Triple 协议调用中的 {@code CancelableStreamObserver}。
 * 承接 {@link org.apache.dubbo.common.stream.StreamObserver} 的约定。
 * 主要处理入口为 {@code startRequest}。
 */
public abstract class CancelableStreamObserver<T> implements StreamObserver<T> {

    /** 取消信号上下文。由 {@link #setCancellationContext} 更新，{@link #getCancellationContext} 读取。 */
    private CancellationContext cancellationContext;

    /**
     * 设置取消信号上下文。
     *
     * @param cancellationContext 取消信号上下文
     */
    public void setCancellationContext(CancellationContext cancellationContext) {
        this.cancellationContext = cancellationContext;
    }

    /**
     * 读取取消信号上下文。
     *
     * @return 取消信号上下文
     */
    public CancellationContext getCancellationContext() {
        return cancellationContext;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code cancellationContext.cancel(throwable)}。
     *
     * @param throwable 异常对象
     */
    public void cancel(Throwable throwable) {
        cancellationContext.cancel(throwable);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void beforeStart(ClientCallToObserverAdapter<T> clientCallToObserverAdapter) {
        // do nothing
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void startRequest() {
        // do nothing
    }
}
