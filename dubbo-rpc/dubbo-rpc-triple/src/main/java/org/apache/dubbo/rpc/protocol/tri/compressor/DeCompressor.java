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

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * Triple 协议调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface DeCompressor extends MessageEncoding {

    DeCompressor NONE = Identity.IDENTITY;

    /**
     * 读取压缩器。{@code null == compressorStr} 成立时返回 {@code null}。
     *
     * @return the decompressor for the given grpc-encoding, or {@code null} if it is not supported
     * @param frameworkModel 框架作用域模型
     */
    static DeCompressor getCompressor(FrameworkModel frameworkModel, String compressorStr) {
        if (null == compressorStr) {
            return null;
        }
        if (compressorStr.equals(Identity.MESSAGE_ENCODING)) {
            return NONE;
        }
        ExtensionLoader<DeCompressor> loader = frameworkModel.getExtensionLoader(DeCompressor.class);
        if (compressorStr.isEmpty() || !loader.hasExtension(compressorStr)) {
            return null;
        }
        return loader.getExtension(compressorStr);
    }

    /**
     * 实现 {@code decompress} 时以{@code payloadByteArr}为输入，返回 {@code byte[]} 类型的结果。
     *
     * decompress payload
     *
     * @param payloadByteArr payload byte array
     * @return decompressed payload byte array
     */
    byte[] decompress(byte[] payloadByteArr);
}
