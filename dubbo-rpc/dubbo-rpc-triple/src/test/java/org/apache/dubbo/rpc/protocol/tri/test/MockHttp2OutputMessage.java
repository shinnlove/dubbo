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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * 测试使用的 {@code MockHttp2OutputMessage}，以 {@link org.apache.dubbo.remoting.http12.h2.Http2OutputMessage} 作为协作契约。
 */
public class MockHttp2OutputMessage implements Http2OutputMessage {

    /** 保存 {@link #getBody} 返回的值。 */
    private final OutputStream outputStream;

    /** 保存 {@link #isEndStream} 返回的值。 */
    private final boolean endStream;

    /**
     * 构造时保存{@code endStream}。
     */
    public MockHttp2OutputMessage(boolean endStream) {
        outputStream = new ByteArrayOutputStream();
        this.endStream = endStream;
    }

    /**
     * 读取输出流。
     *
     * @return 消息体
     */
    @Override
    public OutputStream getBody() {
        return outputStream;
    }

    /**
     * 返回字段 {@code endStream}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isEndStream() {
        return endStream;
    }

    /**
     * {@code outputStream instanceof ByteArrayOutputStream} 成立时返回 {@code ((ByteArrayOutputStream) outputStream).size()}。
     */
    @Override
    public int messageSize() {
        if (outputStream instanceof ByteArrayOutputStream) {
            return ((ByteArrayOutputStream) outputStream).size();
        }
        return 0;
    }
}
