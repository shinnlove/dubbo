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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;

import java.util.concurrent.Executor;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_FAILED_NOTIFY_EVENT;

/**
 * RPC 调用中的监听器。内部持有 {@code executor}。
 */
public class ExecutableListener implements Runnable {

    /** 记录 ExecutableListener 的运行日志。 */
    private static final ErrorTypeAwareLogger log = LoggerFactory.getErrorTypeAwareLogger(ExecutableListener.class);

    /** 执行器。保存 {@link #getExecutor} 返回的值。 */
    private final Executor executor;

    /** 监听器。保存 {@link #getListener} 返回的值。 */
    private final CancellationListener listener;

    /** 上下文。保存 {@link #getContext} 返回的值。 */
    private final RpcServiceContext context;

    /**
     * 构造时保存执行器、监听器、上下文。
     *
     * @param executor 执行器
     * @param listener 监听器
     * @param context 上下文
     */
    public ExecutableListener(Executor executor, CancellationListener listener, RpcServiceContext context) {
        this.executor = executor;
        this.listener = listener;
        this.context = context;
    }

    /**
     * 沿用本类的构造流程，以 {@code executor, listener, null} 作为委托参数。
     *
     * @param executor 执行器
     * @param listener 监听器
     */
    public ExecutableListener(Executor executor, CancellationListener listener) {
        this(executor, listener, null);
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     */
    public void deliver() {
        try {
            executor.execute(this);
        } catch (Throwable t) {
            log.warn(COMMON_FAILED_NOTIFY_EVENT, "", "", "Exception notifying context listener", t);
        }
    }

    /**
     * 读取执行器。
     *
     * @return 执行器
     */
    public Executor getExecutor() {
        return executor;
    }

    /**
     * 读取监听器。
     *
     * @return 监听器
     */
    public CancellationListener getListener() {
        return listener;
    }

    /**
     * 读取上下文。
     *
     * @return 上下文
     */
    public RpcServiceContext getContext() {
        return context;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listener.cancelled(context)}。
     */
    @Override
    public void run() {
        listener.cancelled(context);
    }
}
