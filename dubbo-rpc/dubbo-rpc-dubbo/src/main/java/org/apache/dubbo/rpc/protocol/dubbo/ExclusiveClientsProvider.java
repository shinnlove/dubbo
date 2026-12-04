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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.exchange.ExchangeClient;

import java.util.List;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_ERROR_CLOSE_CLIENT;

/**
 * 经典 Dubbo 协议调用中的 {@code ExclusiveClientsProvider}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider} 的约定。
 */
public class ExclusiveClientsProvider implements ClientsProvider {
    /** 记录 ExclusiveClientsProvider 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ExclusiveClientsProvider.class);

    /** 保存 {@link #getClients} 返回的值。 */
    private final List<ExchangeClient> clients;

    /**
     * 构造时保存{@code clients}。
     */
    public ExclusiveClientsProvider(List<ExchangeClient> clients) {
        this.clients = clients;
    }

    /**
     * 返回字段 {@code clients}。
     *
     * @see org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider#getClients
     */
    @Override
    public List<ExchangeClient> getClients() {
        return clients;
    }

    /**
     * 执行期间关闭 {@code client}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider#close
     */
    @Override
    public void close(int timeout) {
        for (ExchangeClient client : clients) {
            try {
                client.close(timeout);
            } catch (Throwable t) {
                logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", t.getMessage(), t);
            }
        }
    }
}
