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
package org.apache.dubbo.registry.nacos;

import java.util.List;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.ListView;
import com.alibaba.nacos.api.naming.pojo.ServiceInfo;
import com.alibaba.nacos.api.naming.selector.NamingSelector;
import com.alibaba.nacos.api.selector.AbstractSelector;

/**
 * 测试使用的 {@code MockNamingService}，以 {@code NamingService} 作为协作契约。
 */
public class MockNamingService implements NamingService {
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param port 端口
     */
    @Override
    public void registerInstance(String serviceName, String ip, int port) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param port 端口
     */
    @Override
    public void registerInstance(String serviceName, String groupName, String ip, int port) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param port 端口
     * @param clusterName 集群名称
     */
    @Override
    public void registerInstance(String serviceName, String ip, int port, String clusterName) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param port 端口
     * @param clusterName 集群名称
     */
    @Override
    public void registerInstance(String serviceName, String groupName, String ip, int port, String clusterName) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param instance 实例
     */
    @Override
    public void registerInstance(String serviceName, Instance instance) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param instance 实例
     */
    @Override
    public void registerInstance(String serviceName, String groupName, Instance instance) throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param instances 实例集合
     */
    @Override
    public void batchRegisterInstance(String serviceName, String groupName, List<Instance> instances) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param port 端口
     */
    @Override
    public void deregisterInstance(String serviceName, String ip, int port) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param port 端口
     */
    @Override
    public void deregisterInstance(String serviceName, String groupName, String ip, int port) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param port 端口
     * @param clusterName 集群名称
     */
    @Override
    public void deregisterInstance(String serviceName, String ip, int port, String clusterName) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param port 端口
     * @param clusterName 集群名称
     */
    @Override
    public void deregisterInstance(String serviceName, String groupName, String ip, int port, String clusterName) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param instance 实例
     */
    @Override
    public void deregisterInstance(String serviceName, Instance instance) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param instance 实例
     */
    @Override
    public void deregisterInstance(String serviceName, String groupName, Instance instance) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param list 列表
     */
    @Override
    public void batchDeregisterInstance(String s, String s1, List<Instance> list) throws NacosException {}

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public List<Instance> getAllInstances(String serviceName) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName) throws NacosException {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, boolean subscribe) throws NacosException {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName, boolean subscribe)
            throws NacosException {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, List<String> clusters) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName, List<String> clusters) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> getAllInstances(String serviceName, List<String> clusters, boolean subscribe) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> getAllInstances(
            String serviceName, String groupName, List<String> clusters, boolean subscribe) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public List<Instance> selectInstances(String serviceName, boolean healthy) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, boolean healthy) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> selectInstances(String serviceName, boolean healthy, boolean subscribe) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, boolean healthy, boolean subscribe) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public List<Instance> selectInstances(String serviceName, List<String> clusters, boolean healthy) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public List<Instance> selectInstances(
            String serviceName, String groupName, List<String> clusters, boolean healthy) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> selectInstances(
            String serviceName, List<String> clusters, boolean healthy, boolean subscribe) {
        return null;
    }

    /**
     * 选择实例集合。该实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public List<Instance> selectInstances(
            String serviceName, String groupName, List<String> clusters, boolean healthy, boolean subscribe) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, boolean subscribe) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName, boolean subscribe) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, List<String> clusters) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName, List<String> clusters) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param subscribe 订阅
     */
    @Override
    public Instance selectOneHealthyInstance(String serviceName, List<String> clusters, boolean subscribe) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param subscribe 订阅
     */
    @Override
    public Instance selectOneHealthyInstance(
            String serviceName, String groupName, List<String> clusters, boolean subscribe) {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param listener 监听器
     */
    @Override
    public void subscribe(String serviceName, EventListener listener) throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param listener 监听器
     */
    @Override
    public void subscribe(String serviceName, String groupName, EventListener listener) throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param listener 监听器
     */
    @Override
    public void subscribe(String serviceName, List<String> clusters, EventListener listener) throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param listener 监听器
     */
    @Override
    public void subscribe(String serviceName, String groupName, List<String> clusters, EventListener listener)
            throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(String serviceName, EventListener listener) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(String serviceName, String groupName, EventListener listener) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(String serviceName, List<String> clusters, EventListener listener) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param serviceName 服务名
     * @param groupName 分组名
     * @param listener 监听器
     */
    @Override
    public void unsubscribe(String serviceName, String groupName, List<String> clusters, EventListener listener) {}

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param groupName 分组名
     */
    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, String groupName) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, AbstractSelector selector) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param groupName 分组名
     */
    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, String groupName, AbstractSelector selector) {
        return null;
    }

    /**
     * 读取订阅服务集合。该实现固定返回 {@code null}。
     *
     * @return 订阅服务集合
     */
    @Override
    public List<ServiceInfo> getSubscribeServices() {
        return null;
    }

    /**
     * 读取服务端状态。该实现固定返回 {@code null}。
     *
     * @return 服务端状态
     */
    @Override
    public String getServerStatus() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void shutDown() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param eventListener 事件监听器
     */
    @Override
    public void subscribe(String s, NamingSelector namingSelector, EventListener eventListener) throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param eventListener 事件监听器
     */
    @Override
    public void subscribe(String s, String s1, NamingSelector namingSelector, EventListener eventListener)
            throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param eventListener 事件监听器
     */
    @Override
    public void unsubscribe(String s, NamingSelector namingSelector, EventListener eventListener)
            throws NacosException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param eventListener 事件监听器
     */
    @Override
    public void unsubscribe(String s, String s1, NamingSelector namingSelector, EventListener eventListener)
            throws NacosException {}
}
