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
package org.apache.dubbo.remoting.websocket;

/**
 * 远程通信使用的枚举。可选值包括 {@code WEBSOCKET_MESSAGE}。
 */
public enum WebSocketHeaderNames {
    WEBSOCKET_MESSAGE("websocket-message");

    /** 名称。保存 {@link #getName} 返回的值。 */
    private final String name;

    /**
     * 构造时保存名称。
     *
     * @param name 名称
     */
    WebSocketHeaderNames(String name) {
        this.name = name;
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }
}
