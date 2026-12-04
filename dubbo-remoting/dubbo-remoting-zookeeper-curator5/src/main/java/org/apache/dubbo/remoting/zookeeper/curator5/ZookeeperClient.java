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
package org.apache.dubbo.remoting.zookeeper.curator5;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigItem;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * ZooKeeper 客户端适配的接口。实现者通过 {@code create} 参与处理。
 *
 * Common abstraction of Zookeeper client.
 */
public interface ZookeeperClient {

    /**
     * 实现 {@code create} 时以路径、{@code ephemeral}为输入。
     *
     * Create ZNode in Zookeeper.
     *
     * @param path path to ZNode
     * @param ephemeral specify create mode of ZNode creation. true - EPHEMERAL, false - PERSISTENT.
     * @param faultTolerant specify fault tolerance of ZNode creation.
     *                       true - ignore exception and recreate if is ephemeral, false - throw exception.
     */
    void create(String path, boolean ephemeral, boolean faultTolerant);

    /**
     * 实现 {@code delete} 时以路径为输入。
     *
     * Delete ZNode.
     *
     * @param path path to ZNode
     */
    void delete(String path);

    /**
     * 读取子节点。
     *
     * @param path 路径
     * @return 子节点
     */
    List<String> getChildren(String path);

    /**
     * 添加子级监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    List<String> addChildListener(String path, ChildListener listener);

    /**
     * 添加数据监听器。
     *
     * Attach data listener to current Zookeeper client.
     *
     * @param path    directory. All children of path will be listened.
     * @param listener The data listener object.
     */
    void addDataListener(String path, DataListener listener);

    /**
     * 添加数据监听器。
     *
     * Attach data listener to current Zookeeper client. The listener will be executed using the given executor.
     *
     * @param path    directory. All children of path will be listened.
     * @param listener The data listener object.
     * @param executor the executor that will execute the listener.
     */
    void addDataListener(String path, DataListener listener, Executor executor);

    /**
     * 移除数据监听器。
     *
     * Detach data listener.
     *
     * @param path    directory. All listener of children of the path will be detached.
     * @param listener The data listener object.
     */
    void removeDataListener(String path, DataListener listener);

    /**
     * 移除子级监听器。
     *
     * @param path 路径
     * @param listener 监听器
     */
    void removeChildListener(String path, ChildListener listener);

    /**
     * 添加状态监听器。
     *
     * @param listener 监听器
     */
    void addStateListener(StateListener listener);

    /**
     * 移除状态监听器。
     *
     * @param listener 监听器
     */
    void removeStateListener(StateListener listener);

    /**
     * 判断已连接条件是否成立。
     *
     * Check the Zookeeper client whether connected to server or not.
     *
     * @return true if connected
     */
    boolean isConnected();

    /**
     * Close connection to Zookeeper server (cluster).
     */
    void close();

    /**
     * 读取URL。
     *
     * @return URL
     */
    URL getUrl();

    /**
     * 实现 {@code createOrUpdate} 时以路径、内容为输入。
     *
     * Create or update ZNode in Zookeeper with content specified.
     *
     * @param path path to ZNode
     * @param content the content of ZNode
     * @param ephemeral specify create mode of ZNode creation. true - EPHEMERAL, false - PERSISTENT.
     */
    void createOrUpdate(String path, String content, boolean ephemeral);

    /**
     * 实现 {@code createOrUpdate} 时以路径、内容为输入。
     *
     * CAS version to Create or update ZNode in Zookeeper with content specified.
     *
     * @param path path to ZNode
     * @param content the content of ZNode
     * @param ephemeral specify create mode of ZNode creation. true - EPHEMERAL, false - PERSISTENT.
     * @param ticket origin content version, if current version is not the specified version, throw exception
     */
    void createOrUpdate(String path, String content, boolean ephemeral, Integer ticket);

    /**
     * 读取内容。
     *
     * Obtain the content of a ZNode.
     *
     * @param path path to ZNode
     * @return content of ZNode
     */
    String getContent(String path);

    /**
     * 实现 {@code getConfigItem} 时以路径为输入，返回 {@code ConfigItem} 类型的结果。
     *
     * @param path 路径
     */
    ConfigItem getConfigItem(String path);

    /**
     * 实现 {@code checkExists} 时以路径为输入，返回 {@code boolean} 类型的结果。
     *
     * @param path 路径
     * @return 条件是否成立
     */
    boolean checkExists(String path);
}
