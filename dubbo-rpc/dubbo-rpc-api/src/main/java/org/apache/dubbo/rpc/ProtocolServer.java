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
package org.apache.dubbo.rpc;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.RemotingServer;

import java.util.Map;

/**
 * RPC 调用的接口。调用方可通过 {@code getRemotingServer} 使用这一契约。
 *
 * Distinct from {@link RemotingServer}, each protocol holds one or more ProtocolServers(the number usually decides by port numbers),
 * while each ProtocolServer holds zero or one RemotingServer.
 */
public interface ProtocolServer {

    /**
     * 此实现固定返回 {@code null}。
     */
    default RemotingServer getRemotingServer() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param server 服务端
     */
    default void setRemotingServers(RemotingServer server) {}

    /**
     * 读取地址。
     *
     * @return 地址
     */
    String getAddress();

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    void setAddress(String address);

    /**
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @return URL
     */
    default URL getUrl() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    default void reset(URL url) {}

    void close();

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    Map<String, Object> getAttributes();
}
