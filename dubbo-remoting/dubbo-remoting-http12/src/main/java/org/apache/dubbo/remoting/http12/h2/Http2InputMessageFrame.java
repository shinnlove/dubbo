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

import org.apache.dubbo.common.utils.ClassUtils;

import java.io.InputStream;

/**
 * HTTP 消息与传输中的 {@code Http2InputMessageFrame}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2InputMessage} 的约定。
 */
public final class Http2InputMessageFrame implements Http2InputMessage {

    /** 流标识。保存 {@link #id} 返回的值。 */
    private final long streamId;

    /** 消息体。保存 {@link #getBody} 返回的值。 */
    private final InputStream body;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 沿用本类的构造流程，以 {@code -1L, body, endStream} 作为委托参数。
     *
     * @param body 消息体
     */
    public Http2InputMessageFrame(InputStream body, boolean endStream) {
        this(-1L, body, endStream);
    }

    /**
     * 构造时保存流标识、消息体、{@code endStream}。
     *
     * @param streamId 流标识
     * @param body 消息体
     */
    public Http2InputMessageFrame(long streamId, InputStream body, boolean endStream) {
        this.streamId = streamId;
        this.body = body;
        this.endStream = endStream;
    }

    /**
     * 读取消息体。
     *
     * @see org.apache.dubbo.remoting.http12.HttpInputMessage#getBody
     */
    @Override
    public InputStream getBody() {
        return body;
    }

    /**
     * 该实现固定返回 {@code "DATA"}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2StreamFrame#name
     */
    @Override
    public String name() {
        return "DATA";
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
     * 转换为字符串。相关处理委托给 {@code ClassUtils.toShortString}。
     */
    @Override
    public String toString() {
        return "Http2InputMessageFrame{body=" + ClassUtils.toShortString(body) + ", body=" + streamId + ", endStream="
                + endStream + '}';
    }
}
