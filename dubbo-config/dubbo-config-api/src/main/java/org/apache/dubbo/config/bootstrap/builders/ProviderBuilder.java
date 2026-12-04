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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ProviderConfig;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractServiceBuilder} 的约定。
 *
 * This is a builder for build {@link ProviderConfig}.
 *
 * @since 2.7
 */
public class ProviderBuilder extends AbstractServiceBuilder<ProviderConfig, ProviderBuilder> {

    /**
     * 主机名。由 {@link #host} 更新的状态。
     *
     * Service ip addresses (used when there are multiple network cards available)
     */
    private String host;

    /**
     * 端口。由 {@link #port} 更新的状态。
     *
     * Service port
     */
    private Integer port;

    /**
     * 由 {@link #contextPath} 更新的状态。
     *
     * Context path
     */
    private String contextpath;

    /**
     * 由 {@link #threadPool} 更新的状态。
     *
     * Thread pool
     */
    private String threadpool;

    /**
     * 由 {@link #threadName} 更新的状态。
     *
     * Thread pool name
     */
    private String threadname;

    /**
     * 由 {@link #threads} 更新的状态。
     *
     * Thread pool size (fixed size)
     */
    private Integer threads;

    /**
     * 由 {@link #ioThreads} 更新的状态。
     *
     * IO thread pool size (fixed size)
     */
    private Integer iothreads;

    /**
     * 由 {@link #alive} 更新的状态。
     *
     * Thread pool keepAliveTime, default unit TimeUnit.MILLISECONDS
     */
    private Integer alive;

    /**
     * 由 {@link #queues} 更新的状态。
     *
     * Thread pool queue length
     */
    private Integer queues;

    /**
     * 由 {@link #accepts} 更新的状态。
     *
     * Max acceptable connections
     */
    private Integer accepts;

    /**
     * 编解码器。由 {@link #codec} 更新的状态。
     *
     * Protocol codec
     */
    private String codec;

    /**
     * 字符集。由 {@link #charset} 更新的状态。
     *
     * The serialization charset
     */
    private String charset;

    /**
     * 由 {@link #payload} 更新的状态。
     *
     * Payload max length
     */
    private Integer payload;

    /**
     * 缓冲区。由 {@link #buffer} 更新的状态。
     *
     * The network io buffer size
     */
    private Integer buffer;

    /**
     * 由 {@link #transporter} 更新的状态。
     *
     * Transporter
     */
    private String transporter;

    /**
     * 由 {@link #exchanger} 更新的状态。
     *
     * How information gets exchanged
     */
    private String exchanger;

    /**
     * 分派器。由 {@link #dispatcher} 更新的状态。
     *
     * Thread dispatching mode
     */
    private String dispatcher;

    /**
     * 由 {@link #networker} 更新的状态。
     *
     * Networker
     */
    private String networker;

    /**
     * 服务端。由 {@link #server} 更新的状态。
     *
     * The server-side implementation model of the protocol
     */
    private String server;

    /**
     * 客户端。由 {@link #client} 更新的状态。
     *
     * The client-side implementation model of the protocol
     */
    private String client;

    /**
     * 由 {@link #telnet} 更新的状态。
     *
     * Supported telnet commands, separated with comma.
     */
    private String telnet;

    /**
     * 由 {@link #prompt} 更新的状态。
     *
     * Command line prompt
     */
    private String prompt;

    /**
     * 状态。由 {@link #status} 更新的状态。
     *
     * Status check
     */
    private String status;

    /**
     * 由 {@link #wait} 更新的状态。
     *
     * Wait time when stop
     */
    private Integer wait;

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * Whether to use the default protocol
     */
    private Boolean isDefault;

    /**
     * 新建并返回 {@code ProviderBuilder}。
     */
    public static ProviderBuilder newBuilder() {
        return new ProviderBuilder();
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public ProviderBuilder host(String host) {
        this.host = host;
        return getThis();
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public ProviderBuilder port(Integer port) {
        this.port = port;
        return getThis();
    }

    /**
     * 将 {@code contextPath} 保存到字段 {@code contextpath}。
     *
     * @param contextPath 上下文路径
     */
    public ProviderBuilder contextPath(String contextPath) {
        this.contextpath = contextPath;
        return getThis();
    }

    /**
     * 将 {@code threadPool} 保存到字段 {@code threadpool}。
     *
     * @param threadPool 线程池
     */
    public ProviderBuilder threadPool(String threadPool) {
        this.threadpool = threadPool;
        return getThis();
    }

    /**
     * 将 {@code threadName} 保存到字段 {@code threadname}。
     *
     * @param threadName 线程名
     */
    public ProviderBuilder threadName(String threadName) {
        this.threadname = threadName;
        return getThis();
    }

    /**
     * 将 {@code threads} 保存到字段 {@code threads}。
     */
    public ProviderBuilder threads(Integer threads) {
        this.threads = threads;
        return getThis();
    }

    /**
     * 将 {@code ioThreads} 保存到字段 {@code iothreads}。
     */
    public ProviderBuilder ioThreads(Integer ioThreads) {
        this.iothreads = ioThreads;
        return getThis();
    }

    /**
     * 将 {@code alive} 保存到字段 {@code alive}。
     */
    public ProviderBuilder alive(Integer alive) {
        this.alive = alive;
        return getThis();
    }

    /**
     * 将 {@code queues} 保存到字段 {@code queues}。
     */
    public ProviderBuilder queues(Integer queues) {
        this.queues = queues;
        return getThis();
    }

    /**
     * 将 {@code accepts} 保存到字段 {@code accepts}。
     */
    public ProviderBuilder accepts(Integer accepts) {
        this.accepts = accepts;
        return getThis();
    }

    /**
     * 设置编解码器。
     *
     * @param codec 编解码器
     */
    public ProviderBuilder codec(String codec) {
        this.codec = codec;
        return getThis();
    }

    /**
     * 设置字符集。
     *
     * @param charset 字符集
     */
    public ProviderBuilder charset(String charset) {
        this.charset = charset;
        return getThis();
    }

    /**
     * 将 {@code payload} 保存到字段 {@code payload}。
     */
    public ProviderBuilder payload(Integer payload) {
        this.payload = payload;
        return getThis();
    }

    /**
     * 设置缓冲区。
     *
     * @param buffer 缓冲区
     */
    public ProviderBuilder buffer(Integer buffer) {
        this.buffer = buffer;
        return getThis();
    }

    /**
     * 将 {@code transporter} 保存到字段 {@code transporter}。
     */
    public ProviderBuilder transporter(String transporter) {
        this.transporter = transporter;
        return getThis();
    }

    /**
     * 将 {@code exchanger} 保存到字段 {@code exchanger}。
     */
    public ProviderBuilder exchanger(String exchanger) {
        this.exchanger = exchanger;
        return getThis();
    }

    /**
     * 设置分派器。
     *
     * @param dispatcher 分派器
     */
    public ProviderBuilder dispatcher(String dispatcher) {
        this.dispatcher = dispatcher;
        return getThis();
    }

    /**
     * 将 {@code networker} 保存到字段 {@code networker}。
     */
    public ProviderBuilder networker(String networker) {
        this.networker = networker;
        return getThis();
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public ProviderBuilder server(String server) {
        this.server = server;
        return getThis();
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public ProviderBuilder client(String client) {
        this.client = client;
        return getThis();
    }

    /**
     * 将 {@code telnet} 保存到字段 {@code telnet}。
     */
    public ProviderBuilder telnet(String telnet) {
        this.telnet = telnet;
        return getThis();
    }

    /**
     * 将 {@code prompt} 保存到字段 {@code prompt}。
     */
    public ProviderBuilder prompt(String prompt) {
        this.prompt = prompt;
        return getThis();
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public ProviderBuilder status(String status) {
        this.status = status;
        return getThis();
    }

    /**
     * 将 {@code wait} 保存到字段 {@code wait}。
     */
    public ProviderBuilder wait(Integer wait) {
        this.wait = wait;
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public ProviderBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code provider.setHost}。
     */
    public ProviderConfig build() {
        ProviderConfig provider = new ProviderConfig();
        super.build(provider);

        provider.setHost(host);
        provider.setPort(port);
        provider.setContextpath(contextpath);
        provider.setThreadpool(threadpool);
        provider.setThreadname(threadname);
        provider.setThreads(threads);
        provider.setIothreads(iothreads);
        provider.setAlive(alive);
        provider.setQueues(queues);
        provider.setAccepts(accepts);
        provider.setCodec(codec);
        provider.setPayload(payload);
        provider.setCharset(charset);
        provider.setBuffer(buffer);
        provider.setTransporter(transporter);
        provider.setExchanger(exchanger);
        provider.setDispatcher(dispatcher);
        provider.setNetworker(networker);
        provider.setServer(server);
        provider.setClient(client);
        provider.setTelnet(telnet);
        provider.setPrompt(prompt);
        provider.setStatus(status);
        provider.setWait(wait);
        provider.setDefault(isDefault);

        return provider;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ProviderBuilder getThis() {
        return this;
    }
}
