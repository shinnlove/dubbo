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
package org.apache.dubbo.rpc.protocol.tri.h12.http1;

import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.h1.Http1ServerChannelObserver;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import io.netty.buffer.ByteBufOutputStream;

/**
 * Triple 协议调用中的 {@code Http1UnaryServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h1.Http1ServerChannelObserver} 的约定。
 */
public final class Http1UnaryServerChannelObserver extends Http1ServerChannelObserver {

    /**
     * 将 {@code httpChannel} 传给父类构造器。
     *
     * @param httpChannel HTTP通道
     */
    public Http1UnaryServerChannelObserver(HttpChannel httpChannel) {
        super(httpChannel);
    }

    /**
     * 处理下一项。
     *
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnNext
     */
    @Override
    protected void doOnNext(Object data) throws Throwable {
        int statusCode = resolveStatusCode(data);
        HttpOutputMessage message = buildMessage(statusCode, data);
        sendMetadata(buildMetadata(statusCode, data, null, message));
        sendMessage(message);
    }

    /**
     * 处理错误。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnError
     */
    @Override
    protected void doOnError(Throwable throwable) throws Throwable {
        int statusCode = resolveErrorStatusCode(throwable);
        Object data = buildErrorResponse(statusCode, throwable);
        HttpOutputMessage message = buildMessage(statusCode, data);
        sendMetadata(buildMetadata(statusCode, data, throwable, message));
        sendMessage(message);
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param headers 首部集合
     * @param throwable 异常对象
     * @param message 消息
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#customizeHeaders
     */
    @Override
    protected void customizeHeaders(HttpHeaders headers, Throwable throwable, HttpOutputMessage message) {
        super.customizeHeaders(headers, throwable, message);
        int contentLength = 0;
        if (message != null) {
            OutputStream body = message.getBody();
            if (body instanceof ByteBufOutputStream) {
                contentLength = ((ByteBufOutputStream) body).writtenBytes();
            } else if (body instanceof ByteArrayOutputStream) {
                contentLength = ((ByteArrayOutputStream) body).size();
            } else {
                throw new IllegalArgumentException("Unsupported body type: " + body.getClass());
            }
        }
        headers.set(HttpHeaderNames.CONTENT_LENGTH.getKey(), String.valueOf(contentLength));
    }

    /**
     * 相关处理委托给 {@code super.customizeError}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#customizeError
     */
    @Override
    protected Throwable customizeError(Throwable throwable) {
        throwable = super.customizeError(throwable);
        if (throwable == null) {
            doOnCompleted(null);
        }
        return throwable;
    }

    /**
     * 相关处理委托给 {@code ExceptionUtils.buildVerboseMessage}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#getDisplayMessage
     */
    @Override
    protected String getDisplayMessage(Throwable throwable) {
        return TripleProtocol.VERBOSE_ENABLED
                ? ExceptionUtils.buildVerboseMessage(throwable)
                : super.getDisplayMessage(throwable);
    }
}
