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

import org.apache.dubbo.remoting.http12.HttpCookie;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.Helper;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.JaxrsHttpRequestAdapter;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.JaxrsHttpResponseAdapter;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.MultivaluedMapWrapper;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Cookie;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Request;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.UriInfo;

import java.io.InputStream;
import java.net.URI;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jboss.resteasy.specimpl.RequestImpl;
import org.jboss.resteasy.spi.ResteasyUriInfo;

/**
 * JAX-RS 注解适配中的 {@code ContainerRequestContextImpl}。
 * 承接 {@code ContainerRequestContext} 的约定。
 */
final class ContainerRequestContextImpl implements ContainerRequestContext {

    /** 请求。 */
    private final HttpRequest request;

    /** 响应。 */
    private final HttpResponse response;

    /** 请求。保存 {@link #getRequest} 返回的值。 */
    private Request req;

    /** 首部集合。保存 {@link #getHeaders} 返回的值。 */
    private MultivaluedMap<String, String> headers;

    /** 保存 {@link #getUriInfo} 返回的值。 */
    private UriInfo uriInfo;

    /** 由 {@link #abortWith} 更新，{@link #isAborted} 读取。 */
    private boolean aborted;

    /**
     * 构造时保存请求、响应。
     *
     * @param request 请求
     * @param response 响应
     */
    public ContainerRequestContextImpl(HttpRequest request, HttpResponse response) {
        this.request = request;
        this.response = response;
    }

    /**
     * 读取属性。结果取自 {@code request.attribute(name)}。
     *
     * @param name 名称
     * @return 属性
     */
    @Override
    public Object getProperty(String name) {
        return request.attribute(name);
    }

    /**
     * 读取属性名称集合。结果取自 {@code request.parameterNames()}。
     *
     * @return 属性名称集合
     */
    @Override
    public Collection<String> getPropertyNames() {
        return request.parameterNames();
    }

    /**
     * 设置属性。具体调用 {@code request.setAttribute(name, object)}。
     *
     * @param name 名称
     * @param object 对象
     */
    @Override
    public void setProperty(String name, Object object) {
        request.setAttribute(name, object);
    }

    /**
     * 移除属性。具体调用 {@code request.removeAttribute(name)}。
     *
     * @param name 名称
     */
    @Override
    public void removeProperty(String name) {
        request.removeAttribute(name);
    }

    /**
     * 相关处理委托给 {@code request.rawPath}。
     */
    @Override
    public UriInfo getUriInfo() {
        UriInfo uriInfo = this.uriInfo;
        if (uriInfo == null) {
            uriInfo = new ResteasyUriInfo(request.rawPath(), request.query(), "/");
            this.uriInfo = uriInfo;
        }
        return uriInfo;
    }

    /**
     * 相关处理委托给 {@code request.setUri}。
     */
    @Override
    public void setRequestUri(URI requestUri) {
        String query = requestUri.getRawQuery();
        request.setUri(requestUri.getRawPath() + (query == null ? "" : '?' + query));
    }

    /**
     * 相关处理委托给 {@code request.setUri}。
     */
    @Override
    public void setRequestUri(URI baseUri, URI requestUri) {
        String query = requestUri.getRawQuery();
        request.setUri(baseUri.getRawPath() + requestUri.getRawPath() + (query == null ? "" : '?' + query));
    }

    /**
     * 读取请求。
     *
     * @return 请求
     */
    @Override
    public Request getRequest() {
        Request req = this.req;
        if (req == null) {
            req = new RequestImpl(new JaxrsHttpRequestAdapter(request), new JaxrsHttpResponseAdapter(response));
            this.req = req;
        }
        return req;
    }

    /**
     * 读取方法。结果取自 {@code request.method()}。
     *
     * @return 方法
     */
    @Override
    public String getMethod() {
        return request.method();
    }

    /**
     * 设置方法。具体调用 {@code request.setMethod(method)}。
     *
     * @param method 方法
     */
    @Override
    public void setMethod(String method) {
        request.setMethod(method);
    }

    /**
     * 读取首部集合。相关处理委托给 {@code request.headers}。
     *
     * @return 首部集合
     */
    @Override
    public MultivaluedMap<String, String> getHeaders() {
        MultivaluedMap<String, String> headers = this.headers;
        if (headers == null) {
            headers = new MultivaluedMapWrapper<>(request.headers());
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 读取首部字符串。结果取自 {@code request.header(name)}。
     *
     * @param name 名称
     * @return 首部字符串
     */
    @Override
    public String getHeaderString(String name) {
        return request.header(name);
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Date getDate() {
        return null;
    }

    /**
     * 结果取自 {@code request.locale()}。
     */
    @Override
    public Locale getLanguage() {
        return request.locale();
    }

    /**
     * 读取长度。结果取自 {@code request.contentLength()}。
     *
     * @return 长度
     */
    @Override
    public int getLength() {
        return request.contentLength();
    }

    /**
     * 读取媒体类型。结果取自 {@code Helper.toMediaType(request.mediaType())}。
     *
     * @return 媒体类型
     */
    @Override
    public MediaType getMediaType() {
        return Helper.toMediaType(request.mediaType());
    }

    /**
     * 结果取自 {@code Helper.toMediaTypes(request.accept())}。
     */
    @Override
    public List<MediaType> getAcceptableMediaTypes() {
        return Helper.toMediaTypes(request.accept());
    }

    /**
     * 结果取自 {@code request.locales()}。
     */
    @Override
    public List<Locale> getAcceptableLanguages() {
        return request.locales();
    }

    /**
     * 通过 {@code result} 记录键值映射。
     */
    @Override
    public Map<String, Cookie> getCookies() {
        Collection<HttpCookie> cookies = request.cookies();
        Map<String, Cookie> result = new HashMap<>(cookies.size());
        for (HttpCookie cookie : cookies) {
            result.put(cookie.name(), Helper.convert(cookie));
        }
        return result;
    }

    /**
     * 检查当前状态。判定条件为 {@code request.inputStream() != null}。
     *
     * @return 条件是否成立
     */
    @Override
    @SuppressWarnings("resource")
    public boolean hasEntity() {
        return request.inputStream() != null;
    }

    /**
     * 结果取自 {@code request.inputStream()}。
     */
    @Override
    public InputStream getEntityStream() {
        return request.inputStream();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code request.setInputStream(input)}。
     *
     * @param input 输入
     */
    @Override
    public void setEntityStream(InputStream input) {
        request.setInputStream(input);
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public SecurityContext getSecurityContext() {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param context 上下文
     */
    @Override
    public void setSecurityContext(SecurityContext context) {}

    /**
     * 将 {@code true} 保存到字段 {@code aborted}。
     *
     * @param response 响应
     */
    @Override
    public void abortWith(Response response) {
        this.response.setBody(Helper.toBody(response));
        aborted = true;
    }

    /**
     * 返回字段 {@code aborted}。
     *
     * @return 条件是否成立
     */
    public boolean isAborted() {
        return aborted;
    }
}
