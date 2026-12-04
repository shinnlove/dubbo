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
package org.apache.dubbo.mcp.core;

import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.mcp.transport.DubboMcpSseTransportProvider;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;

/**
 * MCP 服务适配中的 {@code McpSseServiceImpl}。
 * 承接 {@link org.apache.dubbo.mcp.core.McpSseService} 的约定。
 */
public class McpSseServiceImpl implements McpSseService, Disposable {

    /** 传输提供者。 */
    private volatile DubboMcpSseTransportProvider transportProvider = null;

    /**
     * 其中读取传输提供者的步骤交给 {@link #getTransportProvider}。
     *
     * @see org.apache.dubbo.mcp.core.McpSseService#get
     */
    @Override
    public void get(StreamObserver<ServerSentEvent<String>> responseObserver) {
        if (transportProvider == null) {
            synchronized (this) {
                if (transportProvider == null) {
                    transportProvider = getTransportProvider();
                }
            }
        }
        transportProvider.handleRequest(responseObserver);
    }

    /**
     * 其中读取传输提供者的步骤交给 {@link #getTransportProvider}。
     *
     * @see org.apache.dubbo.mcp.core.McpSseService#post
     */
    @Override
    public void post() {
        if (transportProvider == null) {
            synchronized (this) {
                if (transportProvider == null) {
                    transportProvider = getTransportProvider();
                }
            }
        }
        transportProvider.handleRequest(null);
    }

    /**
     * 读取传输提供者。
     * 结果取自 {@code McpApplicationDeployListener.getDubboMcpSseTransportProvider()}。
     *
     * @return 传输提供者
     */
    private DubboMcpSseTransportProvider getTransportProvider() {
        return McpApplicationDeployListener.getDubboMcpSseTransportProvider();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.resource.Disposable#destroy
     */
    @Override
    public void destroy() {}
}
