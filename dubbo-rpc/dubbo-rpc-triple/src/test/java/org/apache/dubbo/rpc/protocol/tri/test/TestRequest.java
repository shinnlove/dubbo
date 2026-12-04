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
package org.apache.dubbo.rpc.protocol.tri.test;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.h2.Http2Header;
import org.apache.dubbo.remoting.http12.h2.Http2MetadataFrame;
import org.apache.dubbo.remoting.http12.message.MediaType;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;

@SuppressWarnings("UnusedReturnValue")
public class TestRequest {

    /** 测试使用的首部集合。 */
    private final HttpHeaders headers = HttpHeaders.create();

    /** 保存 {@link #getCookies} 返回的值。 */
    private final Map<String, String> cookies = new LinkedHashMap<>();

    /** 保存 {@link #getParams} 返回的值。 */
    private final Map<String, Object> params = new LinkedHashMap<>();

    /** 保存 {@link #getProviderParams} 返回的值。 */
    private final Map<String, String> providerParams = new LinkedHashMap<>();

    /** 保存 {@link #getBodies} 返回的值。 */
    private List<Object> bodies;

    /**
     * 使用方法、路径 创建 {@code TestRequest}。
     *
     * @param method 方法
     * @param path 路径
     */
    public TestRequest(HttpMethods method, String path) {
        setMethod(method);
        setPath(path);
    }

    /**
     * 使用路径 创建 {@code TestRequest}。
     *
     * @param path 路径
     */
    public TestRequest(String path) {
        setPath(path);
    }

    public TestRequest() {}

    /**
     * 读取路径。结果取自 {@code headers.getFirst(PseudoHeaderName.PATH.value())}。
     *
     * @return 路径
     */
    public String getPath() {
        return headers.getFirst(PseudoHeaderName.PATH.value());
    }

    /**
     * 设置路径。相关处理委托给 {@code headers.set}。
     *
     * @param path 路径
     */
    public TestRequest setPath(String path) {
        headers.set(PseudoHeaderName.PATH.value(), path);
        return this;
    }

    /**
     * 读取方法。结果取自 {@code headers.getFirst(PseudoHeaderName.METHOD.value())}。
     *
     * @return 方法
     */
    public String getMethod() {
        return headers.getFirst(PseudoHeaderName.METHOD.value());
    }

    /**
     * 设置方法。相关处理委托给 {@code headers.set}。
     *
     * @param method 方法
     */
    public TestRequest setMethod(String method) {
        headers.set(PseudoHeaderName.METHOD.value(), method);
        return this;
    }

    /**
     * 设置方法。结果取自 {@code setMethod(method.name())}。
     *
     * @param method 方法
     */
    public TestRequest setMethod(HttpMethods method) {
        return setMethod(method.name());
    }

    /**
     * 读取内容类型。
     * 结果取自 {@code headers.getFirst(HttpHeaderNames.CONTENT_TYPE.getKey())}。
     *
     * @return 内容类型
     */
    public String getContentType() {
        return headers.getFirst(HttpHeaderNames.CONTENT_TYPE.getKey());
    }

    /**
     * 设置内容类型。相关处理委托给 {@code headers.set}。
     *
     * @param contentType 内容类型
     */
    public TestRequest setContentType(String contentType) {
        if (StringUtils.isNotEmpty(contentType)) {
            headers.set(HttpHeaderNames.CONTENT_TYPE.getKey(), contentType);
        }
        return this;
    }

    /**
     * 设置内容类型。结果取自 {@code setContentType(mediaType.getName())}。
     *
     * @param mediaType 媒体类型
     */
    public TestRequest setContentType(MediaType mediaType) {
        return setContentType(mediaType.getName());
    }

    /**
     * 设置内容类型。
     *
     * @param mediaType 媒体类型
     * @param charset 字符集
     */
    public TestRequest setContentType(MediaType mediaType, String charset) {
        return setContentType(mediaType.getName() + "; charset=" + charset);
    }

    /**
     * 设置内容类型。相关处理委托给 {@code charset.name}。
     *
     * @param mediaType 媒体类型
     * @param charset 字符集
     */
    public TestRequest setContentType(MediaType mediaType, Charset charset) {
        return setContentType(mediaType.getName() + "; charset=" + charset.name());
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     */
    public TestRequest setAccept(String accept) {
        if (StringUtils.isNotEmpty(accept)) {
            headers.set(HttpHeaderNames.ACCEPT.getKey(), accept);
        }
        return this;
    }

    /**
     * 结果取自 {@code setAccept(mediaType.getName())}。
     *
     * @param mediaType 媒体类型
     */
    public TestRequest setAccept(MediaType mediaType) {
        return setAccept(mediaType.getName());
    }

    /**
     * 设置首部。相关处理委托给 {@code headers.set}。
     *
     * @param name 名称
     * @param value 值
     */
    public TestRequest setHeader(String name, Object value) {
        if (value != null) {
            headers.set(name, value.toString());
        }
        return this;
    }

    /**
     * 设置首部集合。通过 {@code items} 追加条目。
     *
     * @param headers 首部集合
     */
    @SuppressWarnings("unchecked")
    public TestRequest setHeaders(Map<String, ?> headers) {
        for (Map.Entry<String, ?> entry : headers.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof List) {
                List<String> items = new ArrayList<>();
                for (Object obj : (List<Object>) value) {
                    if (obj != null) {
                        items.add(obj.toString());
                    }
                }
                this.headers.add(entry.getKey(), items);
            } else if (value instanceof Object[]) {
                List<String> items = new ArrayList<>();
                for (Object obj : (Object[]) value) {
                    if (obj != null) {
                        items.add(obj.toString());
                    }
                }
                this.headers.add(entry.getKey(), items);
            } else if (value != null) {
                this.headers.set(entry.getKey(), value.toString());
            }
        }
        return this;
    }

    /**
     * 通过 {@code cookies} 记录键值映射。
     *
     * @param name 名称
     * @param value 值
     */
    public TestRequest setCookie(String name, String value) {
        cookies.put(name, value);
        return this;
    }

    /**
     * 相关处理委托给 {@code this.cookies.putAll}。
     */
    public TestRequest setCookies(Map<String, String> cookies) {
        this.cookies.putAll(cookies);
        return this;
    }

    /**
     * 返回字段 {@code cookies}。
     */
    public Map<String, String> getCookies() {
        return cookies;
    }

    /**
     * 通过 {@code params} 记录键值映射。
     *
     * @param name 名称
     * @param value 值
     */
    public TestRequest param(String name, Object value) {
        params.put(name, value);
        return this;
    }

    /**
     * 设置参数集合。相关处理委托给 {@code this.params.putAll}。
     *
     * @param params 参数集合
     */
    public TestRequest setParams(Map<String, ?> params) {
        this.params.putAll(params);
        return this;
    }

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, Object> getParams() {
        return params;
    }

    /**
     * 设置提供者参数。通过 {@code providerParams} 记录键值映射。
     *
     * @param name 名称
     * @param value 值
     */
    public TestRequest setProviderParam(String name, String value) {
        providerParams.put(name, value);
        return this;
    }

    /**
     * 设置提供者参数集合。相关处理委托给 {@code providerParams.putAll}。
     *
     * @param params 参数集合
     */
    public TestRequest setProviderParams(Map<String, String> params) {
        providerParams.putAll(params);
        return this;
    }

    /**
     * 读取提供者参数集合。
     *
     * @return 提供者参数集合
     */
    public Map<String, String> getProviderParams() {
        return providerParams;
    }

    /**
     * 设置消息体。通过 {@code bodies} 追加条目。
     *
     * @param body 消息体
     */
    public TestRequest setBody(Object body) {
        List<Object> bodies = this.bodies;
        if (bodies == null) {
            bodies = new ArrayList<>();
            this.bodies = bodies;
        }
        bodies.add(body);
        return this;
    }

    /**
     * 返回字段 {@code bodies}。
     */
    public List<Object> getBodies() {
        return bodies;
    }

    /**
     * 其中设置方法的步骤交给 {@code setMethod}。
     *
     * @param body 消息体
     */
    public TestRequest post(Object body) {
        setMethod(HttpMethods.POST);
        setBody(body);
        return this;
    }

    /**
     * 其中设置方法的步骤交给 {@code setMethod}。
     */
    public TestRequest post() {
        setMethod(HttpMethods.POST);
        return this;
    }

    /**
     * 新建并返回 {@code Http2MetadataFrame}。转换为元数据。
     */
    public Http2Header toMetadata() {
        return new Http2MetadataFrame(headers, !HttpMethods.supportBody(getMethod()));
    }
}
