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
package org.apache.dubbo.rpc.protocol.tri.h3.negotiation;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.api.connection.AbstractConnectionClient;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_ERROR_CLOSE_CLIENT;

/**
 * Triple 协议调用中的 {@code AutoSwitchConnectionClient}。
 * 承接 {@link org.apache.dubbo.remoting.api.connection.AbstractConnectionClient} 的约定。
 */
public class AutoSwitchConnectionClient extends AbstractConnectionClient {

    /** 最大值重试次数的取值为 {@code 8}。 */
    private static final int MAX_RETRIES = 8;

    private final URL url;

    /** 连接客户端。 */
    private final AbstractConnectionClient connectionClient;

    /** 在 {@link #negotiateSuccess} 中通过 {@code addConnectedListener} 访问的 {@code AbstractConnectionClient}。 */
    private AbstractConnectionClient http3ConnectionClient;

    /** 执行器。由 {@link #negotiateEnd} 更新的状态。 */
    private ScheduledExecutorService executor;

    /** 由 {@link #negotiateEnd} 更新的状态。 */
    private NegotiateClientCall clientCall;

    /** 由 {@link #negotiateSuccess} 更新的状态。 */
    private boolean negotiated = false;

    /** 由 {@link #setHttp3Connected} 更新，{@link #isHttp3Connected} 读取。 */
    private boolean http3Connected = false;

    /** 由 {@link #negotiate} 更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean scheduling = new AtomicBoolean();

    private int attempt = 0;

    /**
     * 构造时保存URL、连接客户端。
     *
     * @param url 本次操作使用的 URL
     * @param connectionClient 连接客户端
     */
    public AutoSwitchConnectionClient(URL url, AbstractConnectionClient connectionClient) {
        this.url = url;
        this.connectionClient = connectionClient;
        executor = Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("Dubbo-http3-negotiation"));
        ClassLoader tccl = Thread.currentThread().getContextClassLoader();
        connectionClient.addConnectedListener(() -> ClassUtils.runWith(tccl, () -> executor.execute(this::negotiate)));
        increase();
        if (logger.isInfoEnabled()) {
            logger.info(
                    "Start HTTP/3 AutoSwitchConnectionClient {} connect to the server {}",
                    NetUtils.getLocalAddress(),
                    url.toInetSocketAddress());
        }
    }

    /**
     * 读取基础URL。相关处理委托给 {@code url.getParameter}。
     *
     * @return 基础URL
     */
    private String getBaseUrl() {
        boolean ssl = url.getParameter(CommonConstants.SSL_ENABLED_KEY, false);
        CharSequence scheme = ssl ? TripleConstants.HTTPS_SCHEME : TripleConstants.HTTP_SCHEME;
        return scheme + "://" + url.getHost() + ':' + url.getPort() + '/';
    }

    /**
     * {@code negotiated} 成立时直接结束处理。其中读取基础URL的步骤交给 {@link #getBaseUrl}。
     */
    private void negotiate() {
        if (negotiated) {
            return;
        }
        scheduling.set(false);
        if (clientCall == null) {
            clientCall = new NegotiateClientCall(connectionClient, executor);
        }
        logger.info("Start HTTP/3 negotiation for [{}]", getBaseUrl());
        clientCall.start(url).whenComplete((altSvc, t) -> {
            if (t == null) {
                if (altSvc.contains("h3=")) {
                    negotiateSuccess();
                    return;
                }
                logger.info(
                        "HTTP/3 negotiation succeed, but provider reply alt-svc='{}' not support HTTP/3 for [{}]",
                        altSvc,
                        getBaseUrl());
                return;
            }
            if (scheduling.compareAndSet(false, true)) {
                reScheduleNegotiate(t);
            }
        });
    }

    /**
     * 其中读取基础URL的步骤交给 {@link #getBaseUrl}。
     */
    private void negotiateSuccess() {
        negotiated = true;
        logger.info("HTTP/3 negotiation succeed for [{}], create http3 client", getBaseUrl());
        http3ConnectionClient = Helper.createHttp3Client(url, connectionClient.getDelegateHandler());
        http3ConnectionClient.addConnectedListener(() -> setHttp3Connected(true));
        http3ConnectionClient.addDisconnectedListener(() -> setHttp3Connected(false));
        negotiateEnd();
    }

    /**
     * 其中读取基础URL的步骤交给 {@link #getBaseUrl}。
     */
    private void reScheduleNegotiate(Throwable t) {
        if (attempt++ < MAX_RETRIES) {
            int delay = 1 << attempt + 2;
            logger.info("HTTP/3 negotiation failed, retry after {} seconds for [{}]", delay, getBaseUrl(), t);
            executor.schedule(this::negotiate, delay, TimeUnit.SECONDS);
            return;
        }
        logger.warn(
                PROTOCOL_ERROR_CLOSE_CLIENT,
                "",
                "",
                "Max retries " + MAX_RETRIES + " reached, HTTP/3 negotiation failed for " + getBaseUrl(),
                t);
        negotiateEnd();
    }

    /**
     * 相关处理委托给 {@code scheduling.set}。
     */
    private void negotiateEnd() {
        scheduling.set(false);
        executor.shutdown();
        executor = null;
        clientCall = null;
    }

    /**
     * 将 {@code http3Connected} 保存到字段 {@code http3Connected}。
     */
    private void setHttp3Connected(boolean http3Connected) {
        this.http3Connected = http3Connected;
        logger.info("Switch protocol to {} for [{}]", http3Connected ? "HTTP/3" : "HTTP/2", url.toString(""));
    }

    /**
     * 返回字段 {@code http3Connected}。
     *
     * @return 条件是否成立
     */
    public boolean isHttp3Connected() {
        return http3Connected;
    }

    /**
     * 判断已连接条件是否成立。相关处理委托给 {@code http3ConnectionClient.isConnected}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#isConnected
     */
    @Override
    public boolean isConnected() {
        return http3Connected ? http3ConnectionClient.isConnected() : connectionClient.isConnected();
    }

    /**
     * 读取本地地址。相关处理委托给 {@code http3ConnectionClient.getLocalAddress}。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return http3Connected ? http3ConnectionClient.getLocalAddress() : connectionClient.getLocalAddress();
    }

    /**
     * 相关处理委托给 {@code connectionClient.release}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#release
     */
    @Override
    public boolean release() {
        try {
            connectionClient.release();
        } catch (Throwable t) {
            logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", t.getMessage(), t);
        }
        if (http3ConnectionClient != null) {
            try {
                http3ConnectionClient.release();
            } catch (Throwable t) {
                logger.warn(PROTOCOL_ERROR_CLOSE_CLIENT, "", "", t.getMessage(), t);
            }
        }
        return true;
    }

    /**
     * 初始化连接客户端。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#initConnectionClient
     */
    @Override
    protected void initConnectionClient() {
        throw new UnsupportedOperationException();
    }

    /**
     * 判断可用状态条件是否成立。相关处理委托给 {@code http3ConnectionClient.isAvailable}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return http3Connected ? http3ConnectionClient.isAvailable() : connectionClient.isAvailable();
    }

    /**
     * 添加关闭监听器。具体调用 {@code connectionClient.addCloseListener(func)}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addCloseListener
     */
    @Override
    public void addCloseListener(Runnable func) {
        connectionClient.addCloseListener(func);
    }

    /**
     * 添加已连接监听器。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addConnectedListener
     */
    @Override
    public void addConnectedListener(Runnable func) {
        throw new UnsupportedOperationException();
    }

    /**
     * 添加断连监听器。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#addDisconnectedListener
     */
    @Override
    public void addDisconnectedListener(Runnable func) {
        throw new UnsupportedOperationException();
    }

    /**
     * 处理已连接。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#onConnected
     */
    @Override
    public void onConnected(Object channel) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void onGoaway(Object channel) {
        throw new UnsupportedOperationException();
    }

    /**
     * 执行期间释放 {@code connectionClient}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#destroy
     */
    @Override
    public void destroy() {
        connectionClient.destroy();
        if (http3ConnectionClient != null) {
            http3ConnectionClient.destroy();
        }
    }

    /**
     * 读取通道。相关处理委托给 {@code http3ConnectionClient.getChannel}。
     *
     * @see org.apache.dubbo.remoting.api.connection.AbstractConnectionClient#getChannel
     */
    @Override
    public <T> T getChannel(Boolean generalizable) {
        return http3Connected
                ? http3ConnectionClient.getChannel(generalizable)
                : connectionClient.getChannel(generalizable);
    }

    @Override
    protected void doOpen() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void doClose() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void doConnect() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void doDisConnect() {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取通道。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#getChannel
     */
    @Override
    protected Channel getChannel() {
        throw new UnsupportedOperationException();
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.remoting.transport.AbstractClient#toString
     */
    @Override
    public String toString() {
        return "AutoSwitchConnectionClient{" + "http3Enabled=" + http3Connected + ", http3=" + http3ConnectionClient
                + ", http2=" + connectionClient + '}';
    }
}
