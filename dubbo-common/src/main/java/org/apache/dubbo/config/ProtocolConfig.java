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
package org.apache.dubbo.config;

import org.apache.dubbo.common.serialization.PreferSerializationProvider;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.nested.TripleConfig;
import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Optional;

import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_PROTOCOL;
import static org.apache.dubbo.common.constants.CommonConstants.JSON_CHECK_LEVEL_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.SSL_ENABLED_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.THREAD_POOL_EXHAUSTED_LISTENERS_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXCEPTION;

/**
 * 约定对外服务采用的协议、监听端口与相关传输参数。同一服务可以绑定多个协议配置，由 ServiceConfig 分别建立端点。
 *
 * Configuration for the protocol.
 */
public class ProtocolConfig extends AbstractConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 6913423882496634749L;

    /**
     * 名称。由 {@link #setName} 更新，{@link #getName} 读取。
     *
     * The name of the protocol.
     */
    private String name;

    /**
     * 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。
     *
     * The service's IP address (useful when there are multiple network cards available).
     */
    private String host;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * The service's port number.
     */
    private Integer port;

    /**
     * 由 {@link #setContextpath} 更新，{@link #getContextpath} 读取。
     *
     * The context path for the service.
     */
    private String contextpath;

    /**
     * 由 {@link #setThreadpool} 更新，{@link #getThreadpool} 读取。
     *
     * The name of the thread pool.
     */
    private String threadpool;

    /**
     * 由 {@link #setCorethreads} 更新，{@link #getCorethreads} 读取。
     *
     * The core thread size of the thread pool.
     */
    private Integer corethreads;

    /**
     * 由 {@link #setThreads} 更新，{@link #getThreads} 读取。
     *
     * The fixed size of the thread pool.
     */
    private Integer threads;

    /**
     * 由 {@link #setIothreads} 更新，{@link #getIothreads} 读取。
     *
     * The fixed size of the IO thread pool.
     */
    private Integer iothreads;

    /**
     * 由 {@link #setAlive} 更新，{@link #getAlive} 读取。
     *
     * The keep-alive time for threads in the thread pool (default unit is TimeUnit.MILLISECONDS).
     */
    private Integer alive;

    /**
     * 由 {@link #setQueues} 更新，{@link #getQueues} 读取。
     *
     * The length of the thread pool's queue.
     */
    private Integer queues;

    /**
     * 由 {@link #setThreadPoolExhaustedListeners} 更新，{@link #getThreadPoolExhaustedListeners} 读取。
     *
     * Listeners for exhausted thread pool.
     */
    private String threadPoolExhaustedListeners;

    /**
     * 由 {@link #setAccepts} 更新，{@link #getAccepts} 读取。
     *
     * The maximum acceptable connections.
     */
    private Integer accepts;

    /**
     * 编解码器。由 {@link #setCodec} 更新，{@link #getCodec} 读取。
     *
     * The protocol codec.
     */
    private String codec;

    /**
     * 序列化方式。由 {@link #setSerialization} 更新，{@link #getSerialization} 读取。
     *
     * The serialization method.
     */
    private String serialization;

    /**
     * 由 {@link #setPreferSerialization} 更新，{@link #getPreferSerialization} 读取。
     *
     * Specifies the preferred serialization method for the consumer.
     *  If specified, the consumer will use this parameter first.
     * If the Dubbo Sdk you are using contains the serialization type, the serialization method specified by the argument is used.
     * <p>
     * When this parameter is null or the serialization type specified by this parameter does not exist in the Dubbo SDK, the serialization type specified by serialization is used.
     * If the Dubbo SDK if still does not exist, the default type of the Dubbo SDK is used.
     * For Dubbo SDK >= 3.2, <code>preferSerialization</code> takes precedence over <code>serialization</code>
     * <p>
     * Supports multiple values separated by commas, e.g., "fastjson2,fastjson,hessian2".
     */
    private String preferSerialization; // default:fastjson2,hessian2

    /**
     * 字符集。由 {@link #setCharset} 更新，{@link #getCharset} 读取。
     *
     * The character set used for communication.
     */
    private String charset;

    /**
     * 由 {@link #setPayload} 更新，{@link #getPayload} 读取。
     *
     * The maximum payload length.
     */
    private Integer payload;

    /**
     * 缓冲区。由 {@link #setBuffer} 更新，{@link #getBuffer} 读取。
     *
     * The buffer size.
     */
    private Integer buffer;

    /**
     * 心跳间隔。由 {@link #setHeartbeat} 更新，{@link #getHeartbeat} 读取。
     *
     * The interval for sending heartbeats.
     */
    private Integer heartbeat;

    /**
     * 由 {@link #setAccesslog} 更新，{@link #getAccesslog} 读取。
     *
     * The access log configuration.
     */
    private String accesslog;

    /**
     * 由 {@link #setTransporter} 更新，{@link #getTransporter} 读取。
     *
     * The transporter used for communication.
     */
    private String transporter;

    /**
     * 由 {@link #setExchanger} 更新，{@link #getExchanger} 读取。
     *
     * The method of information exchange.
     */
    private String exchanger;

    /**
     * 分派器。由 {@link #setDispatcher} 更新，{@link #getDispatcher} 读取。
     *
     * The thread dispatch mode.
     */
    private String dispatcher;

    /**
     * 由 {@link #setNetworker} 更新，{@link #getNetworker} 读取。
     *
     * The networker implementation.
     */
    private String networker;

    /**
     * 服务端。由 {@link #setServer} 更新，{@link #getServer} 读取。
     *
     * The server implementation.
     */
    private String server;

    /**
     * 客户端。由 {@link #setClient} 更新，{@link #getClient} 读取。
     *
     * The client implementation.
     */
    private String client;

    /**
     * 由 {@link #setTelnet} 更新，{@link #getTelnet} 读取。
     *
     * Supported Telnet commands, separated by commas.
     */
    private String telnet;

    /**
     * 由 {@link #setPrompt} 更新，{@link #getPrompt} 读取。
     *
     * The command line prompt.
     */
    private String prompt;

    /**
     * 状态。由 {@link #setStatus} 更新，{@link #getStatus} 读取。
     *
     * The status check configuration.
     */
    private String status;

    /**
     * 注册。由 {@link #setRegister} 更新，{@link #isRegister} 读取。
     *
     * Indicates whether the service should be registered.
     */
    private Boolean register;

    // TODO: Move this property to the provider configuration.
    /**
     * 由 {@link #setKeepAlive} 更新，{@link #getKeepAlive} 读取。
     *
     * Indicates whether it is a persistent connection.
     */
    private Boolean keepAlive;

    // TODO: Move this property to the provider configuration.
    /**
     * 由 {@link #setOptimizer} 更新，{@link #getOptimizer} 读取。
     *
     * The optimizer used for dubbo protocol.
     */
    private String optimizer;

    /**
     * 扩展。由 {@link #setExtension} 更新，{@link #getExtension} 读取。
     *
     * Additional extensions.
     */
    private String extension;

    /**
     * 参数集合的索引，映射类型为 {@code Map<String, String>}。
     *
     * Custom parameters.
     */
    private Map<String, String> parameters;

    /**
     * SSL启用标志。由 {@link #setSslEnabled} 更新，{@link #getSslEnabled} 读取。
     *
     * Indicates whether SSL is enabled.
     */
    private Boolean sslEnabled;

    /**
     * 由 {@link #setExtProtocol} 更新，{@link #getExtProtocol} 读取。
     *
     * Extra protocol for this service, using Port Unification Server.
     */
    private String extProtocol;

    /** 由 {@link #setPreferredProtocol} 更新，{@link #getPreferredProtocol} 读取。 */
    private String preferredProtocol;

    /**
     * 由 {@link #setJsonCheckLevel} 更新，{@link #getJsonCheckLevel} 读取。
     *
     * JSON check level for serialization.
     */
    private String jsonCheckLevel;

    /**
     * 由 {@link #setNoInterfaceSupport} 更新，{@link #isNoInterfaceSupport} 读取。
     *
     * Indicates whether to support no interface.
     */
    private Boolean noInterfaceSupport;

    /** Triple。由 {@link #setTriple} 更新，{@link #getTriple} 读取。 */
    @Nested
    private TripleConfig triple;

    public ProtocolConfig() {}

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public ProtocolConfig(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 使用名称 创建 {@code ProtocolConfig}。
     *
     * @param name 名称
     */
    public ProtocolConfig(String name) {
        setName(name);
    }

    /**
     * 使用应用作用域模型、名称 创建 {@code ProtocolConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param name 名称
     */
    public ProtocolConfig(ApplicationModel applicationModel, String name) {
        super(applicationModel);
        setName(name);
    }

    /**
     * 使用名称、端口 创建 {@code ProtocolConfig}。
     *
     * @param name 名称
     * @param port 端口
     */
    public ProtocolConfig(String name, int port) {
        setName(name);
        setPort(port);
    }

    /**
     * 使用应用作用域模型、名称、端口 创建 {@code ProtocolConfig}。
     *
     * @param applicationModel 应用作用域模型
     * @param name 名称
     * @param port 端口
     */
    public ProtocolConfig(ApplicationModel applicationModel, String name, int port) {
        super(applicationModel);
        setName(name);
        setPort(port);
    }

    /**
     * 检查默认。相关处理委托给 {@code super.checkDefault}。
     *
     * @see org.apache.dubbo.config.AbstractConfig#checkDefault
     */
    @Override
    protected void checkDefault() {
        super.checkDefault();
        if (name == null) {
            name = DUBBO_PROTOCOL;
        }

        if (StringUtils.isBlank(preferSerialization)) {
            preferSerialization = serialization != null
                    ? serialization
                    : getScopeModel()
                            .getBeanFactory()
                            .getBean(PreferSerializationProvider.class)
                            .getPreferSerialization();
        }
    }

    /**
     * 读取名称。
     *
     * @return 名称
     */
    @Parameter(excluded = true)
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    @Parameter(excluded = true)
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    @Parameter(excluded = true)
    public Integer getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * 读取路径。结果取自 {@code getContextpath()}。
     *
     * @return 路径
     */
    @Deprecated
    @Parameter(excluded = true, attribute = false)
    public String getPath() {
        return getContextpath();
    }

    /**
     * 设置路径。具体调用 {@code setContextpath(path)}。
     *
     * @param path 路径
     */
    @Deprecated
    public void setPath(String path) {
        setContextpath(path);
    }

    /**
     * 返回字段 {@code contextpath}。
     */
    @Parameter(excluded = true)
    public String getContextpath() {
        return contextpath;
    }

    /**
     * 将 {@code contextpath} 保存到字段 {@code contextpath}。
     */
    public void setContextpath(String contextpath) {
        this.contextpath = contextpath;
    }

    /**
     * 返回字段 {@code threadpool}。
     */
    public String getThreadpool() {
        return threadpool;
    }

    /**
     * 将 {@code threadpool} 保存到字段 {@code threadpool}。
     */
    public void setThreadpool(String threadpool) {
        this.threadpool = threadpool;
    }

    /**
     * 返回字段 {@code jsonCheckLevel}。
     */
    @Parameter(key = JSON_CHECK_LEVEL_KEY)
    public String getJsonCheckLevel() {
        return jsonCheckLevel;
    }

    /**
     * 将 {@code jsonCheckLevel} 保存到字段 {@code jsonCheckLevel}。
     */
    public void setJsonCheckLevel(String jsonCheckLevel) {
        this.jsonCheckLevel = jsonCheckLevel;
    }

    /**
     * 返回字段 {@code threadPoolExhaustedListeners}。
     */
    @Parameter(key = THREAD_POOL_EXHAUSTED_LISTENERS_KEY)
    public String getThreadPoolExhaustedListeners() {
        return threadPoolExhaustedListeners;
    }

    /**
     * 将 {@code threadPoolExhaustedListeners} 保存到字段 {@code threadPoolExhaustedListeners}。
     */
    public void setThreadPoolExhaustedListeners(String threadPoolExhaustedListeners) {
        this.threadPoolExhaustedListeners = threadPoolExhaustedListeners;
    }

    /**
     * 返回字段 {@code corethreads}。
     */
    public Integer getCorethreads() {
        return corethreads;
    }

    /**
     * 将 {@code corethreads} 保存到字段 {@code corethreads}。
     */
    public void setCorethreads(Integer corethreads) {
        this.corethreads = corethreads;
    }

    /**
     * 返回字段 {@code threads}。
     */
    public Integer getThreads() {
        return threads;
    }

    /**
     * 将 {@code threads} 保存到字段 {@code threads}。
     */
    public void setThreads(Integer threads) {
        this.threads = threads;
    }

    /**
     * 返回字段 {@code iothreads}。
     */
    public Integer getIothreads() {
        return iothreads;
    }

    /**
     * 将 {@code iothreads} 保存到字段 {@code iothreads}。
     */
    public void setIothreads(Integer iothreads) {
        this.iothreads = iothreads;
    }

    /**
     * 返回字段 {@code alive}。
     */
    public Integer getAlive() {
        return alive;
    }

    /**
     * 将 {@code alive} 保存到字段 {@code alive}。
     */
    public void setAlive(Integer alive) {
        this.alive = alive;
    }

    /**
     * 返回字段 {@code queues}。
     */
    public Integer getQueues() {
        return queues;
    }

    /**
     * 将 {@code queues} 保存到字段 {@code queues}。
     */
    public void setQueues(Integer queues) {
        this.queues = queues;
    }

    /**
     * 返回字段 {@code accepts}。
     */
    public Integer getAccepts() {
        return accepts;
    }

    /**
     * 将 {@code accepts} 保存到字段 {@code accepts}。
     */
    public void setAccepts(Integer accepts) {
        this.accepts = accepts;
    }

    /**
     * 读取编解码器。
     *
     * @return 编解码器
     */
    public String getCodec() {
        return codec;
    }

    /**
     * 设置编解码器。
     *
     * @param codec 编解码器
     */
    public void setCodec(String codec) {
        this.codec = codec;
    }

    /**
     * 读取序列化方式。
     *
     * @return 序列化方式
     */
    public String getSerialization() {
        return serialization;
    }

    /**
     * 设置序列化方式。
     *
     * @param serialization 序列化方式
     */
    public void setSerialization(String serialization) {
        this.serialization = serialization;
    }

    /**
     * 返回字段 {@code preferSerialization}。
     */
    public String getPreferSerialization() {
        return preferSerialization;
    }

    /**
     * 将 {@code preferSerialization} 保存到字段 {@code preferSerialization}。
     */
    public void setPreferSerialization(String preferSerialization) {
        this.preferSerialization = preferSerialization;
    }

    /**
     * 读取字符集。
     *
     * @return 字符集
     */
    public String getCharset() {
        return charset;
    }

    /**
     * 设置字符集。
     *
     * @param charset 字符集
     */
    public void setCharset(String charset) {
        this.charset = charset;
    }

    /**
     * 返回字段 {@code payload}。
     */
    public Integer getPayload() {
        return payload;
    }

    /**
     * 将 {@code payload} 保存到字段 {@code payload}。
     */
    public void setPayload(Integer payload) {
        this.payload = payload;
    }

    /**
     * 读取缓冲区。
     *
     * @return 缓冲区
     */
    public Integer getBuffer() {
        return buffer;
    }

    /**
     * 设置缓冲区。
     *
     * @param buffer 缓冲区
     */
    public void setBuffer(Integer buffer) {
        this.buffer = buffer;
    }

    /**
     * 读取心跳间隔。
     *
     * @return 心跳间隔
     */
    public Integer getHeartbeat() {
        return heartbeat;
    }

    /**
     * 设置心跳间隔。
     *
     * @param heartbeat 心跳间隔
     */
    public void setHeartbeat(Integer heartbeat) {
        this.heartbeat = heartbeat;
    }

    /**
     * 读取服务端。
     *
     * @return 服务端
     */
    public String getServer() {
        return server;
    }

    /**
     * 设置服务端。
     *
     * @param server 服务端
     */
    public void setServer(String server) {
        this.server = server;
    }

    /**
     * 读取客户端。
     *
     * @return 客户端
     */
    public String getClient() {
        return client;
    }

    /**
     * 设置客户端。
     *
     * @param client 客户端
     */
    public void setClient(String client) {
        this.client = client;
    }

    /**
     * 返回字段 {@code accesslog}。
     */
    public String getAccesslog() {
        return accesslog;
    }

    /**
     * 将 {@code accesslog} 保存到字段 {@code accesslog}。
     */
    public void setAccesslog(String accesslog) {
        this.accesslog = accesslog;
    }

    /**
     * 返回字段 {@code telnet}。
     */
    public String getTelnet() {
        return telnet;
    }

    /**
     * 将 {@code telnet} 保存到字段 {@code telnet}。
     */
    public void setTelnet(String telnet) {
        this.telnet = telnet;
    }

    /**
     * 返回字段 {@code prompt}。
     */
    @Parameter(escaped = true)
    public String getPrompt() {
        return prompt;
    }

    /**
     * 将 {@code prompt} 保存到字段 {@code prompt}。
     */
    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 读取注册。
     *
     * @return 布尔结果
     */
    public Boolean isRegister() {
        return register;
    }

    /**
     * 设置注册。
     *
     * @param register 注册
     */
    public void setRegister(Boolean register) {
        this.register = register;
    }

    /**
     * 返回字段 {@code transporter}。
     */
    public String getTransporter() {
        return transporter;
    }

    /**
     * 将 {@code transporter} 保存到字段 {@code transporter}。
     */
    public void setTransporter(String transporter) {
        this.transporter = transporter;
    }

    /**
     * 返回字段 {@code exchanger}。
     */
    public String getExchanger() {
        return exchanger;
    }

    /**
     * 将 {@code exchanger} 保存到字段 {@code exchanger}。
     */
    public void setExchanger(String exchanger) {
        this.exchanger = exchanger;
    }

    /**
     * 结果取自 {@code getDispatcher()}。
     *
     * typo, switch to use {@link #getDispatcher()}
     *
     * @deprecated {@link #getDispatcher()}
     */
    @Deprecated
    @Parameter(excluded = true, attribute = false)
    public String getDispather() {
        return getDispatcher();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setDispatcher(dispather)}。
     *
     * typo, switch to use {@link #getDispatcher()}
     *
     * @deprecated {@link #setDispatcher(String)}
     */
    @Deprecated
    public void setDispather(String dispather) {
        setDispatcher(dispather);
    }

    /**
     * 读取分派器。
     *
     * @return 分派器
     */
    public String getDispatcher() {
        return dispatcher;
    }

    /**
     * 设置分派器。
     *
     * @param dispatcher 分派器
     */
    public void setDispatcher(String dispatcher) {
        this.dispatcher = dispatcher;
    }

    /**
     * 返回字段 {@code networker}。
     */
    public String getNetworker() {
        return networker;
    }

    /**
     * 将 {@code networker} 保存到字段 {@code networker}。
     */
    public void setNetworker(String networker) {
        this.networker = networker;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 读取SSL启用标志。
     *
     * @return SSL启用标志
     */
    @Parameter(key = SSL_ENABLED_KEY)
    public Boolean getSslEnabled() {
        return sslEnabled;
    }

    /**
     * 设置SSL启用标志。
     *
     * @param sslEnabled SSL启用标志
     */
    public void setSslEnabled(Boolean sslEnabled) {
        this.sslEnabled = sslEnabled;
    }

    /**
     * 返回字段 {@code keepAlive}。
     *
     * @return 布尔结果
     */
    public Boolean getKeepAlive() {
        return keepAlive;
    }

    /**
     * 将 {@code keepAlive} 保存到字段 {@code keepAlive}。
     */
    public void setKeepAlive(Boolean keepAlive) {
        this.keepAlive = keepAlive;
    }

    /**
     * 返回字段 {@code optimizer}。
     */
    public String getOptimizer() {
        return optimizer;
    }

    /**
     * 将 {@code optimizer} 保存到字段 {@code optimizer}。
     */
    public void setOptimizer(String optimizer) {
        this.optimizer = optimizer;
    }

    /**
     * 读取扩展。
     *
     * @return 扩展
     */
    public String getExtension() {
        return extension;
    }

    /**
     * 设置扩展。
     *
     * @param extension 扩展
     */
    public void setExtension(String extension) {
        this.extension = extension;
    }

    /**
     * 判断有效条件是否成立。判定条件为 {@code StringUtils.isNotEmpty(name)}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.config.AbstractConfig#isValid
     */
    @Override
    @Parameter(excluded = true, attribute = false)
    public boolean isValid() {
        return StringUtils.isNotEmpty(name);
    }

    /**
     * 返回字段 {@code extProtocol}。
     */
    public String getExtProtocol() {
        return extProtocol;
    }

    /**
     * 将 {@code extProtocol} 保存到字段 {@code extProtocol}。
     */
    public void setExtProtocol(String extProtocol) {
        this.extProtocol = extProtocol;
    }

    /**
     * 返回字段 {@code preferredProtocol}。
     */
    public String getPreferredProtocol() {
        return preferredProtocol;
    }

    /**
     * 将 {@code preferredProtocol} 保存到字段 {@code preferredProtocol}。
     */
    public void setPreferredProtocol(String preferredProtocol) {
        this.preferredProtocol = preferredProtocol;
    }

    /**
     * 返回字段 {@code noInterfaceSupport}。
     *
     * @return 布尔结果
     */
    public Boolean isNoInterfaceSupport() {
        return noInterfaceSupport;
    }

    /**
     * 将 {@code noInterfaceSupport} 保存到字段 {@code noInterfaceSupport}。
     */
    public void setNoInterfaceSupport(Boolean noInterfaceSupport) {
        this.noInterfaceSupport = noInterfaceSupport;
    }

    /**
     * 读取Triple。
     *
     * @return Triple
     */
    public TripleConfig getTriple() {
        return triple;
    }

    /**
     * 返回路径中使用 {@code triple} 作为结果。
     */
    @Parameter(excluded = true)
    public TripleConfig getTripleOrDefault() {
        if (triple == null) {
            triple = new TripleConfig();
        }
        return triple;
    }

    /**
     * 设置Triple。
     *
     * @param triple Triple
     */
    public void setTriple(TripleConfig triple) {
        this.triple = triple;
    }

    /**
     * 合并协议。来源配置为空时直接结束处理。
     *
     * @param sourceConfig 来源配置
     */
    public void mergeProtocol(ProtocolConfig sourceConfig) {
        if (sourceConfig == null) {
            return;
        }
        Field[] targetFields = getClass().getDeclaredFields();
        try {
            Map<String, Object> protocolConfigMap = CollectionUtils.objToMap(sourceConfig);
            for (Field targetField : targetFields) {
                Optional.ofNullable(protocolConfigMap.get(targetField.getName()))
                        .ifPresent(value -> {
                            try {
                                targetField.setAccessible(true);
                                if (targetField.get(this) == null) {
                                    targetField.set(this, value);
                                }
                            } catch (IllegalAccessException e) {
                                throw new RuntimeException(e);
                            }
                        });
            }
        } catch (Exception e) {
            logger.error(COMMON_UNEXPECTED_EXCEPTION, "", "", "merge protocol config fail, error: ", e);
        }
    }
}
