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
package org.apache.dubbo.remoting.transport.dispatcher;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.GlobalResourcesRepository;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.exchange.support.DefaultFuture;
import org.apache.dubbo.remoting.transport.ChannelHandlerDelegate;
import org.apache.dubbo.rpc.executor.ExecutorSupport;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

/**
 * 网络传输与通道事件中的处理器。
 * 承接 {@link org.apache.dubbo.remoting.transport.ChannelHandlerDelegate} 的约定。
 */
public class WrappedChannelHandler implements ChannelHandlerDelegate {

    /** 记录 WrappedChannelHandler 的运行日志。 */
    protected static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(WrappedChannelHandler.class);

    /** 处理器。保存 {@link #getHandler} 返回的值。 */
    protected final ChannelHandler handler;

    /** URL。保存 {@link #getUrl} 返回的值。 */
    protected final URL url;

    /** 执行器支持工具。 */
    protected final ExecutorSupport executorSupport;

    /**
     * 构造时保存处理器、URL。
     *
     * @param handler 处理器
     * @param url 本次操作使用的 URL
     */
    public WrappedChannelHandler(ChannelHandler handler, URL url) {
        this.handler = handler;
        this.url = url;
        this.executorSupport = ExecutorRepository.getInstance(url.getOrDefaultApplicationModel())
                .getExecutorSupport(url);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void close() {}

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.connected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#connected
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        handler.connected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.disconnected(channel)}。
     *
     * @param channel 通道
     * @see org.apache.dubbo.remoting.ChannelHandler#disconnected
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        handler.disconnected(channel);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.sent(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#sent
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {
        handler.sent(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.received(channel, message)}。
     *
     * @param channel 通道
     * @param message 消息
     * @see org.apache.dubbo.remoting.ChannelHandler#received
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        handler.received(channel, message);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code handler.caught(channel, exception)}。
     *
     * @param channel 通道
     * @param exception 异常
     * @see org.apache.dubbo.remoting.ChannelHandler#caught
     */
    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {
        handler.caught(channel, exception);
    }

    /**
     * {@code !request.isTwoWay()} 成立时直接结束处理。相关处理委托给 {@code response.setStatus}。
     *
     * @param channel 通道
     * @param request 请求
     */
    protected void sendFeedback(Channel channel, Request request, Throwable t) throws RemotingException {

        if (!request.isTwoWay()) {
            return;
        }

        String msg = "Server side(" + url.getIp() + "," + url.getPort() + ") thread pool is exhausted, detail msg:"
                + t.getMessage();

        Response response = new Response(request.getId(), request.getVersion());
        response.setStatus(Response.SERVER_THREADPOOL_EXHAUSTED_ERROR);
        response.setErrorMessage(msg);

        channel.send(response);
    }

    /**
     * 读取处理器。
     * {@code handler instanceof ChannelHandlerDelegate} 成立时返回 {@code ((ChannelHandlerDelegate) handler).getHandler()}。
     *
     * @see org.apache.dubbo.remoting.transport.ChannelHandlerDelegate#getHandler
     */
    @Override
    public ChannelHandler getHandler() {
        if (handler instanceof ChannelHandlerDelegate) {
            return ((ChannelHandlerDelegate) handler).getHandler();
        } else {
            return handler;
        }
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return url;
    }

    /**
     * 其中读取共享执行器服务的步骤交给 {@code getSharedExecutorService}。
     *
     * Currently, this method is mainly customized to facilitate the thread model on consumer side.
     * 1. Use ThreadlessExecutor, aka., delegate callback directly to the thread initiating the call.
     * 2. Use shared executor to execute the callback.
     *
     * @param msg
     * @return
     */
    public ExecutorService getPreferredExecutorService(Object msg) {
        if (msg instanceof Response) {
            Response response = (Response) msg;
            DefaultFuture responseFuture = DefaultFuture.getFuture(response.getId());
            // a typical scenario is the response returned after timeout, the timeout response may have completed the
            // future
            if (responseFuture == null) {
                return getSharedExecutorService();
            } else {
                ExecutorService executor = responseFuture.getExecutor();
                if (executor == null || executor.isShutdown()) {
                    executor = getSharedExecutorService(msg);
                }
                return executor;
            }
        } else {
            return getSharedExecutorService(msg);
        }
    }

    /**
     * 读取共享执行器服务。相关处理委托给 {@code executorSupport.getExecutor}。
     *
     * @param msg  msg is the network message body, executorSupport.getExecutor needs it, and gets important information from it to get executor
     * @return
     */
    public ExecutorService getSharedExecutorService(Object msg) {
        Executor executor = executorSupport.getExecutor(msg);
        return executor != null ? (ExecutorService) executor : getSharedExecutorService();
    }

    /**
     * 读取共享执行器服务。
     * {@code url.getApplicationModel() == null || url.getApplicationModel().isDestroyed()} 成立时返回 {@code GlobalResourcesRepository.getGlobalExecutorService()}。
     *
     * get the shared executor for current Server or Client
     *
     * @return
     */
    public ExecutorService getSharedExecutorService() {
        // Application may be destroyed before channel disconnected, avoid create new application model
        // see https://github.com/apache/dubbo/issues/9127
        if (url.getApplicationModel() == null || url.getApplicationModel().isDestroyed()) {
            return GlobalResourcesRepository.getGlobalExecutorService();
        }

        // note: url.getOrDefaultApplicationModel() may create new application model
        ApplicationModel applicationModel = url.getOrDefaultApplicationModel();

        ExecutorRepository executorRepository = ExecutorRepository.getInstance(applicationModel);

        ExecutorService executor = executorRepository.getExecutor(url);

        if (executor == null) {
            executor = executorRepository.createExecutorIfAbsent(url);
        }

        return executor;
    }

    /**
     * 读取线程池。结果取自 {@code getSharedExecutorService()}。
     *
     * @return 线程池
     */
    @Deprecated
    public ExecutorService getExecutorService() {
        return getSharedExecutorService();
    }
}
