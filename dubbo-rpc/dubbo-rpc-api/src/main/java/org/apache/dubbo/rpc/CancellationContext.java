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

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * RPC 调用中的 {@code CancellationContext}。承接 {@code Closeable} 的约定。
 */
public class CancellationContext implements Closeable {

    /** 监听器集合。保存 {@link #getListeners} 返回的值。 */
    private volatile ArrayList<ExecutableListener> listeners;

    /** 取消信号异常原因。保存 {@link #getCancellationCause} 返回的值。 */
    private Throwable cancellationCause;

    /** 保存 {@link #isCancelled} 返回的值。 */
    private boolean cancelled;

    /**
     * 添加监听器。具体调用 {@code addListener(cancellationListener, executor, null)}。
     *
     * @param cancellationListener 取消信号监听器
     * @param executor 执行器
     */
    public void addListener(final CancellationListener cancellationListener, final Executor executor) {
        addListener(cancellationListener, executor, null);
    }

    /**
     * 添加监听器。具体调用 {@code addListener(cancellationListener, Runnable::run, null)}。
     *
     * @param cancellationListener 取消信号监听器
     */
    public void addListener(final CancellationListener cancellationListener) {
        addListener(cancellationListener, Runnable::run, null);
    }

    /**
     * 添加监听器。
     * 具体调用 {@code addListener(cancellationListener, Runnable::run, context)}。
     *
     * @param cancellationListener 取消信号监听器
     * @param context 上下文
     */
    public void addListener(final CancellationListener cancellationListener, final RpcServiceContext context) {
        addListener(cancellationListener, Runnable::run, context);
    }

    /**
     * 添加监听器。
     * 具体调用 {@code addListenerInternal(new ExecutableListener(executor, cancellationListener, context))}。
     *
     * @param cancellationListener 取消信号监听器
     * @param executor 执行器
     * @param context 上下文
     */
    public void addListener(
            final CancellationListener cancellationListener, final Executor executor, final RpcServiceContext context) {
        addListenerInternal(new ExecutableListener(executor, cancellationListener, context));
    }

    /**
     * 添加监听器内部。内部调用 {@link #isCancelled}。
     */
    public synchronized void addListenerInternal(ExecutableListener executableListener) {
        if (isCancelled()) {
            executableListener.deliver();
        } else {
            if (listeners == null) {
                listeners = new ArrayList<>();
            }
            listeners.add(executableListener);
        }
    }

    /**
     * 内部调用 {@link #notifyAndClearListeners}。
     *
     * @param cause 异常原因
     * @return 条件是否成立
     */
    public boolean cancel(Throwable cause) {
        boolean triggeredCancel = false;
        synchronized (this) {
            if (!cancelled) {
                cancelled = true;
                this.cancellationCause = cause;
                triggeredCancel = true;
            }
        }
        if (triggeredCancel) {
            notifyAndClearListeners();
        }
        return triggeredCancel;
    }

    /**
     * 相关处理委托给 {@code tmpListener.deliver}。
     */
    private void notifyAndClearListeners() {
        ArrayList<ExecutableListener> tmpListeners;
        synchronized (this) {
            if (listeners == null) {
                return;
            }
            tmpListeners = listeners;
            listeners = null;
        }
        for (ExecutableListener tmpListener : tmpListeners) {
            tmpListener.deliver();
        }
    }

    /**
     * 返回字段 {@code cancelled}。
     *
     * @return 条件是否成立
     */
    public synchronized boolean isCancelled() {
        return cancelled;
    }

    /**
     * 读取监听器集合。
     *
     * @return 监听器集合
     */
    public List<ExecutableListener> getListeners() {
        return listeners;
    }

    /**
     * 读取取消信号异常原因。
     *
     * @return 取消信号异常原因
     */
    public Throwable getCancellationCause() {
        return cancellationCause;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code cancel(null)}。
     */
    @Override
    public void close() throws IOException {
        cancel(null);
    }
}
