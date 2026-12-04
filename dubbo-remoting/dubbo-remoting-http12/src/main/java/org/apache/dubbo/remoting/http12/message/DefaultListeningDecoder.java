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

import java.io.InputStream;

/**
 * HTTP 消息与传输中的解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.ListeningDecoder} 的约定。
 */
public class DefaultListeningDecoder implements ListeningDecoder {

    /** HTTP消息解码器。 */
    private final HttpMessageDecoder httpMessageDecoder;

    /** 目标类型集合。 */
    private final Class<?>[] targetTypes;

    /** 监听器。由 {@link #setListener} 更新的状态。 */
    private Listener listener;

    /**
     * 构造时保存HTTP消息解码器、目标类型集合。
     *
     * @param httpMessageDecoder HTTP消息解码器
     * @param targetTypes 目标类型集合
     */
    public DefaultListeningDecoder(HttpMessageDecoder httpMessageDecoder, Class<?>[] targetTypes) {
        this.httpMessageDecoder = httpMessageDecoder;
        this.targetTypes = targetTypes;
    }

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.remoting.http12.message.ListeningDecoder#setListener
     */
    @Override
    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /**
     * 相关处理委托给 {@code this.httpMessageDecoder.decode}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.remoting.http12.message.ListeningDecoder#decode
     */
    @Override
    public void decode(InputStream inputStream) {
        Object[] decode = this.httpMessageDecoder.decode(inputStream, targetTypes);
        this.listener.onMessage(decode);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.listener.onClose()}。
     *
     * @see org.apache.dubbo.remoting.http12.message.ListeningDecoder#close
     */
    @Override
    public void close() {
        this.listener.onClose();
    }
}
