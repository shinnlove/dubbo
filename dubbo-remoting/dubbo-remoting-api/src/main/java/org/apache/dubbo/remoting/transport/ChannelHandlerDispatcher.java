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
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;

import java.util.Arrays;
import java.util.Collection;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;

/**
 * 网络传输与通道事件中的 {@code ChannelHandlerDispatcher}。
 * 承接 {@link org.apache.dubbo.remoting.ChannelHandler} 的约定。
 *
 * ChannelListenerDispatcher
 */
public class ChannelHandlerDispatcher implements ChannelHandler {

    /** 记录 ChannelHandlerDispatcher 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(ChannelHandlerDispatcher.class);

    /** 保存 {@link #getChannelHandlers} 返回的值。 */
    private final Collection<ChannelHandler> channelHandlers = new CopyOnWriteArraySet<>();

    public ChannelHandlerDispatcher() {}

    /**
     * 沿用本类的构造流程，以 {@code handlers == null ? null : Arrays.asList(handlers)} 作为委托参数。
     */
    public ChannelHandlerDispatcher(ChannelHandler... handlers) {
        // if varargs is used, the type of handlers is ChannelHandler[] and it is not null
        // so we should filter the null object
        this(handlers == null ? null : Arrays.asList(handlers));
    }

    /**
     * 使用{@code handlers} 创建 {@code ChannelHandlerDispatcher}。
     */
    public ChannelHandlerDispatcher(Collection<ChannelHandler> handlers) {
        if (CollectionUtils.isNotEmpty(handlers)) {
            // filter null object
            this.channelHandlers.addAll(
                    handlers.stream().filter(Objects::nonNull).collect(Collectors.toSet()));
        }
    }

    /**
     * 返回字段 {@code channelHandlers}。
     */
    public Collection<ChannelHandler> getChannelHandlers() {
        return channelHandlers;
    }

    /**
     * 添加通道处理器。通过 {@code this.channelHandlers} 追加条目。
     *
     * @param handler 处理器
     */
    public ChannelHandlerDispatcher addChannelHandler(ChannelHandler handler) {
        this.channelHandlers.add(handler);
        return this;
    }

    /**
     * 移除通道处理器。通过 {@code this.channelHandlers} 移除相应条目。
     *
     * @param handler 处理器
     */
    public ChannelHandlerDispatcher removeChannelHandler(ChannelHandler handler) {
        this.channelHandlers.remove(handler);
        return this;
    }

    /**
     * 相关处理委托给 {@code listener.connected}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) {
        for (ChannelHandler listener : channelHandlers) {
            try {
                listener.connected(channel);
            } catch (Throwable t) {
                logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
            }
        }
    }

    /**
     * 相关处理委托给 {@code listener.disconnected}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) {
        for (ChannelHandler listener : channelHandlers) {
            try {
                listener.disconnected(channel);
            } catch (Throwable t) {
                logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
            }
        }
    }

    /**
     * 相关处理委托给 {@code listener.sent}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel channel, Object message) {
        for (ChannelHandler listener : channelHandlers) {
            try {
                listener.sent(channel, message);
            } catch (Throwable t) {
                logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
            }
        }
    }

    /**
     * 相关处理委托给 {@code listener.received}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) {
        for (ChannelHandler listener : channelHandlers) {
            try {
                listener.received(channel, message);
            } catch (Throwable t) {
                logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
            }
        }
    }

    /**
     * 相关处理委托给 {@code listener.caught}。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) {
        for (ChannelHandler listener : channelHandlers) {
            try {
                listener.caught(channel, exception);
            } catch (Throwable t) {
                logger.error(INTERNAL_ERROR, "unknown error in remoting module", "", t.getMessage(), t);
            }
        }
    }
}
