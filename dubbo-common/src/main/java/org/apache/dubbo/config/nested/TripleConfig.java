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
package org.apache.dubbo.config.nested;

import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.config.support.Parameter;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code TripleConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for triple protocol.
 */
public class TripleConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -3682252713701362155L;

    /** 默认最大值消息体大小的取值为 {@code 8_388_608}。 */
    public static final int DEFAULT_MAX_BODY_SIZE = 8_388_608;

    /** 默认最大值响应消息体大小的取值为 {@code 8_388_608}。 */
    public static final int DEFAULT_MAX_RESPONSE_BODY_SIZE = 8_388_608;

    /** {@code DEFAULT_MAX_CHUNK_SIZE}的取值为 {@code 8_388_608}。 */
    public static final int DEFAULT_MAX_CHUNK_SIZE = 8_388_608;

    /** 默认最大值首部大小的取值为 {@code 8_192}。 */
    public static final int DEFAULT_MAX_HEADER_SIZE = 8_192;

    public static final int DEFAULT_MAX_INITIAL_LINE_LENGTH = 4_096;

    /** 默认初始缓冲区大小的取值为 {@code 16_384}。 */
    public static final int DEFAULT_INITIAL_BUFFER_SIZE = 16_384;

    /** 默认首部表大小的取值为 {@code 4_096}。 */
    public static final int DEFAULT_HEADER_TABLE_SIZE = 4_096;

    public static final boolean DEFAULT_ENABLE_PUSH = false;
    public static final int DEFAULT_MAX_CONCURRENT_STREAMS = Integer.MAX_VALUE;

    /** {@code DEFAULT_INITIAL_WINDOW_SIZE}的取值为 {@code 8_388_608}。 */
    public static final int DEFAULT_INITIAL_WINDOW_SIZE = 8_388_608;

    public static final int DEFAULT_CONNECTION_INITIAL_WINDOW_SIZE_KEY = 65_536;

    /** 默认最大值帧大小的取值为 {@code 8_388_608}。 */
    public static final int DEFAULT_MAX_FRAME_SIZE = 8_388_608;

    /** 默认最大值首部列表大小的取值为 {@code 32_768}。 */
    public static final int DEFAULT_MAX_HEADER_LIST_SIZE = 32_768;

    /** 默认最大值消息大小的取值为 {@code 50 * 1024 * 1024}。 */
    public static final int DEFAULT_MAX_MESSAGE_SIZE = 50 * 1024 * 1024;

    public static final float DEFAULT_WINDOW_UPDATE_RATIO = 0.5f;

    /** 参数键，取值为 {@code "dubbo.protocol.triple.max-message-size"}。 */
    public static final String H2_SETTINGS_MAX_MESSAGE_SIZE_KEY = "dubbo.protocol.triple.max-message-size";

    /**
     * 由 {@link #setVerbose} 更新，{@link #getVerbose} 读取。
     *
     * Whether enable verbose mode.
     * When true, the application will produce detailed logging output
     * to help with debugging and monitoring. This is useful for
     * troubleshooting and understanding the application's behavior in detail.
     * <p>The default value is false.
     */
    private Boolean verbose;

    /**
     * 最大值消息体大小。由 {@link #setMaxBodySize} 更新，{@link #getMaxBodySize} 读取。
     *
     * Maximum allowed size for HTTP request bodies.
     * Limits the size of request to prevent excessively large request.
     * <p>The default value is 8MiB.
     */
    private Integer maxBodySize;

    /**
     * 最大值响应消息体大小。
     * 由 {@link #setMaxResponseBodySize} 更新，{@link #getMaxResponseBodySize} 读取。
     *
     * Maximum allowed size for HTTP response bodies.
     * Limits the size of responses to prevent excessively large response.
     * <p>The default value is 8MiB.
     */
    private Integer maxResponseBodySize;

    /**
     * 由 {@link #setMaxChunkSize} 更新，{@link #getMaxChunkSize} 读取。
     *
     * Set the maximum chunk size.
     * HTTP requests and responses can be quite large,
     * in which case it's better to process the data as a stream of chunks.
     * This sets the limit, in bytes, at which Netty will send a chunk down the pipeline.
     * <p>The default value is 8MiB.
     * <p>For HTTP/1
     */
    private Integer maxChunkSize;

    /**
     * 最大值首部大小。由 {@link #setMaxHeaderSize} 更新，{@link #getMaxHeaderSize} 读取。
     *
     * Set the maximum line length of header lines.
     * This limits how much memory Netty will use when parsing HTTP header key-value pairs.
     * You would typically set this to the same value as {@link #setMaxInitialLineLength(Integer)}.
     * <p>The default value is 8KiB.
     * <p>For HTTP/1
     */
    private Integer maxHeaderSize;

    /**
     * 由 {@link #setMaxInitialLineLength} 更新，{@link #getMaxInitialLineLength} 读取。
     *
     * Set the maximum length of the first line of the HTTP header.
     * This limits how much memory Netty will use when parsed the initial HTTP header line.
     * You would typically set this to the same value as {@link #setMaxHeaderSize(Integer)}.
     * <p>The default value is 4096.
     * <p>For HTTP/1
     */
    private Integer maxInitialLineLength;

    /**
     * 初始缓冲区大小。
     * 由 {@link #setInitialBufferSize} 更新，{@link #getInitialBufferSize} 读取。
     *
     * Set the initial size of the temporary buffer used when parsing the lines of the HTTP headers.
     * <p>The default value is 16384 octets.
     * <p>For HTTP/1
     */
    private Integer initialBufferSize;

    /**
     * 首部表大小。由 {@link #setHeaderTableSize} 更新，{@link #getHeaderTableSize} 读取。
     *
     * The header table size.
     * <p>For HTTP/1
     */
    private Integer headerTableSize;

    /**
     * 由 {@link #setEnablePush} 更新，{@link #getEnablePush} 读取。
     *
     * Whether to enable push
     * <p>The default value is false.
     * <p>For HTTP/2
     */
    private Boolean enablePush;

    /**
     * 由 {@link #setMaxConcurrentStreams} 更新，{@link #getMaxConcurrentStreams} 读取。
     *
     * Maximum concurrent streams.
     * <p>For HTTP/2
     */
    private Integer maxConcurrentStreams;

    /**
     * 由 {@link #setInitialWindowSize} 更新，{@link #getInitialWindowSize} 读取。
     *
     * Initial window size.
     * <p>For HTTP/2
     */
    private Integer initialWindowSize;

    /**
     * 由 {@link #setConnectionInitialWindowSize} 更新，{@link #getConnectionInitialWindowSize} 读取。
     *
     * Connection initial window size.
     * <p>For HTTP/2
     */
    private Integer connectionInitialWindowSize;

    /**
     * 最大值帧大小。由 {@link #setMaxFrameSize} 更新，{@link #getMaxFrameSize} 读取。
     *
     * Maximum frame size.
     * <p>For HTTP/2
     */
    private Integer maxFrameSize;

    /**
     * 最大值首部列表大小。
     * 由 {@link #setMaxHeaderListSize} 更新，{@link #getMaxHeaderListSize} 读取。
     *
     * Maximum header list size.
     * <p>For HTTP/2
     */
    private Integer maxHeaderListSize;

    /**
     * 最大值消息大小。由 {@link #setMaxMessageSize} 更新，{@link #getMaxMessageSize} 读取。
     *
     * Maximum message size.
     */
    private Integer maxMessageSize;

    /**
     * 由 {@link #setWindowUpdateRatio} 更新，{@link #getWindowUpdateRatio} 读取。
     *
     * Window update ratio for HTTP/2 flow control.
     * Determines when to send WINDOW_UPDATE frames based on the ratio of consumed bytes
     * to the initial window size. For example, 0.5 means WINDOW_UPDATE is sent when
     * 50% of the initial window has been consumed.
     * <p>Valid range: 0.0 to 1.0 (exclusive of 0, as 0 would disable window updates)
     * <p>The default value is 0.5.
     * <p>For HTTP/2
     */
    private Float windowUpdateRatio;

    /** 由 {@link #setRest} 更新，{@link #getRest} 读取。 */
    @Nested
    private RestConfig rest;

    /** 由 {@link #setHttp3} 更新，{@link #getHttp3} 读取。 */
    @Nested
    private Http3Config http3;

    /** 由 {@link #setServlet} 更新，{@link #getServlet} 读取。 */
    @Nested
    private ServletConfig servlet;

    /** 由 {@link #setWebsocket} 更新，{@link #getWebsocket} 读取。 */
    @Nested
    private WebSocketConfig websocket;

    /**
     * 返回字段 {@code verbose}。
     *
     * @return 布尔结果
     */
    public Boolean getVerbose() {
        return verbose;
    }

    /**
     * 将 {@code verbose} 保存到字段 {@code verbose}。
     */
    public void setVerbose(Boolean verbose) {
        this.verbose = verbose;
    }

    /**
     * 读取最大值消息体大小。
     *
     * @return 最大值消息体大小
     */
    public Integer getMaxBodySize() {
        return maxBodySize;
    }

    /**
     * 返回路径中使用 {@code maxBodySize == null ? DEFAULT_MAX_BODY_SIZE : maxBodySize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getMaxBodySizeOrDefault() {
        return maxBodySize == null ? DEFAULT_MAX_BODY_SIZE : maxBodySize;
    }

    /**
     * 设置最大值消息体大小。
     *
     * @param maxBodySize 最大值消息体大小
     */
    public void setMaxBodySize(Integer maxBodySize) {
        this.maxBodySize = maxBodySize;
    }

    /**
     * 读取最大值响应消息体大小。
     *
     * @return 最大值响应消息体大小
     */
    public Integer getMaxResponseBodySize() {
        return maxResponseBodySize;
    }

    @Parameter(excluded = true)
    public int getMaxResponseBodySizeOrDefault() {
        return maxResponseBodySize == null ? DEFAULT_MAX_RESPONSE_BODY_SIZE : maxResponseBodySize;
    }

    /**
     * 设置最大值响应消息体大小。
     *
     * @param maxResponseBodySize 最大值响应消息体大小
     */
    public void setMaxResponseBodySize(Integer maxResponseBodySize) {
        this.maxResponseBodySize = maxResponseBodySize;
    }

    /**
     * 返回字段 {@code maxChunkSize}。
     */
    public Integer getMaxChunkSize() {
        return maxChunkSize;
    }

    /**
     * 返回路径中使用 {@code maxChunkSize == null ? DEFAULT_MAX_CHUNK_SIZE : maxChunkSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getMaxChunkSizeOrDefault() {
        return maxChunkSize == null ? DEFAULT_MAX_CHUNK_SIZE : maxChunkSize;
    }

    /**
     * 将 {@code maxChunkSize} 保存到字段 {@code maxChunkSize}。
     */
    public void setMaxChunkSize(Integer maxChunkSize) {
        this.maxChunkSize = maxChunkSize;
    }

    /**
     * 读取最大值首部大小。
     *
     * @return 最大值首部大小
     */
    public Integer getMaxHeaderSize() {
        return maxHeaderSize;
    }

    /**
     * 返回路径中使用 {@code maxHeaderSize == null ? DEFAULT_MAX_HEADER_SIZE : maxHeaderSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getMaxHeaderSizeOrDefault() {
        return maxHeaderSize == null ? DEFAULT_MAX_HEADER_SIZE : maxHeaderSize;
    }

    /**
     * 设置最大值首部大小。
     *
     * @param maxHeaderSize 最大值首部大小
     */
    public void setMaxHeaderSize(Integer maxHeaderSize) {
        this.maxHeaderSize = maxHeaderSize;
    }

    /**
     * 返回字段 {@code maxInitialLineLength}。
     */
    public Integer getMaxInitialLineLength() {
        return maxInitialLineLength;
    }

    @Parameter(excluded = true)
    public int getMaxInitialLineLengthOrDefault() {
        return maxInitialLineLength == null ? DEFAULT_MAX_INITIAL_LINE_LENGTH : maxInitialLineLength;
    }

    /**
     * 将 {@code maxInitialLineLength} 保存到字段 {@code maxInitialLineLength}。
     */
    public void setMaxInitialLineLength(Integer maxInitialLineLength) {
        this.maxInitialLineLength = maxInitialLineLength;
    }

    /**
     * 读取初始缓冲区大小。
     *
     * @return 初始缓冲区大小
     */
    public Integer getInitialBufferSize() {
        return initialBufferSize;
    }

    /**
     * 返回路径中使用 {@code initialBufferSize == null ? DEFAULT_INITIAL_BUFFER_SIZE : initialBufferSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getInitialBufferSizeOrDefault() {
        return initialBufferSize == null ? DEFAULT_INITIAL_BUFFER_SIZE : initialBufferSize;
    }

    /**
     * 设置初始缓冲区大小。
     *
     * @param initialBufferSize 初始缓冲区大小
     */
    public void setInitialBufferSize(Integer initialBufferSize) {
        this.initialBufferSize = initialBufferSize;
    }

    /**
     * 读取首部表大小。
     *
     * @return 首部表大小
     */
    public Integer getHeaderTableSize() {
        return headerTableSize;
    }

    /**
     * 返回路径中使用 {@code headerTableSize == null ? DEFAULT_HEADER_TABLE_SIZE : headerTableSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getHeaderTableSizeOrDefault() {
        return headerTableSize == null ? DEFAULT_HEADER_TABLE_SIZE : headerTableSize;
    }

    /**
     * 设置首部表大小。
     *
     * @param headerTableSize 首部表大小
     */
    public void setHeaderTableSize(Integer headerTableSize) {
        this.headerTableSize = headerTableSize;
    }

    /**
     * 返回字段 {@code enablePush}。
     *
     * @return 布尔结果
     */
    public Boolean getEnablePush() {
        return enablePush;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code enablePush == null ? DEFAULT_ENABLE_PUSH : enablePush}。
     *
     * @return 条件是否成立
     */
    @Parameter(excluded = true)
    public boolean getEnablePushOrDefault() {
        return enablePush == null ? DEFAULT_ENABLE_PUSH : enablePush;
    }

    /**
     * 将 {@code enablePush} 保存到字段 {@code enablePush}。
     */
    public void setEnablePush(Boolean enablePush) {
        this.enablePush = enablePush;
    }

    /**
     * 返回字段 {@code maxConcurrentStreams}。
     */
    public Integer getMaxConcurrentStreams() {
        return maxConcurrentStreams;
    }

    @Parameter(excluded = true)
    public int getMaxConcurrentStreamsOrDefault() {
        return maxConcurrentStreams == null ? DEFAULT_MAX_CONCURRENT_STREAMS : maxConcurrentStreams;
    }

    /**
     * 将 {@code maxConcurrentStreams} 保存到字段 {@code maxConcurrentStreams}。
     */
    public void setMaxConcurrentStreams(Integer maxConcurrentStreams) {
        this.maxConcurrentStreams = maxConcurrentStreams;
    }

    /**
     * 返回字段 {@code initialWindowSize}。
     */
    public Integer getInitialWindowSize() {
        return initialWindowSize;
    }

    /**
     * 返回路径中使用 {@code initialWindowSize == null ? DEFAULT_INITIAL_WINDOW_SIZE : initialWindowSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getInitialWindowSizeOrDefault() {
        return initialWindowSize == null ? DEFAULT_INITIAL_WINDOW_SIZE : initialWindowSize;
    }

    /**
     * 将 {@code initialWindowSize} 保存到字段 {@code initialWindowSize}。
     */
    public void setInitialWindowSize(Integer initialWindowSize) {
        this.initialWindowSize = initialWindowSize;
    }

    /**
     * 返回字段 {@code connectionInitialWindowSize}。
     */
    public Integer getConnectionInitialWindowSize() {
        return connectionInitialWindowSize;
    }

    @Parameter(excluded = true)
    public Integer getConnectionInitialWindowSizeOrDefault() {
        return connectionInitialWindowSize == null
                ? DEFAULT_CONNECTION_INITIAL_WINDOW_SIZE_KEY
                : connectionInitialWindowSize;
    }

    /**
     * 将 {@code connectionInitialWindowSize} 保存到字段 {@code connectionInitialWindowSize}。
     */
    public void setConnectionInitialWindowSize(Integer connectionInitialWindowSize) {
        this.connectionInitialWindowSize = connectionInitialWindowSize;
    }

    /**
     * 读取最大值帧大小。
     *
     * @return 最大值帧大小
     */
    public Integer getMaxFrameSize() {
        return maxFrameSize;
    }

    /**
     * 返回路径中使用 {@code maxFrameSize == null ? DEFAULT_MAX_FRAME_SIZE : maxFrameSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getMaxFrameSizeOrDefault() {
        return maxFrameSize == null ? DEFAULT_MAX_FRAME_SIZE : maxFrameSize;
    }

    /**
     * 设置最大值帧大小。
     *
     * @param maxFrameSize 最大值帧大小
     */
    public void setMaxFrameSize(Integer maxFrameSize) {
        this.maxFrameSize = maxFrameSize;
    }

    /**
     * 读取最大值首部列表大小。
     *
     * @return 最大值首部列表大小
     */
    public Integer getMaxHeaderListSize() {
        return maxHeaderListSize;
    }

    /**
     * 返回路径中使用 {@code maxHeaderListSize == null ? DEFAULT_MAX_HEADER_LIST_SIZE : maxHeaderListSize} 作为结果。
     */
    @Parameter(excluded = true)
    public int getMaxHeaderListSizeOrDefault() {
        return maxHeaderListSize == null ? DEFAULT_MAX_HEADER_LIST_SIZE : maxHeaderListSize;
    }

    /**
     * 设置最大值首部列表大小。
     *
     * @param maxHeaderListSize 最大值首部列表大小
     */
    public void setMaxHeaderListSize(Integer maxHeaderListSize) {
        this.maxHeaderListSize = maxHeaderListSize;
    }

    /**
     * 读取最大值消息大小。
     *
     * @return 最大值消息大小
     */
    public Integer getMaxMessageSize() {
        return maxMessageSize;
    }

    /**
     * 返回路径中使用 {@code maxMessageSize == null ? DEFAULT_MAX_MESSAGE_SIZE : maxMessageSize} 作为结果。
     */
    @Parameter(excluded = true, key = H2_SETTINGS_MAX_MESSAGE_SIZE_KEY)
    public int getMaxMessageSizeOrDefault() {
        return maxMessageSize == null ? DEFAULT_MAX_MESSAGE_SIZE : maxMessageSize;
    }

    /**
     * 设置最大值消息大小。
     *
     * @param maxMessageSize 最大值消息大小
     */
    public void setMaxMessageSize(Integer maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
    }

    /**
     * 返回字段 {@code windowUpdateRatio}。
     */
    public Float getWindowUpdateRatio() {
        return windowUpdateRatio;
    }

    /**
     * 返回路径中使用 {@code windowUpdateRatio == null ? DEFAULT_WINDOW_UPDATE_RATIO : windowUpdateRatio} 作为结果。
     */
    @Parameter(excluded = true)
    public float getWindowUpdateRatioOrDefault() {
        return windowUpdateRatio == null ? DEFAULT_WINDOW_UPDATE_RATIO : windowUpdateRatio;
    }

    /**
     * 将 {@code windowUpdateRatio} 保存到字段 {@code windowUpdateRatio}。
     */
    public void setWindowUpdateRatio(Float windowUpdateRatio) {
        if (windowUpdateRatio != null && (windowUpdateRatio <= 0.0f || windowUpdateRatio > 1.0f)) {
            throw new IllegalArgumentException("windowUpdateRatio must be > 0 and <= 1, but was: " + windowUpdateRatio);
        }
        this.windowUpdateRatio = windowUpdateRatio;
    }

    /**
     * 返回字段 {@code rest}。
     */
    public RestConfig getRest() {
        return rest;
    }

    /**
     * 返回路径中使用 {@code rest} 作为结果。
     */
    @Parameter(excluded = true)
    public RestConfig getRestOrDefault() {
        if (rest == null) {
            rest = new RestConfig();
        }
        return rest;
    }

    /**
     * 将 {@code rest} 保存到字段 {@code rest}。
     */
    public void setRest(RestConfig rest) {
        this.rest = rest;
    }

    /**
     * 返回字段 {@code http3}。
     */
    public Http3Config getHttp3() {
        return http3;
    }

    /**
     * 返回路径中使用 {@code http3} 作为结果。
     */
    @Parameter(excluded = true)
    public Http3Config getHttp3OrDefault() {
        if (http3 == null) {
            http3 = new Http3Config();
        }
        return http3;
    }

    /**
     * 将 {@code http3} 保存到字段 {@code http3}。
     */
    public void setHttp3(Http3Config http3) {
        this.http3 = http3;
    }

    /**
     * 返回字段 {@code servlet}。
     */
    public ServletConfig getServlet() {
        return servlet;
    }

    /**
     * 将 {@code servlet} 保存到字段 {@code servlet}。
     */
    public void setServlet(ServletConfig servlet) {
        this.servlet = servlet;
    }

    /**
     * 返回字段 {@code websocket}。
     */
    public WebSocketConfig getWebsocket() {
        return websocket;
    }

    /**
     * 将 {@code websocket} 保存到字段 {@code websocket}。
     */
    public void setWebsocket(WebSocketConfig websocket) {
        this.websocket = websocket;
    }
}
