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
package org.apache.dubbo.remoting.api.pu;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.buffer.ChannelBuffer;

import java.io.IOException;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.remoting.Codec2}。
 * 所在模块负责远程通信。
 */
public class DefaultCodec implements Codec2 {
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param buffer 缓冲区
     * @param message 消息
     * @see org.apache.dubbo.remoting.Codec2#encode
     */
    @Override
    public void encode(Channel channel, ChannelBuffer buffer, Object message) throws IOException {}

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param channel 通道
     * @param buffer 缓冲区
     * @see org.apache.dubbo.remoting.Codec2#decode
     */
    @Override
    public Object decode(Channel channel, ChannelBuffer buffer) throws IOException {
        return null;
    }
}
