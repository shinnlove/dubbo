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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.Version;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.TimeoutException;
import org.apache.dubbo.remoting.exchange.ExchangeClient;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.support.header.HeaderExchangeClient;
import org.apache.dubbo.remoting.transport.ClientDelegate;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.protocol.AbstractInvoker;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;

import static org.apache.dubbo.common.constants.CommonConstants.GROUP_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PATH_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.PAYLOAD;
import static org.apache.dubbo.remoting.Constants.SENT_KEY;
import static org.apache.dubbo.rpc.Constants.TOKEN_KEY;
import static org.apache.dubbo.rpc.protocol.dubbo.Constants.CALLBACK_SERVICE_KEY;

/**
 * 经典 Dubbo 协议调用中的 {@code ChannelWrappedInvoker}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.AbstractInvoker} 的约定。
 * 主要处理入口为 {@code doInvoke}。
 *
 * Server push uses this Invoker to continuously push data to client.
 * Wrap the existing invoker on the channel.
 */
class ChannelWrappedInvoker<T> extends AbstractInvoker<T> {

    /** 通道。 */
    private final Channel channel;

    /** 服务键。 */
    private final String serviceKey;

    /** 当前客户端。 */
    private final ExchangeClient currentClient;

    /**
     * 构造时保存通道、服务键。
     *
     * @param serviceType 服务接口类型
     * @param channel 通道
     * @param url 本次操作使用的 URL
     * @param serviceKey 服务键
     */
    ChannelWrappedInvoker(Class<T> serviceType, Channel channel, URL url, String serviceKey) {
        super(serviceType, url, new String[] {GROUP_KEY, TOKEN_KEY});
        this.channel = channel;
        this.serviceKey = serviceKey;
        this.currentClient = new HeaderExchangeClient(new ChannelWrapper(this.channel), false);
    }

    /**
     * 相关处理委托给 {@code inv.setAttachment}。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.protocol.AbstractInvoker#doInvoke
     */
    @Override
    @SuppressWarnings("deprecation")
    protected Result doInvoke(Invocation invocation) throws Throwable {
        RpcInvocation inv = (RpcInvocation) invocation;
        // use interface's name as service path to export if it's not found on client side
        inv.setAttachment(PATH_KEY, getInterface().getName());
        inv.setAttachment(CALLBACK_SERVICE_KEY, serviceKey);

        Integer payload = getUrl().getParameter(PAYLOAD, Integer.class);

        Request request = new Request();
        if (payload != null) {
            request.setPayload(payload);
        }
        request.setData(inv);
        request.setVersion(Version.getProtocolVersion());

        try {
            if (RpcUtils.isOneway(getUrl(), inv)) { // may have concurrency issue
                currentClient.send(
                        request, getUrl().getMethodParameter(RpcUtils.getMethodName(invocation), SENT_KEY, false));
                return AsyncRpcResult.newDefaultAsyncResult(invocation);
            } else {
                CompletableFuture<AppResponse> appResponseFuture =
                        currentClient.request(request).thenApply(AppResponse.class::cast);
                return new AsyncRpcResult(appResponseFuture, inv);
            }
        } catch (RpcException e) {
            throw e;
        } catch (TimeoutException e) {
            throw new RpcException(RpcException.TIMEOUT_EXCEPTION, e.getMessage(), e);
        } catch (RemotingException e) {
            throw new RpcException(RpcException.NETWORK_EXCEPTION, e.getMessage(), e);
        } catch (Throwable e) { // here is non-biz exception, wrap it.
            throw new RpcException(e.getMessage(), e);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.rpc.protocol.AbstractInvoker#destroy
     */
    @Override
    public void destroy() {
        //        super.destroy();
        //        try {
        //            channel.close();
        //        } catch (Throwable t) {
        //            logger.warn(t.getMessage(), t);
        //        }
    }

    /**
     * 经典 Dubbo 协议调用中的包装器。
     * 承接 {@link org.apache.dubbo.remoting.transport.ClientDelegate} 的约定。
     */
    public static class ChannelWrapper extends ClientDelegate {

        /** 通道。 */
        private final Channel channel;

        /** URL。保存 {@link #getUrl} 返回的值。 */
        private final URL url;

        /**
         * 构造时保存通道。
         *
         * @param channel 通道
         */
        ChannelWrapper(Channel channel) {
            this.channel = channel;
            this.url = channel.getUrl().addParameter("codec", DubboCodec.NAME);
        }

        /**
         * 读取URL。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#getUrl
         */
        @Override
        public URL getUrl() {
            return url;
        }

        /**
         * 读取通道处理器。结果取自 {@code channel.getChannelHandler()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#getChannelHandler
         */
        @Override
        public ChannelHandler getChannelHandler() {
            return channel.getChannelHandler();
        }

        /**
         * 读取本地地址。结果取自 {@code channel.getLocalAddress()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#getLocalAddress
         */
        @Override
        public InetSocketAddress getLocalAddress() {
            return channel.getLocalAddress();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code channel.close()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#close()
         */
        @Override
        public void close() {
            channel.close();
        }

        /**
         * 判断关闭条件是否成立。判定条件为 {@code channel == null || channel.isClosed()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#isClosed
         */
        @Override
        public boolean isClosed() {
            return channel == null || channel.isClosed();
        }

        @Override
        public void reset(URL url) {
            throw new RpcException("ChannelInvoker can not reset.");
        }

        /**
         * 读取对端地址。结果取自 {@code channel.getRemoteAddress()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#getRemoteAddress
         */
        @Override
        public InetSocketAddress getRemoteAddress() {
            return channel.getRemoteAddress();
        }

        /**
         * 判断已连接条件是否成立。判定条件为 {@code channel != null && channel.isConnected()}。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#isConnected
         */
        @Override
        public boolean isConnected() {
            return channel != null && channel.isConnected();
        }

        /**
         * 检查当前对象是否包含属性。判定条件为 {@code channel.hasAttribute(key)}。
         *
         * @param key 键
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#hasAttribute
         */
        @Override
        public boolean hasAttribute(String key) {
            return channel.hasAttribute(key);
        }

        /**
         * 读取属性。结果取自 {@code channel.getAttribute(key)}。
         *
         * @param key 键
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#getAttribute
         */
        @Override
        public Object getAttribute(String key) {
            return channel.getAttribute(key);
        }

        /**
         * 设置属性。具体调用 {@code channel.setAttribute(key, value)}。
         *
         * @param key 键
         * @param value 值
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#setAttribute
         */
        @Override
        public void setAttribute(String key, Object value) {
            channel.setAttribute(key, value);
        }

        /**
         * 移除属性。具体调用 {@code channel.removeAttribute(key)}。
         *
         * @param key 键
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#removeAttribute
         */
        @Override
        public void removeAttribute(String key) {
            channel.removeAttribute(key);
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#reconnect
         */
        @Override
        public void reconnect() throws RemotingException {}

        /**
         * 将处理委托给下层对象。具体调用 {@code channel.send(message)}。
         *
         * @param message 消息
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#send(Object)
         */
        @Override
        public void send(Object message) throws RemotingException {
            channel.send(message);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code channel.send(message, sent)}。
         *
         * @param message 消息
         * @see org.apache.dubbo.remoting.transport.ClientDelegate#send(Object,boolean)
         */
        @Override
        public void send(Object message, boolean sent) throws RemotingException {
            channel.send(message, sent);
        }
    }
}
