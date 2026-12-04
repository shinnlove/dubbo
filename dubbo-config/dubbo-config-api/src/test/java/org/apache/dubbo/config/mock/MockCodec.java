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
package org.apache.dubbo.config.mock;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Codec;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * 测试使用的 {@code MockCodec}，以 {@link org.apache.dubbo.remoting.Codec} 作为协作契约。
 */
public class MockCodec implements Codec {
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param channel 通道
     * @param output 输出
     * @param message 消息
     */
    @Override
    public void encode(Channel channel, OutputStream output, Object message) throws IOException {}

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param channel 通道
     * @param input 输入
     */
    @Override
    public Object decode(Channel channel, InputStream input) throws IOException {
        return null;
    }
}
