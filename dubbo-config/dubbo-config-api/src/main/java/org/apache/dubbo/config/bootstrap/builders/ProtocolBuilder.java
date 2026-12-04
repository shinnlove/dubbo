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

import org.apache.dubbo.config.ProtocolConfig;

import java.util.Map;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractBuilder} 的约定。
 *
 * This is a builder for build {@link ProtocolConfig}.
 *
 * @since 2.7
 */
public class ProtocolBuilder extends AbstractBuilder<ProtocolConfig, ProtocolBuilder> {
    /**
     * 名称。由 {@link #name} 更新的状态。
     *
     * Protocol name
     */
    private String name;

    /**
     * 主机名。由 {@link #host} 更新的状态。
     *
     * Service ip address (when there are multiple network cards available)
     */
    private String host;

    /**
     * 端口。由 {@link #port} 更新的状态。
     *
     * Service port
     */
    private Integer port;

    /**
     * 由 {@link #contextpath} 更新的状态。
     *
     * Context path
     */
    private String contextpath;

    /**
     * 由 {@link #threadpool} 更新的状态。
     *
     * Thread pool
     */
    private String threadpool;

    /**
     * 由 {@link #corethreads} 更新的状态。
     *
     * Thread pool core thread size
     */
    private Integer corethreads;

    /**
     * 由 {@link #threads} 更新的状态。
     *
     * Thread pool size (fixed size)
     */
    private Integer threads;

    /**
     * 由 {@link #iothreads} 更新的状态。
     *
     * IO thread pool size (fixed size)
     */
    private Integer iothreads;

    /**
     * 由 {@link #queues} 更新的状态。
     *
     * Thread pool's queue length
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
     * 序列化方式。由 {@link #serialization} 更新的状态。
     *
     * Serialization
     */
    private String serialization;

    /**
     * 字符集。由 {@link #charset} 更新的状态。
     *
     * Charset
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
     * Buffer size
     */
    private Integer buffer;

    /**
     * 心跳间隔。由 {@link #heartbeat} 更新的状态。
     *
     * Heartbeat interval
     */
    private Integer heartbeat;

    /**
     * 由 {@link #accesslog} 更新的状态。
     *
     * Access log
     */
    private String accesslog;

    /**
     * 由 {@link #transporter} 更新的状态。
     *
     * Transporter
     */
    private String transporter;

    /**
     * 由 {@link #exchanger} 更新的状态。
     *
     * How information is exchanged
     */
    private String exchanger;

    /**
     * 分派器。由 {@link #dispatcher} 更新的状态。
     *
     * Thread dispatch mode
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
     * Sever impl
     */
    private String server;

    /**
     * 客户端。由 {@link #client} 更新的状态。
     *
     * Client impl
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
     * 注册。由 {@link #register} 更新的状态。
     *
     * Whether to register
     */
    private Boolean register;

    /**
     * whether it is a persistent connection
     */
    // TODO add this to provider config
    /** 由 {@link #keepAlive} 更新的状态。 */
    private Boolean keepAlive;

    // TODO add this to provider config
    /** 由 {@link #optimizer} 更新的状态。 */
    private String optimizer;

    /**
     * 扩展。由 {@link #extension} 更新的状态。
     *
     * The extension
     */
    private String extension;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * The customized parameters
     */
    private Map<String, String> parameters;

    /** SSL启用标志。由 {@link #isSslEnabled} 更新的状态。 */
    private Boolean sslEnabled;

    /*
     * Extra Protocol for this service, using Port Unification Server
     */
    /** 由 {@link #extProtocol} 更新的状态。 */
    private String extProtocol;

    /**
     * 由 {@link #isDefault} 更新的状态。
     *
     * If it's default
     */
    private Boolean isDefault;

    /**
     * 新建并返回 {@code ProtocolBuilder}。
     */
    public static ProtocolBuilder newBuilder() {
        return new ProtocolBuilder();
    }

    /**
     * 结果取自 {@code super.id(id)}。
     *
     * @param id 标识
     */
    public ProtocolBuilder id(String id) {
        return super.id(id);
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public ProtocolBuilder name(String name) {
        this.name = name;
        return getThis();
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public ProtocolBuilder host(String host) {
        this.host = host;
        return getThis();
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public ProtocolBuilder port(Integer port) {
        this.port = port;
        return getThis();
    }

    /**
     * 将 {@code contextpath} 保存到字段 {@code contextpath}。
     */
    public ProtocolBuilder contextpath(String contextpath) {
        this.contextpath = contextpath;
        return getThis();
    }

    /**
     * 将 {@code path} 保存到字段 {@code contextpath}。
     *
     * @param path
     * @return ProtocolBuilder
     * @see ProtocolBuilder#contextpath(String)
     */
    @Deprecated
    public ProtocolBuilder path(String path) {
        this.contextpath = path;
        return getThis();
    }

    /**
     * 将 {@code threadpool} 保存到字段 {@code threadpool}。
     */
    public ProtocolBuilder threadpool(String threadpool) {
        this.threadpool = threadpool;
        return getThis();
    }

    /**
     * 将 {@code corethreads} 保存到字段 {@code corethreads}。
     */
    public ProtocolBuilder corethreads(Integer corethreads) {
        this.corethreads = corethreads;
        return getThis();
    }

    /**
     * 将 {@code threads} 保存到字段 {@code threads}。
     */
    public ProtocolBuilder threads(Integer threads) {
        this.threads = threads;
        return getThis();
    }

    /**
     * 将 {@code iothreads} 保存到字段 {@code iothreads}。
     */
    public ProtocolBuilder iothreads(Integer iothreads) {
        this.iothreads = iothreads;
        return getThis();
    }

    /**
     * 将 {@code queues} 保存到字段 {@code queues}。
     */
    public ProtocolBuilder queues(Integer queues) {
        this.queues = queues;
        return getThis();
    }

    /**
     * 将 {@code accepts} 保存到字段 {@code accepts}。
     */
    public ProtocolBuilder accepts(Integer accepts) {
        this.accepts = accepts;
        return getThis();
    }

    /**
     * 设置编解码器。
     *
     * @param codec 编解码器
     */
    public ProtocolBuilder codec(String codec) {
        this.codec = codec;
        return getThis();
    }

    /**
     * 设置序列化方式。
     *
     * @param serialization 序列化方式
     */
    public ProtocolBuilder serialization(String serialization) {
        this.serialization = serialization;
        return getThis();
    }

    /**
     * 设置字符集。
     *
     * @param charset 字符集
     */
    public ProtocolBuilder charset(String charset) {
        this.charset = charset;
        return getThis();
    }

    /**
     * 将 {@code payload} 保存到字段 {@code payload}。
     */
    public ProtocolBuilder payload(Integer payload) {
        this.payload = payload;
        return getThis();
    }

    /**
     * 设置缓冲区。
     *
     * @param buffer 缓冲区
     */
    public ProtocolBuilder buffer(Integer buffer) {
        this.buffer = buffer;
        return getThis();
    }

    /**
     * 设置心跳间隔。
     *
     * @param heartbeat 心跳间隔
     */
    public ProtocolBuilder heartbeat(Integer heartbeat) {
        this.heartbeat = heartbeat;
        return getThis();
    }

    /**
     * 将 {@code accesslog} 保存到字段 {@code accesslog}。
     */
    public ProtocolBuilder accesslog(String accesslog) {
        this.accesslog = accesslog;
        return getThis();
    }

    /**
     * 将 {@code transporter} 保存到字段 {@code transporter}。
     */
    public ProtocolBuilder transporter(String transporter) {
        this.transporter = transporter;
        return getThis();
    }

    /**
     * 将 {@code exchanger} 保存到字段 {@code exchanger}。
     */
    public ProtocolBuilder exchanger(String exchanger) {
        this.exchanger = exchanger;
        return getThis();
    }

    /**
     * 设置分派器。
     *
     * @param dispatcher 分派器
     */
    public ProtocolBuilder dispatcher(String dispatcher) {
        this.dispatcher = dispatcher;
        return getThis();
    }

    /**
     * 将 {@code dispather} 保存到字段 {@code dispatcher}。
     *
     * @param dispather
     * @return ProtocolBuilder
     * @see ProtocolBuilder#dispatcher(String)
     */
    @Deprecated
    public ProtocolBuilder dispather(String dispather) {
        this.dispatcher = dispather;
        return getThis();
    }

    /**
     * 将 {@code networker} 保存到字段 {@code networker}。
     */
    public ProtocolBuilder networker(String networker) {
        this.networker = networker;
        return getThis();
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public ProtocolBuilder server(String server) {
        this.server = server;
        return getThis();
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public ProtocolBuilder client(String client) {
        this.client = client;
        return getThis();
    }

    /**
     * 将 {@code telnet} 保存到字段 {@code telnet}。
     */
    public ProtocolBuilder telnet(String telnet) {
        this.telnet = telnet;
        return getThis();
    }

    /**
     * 将 {@code prompt} 保存到字段 {@code prompt}。
     */
    public ProtocolBuilder prompt(String prompt) {
        this.prompt = prompt;
        return getThis();
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public ProtocolBuilder status(String status) {
        this.status = status;
        return getThis();
    }

    /**
     * 设置注册。
     *
     * @param register 注册
     */
    public ProtocolBuilder register(Boolean register) {
        this.register = register;
        return getThis();
    }

    /**
     * 将 {@code keepAlive} 保存到字段 {@code keepAlive}。
     */
    public ProtocolBuilder keepAlive(Boolean keepAlive) {
        this.keepAlive = keepAlive;
        return getThis();
    }

    /**
     * 将 {@code optimizer} 保存到字段 {@code optimizer}。
     */
    public ProtocolBuilder optimizer(String optimizer) {
        this.optimizer = optimizer;
        return getThis();
    }

    /**
     * 设置扩展。
     *
     * @param extension 扩展
     */
    public ProtocolBuilder extension(String extension) {
        this.extension = extension;
        return getThis();
    }

    /**
     * 将 {@code appendParameter(parameters, key, value)} 保存到字段 {@code parameters}。
     *
     * @param key 键
     * @param value 值
     */
    public ProtocolBuilder appendParameter(String key, String value) {
        this.parameters = appendParameter(parameters, key, value);
        return getThis();
    }

    /**
     * 将 {@code appendParameters(parameters, appendParameters)} 保存到字段 {@code parameters}。
     */
    public ProtocolBuilder appendParameters(Map<String, String> appendParameters) {
        this.parameters = appendParameters(parameters, appendParameters);
        return getThis();
    }

    /**
     * 设置SSL启用标志。
     *
     * @param sslEnabled SSL启用标志
     */
    public ProtocolBuilder isSslEnabled(Boolean sslEnabled) {
        this.sslEnabled = sslEnabled;
        return getThis();
    }

    /**
     * 将 {@code extProtocol} 保存到字段 {@code extProtocol}。
     */
    public ProtocolBuilder extProtocol(String extProtocol) {
        this.extProtocol = extProtocol;
        return getThis();
    }

    /**
     * 将 {@code isDefault} 保存到字段 {@code isDefault}。
     */
    public ProtocolBuilder isDefault(Boolean isDefault) {
        this.isDefault = isDefault;
        return getThis();
    }

    /**
     * 相关处理委托给 {@code protocolConfig.setAccepts}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ProtocolConfig build() {
        ProtocolConfig protocolConfig = new ProtocolConfig();
        super.build(protocolConfig);

        protocolConfig.setAccepts(accepts);
        protocolConfig.setAccesslog(accesslog);
        protocolConfig.setBuffer(buffer);
        protocolConfig.setCharset(charset);
        protocolConfig.setClient(client);
        protocolConfig.setCodec(codec);
        protocolConfig.setContextpath(contextpath);
        protocolConfig.setCorethreads(corethreads);
        protocolConfig.setDefault(isDefault);
        protocolConfig.setDispatcher(dispatcher);
        protocolConfig.setExchanger(exchanger);
        protocolConfig.setExtension(extension);
        protocolConfig.setHeartbeat(heartbeat);
        protocolConfig.setHost(host);
        protocolConfig.setIothreads(iothreads);
        protocolConfig.setKeepAlive(keepAlive);
        protocolConfig.setName(name);
        protocolConfig.setNetworker(networker);
        protocolConfig.setOptimizer(optimizer);
        protocolConfig.setParameters(parameters);
        protocolConfig.setPayload(payload);
        protocolConfig.setPort(port);
        protocolConfig.setPrompt(prompt);
        protocolConfig.setQueues(queues);
        protocolConfig.setRegister(register);
        protocolConfig.setSerialization(serialization);
        protocolConfig.setServer(server);
        protocolConfig.setStatus(status);
        protocolConfig.setTelnet(telnet);
        protocolConfig.setThreadpool(threadpool);
        protocolConfig.setThreads(threads);
        protocolConfig.setTransporter(transporter);
        protocolConfig.setSslEnabled(sslEnabled);
        protocolConfig.setExtProtocol(extProtocol);

        return protocolConfig;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ProtocolBuilder getThis() {
        return this;
    }
}
