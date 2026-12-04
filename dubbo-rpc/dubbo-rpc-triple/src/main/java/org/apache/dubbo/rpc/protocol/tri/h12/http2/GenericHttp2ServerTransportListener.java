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
package org.apache.dubbo.rpc.protocol.tri.h12.http2;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.h2.CancelStreamException;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessageFrame;
import org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver;
import org.apache.dubbo.remoting.http12.h2.Http2TransportListener;
import org.apache.dubbo.remoting.http12.message.DefaultListeningDecoder;
import org.apache.dubbo.remoting.http12.message.DefaultStreamingDecoder;
import org.apache.dubbo.remoting.http12.message.ListeningDecoder;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.remoting.http12.message.StreamingDecoder;
import org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener;
import org.apache.dubbo.remoting.http12.message.codec.JsonCodec;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.protocol.tri.Http3Exchanger;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;
import org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener;
import org.apache.dubbo.rpc.protocol.tri.h12.BiStreamServerCallListener;
import org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener;
import org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener;
import org.apache.dubbo.rpc.protocol.tri.h12.ServerStreamServerCallListener;
import org.apache.dubbo.rpc.protocol.tri.h12.UnaryServerCallListener;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener} 的约定。
 *
 * Tracks DATA ownership across executor submission, including silently discarded tasks.
 *
 * <p>Each input moves from QUEUED to DELIVERING when its task starts, then to HANDED_OFF
 * before invoking the message listener. Transport termination may close only QUEUED inputs;
 * a started callback closes its own DELIVERING input in finally if handoff did not occur.
 * After handoff, buffered input belongs to the decoder, including while later callbacks read it.
 * Every close path claims CLOSED before closing the original message, so release occurs once.
 *
 * <p>The registry finds tasks that never run. The volatile terminal flag seals new registrations;
 * checking it after registration also covers DATA racing with the terminal drain. Per-input CAS
 * separates queued cleanup from an unrelated delivering callback, without a shared lifecycle lock.
 * A callback that passed its terminal check may race with closure before handoff. Handoff retains
 * the existing decoder lifecycle; it does not add synchronization with decoder termination.
 */
public class GenericHttp2ServerTransportListener extends AbstractServerTransportListener<Http2Header, Http2InputMessage>
        implements Http2TransportListener {

    /** 记录 GenericHttp2ServerTransportListener 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(GenericHttp2ServerTransportListener.class);

    private static final int QUEUED = 0;
    private static final int DELIVERING = 1;
    private static final int HANDED_OFF = 2;
    private static final int CLOSED = 3;

    /** 保存 {@link #getH2StreamChannel} 返回的值。 */
    private final H2StreamChannel h2StreamChannel;

    /** 保存 {@link #getStreamingDecoder} 返回的值。 */
    private final StreamingDecoder streamingDecoder;
    // Multiple HTTP/2 streams are initialized on one event-loop thread. Cancellation belongs
    // to the request, including when its response observer changes from unary to streaming.
    /** 取消信号上下文。 */
    private final CancellationContext cancellationContext = new CancellationContext();

    /** 保存 {@link #newStreamResponseObserver} 返回的值。 */
    private Http2ServerChannelObserver responseObserver;

    /** 在 {@link #cancelByRemote} 中通过 {@code onCancel} 访问的 {@code ServerCallListener}。 */
    private ServerCallListener serverCallListener;

    /** 由 {@link #onDataReceived} 添加元素的{@code Set<PendingInput>}。 */
    private final Set<PendingInput> pendingInputs = ConcurrentHashMap.newKeySet();

    /** 输入关闭标志。由 {@link #closeInputs} 更新的状态。 */
    private volatile boolean inputClosed;

    /**
     * 构造时保存{@code h2StreamChannel}。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     */
    public GenericHttp2ServerTransportListener(
            H2StreamChannel h2StreamChannel, URL url, FrameworkModel frameworkModel) {
        super(frameworkModel, url, h2StreamChannel);
        this.h2StreamChannel = h2StreamChannel;
        streamingDecoder = newStreamingDecoder();
        responseObserver = prepareResponseObserver(newResponseObserver(h2StreamChannel));
    }

    /**
     * 新建并返回 {@code DefaultStreamingDecoder}。
     */
    protected StreamingDecoder newStreamingDecoder() {
        return new DefaultStreamingDecoder();
    }

    /**
     * 新建并返回 {@code Http2UnaryServerChannelObserver}。
     */
    protected Http2ServerChannelObserver newResponseObserver(H2StreamChannel h2StreamChannel) {
        return new Http2UnaryServerChannelObserver(getFrameworkModel(), h2StreamChannel);
    }

    /**
     * 相关处理委托给 {@code responseObserver.addHeadersCustomizer}。
     */
    protected Http2ServerChannelObserver newStreamResponseObserver(H2StreamChannel h2StreamChannel) {
        Http2ServerChannelObserver responseObserver =
                new Http2SseServerChannelObserver(getFrameworkModel(), h2StreamChannel);
        responseObserver.addHeadersCustomizer(
                (hs, t) -> hs.set(HttpHeaderNames.CONTENT_TYPE.getKey(), MediaType.TEXT_EVENT_STREAM.getName()));
        return responseObserver;
    }

    /**
     * 相关处理委托给 {@code responseObserver.setExceptionCustomizer}。
     */
    protected Http2ServerChannelObserver prepareResponseObserver(Http2ServerChannelObserver responseObserver) {
        responseObserver.setExceptionCustomizer(getExceptionCustomizer());
        RpcInvocationBuildContext context = getContext();
        responseObserver.setResponseEncoder(context == null ? JsonCodec.INSTANCE : context.getHttpMessageEncoder());
        responseObserver.setCancellationContext(cancellationContext);
        responseObserver.setStreamingDecoder(streamingDecoder);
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

        serverCallListener = startListener(rpcInvocation, context.getMethodDescriptor(), context.getInvoker());
        DefaultListeningDecoder listeningDecoder = new DefaultListeningDecoder(
                context.getHttpMessageDecoder(), context.getMethodMetadata().getActualRequestTypes());
        listeningDecoder.setListener(new Http2StreamingDecodeListener(serverCallListener));
        streamingDecoder.setFragmentListener(new DefaultFragmentListener(listeningDecoder));
        return new StreamingHttpMessageListener(streamingDecoder);
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener} 的约定。
     */
    final class DefaultFragmentListener implements FragmentListener {

        /** 由 {@link #onClose} 关闭的{@code ListeningDecoder}。 */
        private final ListeningDecoder listeningDecoder;

        /**
         * 构造时保存{@code listeningDecoder}。
         */
        public DefaultFragmentListener(ListeningDecoder listeningDecoder) {
            this.listeningDecoder = listeningDecoder;
        }

        @Override
        public void bytesRead(int numBytes) {
            try {
                getH2StreamChannel().consumeBytes(numBytes);
            } catch (Exception e) {
                LOGGER.warn(PROTOCOL_FAILED_RESPONSE, "", "", "Failed to consume bytes for flow control", e);
            }
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code listeningDecoder.decode(rawMessage)}。
         *
         * @param rawMessage 原始内容消息
         * @param messageLength 消息长度
         * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener#onFragmentMessage
         */
        @Override
        public void onFragmentMessage(InputStream rawMessage, int messageLength) {
            listeningDecoder.decode(rawMessage);
        }

        /**
         * 处理关闭。具体调用 {@code listeningDecoder.close()}。
         *
         * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener#onClose
         */
        @Override
        public void onClose() {
            listeningDecoder.close();
        }
    }

    /**
     * 返回字段 {@code h2StreamChannel}。
     *
     * Get the H2StreamChannel for flow control.
     */
    protected H2StreamChannel getH2StreamChannel() {
        return h2StreamChannel;
    }

    /**
     * 启动监听器。内部调用 {@link #prepareUnaryServerCall}。
     *
     * @param invocation 本次调用描述
     * @param methodDescriptor 方法描述符
     * @param invoker 调用器
     */
    private ServerCallListener startListener(
            RpcInvocation invocation, MethodDescriptor methodDescriptor, Invoker<?> invoker) {
        switch (methodDescriptor.getRpcType()) {
            case UNARY:
                prepareUnaryServerCall();
                return new UnaryServerCallListener(invocation, invoker, responseObserver);
            case SERVER_STREAM:
                prepareStreamServerCall();
                return new ServerStreamServerCallListener(invocation, invoker, responseObserver);
            case BI_STREAM:
            case CLIENT_STREAM:
                prepareStreamServerCall();
                return new BiStreamServerCallListener(invocation, invoker, responseObserver);
            default:
                throw new IllegalStateException("Can not reach here");
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    protected void prepareUnaryServerCall() {}

    /**
     * 内部调用 {@link #prepareResponseObserver}。
     */
    protected void prepareStreamServerCall() {
        responseObserver = prepareResponseObserver(newStreamResponseObserver(h2StreamChannel));
    }

    /**
     * 相关处理委托给 {@code responseObserver.addHeadersCustomizer}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#initializeAltSvc
     */
    @Override
    protected void initializeAltSvc(URL url) {
        if (Http3Exchanger.isEnabled(url)) {
            String value = "h3=\":" + url.getParameter(Constants.BIND_PORT_KEY, url.getPort()) + '"';
            responseObserver.addHeadersCustomizer((hs, t) -> hs.set(HttpHeaderNames.ALT_SVC.getKey(), value));
        }
    }

    /**
     * 内部调用 {@link #getStreamingDecoder}。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onMetadataCompletion
     */
    @Override
    protected void onMetadataCompletion(Http2Header metadata) {
        responseObserver.setResponseEncoder(getContext().getHttpMessageEncoder());
        responseObserver.setExecutor(getExecutor());
        responseObserver.request(1);
        if (metadata.isEndStream()) {
            getStreamingDecoder().close();
        }
    }

    /**
     * 内部调用 {@link #newPendingInput}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onDataReceived
     */
    @Override
    protected Http2InputMessage onDataReceived(Http2InputMessage message) {
        PendingInput input = newPendingInput(message);
        pendingInputs.add(input);
        if (inputClosed) {
            closeInput(input, QUEUED);
        }
        return new Http2InputMessageFrame(message.id(), input, message.isEndStream());
    }

    /**
     * 新建并返回 {@code PendingInput}。
     *
     * @param message 消息
     */
    protected PendingInput newPendingInput(Http2InputMessage message) {
        return new PendingInput(message);
    }

    /**
     * 处理数据。{@code !input.state.compareAndSet(QUEUED, DELIVERING)} 成立时直接结束处理。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#doOnData
     */
    @Override
    protected void doOnData(Http2InputMessage message) {
        PendingInput input = (PendingInput) message.getBody();
        if (!input.state.compareAndSet(QUEUED, DELIVERING)) {
            return;
        }
        try {
            if (!inputClosed) {
                super.doOnData(message);
            }
        } finally {
            closeInput(input, DELIVERING);
        }
    }

    /**
     * 处理数据消息。
     * {@code inputClosed || !input.state.compareAndSet(DELIVERING, HANDED_OFF)} 成立时直接结束处理。
     *
     * @param message 消息
     * @param listener 监听器
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onDataMessage
     */
    @Override
    protected void onDataMessage(Http2InputMessage message, HttpMessageListener listener) {
        PendingInput input = (PendingInput) message.getBody();
        if (inputClosed || !input.state.compareAndSet(DELIVERING, HANDED_OFF)) {
            return;
        }
        pendingInputs.remove(input);
        super.onDataMessage(message, listener);
    }

    /**
     * 内部调用 {@link #getStreamingDecoder}。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onDataCompletion
     */
    @Override
    protected void onDataCompletion(Http2InputMessage message) {
        if (message.isEndStream()) {
            getStreamingDecoder().close();
        }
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
     * 处理错误。执行期间关闭 {@code message}。
     *
     * @param message 消息
     * @param throwable 异常对象
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener
     */
    @Override
    protected void onError(Http2InputMessage message, Throwable throwable) {
        try {
            message.close();
        } catch (Exception e) {
            throwable.addSuppressed(e);
        }
        onError(throwable);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AbstractServerTransportListener#onDataFinally
     */
    @Override
    protected void onDataFinally(Http2InputMessage message) {}

    /**
     * 内部调用 {@link #closeInputs}。
     *
     * @param errorCode 错误代码
     * @see org.apache.dubbo.remoting.http12.h2.CancelableTransportListener#cancelByRemote
     */
    @Override
    public void cancelByRemote(long errorCode) {
        closeInputs();
        responseObserver.cancel(CancelStreamException.fromRemote(errorCode));
        if (serverCallListener != null) {
            serverCallListener.onCancel(errorCode);
        }
    }

    /**
     * 返回字段 {@code streamingDecoder}。
     */
    protected final StreamingDecoder getStreamingDecoder() {
        return streamingDecoder;
    }

    /**
     * 返回字段 {@code responseObserver}。
     */
    protected final Http2ServerChannelObserver getResponseObserver() {
        return responseObserver;
    }

    /**
     * 内部调用 {@link #closeInputs}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2TransportListener#close
     */
    @Override
    public void close() {
        closeInputs();
        responseObserver.close();
    }

    /**
     * 将 {@code true} 保存到字段 {@code inputClosed}。
     */
    private void closeInputs() {
        inputClosed = true;
        for (PendingInput input : pendingInputs) {
            closeInput(input, QUEUED);
        }
    }

    /**
     * 关闭输入。执行期间关闭 {@code input}。
     *
     * @param input 输入
     * @param expectedState 期望值状态
     */
    private void closeInput(PendingInput input, int expectedState) {
        try {
            input.close(expectedState);
        } catch (Exception e) {
            LOGGER.warn(PROTOCOL_FAILED_RESPONSE, "", "", "Failed to close request body", e);
        }
    }

    /**
     * Triple 协议调用中的 {@code PendingInput}。承接 {@code FilterInputStream} 的约定。
     */
    protected class PendingInput extends FilterInputStream {

        /** 状态。 */
        private final AtomicInteger state = new AtomicInteger(QUEUED);

        /** 消息。 */
        private final Http2InputMessage message;

        /**
         * 构造时保存消息。
         *
         * @param message 消息
         */
        protected PendingInput(Http2InputMessage message) {
            super(message.getBody());
            this.message = message;
        }

        /**
         * 其中关闭消息的步骤交给 {@link #closeMessage}。
         */
        @Override
        public void close() throws IOException {
            if (state.getAndSet(CLOSED) != CLOSED) {
                closeMessage();
            }
        }

        /**
         * 其中关闭消息的步骤交给 {@link #closeMessage}。
         *
         * @param expectedState 期望值状态
         */
        private void close(int expectedState) throws IOException {
            if (state.compareAndSet(expectedState, CLOSED)) {
                closeMessage();
            }
        }

        /**
         * 关闭消息。通过 {@code pendingInputs} 移除相应条目。
         */
        private void closeMessage() throws IOException {
            pendingInputs.remove(this);
            message.close();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code responseObserver.onWritabilityChanged()}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2TransportListener#onWritabilityChanged
     */
    @Override
    public void onWritabilityChanged() {
        responseObserver.onWritabilityChanged();
    }

    /**
     * Triple 协议调用中的监听器。内部持有 {@code serverCallListener}。
     */
    private static final class Http2StreamingDecodeListener implements ListeningDecoder.Listener {

        /** 在 {@link #onMessage} 中通过 {@code onMessage} 访问的 {@code ServerCallListener}。 */
        private final ServerCallListener serverCallListener;

        /**
         * 构造时保存{@code serverCallListener}。
         */
        Http2StreamingDecodeListener(ServerCallListener serverCallListener) {
            this.serverCallListener = serverCallListener;
        }

        /**
         * 处理消息。具体调用 {@code serverCallListener.onMessage(message)}。
         *
         * @param message 消息
         */
        @Override
        public void onMessage(Object message) {
            serverCallListener.onMessage(message);
        }

        /**
         * 处理关闭。具体调用 {@code serverCallListener.onComplete()}。
         */
        @Override
        public void onClose() {
            serverCallListener.onComplete();
        }
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener} 的约定。
     */
    private static final class StreamingHttpMessageListener implements HttpMessageListener {

        /** 在 {@link #onMessage} 中通过 {@code decode} 访问的 {@code StreamingDecoder}。 */
        private final StreamingDecoder streamingDecoder;

        /**
         * 构造时保存{@code streamingDecoder}。
         */
        StreamingHttpMessageListener(StreamingDecoder streamingDecoder) {
            this.streamingDecoder = streamingDecoder;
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
}
