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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs;

import org.apache.dubbo.remoting.http12.HttpCookie;
import org.apache.dubbo.remoting.http12.HttpResponse;

import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.NewCookie;

import java.io.OutputStream;

/**
 * JAX-RS 注解适配中的适配器。承接 {@code org.jboss.resteasy.spi.HttpResponse} 的约定。
 */
public final class JaxrsHttpResponseAdapter implements org.jboss.resteasy.spi.HttpResponse {

    /** 响应。 */
    private final HttpResponse response;

    /** 首部集合。保存 {@link #getOutputHeaders} 返回的值。 */
    private MultivaluedMap<String, Object> headers;

    /**
     * 构造时保存响应。
     *
     * @param response 响应
     */
    public JaxrsHttpResponseAdapter(HttpResponse response) {
        this.response = response;
    }

    /**
     * 读取状态。结果取自 {@code response.status()}。
     *
     * @return 状态
     */
    @Override
    public int getStatus() {
        return response.status();
    }

    /**
     * 设置状态。具体调用 {@code response.setStatus(status)}。
     *
     * @param status 状态
     */
    @Override
    public void setStatus(int status) {
        response.setStatus(status);
    }

    /**
     * 读取输出首部集合。相关处理委托给 {@code response.headers}。
     *
     * @return 输出首部集合
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MultivaluedMap<String, Object> getOutputHeaders() {
        MultivaluedMap<String, Object> headers = this.headers;
        if (headers == null) {
            headers = new MultivaluedMapWrapper(response.headers());
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 读取输出流。结果取自 {@code response.outputStream()}。
     *
     * @return 输出流
     */
    @Override
    public OutputStream getOutputStream() {
        return response.outputStream();
    }

    /**
     * 设置输出流。具体调用 {@code response.setOutputStream(os)}。
     */
    @Override
    public void setOutputStream(OutputStream os) {
        response.setOutputStream(os);
    }

    /**
     * 相关处理委托给 {@code hCookie.setDomain}。
     */
    @Override
    public void addNewCookie(NewCookie cookie) {
        HttpCookie hCookie = new HttpCookie(cookie.getName(), cookie.getValue());
        hCookie.setDomain(cookie.getDomain());
        hCookie.setPath(cookie.getPath());
        hCookie.setMaxAge(cookie.getMaxAge());
        hCookie.setSecure(cookie.isSecure());
        hCookie.setHttpOnly(cookie.isHttpOnly());
        response.addCookie(hCookie);
    }

    /**
     * 发送错误。具体调用 {@code response.sendError(status)}。
     *
     * @param status 状态
     */
    @Override
    public void sendError(int status) {
        response.sendError(status);
    }

    /**
     * 发送错误。具体调用 {@code response.sendError(status, message)}。
     *
     * @param status 状态
     * @param message 消息
     */
    @Override
    public void sendError(int status, String message) {
        response.sendError(status, message);
    }

    /**
     * 检查当前状态。判定条件为 {@code response.isCommitted()}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isCommitted() {
        return response.isCommitted();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code response.reset()}。
     */
    @Override
    public void reset() {
        response.reset();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void flushBuffer() {}
}
