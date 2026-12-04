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
package org.apache.dubbo.remoting.http12.h2;

import org.apache.dubbo.remoting.http12.HttpHeaders;

import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;

/**
 * HTTP 消息与传输中的 {@code Http2MetadataFrame}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2Header} 的约定。
 */
public final class Http2MetadataFrame implements Http2Header {

    /** 流标识。保存 {@link #id} 返回的值。 */
    private final long streamId;

    /** 首部集合。保存 {@link #headers} 返回的值。 */
    private final HttpHeaders headers;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 沿用本类的构造流程，以 {@code -1L, headers, false} 作为委托参数。
     *
     * @param headers 首部集合
     */
    public Http2MetadataFrame(HttpHeaders headers) {
        this(-1L, headers, false);
    }

    /**
     * 沿用本类的构造流程，以 {@code -1L, headers, endStream} 作为委托参数。
     *
     * @param headers 首部集合
     */
    public Http2MetadataFrame(HttpHeaders headers, boolean endStream) {
        this(-1L, headers, endStream);
    }

    /**
     * 构造时保存流标识、首部集合、{@code endStream}。
     *
     * @param streamId 流标识
     * @param headers 首部集合
     */
    public Http2MetadataFrame(long streamId, HttpHeaders headers, boolean endStream) {
        this.streamId = streamId;
        this.headers = headers;
        this.endStream = endStream;
    }

    /**
     * 读取首部集合。
     *
     * @see org.apache.dubbo.remoting.http12.HttpMetadata#headers
     */
    @Override
    public HttpHeaders headers() {
        return headers;
    }

    /**
     * 结果取自 {@code headers.getFirst(PseudoHeaderName.METHOD.value())}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#method
     */
    @Override
    public String method() {
        return headers.getFirst(PseudoHeaderName.METHOD.value());
    }

    /**
     * 结果取自 {@code headers.getFirst(PseudoHeaderName.PATH.value())}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#path
     */
    @Override
    public String path() {
        return headers.getFirst(PseudoHeaderName.PATH.value());
    }

    /**
     * 读取流标识。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2StreamFrame#id
     */
    @Override
    public long id() {
        return streamId;
    }

    /**
     * 返回字段 {@code endStream}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2StreamFrame#isEndStream
     */
    @Override
    public boolean isEndStream() {
        return endStream;
    }

    /**
     * 转换为字符串。内部调用 {@link #method}。
     */
    @Override
    public String toString() {
        return "Http2MetadataFrame{method='" + method() + '\'' + ", path='" + path() + '\'' + ", contentType='"
                + contentType() + "', streamId=" + streamId + ", endStream="
                + endStream + '}';
    }
}
