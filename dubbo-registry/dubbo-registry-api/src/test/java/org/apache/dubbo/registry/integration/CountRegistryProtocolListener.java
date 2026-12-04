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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 测试使用的 {@code CountRegistryProtocolListener}，以 {@link org.apache.dubbo.registry.integration.RegistryProtocolListener} 作为协作契约。
 */
public class CountRegistryProtocolListener implements RegistryProtocolListener {

    /** 保存 {@link #getReferCounter} 返回的值。 */
    private static final AtomicInteger referCounter = new AtomicInteger(0);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param registryProtocol 注册中心协议
     * @param exporter 导出句柄
     */
    @Override
    public void onExport(RegistryProtocol registryProtocol, Exporter<?> exporter) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code referCounter.incrementAndGet()}。
     *
     * @param registryProtocol 注册中心协议
     * @param invoker 调用器
     * @param url 本次操作使用的 URL
     * @param registryURL 注册中心URL
     */
    @Override
    public void onRefer(RegistryProtocol registryProtocol, ClusterInvoker<?> invoker, URL url, URL registryURL) {
        referCounter.incrementAndGet();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void onDestroy() {}

    /**
     * 返回字段 {@code referCounter}。
     */
    public static AtomicInteger getReferCounter() {
        return referCounter;
    }
}
