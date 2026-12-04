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
public interface ListeningDecoder {

    /**
     * 实现 {@code decode} 时以输入流为输入。
     *
     * @param inputStream 输入流
     */
    void decode(InputStream inputStream) throws DecodeException;

    void close();

    /**
     * 设置监听器。
     *
     * @param listener 监听器
     */
    void setListener(Listener listener);

    /**
     * HTTP 消息与传输的接口。调用方可通过 {@code onMessage} 使用这一契约。
     */
    interface Listener {

        /**
         * 处理消息。
         *
         * call on decode finish
         * @param message decoded object
         */
        void onMessage(Object message);

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        default void onClose() {}
    }
}
