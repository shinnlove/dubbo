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

import org.apache.dubbo.common.Parameters;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicInteger;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_SERVER_SHUTDOWN_TIMEOUT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_REQUEST;

/**
 * 经典 Dubbo 协议调用中的 {@code ReferenceCountExchangeClient}。
 * 承接 {@link org.apache.dubbo.remoting.exchange.ExchangeClient} 的约定。
 * 主要处理入口为 {@code startClose}。
 *
 * dubbo protocol support class.
 */
@SuppressWarnings("deprecation")
final class ReferenceCountExchangeClient implements ExchangeClient {

    /** 记录 ReferenceCountExchangeClient 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ReferenceCountExchangeClient.class);

    private final URL url;

    /** 服务引用数量。 */
    private final AtomicInteger referenceCount = new AtomicInteger(0);

    /** 在 {@link #replaceWithLazyClient} 中通过 {@code getAndIncrement} 访问的 {@code AtomicInteger}。 */
    private final AtomicInteger disconnectCount = new AtomicInteger(0);

    private static final Integer warningPeriod = 50;

    /** 客户端。 */
    private ExchangeClient client;

    /** 由 {@link #setShutdownWaitTime} 更新，{@link #getShutdownWaitTime} 读取。 */
    private int shutdownWaitTime = DEFAULT_SERVER_SHUTDOWN_TIMEOUT;

    /**
     * 构造时保存客户端。
     *
     * @param client 客户端
     * @param codec 编解码器
     */
    public ReferenceCountExchangeClient(ExchangeClient client, String codec) {
        this.client = client;
        this.referenceCount.incrementAndGet();
        this.url = client.getUrl();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.reset(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        client.reset(url);
    }

    /**
     * 结果取自 {@code client.request(request)}。
     *
     * @param request 请求
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object)
     */
    @Override
    public CompletableFuture<Object> request(Object request) throws RemotingException {
        return client.request(request);
    }

    /**
     * 读取URL。结果取自 {@code client.getUrl()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return client.getUrl();
    }

    /**
     * 读取对端地址。结果取自 {@code client.getRemoteAddress()}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return client.getRemoteAddress();
    }

    /**
     * 读取通道处理器。结果取自 {@code client.getChannelHandler()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        return client.getChannelHandler();
    }

    /**
     * 结果取自 {@code client.request(request, timeout)}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout) throws RemotingException {
        return client.request(request, timeout);
    }

    /**
     * 结果取自 {@code client.request(request, executor)}。
     *
     * @param request 请求
     * @param executor 执行器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, ExecutorService executor) throws RemotingException {
        return client.request(request, executor);
    }

    /**
     * 结果取自 {@code client.request(request, timeout, executor)}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @param executor 执行器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout, ExecutorService executor)
            throws RemotingException {
        return client.request(request, timeout, executor);
    }

    /**
     * 判断已连接条件是否成立。判定条件为 {@code client.isConnected()}。
     *
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        return client.isConnected();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.reconnect()}。
     *
     * @see org.apache.dubbo.remoting.Client#reconnect
     */
    @Override
    public void reconnect() throws RemotingException {
        client.reconnect();
    }

    /**
     * 读取本地地址。结果取自 {@code client.getLocalAddress()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return client.getLocalAddress();
    }

    /**
     * 检查当前对象是否包含属性。判定条件为 {@code client.hasAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        return client.hasAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.reset(parameters)}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.remoting.Client#reset
     */
    @Override
    public void reset(Parameters parameters) {
        client.reset(parameters);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.send(message)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        client.send(message);
    }

    /**
     * 读取交换处理器。结果取自 {@code client.getExchangeHandler()}。
     *
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#getExchangeHandler
     */
    @Override
    public ExchangeHandler getExchangeHandler() {
        return client.getExchangeHandler();
    }

    /**
     * 读取属性。结果取自 {@code client.getAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        return client.getAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code client.send(message, sent)}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        client.send(message, sent);
    }

    /**
     * 设置属性。具体调用 {@code client.setAttribute(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.remoting.Channel#setAttribute
     */
    @Override
    public void setAttribute(String key, Object value) {
        client.setAttribute(key, value);
    }

    /**
     * 移除属性。具体调用 {@code client.removeAttribute(key)}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#removeAttribute
     */
    @Override
    public void removeAttribute(String key) {
        client.removeAttribute(key);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code close(0)}。
     *
     * close() is not idempotent any longer
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        close(0);
    }

    /**
     * 内部调用 {@link #replaceWithLazyClient}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#close
     */
    @Override
    public void close(int timeout) {
        if (referenceCount.decrementAndGet() <= 0) {
            if (timeout == 0) {
                client.close();

            } else {
                client.close(timeout);
            }

            replaceWithLazyClient();
        }
    }

    /**
     * 启动关闭。具体调用 {@code client.startClose()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        client.startClose();
    }

    /**
     * 执行期间递增 {@code disconnectCount}。
     *
     * when closing the client, the client needs to be set to LazyConnectExchangeClient, and if a new call is made,
     * the client will "resurrect".
     *
     * @return
     */
    private void replaceWithLazyClient() {
        // start warning at second replaceWithLazyClient()
        if (disconnectCount.getAndIncrement() % warningPeriod == 1) {
            logger.warn(
                    PROTOCOL_FAILED_REQUEST,
                    "",
                    "",
                    url.getAddress() + " " + url.getServiceKey()
                            + " safe guard client , should not be called ,must have a bug.");
        }

        // the order of judgment in the if statement cannot be changed.
        if (!(client instanceof LazyConnectExchangeClient)) {
            client = new LazyConnectExchangeClient(url, client.getExchangeHandler());
        }
    }

    /**
     * 判断关闭条件是否成立。判定条件为 {@code client.isClosed()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return client.isClosed();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code referenceCount.incrementAndGet()}。
     *
     * The reference count of current ExchangeClient, connection will be closed if all invokers destroyed.
     */
    public void incrementAndGetCount() {
        referenceCount.incrementAndGet();
    }

    /**
     * 读取数量。结果取自 {@code referenceCount.get()}。
     *
     * @return 数量
     */
    public int getCount() {
        return referenceCount.get();
    }

    /**
     * 返回字段 {@code shutdownWaitTime}。
     */
    public int getShutdownWaitTime() {
        return shutdownWaitTime;
    }

    /**
     * 将 {@code shutdownWaitTime} 保存到字段 {@code shutdownWaitTime}。
     */
    public void setShutdownWaitTime(int shutdownWaitTime) {
        this.shutdownWaitTime = shutdownWaitTime;
    }
}
