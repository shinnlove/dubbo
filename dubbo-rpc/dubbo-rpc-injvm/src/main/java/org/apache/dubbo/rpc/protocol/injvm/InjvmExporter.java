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
package org.apache.dubbo.rpc.protocol.injvm;

import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.protocol.AbstractExporter;

import java.util.Map;

/**
 * 同 JVM 服务调用中的 {@code InjvmExporter}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.AbstractExporter} 的约定。
 *
 * InjvmExporter
 */
public class InjvmExporter<T> extends AbstractExporter<T> {

    /** 键。 */
    private final String key;

    /** 导出句柄映射表的索引，映射类型为 {@code Map<String, Exporter<?>>}。 */
    private final Map<String, Exporter<?>> exporterMap;

    /**
     * 构造时保存键、导出句柄映射表。
     *
     * @param invoker 调用器
     * @param key 键
     * @param exporterMap 导出句柄映射表
     */
    InjvmExporter(Invoker<T> invoker, String key, Map<String, Exporter<?>> exporterMap) {
        super(invoker);
        this.key = key;
        this.exporterMap = exporterMap;
        exporterMap.put(key, this);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code exporterMap.remove(key)}。
     *
     * @see org.apache.dubbo.rpc.protocol.AbstractExporter#afterUnExport
     */
    @Override
    public void afterUnExport() {
        exporterMap.remove(key);
    }
}
