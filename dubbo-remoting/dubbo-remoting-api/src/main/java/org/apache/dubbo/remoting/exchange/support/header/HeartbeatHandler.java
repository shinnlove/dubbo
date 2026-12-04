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
package org.apache.dubbo.remoting.exchange.support.header;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.HeartBeatRequest;
import org.apache.dubbo.remoting.exchange.HeartBeatResponse;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate;

import static org.apache.dubbo.common.constants.CommonConstants.HEARTBEAT_EVENT;

/**
 * 记录通道读写时间，直接消费已解码的心跳请求和响应。普通消息继续交给后继处理器，心跳无需进入业务服务。
 */
public class HeartbeatHandler extends AbstractChannelHandlerDelegate {

    /** 记录 HeartbeatHandler 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(HeartbeatHandler.class);

    /** 字符串常量，取值为 {@code "READ_TIMESTAMP"}。 */
    public static final String KEY_READ_TIMESTAMP = "READ_TIMESTAMP";

    /** 字符串常量，取值为 {@code "WRITE_TIMESTAMP"}。 */
    public static final String KEY_WRITE_TIMESTAMP = "WRITE_TIMESTAMP";

    /**
     * 将 {@code handler} 传给父类构造器。
     *
     * @param handler 处理器
     */
    public HeartbeatHandler(ChannelHandler handler) {
        super(handler);
    }

    /**
     * 其中设置读时间戳的步骤交给 {@link #setReadTimestamp}。
     *
     * @param channel 通道
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate#connected
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        setReadTimestamp(channel);
        setWriteTimestamp(channel);
        handler.connected(channel);
    }

    /**
     * 其中清除读时间戳的步骤交给 {@link #clearReadTimestamp}。
     *
     * @param channel 通道
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate#disconnected
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        clearReadTimestamp(channel);
        clearWriteTimestamp(channel);
        handler.disconnected(channel);
    }

    /**
     * 其中设置写时间戳的步骤交给 {@link #setWriteTimestamp}。
     *
     * @param channel 通道
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate#sent
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {
        setWriteTimestamp(channel);
        handler.sent(channel, message);
    }

    /**
     * 先更新读时间戳。双向心跳用相同 ID 构造应答。心跳响应直接消费。其余消息交给下一层 received。
     *
     * @param channel 通道
     * @param message 消息
     * @throws RemotingException 远程通道或消息交换失败
     * @see org.apache.dubbo.remoting.transport.AbstractChannelHandlerDelegate#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        setReadTimestamp(channel);
        if (isHeartbeatRequest(message)) {
            HeartBeatRequest req = (HeartBeatRequest) message;
            // 心跳有自己的应答路径，复用请求 ID。不会调用服务提供者的方法。
            if (req.isTwoWay()) {
                HeartBeatResponse res;
                res = new HeartBeatResponse(req.getId(), req.getVersion());
                res.setEvent(HEARTBEAT_EVENT);
                res.setProto(req.getProto());
                channel.send(res);
                if (logger.isDebugEnabled()) {
                    int heartbeat = channel.getUrl().getParameter(Constants.HEARTBEAT_KEY, 0);
                    logger.debug("Received heartbeat from remote channel " + channel.getRemoteAddress()
                            + ", cause: The channel has no data-transmission exceeds a heartbeat period"
                            + (heartbeat > 0 ? ": " + heartbeat + "ms" : ""));
                }
            }
            return;
        }
        if (isHeartbeatResponse(message)) {
            if (logger.isDebugEnabled()) {
                logger.debug("Receive heartbeat response in thread "
                        + Thread.currentThread().getName());
            }
            return;
        }
        handler.received(channel, message);
    }

    /**
     * 设置读时间戳。
     * 具体调用 {@code channel.setAttribute(KEY_READ_TIMESTAMP, System.currentTimeMillis())}。
     *
     * @param channel 通道
     */
    private void setReadTimestamp(Channel channel) {
        channel.setAttribute(KEY_READ_TIMESTAMP, System.currentTimeMillis());
    }

    /**
     * 设置写时间戳。
     * 具体调用 {@code channel.setAttribute(KEY_WRITE_TIMESTAMP, System.currentTimeMillis())}。
     *
     * @param channel 通道
     */
    private void setWriteTimestamp(Channel channel) {
        channel.setAttribute(KEY_WRITE_TIMESTAMP, System.currentTimeMillis());
    }

    /**
     * 清除读时间戳。具体调用 {@code channel.removeAttribute(KEY_READ_TIMESTAMP)}。
     *
     * @param channel 通道
     */
    private void clearReadTimestamp(Channel channel) {
        channel.removeAttribute(KEY_READ_TIMESTAMP);
    }

    /**
     * 清除写时间戳。具体调用 {@code channel.removeAttribute(KEY_WRITE_TIMESTAMP)}。
     *
     * @param channel 通道
     */
    private void clearWriteTimestamp(Channel channel) {
        channel.removeAttribute(KEY_WRITE_TIMESTAMP);
    }

    /**
     * 判断心跳间隔请求条件是否成立。
     * 判定条件为 {@code message instanceof HeartBeatRequest && ((Request) message).isHeartbeat()}。
     *
     * @param message 消息
     * @return 条件是否成立
     */
    private boolean isHeartbeatRequest(Object message) {
        return message instanceof HeartBeatRequest && ((Request) message).isHeartbeat();
    }

    /**
     * 判断心跳间隔响应条件是否成立。
     * 判定条件为 {@code message instanceof Response && ((Response) message).isHeartbeat()}。
     *
     * @param message 消息
     * @return 条件是否成立
     */
    private boolean isHeartbeatResponse(Object message) {
        return message instanceof Response && ((Response) message).isHeartbeat();
    }
}
