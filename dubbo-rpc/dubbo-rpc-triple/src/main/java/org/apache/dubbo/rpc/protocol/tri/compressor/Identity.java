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
package org.apache.dubbo.rpc.protocol.tri.compressor;

import java.io.OutputStream;

/**
 * Triple 协议调用中的 {@code Identity}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.compressor.Compressor} 的约定。
 *
 * Default compressor
 * <p>
 * Do not use the spi
 */
public class Identity implements Compressor, DeCompressor {

    /** 字符串常量，取值为 {@code "identity"}。 */
    public static final String MESSAGE_ENCODING = "identity";

    public static final Identity IDENTITY = new Identity();

    /**
     * 读取消息编码方式。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.MessageEncoding#getMessageEncoding
     */
    @Override
    public String getMessageEncoding() {
        return MESSAGE_ENCODING;
    }

    /**
     * 返回路径中使用 {@code payloadByteArr} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#compress
     */
    @Override
    public byte[] compress(byte[] payloadByteArr) {
        return payloadByteArr;
    }

    /**
     * 返回路径中使用 {@code outputStream} 作为结果。
     *
     * @param outputStream 输出流
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#decorate
     */
    @Override
    public OutputStream decorate(OutputStream outputStream) {
        return outputStream;
    }

    /**
     * 返回路径中使用 {@code payloadByteArr} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor#decompress
     */
    @Override
    public byte[] decompress(byte[] payloadByteArr) {
        return payloadByteArr;
    }
}
