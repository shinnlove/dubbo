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
package org.apache.dubbo.remoting.http12.message;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.protobuf.StringValue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@link org.apache.dubbo.remoting.http12.message.LengthFieldStreamingDecoder} 的测试。
 * 可从 {@code closesInputReceivedAfterStreamClosed} 查看测试输入和断言。
 */
class LengthFieldStreamingDecoderTest {

    /**
     * 验证 {@code inputStream.closed} 为真。
     */
    @Test
    void closesInputReceivedAfterStreamClosed() {
        LengthFieldStreamingDecoder decoder = new LengthFieldStreamingDecoder();
        decoder.onStreamClosed();
        CloseTrackingInputStream inputStream = new CloseTrackingInputStream(new byte[] {0});

        decoder.decode(inputStream);

        assertTrue(inputStream.closed);
    }

    /**
     * 验证 {@code inputStream.closed} 为真。
     */
    @Test
    void closesInputReceivedWhileDecoderClosing() {
        LengthFieldStreamingDecoder decoder = new LengthFieldStreamingDecoder();
        decoder.decode(new ByteArrayInputStream(new byte[] {0}));
        decoder.close();
        CloseTrackingInputStream inputStream = new CloseTrackingInputStream(new byte[] {0});

        decoder.decode(inputStream);

        assertTrue(inputStream.closed);
    }

    /**
     * 核对 {@code listener.bytesRead} 的结果，预期为 {@code Arrays.asList(5)}。
     */
    @Test
    void deliversEmptyProtobufPayload() {
        LengthFieldStreamingDecoder decoder = new LengthFieldStreamingDecoder(1, 4);
        ProtobufFragmentListener listener = new ProtobufFragmentListener();
        decoder.setFragmentListener(listener);
        decoder.request(1);

        decoder.decode(new ByteArrayInputStream(new byte[] {0, 0, 0, 0, 0}));

        assertEquals(Arrays.asList(""), listener.values);
        assertEquals(Arrays.asList(0), listener.lengths);
        assertEquals(Arrays.asList(5), listener.bytesRead);
    }

    /**
     * 核对 {@code listener.values.size()} 的结果，预期为 {@code 3}。
     */
    @Test
    void emptyPayloadsConsumeOneRequestWithoutReadingAdjacentFrames() {
        LengthFieldStreamingDecoder decoder = new LengthFieldStreamingDecoder(1, 4);
        ProtobufFragmentListener listener = new ProtobufFragmentListener();
        decoder.setFragmentListener(listener);
        decoder.decode(new ByteArrayInputStream(new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 3, 10, 1, 'a', 0, 0, 0, 0, 0}));
        assertTrue(listener.values.isEmpty());
        assertTrue(listener.bytesRead.isEmpty());

        decoder.request(1);
        assertEquals(Arrays.asList(""), listener.values);
        assertEquals(Arrays.asList(5), listener.bytesRead);

        decoder.request(1);
        assertEquals(Arrays.asList("", "a"), listener.values);
        assertEquals(Arrays.asList(5, 8), listener.bytesRead);

        decoder.request(1);
        assertEquals(Arrays.asList("", "a", ""), listener.values);
        assertEquals(Arrays.asList(0, 3, 0), listener.lengths);
        assertEquals(Arrays.asList(5, 8, 5), listener.bytesRead);
        decoder.request(1);
        assertEquals(3, listener.values.size());
    }

    /**
     * 核对 {@code listener.bytesRead} 的结果，预期为 {@code Arrays.asList(5, 8)}。
     */
    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void deliversEmptyPayloadAcrossInputBoundaries(int split) {
        LengthFieldStreamingDecoder decoder = new LengthFieldStreamingDecoder(1, 4);
        ProtobufFragmentListener listener = new ProtobufFragmentListener();
        decoder.setFragmentListener(listener);
        decoder.request(2);
        byte[] frames = {0, 0, 0, 0, 0, 0, 0, 0, 0, 3, 10, 1, 'a'};

        decoder.decode(new ByteArrayInputStream(Arrays.copyOfRange(frames, 0, split)));
        assertEquals(split == 5 ? 1 : 0, listener.values.size());
        decoder.decode(new ByteArrayInputStream(Arrays.copyOfRange(frames, split, frames.length)));

        assertEquals(Arrays.asList("", "a"), listener.values);
        assertEquals(Arrays.asList(0, 3), listener.lengths);
        assertEquals(Arrays.asList(5, 8), listener.bytesRead);
    }

    /**
     * 测试使用的 {@code ProtobufFragmentListener}，以 {@link org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener} 作为协作契约。
     */
    private static final class ProtobufFragmentListener implements StreamingDecoder.FragmentListener {

        /** 测试使用的多个值。 */
        private final List<String> values = new ArrayList<>();

        private final List<Integer> lengths = new ArrayList<>();

        /** 测试使用的字节数据读。 */
        private final List<Integer> bytesRead = new ArrayList<>();

        /**
         * 将处理委托给下层对象。具体调用 {@code bytesRead.add(numBytes)}。
         *
         * @param numBytes 数量字节数据
         */
        @Override
        public void bytesRead(int numBytes) {
            bytesRead.add(numBytes);
        }

        /**
         * 通过 {@code values} 追加条目。
         *
         * @param rawMessage 原始内容消息
         * @param messageLength 消息长度
         */
        @Override
        public void onFragmentMessage(InputStream rawMessage, int messageLength) {
            try {
                values.add(StringValue.parseFrom(rawMessage).getValue());
                lengths.add(messageLength);
                assertEquals(0, rawMessage.available());
                assertEquals(-1, rawMessage.read());
                assertEquals(-1, rawMessage.read(new byte[1]));
            } catch (IOException e) {
                fail(e);
            }
        }
    }

    /**
     * 测试使用的 {@code CloseTrackingInputStream}，以 {@code ByteArrayInputStream} 作为协作契约。
     */
    private static final class CloseTrackingInputStream extends ByteArrayInputStream {

        /** 由 {@link #close} 更新的状态。 */
        private boolean closed;

        /**
         * 将 {@code buf} 传给父类构造器。
         *
         * @param buf 缓冲区
         */
        private CloseTrackingInputStream(byte[] buf) {
            super(buf);
        }

        /**
         * 将 {@code true} 保存到字段 {@code closed}。
         */
        @Override
        public void close() throws IOException {
            this.closed = true;
            super.close();
        }
    }
}
