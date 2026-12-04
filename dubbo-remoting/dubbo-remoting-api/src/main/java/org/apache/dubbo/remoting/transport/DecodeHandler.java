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
package org.apache.dubbo.remoting.transport;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Decodeable;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_FAILED_DECODE;

/**
 * 检查收到的消息及其负载是否需要延迟解码，完成后再把消息交给后继处理器。
 */
public class DecodeHandler extends AbstractChannelHandlerDelegate {

    /** 记录 DecodeHandler 的运行日志。 */
    private static final ErrorTypeAwareLogger log = LoggerFactory.getErrorTypeAwareLogger(DecodeHandler.class);

    /**
     * 将 {@code handler} 传给父类构造器。
     *
     * @param handler 处理器
     */
    public DecodeHandler(ChannelHandler handler) {
        super(handler);
    }

    /**
     * 内部调用 {@link #decode}。
     *
     * @param channel 通道
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        if (message instanceof Decodeable) {
            decode(message);
        }

        if (message instanceof Request) {
            decode(((Request) message).getData());
        }

        if (message instanceof Response) {
            decode(((Response) message).getResult());
        }

        handler.received(channel, message);
    }

    /**
     * {@code !(message instanceof Decodeable)} 成立时直接结束处理。
     * 相关处理委托给 {@code e.getMessage}。
     *
     * @param message 消息
     */
    private void decode(Object message) {
        if (!(message instanceof Decodeable)) {
            return;
        }

        try {
            ((Decodeable) message).decode();
            if (log.isDebugEnabled()) {
                log.debug("Decode decodeable message " + message.getClass().getName());
            }
        } catch (Throwable e) {
            if (log.isWarnEnabled()) {
                log.warn(TRANSPORT_FAILED_DECODE, "", "", "Call Decodeable.decode failed: " + e.getMessage(), e);
            }
        }
    }
}
