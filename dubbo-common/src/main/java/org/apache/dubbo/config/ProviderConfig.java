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

import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.ArrayList;
import java.util.Arrays;

import static org.apache.dubbo.common.constants.CommonConstants.EXPORT_BACKGROUND_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.EXPORT_THREAD_NUM_KEY;

/**
 * Dubbo 配置中的 {@code ProviderConfig}。
 * 承接 {@link org.apache.dubbo.config.AbstractServiceConfig} 的约定。
 *
 * Configuration for the service provider.
 *
 * @export
 * @see org.apache.dubbo.config.ProtocolConfig
 * @see ServiceConfigBase
 */
public class ProviderConfig extends AbstractServiceConfig {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 6913423882496634749L;

    /* ======== Default values for protocols, which take effect when protocol attributes are not set ======== */

    /**
     * 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。
     *
     * The IP addresses of the service (used when there are multiple network cards available).
     */
    private String host;

    /**
     * 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。
     *
     * The port of the service.
     */
    private Integer port;

    /**
     * 由 {@link #setContextpath} 更新，{@link #getContextpath} 读取。
     *
     * The context path of the service.
     */
    private String contextpath;

    /**
     * 由 {@link #setThreadpool} 更新，{@link #getThreadpool} 读取。
     *
     * The thread pool configuration.
     */
    private String threadpool;

    /**
     * 由 {@link #setThreadname} 更新，{@link #getThreadname} 读取。
     *
     * The name of the thread pool.
     */
    private String threadname;

    /**
     * 由 {@link #setThreads} 更新，{@link #getThreads} 读取。
     *
     * The size of the thread pool (fixed size).
     */
    private Integer threads;

    /**
     * 由 {@link #setIothreads} 更新，{@link #getIothreads} 读取。
     *
     * The size of the I/O thread pool (fixed size).
     */
    private Integer iothreads;

    /**
     * 由 {@link #setAlive} 更新，{@link #getAlive} 读取。
     *
     * The keep-alive time of the thread pool, default unit: TimeUnit.MILLISECONDS.
     */
    private Integer alive;

    /**
     * 由 {@link #setQueues} 更新，{@link #getQueues} 读取。
     *
     * The length of the thread pool queue.
     */
    private Integer queues;

    /**
     * 由 {@link #setAccepts} 更新，{@link #getAccepts} 读取。
     *
     * The maximum number of acceptable connections.
     */
    private Integer accepts;

    /**
     * 编解码器。由 {@link #setCodec} 更新，{@link #getCodec} 读取。
     *
     * The codec used by the protocol.
     */
    private String codec;

    /**
     * 字符集。由 {@link #setCharset} 更新，{@link #getCharset} 读取。
     *
     * The charset used for serialization.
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
     * The size of the network I/O buffer.
     */
    private Integer buffer;

    /**
     * 由 {@link #setTransporter} 更新，{@link #getTransporter} 读取。
     *
     * The transporter used by the protocol.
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
     * The mode of thread dispatching.
     */
    private String dispatcher;

    /**
     * 由 {@link #setNetworker} 更新，{@link #getNetworker} 读取。
     *
     * The networker used by the protocol.
     */
    private String networker;

    /**
     * 服务端。由 {@link #setServer} 更新，{@link #getServer} 读取。
     *
     * The server-side implementation model of the protocol.
     */
    private String server;

    /**
     * 客户端。由 {@link #setClient} 更新，{@link #getClient} 读取。
     *
     * The client-side implementation model of the protocol.
     */
    private String client;

    /**
     * 由 {@link #setTelnet} 更新，{@link #getTelnet} 读取。
     *
     * Supported telnet commands, separated by commas.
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
     * 由 {@link #setWait} 更新，{@link #getWait} 读取。
     *
     * The wait time when stopping the service.
     */
    private Integer wait;

    /**
     * 导出线程数量。由 {@link #setExportThreadNum} 更新，{@link #getExportThreadNum} 读取。
     *
     * The number of threads for the asynchronous export pool.
     */
    private Integer exportThreadNum;

    /**
     * 由 {@link #setExportBackground} 更新，{@link #getExportBackground} 读取。
     *
     * Whether the export should run in the background or not.
     *
     * @deprecated Replace with {@link ModuleConfig#setBackground(Boolean)}
     * @see ModuleConfig#setBackground(Boolean)
     */
    private Boolean exportBackground;

    public ProviderConfig() {}

    /**
     * 将 {@code moduleModel} 传给父类构造器。
     *
     * @param moduleModel 模块作用域模型
     */
    public ProviderConfig(ModuleModel moduleModel) {
        super(moduleModel);
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    @Deprecated
    public void setProtocol(String protocol) {
        this.protocols = new ArrayList<>(Arrays.asList(new ProtocolConfig(protocol)));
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
    @Deprecated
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
     * 返回字段 {@code threadname}。
     */
    public String getThreadname() {
        return threadname;
    }

    /**
     * 将 {@code threadname} 保存到字段 {@code threadname}。
     */
    public void setThreadname(String threadname) {
        this.threadname = threadname;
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
     * 返回字段 {@code wait}。
     */
    public Integer getWait() {
        return wait;
    }

    /**
     * 将 {@code wait} 保存到字段 {@code wait}。
     */
    public void setWait(Integer wait) {
        this.wait = wait;
    }

    /**
     * 读取导出线程数量。
     *
     * @return 导出线程数量
     */
    @Deprecated
    @Parameter(key = EXPORT_THREAD_NUM_KEY, excluded = true)
    public Integer getExportThreadNum() {
        return exportThreadNum;
    }

    /**
     * 设置导出线程数量。
     *
     * @param exportThreadNum 导出线程数量
     */
    @Deprecated
    public void setExportThreadNum(Integer exportThreadNum) {
        this.exportThreadNum = exportThreadNum;
    }

    /**
     * 返回字段 {@code exportBackground}。
     *
     * @deprecated replace with {@link ModuleConfig#getBackground()}
     * @see ModuleConfig#getBackground()
     * @return 布尔结果
     */
    @Deprecated
    @Parameter(key = EXPORT_BACKGROUND_KEY, excluded = true)
    public Boolean getExportBackground() {
        return exportBackground;
    }

    /**
     * 将 {@code exportBackground} 保存到字段 {@code exportBackground}。
     *
     * Whether export should run in background or not.
     *
     * @deprecated replace with {@link ModuleConfig#setBackground(Boolean)}
     * @see ModuleConfig#setBackground(Boolean)
     */
    @Deprecated
    public void setExportBackground(Boolean exportBackground) {
        this.exportBackground = exportBackground;
    }
}
