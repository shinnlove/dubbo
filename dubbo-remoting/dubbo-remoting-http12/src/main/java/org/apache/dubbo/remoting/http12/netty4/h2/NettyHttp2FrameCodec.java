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
package org.apache.dubbo.remoting.http12.netty4.h2;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessageFrame;
import org.apache.dubbo.remoting.http12.h2.Http2MetadataFrame;
import org.apache.dubbo.remoting.http12.h2.Http2OutputMessage;
import org.apache.dubbo.remoting.http12.message.DefaultHttpHeaders;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpHeaders;

import java.io.OutputStream;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.util.concurrent.ScheduledFuture;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_TIMEOUT_SERVER;

/**
 * HTTP 消息与传输中的编解码器。承接 {@code ChannelDuplexHandler} 的约定。
 */
public class NettyHttp2FrameCodec extends ChannelDuplexHandler {

    /** 记录 NettyHttp2FrameCodec 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(NettyHttp2FrameCodec.class);

    /** {@code SETTINGS_FRAME_ARRIVAL_TIMEOUT}的取值为 {@code 3}。 */
    private static final long SETTINGS_FRAME_ARRIVAL_TIMEOUT = 3;

    /** 在 构造函数 中通过 {@code subscribeSettingsFrameArrival} 访问的 {@code NettyHttp2SettingsHandler}。 */
    private final NettyHttp2SettingsHandler nettyHttp2SettingsHandler;

    /** 缓存的消息列表。 */
    private final List<CachedMsg> cachedMsgList = new LinkedList<>();

    /** 由 {@link #notifySettingsFrameArrival} 更新的状态。 */
    private boolean settingsFrameArrived;

    /** 由 {@link #notifySettingsFrameArrival} 取消任务的定时调度异步结果。 */
    private ScheduledFuture<?> settingsFrameArrivalTimeoutFuture;

    /**
     * 构造时保存{@code nettyHttp2SettingsHandler}。
     */
    public NettyHttp2FrameCodec(NettyHttp2SettingsHandler nettyHttp2SettingsHandler) {
        this.nettyHttp2SettingsHandler = nettyHttp2SettingsHandler;
        if (!nettyHttp2SettingsHandler.subscribeSettingsFrameArrival(this)) {
            settingsFrameArrived = true;
        }
    }

    /**
     * 内部调用 {@link #onHttp2HeadersFrame}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     */
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Http2HeadersFrame) {
            super.channelRead(ctx, onHttp2HeadersFrame(((Http2HeadersFrame) msg)));
        } else if (msg instanceof Http2DataFrame) {
            super.channelRead(ctx, onHttp2DataFrame(((Http2DataFrame) msg)));
        } else {
            super.channelRead(ctx, msg);
        }
    }

    /**
     * 内部调用 {@link #encodeHttp2HeadersFrame}。
     *
     * @param ctx 当前上下文
     * @param msg 消息
     * @param promise 异步写入凭据
     */
    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (settingsFrameArrived) {
            if (msg instanceof Http2Header) {
                super.write(ctx, encodeHttp2HeadersFrame((Http2Header) msg), promise);
            } else if (msg instanceof Http2OutputMessage) {
                super.write(ctx, encodeHttp2DataFrame((Http2OutputMessage) msg), promise);
            } else {
                super.write(ctx, msg, promise);
            }
            return;
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Cache writing msg before client connection preface arrival: {}", msg);
        }
        cachedMsgList.add(new CachedMsg(ctx, msg, promise));

        if (settingsFrameArrivalTimeoutFuture == null) {
            // close ctx and release resources if client connection preface does not arrive in time.
            settingsFrameArrivalTimeoutFuture = ctx.executor()
                    .schedule(
                            () -> {
                                LOGGER.error(
                                        PROTOCOL_TIMEOUT_SERVER,
                                        "",
                                        "",
                                        "client connection preface does not arrive in time.");
                                // send RST_STREAM instead of GO_AWAY by calling close method to avoid client hanging.
                                ctx.close();
                                nettyHttp2SettingsHandler.unsubscribeSettingsFrameArrival(this);
                                cachedMsgList.clear();
                            },
                            SETTINGS_FRAME_ARRIVAL_TIMEOUT,
                            TimeUnit.SECONDS);
        }
    }

    /**
     * {@code settingsFrameArrived} 成立时直接结束处理。
     * 内部调用 {@link #encodeHttp2HeadersFrame}。
     */
    public void notifySettingsFrameArrival() throws Exception {
        if (settingsFrameArrived) {
            return;
        }
        settingsFrameArrived = true;

        if (settingsFrameArrivalTimeoutFuture != null) {
            settingsFrameArrivalTimeoutFuture.cancel(false);
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Begin cached channel msg writing when client connection preface arrived.");
        }

        for (CachedMsg cached : cachedMsgList) {
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("Cached channel msg writing, ctx: {} msg: {}", cached.ctx, cached.msg);
            }
            if (cached.msg instanceof Http2Header) {
                super.write(cached.ctx, encodeHttp2HeadersFrame(((Http2Header) cached.msg)), cached.promise);
            } else if (cached.msg instanceof Http2OutputMessage) {
                super.write(cached.ctx, encodeHttp2DataFrame(((Http2OutputMessage) cached.msg)), cached.promise);
            } else {
                super.write(cached.ctx, cached.msg, cached.promise);
            }
        }

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("End cached channel msg writing.");
        }

        cachedMsgList.clear();
    }

    /**
     * 新建并返回 {@code Http2MetadataFrame}。
     *
     * @param headersFrame 首部集合帧
     */
    private Http2Header onHttp2HeadersFrame(Http2HeadersFrame headersFrame) {
        return new Http2MetadataFrame(
                headersFrame.stream().id(), new DefaultHttpHeaders(headersFrame.headers()), headersFrame.isEndStream());
    }

    /**
     * 新建并返回 {@code Http2InputMessageFrame}。
     *
     * @param dataFrame 数据帧
     */
    private Http2InputMessage onHttp2DataFrame(Http2DataFrame dataFrame) {
        return new Http2InputMessageFrame(
                dataFrame.stream().id(), new ByteBufInputStream(dataFrame.content(), true), dataFrame.isEndStream());
    }

    /**
     * 新建并返回 {@code DefaultHttp2HeadersFrame}。
     */
    @SuppressWarnings("unchecked")
    private Http2HeadersFrame encodeHttp2HeadersFrame(Http2Header http2Header) {
        return new DefaultHttp2HeadersFrame(
                ((NettyHttpHeaders<Http2Headers>) http2Header.headers()).getHeaders(), http2Header.isEndStream());
    }

    /**
     * 消息体为空时返回 {@code new DefaultHttp2DataFrame(outputMessage.isEndStream())}。
     * 相关处理委托给 {@code outputMessage.getBody}。
     *
     * @param outputMessage 输出消息
     */
    private Http2DataFrame encodeHttp2DataFrame(Http2OutputMessage outputMessage) {
        OutputStream body = outputMessage.getBody();
        if (body == null) {
            return new DefaultHttp2DataFrame(outputMessage.isEndStream());
        }
        if (body instanceof ByteBufOutputStream) {
            ByteBuf buffer = ((ByteBufOutputStream) body).buffer();
            return new DefaultHttp2DataFrame(buffer, outputMessage.isEndStream());
        }
        throw new IllegalArgumentException("Http2OutputMessage body must be ByteBufOutputStream");
    }

    /**
     * 保存HTTP 消息与传输所需的当前上下文、消息、异步写入凭据。
     */
    private static class CachedMsg {
        /** 当前上下文。 */
        private final ChannelHandlerContext ctx;

        /** 消息。 */
        private final Object msg;

        /** 异步写入凭据。 */
        private final ChannelPromise promise;

        /**
         * 构造时保存当前上下文、消息、异步写入凭据。
         *
         * @param ctx 当前上下文
         * @param msg 消息
         * @param promise 异步写入凭据
         */
        public CachedMsg(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
            this.ctx = ctx;
            this.msg = msg;
            this.promise = promise;
        }
    }
}
