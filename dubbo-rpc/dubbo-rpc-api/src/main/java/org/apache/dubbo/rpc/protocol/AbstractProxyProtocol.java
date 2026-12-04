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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.Parameters;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelEvent;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.Constants;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.RemotingServer;
import org.apache.dubbo.rpc.Exporter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.ProtocolServer;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_UNSUPPORTED;

/**
 * RPC 协议适配中的 {@code AbstractProxyProtocol}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.AbstractProtocol} 的约定。
 * 主要处理入口为 {@code export}。
 */
public abstract class AbstractProxyProtocol extends AbstractProtocol {

    /** 由 {@link #addRpcException} 添加元素的列表类。 */
    private final List<Class<?>> rpcExceptions = new CopyOnWriteArrayList<>();

    /** 代理工厂。由 {@link #setProxyFactory} 更新，{@link #getProxyFactory} 读取。 */
    protected ProxyFactory proxyFactory;

    public AbstractProxyProtocol() {}

    /**
     * 使用{@code exceptions} 创建 {@code AbstractProxyProtocol}。
     */
    public AbstractProxyProtocol(Class<?>... exceptions) {
        for (Class<?> exception : exceptions) {
            addRpcException(exception);
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.rpcExceptions.add(exception)}。
     *
     * @param exception 异常
     */
    public void addRpcException(Class<?> exception) {
        this.rpcExceptions.add(exception);
    }

    /**
     * 读取代理工厂。
     *
     * @return 代理工厂
     */
    public ProxyFactory getProxyFactory() {
        return proxyFactory;
    }

    /**
     * 设置代理工厂。
     *
     * @param proxyFactory 代理工厂
     */
    public void setProxyFactory(ProxyFactory proxyFactory) {
        this.proxyFactory = proxyFactory;
    }

    /**
     * 内部调用 {@link #doExport}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Protocol#export
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Exporter<T> export(final Invoker<T> invoker) throws RpcException {
        final String uri = serviceKey(invoker.getUrl());
        Exporter<T> exporter = (Exporter<T>) exporterMap.get(uri);
        if (exporter != null) {
            // When modifying the configuration through override, you need to re-expose the newly modified service.
            if (Objects.equals(exporter.getInvoker().getUrl(), invoker.getUrl())) {
                return exporter;
            }
        }
        final Runnable runnable =
                doExport(proxyFactory.getProxy(invoker, true), invoker.getInterface(), invoker.getUrl());
        exporter = new AbstractExporter<T>(invoker) {
            @Override
            public void afterUnExport() {
                exporterMap.remove(uri);
                if (runnable != null) {
                    try {
                        runnable.run();
                    } catch (Throwable t) {
                        logger.warn(PROTOCOL_UNSUPPORTED, "", "", t.getMessage(), t);
                    }
                }
            }
        };
        exporterMap.put(uri, exporter);
        return exporter;
    }

    /**
     * 内部调用 {@link #doRefer}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.protocol.AbstractProtocol#protocolBindingRefer
     */
    @Override
    protected <T> Invoker<T> protocolBindingRefer(final Class<T> type, final URL url) throws RpcException {
        final Invoker<T> target = proxyFactory.getInvoker(doRefer(type, url), type, url);
        Invoker<T> invoker = new AbstractInvoker<T>(type, url) {
            @Override
            protected Result doInvoke(Invocation invocation) throws Throwable {
                try {
                    Result result = target.invoke(invocation);
                    // FIXME result is an AsyncRpcResult instance.
                    Throwable e = result.getException();
                    if (e != null) {
                        for (Class<?> rpcException : rpcExceptions) {
                            if (rpcException.isAssignableFrom(e.getClass())) {
                                throw getRpcException(type, url, invocation, e);
                            }
                        }
                    }
                    return result;
                } catch (RpcException e) {
                    if (e.getCode() == RpcException.UNKNOWN_EXCEPTION) {
                        e.setCode(getErrorCode(e.getCause()));
                    }
                    throw e;
                } catch (Throwable e) {
                    throw getRpcException(type, url, invocation, e);
                }
            }

            @Override
            public void destroy() {
                super.destroy();
                target.destroy();
                invokers.remove(this);
                AbstractProxyProtocol.this.destroyInternal(url);
            }
        };
        invokers.add(invoker);
        return invoker;
    }

    // used to destroy unused clients and other resource
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    protected void destroyInternal(URL url) {
        // subclass override
    }

    /**
     * 其中读取错误代码的步骤交给 {@link #getErrorCode}。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    protected RpcException getRpcException(Class<?> type, URL url, Invocation invocation, Throwable e) {
        RpcException re = new RpcException(
                "Failed to invoke remote service: " + type + ", method: " + invocation.getMethodName() + ", cause: "
                        + e.getMessage(),
                e);
        re.setCode(getErrorCode(e));
        return re;
    }

    /**
     * 相关处理委托给 {@code url.getParameter}。
     *
     * @param url 本次操作使用的 URL
     */
    protected String getAddr(URL url) {
        String bindIp = url.getParameter(Constants.BIND_IP_KEY, url.getHost());
        if (url.getParameter(ANYHOST_KEY, false)) {
            bindIp = ANYHOST_VALUE;
        }
        return NetUtils.getIpByHost(bindIp) + ":" + url.getParameter(Constants.BIND_PORT_KEY, url.getPort());
    }

    /**
     * 读取错误代码。
     *
     * @return 错误代码
     */
    protected int getErrorCode(Throwable e) {
        return RpcException.UNKNOWN_EXCEPTION;
    }

    /**
     * 实现 {@code doExport} 时以{@code impl}、类型为输入，返回 {@code Runnable} 类型的结果。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     */
    protected abstract <T> Runnable doExport(T impl, Class<T> type, URL url) throws RpcException;

    /**
     * 实现 {@code doRefer} 时以类型、URL为输入，返回 {@code T} 类型的结果。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     */
    protected abstract <T> T doRefer(Class<T> type, URL url) throws RpcException;

    /**
     * RPC 协议适配中的 {@code ProxyProtocolServer}。
     * 承接 {@link org.apache.dubbo.rpc.ProtocolServer} 的约定。
     */
    protected class ProxyProtocolServer implements ProtocolServer {

        /** 服务端。保存 {@link #getRemotingServer} 返回的值。 */
        private RemotingServer server;

        /** 地址。由 {@link #setAddress} 更新的状态。 */
        private String address;

        /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
        private Map<String, Object> attributes = new ConcurrentHashMap<>();

        /**
         * 构造时保存服务端。
         *
         * @param server 服务端
         */
        public ProxyProtocolServer(RemotingServer server) {
            this.server = server;
        }

        /**
         * 读取服务端。
         *
         * @see org.apache.dubbo.rpc.ProtocolServer#getRemotingServer
         */
        @Override
        public RemotingServer getRemotingServer() {
            return server;
        }

        /**
         * 读取地址。
         * 结果取自 {@code StringUtils.isNotEmpty(address) ? address : server.getUrl().getAddress()}。
         *
         * @see org.apache.dubbo.rpc.ProtocolServer#getAddress
         */
        @Override
        public String getAddress() {
            return StringUtils.isNotEmpty(address) ? address : server.getUrl().getAddress();
        }

        /**
         * 设置地址。
         *
         * @param address 地址
         * @see org.apache.dubbo.rpc.ProtocolServer#setAddress
         */
        @Override
        public void setAddress(String address) {
            this.address = address;
        }

        /**
         * 读取URL。结果取自 {@code server.getUrl()}。
         *
         * @see org.apache.dubbo.rpc.ProtocolServer#getUrl
         */
        @Override
        public URL getUrl() {
            return server.getUrl();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code server.close()}。
         *
         * @see org.apache.dubbo.rpc.ProtocolServer#close
         */
        @Override
        public void close() {
            server.close();
        }

        /**
         * 读取属性集合。
         *
         * @see org.apache.dubbo.rpc.ProtocolServer#getAttributes
         */
        @Override
        public Map<String, Object> getAttributes() {
            return attributes;
        }
    }

    /**
     * RPC 协议适配中的适配器。承接 {@link org.apache.dubbo.remoting.RemotingServer} 的约定。
     */
    protected abstract class RemotingServerAdapter implements RemotingServer {

        /**
         * 读取委托对象服务端。
         *
         * @return 委托对象服务端
         */
        public abstract Object getDelegateServer();

        /**
         * 此实现固定返回 {@code false}。
         *
         * @return
         * @see org.apache.dubbo.remoting.RemotingServer#isBound
         */
        @Override
        public boolean isBound() {
            return false;
        }

        /**
         * 读取通道集合。该实现固定返回 {@code null}。
         *
         * @see org.apache.dubbo.remoting.RemotingServer#getChannels
         */
        @Override
        public Collection<Channel> getChannels() {
            return null;
        }

        /**
         * 读取通道。该实现固定返回 {@code null}。
         *
         * @param remoteAddress 对端地址
         * @see org.apache.dubbo.remoting.RemotingServer#getChannel
         */
        @Override
        public Channel getChannel(InetSocketAddress remoteAddress) {
            return null;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param parameters 参数集合
         * @see org.apache.dubbo.remoting.RemotingServer#reset
         */
        @Override
        public void reset(Parameters parameters) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param url 本次操作使用的 URL
         * @see org.apache.dubbo.common.Resetable#reset
         */
        @Override
        public void reset(URL url) {}

        /**
         * 读取URL。该实现固定返回 {@code null}。
         *
         * @see org.apache.dubbo.remoting.Endpoint#getUrl
         */
        @Override
        public URL getUrl() {
            return null;
        }

        /**
         * 读取通道处理器。该实现固定返回 {@code null}。
         *
         * @see org.apache.dubbo.remoting.Endpoint#getChannelHandler
         */
        @Override
        public ChannelHandler getChannelHandler() {
            return null;
        }

        /**
         * 读取本地地址。该实现固定返回 {@code null}。
         *
         * @see org.apache.dubbo.remoting.Endpoint#getLocalAddress
         */
        @Override
        public InetSocketAddress getLocalAddress() {
            return null;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param message 消息
         * @see org.apache.dubbo.remoting.Endpoint#send(Object)
         */
        @Override
        public void send(Object message) throws RemotingException {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param message 消息
         * @see org.apache.dubbo.remoting.Endpoint#send(Object,boolean)
         */
        @Override
        public void send(Object message, boolean sent) throws RemotingException {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @see org.apache.dubbo.remoting.Endpoint#close()
         */
        @Override
        public void close() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param timeout 超时时间
         * @see org.apache.dubbo.remoting.Endpoint#close(int)
         */
        @Override
        public void close(int timeout) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @see org.apache.dubbo.remoting.Endpoint#startClose
         */
        @Override
        public void startClose() {}

        /**
         * 判断关闭条件是否成立。该实现固定返回 {@code false}。
         *
         * @see org.apache.dubbo.remoting.Endpoint#isClosed
         */
        @Override
        public boolean isClosed() {
            return false;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param event 事件
         * @see org.apache.dubbo.remoting.RemotingServer#fireChannelEvent
         */
        @Override
        public void fireChannelEvent(ChannelEvent event) {
            // Default implementation does nothing for proxy protocols
        }
    }
}
