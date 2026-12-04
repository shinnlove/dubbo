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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.ThreadlessExecutor;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.message.StreamingDecoder;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.ClassLoadUtil;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.command.CancelQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.command.DataQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.command.EndStreamQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.command.HeaderQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.command.InitOnReadyQueueCommand;
import org.apache.dubbo.rpc.protocol.tri.compressor.DeCompressor;
import org.apache.dubbo.rpc.protocol.tri.compressor.Identity;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcStreamingDecoder;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcUtils;
import org.apache.dubbo.rpc.protocol.tri.transport.AbstractH2TransportListener;
import org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener;
import org.apache.dubbo.rpc.protocol.tri.transport.TripleWriteQueue;

import javax.net.ssl.SSLSession;

import java.io.IOException;
import java.io.InputStream;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicLong;

import com.google.protobuf.Any;
import com.google.rpc.DebugInfo;
import com.google.rpc.ErrorInfo;
import com.google.rpc.Status;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.handler.codec.http2.Http2Error;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2StreamChannel;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_RESPONSE;

/**
 * Triple 协议调用中的 {@code AbstractTripleClientStream}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.stream.AbstractStream} 的约定。
 * 主要处理入口为 {@code executeThreadless}。
 *
 * ClientStream is an abstraction for bidirectional messaging. It maintains a {@link TripleWriteQueue} to
 * write Http2Frame to remote. A {@link H2TransportListener} receives Http2Frame from remote.
 * Instead of maintaining state, this class depends on upper layer or transport layer's states.
 */
public abstract class AbstractTripleClientStream extends AbstractStream implements ClientStream {

    /** 记录 AbstractTripleClientStream 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(AbstractTripleClientStream.class);

    private static final AttributeKey<SSLSession> SSL_SESSION_KEY = AttributeKey.valueOf(Constants.SSL_SESSION_KEY);

    /** 监听器。 */
    private final ClientStream.Listener listener;

    /** 写队列。 */
    protected final TripleWriteQueue writeQueue;

    /** 由 {@link #executeThreadless} 提交任务的{@code ThreadlessExecutor}。 */
    private final ThreadlessExecutor threadlessExecutor;

    /** 由 {@link #disposeDeframer} 更新的状态。 */
    private StreamingDecoder deframer;

    /** 由 {@link #disposeDeframer} 更新的状态。 */
    private boolean inboundClosed;

    /** 由 {@link #executeThreadless} 更新的状态。 */
    private volatile boolean cleanupOnly;

    /** 父级。 */
    private final Channel parent;

    /** 流通道异步结果。由 {@link #initStreamChannel} 更新，{@link #getStreamChannelFuture} 读取。 */
    private TripleStreamChannelFuture streamChannelFuture;

    private boolean halfClosed;

    /** 由 {@link #cancelByLocal} 更新的状态。 */
    private boolean rst;

    private boolean isReturnTriException = false;

    /**
     * 由 {@link #getNumSentBytesQueued} 查询的{@code AtomicLong}。
     *
     * Number of bytes currently queued, waiting to be sent.
     * When this falls below ON_READY_THRESHOLD, onReady will be triggered.
     */
    private final AtomicLong numSentBytesQueued = new AtomicLong(0);

    /**
     * The threshold below which isReady() returns true (32KB).
     */
    protected static final long ON_READY_THRESHOLD = 32 * 1024;

    /**
     * 沿用本类的构造流程，以 {@code frameworkModel, executor, writeQueue, listener, http2StreamChannel.parent()} 作为委托参数。
     *
     * @param frameworkModel 框架作用域模型
     * @param executor 执行器
     * @param writeQueue 写队列
     * @param listener 监听器
     */
    protected AbstractTripleClientStream(
            FrameworkModel frameworkModel,
            Executor executor,
            TripleWriteQueue writeQueue,
            ClientStream.Listener listener,
            Http2StreamChannel http2StreamChannel) {
        this(frameworkModel, executor, writeQueue, listener, http2StreamChannel.parent());
    }

    /**
     * 构造时保存父级、监听器、写队列。
     *
     * @param frameworkModel 框架作用域模型
     * @param executor 执行器
     * @param writeQueue 写队列
     * @param listener 监听器
     * @param parent 父级
     */
    protected AbstractTripleClientStream(
            FrameworkModel frameworkModel,
            Executor executor,
            TripleWriteQueue writeQueue,
            ClientStream.Listener listener,
            Channel parent) {
        super(executor, frameworkModel);
        this.parent = parent;
        this.listener = listener;
        this.writeQueue = writeQueue;
        this.threadlessExecutor = executor instanceof ThreadlessExecutor ? (ThreadlessExecutor) executor : null;
        if (threadlessExecutor != null) {
            setExecutor(this::executeThreadless);
            threadlessExecutor.addShutdownHook(() -> this.executor.execute(this::disposeDeframer));
        }
    }

    /**
     * 相关处理委托给 {@code threadlessExecutor.execute}。
     *
     * @param task 任务
     */
    private void executeThreadless(Runnable task) {
        if (!threadlessExecutor.isShutdown()) {
            try {
                threadlessExecutor.execute(task);
                return;
            } catch (RejectedExecutionException e) {
                if (!threadlessExecutor.isShutdown()) {
                    throw e;
                }
            }
        }
        // A synchronous caller has stopped draining its executor. Run only cleanup in stream order.
        cleanupOnly = true;
        task.run();
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code threadlessExecutor != null && threadlessExecutor.isShutdown()}。
     *
     * @return 条件是否成立
     */
    private boolean isThreadlessShutdown() {
        return threadlessExecutor != null && threadlessExecutor.isShutdown();
    }

    /**
     * 相关处理委托给 {@code executor.execute}。
     */
    private void scheduleDeframerDisposal() {
        try {
            executor.execute(this::disposeDeframer);
        } catch (RejectedExecutionException e) {
            LOGGER.error(PROTOCOL_FAILED_RESPONSE, "", "", "Failed to submit client deframer cleanup", e);
        }
    }

    /**
     * 相关处理委托给 {@code decoder.onStreamClosed}。
     */
    private void disposeDeframer() {
        inboundClosed = true;
        StreamingDecoder decoder = deframer;
        deframer = null;
        if (decoder != null) {
            decoder.onStreamClosed();
        }
    }

    /**
     * 初始化流。具体调用 {@code initStreamChannel(this.parent)}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.ClientStream#initStream
     */
    @Override
    public void initStream() {
        initStreamChannel(this.parent);
    }

    /**
     * 初始化流通道。内部调用 {@link #initStreamChannel0}。
     *
     * @param parent 父级
     */
    private TripleStreamChannelFuture initStreamChannel(Channel parent) {
        TripleStreamChannelFuture tripleStreamChannelFuture = initStreamChannel0(parent);
        this.streamChannelFuture = tripleStreamChannelFuture;
        /**
         * Enqueue InitOnReadyQueueCommand after the stream creation command.
         * Since WriteQueue executes commands in order within the EventLoop,
         * this command will run after the stream channel has been created by CreateStreamQueueCommand.
         *
         * This is necessary because onReady is only triggered by channelWritabilityChanged,
         * which won't fire if the channel is always writable from creation.
         */
        writeQueue.enqueue(InitOnReadyQueueCommand.create(tripleStreamChannelFuture, this));
        return tripleStreamChannelFuture;
    }

    /**
     * 实现 {@code initStreamChannel0} 时以父级为输入，返回 {@code TripleStreamChannelFuture} 类型的结果。
     *
     * @param parent 父级
     */
    protected abstract TripleStreamChannelFuture initStreamChannel0(Channel parent);

    /**
     * 读取流通道异步结果。
     *
     * Get the stream channel future for flow control.
     *
     * @return 流通道异步结果
     */
    protected TripleStreamChannelFuture getStreamChannelFuture() {
        return streamChannelFuture;
    }

    /**
     * 发送首部。{@code !checkResult.isSuccess()} 成立时返回 {@code checkResult}。
     *
     * @param headers 首部集合
     */
    public ChannelFuture sendHeader(Http2Headers headers) {
        if (this.writeQueue == null) {
            // already processed at createStream()
            return parent.newFailedFuture(new IllegalStateException("Stream already closed"));
        }
        ChannelFuture checkResult = preCheck();
        if (!checkResult.isSuccess()) {
            return checkResult;
        }
        final HeaderQueueCommand headerCmd = HeaderQueueCommand.createHeaders(streamChannelFuture, headers);
        return writeQueue.enqueueFuture(headerCmd, parent.eventLoop()).addListener(future -> {
            if (!future.isSuccess()) {
                transportException(future.cause());
            }
        });
    }

    /**
     * 内部调用 {@link #scheduleDeframerDisposal}。
     *
     * @param cause 异常原因
     */
    private void transportException(Throwable cause) {
        scheduleDeframerDisposal();
        final TriRpcStatus status =
                TriRpcStatus.INTERNAL.withDescription("Http2 exception").withCause(cause);
        listener.onComplete(status, null, null, false);
    }

    /**
     * {@code !checkResult.isSuccess()} 成立时返回 {@code checkResult}。
     * 内部调用 {@link #scheduleDeframerDisposal}。
     *
     * @param status 状态
     */
    public ChannelFuture cancelByLocal(TriRpcStatus status) {
        scheduleDeframerDisposal();
        ChannelFuture checkResult = preCheck();
        if (!checkResult.isSuccess()) {
            return checkResult;
        }
        final CancelQueueCommand cmd = CancelQueueCommand.createCommand(streamChannelFuture, Http2Error.CANCEL);

        rst = true;
        return this.writeQueue.enqueue(cmd);
    }

    /**
     * 结果取自 {@code parent.remoteAddress()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.Stream#remoteAddress
     */
    @Override
    public SocketAddress remoteAddress() {
        return parent.remoteAddress();
    }

    /**
     * 结果取自 {@code parent.attr(SSL_SESSION_KEY).get()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.Stream#getSslSession
     */
    @Override
    public SSLSession getSslSession() {
        return parent.attr(SSL_SESSION_KEY).get();
    }

    /**
     * 发送消息。{@code !checkResult.isSuccess()} 成立时返回 {@code checkResult}。
     *
     * @param message 消息
     * @param compressFlag 压缩标志
     * @see org.apache.dubbo.rpc.protocol.tri.stream.ClientStream#sendMessage
     */
    @Override
    public ChannelFuture sendMessage(byte[] message, int compressFlag) {
        ChannelFuture checkResult = preCheck();
        if (!checkResult.isSuccess()) {
            return checkResult;
        }

        final int messageSize = message.length;
        onSendingBytes(messageSize);

        final DataQueueCommand cmd = DataQueueCommand.create(streamChannelFuture, message, false, compressFlag);
        return this.writeQueue.enqueueFuture(cmd, parent.eventLoop()).addListener(future -> {
            if (!future.isSuccess()) {
                rollbackSendingBytes(messageSize);
                cancelByLocal(TriRpcStatus.INTERNAL
                        .withDescription("Client write message failed")
                        .withCause(future.cause()));
                transportException(future.cause());
            } else {
                onSentBytes(messageSize);
            }
        });
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code numSentBytesQueued.addAndGet(numBytes)}。
     *
     * Called before bytes are sent to track pending bytes.
     *
     * @param numBytes the number of bytes about to be sent
     */
    protected void onSendingBytes(int numBytes) {
        numSentBytesQueued.addAndGet(numBytes);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code numSentBytesQueued.addAndGet(-numBytes)}。
     *
     * Called when sending fails to rollback the pending bytes count.
     *
     * @param numBytes the number of bytes to rollback
     */
    protected void rollbackSendingBytes(int numBytes) {
        numSentBytesQueued.addAndGet(-numBytes);
    }

    /**
     * 相关处理委托给 {@code numSentBytesQueued.getAndAdd}。
     *
     * Called when bytes have been successfully sent to the remote endpoint.
     *
     * @param numBytes the number of bytes that were sent
     */
    protected void onSentBytes(int numBytes) {
        long oldValue = numSentBytesQueued.getAndAdd(-numBytes);
        long newValue = oldValue - numBytes;
        // Trigger onReady when transitioning from "not ready" to "ready"
        if (oldValue >= ON_READY_THRESHOLD && newValue < ON_READY_THRESHOLD) {
            listener.onReady();
        }
    }

    /**
     * 结果取自 {@code numSentBytesQueued.get()}。
     *
     * Returns the number of bytes currently queued for sending.
     * Visible for testing.
     */
    protected long getNumSentBytesQueued() {
        return numSentBytesQueued.get();
    }

    /**
     * 内部调用 {@link #isThreadlessShutdown}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.Stream#request
     */
    @Override
    public void request(int n) {
        if (!isThreadlessShutdown()) {
            executor.execute(() -> {
                if (deframer != null && !cleanupOnly) {
                    deframer.request(n);
                }
            });
        }
    }

    /**
     * {@code !checkResult.isSuccess()} 成立时返回 {@code checkResult}。
     * 内部调用 {@link #preCheck}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.ClientStream#halfClose
     */
    @Override
    public ChannelFuture halfClose() {
        ChannelFuture checkResult = preCheck();
        if (!checkResult.isSuccess()) {
            return checkResult;
        }
        final EndStreamQueueCommand cmd = EndStreamQueueCommand.create(streamChannelFuture);
        return this.writeQueue.enqueueFuture(cmd, parent.eventLoop()).addListener(future -> {
            if (future.isSuccess()) {
                halfClosed = true;
            }
        });
    }

    /**
     * 相关处理委托给 {@code parent.newFailedFuture}。
     */
    private ChannelFuture preCheck() {
        if (rst) {
            return parent.newFailedFuture(new IOException("stream channel has reset"));
        }
        return parent.newSucceededFuture();
    }

    /**
     * 新建并返回 {@code ClientTransportListener}。
     *
     * @return transport listener
     */
    protected H2TransportListener createTransportListener() {
        return new ClientTransportListener();
    }

    /**
     * 实现 {@code consumeBytes} 时以数量字节数据为输入。
     *
     * Consume bytes for flow control. This method is called after bytes are read from the stream.
     * It triggers WINDOW_UPDATE frames to allow more data from the remote peer.
     * Subclasses can override this method to provide protocol-specific flow control.
     *
     * @param numBytes the number of bytes consumed
     */
    protected abstract void consumeBytes(int numBytes);

    /**
     * 通道为空时返回 {@code false}。相关处理委托给 {@code streamChannelFuture.getNow}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.stream.Stream#isReady
     */
    @Override
    public boolean isReady() {
        Channel channel = streamChannelFuture.getNow();
        if (channel == null) {
            return false;
        }
        return numSentBytesQueued.get() < ON_READY_THRESHOLD;
    }

    /**
     * 内部调用 {@link #isReady}。
     *
     * Called when the channel writability changes.
     */
    protected void onWritabilityChanged() {
        if (isReady()) {
            listener.onReady();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listener.onReady()}。
     *
     * Called by InitOnReadyQueueCommand to trigger the initial onReady notification.
     */
    public void triggerInitialOnReady() {
        listener.onReady();
    }

    /**
     * Triple 协议调用中的监听器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.transport.AbstractH2TransportListener} 的约定。
     */
    class ClientTransportListener extends AbstractH2TransportListener implements H2TransportListener {

        /** 传输错误。由 {@link #onHeaderReceived} 更新的状态。 */
        private TriRpcStatus transportError;

        private DeCompressor decompressor;

        /** 由 {@link #onHeaderReceived} 更新的状态。 */
        private boolean headerReceived;

        /** 由 {@link #onTrailersReceived} 更新的状态。 */
        private Http2Headers trailers;

        /**
         * 内部调用 {@link #finishProcess}。
         *
         * @param status 状态
         */
        void handleH2TransportError(TriRpcStatus status) {
            disposeDeframer();
            writeQueue.enqueue(CancelQueueCommand.createCommand(streamChannelFuture, Http2Error.NO_ERROR));
            rst = true;
            finishProcess(status, null, false);
        }

        /**
         * 内部调用 {@link #getStatusFromTrailers}。
         *
         * @param status 状态
         */
        void finishProcess(TriRpcStatus status, Http2Headers trailers, boolean isReturnTriException) {
            final Map<CharSequence, String> reserved = filterReservedHeaders(trailers);
            final Map<String, Object> attachments =
                    headersToMap(trailers, () -> reserved.get(TripleHeaderEnum.TRI_HEADER_CONVERT.getKey()));
            final TriRpcStatus detailStatus;
            final TriRpcStatus statusFromTrailers = getStatusFromTrailers(reserved);
            if (statusFromTrailers != null) {
                detailStatus = statusFromTrailers;
            } else {
                detailStatus = status;
            }
            listener.onComplete(detailStatus, attachments, reserved, isReturnTriException);
        }

        /**
         * 校验首部状态。
         * HTTP状态为空时返回 {@code TriRpcStatus.INTERNAL.withDescription("Missing HTTP status code")}。
         *
         * @param headers 首部集合
         */
        private TriRpcStatus validateHeaderStatus(Http2Headers headers) {
            Integer httpStatus = headers.status() == null
                    ? null
                    : Integer.parseInt(headers.status().toString());
            if (httpStatus == null) {
                return TriRpcStatus.INTERNAL.withDescription("Missing HTTP status code");
            }
            final CharSequence contentType = headers.get(HttpHeaderNames.CONTENT_TYPE.getKey());
            if (contentType == null || !GrpcUtils.isGrpcRequest(contentType.toString())) {
                return TriRpcStatus.fromCode(TriRpcStatus.httpStatusToGrpcCode(httpStatus))
                        .withDescription("HTTP status: " + httpStatus + ", invalid content-type: " + contentType);
            }
            return null;
        }

        /**
         * 其中校验首部状态的步骤交给 {@link #validateHeaderStatus}。
         *
         * @param headers 首部集合
         */
        void onHeaderReceived(Http2Headers headers) {
            if (transportError != null) {
                transportError.appendDescription("headers:" + headers);
                return;
            }
            if (headerReceived) {
                transportError = TriRpcStatus.INTERNAL.withDescription("Received headers twice");
                return;
            }
            Integer httpStatus = headers.status() == null
                    ? null
                    : Integer.parseInt(headers.status().toString());

            if (httpStatus != null && Integer.parseInt(httpStatus.toString()) > 100 && httpStatus < 200) {
                // ignored
                return;
            }
            headerReceived = true;
            transportError = validateHeaderStatus(headers);

            // todo support full payload compressor
            CharSequence messageEncoding = headers.get(TripleHeaderEnum.GRPC_ENCODING.getKey());
            CharSequence triExceptionCode = headers.get(TripleHeaderEnum.TRI_EXCEPTION_CODE.getKey());
            if (triExceptionCode != null) {
                Integer triExceptionCodeNum = Integer.parseInt(triExceptionCode.toString());
                if (!(triExceptionCodeNum.equals(CommonConstants.TRI_EXCEPTION_CODE_NOT_EXISTS))) {
                    isReturnTriException = true;
                }
            }
            if (null != messageEncoding) {
                String compressorStr = messageEncoding.toString();
                if (!Identity.IDENTITY.getMessageEncoding().equals(compressorStr)) {
                    DeCompressor compressor = DeCompressor.getCompressor(frameworkModel, compressorStr);
                    if (null == compressor) {
                        throw TriRpcStatus.UNIMPLEMENTED
                                .withDescription(String.format("Grpc-encoding '%s' is not supported", compressorStr))
                                .asException();
                    } else {
                        decompressor = compressor;
                    }
                }
            }
            StreamingDecoder.FragmentListener fragmentListener = new StreamingDecoder.FragmentListener() {

                @Override
                public void bytesRead(int numBytes) {
                    consumeBytes(numBytes);
                }

                @Override
                public void onFragmentMessage(InputStream rawMessage, int messageLength) {
                    AbstractTripleClientStream.this.listener.onMessage(rawMessage, messageLength, isReturnTriException);
                }

                @Override
                public void onClose() {
                    finishProcess(statusFromTrailers(trailers), trailers, isReturnTriException);
                }
            };
            GrpcStreamingDecoder grpcDecoder = new GrpcStreamingDecoder();
            grpcDecoder.setDeCompressor(decompressor);
            grpcDecoder.setFragmentListener(fragmentListener);
            deframer = grpcDecoder;
            AbstractTripleClientStream.this.listener.onStart();
        }

        /**
         * 其中校验首部状态的步骤交给 {@link #validateHeaderStatus}。
         */
        void onTrailersReceived(Http2Headers trailers) {
            inboundClosed = true;
            if (transportError == null && !headerReceived) {
                transportError = validateHeaderStatus(trailers);
            }
            if (transportError != null) {
                transportError = transportError.appendDescription("trailers: " + trailers);
                disposeDeframer();
                finishProcess(transportError, trailers, false);
                return;
            }
            this.trailers = trailers;
            if (deframer == null) {
                finishProcess(statusFromTrailers(trailers), trailers, false);
            } else {
                deframer.close();
            }
        }

        /**
         * 相关处理委托给 {@code TriRpcStatus.decodeMessage}。
         *
         * Extract the response status from trailers.
         */
        private TriRpcStatus statusFromTrailers(Http2Headers trailers) {
            final Integer intStatus = trailers.getInt(TripleHeaderEnum.STATUS_KEY.getKey());
            TriRpcStatus status = intStatus == null ? null : TriRpcStatus.fromCode(intStatus);
            if (status != null) {
                final CharSequence message = trailers.get(TripleHeaderEnum.MESSAGE_KEY.getKey());
                if (message != null) {
                    final String description = TriRpcStatus.decodeMessage(message.toString());
                    status = status.withDescription(description);
                }
                return status;
            }
            // No status; something is broken. Try to provide a rational error.
            if (headerReceived) {
                return TriRpcStatus.UNKNOWN.withDescription("missing GRPC status in response");
            }
            Integer httpStatus = trailers.status() == null
                    ? null
                    : Integer.parseInt(trailers.status().toString());
            if (httpStatus != null) {
                status = TriRpcStatus.fromCode(TriRpcStatus.httpStatusToGrpcCode(httpStatus));
            } else {
                status = TriRpcStatus.INTERNAL.withDescription("missing HTTP status code");
            }
            return status.appendDescription("missing GRPC status, inferred error from HTTP status code");
        }

        /**
         * {@code null == metadata} 成立时返回 {@code null}。
         * 内部调用 {@link #tranFromStatusDetails}。
         *
         * @param metadata 元数据
         */
        private TriRpcStatus getStatusFromTrailers(Map<CharSequence, String> metadata) {
            if (null == metadata) {
                return null;
            }
            if (!getGrpcStatusDetailEnabled()) {
                return null;
            }
            // second get status detail
            if (!metadata.containsKey(TripleHeaderEnum.STATUS_DETAIL_KEY.getKey())) {
                return null;
            }
            final String raw = (metadata.remove(TripleHeaderEnum.STATUS_DETAIL_KEY.getKey()));
            byte[] statusDetailBin = StreamUtils.decodeASCIIByte(raw);
            ClassLoader tccl = Thread.currentThread().getContextClassLoader();
            try {
                final Status statusDetail = Status.parseFrom(statusDetailBin);
                List<Any> detailList = statusDetail.getDetailsList();
                Map<Class<?>, Object> classObjectMap = tranFromStatusDetails(detailList);

                // google.rpc.Status carries the message unencoded, so prefer the percent-encoded grpc-message.
                // Dubbo 3.0 to 3.2 providers wrote the same percent-encoded text into both.
                String message = metadata.get(TripleHeaderEnum.MESSAGE_KEY.getKey());
                if (message == null) {
                    message = statusDetail.getMessage();
                }
                // get common exception from DebugInfo
                TriRpcStatus status = TriRpcStatus.fromCode(statusDetail.getCode())
                        .withDescription(TriRpcStatus.decodeMessage(message));
                DebugInfo debugInfo = (DebugInfo) classObjectMap.get(DebugInfo.class);
                if (debugInfo != null) {
                    String msg = ExceptionUtils.getStackFrameString(debugInfo.getStackEntriesList());
                    status = status.appendDescription(msg);
                }
                return status;
            } catch (IOException ioException) {
                return null;
            } finally {
                ClassLoadUtil.switchContextLoader(tccl);
            }
        }

        /**
         * 通过 {@code map} 保留先前已登记的值。
         */
        private Map<Class<?>, Object> tranFromStatusDetails(List<Any> detailList) {
            Map<Class<?>, Object> map = new HashMap<>(detailList.size());
            try {
                for (Any any : detailList) {
                    if (any.is(ErrorInfo.class)) {
                        ErrorInfo errorInfo = any.unpack(ErrorInfo.class);
                        map.putIfAbsent(ErrorInfo.class, errorInfo);
                    } else if (any.is(DebugInfo.class)) {
                        DebugInfo debugInfo = any.unpack(DebugInfo.class);
                        map.putIfAbsent(DebugInfo.class, debugInfo);
                    }
                    // support others type but now only support this
                }
            } catch (Throwable t) {
                LOGGER.error(PROTOCOL_FAILED_RESPONSE, "", "", "tran from grpc-status-details error", t);
            }
            return map;
        }

        /**
         * 处理首部。{@code isThreadlessShutdown()} 成立时直接结束处理。
         *
         * @param headers 首部集合
         * @see org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener#onHeader
         */
        @Override
        public void onHeader(Http2Headers headers, boolean endStream) {
            if (isThreadlessShutdown()) {
                return;
            }
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("endStream: {} HEADERS: {}", endStream, headers);
            }
            executor.execute(() -> {
                if (inboundClosed || cleanupOnly) {
                    return;
                }
                if (endStream) {
                    if (!halfClosed) {
                        Channel channel = streamChannelFuture.getNow();
                        if (channel.isActive() && !rst) {
                            writeQueue.enqueue(
                                    CancelQueueCommand.createCommand(streamChannelFuture, Http2Error.CANCEL));
                            rst = true;
                        }
                    }
                    onTrailersReceived(headers);
                } else {
                    onHeaderReceived(headers);
                }
            });
        }

        /**
         * 处理数据。相关处理委托给 {@code ReferenceCountUtil.release}。
         *
         * @param data 数据
         * @see org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener#onData
         */
        @Override
        public void onData(ByteBuf data, boolean endStream) {
            if (isThreadlessShutdown()) {
                ReferenceCountUtil.release(data);
                return;
            }
            if (LOGGER.isDebugEnabled()) {
                LOGGER.debug("endStream: {} DATA: {}", endStream, data.toString(StandardCharsets.UTF_8));
            }
            try {
                executor.execute(() -> doOnData(data, endStream));
            } catch (Throwable t) {
                // Tasks will be rejected when the thread pool is closed or full,
                // ByteBuf needs to be released to avoid out of heap memory leakage.
                // For example, ThreadLessExecutor will be shutdown when request timeout {@link AsyncRpcResult}
                ReferenceCountUtil.release(data);
                LOGGER.error(PROTOCOL_FAILED_RESPONSE, "", "", "submit onData task failed", t);
            }
        }

        /**
         * 处理数据。内部调用 {@link #handleH2TransportError}。
         *
         * @param data 数据
         */
        private void doOnData(ByteBuf data, boolean endStream) {
            if (inboundClosed || cleanupOnly) {
                ReferenceCountUtil.release(data);
                return;
            }
            if (transportError != null) {
                transportError.appendDescription("Data:" + data.toString(StandardCharsets.UTF_8));
                ReferenceCountUtil.release(data);
                if (transportError.description.length() > 512 || endStream) {
                    handleH2TransportError(transportError);
                }
                return;
            }
            if (!headerReceived) {
                ReferenceCountUtil.release(data);
                handleH2TransportError(TriRpcStatus.INTERNAL.withDescription("headers not received before payload"));
                return;
            }
            // Use ByteBufInputStream to adapt ByteBuf to InputStream
            // The second parameter 'true' means release ByteBuf after reading
            deframer.decode(new ByteBufInputStream(data, true));
        }

        /**
         * {@code isThreadlessShutdown()} 成立时直接结束处理。相关处理委托给 {@code executor.execute}。
         *
         * @param errorCode 错误代码
         * @see org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener#cancelByRemote
         */
        @Override
        public void cancelByRemote(long errorCode) {
            if (isThreadlessShutdown()) {
                return;
            }
            executor.execute(() -> {
                if (inboundClosed || cleanupOnly) {
                    return;
                }
                disposeDeframer();
                transportError =
                        TriRpcStatus.CANCELLED.withDescription("Canceled by remote peer, errorCode=" + errorCode);
                finishProcess(transportError, null, false);
            });
        }

        /**
         * 处理关闭。{@code isThreadlessShutdown()} 成立时直接结束处理。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener#onClose
         */
        @Override
        public void onClose() {
            if (isThreadlessShutdown()) {
                return;
            }
            executor.execute(() -> {
                if (inboundClosed || cleanupOnly) {
                    return;
                }
                disposeDeframer();
                listener.onClose();
            });
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code AbstractTripleClientStream.this.onWritabilityChanged()}。
         *
         * @see org.apache.dubbo.rpc.protocol.tri.transport.H2TransportListener#onWritabilityChanged
         */
        @Override
        public void onWritabilityChanged() {
            AbstractTripleClientStream.this.onWritabilityChanged();
        }
    }
}
