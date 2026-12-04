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
package org.apache.dubbo.rpc.protocol.tri.websocket;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver;
import org.apache.dubbo.remoting.http12.message.StreamingDecoder;
import org.apache.dubbo.remoting.websocket.FinalFragment;
import org.apache.dubbo.remoting.websocket.FinalFragmentStreamingDecoder;
import org.apache.dubbo.remoting.websocket.WebSocketHeaderNames;
import org.apache.dubbo.remoting.websocket.WebSocketTransportListener;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor.RpcType;
import org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener;

import java.util.concurrent.Executor;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener} 的约定。
 */
public class DefaultWebSocketServerTransportListener extends GenericHttp2ServerTransportListener
        implements WebSocketTransportListener {

    /** 由 {@link #prepareUnaryServerCall} 更新的状态。 */
    private boolean autoClose = false;

    /**
     * 将 {@code h2StreamChannel, url, frameworkModel} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     */
    public DefaultWebSocketServerTransportListener(
            H2StreamChannel h2StreamChannel, URL url, FrameworkModel frameworkModel) {
        super(h2StreamChannel, url, frameworkModel);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onBeforeMetadata
     */
    @Override
    protected void onBeforeMetadata(Http2Header metadata) {}

    /**
     * 初始化执行器。结果取自 {@code getExecutor(url, metadata)}。
     *
     * @param url 本次操作使用的 URL
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#initializeExecutor
     */
    @Override
    protected Executor initializeExecutor(URL url, Http2Header metadata) {
        return getExecutor(url, metadata);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code doRoute(metadata)}。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onPrepareMetadata
     */
    @Override
    protected void onPrepareMetadata(Http2Header metadata) {
        doRoute(metadata);
    }

    /**
     * 新建并返回 {@code FinalFragmentStreamingDecoder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newStreamingDecoder
     */
    @Override
    protected StreamingDecoder newStreamingDecoder() {
        return new FinalFragmentStreamingDecoder();
    }

    /**
     * 新建并返回 {@code WebSocketServerChannelObserver}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver newResponseObserver(H2StreamChannel h2StreamChannel) {
        return new WebSocketServerChannelObserver(getFrameworkModel(), h2StreamChannel);
    }

    /**
     * 新建并返回 {@code WebSocketServerChannelObserver}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newStreamResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver newStreamResponseObserver(H2StreamChannel h2StreamChannel) {
        return new WebSocketServerChannelObserver(getFrameworkModel(), h2StreamChannel);
    }

    /**
     * 相关处理委托给 {@code responseObserver.addTrailersCustomizer}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#prepareResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver prepareResponseObserver(Http2ServerChannelObserver responseObserver) {
        responseObserver.addTrailersCustomizer(this::customizeWebSocketStatus);
        return super.prepareResponseObserver(responseObserver);
    }

    /**
     * 将 {@code true} 保存到字段 {@code autoClose}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#prepareUnaryServerCall
     */
    @Override
    protected void prepareUnaryServerCall() {
        autoClose = true;
        super.prepareUnaryServerCall();
    }

    /**
     * 相关处理委托给 {@code super.prepareStreamServerCall}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#prepareStreamServerCall
     */
    @Override
    protected void prepareStreamServerCall() {
        if (getContext().getMethodDescriptor().getRpcType().equals(RpcType.SERVER_STREAM)) {
            autoClose = true;
        }
        super.prepareStreamServerCall();
    }

    /**
     * 相关处理委托给 {@code super.onDataCompletion}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#onDataCompletion
     */
    @Override
    protected void onDataCompletion(Http2InputMessage message) {
        if (autoClose) {
            getStreamingDecoder().close();
            return;
        }
        super.onDataCompletion(message);
    }

    /**
     * 相关处理委托给 {@code message.getBody}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newPendingInput
     */
    @Override
    protected PendingInput newPendingInput(Http2InputMessage message) {
        return message.getBody() instanceof FinalFragment
                ? new PendingFragmentInput(message)
                : super.newPendingInput(message);
    }

    /**
     * Triple 协议调用中的 {@code PendingFragmentInput}。
     * 承接 {@link org.apache.dubbo.remoting.websocket.FinalFragment} 的约定。
     */
    private final class PendingFragmentInput extends PendingInput implements FinalFragment {
        /**
         * 将 {@code message} 传给父类构造器。
         *
         * @param message 消息
         */
        private PendingFragmentInput(Http2InputMessage message) {
            super(message);
        }

        /**
         * 检查当前状态。判定条件为 {@code ((FinalFragment) in).isFinalFragment()}。
         *
         * @see org.apache.dubbo.remoting.websocket.FinalFragment#isFinalFragment
         */
        @Override
        public boolean isFinalFragment() {
            return ((FinalFragment) in).isFinalFragment();
        }
    }

    /**
     * 相关处理委托给 {@code httpHeaders.set}。
     *
     * @param httpHeaders HTTP首部集合
     * @param throwable 异常对象
     */
    private void customizeWebSocketStatus(HttpHeaders httpHeaders, Throwable throwable) {
        if (throwable != null) {
            httpHeaders.set(WebSocketHeaderNames.WEBSOCKET_MESSAGE.getName(), throwable.getMessage());
        }
    }
}
