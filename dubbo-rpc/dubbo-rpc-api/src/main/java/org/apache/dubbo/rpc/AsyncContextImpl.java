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

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * RPC 调用中的 {@code AsyncContextImpl}。
 * 承接 {@link org.apache.dubbo.rpc.AsyncContext} 的约定。主要处理入口为 {@code write}。
 */
public class AsyncContextImpl implements AsyncContext {

    /** 已启动。 */
    private final AtomicBoolean started = new AtomicBoolean(false);

    /** 已停止。 */
    private final AtomicBoolean stopped = new AtomicBoolean(false);

    /** 异步结果。保存 {@link #getInternalFuture} 返回的值。 */
    private CompletableFuture<Object> future;

    private final RpcContext.RestoreContext restoreContext;
    private final ClassLoader restoreClassLoader;
    private ClassLoader stagedClassLoader;

    /**
     * 初始化 {@code AsyncContextImpl}。相关处理委托给 {@code RpcContext.storeContext}。
     */
    public AsyncContextImpl() {
        restoreContext = RpcContext.storeContext();
        restoreClassLoader = Thread.currentThread().getContextClassLoader();
    }

    /**
     * 其中判断异步已启动条件是否成立的步骤交给 {@link #isAsyncStarted}。
     *
     * @param value 值
     * @see org.apache.dubbo.rpc.AsyncContext#write
     */
    @Override
    public void write(Object value) {
        if (isAsyncStarted() && stop()) {
            if (value instanceof Throwable) {
                Throwable bizExe = (Throwable) value;
                future.completeExceptionally(bizExe);
            } else {
                future.complete(value);
            }
        } else {
            throw new IllegalStateException(
                    "The async response has probably been wrote back by another thread, or the asyncContext has been closed.");
        }
    }

    /**
     * 判断异步已启动条件是否成立。判定条件为 {@code started.get()}。
     *
     * @see org.apache.dubbo.rpc.AsyncContext#isAsyncStarted
     */
    @Override
    public boolean isAsyncStarted() {
        return started.get();
    }

    /**
     * 检查当前状态。判定条件为 {@code stopped.compareAndSet(false, true)}。
     *
     * @see org.apache.dubbo.rpc.AsyncContext#stop
     */
    @Override
    public boolean stop() {
        return stopped.compareAndSet(false, true);
    }

    /**
     * 相关处理委托给 {@code this.started.compareAndSet}。
     *
     * @see org.apache.dubbo.rpc.AsyncContext#start
     */
    @Override
    public void start() {
        if (this.started.compareAndSet(false, true)) {
            this.future = new CompletableFuture<>();
        }
    }

    /**
     * 相关处理委托给 {@code RpcContext.restoreContext}。
     *
     * @see org.apache.dubbo.rpc.AsyncContext#signalContextSwitch
     */
    @Override
    public void signalContextSwitch() {
        RpcContext.restoreContext(restoreContext);
        if (restoreClassLoader != null) {
            stagedClassLoader = Thread.currentThread().getContextClassLoader();
            Thread.currentThread().setContextClassLoader(restoreClassLoader);
        }
    }

    /**
     * 重置上下文。相关处理委托给 {@code RpcContext.removeContext}。
     *
     * @see org.apache.dubbo.rpc.AsyncContext#resetContext
     */
    @Override
    public void resetContext() {
        RpcContext.removeContext();
        if (stagedClassLoader != null) {
            Thread.currentThread().setContextClassLoader(restoreClassLoader);
        }
    }

    /**
     * 读取异步结果。
     *
     * @return 内部异步结果
     */
    public CompletableFuture<Object> getInternalFuture() {
        return future;
    }
}
