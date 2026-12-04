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
package org.apache.dubbo.rpc.protocol.tri.websocket;

import org.apache.dubbo.remoting.http12.h2.Http2InputMessage;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessageFrame;
import org.apache.dubbo.remoting.websocket.FinalFragmentByteArrayInputStream;
import org.apache.dubbo.remoting.websocket.WebSocketTransportListener;

import javax.websocket.MessageHandler;

import java.nio.ByteBuffer;

/**
 * Triple 协议调用中的处理器。内部持有 {@code webSocketTransportListener}。
 */
public class TripleBinaryMessageHandler implements MessageHandler.Partial<ByteBuffer> {

    /** 在 {@link #onMessage} 中通过 {@code onData} 访问的 {@code WebSocketTransportListener}。 */
    private final WebSocketTransportListener webSocketTransportListener;

    /**
     * 构造时保存{@code webSocketTransportListener}。
     */
    public TripleBinaryMessageHandler(WebSocketTransportListener webSocketTransportListener) {
        this.webSocketTransportListener = webSocketTransportListener;
    }

    /**
     * 处理消息。相关处理委托给 {@code messagePart.array}。
     *
     * @param last 末项
     */
    @Override
    public void onMessage(ByteBuffer messagePart, boolean last) {
        Http2InputMessage http2InputMessage =
                new Http2InputMessageFrame(new FinalFragmentByteArrayInputStream(messagePart.array(), last), false);
        webSocketTransportListener.onData(http2InputMessage);
    }
}
