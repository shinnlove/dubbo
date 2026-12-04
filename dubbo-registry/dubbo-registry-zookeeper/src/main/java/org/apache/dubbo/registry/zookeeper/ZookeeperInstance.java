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

import java.util.HashMap;
import java.util.Map;

/**
 * 保存ZooKeeper 注册与订阅所需的标识、名称、元数据。
 *
 * Represents the default payload of a registered service in Zookeeper.
 * <p>
 * It's compatible with Spring Cloud
 *
 * @since 2.7.5
 */
public class ZookeeperInstance {

    /** 标识。由 {@link #setId} 更新，{@link #getId} 读取。 */
    private String id;

    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 元数据的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> metadata = new HashMap<>();

    @SuppressWarnings("unused")
    private ZookeeperInstance() {}

    /**
     * 构造时保存标识、名称、元数据。
     *
     * @param id 标识
     * @param name 名称
     * @param metadata 元数据
     */
    public ZookeeperInstance(String id, String name, Map<String, String> metadata) {
        this.id = id;
        this.name = name;
        this.metadata = metadata;
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    public String getId() {
        return this.id;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 设置标识。
     *
     * @param id 标识
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取元数据。
     *
     * @return 元数据
     */
    public Map<String, String> getMetadata() {
        return this.metadata;
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据
     */
    public void setMetadata(Map<String, String> metadata) {
        this.metadata = metadata;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ZookeeperInstance{" + "id='" + this.id + '\'' + ", name='" + this.name + '\'' + ", metadata="
                + this.metadata + '}';
    }
}
