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
 * ZooKeeper 客户端适配的接口。调用方可通过 {@code dataChanged} 使用这一契约。
 *
 * 2019-02-26
 */
public interface DataListener {

    /**
     * 实现 {@code dataChanged} 时以路径、值为输入。
     *
     * @param path 路径
     * @param value 值
     * @param eventType 事件类型
     */
    void dataChanged(String path, Object value, EventType eventType);
}
