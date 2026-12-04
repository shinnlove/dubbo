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
package org.apache.dubbo.rpc.protocol.tri.h12;

import org.apache.dubbo.remoting.http12.message.ListeningDecoder;

import java.io.InputStream;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener} 的约定。
 */
public class DefaultHttpMessageListener implements HttpMessageListener {

    /** 由 {@link #setListeningDecoder} 更新的状态。 */
    private ListeningDecoder listeningDecoder;

    public DefaultHttpMessageListener() {}

    /**
     * 构造时保存{@code listeningDecoder}。
     */
    public DefaultHttpMessageListener(ListeningDecoder listeningDecoder) {
        this.listeningDecoder = listeningDecoder;
    }

    /**
     * 将 {@code listeningDecoder} 保存到字段 {@code listeningDecoder}。
     */
    public void setListeningDecoder(ListeningDecoder listeningDecoder) {
        this.listeningDecoder = listeningDecoder;
    }

    /**
     * 处理消息。具体调用 {@code listeningDecoder.decode(inputStream)}。
     *
     * @param inputStream 输入流
     * @see org.apache.dubbo.rpc.protocol.tri.h12.HttpMessageListener#onMessage
     */
    @Override
    public void onMessage(InputStream inputStream) {
        listeningDecoder.decode(inputStream);
    }
}
