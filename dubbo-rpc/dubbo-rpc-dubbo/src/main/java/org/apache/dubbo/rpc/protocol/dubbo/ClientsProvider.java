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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.remoting.exchange.ExchangeClient;

import java.util.List;

/**
 * 经典 Dubbo 协议调用的接口。调用方可通过 {@code getClients} 使用这一契约。
 */
public interface ClientsProvider {
    /**
     * 实现 {@code getClients} 时返回 {@code List<? extends ExchangeClient>} 类型的结果。
     */
    List<? extends ExchangeClient> getClients();

    /**
     * 实现 {@code close} 时以超时时间为输入。
     *
     * @param timeout 超时时间
     */
    void close(int timeout);
}
