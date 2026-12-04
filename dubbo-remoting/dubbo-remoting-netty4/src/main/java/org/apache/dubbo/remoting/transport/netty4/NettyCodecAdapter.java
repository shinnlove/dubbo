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
package org.apache.dubbo.remoting.transport.netty4;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.buffer.ChannelBuffer;
import org.apache.dubbo.remoting.exchange.support.MultiMessage;

import java.io.IOException;
import java.util.List;

import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.MessageToByteEncoder;

/**
 * Netty 4 传输中的适配器。内部持有 {@code encoder}。
 *
 * NettyCodecAdapter.
 */
public final class NettyCodecAdapter {

    /** 编码器。保存 {@link #getEncoder} 返回的值。 */
    private final ChannelHandler encoder = new InternalEncoder();

    /** 解码器。保存 {@link #getDecoder} 返回的值。 */
    private final ChannelHandler decoder = new InternalDecoder();

    /** 编解码器。 */
    private final Codec2 codec;

    private final URL url;

    /** 处理器。 */
    private final org.apache.dubbo.remoting.ChannelHandler handler;

    /**
     * 构造时保存编解码器、URL、处理器。
     *
     * @param codec 编解码器
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public NettyCodecAdapter(Codec2 codec, URL url, org.apache.dubbo.remoting.ChannelHandler handler) {
        this.codec = codec;
        this.url = url;
        this.handler = handler;
    }

    /**
     * 读取编码器。
     *
     * @return 编码器
     */
    public ChannelHandler getEncoder() {
        return encoder;
    }

    /**
     * 读取解码器。
     *
     * @return 解码器
     */
    public ChannelHandler getDecoder() {
        return decoder;
    }

    /**
     * Netty 4 传输中的编码器。承接 {@code MessageToByteEncoder} 的约定。
     */
    private class InternalEncoder extends MessageToByteEncoder {

        /**
         * 相关处理委托给 {@code out.writeBytes}。
         *
         * @param ctx 当前上下文
         * @param msg 消息
         */
        @Override
        protected void encode(ChannelHandlerContext ctx, Object msg, ByteBuf out) throws Exception {
            boolean encoded = false;
            if (msg instanceof ByteBuf) {
                out.writeBytes(((ByteBuf) msg));
                encoded = true;
            } else if (msg instanceof MultiMessage) {
                for (Object singleMessage : ((MultiMessage) msg)) {
                    if (singleMessage instanceof ByteBuf) {
                        ByteBuf buf = (ByteBuf) singleMessage;
                        out.writeBytes(buf);
                        encoded = true;
                        buf.release();
                    }
                }
            }

            if (!encoded) {
                ChannelBuffer buffer = new NettyBackedChannelBuffer(out);
                Channel ch = ctx.channel();
                NettyChannel channel = NettyChannel.getOrAddChannel(ch, url, handler);
                codec.encode(channel, buffer, msg);
            }
        }
    }

    /**
     * Netty 4 传输中的解码器。承接 {@code ByteToMessageDecoder} 的约定。
     */
    private class InternalDecoder extends ByteToMessageDecoder {

        /**
         * 相关处理委托给 {@code codec.decode}。
         *
         * @param ctx 当前上下文
         * @param input 输入
         */
        @Override
        protected void decode(ChannelHandlerContext ctx, ByteBuf input, List<Object> out) throws Exception {

            ChannelBuffer message = new NettyBackedChannelBuffer(input);
            try {
                NettyChannel channel = NettyChannel.getOrAddChannel(ctx.channel(), url, handler);

                // decode object.
                do {
                    int saveReaderIndex = message.readerIndex();
                    Object msg = codec.decode(channel, message);
                    if (msg == Codec2.DecodeResult.NEED_MORE_INPUT) {
                        message.readerIndex(saveReaderIndex);
                        break;
                    } else {
                        // is it possible to go here ?
                        if (saveReaderIndex == message.readerIndex()) {
                            throw new IOException("Decode without read data.");
                        }
                        if (msg != null) {
                            out.add(msg);
                        }
                    }
                } while (message.readable());
            } catch (Throwable t) {
                message.skipBytes(message.readableBytes());
                throw t;
            }
        }
    }
}
