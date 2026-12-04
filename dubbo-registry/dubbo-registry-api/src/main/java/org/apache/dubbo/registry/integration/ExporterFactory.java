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

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.rpc.Exporter;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 注册中心与协议的衔接中的工厂。处理入口为 {@code createExporter}。
 */
public class ExporterFactory {
    /** {@code exporters}的索引，映射类型为 {@code ConcurrentHashMap<String, ReferenceCountExporter<?>>}。 */
    private final ConcurrentHashMap<String, ReferenceCountExporter<?>> exporters = new ConcurrentHashMap<>();

    /**
     * 创建导出句柄。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param providerKey 提供者键
     */
    protected ReferenceCountExporter<?> createExporter(String providerKey, Callable<Exporter<?>> exporterProducer) {
        return ConcurrentHashMapUtils.computeIfAbsent(exporters, providerKey, key -> {
            try {
                return new ReferenceCountExporter<>(exporterProducer.call(), key, this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code exporters.remove(key, exporter)}。
     *
     * @param key 键
     * @param exporter 导出句柄
     */
    protected void remove(String key, ReferenceCountExporter<?> exporter) {
        exporters.remove(key, exporter);
    }
}
