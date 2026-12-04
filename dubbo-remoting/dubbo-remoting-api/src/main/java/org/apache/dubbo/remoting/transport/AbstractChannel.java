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
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.utils.PayloadDropper;

/**
 * 网络传输与通道事件中的 {@code AbstractChannel}。
 * 承接 {@link org.apache.dubbo.remoting.transport.AbstractPeer} 的约定。
 */
public abstract class AbstractChannel extends AbstractPeer implements Channel {

    /**
     * 将 {@code url, handler} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractChannel(URL url, ChannelHandler handler) {
        super(url, handler);
    }

    /**
     * {@code isClosed()} 成立时抛出 {@code RemotingException}。
     * 相关处理委托给 {@code PayloadDropper.getRequestWithoutData}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
     */
    @Override
    public void send(Object message, boolean sent) throws RemotingException {
        if (isClosed()) {
            throw new RemotingException(
                    this,
                    "Failed to send message "
                            + (message == null ? "" : message.getClass().getName()) + ":"
                            + PayloadDropper.getRequestWithoutData(message)
                            + ", cause: Channel closed. channel: " + getLocalAddress() + " -> " + getRemoteAddress());
        }
    }

    /**
     * 转换为字符串。结果取自 {@code getLocalAddress() + " -> " + getRemoteAddress()}。
     */
    @Override
    public String toString() {
        return getLocalAddress() + " -> " + getRemoteAddress();
    }

    /**
     * 设置URL。具体调用 {@code super.setUrl(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.remoting.transport.AbstractPeer#setUrl
     */
    @Override
    protected void setUrl(URL url) {
        super.setUrl(url);
    }
}
