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
package org.apache.dubbo.rpc.protocol.tri.h12;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.constants.LoggerCodeConstants;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.logger.FluentLogger;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.common.threadpool.serial.SerializingExecutor;
import org.apache.dubbo.common.utils.MethodUtils;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpInputMessage;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.HttpTransportListener;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.MethodMetadata;
import org.apache.dubbo.rpc.HeaderFilter;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.protocol.tri.DescriptorUtils;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.RpcInvocationBuildContext;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcCompositeCodec;
import org.apache.dubbo.rpc.protocol.tri.route.DefaultRequestRouter;
import org.apache.dubbo.rpc.protocol.tri.route.RequestRouter;
import org.apache.dubbo.rpc.protocol.tri.stream.StreamUtils;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpTransportListener} 的约定。
 */
public abstract class AbstractServerTransportListener<HEADER extends RequestMetadata, MESSAGE extends HttpInputMessage>
        implements HttpTransportListener<HEADER, MESSAGE> {

    /** 记录 AbstractServerTransportListener 的运行日志。 */
    private static final FluentLogger LOGGER = FluentLogger.of(AbstractServerTransportListener.class);

    /** 字符串常量，取值为 {@code "HEADER_FILTERS_CACHE"}。 */
    private static final String HEADER_FILTERS_CACHE = "HEADER_FILTERS_CACHE";

    /** 框架作用域模型。保存 {@link #getFrameworkModel} 返回的值。 */
    private final FrameworkModel frameworkModel;

    private final URL url;

    /** HTTP通道。 */
    private final HttpChannel httpChannel;

    /** 请求路由器。 */
    private final RequestRouter requestRouter;

    /** 保存 {@link #getExceptionCustomizerWrapper} 返回的值。 */
    private final ExceptionCustomizerWrapper exceptionCustomizerWrapper;

    /** 执行器。保存 {@code getExecutor} 返回的值。 */
    private Executor executor;

    /** HTTP元数据。由 {@link #onMetadata} 更新，{@link #getHttpMetadata} 读取。 */
    private HEADER httpMetadata;

    /** 上下文。由 {@link #doRoute} 更新，{@link #getContext} 读取。 */
    private RpcInvocationBuildContext context;

    /** 由 {@link #onMetadata} 更新的状态。 */
    private long receivedNanos;

    private long dispatchedNanos;

    /** 由 {@link #buildRpcInvocation} 更新的状态。 */
    private DiagnosticSpan diagnosticSpan;

    /** HTTP消息监听器。由 {@link #setHttpMessageListener} 更新的状态。 */
    private HttpMessageListener httpMessageListener;

    /**
     * 构造时保存框架作用域模型、URL、HTTP通道。
     *
     * @param frameworkModel 框架作用域模型
     * @param url 本次操作使用的 URL
     * @param httpChannel HTTP通道
     */
    protected AbstractServerTransportListener(FrameworkModel frameworkModel, URL url, HttpChannel httpChannel) {
        this.frameworkModel = frameworkModel;
        this.url = url;
        this.httpChannel = httpChannel;
        requestRouter = frameworkModel.getOrRegisterBean(DefaultRequestRouter.class);
        exceptionCustomizerWrapper = new ExceptionCustomizerWrapper(frameworkModel);
    }

    /**
     * 处理元数据。内部调用 {@link #onBeforeMetadata}。
     *
     * @param metadata 元数据
     * @see org.apache.dubbo.remoting.http12.HttpTransportListener#onMetadata
     */
    @Override
    public final void onMetadata(HEADER metadata) {
        receivedNanos = System.nanoTime();
        httpMetadata = metadata;
        exceptionCustomizerWrapper.setMetadata(metadata);

        try {
            onBeforeMetadata(metadata);
        } catch (Throwable t) {
            logError(t);
            onMetadataError(metadata, t);
            return;
        }

        try {
            executor = initializeExecutor(url, metadata);
        } catch (Throwable t) {
            LOGGER.error(LoggerCodeConstants.COMMON_ERROR_USE_THREAD_POOL, "Initialize executor failed.", t);
            onError(t);
            return;
        }
        if (executor == null) {
            LOGGER.internalError("Executor must not be null.");
            onError(new NullPointerException("Initialize executor return null"));
            return;
        }

        executor.execute(() -> {
            dispatchedNanos = System.nanoTime();
            try {
                onPrepareMetadata(metadata);
                setHttpMessageListener(buildHttpMessageListener());
                onMetadataCompletion(metadata);
            } catch (Throwable t) {
                logError(t);
                onMetadataError(metadata, t);
            }
        });
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code doRoute(metadata)}。
     *
     * @param metadata 元数据
     */
    protected void onBeforeMetadata(HEADER metadata) {
        doRoute(metadata);
    }

    /**
     * 上下文为空时抛出 {@code HttpStatusException}。
     * 相关处理委托给 {@code exceptionCustomizerWrapper.setMethodDescriptor}。
     *
     * @param metadata 元数据
     */
    protected final void doRoute(HEADER metadata) {
        context = requestRouter.route(url, metadata, httpChannel);
        if (context == null) {
            throw new HttpStatusException(HttpStatus.NOT_FOUND.getCode(), "Invoker not found");
        }
        exceptionCustomizerWrapper.setMethodDescriptor(context.getMethodDescriptor());
    }

    /**
     * 将 {@code context.getInvoker().getUrl()} 保存到字段 {@code url}。
     *
     * @param url 本次操作使用的 URL
     * @param metadata 元数据
     */
    protected Executor initializeExecutor(URL url, HEADER metadata) {
        url = context.getInvoker().getUrl();
        return getExecutor(url, url);
    }

    /**
     * 读取执行器。相关处理委托给 {@code ExecutorRepository.getInstance}。
     *
     * @param url 本次操作使用的 URL
     * @param data 数据
     * @return 执行器
     */
    protected final Executor getExecutor(URL url, Object data) {
        return new SerializingExecutor(ExecutorRepository.getInstance(url.getOrDefaultApplicationModel())
                .getExecutorSupport(url)
                .getExecutor(data));
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param metadata 元数据
     */
    protected void onPrepareMetadata(HEADER metadata) {
        // default no op
    }

    /**
     * 构造HTTP消息监听器。
     */
    protected abstract HttpMessageListener buildHttpMessageListener();

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param metadata 元数据
     */
    protected void onMetadataCompletion(HEADER metadata) {
        // default no op
    }

    /**
     * 处理元数据错误。内部调用 {@link #initializeAltSvc}。
     *
     * @param metadata 元数据
     * @param throwable 异常对象
     */
    protected void onMetadataError(HEADER metadata, Throwable throwable) {
        DiagnosticSpan.observe(
                diagnosticSpan,
                "provider.prepare",
                "failure",
                RpcDiagnostics.reason(throwable),
                RpcDiagnostics.fields("exceptionType", throwable.getClass().getName(), "protocol", "tri"));
        initializeAltSvc(url);
        onError(throwable);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * <a href="https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Alt-Svc">Alt-Svc</a>
     *
     * @param url 本次操作使用的 URL
     */
    protected void initializeAltSvc(URL url) {}

    /**
     * 处理数据。内部调用 {@link #onDataReceived}。
     *
     * @param input 输入
     * @see org.apache.dubbo.remoting.http12.HttpTransportListener#onData
     */
    @Override
    public final void onData(MESSAGE input) {
        MESSAGE message = onDataReceived(input);
        if (executor == null) {
            onDataFinally(message);
            return;
        }
        try {
            executor.execute(() -> {
                try {
                    doOnData(message);
                } catch (Throwable t) {
                    logError(t);
                    onError(message, t);
                } finally {
                    onDataFinally(message);
                }
            });
        } catch (RejectedExecutionException e) {
            try {
                onError(message, e);
            } finally {
                onDataFinally(message);
            }
        }
    }

    /**
     * 返回路径中使用 {@code message} 作为结果。
     *
     * Prepare ownership of DATA before submission, including submissions that never execute.
     *
     * @param message 消息
     */
    protected MESSAGE onDataReceived(MESSAGE message) {
        return message;
    }

    /**
     * 处理数据。HTTP消息监听器为空时直接结束处理。
     *
     * @param message 消息
     */
    protected void doOnData(MESSAGE message) {
        if (httpMessageListener == null) {
            return;
        }
        onPrepareData(message);
        onDataMessage(message, httpMessageListener);
        onDataCompletion(message);
    }

    /**
     * 处理数据消息。具体调用 {@code listener.onMessage(message.getBody())}。
     *
     * @param message 消息
     * @param listener 监听器
     */
    protected void onDataMessage(MESSAGE message, HttpMessageListener listener) {
        listener.onMessage(message.getBody());
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    protected void onPrepareData(MESSAGE message) {
        // default no op
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    protected void onDataCompletion(MESSAGE message) {
        // default no op
    }

    /**
     * 其中处理错误的步骤交给 {@code onError}。
     *
     * @param message 消息
     */
    protected void onDataFinally(MESSAGE message) {
        try {
            message.close();
        } catch (Exception e) {
            onError(e);
        }
    }

    /**
     * 处理错误。具体调用 {@code onError(throwable)}。
     *
     * @param message 消息
     * @param throwable 异常对象
     */
    protected void onError(MESSAGE message, Throwable throwable) {
        onError(throwable);
    }

    /**
     * 处理错误。相关处理委托给 {@code ExceptionUtils.wrap}。
     *
     * @param throwable 异常对象
     */
    protected void onError(Throwable throwable) {
        throw ExceptionUtils.wrap(throwable);
    }

    /**
     * 相关处理委托给 {@code ExceptionUtils.unwrap}。
     */
    private void logError(Throwable t) {
        Supplier<String> msg = () -> {
            StringBuilder sb = new StringBuilder(128);
            sb.append("An error occurred while processing the http request with ")
                    .append(getClass().getSimpleName())
                    .append(", ")
                    .append(httpMetadata);
            if (TripleProtocol.VERBOSE_ENABLED) {
                sb.append(", headers=").append(httpMetadata.headers());
            }
            if (context != null) {
                MethodDescriptor md = context.getMethodDescriptor();
                if (md != null) {
                    sb.append(", method=").append(MethodUtils.toShortString(md));
                }
                if (TripleProtocol.VERBOSE_ENABLED) {
                    Invoker<?> invoker = context.getInvoker();
                    if (invoker != null) {
                        URL url = invoker.getUrl();
                        Object service = url.getServiceModel().getProxyObject();
                        sb.append(", service=")
                                .append(service.getClass().getSimpleName())
                                .append('@')
                                .append(Integer.toHexString(System.identityHashCode(service)))
                                .append(", url='")
                                .append(url)
                                .append('\'');
                    }
                }
            }
            return sb.toString();
        };
        Throwable th = ExceptionUtils.unwrap(t);
        LOGGER.msg(msg).log(exceptionCustomizerWrapper.resolveLogLevel(th), th);
    }

    /**
     * 构造本次RPC调用描述。其中设置方法描述符的步骤交给 {@link #setMethodDescriptor}。
     *
     * @param context 上下文
     */
    protected final RpcInvocation buildRpcInvocation(RpcInvocationBuildContext context) {
        MethodDescriptor methodDescriptor = context.getMethodDescriptor();
        if (methodDescriptor == null) {
            methodDescriptor = DescriptorUtils.findMethodDescriptor(
                    context.getServiceDescriptor(), context.getMethodName(), context.isHasStub());
            setMethodDescriptor(methodDescriptor);
        }
        MethodMetadata methodMetadata = context.getMethodMetadata();
        if (methodMetadata == null) {
            methodMetadata = MethodMetadata.fromMethodDescriptor(methodDescriptor);
            context.setMethodMetadata(methodMetadata);
        }

        Invoker<?> invoker = context.getInvoker();
        URL url = invoker.getUrl();
        RpcInvocation inv = new RpcInvocation(
                url.getServiceModel(),
                methodDescriptor.getMethodName(),
                context.getServiceDescriptor().getInterfaceName(),
                url.getProtocolServiceKey(),
                methodDescriptor.getParameterClasses(),
                new Object[0]);
        inv.setTargetServiceUniqueName(url.getServiceKey());
        inv.setReturnTypes(methodDescriptor.getReturnTypes());
        inv.setObjectAttachments(StreamUtils.toAttachments(httpMetadata.headers()));
        inv.put(DiagnosticSpan.QUEUE_NANOS, Math.max(0, dispatchedNanos - receivedNanos));
        diagnosticSpan = RpcDiagnostics.prepareProvider(url, inv);
        if (context.getHttpMessageDecoder() instanceof GrpcCompositeCodec) {
            ((GrpcCompositeCodec) context.getHttpMessageDecoder()).setDiagnosticSpan(diagnosticSpan);
        }
        if (context.getHttpMessageEncoder() instanceof GrpcCompositeCodec) {
            ((GrpcCompositeCodec) context.getHttpMessageEncoder()).setDiagnosticSpan(diagnosticSpan);
        }
        inv.put(TripleConstants.REMOTE_ADDRESS_KEY, httpChannel.remoteAddress());
        inv.getAttributes().putAll(context.getAttributes());
        String consumerAppName = httpMetadata.header(TripleHeaderEnum.CONSUMER_APP_NAME_KEY.getKey());
        if (consumerAppName != null) {
            inv.put(TripleHeaderEnum.CONSUMER_APP_NAME_KEY, consumerAppName);
        }

        // customizer RpcInvocation
        HeaderFilter[] headerFilters =
                UrlUtils.computeServiceAttribute(invoker.getUrl(), HEADER_FILTERS_CACHE, this::loadHeaderFilters);
        if (headerFilters == null) {
            headerFilters = this.loadHeaderFilters(invoker.getUrl());
        }
        for (HeaderFilter headerFilter : headerFilters) {
            headerFilter.invoke(invoker, inv);
        }

        initializeAltSvc(url);

        return onBuildRpcInvocationCompletion(inv);
    }

    /**
     * 相关处理委托给 {@code headerFilters.toArray}。
     *
     * @param url 本次操作使用的 URL
     */
    private HeaderFilter[] loadHeaderFilters(URL url) {
        List<HeaderFilter> headerFilters = frameworkModel
                .getExtensionLoader(HeaderFilter.class)
                .getActivateExtension(url, CommonConstants.HEADER_FILTER_KEY);
        LOGGER.info("Header filters for [{}] loaded: {}", url, headerFilters);
        return headerFilters.toArray(new HeaderFilter[0]);
    }

    /**
     * 通过 {@code invocation} 记录键值映射。
     *
     * @param invocation 本次调用描述
     */
    protected RpcInvocation onBuildRpcInvocationCompletion(RpcInvocation invocation) {
        String timeoutString = httpMetadata.header(TripleHeaderEnum.SERVICE_TIMEOUT.getKey());
        try {
            if (timeoutString != null) {
                Long timeout = Long.parseLong(timeoutString);
                invocation.put(CommonConstants.TIMEOUT_KEY, timeout);
            }
        } catch (Throwable t) {
            LOGGER.warn(
                    LoggerCodeConstants.PROTOCOL_FAILED_PARSE,
                    "Failed to parse request timeout set from: {}, service={}, method={}",
                    timeoutString,
                    context.getServiceDescriptor().getInterfaceName(),
                    context.getMethodName());
        }
        return invocation;
    }

    /**
     * 读取框架作用域模型。
     *
     * @return 框架作用域模型
     */
    protected final FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 返回字段 {@code exceptionCustomizerWrapper}。
     */
    protected final ExceptionCustomizerWrapper getExceptionCustomizerWrapper() {
        return exceptionCustomizerWrapper;
    }

    /**
     * 读取HTTP元数据。
     *
     * @return HTTP元数据
     */
    protected final HEADER getHttpMetadata() {
        return httpMetadata;
    }

    /**
     * 读取上下文。
     *
     * @return 上下文
     */
    public final RpcInvocationBuildContext getContext() {
        return context;
    }

    /**
     * 设置HTTP消息监听器。
     *
     * @param httpMessageListener HTTP消息监听器
     */
    protected final void setHttpMessageListener(HttpMessageListener httpMessageListener) {
        this.httpMessageListener = httpMessageListener;
    }

    /**
     * 返回路径中使用 {@code exceptionCustomizerWrapper::customize} 作为结果。
     */
    protected Function<Throwable, Object> getExceptionCustomizer() {
        return exceptionCustomizerWrapper::customize;
    }

    /**
     * 设置方法描述符。相关处理委托给 {@code context.setMethodDescriptor}。
     *
     * @param methodDescriptor 方法描述符
     */
    protected void setMethodDescriptor(MethodDescriptor methodDescriptor) {
        context.setMethodDescriptor(methodDescriptor);
        exceptionCustomizerWrapper.setMethodDescriptor(methodDescriptor);
    }

    /**
     * 读取执行器。
     *
     * @return 执行器
     */
    protected Executor getExecutor() {
        return executor;
    }
}
