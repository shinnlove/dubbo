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
package org.apache.dubbo.remoting.exchange;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * 请求与应答的关联的接口。承接 {@link org.apache.dubbo.remoting.Channel} 的约定。
 *
 * ExchangeChannel. (API/SPI, Prototype, ThreadSafe)
 */
public interface ExchangeChannel extends Channel {

    /**
     * 实现 {@code request} 时以请求为输入，返回 {@code CompletableFuture<Object>} 类型的结果。
     *
     * send request.
     *
     * @param request
     * @return response future
     * @throws RemotingException
     */
    @Deprecated
    CompletableFuture<Object> request(Object request) throws RemotingException;

    /**
     * 实现 {@code request} 时以请求、超时时间为输入，返回 {@code CompletableFuture<Object>} 类型的结果。
     *
     * send request.
     *
     * @param request
     * @param timeout
     * @return response future
     * @throws RemotingException
     */
    @Deprecated
    CompletableFuture<Object> request(Object request, int timeout) throws RemotingException;

    /**
     * 实现 {@code request} 时以请求、执行器为输入，返回 {@code CompletableFuture<Object>} 类型的结果。
     *
     * send request.
     *
     * @param request
     * @return response future
     * @throws RemotingException
     * @param executor 执行器
     */
    CompletableFuture<Object> request(Object request, ExecutorService executor) throws RemotingException;

    /**
     * 实现 {@code request} 时以请求、超时时间为输入，返回 {@code CompletableFuture<Object>} 类型的结果。
     *
     * send request.
     *
     * @param request
     * @param timeout
     * @return response future
     * @throws RemotingException
     * @param executor 执行器
     */
    CompletableFuture<Object> request(Object request, int timeout, ExecutorService executor) throws RemotingException;

    /**
     * 读取交换处理器。
     *
     * get message handler.
     *
     * @return message handler
     */
    ExchangeHandler getExchangeHandler();

    /**
     * 实现 {@code close} 时以超时时间为输入。
     *
     * graceful close.
     *
     * @param timeout
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    void close(int timeout);
}
