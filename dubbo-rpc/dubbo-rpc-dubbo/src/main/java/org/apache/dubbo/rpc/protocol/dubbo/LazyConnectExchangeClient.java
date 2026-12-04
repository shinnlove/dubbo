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
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.remoting.exchange.ExchangeHandler;
import org.apache.dubbo.remoting.exchange.Exchangers;
import org.apache.dubbo.rpc.RpcException;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static org.apache.dubbo.common.constants.CommonConstants.LAZY_CONNECT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_REQUEST;
import static org.apache.dubbo.remoting.Constants.SEND_RECONNECT_KEY;
import static org.apache.dubbo.rpc.protocol.dubbo.Constants.DEFAULT_LAZY_REQUEST_WITH_WARNING;
import static org.apache.dubbo.rpc.protocol.dubbo.Constants.LAZY_REQUEST_WITH_WARNING_KEY;

/**
 * 经典 Dubbo 协议调用中的 {@code LazyConnectExchangeClient}。
 * 承接 {@link org.apache.dubbo.remoting.exchange.ExchangeClient} 的约定。
 * 主要处理入口为 {@code startClose}。
 *
 * dubbo protocol support class.
 */
@SuppressWarnings("deprecation")
final class LazyConnectExchangeClient implements ExchangeClient {

    /** 记录 LazyConnectExchangeClient 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(LazyConnectExchangeClient.class);

    private final boolean requestWithWarning;

    /** URL。保存 {@link #getUrl} 返回的值。 */
    private final URL url;

    /** 请求处理器。保存 {@link #getExchangeHandler} 返回的值。 */
    private final ExchangeHandler requestHandler;

    /** 由 {@link #initClient} 加锁的锁。 */
    private final Lock connectLock = new ReentrantLock();

    private static final int warningPeriod = 5000;
    private final boolean needReconnect;

    /** 客户端。 */
    private volatile ExchangeClient client;

    /** 由 {@link #warning} 查询的{@code AtomicLong}。 */
    private final AtomicLong warningCount = new AtomicLong(0);

    /**
     * 构造时保存请求处理器。
     *
     * @param url 本次操作使用的 URL
     * @param requestHandler 请求处理器
     */
    public LazyConnectExchangeClient(URL url, ExchangeHandler requestHandler) {
        // lazy connect, need set send.reconnect = true, to avoid channel bad status.
        this.url = url.addParameter(LAZY_CONNECT_KEY, true);
        this.needReconnect = url.getParameter(SEND_RECONNECT_KEY, false);
        this.requestHandler = requestHandler;
        this.requestWithWarning = url.getParameter(LAZY_REQUEST_WITH_WARNING_KEY, DEFAULT_LAZY_REQUEST_WITH_WARNING);
    }

    /**
     * 初始化客户端。客户端有值时直接结束处理。
     */
    private void initClient() throws RemotingException {
        if (client != null) {
            return;
        }
        if (logger.isInfoEnabled()) {
            logger.info("Lazy connect to " + url);
        }
        connectLock.lock();
        try {
            if (client != null) {
                return;
            }
            this.client = Exchangers.connect(url, requestHandler);
        } finally {
            connectLock.unlock();
        }
    }

    /**
     * 内部调用 {@link #warning}。
     *
     * @param request 请求
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object)
     */
    @Override
    public CompletableFuture<Object> request(Object request) throws RemotingException {
        warning();
        checkClient();
        return client.request(request);
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 读取对端地址。
     * 客户端为空时返回 {@code InetSocketAddress.createUnresolved(url.getHost(), url.getPort())}。
     *
     * @see org.apache.dubbo.remoting.Channel#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        if (client == null) {
            return InetSocketAddress.createUnresolved(url.getHost(), url.getPort());
        } else {
            return client.getRemoteAddress();
        }
    }

    /**
     * 内部调用 {@link #warning}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout) throws RemotingException {
        warning();
        checkClient();
        return client.request(request, timeout);
    }

    /**
     * 内部调用 {@link #warning}。
     *
     * @param request 请求
     * @param executor 执行器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, ExecutorService executor) throws RemotingException {
        warning();
        checkClient();
        return client.request(request, executor);
    }

    /**
     * 内部调用 {@link #warning}。
     *
     * @param request 请求
     * @param timeout 超时时间
     * @param executor 执行器
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#request(Object,int,java.util.concurrent.ExecutorService)
     */
    @Override
    public CompletableFuture<Object> request(Object request, int timeout, ExecutorService executor)
            throws RemotingException {
        warning();
        checkClient();
        return client.request(request, timeout, executor);
    }

    /**
     * 相关处理委托给 {@code url.getAddress}。
     *
     * If {@link Constants.LAZY_REQUEST_WITH_WARNING_KEY} is configured, then warn once every 5000 invocations.
     */
    private void warning() {
        if (requestWithWarning) {
            if (warningCount.get() % warningPeriod == 0) {
                logger.warn(
                        PROTOCOL_FAILED_REQUEST,
                        "",
                        "",
                        url.getAddress() + " " + url.getServiceKey()
                                + " safe guard client , should not be called ,must have a bug.");
            }
            warningCount.incrementAndGet();
        }
    }

    /**
     * 读取通道处理器。其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        checkClient();
        return client.getChannelHandler();
    }

    /**
     * 判断已连接条件是否成立。客户端为空时返回 {@code true}。
     *
     * @see org.apache.dubbo.remoting.Channel#isConnected
     */
    @Override
    public boolean isConnected() {
        if (client == null) {
            // Before the request arrives, LazyConnectExchangeClient always exists in a normal connection state
            // to prevent ReconnectTask from initiating a reconnection action.
            return true;
        } else {
            return client.isConnected();
        }
    }

    /**
     * 读取本地地址。
     * 客户端为空时返回 {@code InetSocketAddress.createUnresolved(NetUtils.getLocalHost(), 0)}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        if (client == null) {
            return InetSocketAddress.createUnresolved(NetUtils.getLocalHost(), 0);
        } else {
            return client.getLocalAddress();
        }
    }

    /**
     * 读取请求处理器。
     *
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#getExchangeHandler
     */
    @Override
    public ExchangeHandler getExchangeHandler() {
        return requestHandler;
    }

    /**
     * 其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        checkClient();
        client.send(message);
    }

    /**
     * 其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        checkClient();
        client.send(message, sent);
    }

    /**
     * 判断关闭条件是否成立。客户端有值时返回 {@code client.isClosed()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        if (client != null) {
            return client.isClosed();
        } else {
            return false;
        }
    }

    /**
     * 执行期间关闭 {@code client}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }

    /**
     * 执行期间关闭 {@code client}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.exchange.ExchangeChannel#close
     */
    @Override
    public void close(int timeout) {
        if (client != null) {
            client.close(timeout);
            client = null;
        }
    }

    /**
     * 启动关闭。相关处理委托给 {@code client.startClose}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        if (client != null) {
            client.startClose();
        }
    }

    /**
     * 其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.Resetable#reset
     */
    @Override
    public void reset(URL url) {
        checkClient();
        client.reset(url);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code reset(getUrl().addParameters(parameters.getParameters()))}。
     *
     * @param parameters 参数集合
     * @see org.apache.dubbo.remoting.Client#reset
     */
    @Override
    @Deprecated
    public void reset(Parameters parameters) {
        reset(getUrl().addParameters(parameters.getParameters()));
    }

    /**
     * 其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @see org.apache.dubbo.remoting.Client#reconnect
     */
    @Override
    public void reconnect() throws RemotingException {
        checkClient();
        client.reconnect();
    }

    /**
     * 读取属性。客户端为空时返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#getAttribute
     */
    @Override
    public Object getAttribute(String key) {
        if (client == null) {
            return null;
        } else {
            return client.getAttribute(key);
        }
    }

    /**
     * 设置属性。其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.remoting.Channel#setAttribute
     */
    @Override
    public void setAttribute(String key, Object value) {
        checkClient();
        client.setAttribute(key, value);
    }

    /**
     * 移除属性。其中检查客户端的步骤交给 {@link #checkClient}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#removeAttribute
     */
    @Override
    public void removeAttribute(String key) {
        checkClient();
        client.removeAttribute(key);
    }

    /**
     * 检查当前对象是否包含属性。客户端为空时返回 {@code false}。
     *
     * @param key 键
     * @see org.apache.dubbo.remoting.Channel#hasAttribute
     */
    @Override
    public boolean hasAttribute(String key) {
        if (client == null) {
            return false;
        } else {
            return client.hasAttribute(key);
        }
    }

    /**
     * 检查客户端。
     * {@code !isConnected() && !needReconnect} 成立时抛出 {@code IllegalStateException}。
     */
    private void checkClient() {
        try {
            initClient();
        } catch (Exception e) {
            throw new RpcException("Fail to create remoting client for service(" + url + "): " + e.getMessage(), e);
        }

        if (!isConnected() && !needReconnect) {
            throw new IllegalStateException("LazyConnectExchangeClient is not connected normally, "
                    + "and send.reconnect is configured as false, the request fails quickly" + url);
        }
    }
}
