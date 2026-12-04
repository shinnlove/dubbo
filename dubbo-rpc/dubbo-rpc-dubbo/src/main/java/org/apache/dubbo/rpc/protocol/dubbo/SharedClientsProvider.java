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

import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;

import java.util.List;
import java.util.Objects;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_ERROR_CLOSE_CLIENT;

/**
 * 经典 Dubbo 协议调用中的 {@code SharedClientsProvider}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider} 的约定。
 */
public class SharedClientsProvider implements ClientsProvider {
    /** 记录 SharedClientsProvider 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(SharedClientsProvider.class);

    /** Dubbo协议。 */
    private final DubboProtocol dubboProtocol;

    /** 地址键。 */
    private final String addressKey;

    /** 保存 {@link #getClients} 返回的值。 */
    private final List<ReferenceCountExchangeClient> clients;

    /**
     * 构造时保存Dubbo协议、地址键、{@code clients}。
     *
     * @param dubboProtocol Dubbo协议
     * @param addressKey 地址键
     */
    public SharedClientsProvider(
            DubboProtocol dubboProtocol, String addressKey, List<ReferenceCountExchangeClient> clients) {
        this.dubboProtocol = dubboProtocol;
        this.addressKey = addressKey;
        this.clients = clients;
    }

    /**
     * 返回字段 {@code clients}。
     *
     * @see org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider#getClients
     */
    @Override
    public List<ReferenceCountExchangeClient> getClients() {
        return clients;
    }

    /**
     * 内部调用 {@link #checkClientCanUse}。
     *
     * @return 条件是否成立
     */
    public synchronized boolean increaseCount() {
        if (checkClientCanUse(clients)) {
            batchClientRefIncr(clients);
            return true;
        }
        return false;
    }

    /**
     * 内部调用 {@link #checkClientCanUse}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.rpc.protocol.dubbo.ClientsProvider#close
     */
    @Override
    public synchronized void close(int timeout) {
        for (ReferenceCountExchangeClient client : clients) {
            try {
                client.close(timeout);
            } catch (Throwable t) {
                logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", t.getMessage(), t);
            }
        }
        if (!checkClientCanUse(clients)) {
            dubboProtocol.scheduleRemoveSharedClient(addressKey, this);
        }
    }

    /**
     * 其中关闭服务引用数量交换客户端的步骤交给 {@link #closeReferenceCountExchangeClient}。
     */
    public synchronized void forceClose() {
        for (ReferenceCountExchangeClient client : clients) {
            closeReferenceCountExchangeClient(client);
        }
    }

    /**
     * {@code CollectionUtils.isEmpty(referenceCountExchangeClients)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code referenceCountExchangeClients.stream}。
     *
     * Check if the client list is all available
     *
     * @param referenceCountExchangeClients
     * @return true-available，false-unavailable
     */
    private boolean checkClientCanUse(List<ReferenceCountExchangeClient> referenceCountExchangeClients) {
        if (CollectionUtils.isEmpty(referenceCountExchangeClients)) {
            return false;
        }

        // As long as one client is not available, you need to replace the unavailable client with the available one.
        return referenceCountExchangeClients.stream()
                .noneMatch(referenceCountExchangeClient -> referenceCountExchangeClient == null
                        || referenceCountExchangeClient.getCount() <= 0
                        || referenceCountExchangeClient.isClosed());
    }

    /**
     * {@code CollectionUtils.isEmpty(referenceCountExchangeClients)} 成立时直接结束处理。
     * 相关处理委托给 {@code referenceCountExchangeClients.stream}。
     *
     * Increase the reference Count if we create new invoker shares same connection, the connection will be closed without any reference.
     *
     * @param referenceCountExchangeClients
     */
    private void batchClientRefIncr(List<ReferenceCountExchangeClient> referenceCountExchangeClients) {
        if (CollectionUtils.isEmpty(referenceCountExchangeClients)) {
            return;
        }
        referenceCountExchangeClients.stream()
                .filter(Objects::nonNull)
                .forEach(ReferenceCountExchangeClient::incrementAndGetCount);
    }

    /**
     * 关闭服务引用数量交换客户端。客户端为空时直接结束处理。
     *
     * close ReferenceCountExchangeClient
     *
     * @param client
     */
    private void closeReferenceCountExchangeClient(ReferenceCountExchangeClient client) {
        if (client == null) {
            return;
        }

        try {
            if (logger.isInfoEnabled()) {
                logger.info("Close dubbo connect: " + client.getLocalAddress() + "-->" + client.getRemoteAddress());
            }

            client.close(ConfigurationUtils.reCalShutdownTime(client.getShutdownWaitTime()));

            // TODO
            /*
             * At this time, ReferenceCountExchangeClient#client has been replaced with LazyConnectExchangeClient.
             * Do you need to call client.close again to ensure that LazyConnectExchangeClient is also closed?
             */

        } catch (Throwable t) {
            logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", t.getMessage(), t);
        }
    }
}
