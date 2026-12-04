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

import java.io.IOException;
import java.io.OutputStream;

import io.netty.buffer.ByteBufOutputStream;

/**
 * HTTP 消息与传输中的 {@code Http2OutputMessageFrame}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2OutputMessage} 的约定。
 */
public final class Http2OutputMessageFrame implements Http2OutputMessage {

    /** 消息体。保存 {@link #getBody} 返回的值。 */
    private final OutputStream body;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 构造时保存消息体、{@code endStream}。
     *
     * @param body 消息体
     */
    public Http2OutputMessageFrame(OutputStream body, boolean endStream) {
        this.body = body;
        this.endStream = endStream;
    }

    /**
     * 读取消息体。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#getBody
     */
    @Override
    public OutputStream getBody() {
        return body;
    }

    /**
     * 执行期间关闭 {@code body}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#close
     */
    @Override
    public void close() throws IOException {
        if (body instanceof ByteBufOutputStream) {
            ((ByteBufOutputStream) body).buffer().release();
        }
        body.close();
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
     * {@code body instanceof ByteBufOutputStream} 成立时返回 {@code ((ByteBufOutputStream) body).buffer().readableBytes()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#messageSize
     */
    @Override
    public int messageSize() {
        if (body instanceof ByteBufOutputStream) {
            return ((ByteBufOutputStream) body).buffer().readableBytes();
        }
        return 0;
    }
}
