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
package org.apache.dubbo.remoting.buffer;

import java.util.Random;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.remoting.buffer.DynamicChannelBuffer} 的测试。
 * 可从 {@code shouldNotFailOnInitialIndexUpdate} 查看测试输入和断言。
 */
class DynamicChannelBufferTest extends AbstractChannelBufferTest {

    /** 由 {@link #newBuffer} 更新，{@link #newBuffer} 读取。 */
    private ChannelBuffer buffer;

    /**
     * 新建缓冲区。相关处理委托给 {@code buffer.writerIndex}。
     *
     * @param length 长度
     */
    @Override
    protected ChannelBuffer newBuffer(int length) {
        buffer = ChannelBuffers.dynamicBuffer(length);

        assertEquals(0, buffer.readerIndex());
        assertEquals(0, buffer.writerIndex());
        assertEquals(length, buffer.capacity());

        return buffer;
    }

    @Override
    protected ChannelBuffer[] components() {
        return new ChannelBuffer[] {buffer};
    }

    @Test
    void shouldNotFailOnInitialIndexUpdate() {
        new DynamicChannelBuffer(10).setIndex(0, 10);
    }

    @Test
    void shouldNotFailOnInitialIndexUpdate2() {
        new DynamicChannelBuffer(10).writerIndex(10);
    }

    /**
     * 本用例执行 {@code buf.readerIndex}。同时涉及 {@code buf.writerIndex}。
     */
    @Test
    void shouldNotFailOnInitialIndexUpdate3() {
        ChannelBuffer buf = new DynamicChannelBuffer(10);
        buf.writerIndex(10);
        buf.readerIndex(10);
    }

    /**
     * 核对 {@code 128} 的结果，预期为 {@code buf.capacity()}。
     */
    @Test
    void ensureWritableBytes() {
        ChannelBuffer buf = new DynamicChannelBuffer(16);
        buf.ensureWritableBytes(30);
        Assertions.assertEquals(buf.capacity(), 32);

        Random random = new Random();
        byte[] bytes = new byte[126];
        random.nextBytes(bytes);
        buf.writeBytes(bytes);
        Assertions.assertEquals(buf.capacity(), 128);
    }
}
