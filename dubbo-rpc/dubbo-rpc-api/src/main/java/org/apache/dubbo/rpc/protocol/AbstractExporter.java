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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;

/**
 * RPC 协议适配中的 {@code AbstractExporter}。
 * 承接 {@link org.apache.dubbo.rpc.Exporter} 的约定。
 *
 * AbstractExporter.
 */
public abstract class AbstractExporter<T> implements Exporter<T> {

    /** 记录 AbstractExporter 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 调用器。保存 {@link #getInvoker} 返回的值。 */
    private final Invoker<T> invoker;

    /** 由 {@link #unexport} 更新的状态。 */
    private volatile boolean unexported = false;

    /**
     * 构造时保存调用器。
     *
     * @param invoker 调用器
     */
    public AbstractExporter(Invoker<T> invoker) {
        if (invoker == null) {
            throw new IllegalStateException("service invoker == null");
        }
        if (invoker.getInterface() == null) {
            throw new IllegalStateException("service type == null");
        }
        if (invoker.getUrl() == null) {
            throw new IllegalStateException("service url == null");
        }
        this.invoker = invoker;
    }

    /**
     * 读取调用器。
     *
     * @see org.apache.dubbo.rpc.Exporter#getInvoker
     */
    @Override
    public Invoker<T> getInvoker() {
        return invoker;
    }

    /**
     * {@code unexported} 成立时直接结束处理。其中读取调用器的步骤交给 {@link #getInvoker}。
     *
     * @see org.apache.dubbo.rpc.Exporter#unexport
     */
    @Override
    public final void unexport() {
        if (unexported) {
            return;
        }
        unexported = true;
        getInvoker().destroy();
        afterUnExport();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.rpc.Exporter#register
     */
    @Override
    public void register() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.rpc.Exporter#unregister
     */
    @Override
    public void unregister() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * subclasses need to override this method to destroy resources.
     */
    public void afterUnExport() {}

    /**
     * 转换为字符串。结果取自 {@code getInvoker().toString()}。
     */
    @Override
    public String toString() {
        return getInvoker().toString();
    }
}
