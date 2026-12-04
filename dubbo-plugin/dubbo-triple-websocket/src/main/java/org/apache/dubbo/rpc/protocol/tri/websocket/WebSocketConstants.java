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
package org.apache.dubbo.rpc.protocol.tri.websocket;

/**
 * Triple 协议调用使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface WebSocketConstants {

    /** 字符串常量，取值为 {@code "websocket"}。 */
    String TRIPLE_WEBSOCKET_UPGRADE_HEADER_VALUE = "websocket";

    /** 字符串常量，取值为 {@code "tri.websocket.remote.address"}。 */
    String TRIPLE_WEBSOCKET_REMOTE_ADDRESS = "tri.websocket.remote.address";

    /** 字符串常量，取值为 {@code "tri.websocket.listener"}。 */
    String TRIPLE_WEBSOCKET_LISTENER = "tri.websocket.listener";
}
