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
package org.apache.dubbo.rpc.protocol.tri.servlet;

import org.apache.dubbo.common.io.StreamUtils;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.HttpVersion;
import org.apache.dubbo.remoting.http12.h1.Http1InputMessage;
import org.apache.dubbo.remoting.http12.h1.Http1ServerTransportListener;
import org.apache.dubbo.remoting.http12.h2.Http2InputMessageFrame;
import org.apache.dubbo.remoting.http12.h2.Http2ServerTransportListenerFactory;
import org.apache.dubbo.remoting.http12.h2.Http2TransportListener;
import org.apache.dubbo.rpc.PathResolver;
import org.apache.dubbo.rpc.TriRpcStatus.Code;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.RequestPath;
import org.apache.dubbo.rpc.protocol.tri.ServletExchanger;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcHeaderNames;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcHttp2ServerTransportListener;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcUtils;
import org.apache.dubbo.rpc.protocol.tri.h12.http1.DefaultHttp11ServerTransportListenerFactory;
import org.apache.dubbo.rpc.protocol.tri.h12.http2.GenericHttp2ServerTransportListenerFactory;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.DefaultRequestMappingRegistry;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingRegistry;

import javax.servlet.AsyncContext;
import javax.servlet.AsyncEvent;
import javax.servlet.AsyncListener;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ReadListener;
import javax.servlet.ServletException;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.WriteListener;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Set;

import static org.apache.dubbo.rpc.protocol.tri.TripleConstants.UPGRADE_HEADER_KEY;

/**
 * Triple 协议调用中的过滤器。承接 {@code Filter} 的约定。
 */
public class TripleFilter implements Filter {

    /** 记录 TripleFilter 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(TripleFilter.class);

    /** 服务路径解析器。由 {@link #init} 更新的状态。 */
    private PathResolver pathResolver;

    /** 映射注册中心。 */
    private RequestMappingRegistry mappingRegistry;

    /**
     * 相关处理委托给 {@code FrameworkModel.defaultModel}。
     *
     * @param config 配置
     */
    @Override
    public void init(FilterConfig config) {
        FrameworkModel frameworkModel = FrameworkModel.defaultModel();
        pathResolver = frameworkModel.getDefaultExtension(PathResolver.class);
        mappingRegistry = frameworkModel.getOrRegisterBean(DefaultRequestMappingRegistry.class);
    }

    /**
     * 其中检查当前对象是否包含gRPC映射的步骤交给 {@link #hasGrpcMapping}。
     *
     * @param chain 链
     */
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws ServletException, IOException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        boolean isHttp2 = HttpVersion.HTTP2.getProtocol().equals(request.getProtocol());
        if (isHttp2) {
            if (hasGrpcMapping(request) || mappingRegistry.exists(request.getRequestURI(), request.getMethod())) {
                handleHttp2(request, response);
                return;
            }
        } else {
            if (notUpgradeRequest(request) && mappingRegistry.exists(request.getRequestURI(), request.getMethod())) {
                handleHttp1(request, response);
                return;
            }
        }

        chain.doFilter(request, response);
    }

    /**
     * 内部调用 {@link #determineHttp2ServerTransportListenerFactory}。
     *
     * @param request 请求
     * @param response 响应
     */
    private void handleHttp2(HttpServletRequest request, HttpServletResponse response) {
        AsyncContext context = request.startAsync(request, response);
        ServletStreamChannel channel = new ServletStreamChannel(request, response, context);
        try {
            Http2TransportListener listener = determineHttp2ServerTransportListenerFactory(request.getContentType())
                    .newInstance(channel, ServletExchanger.getUrl(), FrameworkModel.defaultModel());

            boolean isGrpc = listener instanceof GrpcHttp2ServerTransportListener;
            channel.setGrpc(isGrpc);
            context.setTimeout(resolveTimeout(request, isGrpc));
            context.addListener(new TripleAsyncListener(channel));
            ServletInputStream is = request.getInputStream();
            is.setReadListener(new TripleReadListener(listener, channel, is));
            response.getOutputStream().setWriteListener(new TripleWriteListener(channel));

            listener.onMetadata(new HttpMetadataAdapter(request));
        } catch (Throwable t) {
            LOGGER.info("Failed to process request", t);
            channel.writeError(Code.UNKNOWN.code, t);
        }
    }

    /**
     * 其中解析超时时间的步骤交给 {@link #resolveTimeout}。
     *
     * @param request 请求
     * @param response 响应
     */
    private void handleHttp1(HttpServletRequest request, HttpServletResponse response) {
        AsyncContext context = request.startAsync(request, response);
        ServletStreamChannel channel = new ServletStreamChannel(request, response, context);
        try {
            Http1ServerTransportListener listener = DefaultHttp11ServerTransportListenerFactory.INSTANCE.newInstance(
                    channel, ServletExchanger.getUrl(), FrameworkModel.defaultModel());
            channel.setGrpc(false);
            context.setTimeout(resolveTimeout(request, false));
            ServletInputStream is = request.getInputStream();
            response.getOutputStream().setWriteListener(new TripleWriteListener(channel));

            listener.onMetadata(new HttpMetadataAdapter(request));
            listener.onData(new Http1InputMessage(
                    is.available() == 0 ? StreamUtils.EMPTY : new ByteArrayInputStream(StreamUtils.readBytes(is))));
        } catch (Throwable t) {
            LOGGER.info("Failed to process request", t);
            channel.writeError(Code.UNKNOWN.code, t);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}

    /**
     * 检查当前对象是否包含gRPC映射。
     * {@code !GrpcUtils.isGrpcRequest(request.getContentType())} 成立时返回 {@code false}。
     *
     * @param request 请求
     * @return 条件是否成立
     */
    private boolean hasGrpcMapping(HttpServletRequest request) {
        if (!GrpcUtils.isGrpcRequest(request.getContentType())) {
            return false;
        }

        RequestPath path = RequestPath.parse(request.getRequestURI());
        if (path == null) {
            return false;
        }

        String group = request.getHeader(TripleHeaderEnum.SERVICE_GROUP.getName());
        String version = request.getHeader(TripleHeaderEnum.SERVICE_VERSION.getName());
        return pathResolver.resolve(path.getPath(), group, version) != null;
    }

    /**
     * 检查当前状态。判定条件为 {@code request.getHeader(UPGRADE_HEADER_KEY) == null}。
     *
     * @param request 请求
     * @return 条件是否成立
     */
    private boolean notUpgradeRequest(HttpServletRequest request) {
        return request.getHeader(UPGRADE_HEADER_KEY) == null;
    }

    /**
     * 相关处理委托给 {@code FrameworkModel.defaultModel}。
     *
     * @param contentType 内容类型
     */
    private Http2ServerTransportListenerFactory determineHttp2ServerTransportListenerFactory(String contentType) {
        Set<Http2ServerTransportListenerFactory> http2ServerTransportListenerFactories = FrameworkModel.defaultModel()
                .getExtensionLoader(Http2ServerTransportListenerFactory.class)
                .getSupportedExtensionInstances();
        for (Http2ServerTransportListenerFactory factory : http2ServerTransportListenerFactories) {
            if (factory.supportContentType(contentType)) {
                return factory;
            }
        }
        return GenericHttp2ServerTransportListenerFactory.INSTANCE;
    }

    /**
     * 解析超时时间。相关处理委托给 {@code request.getHeader}。
     *
     * @param request 请求
     */
    private static int resolveTimeout(HttpServletRequest request, boolean isGrpc) {
        try {
            if (isGrpc) {
                String timeoutString = request.getHeader(GrpcHeaderNames.GRPC_TIMEOUT.getName());
                if (timeoutString != null) {
                    Long timeout = GrpcUtils.parseTimeoutToMills(timeoutString);
                    if (timeout != null) {
                        return timeout.intValue() + 2000;
                    }
                }
            } else {
                String timeoutString = request.getHeader(TripleHeaderEnum.SERVICE_TIMEOUT.getName());
                if (timeoutString != null) {
                    return Integer.parseInt(timeoutString) + 2000;
                }
            }
        } catch (Throwable ignored) {
        }
        return 0;
    }

    /**
     * Triple 协议调用中的监听器。承接 {@code AsyncListener} 的约定。
     */
    private static final class TripleAsyncListener implements AsyncListener {

        /** 流通道。 */
        private final ServletStreamChannel streamChannel;

        /**
         * 构造时保存流通道。
         *
         * @param streamChannel 流通道
         */
        TripleAsyncListener(ServletStreamChannel streamChannel) {
            this.streamChannel = streamChannel;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param event 事件
         */
        @Override
        public void onComplete(AsyncEvent event) {}

        /**
         * 处理超时时间。
         * 具体调用 {@code streamChannel.writeError(Code.DEADLINE_EXCEEDED.code, event.getThrowable())}。
         *
         * @param event 事件
         */
        @Override
        public void onTimeout(AsyncEvent event) {
            streamChannel.writeError(Code.DEADLINE_EXCEEDED.code, event.getThrowable());
        }

        /**
         * 处理错误。
         * 具体调用 {@code streamChannel.writeError(Code.CANCELLED.code, event.getThrowable())}。
         *
         * @param event 事件
         */
        @Override
        public void onError(AsyncEvent event) {
            streamChannel.writeError(Code.CANCELLED.code, event.getThrowable());
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param event 事件
         */
        @Override
        public void onStartAsync(AsyncEvent event) {}
    }

    /**
     * Triple 协议调用中的监听器。承接 {@code ReadListener} 的约定。
     */
    private static final class TripleReadListener implements ReadListener {

        /** 监听器。 */
        private final Http2TransportListener listener;

        /** 通道。 */
        private final ServletStreamChannel channel;

        /** 输入。 */
        private final ServletInputStream input;

        /** 缓冲区。 */
        private final byte[] buffer = new byte[4 * 1024];

        /**
         * 构造时保存监听器、通道、输入。
         *
         * @param listener 监听器
         * @param channel 通道
         * @param input 输入
         */
        TripleReadListener(Http2TransportListener listener, ServletStreamChannel channel, ServletInputStream input) {
            this.listener = listener;
            this.channel = channel;
            this.input = input;
        }

        /**
         * 处理数据可用状态。相关处理委托给 {@code input.isReady}。
         */
        @Override
        public void onDataAvailable() throws IOException {
            while (input.isReady()) {
                int length = input.read(buffer);
                if (length == -1) {
                    return;
                }
                byte[] copy = Arrays.copyOf(buffer, length);
                listener.onData(new Http2InputMessageFrame(new ByteArrayInputStream(copy), false));
            }
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code listener.onData(new Http2InputMessageFrame(StreamUtils.EMPTY, true))}。
         */
        @Override
        public void onAllDataRead() {
            listener.onData(new Http2InputMessageFrame(StreamUtils.EMPTY, true));
        }

        /**
         * 处理错误。具体调用 {@code channel.writeError(Code.CANCELLED.code, t)}。
         */
        @Override
        public void onError(Throwable t) {
            channel.writeError(Code.CANCELLED.code, t);
        }
    }

    /**
     * Triple 协议调用中的监听器。承接 {@code WriteListener} 的约定。
     */
    private static final class TripleWriteListener implements WriteListener {

        /** 通道。 */
        private final ServletStreamChannel channel;

        /**
         * 构造时保存通道。
         *
         * @param channel 通道
         */
        TripleWriteListener(ServletStreamChannel channel) {
            this.channel = channel;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code channel.onWritePossible()}。
         */
        @Override
        public void onWritePossible() {
            channel.onWritePossible();
        }

        /**
         * 处理错误。具体调用 {@code channel.writeError(Code.CANCELLED.code, t)}。
         */
        @Override
        public void onError(Throwable t) {
            channel.writeError(Code.CANCELLED.code, t);
        }
    }
}
