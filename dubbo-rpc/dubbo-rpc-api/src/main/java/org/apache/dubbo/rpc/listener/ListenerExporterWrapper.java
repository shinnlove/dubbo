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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.ExporterListener;
import org.apache.dubbo.rpc.Invoker;

import java.util.List;
import java.util.function.Consumer;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_FAILED_NOTIFY_EVENT;

/**
 * RPC 调用中的包装器。承接 {@link org.apache.dubbo.rpc.Exporter} 的约定。
 *
 * ListenerExporter
 */
public class ListenerExporterWrapper<T> implements Exporter<T> {

    /** 记录 ListenerExporterWrapper 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ListenerExporterWrapper.class);

    /** 导出句柄。 */
    private final Exporter<T> exporter;

    /** 监听器集合。 */
    private final List<ExporterListener> listeners;

    /**
     * 构造时保存导出句柄、监听器集合。
     *
     * @param exporter 导出句柄
     * @param listeners 监听器集合
     */
    public ListenerExporterWrapper(Exporter<T> exporter, List<ExporterListener> listeners) {
        if (exporter == null) {
            throw new IllegalArgumentException("exporter == null");
        }
        this.exporter = exporter;
        this.listeners = listeners;
        listenerEvent(listener -> listener.exported(this));
    }

    /**
     * 读取调用器。结果取自 {@code exporter.getInvoker()}。
     *
     * @see org.apache.dubbo.rpc.Exporter#getInvoker
     */
    @Override
    public Invoker<T> getInvoker() {
        return exporter.getInvoker();
    }

    /**
     * 内部调用 {@link #listenerEvent}。
     *
     * @see org.apache.dubbo.rpc.Exporter#unexport
     */
    @Override
    public void unexport() {
        try {
            exporter.unexport();
        } finally {
            listenerEvent(listener -> listener.unexported(this));
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code exporter.register()}。
     *
     * @see org.apache.dubbo.rpc.Exporter#register
     */
    @Override
    public void register() {
        exporter.register();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code exporter.unregister()}。
     *
     * @see org.apache.dubbo.rpc.Exporter#unregister
     */
    @Override
    public void unregister() {
        exporter.unregister();
    }

    /**
     * 相关处理委托给 {@code consumer.accept}。
     *
     * @param consumer 消费者
     */
    private void listenerEvent(Consumer<ExporterListener> consumer) {
        if (CollectionUtils.isNotEmpty(listeners)) {
            RuntimeException exception = null;
            for (ExporterListener listener : listeners) {
                if (listener != null) {
                    try {
                        consumer.accept(listener);
                    } catch (RuntimeException t) {
                        logger.error(COMMON_FAILED_NOTIFY_EVENT, "", "", t.getMessage(), t);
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
