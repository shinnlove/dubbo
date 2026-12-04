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

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.rpc.Constants;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;

import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream;
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorOutputStream;
import org.apache.commons.io.output.ByteArrayOutputStream;

/**
 * 在 Dubbo SPI 配置中以 {@code bzip2} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor}。
 * 所在模块负责Triple 协议调用。
 *
 * bzip2 compressor, faster compression efficiency
 *
 * @link https://commons.apache.org/proper/commons-compress/
 */
public class Bzip2 implements Compressor, DeCompressor {

    /** 字符串常量，取值为 {@code "bzip2"}。 */
    public static final String BZIP2 = "bzip2";

    /** 最大值消息大小。 */
    private final int maxMessageSize;

    /**
     * 返回字段 {@code BZIP2}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.MessageEncoding#getMessageEncoding
     */
    @Override
    public String getMessageEncoding() {
        return BZIP2;
    }

    /**
     * 初始化 {@code Bzip2}。相关处理委托给 {@code ConfigurationUtils.getEnvConfiguration}。
     */
    public Bzip2() {
        Configuration conf = ConfigurationUtils.getEnvConfiguration(ApplicationModel.defaultModel());
        this.maxMessageSize = conf.getInteger(Constants.H2_SETTINGS_MAX_MESSAGE_SIZE, 50 * 1024 * 1024);
    }

    /**
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code cos.write}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#compress
     */
    @Override
    public byte[] compress(byte[] payloadByteArr) throws RpcException {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        BZip2CompressorOutputStream cos;
        try {
            cos = new BZip2CompressorOutputStream(out);
            cos.write(payloadByteArr);
            cos.close();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }

        return out.toByteArray();
    }

    /**
     * 返回路径中使用 {@code new BZip2CompressorOutputStream(outputStream)} 作为结果。
     *
     * @param outputStream 输出流
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#decorate
     */
    @Override
    public OutputStream decorate(OutputStream outputStream) {
        try {
            return new BZip2CompressorOutputStream(outputStream);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code out.write}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor#decompress
     */
    @Override
    public byte[] decompress(byte[] payloadByteArr) {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = new ByteArrayInputStream(payloadByteArr);
        try {
            int totalBytesRead = 0;
            BZip2CompressorInputStream unZip = new BZip2CompressorInputStream(in);
            byte[] buffer = new byte[2048];
            int n;
            while ((n = unZip.read(buffer)) >= 0) {
                totalBytesRead += n;
                if (totalBytesRead > maxMessageSize) {
                    throw new RpcException("Decompressed message size " + totalBytesRead
                            + " exceeds the maximum configured message size " + maxMessageSize);
                }
                out.write(buffer, 0, n);
            }
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        return out.toByteArray();
    }
}
