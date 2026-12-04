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
package org.apache.dubbo.registry.client.event;

import java.util.Collections;

/**
 * 应用级服务发现中的 {@code RetryServiceInstancesChangedEvent}。
 * 承接 {@link org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent} 的约定。
 *
 * A retry task when is failed.
 */
public class RetryServiceInstancesChangedEvent extends ServiceInstancesChangedEvent {

    /** 保存 {@link #getFailureRecordTime} 返回的值。 */
    private volatile long failureRecordTime;

    /**
     * 使用服务名 创建 {@code RetryServiceInstancesChangedEvent}。
     *
     * @param serviceName 服务名
     */
    public RetryServiceInstancesChangedEvent(String serviceName) {
        super(serviceName, Collections.emptyList()); // instance list has been stored by ServiceInstancesChangedListener
        this.failureRecordTime = System.currentTimeMillis();
    }

    /**
     * 返回字段 {@code failureRecordTime}。
     */
    public long getFailureRecordTime() {
        return failureRecordTime;
    }
}
