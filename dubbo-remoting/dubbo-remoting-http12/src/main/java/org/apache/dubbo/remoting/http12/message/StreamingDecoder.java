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

import org.apache.dubbo.remoting.http12.exception.DecodeException;

import java.io.InputStream;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code decode} 参与处理。
 */
public interface StreamingDecoder {

    /**
     * 实现 {@code request} 时以{@code numMessages}为输入。
     */
    void request(int numMessages);

    /**
     * 实现 {@code decode} 时以输入流为输入。
     *
     * @param inputStream 输入流
     */
    void decode(InputStream inputStream) throws DecodeException;

    void close();

    /**
     * 处理流关闭标志。
     */
    void onStreamClosed();

    /**
     * 实现 {@code setFragmentListener} 时以监听器为输入。
     *
     * @param listener 监听器
     */
    void setFragmentListener(FragmentListener listener);

    /**
     * HTTP 消息与传输的接口。调用方可通过 {@code bytesRead} 使用这一契约。
     */
    interface FragmentListener {

        /**
         * 实现 {@code bytesRead} 时以数量字节数据为输入。
         *
         * Called when the given number of bytes has been read from the input source of the deframer.
         * This is typically used to indicate to the underlying transport that more data can be
         * accepted.
         *
         * @param numBytes 数量字节数据
         */
        void bytesRead(int numBytes);

        /**
         * 实现 {@code onFragmentMessage} 时以原始内容消息、消息长度为输入。
         *
         * Called when a complete message fragment is received.
         *
         * @param rawMessage raw message as InputStream
         * @param messageLength the length of the message payload in bytes
         */
        void onFragmentMessage(InputStream rawMessage, int messageLength);

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        default void onClose() {}
    }

    /**
     * HTTP 消息与传输中的监听器。
     * 承接 {@link org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener} 的约定。
     */
    final class NoopFragmentListener implements FragmentListener {

        static final FragmentListener NOOP = new NoopFragmentListener();

        private NoopFragmentListener() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param numBytes 数量字节数据
         * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener#bytesRead
         */
        @Override
        public void bytesRead(int numBytes) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param rawMessage 原始内容消息
         * @param messageLength 消息长度
         * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder.FragmentListener#onFragmentMessage
         */
        @Override
        public void onFragmentMessage(InputStream rawMessage, int messageLength) {}
    }
}
