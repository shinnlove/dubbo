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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.rpc.RpcContext;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.INTERNAL_ERROR;
import static org.apache.dubbo.common.logger.LoggerFactory.getErrorTypeAwareLogger;

/**
 * HTTP 消息与传输中的 {@code AbstractServerHttpChannelObserver}。
 * 承接 {@link org.apache.dubbo.remoting.http12.ServerHttpChannelObserver} 的约定。
 * 主要处理入口为 {@code resolveStatusCode}。
 */
public abstract class AbstractServerHttpChannelObserver<H extends HttpChannel> implements ServerHttpChannelObserver<H> {

    /** 记录 AbstractServerHttpChannelObserver 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = getErrorTypeAwareLogger(AbstractServerHttpChannelObserver.class);

    /** HTTP通道。保存 {@link #getHttpChannel} 返回的值。 */
    private final H httpChannel;

    /** 由 {@link #addHeadersCustomizer} 添加元素的{@code List<BiConsumer<HttpHeaders, Throwable>>}。 */
    private List<BiConsumer<HttpHeaders, Throwable>> headersCustomizers;

    /** 由 {@link #addTrailersCustomizer} 添加元素的{@code List<BiConsumer<HttpHeaders, Throwable>>}。 */
    private List<BiConsumer<HttpHeaders, Throwable>> trailersCustomizers;

    /** 由 {@link #setExceptionCustomizer} 更新的状态。 */
    private Function<Throwable, ?> exceptionCustomizer;

    /** 响应编码器。由 {@link #setResponseEncoder} 更新，{@link #getResponseEncoder} 读取。 */
    private HttpMessageEncoder responseEncoder;

    /** 由 {@link #sendMetadata} 更新，{@link #isHeaderSent} 读取。 */
    private boolean headerSent;

    /** 完成状态。由 {@code onCompleted} 更新的状态。 */
    private boolean completed;

    /** 关闭标志。由 {@link #closed} 更新的状态。 */
    private boolean closed;

    /**
     * 构造时保存HTTP通道。
     *
     * @param httpChannel HTTP通道
     */
    protected AbstractServerHttpChannelObserver(H httpChannel) {
        this.httpChannel = httpChannel;
    }

    /**
     * 读取HTTP通道。
     *
     * @see org.apache.dubbo.remoting.http12.ServerHttpChannelObserver#getHttpChannel
     */
    @Override
    public H getHttpChannel() {
        return httpChannel;
    }

    /**
     * 通过 {@code headersCustomizers} 追加条目。
     *
     * @see org.apache.dubbo.remoting.http12.ServerHttpChannelObserver#addHeadersCustomizer
     */
    @Override
    public void addHeadersCustomizer(BiConsumer<HttpHeaders, Throwable> headersCustomizer) {
        if (headersCustomizers == null) {
            headersCustomizers = new ArrayList<>();
        }
        headersCustomizers.add(headersCustomizer);
    }

    /**
     * 通过 {@code trailersCustomizers} 追加条目。
     *
     * @see org.apache.dubbo.remoting.http12.ServerHttpChannelObserver#addTrailersCustomizer
     */
    @Override
    public void addTrailersCustomizer(BiConsumer<HttpHeaders, Throwable> trailersCustomizer) {
        if (trailersCustomizers == null) {
            trailersCustomizers = new ArrayList<>();
        }
        trailersCustomizers.add(trailersCustomizer);
    }

    /**
     * 将 {@code exceptionCustomizer} 保存到字段 {@code exceptionCustomizer}。
     *
     * @see org.apache.dubbo.remoting.http12.ServerHttpChannelObserver#setExceptionCustomizer
     */
    @Override
    public void setExceptionCustomizer(Function<Throwable, ?> exceptionCustomizer) {
        this.exceptionCustomizer = exceptionCustomizer;
    }

    /**
     * 读取响应编码器。
     *
     * @return 响应编码器
     */
    public HttpMessageEncoder getResponseEncoder() {
        return responseEncoder;
    }

    /**
     * 设置响应编码器。
     *
     * @param responseEncoder 响应编码器
     */
    public void setResponseEncoder(HttpMessageEncoder responseEncoder) {
        this.responseEncoder = responseEncoder;
    }

    /**
     * 处理下一项。{@code closed} 成立时直接结束处理。
     *
     * @param data 数据
     * @see org.apache.dubbo.common.stream.StreamObserver#onNext
     */
    @Override
    public final void onNext(Object data) {
        if (closed) {
            return;
        }
        try {
            doOnNext(data);
        } catch (Throwable t) {
            LOGGER.warn(INTERNAL_ERROR, "", "", "Error while doOnNext", t);
            Throwable throwable = t;
            try {
                doOnError(throwable);
            } catch (Throwable t1) {
                LOGGER.warn(INTERNAL_ERROR, "", "", "Error while doOnError, original error: " + throwable, t1);
                throwable = t1;
            }
            onCompleted(throwable);
        }
    }

    /**
     * 处理错误。{@code closed} 成立时直接结束处理。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.common.stream.StreamObserver#onError
     */
    @Override
    public final void onError(Throwable throwable) {
        if (closed) {
            return;
        }
        try {
            throwable = customizeError(throwable);
            if (throwable == null) {
                return;
            }
        } catch (Throwable t) {
            LOGGER.warn(INTERNAL_ERROR, "", "", "Error while handleError, original error: " + throwable, t);
            throwable = t;
        }

        try {
            doOnError(throwable);
        } catch (Throwable t) {
            LOGGER.warn(INTERNAL_ERROR, "", "", "Error while doOnError, original error: " + throwable, t);
            throwable = t;
        }
        onCompleted(throwable);
    }

    /**
     * 处理完成状态。{@code closed} 成立时直接结束处理。
     *
     * @see org.apache.dubbo.common.stream.StreamObserver#onCompleted
     */
    @Override
    public final void onCompleted() {
        if (closed) {
            return;
        }
        onCompleted(null);
    }

    /**
     * 处理下一项。其中解析状态代码的步骤交给 {@link #resolveStatusCode}。
     *
     * @param data 数据
     */
    protected void doOnNext(Object data) throws Throwable {
        int statusCode = resolveStatusCode(data);
        if (!headerSent) {
            sendMetadata(buildMetadata(statusCode, data, null, HttpOutputMessage.EMPTY_MESSAGE));
        }
        sendMessage(buildMessage(statusCode, data)).whenComplete((unused, throwable) -> {
            if (throwable != null) {
                LOGGER.error(INTERNAL_ERROR, "", "", "Failed to send message on channel " + httpChannel, throwable);
            }
        });
    }

    /**
     * 解析状态代码。相关处理委托给 {@code HttpStatus.OK.getCode}。
     *
     * @param data 数据
     */
    protected final int resolveStatusCode(Object data) {
        if (data instanceof HttpResult) {
            int status = ((HttpResult<?>) data).getStatus();
            if (status >= 100) {
                return status;
            }
        }
        return HttpStatus.OK.getCode();
    }

    /**
     * 构造元数据。其中编码HTTP元数据的步骤交给 {@link #encodeHttpMetadata}。
     *
     * @param statusCode 状态代码
     * @param data 数据
     * @param throwable 异常对象
     * @param message 消息
     */
    protected final HttpMetadata buildMetadata(
            int statusCode, Object data, Throwable throwable, HttpOutputMessage message) {
        HttpResponse response = RpcContext.getServiceContext().getResponse(HttpResponse.class);
        HttpMetadata metadata = encodeHttpMetadata(message == null);
        HttpHeaders headers = metadata.headers();
        if (response != null && response.headers() != null) {
            headers.set(response.headers());
        }
        headers.set(HttpHeaderNames.STATUS.getKey(), HttpUtils.toStatusString(statusCode));
        if (message != null) {
            headers.set(HttpHeaderNames.CONTENT_TYPE.getKey(), responseEncoder.contentType());
        }
        customizeHeaders(headers, throwable, message);
        if (data instanceof HttpResult) {
            HttpResult<?> result = (HttpResult<?>) data;
            if (result.getHeaders() != null) {
                headers.set(result.getHeaders());
            }
        }
        return metadata;
    }

    /**
     * 编码HTTP元数据。
     */
    protected abstract HttpMetadata encodeHttpMetadata(boolean endStream);

    protected void customizeHeaders(HttpHeaders headers, Throwable throwable, HttpOutputMessage message) {
        List<BiConsumer<HttpHeaders, Throwable>> headersCustomizers = this.headersCustomizers;
        if (headersCustomizers != null) {
            for (int i = 0, size = headersCustomizers.size(); i < size; i++) {
                headersCustomizers.get(i).accept(headers, throwable);
            }
        }
    }

    /**
     * 发送元数据。{@code headerSent} 成立时直接结束处理。
     *
     * @param metadata 元数据
     */
    protected final void sendMetadata(HttpMetadata metadata) {
        if (headerSent) {
            return;
        }
        getHttpChannel().writeHeader(metadata);
        headerSent = true;
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Http response headers sent: " + metadata.headers());
        }
    }

    /**
     * 构造消息。
     * {@code statusCode < 200 || statusCode == 204 || statusCode == 304} 成立时返回 {@code null}。
     *
     * @param statusCode 状态代码
     * @param data 数据
     */
    protected HttpOutputMessage buildMessage(int statusCode, Object data) throws Throwable {
        if (statusCode < 200 || statusCode == 204 || statusCode == 304) {
            return null;
        }
        if (data instanceof HttpResult) {
            data = ((HttpResult<?>) data).getBody();
        }
        if (data == null && statusCode != 200) {
            return null;
        }

        if (LOGGER.isDebugEnabled()) {
            try {
                String text;
                if (data instanceof byte[]) {
                    text = new String((byte[]) data, StandardCharsets.UTF_8);
                } else {
                    text = JsonUtils.toJson(data);
                }
                LOGGER.debug("Http response body sent: '{}' by [{}]", text, httpChannel);
            } catch (Throwable ignored) {
            }
        }
        HttpOutputMessage message = encodeHttpOutputMessage(data);
        try {
            preOutputMessage(message);
            responseEncoder.encode(message.getBody(), data);
        } catch (Throwable t) {
            message.close();
            throw t;
        }
        return message;
    }

    /**
     * 编码HTTP输出消息。结果取自 {@code getHttpChannel().newOutputMessage()}。
     *
     * @param data 数据
     */
    protected HttpOutputMessage encodeHttpOutputMessage(Object data) {
        return getHttpChannel().newOutputMessage();
    }

    /**
     * 发送消息。消息为空时返回 {@code CompletableFuture.completedFuture(null)}。
     *
     * @param message 消息
     * @return 表示后续完成结果的 Future
     */
    protected CompletableFuture<Void> sendMessage(HttpOutputMessage message) throws Throwable {
        if (message == null) {
            return CompletableFuture.completedFuture(null);
        }
        CompletableFuture<Void> future = getHttpChannel().writeMessage(message);
        postOutputMessage(message);
        return future;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    protected void preOutputMessage(HttpOutputMessage message) throws Throwable {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param message 消息
     */
    protected void postOutputMessage(HttpOutputMessage message) throws Throwable {}

    /**
     * {@code exceptionCustomizer}为空时返回 {@code throwable}。
     * 其中处理下一项的步骤交给 {@link #onNext}。
     *
     * @param throwable 异常对象
     */
    protected Throwable customizeError(Throwable throwable) {
        if (exceptionCustomizer == null) {
            return throwable;
        }
        Object result = exceptionCustomizer.apply(throwable);
        if (result == null) {
            return throwable;
        }
        if (result instanceof Throwable) {
            return (Throwable) result;
        }
        onNext(result);
        return null;
    }

    /**
     * 处理错误。其中解析错误状态代码的步骤交给 {@link #resolveErrorStatusCode}。
     *
     * @param throwable 异常对象
     */
    protected void doOnError(Throwable throwable) throws Throwable {
        int statusCode = resolveErrorStatusCode(throwable);
        Object data = buildErrorResponse(statusCode, throwable);
        if (!headerSent) {
            sendMetadata(buildMetadata(statusCode, data, throwable, HttpOutputMessage.EMPTY_MESSAGE));
        }
        sendMessage(buildMessage(statusCode, data)).whenComplete((unused, t) -> {
            if (t != null) {
                LOGGER.error(INTERNAL_ERROR, "", "", "Failed to send error message on channel " + httpChannel, t);
            }
        });
    }

    /**
     * 解析错误状态代码。异常对象为空时返回 {@code HttpStatus.OK.getCode()}。
     *
     * @param throwable 异常对象
     */
    protected final int resolveErrorStatusCode(Throwable throwable) {
        if (throwable == null) {
            return HttpStatus.OK.getCode();
        }
        if (throwable instanceof HttpStatusException) {
            return ((HttpStatusException) throwable).getStatusCode();
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.getCode();
    }

    /**
     * 构造错误响应。内部调用 {@link #getDisplayMessage}。
     *
     * @param statusCode 状态代码
     * @param throwable 异常对象
     */
    protected final ErrorResponse buildErrorResponse(int statusCode, Throwable throwable) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setStatus(HttpUtils.toStatusString(statusCode));
        if (throwable instanceof HttpStatusException) {
            errorResponse.setMessage(((HttpStatusException) throwable).getDisplayMessage());
        } else {
            errorResponse.setMessage(getDisplayMessage(throwable));
        }
        return errorResponse;
    }

    /**
     * 该实现固定返回 {@code "Internal Server Error"}。
     *
     * @param throwable 异常对象
     */
    protected String getDisplayMessage(Throwable throwable) {
        return "Internal Server Error";
    }

    /**
     * 处理完成状态。{@code completed} 成立时直接结束处理。
     *
     * @param throwable 异常对象
     */
    protected void onCompleted(Throwable throwable) {
        if (completed) {
            return;
        }
        doOnCompleted(throwable);
        completed = true;
    }

    /**
     * 处理完成状态。{@code trailerMetadata}为空时直接结束处理。
     *
     * @param throwable 异常对象
     */
    protected void doOnCompleted(Throwable throwable) {
        HttpMetadata trailerMetadata = encodeTrailers(throwable);
        if (trailerMetadata == null) {
            return;
        }
        HttpHeaders headers = trailerMetadata.headers();
        if (!headerSent) {
            headers.set(HttpHeaderNames.STATUS.getKey(), HttpUtils.toStatusString(resolveErrorStatusCode(throwable)));
            headers.set(HttpHeaderNames.CONTENT_TYPE.getKey(), getContentType());
        }
        customizeTrailers(headers, throwable);
        getHttpChannel().writeHeader(trailerMetadata);
        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Http response trailers sent: " + headers);
        }
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param throwable 异常对象
     */
    protected HttpMetadata encodeTrailers(Throwable throwable) {
        return null;
    }

    /**
     * 读取内容类型。结果取自 {@code responseEncoder.contentType()}。
     *
     * @return 内容类型
     */
    protected String getContentType() {
        return responseEncoder.contentType();
    }

    /**
     * 返回字段 {@code headerSent}。
     *
     * @return 条件是否成立
     */
    protected boolean isHeaderSent() {
        return headerSent;
    }

    protected void customizeTrailers(HttpHeaders headers, Throwable throwable) {
        List<BiConsumer<HttpHeaders, Throwable>> trailersCustomizers = this.trailersCustomizers;
        if (trailersCustomizers != null) {
            for (int i = 0, size = trailersCustomizers.size(); i < size; i++) {
                trailersCustomizers.get(i).accept(headers, throwable);
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code closed()}。
     *
     * @see org.apache.dubbo.remoting.http12.ServerHttpChannelObserver#close
     */
    @Override
    public void close() {
        closed();
    }

    /**
     * 将 {@code true} 保存到字段 {@code closed}。
     */
    protected final void closed() {
        closed = true;
    }
}
