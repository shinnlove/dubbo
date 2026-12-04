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

import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.h2.Http2Header;

import javax.servlet.http.HttpServletRequest;

import java.util.Enumeration;

import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;

/**
 * Triple 协议调用中的适配器。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2Header} 的约定。
 */
public final class HttpMetadataAdapter implements Http2Header {

    /** 请求。保存 {@link #getRequest} 返回的值。 */
    private final HttpServletRequest request;

    /** 首部集合。保存 {@link #headers} 返回的值。 */
    private HttpHeaders headers;

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     */
    HttpMetadataAdapter(HttpServletRequest request) {
        this.request = request;
    }

    /**
     * 读取请求。
     *
     * @return 请求
     */
    public HttpServletRequest getRequest() {
        return request;
    }

    /**
     * 内部调用 {@link #method}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpMetadata#headers
     */
    @Override
    public HttpHeaders headers() {
        HttpHeaders headers = this.headers;
        if (headers == null) {
            headers = HttpHeaders.create();
            Enumeration<String> en = request.getHeaderNames();
            while (en.hasMoreElements()) {
                String key = en.nextElement();
                Enumeration<String> ven = request.getHeaders(key);
                while (ven.hasMoreElements()) {
                    headers.add(key, ven.nextElement());
                }
            }
            headers.add(PseudoHeaderName.METHOD.value(), method());
            headers.add(PseudoHeaderName.SCHEME.value(), request.getScheme());
            headers.add(PseudoHeaderName.AUTHORITY.value(), request.getServerName());
            headers.add(PseudoHeaderName.PROTOCOL.value(), request.getProtocol());
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 结果取自 {@code request.getMethod()}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#method
     */
    @Override
    public String method() {
        return request.getMethod();
    }

    /**
     * 相关处理委托给 {@code request.getQueryString}。
     *
     * @see org.apache.dubbo.remoting.http12.RequestMetadata#path
     */
    @Override
    public String path() {
        String query = request.getQueryString();
        return query == null ? request.getRequestURI() : request.getRequestURI() + '?' + query;
    }

    /**
     * 该实现固定返回 {@code -1L}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2StreamFrame#id
     */
    @Override
    public long id() {
        return -1L;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2StreamFrame#isEndStream
     */
    @Override
    public boolean isEndStream() {
        return false;
    }
}
