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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialize.Serialization;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.Codec2;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

import java.io.IOException;
import java.net.InetSocketAddress;

import static org.apache.dubbo.common.constants.CommonConstants.SIDE_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.TRANSPORT_EXCEED_PAYLOAD_LIMIT;

/**
 * 网络传输与通道事件中的编解码器。承接 {@link org.apache.dubbo.remoting.Codec2} 的约定。
 */
public abstract class AbstractCodec implements Codec2, ScopeModelAware {

    /** 记录 AbstractCodec 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractCodec.class);

    /** 字符串常量，取值为 {@code "client"}。 */
    private static final String CLIENT_SIDE = "client";

    /** 字符串常量，取值为 {@code "server"}。 */
    private static final String SERVER_SIDE = "server";

    /** 框架作用域模型。由 {@link #setFrameworkModel} 更新的状态。 */
    protected FrameworkModel frameworkModel;

    /**
     * 设置框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.rpc.model.ScopeModelAware#setFrameworkModel
     */
    @Override
    public void setFrameworkModel(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 内部调用 {@link #getPayload}。
     *
     * @param channel 通道
     * @param size 大小
     */
    protected static void checkPayload(Channel channel, long size) throws IOException {
        int payload = getPayload(channel);
        boolean overPayload = isOverPayload(payload, size);
        if (overPayload) {
            ExceedPayloadLimitException e = new ExceedPayloadLimitException(
                    "Data length too large: " + size + ", max payload: " + payload + ", channel: " + channel);
            logger.error(TRANSPORT_EXCEED_PAYLOAD_LIMIT, "", "", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 内部调用 {@link #getPayload}。
     *
     * @param channel 通道
     * @param size 大小
     */
    protected static void checkPayload(Channel channel, int payload, long size) throws IOException {
        if (payload <= 0) {
            payload = getPayload(channel);
        }
        boolean overPayload = isOverPayload(payload, size);
        if (overPayload) {
            ExceedPayloadLimitException e = new ExceedPayloadLimitException(
                    "Data length too large: " + size + ", max payload: " + payload + ", channel: " + channel);
            logger.error(TRANSPORT_EXCEED_PAYLOAD_LIMIT, "", "", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * 相关处理委托给 {@code channel.getUrl}。
     *
     * @param channel 通道
     */
    protected static int getPayload(Channel channel) {
        if (channel != null && channel.getUrl() != null) {
            return channel.getUrl().getParameter(Constants.PAYLOAD_KEY, Constants.DEFAULT_PAYLOAD);
        }
        return Constants.DEFAULT_PAYLOAD;
    }

    /**
     * 检查当前状态。判定条件为 {@code payload > 0 && size > payload}。
     *
     * @param size 大小
     * @return 条件是否成立
     */
    protected static boolean isOverPayload(int payload, long size) {
        return payload > 0 && size > payload;
    }

    /**
     * 读取序列化方式。结果取自 {@code CodecSupport.getSerialization(channel.getUrl())}。
     *
     * @param channel 通道
     * @param req 请求
     * @return 序列化方式
     */
    protected Serialization getSerialization(Channel channel, Request req) {
        return CodecSupport.getSerialization(channel.getUrl());
    }

    /**
     * 读取序列化方式。结果取自 {@code CodecSupport.getSerialization(channel.getUrl())}。
     *
     * @param channel 通道
     * @param res 响应
     * @return 序列化方式
     */
    protected Serialization getSerialization(Channel channel, Response res) {
        return CodecSupport.getSerialization(channel.getUrl());
    }

    /**
     * 读取序列化方式。结果取自 {@code CodecSupport.getSerialization(channel.getUrl())}。
     *
     * @param channel 通道
     * @return 序列化方式
     */
    protected Serialization getSerialization(Channel channel) {
        return CodecSupport.getSerialization(channel.getUrl());
    }

    /**
     * {@code CLIENT_SIDE.equals(side)} 成立时返回 {@code true}。
     * 相关处理委托给 {@code channel.setAttribute}。
     *
     * @param channel 通道
     * @return 条件是否成立
     */
    protected boolean isClientSide(Channel channel) {
        String side = (String) channel.getAttribute(SIDE_KEY);
        if (CLIENT_SIDE.equals(side)) {
            return true;
        } else if (SERVER_SIDE.equals(side)) {
            return false;
        } else {
            InetSocketAddress address = channel.getRemoteAddress();
            URL url = channel.getUrl();
            boolean isClient = url.getPort() == address.getPort()
                    && NetUtils.filterLocalHost(url.getIp())
                            .equals(NetUtils.filterLocalHost(
                                    address.getAddress().getHostAddress()));
            channel.setAttribute(SIDE_KEY, isClient ? CLIENT_SIDE : SERVER_SIDE);
            return isClient;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code !isClientSide(channel)}。
     *
     * @param channel 通道
     * @return 条件是否成立
     */
    protected boolean isServerSide(Channel channel) {
        return !isClientSide(channel);
    }
}
