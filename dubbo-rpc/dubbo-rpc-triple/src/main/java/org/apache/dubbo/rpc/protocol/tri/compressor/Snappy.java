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

import org.apache.dubbo.rpc.RpcException;

import java.io.IOException;
import java.io.OutputStream;

/**
 * 在 Dubbo SPI 配置中以 {@code snappy} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor}。
 * 所在模块负责Triple 协议调用。
 *
 * snappy compressor, Provide high-speed compression speed and reasonable compression ratio
 *
 * @link https://github.com/google/snappy
 */
public class Snappy implements Compressor, DeCompressor {

    /** 字符串常量，取值为 {@code "snappy"}。 */
    public static final String SNAPPY = "snappy";

    /**
     * 返回字段 {@code SNAPPY}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.MessageEncoding#getMessageEncoding
     */
    @Override
    public String getMessageEncoding() {
        return SNAPPY;
    }

    /**
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code org.xerial.snappy.Snappy.compress}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#compress
     */
    @Override
    public byte[] compress(byte[] payloadByteArr) throws RpcException {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }
        try {
            return org.xerial.snappy.Snappy.compress(payloadByteArr);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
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
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code org.xerial.snappy.Snappy.uncompress}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor#decompress
     */
    @Override
    public byte[] decompress(byte[] payloadByteArr) {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }

        try {
            return org.xerial.snappy.Snappy.uncompress(payloadByteArr);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
