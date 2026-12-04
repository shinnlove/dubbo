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

/**
 * ZooKeeper 客户端适配使用的枚举。
 * 可选值包括 {@code CONNECTION_SUSPENDED}、{@code CONNECTION_RECONNECTED}、{@code CONNECTION_LOST}、{@code INITIALIZED}。
 *
 * 2019-02-26
 */
public enum EventType {
    None(-1),
    NodeCreated(1),
    NodeDeleted(2),
    /** 节点数据变化。 */
    NodeDataChanged(3),
    /** 节点子节点变化。 */
    NodeChildrenChanged(4),
    CONNECTION_SUSPENDED(11),
    CONNECTION_RECONNECTED(12),
    CONNECTION_LOST(12),
    INITIALIZED(10);

    /** 整数值。保存 {@link #getIntValue} 返回的值。 */
    private final int intValue; // Integer representation of value
    // for sending over wire

    /**
     * 构造时保存整数值。
     *
     * @param intValue 整数值
     */
    EventType(int intValue) {
        this.intValue = intValue;
    }

    /**
     * 读取整数值。
     *
     * @return 整数值
     */
    public int getIntValue() {
        return intValue;
    }
}
