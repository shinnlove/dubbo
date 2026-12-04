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
package org.apache.dubbo.registry.client.event.listener;

import org.apache.dubbo.common.ProtocolServiceKey;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.registry.client.ServiceDiscovery;
import org.apache.dubbo.registry.client.event.ServiceInstancesChangedEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 测试使用的 {@code MockServiceInstancesChangedListener}，以 {@link org.apache.dubbo.registry.client.event.listener.ServiceInstancesChangedListener} 作为协作契约。
 */
public class MockServiceInstancesChangedListener extends ServiceInstancesChangedListener {
    /**
     * 将 {@code serviceNames, serviceDiscovery} 传给父类构造器。
     *
     * @param serviceNames 应用服务名集合
     * @param serviceDiscovery 服务发现组件
     */
    public MockServiceInstancesChangedListener(Set<String> serviceNames, ServiceDiscovery serviceDiscovery) {
        super(serviceNames, serviceDiscovery);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param event 事件
     */
    @Override
    public synchronized void onEvent(ServiceInstancesChangedEvent event) {
        // do nothing
    }

    /**
     * 读取地址集合。结果取自 {@code super.getAddresses(protocolServiceKey, consumerURL)}。
     *
     * @param protocolServiceKey 带协议的服务键
     * @param consumerURL 消费者URL
     * @return 地址集合
     */
    @Override
    public List<URL> getAddresses(ProtocolServiceKey protocolServiceKey, URL consumerURL) {
        return super.getAddresses(protocolServiceKey, consumerURL);
    }

    /**
     * 读取服务监听器集合。
     *
     * @return 服务监听器集合
     */
    public Map<String, Set<NotifyListenerWithKey>> getServiceListeners() {
        return listeners;
    }
}
