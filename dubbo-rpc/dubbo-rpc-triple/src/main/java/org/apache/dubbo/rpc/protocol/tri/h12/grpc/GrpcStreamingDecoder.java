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
package org.apache.dubbo.rpc.protocol.tri.h12.grpc;

import org.apache.dubbo.remoting.http12.message.LengthFieldStreamingDecoder;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor;

import java.io.IOException;
import java.io.InputStream;

/**
 * Triple 协议调用中的解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.LengthFieldStreamingDecoder} 的约定。
 */
public class GrpcStreamingDecoder extends LengthFieldStreamingDecoder {

    private static final int COMPRESSED_FLAG_MASK = 1;
    private static final int RESERVED_MASK = 0xFE;

    /** 由 {@link #processOffset} 更新的状态。 */
    private boolean compressedFlag;

    /** 由 {@link #setDeCompressor} 更新的状态。 */
    private DeCompressor deCompressor = DeCompressor.NONE;

    /**
     * 将 {@code 1, 4} 传给父类构造器。
     */
    public GrpcStreamingDecoder() {
        super(1, 4);
    }

    /**
     * 将 {@code deCompressor} 保存到字段 {@code deCompressor}。
     */
    public void setDeCompressor(DeCompressor deCompressor) {
        this.deCompressor = deCompressor;
    }

    /**
     * 处理偏移量。{@code (type & RESERVED_MASK) != 0} 成立时抛出 {@code RpcException}。
     *
     * @param inputStream 输入流
     * @param lengthFieldOffset 长度字段偏移量
     * @see org.apache.dubbo.remoting.http12.message.LengthFieldStreamingDecoder#processOffset
     */
    @Override
    protected void processOffset(InputStream inputStream, int lengthFieldOffset) throws IOException {
        int type = inputStream.read();
        if ((type & RESERVED_MASK) != 0) {
            throw new RpcException("gRPC frame header malformed: reserved bits not zero");
        }
        compressedFlag = (type & COMPRESSED_FLAG_MASK) != 0;
    }

    /**
     * 读取消息流。相关处理委托给 {@code deCompressor.decompress}。
     *
     * @param inputStream 输入流
     * @param length 长度
     * @see org.apache.dubbo.remoting.http12.message.LengthFieldStreamingDecoder#readMessageStream
     */
    @Override
    protected MessageStream readMessageStream(InputStream inputStream, int length) throws IOException {
        if (compressedFlag) {
            // For compressed messages, we need to read bytes first, then decompress
            byte[] rawMessage = readRawMessage(inputStream, length);
            byte[] decompressed = deCompressor.decompress(rawMessage);
            return new MessageStream(new java.io.ByteArrayInputStream(decompressed), decompressed.length);
        }
        return super.readMessageStream(inputStream, length);
    }
}
