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
package org.apache.dubbo.remoting.codec;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.buffer.ChannelBuffer;
import org.apache.dubbo.remoting.buffer.ChannelBuffers;
import org.apache.dubbo.remoting.telnet.codec.TelnetCodec;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.remoting.telnet.codec.TelnetCodec} 的测试。
 * 可从 {@code testDecode_WithExitByte} 查看测试输入和断言。
 */
class TelnetCodecTest {
    /** 由 {@link #setUp} 更新的状态。 */
    protected Codec2 codec;

    /** 测试中创建并持有的 {@code byte[]} 实例。 */
    byte[] UP = new byte[] {27, 91, 65};

    /** 测试中创建并持有的 {@code byte[]} 实例。 */
    byte[] DOWN = new byte[] {27, 91, 66};
    // ======================================================
    /** 测试场景使用的端点及参数。 */
    URL url = URL.valueOf("dubbo://10.20.30.40:20880");

    /**
     * 将 {@code new TelnetCodec()} 保存到字段 {@code codec}。
     *
     * @throws java.lang.Exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        codec = new TelnetCodec();
    }

    /**
     * 相关处理委托给 {@code url.addParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected AbstractMockChannel getServerSideChannel(URL url) {
        url = url.addParameter(AbstractMockChannel.LOCAL_ADDRESS, url.getAddress())
                .addParameter(AbstractMockChannel.REMOTE_ADDRESS, "127.0.0.1:12345");
        AbstractMockChannel channel = new AbstractMockChannel(url);
        return channel;
    }

    /**
     * 相关处理委托给 {@code url.addParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected AbstractMockChannel getClientSideChannel(URL url) {
        url = url.addParameter(AbstractMockChannel.LOCAL_ADDRESS, "127.0.0.1:12345")
                .addParameter(AbstractMockChannel.REMOTE_ADDRESS, url.getAddress());
        AbstractMockChannel channel = new AbstractMockChannel(url);
        return channel;
    }

    /**
     * 返回路径中使用 {@code ret} 作为结果。
     */
    protected byte[] join(byte[] in1, byte[] in2) {
        byte[] ret = new byte[in1.length + in2.length];
        System.arraycopy(in1, 0, ret, 0, in1.length);
        System.arraycopy(in2, 0, ret, in1.length, in2.length);
        return ret;
    }

    /**
     * 相关处理委托给 {@code oo.writeObject}。
     *
     * @param obj 对象
     */
    protected byte[] objectToByte(Object obj) {
        byte[] bytes;
        if (obj instanceof String) {
            bytes = ((String) obj).getBytes(StandardCharsets.UTF_8);
        } else if (obj instanceof byte[]) {
            bytes = (byte[]) obj;
        } else {
            try {
                // object to bytearray
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                ObjectOutputStream oo = new ObjectOutputStream(bo);
                oo.writeObject(obj);
                bytes = bo.toByteArray();
                bo.close();
                oo.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return bytes;
    }

    /**
     * {@code objBytes == null || objBytes.length == 0} 成立时返回 {@code null}。
     * 相关处理委托给 {@code oi.readObject}。
     *
     * @param objBytes 对象字节数据
     */
    protected Object byteToObject(byte[] objBytes) throws Exception {
        if (objBytes == null || objBytes.length == 0) {
            return null;
        }
        ByteArrayInputStream bi = new ByteArrayInputStream(objBytes);
        ObjectInputStream oi = new ObjectInputStream(bi);
        return oi.readObject();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code testDecode_assertEquals(request, ret, true)}。
     *
     * @param request 请求
     */
    protected void testDecode_assertEquals(byte[] request, Object ret) throws IOException {
        testDecode_assertEquals(request, ret, true);
    }

    /**
     * 内部调用 {@link #getServerSideChannel}。
     *
     * @param request 请求
     */
    protected void testDecode_assertEquals(byte[] request, Object ret, boolean isServerside) throws IOException {
        // init channel
        Channel channel = isServerside ? getServerSideChannel(url) : getClientSideChannel(url);
        // init request string
        ChannelBuffer buffer = ChannelBuffers.wrappedBuffer(request);

        // decode
        Object obj = codec.decode(channel, buffer);
        Assertions.assertEquals(ret, obj);
    }

    /**
     * 内部调用 {@link #getServerSideChannel}。
     *
     * @param request 请求
     */
    protected void testEecode_assertEquals(Object request, byte[] ret, boolean isServerside) throws IOException {
        // init channel
        Channel channel = isServerside ? getServerSideChannel(url) : getClientSideChannel(url);

        ChannelBuffer buffer = ChannelBuffers.dynamicBuffer(1024);

        codec.encode(channel, buffer, request);
        byte[] data = new byte[buffer.readableBytes()];
        buffer.readBytes(data);

        Assertions.assertEquals(ret.length, data.length);
        for (int i = 0; i < ret.length; i++) {
            if (ret[i] != data[i]) {
                Assertions.fail();
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code testDecode_assertEquals(request, ret, null)}。
     *
     * @param request 请求
     */
    protected void testDecode_assertEquals(Object request, Object ret) throws IOException {
        testDecode_assertEquals(request, ret, null);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code testDecode_assertEquals(null, request, ret, channelReceive)}。
     *
     * @param request 请求
     */
    private void testDecode_assertEquals(Object request, Object ret, Object channelReceive) throws IOException {
        testDecode_assertEquals(null, request, ret, channelReceive);
    }

    /**
     * 内部调用 {@link #getServerSideChannel}。
     *
     * @param channel 通道
     * @param request 请求
     */
    private void testDecode_assertEquals(
            AbstractMockChannel channel, Object request, Object expectRet, Object channelReceive) throws IOException {
        // init channel
        if (channel == null) {
            channel = getServerSideChannel(url);
        }

        byte[] buf = objectToByte(request);
        ChannelBuffer buffer = ChannelBuffers.wrappedBuffer(buf);

        // decode
        Object obj = codec.decode(channel, buffer);
        Assertions.assertEquals(expectRet, obj);
        Assertions.assertEquals(channelReceive, channel.getReceivedMessage());
    }

    /**
     * 内部调用 {@link #getServerSideChannel}。
     */
    private void testDecode_PersonWithEnterByte(byte[] enterBytes, boolean isNeedMore) throws IOException {
        // init channel
        Channel channel = getServerSideChannel(url);
        // init request string
        Person request = new Person();
        byte[] newBuf = join(objectToByte(request), enterBytes);
        ChannelBuffer buffer = ChannelBuffers.wrappedBuffer(newBuf);

        // decode
        Object obj = codec.decode(channel, buffer);
        if (isNeedMore) {
            Assertions.assertEquals(Codec2.DecodeResult.NEED_MORE_INPUT, obj);
        } else {
            Assertions.assertTrue(obj instanceof String, "return must string ");
        }
    }

    /**
     * 内部调用 {@link #getServerSideChannel}。
     */
    private void testDecode_WithExitByte(byte[] exitbytes, boolean isChannelClose) throws IOException {
        // init channel
        Channel channel = getServerSideChannel(url);
        ChannelBuffer buffer = ChannelBuffers.wrappedBuffer(exitbytes);

        // decode
        codec.decode(channel, buffer);
        Assertions.assertEquals(isChannelClose, channel.isClosed());
    }

    @Test
    void testDecode_String_ClientSide() throws IOException {
        testDecode_assertEquals("aaa".getBytes(), "aaa", false);
    }

    @Test
    void testDecode_BlankMessage() throws IOException {
        testDecode_assertEquals(new byte[] {}, Codec2.DecodeResult.NEED_MORE_INPUT);
    }

    @Test
    void testDecode_String_NoEnter() throws IOException {
        testDecode_assertEquals("aaa", Codec2.DecodeResult.NEED_MORE_INPUT);
    }

    @Test
    void testDecode_String_WithEnter() throws IOException {
        testDecode_assertEquals("aaa\n", "aaa");
    }

    @Test
    void testDecode_String_MiddleWithEnter() throws IOException {
        testDecode_assertEquals("aaa\r\naaa", Codec2.DecodeResult.NEED_MORE_INPUT);
    }

    @Test
    void testDecode_Person_ObjectOnly() throws IOException {
        testDecode_assertEquals(new Person(), Codec2.DecodeResult.NEED_MORE_INPUT);
    }

    @Test
    void testDecode_Person_WithEnter() throws IOException {
        testDecode_PersonWithEnterByte(new byte[] {'\r', '\n'}, false); // windows end
        testDecode_PersonWithEnterByte(new byte[] {'\n', '\r'}, true);
        testDecode_PersonWithEnterByte(new byte[] {'\n'}, false); // linux end
        testDecode_PersonWithEnterByte(new byte[] {'\r'}, true);
        testDecode_PersonWithEnterByte(new byte[] {'\r', 100}, true);
    }

    /**
     * 本用例执行 {@code entry.getValue}。同时涉及 {@code exitBytes.put}。
     */
    @Test
    void testDecode_WithExitByte() throws IOException {
        HashMap<byte[], Boolean> exitBytes = new HashMap<byte[], Boolean>();
        exitBytes.put(new byte[] {3}, true); /* Windows Ctrl+C */
        exitBytes.put(new byte[] {1, 3}, false); // must equal the bytes
        exitBytes.put(new byte[] {-1, -12, -1, -3, 6}, true); /* Linux Ctrl+C */
        exitBytes.put(new byte[] {1, -1, -12, -1, -3, 6}, false); // must equal the bytes
        exitBytes.put(new byte[] {-1, -19, -1, -3, 6}, true); /* Linux Pause */

        for (Map.Entry<byte[], Boolean> entry : exitBytes.entrySet()) {
            testDecode_WithExitByte(entry.getKey(), entry.getValue());
        }
    }

    @Test
    void testDecode_Backspace() throws IOException {
        // 32 8 first add space and then add backspace.
        testDecode_assertEquals(new byte[] {'\b'}, Codec2.DecodeResult.NEED_MORE_INPUT, new String(new byte[] {32, 8}));

        // test chinese
        byte[] chineseBytes = "中".getBytes(StandardCharsets.UTF_8);
        byte[] request = join(chineseBytes, new byte[] {'\b'});
        testDecode_assertEquals(request, Codec2.DecodeResult.NEED_MORE_INPUT, new String(new byte[] {32, 32, 8, 8}));
        // There may be some problem handling chinese (negative number recognition). Ignoring this problem, the
        // backspace key is only meaningfully input in a real telnet program.
        testDecode_assertEquals(
                new byte[] {'a', 'x', -1, 'x', '\b'},
                Codec2.DecodeResult.NEED_MORE_INPUT,
                new String(new byte[] {32, 32, 8, 8}));
    }

    /**
     * 验证该场景会抛出 {@code IOException.class} 对应的异常。
     */
    @Test
    void testDecode_Backspace_WithError() throws IOException {
        Assertions.assertThrows(IOException.class, () -> {
            url = url.addParameter(AbstractMockChannel.ERROR_WHEN_SEND, Boolean.TRUE.toString());
            testDecode_Backspace();
            url = url.removeParameter(AbstractMockChannel.ERROR_WHEN_SEND);
        });
    }

    @Test
    void testDecode_History_UP() throws IOException {
        // init channel
        AbstractMockChannel channel = getServerSideChannel(url);

        testDecode_assertEquals(channel, UP, Codec2.DecodeResult.NEED_MORE_INPUT, null);

        String request1 = "aaa\n";
        Object expected1 = "aaa";
        // init history
        testDecode_assertEquals(channel, request1, expected1, null);

        testDecode_assertEquals(channel, UP, Codec2.DecodeResult.NEED_MORE_INPUT, expected1);
    }

    /**
     * 验证该场景会抛出 {@code IOException.class} 对应的异常。
     */
    @Test
    void testDecode_UPorDOWN_WithError() throws IOException {
        Assertions.assertThrows(IOException.class, () -> {
            url = url.addParameter(AbstractMockChannel.ERROR_WHEN_SEND, Boolean.TRUE.toString());

            // init channel
            AbstractMockChannel channel = getServerSideChannel(url);

            testDecode_assertEquals(channel, UP, Codec2.DecodeResult.NEED_MORE_INPUT, null);

            String request1 = "aaa\n";
            Object expected1 = "aaa";
            // init history
            testDecode_assertEquals(channel, request1, expected1, null);

            testDecode_assertEquals(channel, UP, Codec2.DecodeResult.NEED_MORE_INPUT, expected1);

            url = url.removeParameter(AbstractMockChannel.ERROR_WHEN_SEND);
        });
    }

    // =============================================================================================================================
    @Test
    void testEncode_String_ClientSide() throws IOException {
        testEecode_assertEquals("aaa", "aaa\r\n".getBytes(), false);
    }

    /*@Test
    public void testDecode_History_UP_DOWN_MULTI() throws IOException{
        AbstractMockChannel channel = getServerSideChannel(url);

        String request1 = "aaa\n";
        Object expected1 = request1.replace("\n", "");
        //init history
        testDecode_assertEquals(channel, request1, expected1, null);

        String request2 = "bbb\n";
        Object expected2 = request2.replace("\n", "");
        //init history
        testDecode_assertEquals(channel, request2, expected2, null);

        String request3 = "ccc\n";
        Object expected3= request3.replace("\n", "");
        //init history
        testDecode_assertEquals(channel, request3, expected3, null);

        byte[] UP = new byte[] {27, 91, 65};
        byte[] DOWN = new byte[] {27, 91, 66};
        //history[aaa,bbb,ccc]
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected3);
        testDecode_assertEquals(channel, DOWN, Codec.NEED_MORE_INPUT, expected3);
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected2);
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected1);
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected1);
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected1);
        testDecode_assertEquals(channel, DOWN, Codec.NEED_MORE_INPUT, expected2);
        testDecode_assertEquals(channel, DOWN, Codec.NEED_MORE_INPUT, expected3);
        testDecode_assertEquals(channel, DOWN, Codec.NEED_MORE_INPUT, expected3);
        testDecode_assertEquals(channel, DOWN, Codec.NEED_MORE_INPUT, expected3);
        testDecode_assertEquals(channel, UP, Codec.NEED_MORE_INPUT, expected2);
    }*/

    // ======================================================
    /**
     * 测试使用的 {@code Person}，以 {@code Serializable} 作为协作契约。
     */
    public static class Person implements Serializable {
        /** Java 序列化使用的类版本标识。 */
        private static final long serialVersionUID = 3362088148941547337L;

        /** 测试使用的名称。 */
        public String name;

        public String sex;

        /**
         * 返回对象的散列值，供哈希集合定位条目。
         */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((name == null) ? 0 : name.hashCode());
            result = prime * result + ((sex == null) ? 0 : sex.hashCode());
            return result;
        }

        /**
         * 按本类型的相等规则比较两个对象。{@code this == obj} 成立时返回 {@code true}。
         *
         * @param obj 对象
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null) return false;
            if (getClass() != obj.getClass()) return false;
            Person other = (Person) obj;
            if (name == null) {
                if (other.name != null) return false;
            } else if (!name.equals(other.name)) return false;
            if (sex == null) {
                if (other.sex != null) return false;
            } else if (!sex.equals(other.sex)) return false;
            return true;
        }
    }
}
