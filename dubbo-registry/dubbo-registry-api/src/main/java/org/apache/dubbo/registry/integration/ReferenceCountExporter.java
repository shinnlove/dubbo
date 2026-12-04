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
package org.apache.dubbo.registry.integration;

import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 注册中心与协议的衔接中的 {@code ReferenceCountExporter}。
 * 承接 {@link org.apache.dubbo.rpc.Exporter} 的约定。
 */
public class ReferenceCountExporter<T> implements Exporter<T> {
    /** 导出句柄。 */
    private final Exporter<T> exporter;

    /** 提供者键。 */
    private final String providerKey;

    /** 导出句柄工厂。 */
    private final ExporterFactory exporterFactory;

    /** 数量。 */
    private final AtomicInteger count = new AtomicInteger(0);

    /**
     * 构造时保存导出句柄、提供者键、导出句柄工厂。
     *
     * @param exporter 导出句柄
     * @param providerKey 提供者键
     * @param exporterFactory 导出句柄工厂
     */
    public ReferenceCountExporter(Exporter<T> exporter, String providerKey, ExporterFactory exporterFactory) {
        this.exporter = exporter;
        this.providerKey = providerKey;
        this.exporterFactory = exporterFactory;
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
     * 将处理委托给下层对象。具体调用 {@code count.incrementAndGet()}。
     */
    public void increaseCount() {
        count.incrementAndGet();
    }

    /**
     * 通过 {@code exporterFactory} 移除相应条目。
     *
     * @see org.apache.dubbo.rpc.Exporter#unexport
     */
    @Override
    public void unexport() {
        if (count.decrementAndGet() == 0) {
            exporter.unexport();
        }
        exporterFactory.remove(providerKey, this);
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
}
