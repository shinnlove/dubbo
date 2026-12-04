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

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.Constants;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.OutputStream;

/**
 * Triple 协议调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * compress payload for grpc request， and decompress response payload Configure it in files,
 * pictures or other configurations that exist in the system properties Configure {@link
 * Constants#COMPRESSOR_KEY} in dubbo.properties、dubbo.yml or other configuration that exist in the
 * system property
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface Compressor extends MessageEncoding {

    Compressor NONE = Identity.IDENTITY;

    /**
     * 读取压缩器。{@code null == compressorStr} 成立时返回 {@code null}。
     *
     * @param frameworkModel 框架作用域模型
     * @return 压缩器
     */
    static Compressor getCompressor(FrameworkModel frameworkModel, String compressorStr) {
        if (null == compressorStr) {
            return null;
        }
        if (compressorStr.equals(Identity.MESSAGE_ENCODING)) {
            return NONE;
        }
        return frameworkModel.getExtensionLoader(Compressor.class).getExtension(compressorStr);
    }

    /**
     * 实现 {@code compress} 时以{@code payloadByteArr}为输入，返回 {@code byte[]} 类型的结果。
     *
     * compress payload
     *
     * @param payloadByteArr payload byte array
     * @return compressed payload byte array
     */
    byte[] compress(byte[] payloadByteArr);

    /**
     * 实现 {@code decorate} 时以输出流为输入，返回 {@code OutputStream} 类型的结果。
     *
     * @param outputStream 输出流
     */
    OutputStream decorate(OutputStream outputStream);
}
