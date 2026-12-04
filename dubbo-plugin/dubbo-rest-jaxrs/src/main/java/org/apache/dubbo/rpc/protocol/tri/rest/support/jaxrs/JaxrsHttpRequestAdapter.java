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

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RequestUtils;

import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;

import java.io.InputStream;
import java.net.URI;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import org.jboss.resteasy.specimpl.ResteasyHttpHeaders;
import org.jboss.resteasy.spi.ResteasyAsynchronousContext;
import org.jboss.resteasy.spi.ResteasyUriInfo;

/**
 * JAX-RS 注解适配中的适配器。承接 {@code org.jboss.resteasy.spi.HttpRequest} 的约定。
 */
public final class JaxrsHttpRequestAdapter implements org.jboss.resteasy.spi.HttpRequest {

    /** 请求。 */
    private final HttpRequest request;

    /** 首部集合。保存 {@link #getHttpHeaders} 返回的值。 */
    private HttpHeaders headers;

    /** 保存 {@link #getUri} 返回的值。 */
    private ResteasyUriInfo uriInfo;

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     */
    public JaxrsHttpRequestAdapter(HttpRequest request) {
        this.request = request;
    }

    /**
     * 读取HTTP首部集合。相关处理委托给 {@code request.headers}。
     *
     * @return HTTP首部集合
     */
    @Override
    public HttpHeaders getHttpHeaders() {
        HttpHeaders headers = this.headers;
        if (headers == null) {
            headers = new ResteasyHttpHeaders(new MultivaluedMapWrapper<>(request.headers()));
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 结果取自 {@code headers.getRequestHeaders()}。
     */
    @Override
    public MultivaluedMap<String, String> getMutableHeaders() {
        return headers.getRequestHeaders();
    }

    /**
     * 读取输入流。结果取自 {@code request.inputStream()}。
     *
     * @return 输入流
     */
    @Override
    public InputStream getInputStream() {
        return request.inputStream();
    }

    /**
     * 设置输入流。具体调用 {@code request.setInputStream(stream)}。
     *
     * @param stream 流
     */
    @Override
    public void setInputStream(InputStream stream) {
        request.setInputStream(stream);
    }

    /**
     * 相关处理委托给 {@code request.rawPath}。
     */
    @Override
    public ResteasyUriInfo getUri() {
        ResteasyUriInfo uriInfo = this.uriInfo;
        if (uriInfo == null) {
            uriInfo = new ResteasyUriInfo(request.rawPath(), request.query(), "/");
            this.uriInfo = uriInfo;
        }
        return uriInfo;
    }

    /**
     * 读取HTTP请求方法。结果取自 {@code request.method()}。
     *
     * @return HTTP请求方法
     */
    @Override
    public String getHttpMethod() {
        return request.method();
    }

    /**
     * 设置HTTP请求方法。具体调用 {@code request.setMethod(method)}。
     *
     * @param method 方法
     */
    @Override
    public void setHttpMethod(String method) {
        request.setMethod(method);
    }

    /**
     * 相关处理委托给 {@code request.setUri}。
     */
    @Override
    public void setRequestUri(URI requestUri) throws IllegalStateException {
        String query = requestUri.getRawQuery();
        request.setUri(requestUri.getRawPath() + (query == null ? "" : '?' + query));
    }

    /**
     * 相关处理委托给 {@code request.setUri}。
     */
    @Override
    public void setRequestUri(URI baseUri, URI requestUri) throws IllegalStateException {
        String query = requestUri.getRawQuery();
        request.setUri(baseUri.getRawPath() + requestUri.getRawPath() + (query == null ? "" : '?' + query));
    }

    /**
     * 通过 {@code result} 追加条目。
     */
    @Override
    public MultivaluedMap<String, String> getFormParameters() {
        MultivaluedMap<String, String> result = new MultivaluedHashMap<>();
        for (String name : request.formParameterNames()) {
            List<String> values = request.formParameterValues(name);
            if (values == null) {
                continue;
            }
            for (String value : values) {
                result.add(name, RequestUtils.encodeURL(value));
            }
        }
        return result;
    }

    /**
     * 新建并返回 {@code MultivaluedMapWrapper}。
     */
    @Override
    public MultivaluedMap<String, String> getDecodedFormParameters() {
        return new MultivaluedMapWrapper<>(RequestUtils.getFormParametersMap(request));
    }

    /**
     * 读取属性。结果取自 {@code request.attribute(attribute)}。
     *
     * @param attribute 属性
     * @return 属性
     */
    @Override
    public Object getAttribute(String attribute) {
        return request.attribute(attribute);
    }

    /**
     * 设置属性。具体调用 {@code request.setAttribute(name, value)}。
     *
     * @param name 名称
     * @param value 值
     */
    @Override
    public void setAttribute(String name, Object value) {
        request.setAttribute(name, value);
    }

    /**
     * 移除属性。具体调用 {@code request.removeAttribute(name)}。
     *
     * @param name 名称
     */
    @Override
    public void removeAttribute(String name) {
        request.removeAttribute(name);
    }

    /**
     * 读取属性名称集合。结果取自 {@code Collections.enumeration(request.attributeNames())}。
     *
     * @return 属性名称集合
     */
    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(request.attributeNames());
    }

    /**
     * 读取异步上下文。
     *
     * @return 异步上下文
     */
    @Override
    public ResteasyAsynchronousContext getAsyncContext() {
        throw new UnsupportedOperationException();
    }

    /**
     * 判断初始条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isInitial() {
        return false;
    }

    @Override
    public void forward(String path) {
        throw new UnsupportedOperationException();
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean wasForwarded() {
        return false;
    }
}
