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
package org.apache.dubbo.rpc.listener;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.InvokerListener;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

import java.util.List;
import java.util.function.Consumer;

/**
 * RPC 调用中的包装器。承接 {@link org.apache.dubbo.rpc.Invoker} 的约定。
 *
 * ListenerInvoker
 */
public class ListenerInvokerWrapper<T> implements Invoker<T> {

    /** 记录 ListenerInvokerWrapper 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ListenerInvokerWrapper.class);

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<T> invoker;

    /** 监听器集合。保存 {@link #getListeners} 返回的值。 */
    private final List<InvokerListener> listeners;

    /**
     * 构造时保存调用器、监听器集合。
     *
     * @param invoker 调用器
     * @param listeners 监听器集合
     */
    public ListenerInvokerWrapper(Invoker<T> invoker, List<InvokerListener> listeners) {
        if (invoker == null) {
            throw new IllegalArgumentException("invoker == null");
        }
        this.invoker = invoker;
        this.listeners = listeners;
        listenerEvent(listener -> listener.referred(invoker));
    }

    /**
     * 读取接口。结果取自 {@code invoker.getInterface()}。
     *
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return invoker.getInterface();
    }

    /**
     * 读取URL。结果取自 {@code invoker.getUrl()}。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return invoker.getUrl();
    }

    /**
     * 判断可用状态条件是否成立。判定条件为 {@code invoker.isAvailable()}。
     *
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return invoker.isAvailable();
    }

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }

    /**
     * 转换为字符串。
     * 结果取自 {@code getInterface() + " -> " + (getUrl() == null ? " " : getUrl().toString())}。
     */
    @Override
    public String toString() {
        return getInterface() + " -> " + (getUrl() == null ? " " : getUrl().toString());
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        try {
            invoker.destroy();
        } finally {
            listenerEvent(listener -> listener.destroyed(invoker));
        }
    }

    /**
     * 读取调用器。
     *
     * @return 用于执行目标调用的 Invoker
     */
    public Invoker<T> getInvoker() {
        return invoker;
    }

    /**
     * 读取监听器集合。
     *
     * @return 监听器集合
     */
    public List<InvokerListener> getListeners() {
        return listeners;
    }

    /**
     * 相关处理委托给 {@code consumer.accept}。
     *
     * @param consumer 消费者
     */
    private void listenerEvent(Consumer<InvokerListener> consumer) {
        if (CollectionUtils.isNotEmpty(listeners)) {
            RuntimeException exception = null;
            for (InvokerListener listener : listeners) {
                if (listener != null) {
                    try {
                        consumer.accept(listener);
                    } catch (RuntimeException t) {
                        logger.error(
                                LoggerCodeConstants.INTERNAL_ERROR,
                                "wrapped listener internal error",
                                "",
                                t.getMessage(),
                                t);
                        exception = t;
                    }
                }
            }

            if (exception != null) {
                throw exception;
            }
        }
    }
}
