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
package org.apache.dubbo.metadata;

import java.util.Set;

/**
 * 保存服务元数据所需的服务键、{@code apps}。
 */
public class MappingChangedEvent {

    /** 服务键。保存 {@link #getServiceKey} 返回的值。 */
    private final String serviceKey;

    /** 保存 {@link #getApps} 返回的值。 */
    private final Set<String> apps;

    /**
     * 构造时保存服务键、{@code apps}。
     *
     * @param serviceKey 服务键
     */
    public MappingChangedEvent(String serviceKey, Set<String> apps) {
        this.serviceKey = serviceKey;
        this.apps = apps;
    }

    /**
     * 读取服务键。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 返回字段 {@code apps}。
     */
    public Set<String> getApps() {
        return apps;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "{serviceKey: " + serviceKey + ", apps: " + apps.toString() + "}";
    }
}
