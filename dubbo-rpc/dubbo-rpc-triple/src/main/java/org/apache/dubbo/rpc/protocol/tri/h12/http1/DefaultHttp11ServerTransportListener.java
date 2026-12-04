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
package org.apache.dubbo.rpc.protocol.tri.h12.http1;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpInputMessage;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.remoting.http12.h1.Http1ServerChannelObserver;
import org.apache.dubbo.remoting.http12.h1.Http1ServerTransportListener;
import org.apache.dubbo.remoting.http12.message.DefaultListeningDecoder;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.remoting.http12.message.codec.JsonCodec;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.protocol.tri.Http3Exchanger;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;
import org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener;
import org.apache.dubbo.rpc.protocol.tri.h12.DefaultHttpMessageListener;
import org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener;
import org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener;
import org.apache.dubbo.rpc.protocol.tri.h12.ServerStreamServerCallListener;
import org.apache.dubbo.rpc.protocol.tri.h12.UnaryServerCallListener;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener} 的约定。
 */
public class DefaultHttp11ServerTransportListener
        extends AbstractServerTransportListener<RequestMetadata, HttpInputMessage>
        implements Http1ServerTransportListener {

    /** HTTP通道。 */
    private final HttpChannel httpChannel;

    /** 保存 {@link #prepareResponseObserver} 返回的值。 */
    private Http1ServerChannelObserver responseObserver;

    /**
     * 构造时保存HTTP通道。
     *
     * @param httpChannel HTTP通道
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     */
    public DefaultHttp11ServerTransportListener(HttpChannel httpChannel, URL url, FrameworkModel frameworkModel) {
        super(frameworkModel, url, httpChannel);
        this.httpChannel = httpChannel;
        responseObserver = prepareResponseObserver(new Http1UnaryServerChannelObserver(httpChannel));
    }

    /**
     * 相关处理委托给 {@code responseObserver.setExceptionCustomizer}。
     */
    private Http1ServerChannelObserver prepareResponseObserver(Http1ServerChannelObserver responseObserver) {
        responseObserver.setExceptionCustomizer(getExceptionCustomizer());
        RpcInvocationBuildContext context = getContext();
        responseObserver.setResponseEncoder(context == null ? JsonCodec.INSTANCE : context.getHttpMessageEncoder());
        return responseObserver;
    }

    /**
     * 构造HTTP消息监听器。其中启动监听器的步骤交给 {@link #startListener}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#buildHttpMessageListener
     */
    @Override
    protected HttpMessageListener buildHttpMessageListener() {
        RpcInvocationBuildContext context = getContext();
        RpcInvocation rpcInvocation = buildRpcInvocation(context);

        ServerCallListener serverCallListener =
                startListener(rpcInvocation, context.getMethodDescriptor(), context.getInvoker());
        DefaultListeningDecoder listeningDecoder = new DefaultListeningDecoder(
                context.getHttpMessageDecoder(), context.getMethodMetadata().getActualRequestTypes());
        listeningDecoder.setListener(serverCallListener::onMessage);
        return new DefaultHttpMessageListener(listeningDecoder);
    }

    /**
     * 启动监听器。内部调用 {@link #prepareResponseObserver}。
     *
     * @param invocation 本次调用描述
     * @param methodDescriptor 方法描述符
     * @param invoker 调用器
     */
    private ServerCallListener startListener(
            RpcInvocation invocation, MethodDescriptor methodDescriptor, Invoker<?> invoker) {
        switch (methodDescriptor.getRpcType()) {
            case UNARY:
                return new AutoCompleteUnaryServerCallListener(invocation, invoker, responseObserver);
            case SERVER_STREAM:
                responseObserver = prepareResponseObserver(new Http1SseServerChannelObserver(httpChannel));
                responseObserver.addHeadersCustomizer((hs, t) ->
                        hs.set(HttpHeaderNames.CONTENT_TYPE.getKey(), MediaType.TEXT_EVENT_STREAM.getName()));
                return new AutoCompleteServerStreamServerCallListener(invocation, invoker, responseObserver);
            default:
                throw new UnsupportedOperationException("HTTP1.x only support unary and server-stream");
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code responseObserver.setResponseEncoder(getContext().getHttpMessageEncoder())}。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onMetadataCompletion
     */
    @Override
    protected void onMetadataCompletion(RequestMetadata metadata) {
        responseObserver.setResponseEncoder(getContext().getHttpMessageEncoder());
    }

    /**
     * 处理错误。具体调用 {@code responseObserver.onError(throwable)}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onError(Throwable)
     */
    @Override
    protected void onError(Throwable throwable) {
        responseObserver.onError(throwable);
    }

    /**
     * 相关处理委托给 {@code responseObserver.addHeadersCustomizer}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#initializeAltSvc
     */
    @Override
    protected void initializeAltSvc(URL url) {
        String protocolId = Http3Exchanger.isEnabled(url) ? "h3" : "h2";
        String value = protocolId + "=\":" + url.getParameter(Constants.BIND_PORT_KEY, url.getPort()) + '"';
        responseObserver.addHeadersCustomizer((hs, t) -> hs.set(HttpHeaderNames.ALT_SVC.getKey(), value));
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.UnaryServerCallListener} 的约定。
     */
    private static final class AutoCompleteUnaryServerCallListener extends UnaryServerCallListener {

        /**
         * 将 {@code invocation, invoker, responseObserver} 传给父类构造器。
         *
         * @param invocation 本次调用描述
         * @param invoker 调用器
         */
        AutoCompleteUnaryServerCallListener(
                RpcInvocation invocation, Invoker<?> invoker, StreamObserver<Object> responseObserver) {
            super(invocation, invoker, responseObserver);
        }

        /**
         * 处理消息。相关处理委托给 {@code super.onMessage}。
         *
         * @param message 消息
         * @see org.apache.dubbo.rpc.protocol.tri.h12.UnaryServerCallListener#onMessage
         */
        @Override
        public void onMessage(Object message) {
            super.onMessage(message);
            onComplete();
        }
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.ServerStreamServerCallListener} 的约定。
     */
    private static final class AutoCompleteServerStreamServerCallListener extends ServerStreamServerCallListener {

        /**
         * 将 {@code invocation, invoker, responseObserver} 传给父类构造器。
         *
         * @param invocation 本次调用描述
         * @param invoker 调用器
         */
        AutoCompleteServerStreamServerCallListener(
                RpcInvocation invocation, Invoker<?> invoker, StreamObserver<Object> responseObserver) {
            super(invocation, invoker, responseObserver);
        }

        /**
         * 处理消息。相关处理委托给 {@code super.onMessage}。
         *
         * @param message 消息
         * @see org.apache.dubbo.rpc.protocol.tri.h12.ServerStreamServerCallListener#onMessage
         */
        @Override
        public void onMessage(Object message) {
            super.onMessage(message);
            onComplete();
        }
    }
}
