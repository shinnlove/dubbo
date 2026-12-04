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

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.remoting.http12.CompositeInputStream;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.rpc.Constants;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * HTTP 消息与传输中的解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.StreamingDecoder} 的约定。
 */
public class LengthFieldStreamingDecoder implements StreamingDecoder {

    private long pendingDeliveries;

    /** 由 {@link #deliver} 更新的状态。 */
    private boolean inDelivery = false;

    /** 由 {@link #close} 更新的状态。 */
    private boolean closing;

    /** 关闭标志。由 {@link #doClose} 更新，{@link #isClosed} 读取。 */
    private boolean closed;

    /** 状态。由 {@link #processHeader} 更新的状态。 */
    private DecodeState state = DecodeState.HEADER;

    /** 由 {@link #doClose} 关闭的{@code CompositeInputStream}。 */
    private final CompositeInputStream accumulate = new CompositeInputStream();

    /** 监听器。由 {@link #setFragmentListener} 更新的状态。 */
    private FragmentListener listener;

    /** 长度字段偏移量。 */
    private final int lengthFieldOffset;

    /** 长度字段长度。 */
    private final int lengthFieldLength;

    /** 最大值消息大小。 */
    private final int maxMessageSize;

    /** 必填标志长度。由 {@link #processHeader} 更新的状态。 */
    private int requiredLength;

    /**
     * 沿用本类的构造流程，以 {@code 4} 作为委托参数。
     */
    public LengthFieldStreamingDecoder() {
        this(4);
    }

    /**
     * 沿用本类的构造流程，以 {@code 0, lengthFieldLength} 作为委托参数。
     *
     * @param lengthFieldLength 长度字段长度
     */
    public LengthFieldStreamingDecoder(int lengthFieldLength) {
        this(0, lengthFieldLength);
    }

    /**
     * 构造时保存长度字段偏移量、长度字段长度。
     *
     * @param lengthFieldOffset 长度字段偏移量
     * @param lengthFieldLength 长度字段长度
     */
    public LengthFieldStreamingDecoder(int lengthFieldOffset, int lengthFieldLength) {
        this.lengthFieldOffset = lengthFieldOffset;
        this.lengthFieldLength = lengthFieldLength;
        this.requiredLength = lengthFieldOffset + lengthFieldLength;
        Configuration conf = ConfigurationUtils.getEnvConfiguration(ApplicationModel.defaultModel());
        this.maxMessageSize = conf.getInt(Constants.H2_SETTINGS_MAX_MESSAGE_SIZE, 50 * 1024 * 1024);
    }

    /**
     * 内部调用 {@link #deliver}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#decode
     */
    @Override
    public final void decode(InputStream inputStream) throws DecodeException {
        if (closing || closed) {
            try {
                inputStream.close();
            } catch (IOException e) {
                throw new DecodeException(e);
            }
            return;
        }
        accumulate.addInputStream(inputStream);
        deliver();
    }

    /**
     * {@code isClosed()} 成立时直接结束处理。其中判断关闭条件是否成立的步骤交给 {@link #isClosed}。
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#request
     */
    @Override
    public final void request(int numMessages) {
        if (isClosed()) {
            return;
        }
        pendingDeliveries += numMessages;
        deliver();
    }

    /**
     * {@code isClosed()} 成立时直接结束处理。其中判断关闭条件是否成立的步骤交给 {@link #isClosed}。
     *
     * Marks the decoder for closing. The decoder will actually close when all
     * requested messages have been delivered and no more data is available (stalled).
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#close
     */
    @Override
    public final void close() {
        if (isClosed()) {
            return;
        }
        if (isStalled()) {
            // No more data available, close immediately
            doClose();
            return;
        }
        // Mark for closing, will close when stalled
        closing = true;
        deliver();
    }

    /**
     * {@code closed} 成立时直接结束处理。执行期间关闭 {@code accumulate}。
     *
     * Actually close the decoder and notify the listener.
     */
    private void doClose() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            accumulate.close();
        } catch (IOException e) {
            // ignore
        }
        if (listener != null) {
            listener.onClose();
        }
    }

    /**
     * 读取关闭标志。
     *
     * Returns true if the decoder has been closed.
     *
     * @return 条件是否成立
     */
    private boolean isClosed() {
        return closed;
    }

    /**
     * 处理流关闭标志。{@code closed} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#onStreamClosed
     */
    @Override
    public final void onStreamClosed() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            accumulate.close();
        } catch (IOException e) {
            throw new DecodeException(e);
        }
    }

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#setFragmentListener
     */
    @Override
    public final void setFragmentListener(FragmentListener listener) {
        this.listener = listener;
    }

    /**
     * {@code inDelivery} 成立时直接结束处理。内部调用 {@link #hasEnoughBytes}。
     */
    private void deliver() {
        // We can have reentrancy here when using a direct executor, triggered by calls to
        // request more messages. This is safe as we simply loop until pendingDelivers = 0
        if (inDelivery) {
            return;
        }
        if (closed) {
            return;
        }
        inDelivery = true;
        try {
            // Process the uncompressed bytes.
            while (pendingDeliveries > 0 && hasEnoughBytes()) {
                switch (state) {
                    case HEADER:
                        processHeader();
                        break;
                    case PAYLOAD:
                        // Read the body and deliver the message.
                        processBody();

                        // Since we've delivered a message, decrement the number of pending
                        // deliveries remaining.
                        pendingDeliveries--;
                        break;
                    default:
                        throw new AssertionError("Invalid state: " + state);
                }
            }
            // only close when stalled (no more data available).
            // This ensures that when disableAutoRequest() is used and more messages are
            // still buffered, the stream won't close prematurely. The application needs
            // to call request() to receive remaining messages.
            if (closing && isStalled()) {
                doClose();
            }
        } catch (IOException e) {
            throw new DecodeException(e);
        } finally {
            inDelivery = false;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code accumulate.available() == 0}。
     *
     * Returns true if there's no more data available to process.
     *
     * @return 条件是否成立
     */
    private boolean isStalled() {
        return accumulate.available() == 0;
    }

    /**
     * 处理首部。{@code requiredLength < 0} 成立时抛出 {@code RpcException}。
     */
    private void processHeader() throws IOException {
        byte[] offsetData = new byte[lengthFieldOffset];
        int ignore = accumulate.read(offsetData);
        processOffset(new ByteArrayInputStream(offsetData), lengthFieldOffset);
        byte[] lengthBytes = new byte[lengthFieldLength];
        ignore = accumulate.read(lengthBytes);
        requiredLength = bytesToInt(lengthBytes);

        // Validate bounds
        if (requiredLength < 0) {
            throw new RpcException("Invalid message length: " + requiredLength);
        }
        if (requiredLength > maxMessageSize) {
            throw new RpcException(String.format("Message size %d exceeds limit %d", requiredLength, maxMessageSize));
        }

        // Continue reading the frame body.
        state = DecodeState.PAYLOAD;
    }

    /**
     * 处理偏移量。具体调用 {@code skipOffset(inputStream, lengthFieldOffset)}。
     *
     * @param inputStream 输入流
     * @param lengthFieldOffset 长度字段偏移量
     */
    protected void processOffset(InputStream inputStream, int lengthFieldOffset) throws IOException {
        // default skip offset
        skipOffset(inputStream, lengthFieldOffset);
    }

    /**
     * {@code lengthFieldOffset != 0} 成立时直接结束处理。相关处理委托给 {@code inputStream.read}。
     *
     * @param inputStream 输入流
     * @param lengthFieldOffset 长度字段偏移量
     */
    private void skipOffset(InputStream inputStream, int lengthFieldOffset) throws IOException {
        if (lengthFieldOffset != 0) {
            return;
        }
        int ignore = inputStream.read(new byte[lengthFieldOffset]);
    }

    /**
     * 处理消息体。其中读取消息流的步骤交给 {@link #readMessageStream}。
     */
    private void processBody() throws IOException {
        // Calculate total bytes read: header (offset + length field) + payload
        int totalBytesRead = lengthFieldOffset + lengthFieldLength + requiredLength;

        MessageStream messageStream;
        try {
            messageStream = readMessageStream(accumulate, requiredLength);
        } finally {
            // Notify listener about bytes read for flow control immediately after reading bytes
            // This must be in finally block to ensure flow control works even if reading fails
            // Following gRPC's pattern: bytesRead is called as soon as bytes are consumed from input
            listener.bytesRead(totalBytesRead);
        }

        invokeListener(messageStream.inputStream, messageStream.length);

        // Done with this frame, begin processing the next header.
        state = DecodeState.HEADER;
        requiredLength = lengthFieldOffset + lengthFieldLength;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.listener.onFragmentMessage(inputStream, messageLength)}。
     *
     * @param inputStream 输入流
     * @param messageLength 消息长度
     */
    public void invokeListener(InputStream inputStream, int messageLength) {
        this.listener.onFragmentMessage(inputStream, messageLength);
    }

    /**
     * 读取消息流。
     *
     * Read message from the input stream and return it as a MessageStream.
     *
     * @param inputStream 输入流
     * @param length 长度
     */
    protected MessageStream readMessageStream(InputStream inputStream, int length) throws IOException {
        InputStream boundedStream = new BoundedInputStream(inputStream, length);
        return new MessageStream(boundedStream, length);
    }

    /**
     * 读取原始内容消息。相关处理委托给 {@code inputStream.read}。
     *
     * @param inputStream 输入流
     * @param length 长度
     */
    protected byte[] readRawMessage(InputStream inputStream, int length) throws IOException {
        byte[] data = new byte[length];
        inputStream.read(data, 0, length);
        return data;
    }

    /**
     * 保存HTTP 消息与传输所需的输入流、长度。
     */
    protected static class MessageStream {

        /** 输入流。 */
        public final InputStream inputStream;

        /** 长度。 */
        public final int length;

        /**
         * 构造时保存输入流、长度。
         *
         * @param inputStream 输入流
         * @param length 长度
         */
        public MessageStream(InputStream inputStream, int length) {
            this.inputStream = inputStream;
            this.length = length;
        }
    }

    /**
     * HTTP 消息与传输中的 {@code BoundedInputStream}。
     * 承接 {@code BufferedInputStream} 的约定。主要处理入口为 {@code read}。
     *
     * A bounded InputStream that reads at most 'limit' bytes from the source stream.
     * Extends BufferedInputStream to support mark/reset, which is required by
     * deserializers like Hessian2.
     */
    private static class BoundedInputStream extends BufferedInputStream {

        /** 上限。 */
        private final int limit;

        /** 由 {@link #reset} 更新的状态。 */
        private int remaining;

        /** 由 {@link #mark} 更新的状态。 */
        private int markedRemaining;

        /**
         * 构造时保存上限、{@code remaining}、{@code markedRemaining}。
         *
         * @param source 来源
         * @param limit 上限
         */
        public BoundedInputStream(InputStream source, int limit) {
            super(source, Math.max(1, limit));
            this.limit = limit;
            this.remaining = limit;
            this.markedRemaining = limit;
        }

        /**
         * {@code remaining <= 0} 成立时返回 {@code -1}。相关处理委托给 {@code super.read}。
         */
        @Override
        public synchronized int read() throws IOException {
            if (remaining <= 0) {
                return -1;
            }
            int result = super.read();
            if (result != -1) {
                remaining--;
            }
            return result;
        }

        /**
         * {@code remaining <= 0} 成立时返回 {@code -1}。相关处理委托给 {@code super.read}。
         */
        @Override
        public synchronized int read(byte[] b, int off, int len) throws IOException {
            if (remaining <= 0) {
                return -1;
            }
            int toRead = Math.min(len, remaining);
            int result = super.read(b, off, toRead);
            if (result > 0) {
                remaining -= result;
            }
            return result;
        }

        /**
         * 结果取自 {@code Math.min(super.available(), remaining)}。
         */
        @Override
        public synchronized int available() throws IOException {
            return Math.min(super.available(), remaining);
        }

        /**
         * 将 {@code remaining} 保存到字段 {@code markedRemaining}。
         */
        @Override
        public synchronized void mark(int readlimit) {
            // Force readlimit to be at least the remaining message length.
            // This ensures mark is always valid within the bounded stream,
            // regardless of what readlimit is passed by the deserializer (e.g., Hessian2).
            super.mark(Math.max(readlimit, limit));
            markedRemaining = remaining;
        }

        /**
         * 将 {@code markedRemaining} 保存到字段 {@code remaining}。
         */
        @Override
        public synchronized void reset() throws IOException {
            super.reset();
            // Restore the remaining count to the value at mark time
            remaining = markedRemaining;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code requiredLength - accumulate.available() <= 0}。
     *
     * @return 条件是否成立
     */
    private boolean hasEnoughBytes() {
        return requiredLength - accumulate.available() <= 0;
    }

    protected static int bytesToInt(byte[] bytes) {
        return ((bytes[0] & 0xFF) << 24) | ((bytes[1] & 0xFF) << 16) | ((bytes[2] & 0xFF) << 8) | (bytes[3]) & 0xFF;
    }

    /**
     * HTTP 消息与传输使用的枚举。可选值包括 {@code HEADER}、{@code PAYLOAD}。
     */
    private enum DecodeState {
        HEADER,
        PAYLOAD
    }
}
