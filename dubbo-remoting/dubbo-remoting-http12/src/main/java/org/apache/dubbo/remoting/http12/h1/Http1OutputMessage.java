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
package org.apache.dubbo.remoting.http12.h1;

import org.apache.dubbo.remoting.http12.HttpOutputMessage;

import java.io.IOException;
import java.io.OutputStream;

import io.netty.buffer.ByteBufOutputStream;

/**
 * HTTP 消息与传输中的 {@code Http1OutputMessage}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpOutputMessage} 的约定。
 */
public final class Http1OutputMessage implements HttpOutputMessage {

    /** 输出流。保存 {@link #getBody} 返回的值。 */
    private final OutputStream outputStream;

    /**
     * 构造时保存输出流。
     *
     * @param outputStream 输出流
     */
    public Http1OutputMessage(OutputStream outputStream) {
        this.outputStream = outputStream;
    }

    /**
     * 读取输出流。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#getBody
     */
    @Override
    public OutputStream getBody() {
        return outputStream;
    }

    /**
     * 执行期间关闭 {@code outputStream}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#close
     */
    @Override
    public void close() throws IOException {
        if (outputStream instanceof ByteBufOutputStream) {
            ((ByteBufOutputStream) outputStream).buffer().release();
        }
        outputStream.close();
    }

    /**
     * {@code outputStream instanceof ByteBufOutputStream} 成立时返回 {@code ((ByteBufOutputStream) outputStream).buffer().readableBytes()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpOutputMessage#messageSize
     */
    @Override
    public int messageSize() {
        if (outputStream instanceof ByteBufOutputStream) {
            return ((ByteBufOutputStream) outputStream).buffer().readableBytes();
        }
        return 0;
    }
}
