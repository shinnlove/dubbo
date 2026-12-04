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

import org.apache.dubbo.remoting.http12.CompositeInputStream;
import org.apache.dubbo.remoting.http12.exception.DecodeException;

import java.io.IOException;
import java.io.InputStream;

/**
 * HTTP 消息与传输中的解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.StreamingDecoder} 的约定。
 */
public class DefaultStreamingDecoder implements StreamingDecoder {

    /** 关闭标志。由 {@link #onStreamClosed} 更新的状态。 */
    private boolean closed;

    /** 由 {@link #close} 关闭的{@code CompositeInputStream}。 */
    protected final CompositeInputStream accumulate = new CompositeInputStream();

    /** 监听器。由 {@link #setFragmentListener} 更新的状态。 */
    protected FragmentListener listener = NoopFragmentListener.NOOP;

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#request
     */
    @Override
    public void request(int numMessages) {
        // do nothing
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code accumulate.addInputStream}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#decode
     */
    @Override
    public void decode(InputStream inputStream) throws DecodeException {
        if (closed) {
            // ignored
            return;
        }
        accumulate.addInputStream(inputStream);
    }

    /**
     * 执行期间关闭 {@code accumulate}。
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#close
     */
    @Override
    public void close() {
        try {
            if (closed) {
                return;
            }
            closed = true;
            listener.onFragmentMessage(accumulate, accumulate.available());
            accumulate.close();
            listener.onClose();
        } catch (IOException e) {
            throw new DecodeException(e);
        }
    }

    /**
     * 处理流关闭标志。{@code closed} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.remoting.http12.message.StreamingDecoder#onStreamClosed
     */
    @Override
    public void onStreamClosed() {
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
    public void setFragmentListener(FragmentListener listener) {
        this.listener = listener;
    }
}
