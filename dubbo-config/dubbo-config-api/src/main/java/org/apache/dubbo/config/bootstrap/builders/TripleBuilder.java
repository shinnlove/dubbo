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

import org.apache.dubbo.config.nested.TripleConfig;

/**
 * Dubbo 启动配置中的构建器。处理入口为 {@code build}。
 *
 * This is a builder for build {@link TripleConfig}.
 *
 * @since 3.3
 */
public class TripleBuilder {

    /**
     * 最大值消息体大小。由 {@link #maxBodySize} 更新的状态。
     *
     * Maximum allowed size for HTTP1 request bodies.
     * Limits the size of request to prevent excessively large request.
     * <p>The default value is 8MiB.
     */
    private Integer maxBodySize;

    /**
     * 最大值响应消息体大小。由 {@link #maxResponseBodySize} 更新的状态。
     *
     * Maximum allowed size for HTTP1 response bodies.
     * Limits the size of responses to prevent excessively large response.
     * <p>The default value is 8MiB.
     */
    private Integer maxResponseBodySize;

    /**
     * 由 {@link #maxChunkSize} 更新的状态。
     *
     * Set the maximum chunk size.
     * HTTP requests and responses can be quite large, in which case it's better to process the data as a stream of
     * chunks.
     * This sets the limit, in bytes, at which Netty will send a chunk down the pipeline.
     * <p>The default value is 8KiB.
     */
    private Integer maxChunkSize;

    /**
     * 最大值首部大小。由 {@link #maxHeaderSize} 更新的状态。
     *
     * Set the maximum line length of header lines.
     * This limits how much memory Netty will use when parsing HTTP header key-value pairs.
     * You would typically set this to the same value as {@link #maxInitialLineLength(Integer)}.
     * <p>The default value is 8KiB.
     */
    private Integer maxHeaderSize;

    /**
     * 由 {@link #maxInitialLineLength} 更新的状态。
     *
     * Set the maximum length of the first line of the HTTP header.
     * This limits how much memory Netty will use when parsed the initial HTTP header line.
     * You would typically set this to the same value as {@link #maxHeaderSize(Integer)}.
     * <p>The default value is 4096.
     */
    private Integer maxInitialLineLength;

    /**
     * 初始缓冲区大小。由 {@link #initialBufferSize} 更新的状态。
     *
     * Set the initial size of the temporary buffer used when parsing the lines of the HTTP headers.
     * <p>The default value is 128 octets.
     */
    private Integer initialBufferSize;

    /**
     * 首部表大小。由 {@link #headerTableSize} 更新的状态。
     *
     * The header table size.
     */
    private Integer headerTableSize;

    /**
     * 由 {@link #enablePush} 更新的状态。
     *
     * Whether to enable push, default is false.
     */
    private Boolean enablePush;

    /**
     * 由 {@link #maxConcurrentStreams} 更新的状态。
     *
     * Maximum concurrent streams.
     */
    private Integer maxConcurrentStreams;

    /**
     * 由 {@link #initialWindowSize} 更新的状态。
     *
     * Initial window size.
     */
    private Integer initialWindowSize;

    /**
     * 由 {@link #connectionInitialWindowSize} 更新的状态。
     *
     * Connection initial window size.
     */
    private Integer connectionInitialWindowSize;

    /**
     * 最大值帧大小。由 {@link #maxFrameSize} 更新的状态。
     *
     * Maximum frame size.
     */
    private Integer maxFrameSize;

    /**
     * 最大值首部列表大小。由 {@link #maxHeaderListSize} 更新的状态。
     *
     * Maximum header list size.
     */
    private Integer maxHeaderListSize;

    /**
     * 新建并返回 {@code TripleBuilder}。
     */
    public static TripleBuilder newBuilder() {
        return new TripleBuilder();
    }

    /**
     * 设置最大值消息体大小。
     *
     * @param maxBodySize 最大值消息体大小
     */
    public TripleBuilder maxBodySize(Integer maxBodySize) {
        this.maxBodySize = maxBodySize;
        return getThis();
    }

    /**
     * 设置最大值响应消息体大小。
     *
     * @param maxResponseBodySize 最大值响应消息体大小
     */
    public TripleBuilder maxResponseBodySize(Integer maxResponseBodySize) {
        this.maxResponseBodySize = maxResponseBodySize;
        return getThis();
    }

    /**
     * 将 {@code maxChunkSize} 保存到字段 {@code maxChunkSize}。
     */
    public TripleBuilder maxChunkSize(Integer maxChunkSize) {
        this.maxChunkSize = maxChunkSize;
        return getThis();
    }

    /**
     * 设置最大值首部大小。
     *
     * @param maxHeaderSize 最大值首部大小
     */
    public TripleBuilder maxHeaderSize(Integer maxHeaderSize) {
        this.maxHeaderSize = maxHeaderSize;
        return getThis();
    }

    /**
     * 将 {@code maxInitialLineLength} 保存到字段 {@code maxInitialLineLength}。
     */
    public TripleBuilder maxInitialLineLength(Integer maxInitialLineLength) {
        this.maxInitialLineLength = maxInitialLineLength;
        return getThis();
    }

    /**
     * 设置初始缓冲区大小。
     *
     * @param initialBufferSize 初始缓冲区大小
     */
    public TripleBuilder initialBufferSize(Integer initialBufferSize) {
        this.initialBufferSize = initialBufferSize;
        return getThis();
    }

    /**
     * 设置首部表大小。
     *
     * @param headerTableSize 首部表大小
     */
    public TripleBuilder headerTableSize(Integer headerTableSize) {
        this.headerTableSize = headerTableSize;
        return getThis();
    }

    /**
     * 将 {@code enablePush} 保存到字段 {@code enablePush}。
     */
    public TripleBuilder enablePush(Boolean enablePush) {
        this.enablePush = enablePush;
        return getThis();
    }

    /**
     * 将 {@code maxConcurrentStreams} 保存到字段 {@code maxConcurrentStreams}。
     */
    public TripleBuilder maxConcurrentStreams(Integer maxConcurrentStreams) {
        this.maxConcurrentStreams = maxConcurrentStreams;
        return getThis();
    }

    /**
     * 将 {@code initialWindowSize} 保存到字段 {@code initialWindowSize}。
     */
    public TripleBuilder initialWindowSize(Integer initialWindowSize) {
        this.initialWindowSize = initialWindowSize;
        return getThis();
    }

    /**
     * 将 {@code connectionInitialWindowSize} 保存到字段 {@code connectionInitialWindowSize}。
     */
    public TripleBuilder connectionInitialWindowSize(Integer connectionInitialWindowSize) {
        this.connectionInitialWindowSize = connectionInitialWindowSize;
        return getThis();
    }

    /**
     * 设置最大值帧大小。
     *
     * @param maxFrameSize 最大值帧大小
     */
    public TripleBuilder maxFrameSize(Integer maxFrameSize) {
        this.maxFrameSize = maxFrameSize;
        return getThis();
    }

    /**
     * 设置最大值首部列表大小。
     *
     * @param maxHeaderListSize 最大值首部列表大小
     */
    public TripleBuilder maxHeaderListSize(Integer maxHeaderListSize) {
        this.maxHeaderListSize = maxHeaderListSize;
        return getThis();
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    protected TripleBuilder getThis() {
        return this;
    }

    /**
     * 相关处理委托给 {@code triple.setMaxBodySize}。
     */
    public TripleConfig build() {
        TripleConfig triple = new TripleConfig();

        if (maxBodySize != null) {
            triple.setMaxBodySize(maxBodySize);
        }
        if (maxResponseBodySize != null) {
            triple.setMaxResponseBodySize(maxResponseBodySize);
        }
        if (maxChunkSize != null) {
            triple.setMaxChunkSize(maxChunkSize);
        }
        if (maxHeaderSize != null) {
            triple.setMaxHeaderSize(maxHeaderSize);
        }
        if (maxInitialLineLength != null) {
            triple.setMaxInitialLineLength(maxInitialLineLength);
        }
        if (initialBufferSize != null) {
            triple.setInitialBufferSize(initialBufferSize);
        }
        if (headerTableSize != null) {
            triple.setHeaderTableSize(headerTableSize);
        }
        if (enablePush != null) {
            triple.setEnablePush(enablePush);
        }
        if (maxConcurrentStreams != null) {
            triple.setMaxConcurrentStreams(maxConcurrentStreams);
        }
        if (initialWindowSize != null) {
            triple.setInitialWindowSize(initialWindowSize);
        }
        if (connectionInitialWindowSize != null) {
            triple.setConnectionInitialWindowSize(connectionInitialWindowSize);
        }
        if (maxFrameSize != null) {
            triple.setMaxFrameSize(maxFrameSize);
        }
        if (maxHeaderListSize != null) {
            triple.setMaxHeaderListSize(maxHeaderListSize);
        }
        return triple;
    }
}
