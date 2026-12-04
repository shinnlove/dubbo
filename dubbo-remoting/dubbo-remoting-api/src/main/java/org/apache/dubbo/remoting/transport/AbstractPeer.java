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
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.Endpoint;
import org.apache.dubbo.remoting.RemotingException;

/**
 * 网络传输与通道事件中的 {@code AbstractPeer}。
 * 承接 {@link org.apache.dubbo.remoting.Endpoint} 的约定。
 * 主要处理入口为 {@code startClose}。
 */
public abstract class AbstractPeer implements Endpoint, ChannelHandler {

    /** 处理器。保存 {@link #getChannelHandler} 返回的值。 */
    private final ChannelHandler handler;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private volatile URL url;

    // closing closed means the process is being closed and close is finished
    /** 由 {@link #startClose} 更新的状态。 */
    private volatile boolean closing;

    /** 关闭标志。由 {@code close} 更新，{@link #isClosed} 读取。 */
    private volatile boolean closed;

    /**
     * 构造时保存URL、处理器。
     *
     * @param url 本次操作使用的 URL
     * @param handler 处理器
     */
    public AbstractPeer(URL url, ChannelHandler handler) {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }
        if (handler == null) {
            throw new IllegalArgumentException("handler == null");
        }
        this.url = url;
        this.handler = handler;
    }

    /**
     * 初始化 {@code AbstractPeer}。
     */
    protected AbstractPeer() {
        handler = null;
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code send(message, url.getParameter(Constants.SENT_KEY, false))}。
     *
     * @param message 消息
     * @see org.apache.dubbo.remoting.Endpoint#send(Object)
     */
    @Override
    public void send(Object message) throws RemotingException {
        send(message, url.getParameter(Constants.SENT_KEY, false));
    }

    /**
     * 将 {@code true} 保存到字段 {@code closed}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#close()
     */
    @Override
    public void close() {
        closed = true;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code close()}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.remoting.Endpoint#close(int)
     */
    @Override
    public void close(int timeout) {
        close();
    }

    /**
     * 将 {@code true} 保存到字段 {@code closing}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#startClose
     */
    @Override
    public void startClose() {
        if (isClosed()) {
            return;
        }
        closing = true;
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     */
    protected void setUrl(URL url) {
        if (url == null) {
            throw new IllegalArgumentException("url == null");
        }
        this.url = url;
    }

    /**
     * 读取通道处理器。
     * {@code handler instanceof ChannelHandlerDelegate} 成立时返回 {@code ((ChannelHandlerDelegate) handler).getHandler()}。
     *
     * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
     */
    @Override
    public ChannelHandler getChannelHandler() {
        if (handler instanceof ChannelHandlerDelegate) {
            return ((ChannelHandlerDelegate) handler).getHandler();
        } else {
            return handler;
        }
    }

    /**
     * 读取处理器。结果取自 {@code getDelegateHandler()}。
     *
     * @return ChannelHandler
     */
    @Deprecated
    public ChannelHandler getHandler() {
        return getDelegateHandler();
    }

    /**
     * 读取处理器。
     *
     * Return the final handler (which may have been wrapped). This method should be distinguished with getChannelHandler() method
     *
     * @return ChannelHandler
     */
    public ChannelHandler getDelegateHandler() {
        return handler;
    }

    /**
     * 读取关闭标志。
     *
     * @see org.apache.dubbo.remoting.Endpoint#isClosed
     */
    @Override
    public boolean isClosed() {
        return closed;
    }

    /**
     * 检查当前状态。判定条件为 {@code closing && !closed}。
     *
     * @return 条件是否成立
     */
    public boolean isClosing() {
        return closing && !closed;
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code handler.connected}。
     *
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel ch) throws RemotingException {
        if (closed) {
            return;
        }
        handler.connected(ch);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.disconnected(ch)}。
     *
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel ch) throws RemotingException {
        handler.disconnected(ch);
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code handler.sent}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel ch, Object msg) throws RemotingException {
        if (closed) {
            return;
        }
        handler.sent(ch, msg);
    }

    /**
     * {@code closed} 成立时直接结束处理。相关处理委托给 {@code handler.received}。
     *
     * @param msg 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel ch, Object msg) throws RemotingException {
        if (closed) {
            return;
        }
        handler.received(ch, msg);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.caught(ch, ex)}。
     *
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel ch, Throwable ex) throws RemotingException {
        handler.caught(ch, ex);
    }
}
