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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpCookie;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.remoting.http12.message.DefaultHttpResult.Builder;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import io.netty.handler.codec.DateFormatter;

/**
 * HTTP 消息与传输中的 {@code DefaultHttpResponse}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpResponse} 的约定。
 */
public class DefaultHttpResponse implements HttpResponse {

    /** 首部集合。由 {@link #reset} 更新，{@link #headers} 读取。 */
    private HttpHeaders headers;

    /** 状态。由 {@link #setStatus} 更新，{@link #status} 读取。 */
    private int status;

    /** 内容类型。由 {@link #setContentType} 更新的状态。 */
    private String contentType;

    /** 字符集。由 {@link #setContentType} 更新的状态。 */
    private String charset;

    /** 消息体。由 {@link #setBody} 更新，{@link #body} 读取。 */
    private Object body;

    /** 输出流。由 {@link #setOutputStream} 更新，{@link #outputStream} 读取。 */
    private OutputStream outputStream;

    /** 由 {@link #commit} 更新，{@link #isCommitted} 读取。 */
    private volatile boolean committed;

    /**
     * 读取状态。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#status
     */
    @Override
    public int status() {
        return status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setStatus
     */
    @Override
    public void setStatus(int status) {
        if (committed) {
            return;
        }
        this.status = status;
    }

    /**
     * 相关处理委托给 {@code headers.getFirst}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpResponse#header
     */
    @Override
    public String header(CharSequence name) {
        return headers == null ? null : headers.getFirst(name);
    }

    /**
     * 内部调用 {@link #header}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpResponse#dateHeader
     */
    @Override
    public Date dateHeader(CharSequence name) {
        String value = header(name);
        return StringUtils.isEmpty(value) ? null : DateFormatter.parseHttpDate(value);
    }

    /**
     * 返回路径中使用 {@code headers == null ? Collections.emptyList() : headers.get(name)} 作为结果。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpResponse#headerValues
     */
    @Override
    public List<String> headerValues(CharSequence name) {
        return headers == null ? Collections.emptyList() : headers.get(name);
    }

    /**
     * 检查当前对象是否包含首部。判定条件为 {@code headers != null && headers.containsKey(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpResponse#hasHeader
     */
    @Override
    public boolean hasHeader(CharSequence name) {
        return headers != null && headers.containsKey(name);
    }

    /**
     * 相关处理委托给 {@code headers.names}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#headerNames
     */
    @Override
    public Collection<String> headerNames() {
        return headers == null ? Collections.emptyList() : headers.names();
    }

    /**
     * 相关处理委托给 {@code HttpHeaders.create}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#headers
     */
    @Override
    public HttpHeaders headers() {
        if (headers == null) {
            headers = HttpHeaders.create();
        }
        return headers;
    }

    /**
     * 添加首部。{@code committed} 成立时直接结束处理。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void addHeader(CharSequence name, String value) {
        if (committed) {
            return;
        }
        headers().add(name, value);
    }

    /**
     * 添加首部。具体调用 {@code addHeader(name, DateFormatter.format(value))}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void addHeader(CharSequence name, Date value) {
        addHeader(name, DateFormatter.format(value));
    }

    /**
     * 设置首部。{@code committed} 成立时直接结束处理。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void setHeader(CharSequence name, String value) {
        if (committed) {
            return;
        }
        headers().set(name, value);
    }

    /**
     * 设置首部。具体调用 {@code setHeader(name, DateFormatter.format(value))}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void setHeader(CharSequence name, Date value) {
        setHeader(name, DateFormatter.format(value));
    }

    /**
     * 设置首部。{@code committed} 成立时直接结束处理。
     *
     * @param name 名称
     * @param values 多个值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void setHeader(CharSequence name, List<String> values) {
        if (committed) {
            return;
        }
        headers().set(name, values);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code addHeader(HttpHeaderNames.SET_COOKIE.getKey(), HttpUtils.encodeCookie(cookie))}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#addCookie
     */
    @Override
    public void addCookie(HttpCookie cookie) {
        addHeader(HttpHeaderNames.SET_COOKIE.getKey(), HttpUtils.encodeCookie(cookie));
    }

    /**
     * 内部调用 {@link #header}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#contentType
     */
    @Override
    public String contentType() {
        String contentType = this.contentType;
        if (contentType == null) {
            contentType = header(HttpHeaderNames.CONTENT_TYPE.getKey());
            contentType = contentType == null ? StringUtils.EMPTY_STRING : contentType.trim();
            this.contentType = contentType;
        }
        return contentType.isEmpty() ? null : contentType;
    }

    /**
     * 设置内容类型。{@code committed} 成立时直接结束处理。
     *
     * @param contentType 内容类型
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setContentType
     */
    @Override
    public void setContentType(String contentType) {
        if (committed) {
            return;
        }
        this.contentType = contentType;
        charset = null;
    }

    /**
     * 内容类型为空时返回 {@code null}。内部调用 {@link #contentType}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#mediaType
     */
    @Override
    public String mediaType() {
        String contentType = contentType();
        if (contentType == null) {
            return null;
        }
        int index = contentType.indexOf(';');
        return index == -1 ? contentType : contentType.substring(0, index);
    }

    /**
     * 内部调用 {@link #contentType}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#charset
     */
    @Override
    public String charset() {
        String charset = this.charset;
        if (charset == null) {
            String contentType = contentType();
            charset = HttpUtils.parseCharset(contentType);
            this.charset = charset;
        }
        return charset.isEmpty() ? null : charset;
    }

    /**
     * 设置字符集。{@code committed} 成立时直接结束处理。
     *
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setCharset
     */
    @Override
    public void setCharset(String charset) {
        if (committed) {
            return;
        }
        String contentType = contentType();
        if (contentType != null) {
            this.contentType = contentType + "; " + HttpUtils.CHARSET_PREFIX + charset;
        }
        this.charset = charset;
    }

    /**
     * 结果取自 {@code header(HttpHeaderNames.CONTENT_LANGUAGE.getKey())}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#locale
     */
    @Override
    public String locale() {
        return header(HttpHeaderNames.CONTENT_LANGUAGE.getKey());
    }

    /**
     * {@code committed} 成立时直接结束处理。其中设置首部的步骤交给 {@code setHeader}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setLocale
     */
    @Override
    public void setLocale(String locale) {
        if (committed) {
            return;
        }
        setHeader(HttpHeaderNames.CONTENT_LANGUAGE.getKey(), locale);
    }

    /**
     * 读取消息体。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#body
     */
    @Override
    public Object body() {
        return body;
    }

    /**
     * 设置消息体。
     *
     * @param body 消息体
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setBody
     */
    @Override
    public void setBody(Object body) {
        if (committed) {
            return;
        }
        this.body = body;
    }

    /**
     * 返回路径中使用 {@code outputStream} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#outputStream
     */
    @Override
    public OutputStream outputStream() {
        if (outputStream == null) {
            outputStream = new ByteArrayOutputStream(1024);
        }
        return outputStream;
    }

    /**
     * 将 {@code os} 保存到字段 {@code outputStream}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setOutputStream
     */
    @Override
    public void setOutputStream(OutputStream os) {
        if (committed) {
            return;
        }
        outputStream = os;
    }

    /**
     * 内部调用 {@link #check}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#sendRedirect
     */
    @Override
    public void sendRedirect(String location) {
        check();
        setStatus(HttpStatus.FOUND.getCode());
        setHeader(HttpHeaderNames.LOCATION.getKey(), location);
        commit();
    }

    /**
     * 发送错误。内部调用 {@link #check}。
     *
     * @param status 状态
     * @see org.apache.dubbo.remoting.http12.HttpResponse#sendError(int)
     */
    @Override
    public void sendError(int status) {
        check();
        setStatus(status);
        commit();
    }

    /**
     * 发送错误。内部调用 {@link #check}。
     *
     * @param status 状态
     * @param message 消息
     * @see org.apache.dubbo.remoting.http12.HttpResponse#sendError(int,String)
     */
    @Override
    public void sendError(int status, String message) {
        check();
        setStatus(status);
        setBody(message);
        commit();
    }

    /**
     * 判断空值条件是否成立。
     * 判定条件为 {@code status == 0 && (headers == null || headers.isEmpty()) && isContentEmpty()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#isEmpty
     */
    @Override
    public boolean isEmpty() {
        return status == 0 && (headers == null || headers.isEmpty()) && isContentEmpty();
    }

    /**
     * 判断内容空值条件是否成立。消息体有值时返回 {@code false}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#isContentEmpty
     */
    @Override
    public boolean isContentEmpty() {
        if (body != null) {
            return false;
        }
        if (outputStream != null) {
            return outputStream instanceof ByteArrayOutputStream && ((ByteArrayOutputStream) outputStream).size() == 0;
        }
        return true;
    }

    /**
     * 返回字段 {@code committed}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#isCommitted
     */
    @Override
    public boolean isCommitted() {
        return committed;
    }

    /**
     * 将 {@code true} 保存到字段 {@code committed}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#commit
     */
    @Override
    public void commit() {
        committed = true;
    }

    /**
     * 将 {@code committed} 保存到字段 {@code committed}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setCommitted
     */
    @Override
    public void setCommitted(boolean committed) {
        this.committed = committed;
    }

    /**
     * 内部调用 {@link #check}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#reset
     */
    @Override
    public void reset() {
        check();
        headers = null;
        status = 0;
        contentType = null;
        body = null;
        resetBuffer();
    }

    /**
     * 重置缓冲区。输出流为空时直接结束处理。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#resetBuffer
     */
    @Override
    public void resetBuffer() {
        check();
        if (outputStream == null) {
            return;
        }
        if (outputStream instanceof ByteArrayOutputStream) {
            ((ByteArrayOutputStream) outputStream).reset();
            return;
        }
        String name = outputStream.getClass().getName();
        throw new UnsupportedOperationException("The outputStream type [" + name + "] is not supported to reset");
    }

    /**
     * {@code committed} 成立时抛出 {@code IllegalStateException}。
     */
    private void check() {
        if (committed) {
            throw new IllegalStateException("Response already committed");
        }
    }

    /**
     * 转换为HTTP结果。相关处理委托给 {@code HttpResult.builder}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#toHttpResult
     */
    @Override
    @SuppressWarnings("unchecked")
    public HttpResult<Object> toHttpResult() {
        Builder<Object> builder = HttpResult.builder();
        int status = this.status;
        Object body = this.body;
        builder.headers(headers);

        if (body instanceof HttpResult) {
            HttpResult<Object> result = (HttpResult<Object>) body;
            if (result.getStatus() != 0) {
                status = result.getStatus();
            }
            if (result.getBody() != null) {
                body = result.getBody();
            }
            builder.headers(result.getHeaders());
        }

        return builder.status(status == 0 ? HttpStatus.OK.getCode() : status)
                .body(body == null ? outputStream : body)
                .build();
    }

    /**
     * 转换为字符串。内部调用 {@link #fieldToString}。
     */
    @Override
    public String toString() {
        return "DefaultHttpResponse{" + fieldToString() + '}';
    }

    /**
     * 内部调用 {@link #contentType}。
     */
    protected final String fieldToString() {
        return "status=" + status + ", contentType='" + contentType() + '\'' + ", body=" + body;
    }
}
