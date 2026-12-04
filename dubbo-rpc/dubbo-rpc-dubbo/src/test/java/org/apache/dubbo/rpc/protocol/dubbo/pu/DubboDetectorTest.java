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
package org.apache.dubbo.rpc.protocol.dubbo.pu;

import org.apache.dubbo.remoting.buffer.ChannelBuffer;
import org.apache.dubbo.remoting.buffer.ChannelBuffers;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.rpc.protocol.dubbo.pu.DubboDetector} 的测试。
 * 可从 {@code testDetect_Recognized} 查看测试输入和断言。
 */
class DubboDetectorTest {
    /**
     * 核对 {@code detector.detect(in)} 的结果，预期为 {@code DubboDetector.Result.recognized()}。
     */
    @Test
    void testDetect_Recognized() {
        DubboDetector detector = new DubboDetector();
        ChannelBuffer in = ChannelBuffers.wrappedBuffer(new byte[] {(byte) 0xda, (byte) 0xbb});
        assertEquals(DubboDetector.Result.recognized(), detector.detect(in));
    }

    /**
     * 核对 {@code detector.detect(in)} 的结果，预期为 {@code DubboDetector.Result.unrecognized()}。
     */
    @Test
    void testDetect_Unrecognized() {
        DubboDetector detector = new DubboDetector();
        ChannelBuffer in = ChannelBuffers.wrappedBuffer(new byte[] {(byte) 0x00, (byte) 0x00});
        assertEquals(DubboDetector.Result.unrecognized(), detector.detect(in));
    }

    /**
     * 核对 {@code detector.detect(in)} 的结果，预期为 {@code DubboDetector.Result.needMoreData()}。
     */
    @Test
    void testDetect_NeedMoreData() {
        DubboDetector detector = new DubboDetector();
        ChannelBuffer in = ChannelBuffers.wrappedBuffer(new byte[] {(byte) 0xda});
        assertEquals(DubboDetector.Result.needMoreData(), detector.detect(in));
    }
}
