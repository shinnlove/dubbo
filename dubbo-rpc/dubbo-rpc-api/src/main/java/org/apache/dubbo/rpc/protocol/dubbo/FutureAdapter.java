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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.RpcException;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * 经典 Dubbo 协议调用中的适配器。承接 {@code CompletableFuture} 的约定。
 *
 * This is the type of the Future instance users get in an async call:
 * 1. unwrap AppResponse in appResponseFuture and convert to plain biz result represented by FutureAdapter.
 * 2. customized behaviors meaningful for RPC, for example, {@link #cancel(boolean)}
 */
public class FutureAdapter<V> extends CompletableFuture<V> {

    /** 应用响应异步结果。 */
    private final CompletableFuture<AppResponse> appResponseFuture;

    /**
     * 构造时保存应用响应异步结果。
     *
     * @param future 异步结果
     */
    public FutureAdapter(CompletableFuture<AppResponse> future) {
        this.appResponseFuture = future;
        future.whenComplete((appResponse, t) -> {
            if (t != null) {
                if (t instanceof CompletionException) {
                    t = t.getCause();
                }
                this.completeExceptionally(t);
            } else {
                if (appResponse.hasException()) {
                    this.completeExceptionally(appResponse.getException());
                } else {
                    this.complete((V) appResponse.getValue());
                }
            }
        });
    }

    // TODO figure out the meaning of cancel in DefaultFuture.
    /**
     * 检查当前状态。判定条件为 {@code appResponseFuture.cancel(mayInterruptIfRunning)}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        //        Invocation invocation = invocationSoftReference.get();
        //        if (invocation != null) {
        //            invocation.getInvoker().invoke(cancel);
        //        }
        return appResponseFuture.cancel(mayInterruptIfRunning);
    }

    /**
     * 检查当前状态。判定条件为 {@code appResponseFuture.isCancelled()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isCancelled() {
        return appResponseFuture.isCancelled();
    }

    /**
     * 检查当前状态。判定条件为 {@code super.isDone()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isDone() {
        return super.isDone();
    }

    /**
     * 返回路径中使用 {@code super.get()} 作为结果。
     */
    @Override
    @SuppressWarnings("unchecked")
    public V get() throws InterruptedException, ExecutionException {
        try {
            return super.get();
        } catch (ExecutionException | InterruptedException e) {
            throw e;
        } catch (Throwable e) {
            throw new RpcException(e);
        }
    }

    /**
     * 返回路径中使用 {@code super.get(timeout, unit)} 作为结果。
     *
     * @param timeout 超时时间
     */
    @Override
    @SuppressWarnings("unchecked")
    public V get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        try {
            return super.get(timeout, unit);
        } catch (TimeoutException | ExecutionException | InterruptedException e) {
            throw e;
        } catch (Throwable e) {
            throw new RpcException(e);
        }
    }
}
