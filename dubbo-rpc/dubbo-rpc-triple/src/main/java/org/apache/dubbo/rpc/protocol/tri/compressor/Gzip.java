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
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * 在 Dubbo SPI 配置中以 {@code gzip} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor}。
 * 所在模块负责Triple 协议调用。
 *
 * gzip compressor
 */
public class Gzip implements Compressor, DeCompressor {

    /** 字符串常量，取值为 {@code "gzip"}。 */
    public static final String GZIP = "gzip";

    /** 最大值消息大小。 */
    private final int maxMessageSize;

    /**
     * 初始化 {@code Gzip}。相关处理委托给 {@code ConfigurationUtils.getEnvConfiguration}。
     */
    public Gzip() {
        Configuration conf = ConfigurationUtils.getEnvConfiguration(ApplicationModel.defaultModel());
        this.maxMessageSize = conf.getInteger(Constants.H2_SETTINGS_MAX_MESSAGE_SIZE, 50 * 1024 * 1024);
    }

    /**
     * 返回字段 {@code GZIP}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.MessageEncoding#getMessageEncoding
     */
    @Override
    public String getMessageEncoding() {
        return GZIP;
    }

    /**
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code gzipOutputStream.write}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#compress
     */
    @Override
    public byte[] compress(byte[] payloadByteArr) throws RpcException {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }

        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOutputStream = new GZIPOutputStream(byteOutStream)) {
            gzipOutputStream.write(payloadByteArr);
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }

        return byteOutStream.toByteArray();
    }

    /**
     * 返回路径中使用 {@code new GZIPOutputStream(outputStream)} 作为结果。
     *
     * @param outputStream 输出流
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.Compressor#decorate
     */
    @Override
    public OutputStream decorate(OutputStream outputStream) {
        try {
            return new GZIPOutputStream(outputStream);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * {@code null == payloadByteArr || 0 == payloadByteArr.length} 成立时返回 {@code new byte[0]}。
     * 相关处理委托给 {@code byteOutStream.write}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor#decompress
     */
    @Override
    public byte[] decompress(byte[] payloadByteArr) throws RpcException {
        if (null == payloadByteArr || 0 == payloadByteArr.length) {
            return new byte[0];
        }

        ByteArrayInputStream byteInStream = new ByteArrayInputStream(payloadByteArr);
        ByteArrayOutputStream byteOutStream = new ByteArrayOutputStream();

        try (GZIPInputStream gzipInputStream = new GZIPInputStream(byteInStream)) {
            int readByteNum;
            int totalBytesRead = 0;
            byte[] bufferArr = new byte[256];
            while ((readByteNum = gzipInputStream.read(bufferArr)) >= 0) {
                totalBytesRead += readByteNum;
                if (totalBytesRead > maxMessageSize) {
                    throw new RpcException("Decompressed message size " + totalBytesRead
                            + " exceeds the maximum configured message size " + maxMessageSize);
                }
                byteOutStream.write(bufferArr, 0, readByteNum);
            }
        } catch (Exception exception) {
            throw new IllegalStateException(exception);
        }

        return byteOutStream.toByteArray();
    }
}
