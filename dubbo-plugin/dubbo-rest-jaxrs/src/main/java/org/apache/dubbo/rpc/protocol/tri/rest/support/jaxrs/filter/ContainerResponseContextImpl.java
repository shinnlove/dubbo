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
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.HandlerMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.Helper;
import org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.MultivaluedMapWrapper;

import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.EntityTag;
import javax.ws.rs.core.Link;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.Response.StatusType;

import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.net.URI;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.netty.handler.codec.DateFormatter;

/**
 * JAX-RS 注解适配中的 {@code ContainerResponseContextImpl}。
 * 承接 {@code ContainerResponseContext} 的约定。
 */
final class ContainerResponseContextImpl implements ContainerResponseContext {

    /** 请求。 */
    private final HttpRequest request;

    /** 响应。 */
    private final HttpResponse response;

    /** 结果。保存 {@link #getCookies} 返回的值。 */
    private final Result result;

    /** 首部集合。保存 {@link #getStringHeaders} 返回的值。 */
    private MultivaluedMap<String, String> headers;

    /**
     * 构造时保存请求、响应、结果。
     *
     * @param request 请求
     * @param response 响应
     * @param result 结果
     */
    public ContainerResponseContextImpl(HttpRequest request, HttpResponse response, Result result) {
        this.request = request;
        this.response = response;
        this.result = result;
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
     * 设置状态。具体调用 {@code response.setStatus(code)}。
     *
     * @param code 代码
     */
    @Override
    public void setStatus(int code) {
        response.setStatus(code);
    }

    /**
     * 读取状态信息。结果取自 {@code Status.fromStatusCode(response.status())}。
     *
     * @return 状态信息
     */
    @Override
    public StatusType getStatusInfo() {
        return Status.fromStatusCode(response.status());
    }

    /**
     * 设置状态信息。具体调用 {@code response.setStatus(statusInfo.getStatusCode())}。
     *
     * @param statusInfo 状态信息
     */
    @Override
    public void setStatusInfo(StatusType statusInfo) {
        response.setStatus(statusInfo.getStatusCode());
    }

    /**
     * 读取首部集合。其中读取字符串首部集合的步骤交给 {@link #getStringHeaders}。
     *
     * @return 首部集合
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MultivaluedMap<String, Object> getHeaders() {
        return (MultivaluedMap) getStringHeaders();
    }

    /**
     * 读取字符串首部集合。相关处理委托给 {@code response.headers}。
     *
     * @return 字符串首部集合
     */
    @Override
    public MultivaluedMap<String, String> getStringHeaders() {
        MultivaluedMap<String, String> headers = this.headers;
        if (headers == null) {
            headers = new MultivaluedMapWrapper<>(response.headers());
            this.headers = headers;
        }
        return headers;
    }

    /**
     * 读取首部字符串。结果取自 {@code response.header(name)}。
     *
     * @param name 名称
     * @return 首部字符串
     */
    @Override
    public String getHeaderString(String name) {
        return response.header(name);
    }

    /**
     * 结果取自 {@code Collections.singleton(request.method())}。
     */
    @Override
    public Set<String> getAllowedMethods() {
        return Collections.singleton(request.method());
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Date getDate() {
        return null;
    }

    /**
     * 结果取自 {@code HttpUtils.parseLocale(response.locale())}。
     */
    @Override
    public Locale getLanguage() {
        return HttpUtils.parseLocale(response.locale());
    }

    /**
     * 读取长度。该实现固定返回 {@code -1}。
     *
     * @return 长度
     */
    @Override
    public int getLength() {
        return -1;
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
     * 通过 {@code result} 记录键值映射。
     */
    @Override
    public Map<String, NewCookie> getCookies() {
        Collection<HttpCookie> cookies = request.cookies();
        Map<String, NewCookie> result = new HashMap<>(cookies.size());
        for (HttpCookie cookie : cookies) {
            result.put(cookie.name(), Helper.convert(cookie));
        }
        return result;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public EntityTag getEntityTag() {
        return null;
    }

    /**
     * 相关处理委托给 {@code response.header}。
     */
    @Override
    public Date getLastModified() {
        String value = response.header(HttpHeaderNames.LAST_MODIFIED.getKey());
        return value == null ? null : DateFormatter.parseHttpDate(value);
    }

    /**
     * 相关处理委托给 {@code response.header}。
     */
    @Override
    public URI getLocation() {
        String location = response.header(HttpHeaderNames.LOCATION.getKey());
        return location == null ? null : URI.create(location);
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Set<Link> getLinks() {
        return null;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean hasLink(String relation) {
        return false;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Link getLink(String relation) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Link.Builder getLinkBuilder(String relation) {
        return null;
    }

    /**
     * 检查当前状态。判定条件为 {@code getEntity() != null}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean hasEntity() {
        return getEntity() != null;
    }

    /**
     * 结果取自 {@code result.getValue()}。
     */
    @Override
    public Object getEntity() {
        return result.getValue();
    }

    /**
     * 结果取自 {@code getHandler().getMethod().getReturnType()}。
     *
     * @return 对应的 Java 类型
     */
    @Override
    public Class<?> getEntityClass() {
        return getHandler().getMethod().getReturnType();
    }

    /**
     * 结果取自 {@code getHandler().getMethod().getGenericReturnType()}。
     */
    @Override
    public Type getEntityType() {
        return getHandler().getMethod().getGenericReturnType();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code result.setValue(entity)}。
     */
    @Override
    public void setEntity(Object entity) {
        result.setValue(entity);
    }

    /**
     * 相关处理委托给 {@code result.setValue}。
     *
     * @param annotations 注解集合
     * @param mediaType 媒体类型
     */
    @Override
    public void setEntity(Object entity, Annotation[] annotations, MediaType mediaType) {
        result.setValue(entity);
        response.setContentType(Helper.toString(mediaType));
    }

    /**
     * 返回路径中使用 {@code new Annotation[0]} 作为结果。
     */
    @Override
    public Annotation[] getEntityAnnotations() {
        return new Annotation[0];
    }

    /**
     * 结果取自 {@code response.outputStream()}。
     */
    @Override
    public OutputStream getEntityStream() {
        return response.outputStream();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code response.setOutputStream(outputStream)}。
     *
     * @param outputStream 输出流
     */
    @Override
    public void setEntityStream(OutputStream outputStream) {
        response.setOutputStream(outputStream);
    }

    /**
     * 读取处理器。结果取自 {@code request.attribute(RestConstants.HANDLER_ATTRIBUTE)}。
     *
     * @return 处理器
     */
    private HandlerMeta getHandler() {
        return request.attribute(RestConstants.HANDLER_ATTRIBUTE);
    }
}
