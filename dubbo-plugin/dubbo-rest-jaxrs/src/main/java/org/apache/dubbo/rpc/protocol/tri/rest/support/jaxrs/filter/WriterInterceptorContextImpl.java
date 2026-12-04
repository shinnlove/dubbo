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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.filter;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.Helper;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.MultivaluedMapWrapper;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.ext.WriterInterceptorContext;

import java.io.OutputStream;

/**
 * JAX-RS 注解适配中的 {@code WriterInterceptorContextImpl}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.filter.InterceptorContextImpl} 的约定。
 */
final class WriterInterceptorContextImpl extends InterceptorContextImpl implements WriterInterceptorContext {

    /** 响应。 */
    private final HttpResponse response;

    /** 结果。 */
    private final Result result;

    /** 首部集合。保存 {@link #getHeaders} 返回的值。 */
    private MultivaluedMap<String, Object> headers;

    /**
     * 构造时保存响应、结果。
     *
     * @param request 请求
     * @param response 响应
     * @param result 结果
     */
    public WriterInterceptorContextImpl(HttpRequest request, HttpResponse response, Result result) {
        super(request);
        this.response = response;
        this.result = result;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void proceed() throws WebApplicationException {}

    /**
     * 结果取自 {@code result.getValue()}。
     */
    @Override
    public Object getEntity() {
        return result.getValue();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code result.setValue(entity)}。
     */
    @Override
    public void setEntity(Object entity) {
        result.setValue(entity);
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
     * 读取首部集合。相关处理委托给 {@code response.headers}。
     *
     * @return 首部集合
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = this.headers;
        if (headers == null) {
            headers = new MultivaluedMapWrapper(response.headers());
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 读取媒体类型。结果取自 {@code Helper.toMediaType(response.mediaType())}。
     *
     * @return 媒体类型
     */
    @Override
    public MediaType getMediaType() {
        return Helper.toMediaType(response.mediaType());
    }

    /**
     * 设置媒体类型。具体调用 {@code response.setContentType(Helper.toString(mediaType))}。
     *
     * @param mediaType 媒体类型
     */
    @Override
    public void setMediaType(MediaType mediaType) {
        response.setContentType(Helper.toString(mediaType));
    }
}
