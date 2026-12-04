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
package org.apache.dubbo.registry.zookeeper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.DisableInject;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.registry.support.AbstractRegistryFactory;
import org.apache.dubbo.remoting.zookeeper.curator5.ZookeeperClientManager;
import org.apache.dubbo.rpc.model.ApplicationModel;

/**
 * 在 Dubbo SPI 配置中以 {@code zookeeper} 登记到 {@link org.apache.dubbo.registry.RegistryFactory}。
 * 所在模块负责ZooKeeper 注册与订阅。
 *
 * ZookeeperRegistryFactory.
 */
public class ZookeeperRegistryFactory extends AbstractRegistryFactory {

    /** ZooKeeper客户端管理器。由 {@link #setZookeeperTransporter} 更新的状态。 */
    private ZookeeperClientManager zookeeperClientManager;

    // for compatible usage
    /**
     * 沿用本类的构造流程，以 {@code ApplicationModel.defaultModel()} 作为委托参数。
     */
    public ZookeeperRegistryFactory() {
        this(ApplicationModel.defaultModel());
    }

    /**
     * 使用应用作用域模型 创建 {@code ZookeeperRegistryFactory}。
     *
     * @param applicationModel 应用作用域模型
     */
    public ZookeeperRegistryFactory(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        this.zookeeperClientManager = ZookeeperClientManager.getInstance(applicationModel);
    }

    /**
     * 设置ZooKeeper客户端管理器。
     *
     * @param zookeeperClientManager ZooKeeper客户端管理器
     */
    @DisableInject
    public void setZookeeperTransporter(ZookeeperClientManager zookeeperClientManager) {
        this.zookeeperClientManager = zookeeperClientManager;
    }

    /**
     * 新建并返回 {@code ZookeeperRegistry}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.registry.support.AbstractRegistryFactory#createRegistry
     */
    @Override
    public Registry createRegistry(URL url) {
        return new ZookeeperRegistry(url, zookeeperClientManager);
    }
}
