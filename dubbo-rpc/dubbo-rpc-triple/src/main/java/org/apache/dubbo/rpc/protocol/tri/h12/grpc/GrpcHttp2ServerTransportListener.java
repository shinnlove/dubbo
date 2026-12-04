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
package org.apache.dubbo.rpc.protocol.tri.h12.grpc;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.UnimplementedException;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver;
import org.apache.dubbo.remoting.http12.h2.Http2TransportListener;
import org.apache.dubbo.remoting.http12.message.MethodMetadata;
import org.apache.dubbo.remoting.http12.message.StreamingDecoder;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.protocol.tri.DescriptorUtils;
import org.apache.dubbo.rpc.protocol.tri.ReflectionPackableMethod;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;
import org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor;
import org.apache.dubbo.rpc.protocol.tri.compressor.Identity;
import org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener;
import org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.Executor;
import java.util.function.Function;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_PARSE;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener} 的约定。
 */
public class GrpcHttp2ServerTransportListener extends GenericHttp2ServerTransportListener
        implements Http2TransportListener {

    /** 记录 GrpcHttp2ServerTransportListener 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(GrpcHttp2ServerTransportListener.class);

    /**
     * 将 {@code h2StreamChannel, url, frameworkModel} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     */
    public GrpcHttp2ServerTransportListener(H2StreamChannel h2StreamChannel, URL url, FrameworkModel frameworkModel) {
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
     * 其中处理gRPC首部集合的步骤交给 {@link #processGrpcHeaders}。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#onMetadataCompletion
     */
    @Override
    protected void onMetadataCompletion(Http2Header metadata) {
        processGrpcHeaders(metadata);
        super.onMetadataCompletion(metadata);
    }

    /**
     * 处理gRPC首部集合。相关处理委托给 {@code metadata.header}。
     *
     * @param metadata 元数据
     */
    private void processGrpcHeaders(Http2Header metadata) {
        String messageEncoding = metadata.header(GrpcHeaderNames.GRPC_ENCODING.getName());
        if (messageEncoding != null && !Identity.MESSAGE_ENCODING.equals(messageEncoding)) {
            DeCompressor compressor = DeCompressor.getCompressor(getFrameworkModel(), messageEncoding);
            if (compressor == null) {
                throw new UnimplementedException(
                        GrpcHeaderNames.GRPC_ENCODING.getName() + " '" + messageEncoding + "'");
            }
            ((GrpcStreamingDecoder) getStreamingDecoder()).setDeCompressor(compressor);
        }
    }

    /**
     * 新建并返回 {@code GrpcStreamingDecoder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newStreamingDecoder
     */
    @Override
    protected StreamingDecoder newStreamingDecoder() {
        return new GrpcStreamingDecoder();
    }

    /**
     * 新建并返回 {@code GrpcUnaryServerChannelObserver}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver newResponseObserver(H2StreamChannel h2StreamChannel) {
        return new GrpcUnaryServerChannelObserver(getFrameworkModel(), h2StreamChannel);
    }

    /**
     * 新建并返回 {@code GrpcStreamServerChannelObserver}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#newStreamResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver newStreamResponseObserver(H2StreamChannel h2StreamChannel) {
        return new GrpcStreamServerChannelObserver(getFrameworkModel(), h2StreamChannel);
    }

    /**
     * 相关处理委托给 {@code responseObserver.addTrailersCustomizer}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#prepareResponseObserver
     */
    @Override
    protected Http2ServerChannelObserver prepareResponseObserver(Http2ServerChannelObserver responseObserver) {
        responseObserver.addTrailersCustomizer(getExceptionCustomizerWrapper()::customizeGrpcStatus);
        return super.prepareResponseObserver(responseObserver);
    }

    /**
     * 构造HTTP消息监听器。相关处理委托给 {@code super.buildHttpMessageListener}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#buildHttpMessageListener
     */
    @Override
    protected HttpMessageListener buildHttpMessageListener() {
        return getContext().isHasStub() ? super.buildHttpMessageListener() : new LazyFindMethodListener();
    }

    /**
     * 内部调用 {@link #needWrap}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListener#prepareUnaryServerCall
     */
    @Override
    protected void prepareUnaryServerCall() {
        if (needWrap()) {
            getExceptionCustomizerWrapper().setNeedWrap(true);
        }
    }

    /**
     * {@code context.isHasStub()} 成立时返回 {@code false}。
     * 相关处理委托给 {@code context.isHasStub}。
     *
     * @return 条件是否成立
     */
    private boolean needWrap() {
        RpcInvocationBuildContext context = getContext();
        if (context.isHasStub()) {
            return false;
        }
        MethodMetadata methodMetadata = context.getMethodMetadata();
        return ReflectionPackableMethod.needWrap(
                context.getMethodDescriptor(),
                methodMetadata.getActualRequestTypes(),
                methodMetadata.getActualResponseType());
    }

    /**
     * 通过 {@code invocation} 记录键值映射。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onBuildRpcInvocationCompletion
     */
    @Override
    protected RpcInvocation onBuildRpcInvocationCompletion(RpcInvocation invocation) {
        String timeoutString = getHttpMetadata().header(GrpcHeaderNames.GRPC_TIMEOUT.getName());
        try {
            if (timeoutString != null) {
                Long timeout = GrpcUtils.parseTimeoutToMills(timeoutString);
                invocation.put(CommonConstants.TIMEOUT_KEY, timeout);
            }
        } catch (Throwable t) {
            LOGGER.warn(
                    PROTOCOL_FAILED_PARSE,
                    "",
                    "",
                    String.format(
                            "Failed to parse request timeout set from:%s, service=%s " + "method=%s",
                            timeoutString,
                            getContext().getServiceDescriptor().getInterfaceName(),
                            getContext().getMethodName()));
        }
        return invocation;
    }

    /**
     * 返回路径中使用 {@code getExceptionCustomizerWrapper()::customizeGrpc} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#getExceptionCustomizer
     */
    @Override
    protected Function<Throwable, Object> getExceptionCustomizer() {
        return getExceptionCustomizerWrapper()::customizeGrpc;
    }

    /**
     * 设置方法描述符。相关处理委托给 {@code super.setMethodDescriptor}。
     *
     * @param methodDescriptor 方法描述符
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#setMethodDescriptor
     */
    @Override
    protected void setMethodDescriptor(MethodDescriptor methodDescriptor) {
        ((GrpcCompositeCodec) getContext().getHttpMessageDecoder()).loadPackableMethod(methodDescriptor);
        super.setMethodDescriptor(methodDescriptor);
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener} 的约定。
     */
    private class LazyFindMethodListener implements HttpMessageListener {

        /** 在 构造函数 中通过 {@code setFragmentListener} 访问的 {@code StreamingDecoder}。 */
        private final StreamingDecoder streamingDecoder;

        /**
         * 初始化 {@code LazyFindMethodListener}。
         * 相关处理委托给 {@code streamingDecoder.setFragmentListener}。
         */
        private LazyFindMethodListener() {
            streamingDecoder = getStreamingDecoder();
            streamingDecoder.setFragmentListener(new DetermineMethodDescriptorListener());
        }

        /**
         * 处理消息。具体调用 {@code streamingDecoder.decode(inputStream)}。
         *
         * @param inputStream 输入流
         * @see org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener#onMessage
         */
        @Override
        public void onMessage(InputStream inputStream) {
            streamingDecoder.decode(inputStream);
        }
    }

    /**
     * Triple 协议调用中的监听器。
     */
    private class DetermineMethodDescriptorListener implements StreamingDecoder.FragmentListener {

        @Override
        public void bytesRead(int numBytes) {
            // Delegate to the H2StreamChannel for flow control
            try {
                getH2StreamChannel().consumeBytes(numBytes);
            } catch (Exception e) {
                LOGGER.warn(PROTOCOL_FAILED_PARSE, "", "", "Failed to consume bytes for flow control", e);
            }
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        public void onClose() {
            // no op
        }

        /**
         * 相关处理委托给 {@code context.getMethodDescriptor}。
         *
         * @param rawMessage 原始内容消息
         * @param messageLength 消息长度
         */
        @Override
        public void onFragmentMessage(InputStream rawMessage, int messageLength) {
            try {
                RpcInvocationBuildContext context = getContext();
                if (context.getMethodDescriptor() == null) {
                    MethodDescriptor methodDescriptor = DescriptorUtils.findTripleMethodDescriptor(
                            context.getServiceDescriptor(), context.getMethodName(), rawMessage);
                    setMethodDescriptor(methodDescriptor);
                    setHttpMessageListener(GrpcHttp2ServerTransportListener.super.buildHttpMessageListener());
                }

                ((GrpcStreamingDecoder) getStreamingDecoder()).invokeListener(rawMessage, messageLength);
            } catch (IOException e) {
                throw new DecodeException(e);
            }
        }
    }
}
