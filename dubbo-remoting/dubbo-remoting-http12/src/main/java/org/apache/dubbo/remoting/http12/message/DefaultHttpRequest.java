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

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpConstants;
import org.apache.dubbo.remoting.http12.HttpCookie;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.remoting.http12.h2.Http2Header;

import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import io.netty.handler.codec.DateFormatter;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import io.netty.handler.codec.http.multipart.InterfaceHttpData;
import io.netty.handler.codec.http.multipart.InterfaceHttpData.HttpDataType;
import io.netty.handler.codec.http2.Http2Headers.PseudoHeaderName;

/**
 * HTTP 消息与传输中的 {@code DefaultHttpRequest}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpRequest} 的约定。
 */
public class DefaultHttpRequest implements HttpRequest {

    /** 元数据。保存 {@link #getMetadata} 返回的值。 */
    private final HttpMetadata metadata;

    /** 通道。 */
    private final HttpChannel channel;

    /** 首部集合。保存 {@link #headers} 返回的值。 */
    private final HttpHeaders headers;

    /** 方法。由 {@link #setMethod} 更新，{@link #method} 读取。 */
    private String method;

    /** 由 {@link #setUri} 更新，{@link #uri} 读取。 */
    private String uri;

    /** 内容类型。由 {@link #setContentType0} 更新的状态。 */
    private String contentType;

    /** 字符集。由 {@link #setContentType} 更新的状态。 */
    private String charset;

    /** 保存 {@link #cookies} 返回的值。 */
    private List<HttpCookie> cookies;

    /** 保存 {@link #locales} 返回的值。 */
    private List<Locale> locales;

    /** 解码器。由 {@link #setUri} 更新，{@link #getDecoder} 读取。 */
    private QueryStringDecoder decoder;

    /** 保存 {@link #getPostDecoder} 返回的值。 */
    private HttpPostRequestDecoder postDecoder;

    private boolean postParsed;

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attributes;

    /** 输入流。由 {@link #setInputStream} 更新，{@link #inputStream} 读取。 */
    private InputStream inputStream;

    /**
     * 构造时保存元数据、通道。
     *
     * @param metadata 元数据
     * @param channel 通道
     */
    public DefaultHttpRequest(HttpMetadata metadata, HttpChannel channel) {
        this.metadata = metadata;
        this.channel = channel;
        headers = metadata.headers();
        if (metadata instanceof RequestMetadata) {
            RequestMetadata requestMetadata = (RequestMetadata) metadata;
            method = requestMetadata.method();
            uri = requestMetadata.path();
        } else {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * 读取元数据。
     *
     * @return 元数据
     */
    public HttpMetadata getMetadata() {
        return metadata;
    }

    /**
     * 检查当前状态。判定条件为 {@code metadata instanceof Http2Header}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#isHttp2
     */
    @Override
    public boolean isHttp2() {
        return metadata instanceof Http2Header;
    }

    /**
     * 读取方法。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#method
     */
    @Override
    public String method() {
        return method;
    }

    /**
     * 设置方法。
     *
     * @param method 方法
     * @see org.apache.dubbo.remoting.http12.HttpRequest#setMethod
     */
    @Override
    public void setMethod(String method) {
        this.method = method;
    }

    /**
     * 返回字段 {@code uri}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#uri
     */
    @Override
    public String uri() {
        return uri;
    }

    @Override
    public void setUri(String uri) {
        this.uri = uri;
        decoder = null;
    }

    /**
     * 结果取自 {@code getDecoder().path()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#path
     */
    @Override
    public String path() {
        return getDecoder().path();
    }

    /**
     * 结果取自 {@code getDecoder().rawPath()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#rawPath
     */
    @Override
    public String rawPath() {
        return getDecoder().rawPath();
    }

    /**
     * 结果取自 {@code getDecoder().rawQuery()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#query
     */
    @Override
    public String query() {
        return getDecoder().rawQuery();
    }

    /**
     * 结果取自 {@code headers.getFirst(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#header
     */
    @Override
    public String header(CharSequence name) {
        return headers.getFirst(name);
    }

    /**
     * 结果取自 {@code headers.get(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#headerValues
     */
    @Override
    public List<String> headerValues(CharSequence name) {
        return headers.get(name);
    }

    /**
     * 相关处理委托给 {@code headers.getFirst}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#dateHeader
     */
    @Override
    public Date dateHeader(CharSequence name) {
        String value = headers.getFirst(name);
        return StringUtils.isEmpty(value) ? null : DateFormatter.parseHttpDate(value);
    }

    /**
     * 检查当前对象是否包含首部。判定条件为 {@code headers.containsKey(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#hasHeader
     */
    @Override
    public boolean hasHeader(CharSequence name) {
        return headers.containsKey(name);
    }

    /**
     * 结果取自 {@code headers.names()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#headerNames
     */
    @Override
    public Collection<String> headerNames() {
        return headers.names();
    }

    /**
     * 读取首部集合。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#headers
     */
    @Override
    public HttpHeaders headers() {
        return headers;
    }

    /**
     * 设置首部。具体调用 {@code headers.set(name, value)}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpRequest
     */
    @Override
    public void setHeader(CharSequence name, String value) {
        headers.set(name, value);
    }

    /**
     * 设置首部。具体调用 {@code headers.set(name, DateFormatter.format(value))}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpRequest
     */
    @Override
    public void setHeader(CharSequence name, Date value) {
        headers.set(name, DateFormatter.format(value));
    }

    /**
     * 设置首部。具体调用 {@code headers.set(name, values)}。
     *
     * @param name 名称
     * @param values 多个值
     * @see org.apache.dubbo.remoting.http12.HttpRequest
     */
    @Override
    public void setHeader(CharSequence name, List<String> values) {
        headers.set(name, values);
    }

    /**
     * 内部调用 {@link #header}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#cookies
     */
    @Override
    public Collection<HttpCookie> cookies() {
        List<HttpCookie> cookies = this.cookies;
        if (cookies == null) {
            cookies = HttpUtils.decodeCookies(header(HttpHeaderNames.COOKIE.getKey()));
            this.cookies = cookies;
        }
        return cookies;
    }

    /**
     * 内部调用 {@link #header}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#cookie
     */
    @Override
    public HttpCookie cookie(String name) {
        List<HttpCookie> cookies = this.cookies;
        if (cookies == null) {
            cookies = HttpUtils.decodeCookies(header(HttpHeaderNames.COOKIE.getKey()));
            this.cookies = cookies;
        }
        for (int i = 0, size = cookies.size(); i < size; i++) {
            HttpCookie cookie = cookies.get(i);
            if (cookie.name().equals(name)) {
                return cookie;
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code headers.getFirst}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#contentLength
     */
    @Override
    public int contentLength() {
        String value = headers.getFirst(HttpHeaderNames.CONTENT_LENGTH.getKey());
        return value == null ? 0 : Integer.parseInt(value);
    }

    /**
     * 相关处理委托给 {@code headers.getFirst}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#contentType
     */
    @Override
    public String contentType() {
        String contentType = this.contentType;
        if (contentType == null) {
            contentType = headers.getFirst(HttpHeaderNames.CONTENT_TYPE.getKey());
            contentType = contentType == null ? StringUtils.EMPTY_STRING : contentType.trim();
            this.contentType = contentType;
        }
        return contentType.isEmpty() ? null : contentType;
    }

    /**
     * 将 {@code null} 保存到字段 {@code charset}。
     *
     * @param contentType 内容类型
     * @see org.apache.dubbo.remoting.http12.HttpRequest#setContentType
     */
    @Override
    public void setContentType(String contentType) {
        setContentType0(contentType == null ? StringUtils.EMPTY_STRING : contentType.trim());
        charset = null;
    }

    /**
     * 设置内容类型。
     *
     * @param contentType 内容类型
     */
    private void setContentType0(String contentType) {
        this.contentType = contentType;
        headers.set(HttpHeaderNames.CONTENT_TYPE.getKey(), contentType());
    }

    /**
     * 内容类型为空时返回 {@code null}。内部调用 {@link #contentType}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#mediaType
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
     * @see org.apache.dubbo.remoting.http12.HttpRequest#charset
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
     * 内部调用 {@link #charset}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#charsetOrDefault
     */
    @Override
    public Charset charsetOrDefault() {
        String charset = charset();
        return charset == null ? StandardCharsets.UTF_8 : Charset.forName(charset);
    }

    /**
     * 设置字符集。内部调用 {@link #contentType}。
     *
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.HttpRequest#setCharset
     */
    @Override
    public void setCharset(String charset) {
        String contentType = contentType();
        if (contentType != null) {
            setContentType0(contentType + "; " + HttpUtils.CHARSET_PREFIX + charset);
        }
        this.charset = charset;
    }

    /**
     * 结果取自 {@code headers.getFirst(HttpHeaderNames.ACCEPT.getKey())}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#accept
     */
    @Override
    public String accept() {
        return headers.getFirst(HttpHeaderNames.ACCEPT.getKey());
    }

    /**
     * 结果取自 {@code locales().get(0)}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#locale
     */
    @Override
    public Locale locale() {
        return locales().get(0);
    }

    /**
     * 相关处理委托给 {@code HttpUtils.parseAcceptLanguage}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#locales
     */
    @Override
    public List<Locale> locales() {
        List<Locale> locales = this.locales;
        if (locales == null) {
            locales = HttpUtils.parseAcceptLanguage(headers.getFirst(HttpHeaderNames.ACCEPT_LANGUAGE.getKey()));
            if (locales.isEmpty()) {
                locales = Collections.singletonList(Locale.getDefault());
            }
            this.locales = locales;
        }
        return locales;
    }

    /**
     * 内部调用 {@link #isHttp2}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#scheme
     */
    @Override
    public String scheme() {
        String scheme = headers.getFirst(HttpConstants.X_FORWARDED_PROTO);
        if (isHttp2()) {
            scheme = headers.getFirst(PseudoHeaderName.SCHEME.value());
        }
        return scheme == null ? HttpConstants.HTTP : scheme;
    }

    /**
     * 内部调用 {@link #getHost0}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#serverHost
     */
    @Override
    public String serverHost() {
        String host = getHost0();
        return host == null ? localHost() + ':' + localPort() : host;
    }

    /**
     * 主机名有值时返回 {@code host}。内部调用 {@link #getHost0}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#serverName
     */
    @Override
    public String serverName() {
        String host = headers.getFirst(HttpConstants.X_FORWARDED_HOST);
        if (host != null) {
            return host;
        }
        host = getHost0();
        if (host != null) {
            int index = getHostPortSeparator(host);
            return index == -1 ? host : host.substring(0, index);
        }
        return localHost();
    }

    /**
     * 端口有值时返回 {@code Integer.parseInt(port)}。内部调用 {@link #getHost0}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#serverPort
     */
    @Override
    public int serverPort() {
        String port = headers.getFirst(HttpConstants.X_FORWARDED_PORT);
        if (port != null) {
            return Integer.parseInt(port);
        }
        String host = getHost0();
        if (host != null) {
            int index = getHostPortSeparator(host);
            return index == -1 ? -1 : Integer.parseInt(host.substring(index + 1));
        }
        return localPort();
    }

    /**
     * 读取主机名端口分隔符。相关处理委托给 {@code host.lastIndexOf}。
     *
     * @param host 主机名
     * @return 主机名端口分隔符
     */
    private static int getHostPortSeparator(String host) {
        int index = host.lastIndexOf(':');
        // IPv6 地址内部的冒号不能作为端口分隔符。
        return index > host.lastIndexOf(']') ? index : -1;
    }

    /**
     * 内部调用 {@link #isHttp2}。
     */
    private String getHost0() {
        return headers.getFirst(isHttp2() ? PseudoHeaderName.AUTHORITY.value() : HttpHeaderNames.HOST.getKey());
    }

    /**
     * 结果取自 {@code getRemoteAddress().getHostString()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#remoteHost
     */
    @Override
    public String remoteHost() {
        return getRemoteAddress().getHostString();
    }

    /**
     * 结果取自 {@code getRemoteAddress().getAddress().getHostAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#remoteAddr
     */
    @Override
    public String remoteAddr() {
        return getRemoteAddress().getAddress().getHostAddress();
    }

    /**
     * 结果取自 {@code getRemoteAddress().getPort()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#remotePort
     */
    @Override
    public int remotePort() {
        return getRemoteAddress().getPort();
    }

    /**
     * 读取对端地址。相关处理委托给 {@code channel.remoteAddress}。
     *
     * @return 对端地址
     */
    private InetSocketAddress getRemoteAddress() {
        return (InetSocketAddress) channel.remoteAddress();
    }

    /**
     * 结果取自 {@code getLocalAddress().getHostString()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#localHost
     */
    @Override
    public String localHost() {
        return getLocalAddress().getHostString();
    }

    /**
     * 结果取自 {@code getLocalAddress().getAddress().getHostAddress()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#localAddr
     */
    @Override
    public String localAddr() {
        return getLocalAddress().getAddress().getHostAddress();
    }

    /**
     * 结果取自 {@code getLocalAddress().getPort()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#localPort
     */
    @Override
    public int localPort() {
        return getLocalAddress().getPort();
    }

    /**
     * 读取本地地址。相关处理委托给 {@code channel.localAddress}。
     *
     * @return 本地地址
     */
    private InetSocketAddress getLocalAddress() {
        return (InetSocketAddress) channel.localAddress();
    }

    /**
     * {@code CollectionUtils.isNotEmpty(values)} 成立时返回 {@code values.get(0)}。
     * 其中读取解码器的步骤交给 {@link #getDecoder}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#parameter(String)
     */
    @Override
    public String parameter(String name) {
        List<String> values = getDecoder().parameters().get(name);
        if (CollectionUtils.isNotEmpty(values)) {
            return values.get(0);
        }
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return null;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return null;
        }
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                return HttpUtils.readPostValue(item);
            }
        }
        return formParameter(name);
    }

    /**
     * 返回路径中使用 {@code value == null ? defaultValue : value} 作为结果。
     *
     * @param name 名称
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.remoting.http12.HttpRequest#parameter(String,String)
     */
    @Override
    public String parameter(String name, String defaultValue) {
        String value = parameter(name);
        return value == null ? defaultValue : value;
    }

    /**
     * {@code postDecoder}为空时返回 {@code values}。其中读取解码器的步骤交给 {@link #getDecoder}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#parameterValues
     */
    @Override
    public List<String> parameterValues(String name) {
        List<String> values = getDecoder().parameters().get(name);
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return values;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return values;
        }
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                if (values == null) {
                    values = new ArrayList<>();
                }
                values.add(HttpUtils.readPostValue(item));
            }
        }
        return values;
    }

    /**
     * 结果取自 {@code CollectionUtils.first(queryParameterValues(name))}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#queryParameter
     */
    @Override
    public String queryParameter(String name) {
        return CollectionUtils.first(queryParameterValues(name));
    }

    /**
     * 结果取自 {@code getDecoder().parameters().get(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#queryParameterValues
     */
    @Override
    public List<String> queryParameterValues(String name) {
        return getDecoder().parameters().get(name);
    }

    /**
     * 结果取自 {@code getDecoder().parameters().keySet()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#queryParameterNames
     */
    @Override
    public Collection<String> queryParameterNames() {
        return getDecoder().parameters().keySet();
    }

    /**
     * 结果取自 {@code getDecoder().parameters()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#queryParameters
     */
    @Override
    public Map<String, List<String>> queryParameters() {
        return getDecoder().parameters();
    }

    /**
     * {@code postDecoder}为空时返回 {@code null}。内部调用 {@link #getPostDecoder}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#formParameter
     */
    @Override
    public String formParameter(String name) {
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return null;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return null;
        }
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                return HttpUtils.readPostValue(item);
            }
        }
        return null;
    }

    /**
     * {@code postDecoder}为空时返回 {@code null}。内部调用 {@link #getPostDecoder}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#formParameterValues
     */
    @Override
    public List<String> formParameterValues(String name) {
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return null;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return null;
        }
        List<String> values = null;
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                if (values == null) {
                    values = new ArrayList<>();
                }
                values.add(HttpUtils.readPostValue(item));
            }
        }
        return values == null ? Collections.emptyList() : values;
    }

    /**
     * {@code postDecoder}为空时返回 {@code Collections.emptyList()}。
     * 内部调用 {@link #getPostDecoder}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#formParameterNames
     */
    @Override
    public Collection<String> formParameterNames() {
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return Collections.emptyList();
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas();
        if (items == null) {
            return Collections.emptyList();
        }
        Set<String> names = null;
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                if (names == null) {
                    names = new LinkedHashSet<>();
                }
                names.add(item.getName());
            }
        }
        return names == null ? Collections.emptyList() : names;
    }

    /**
     * 检查当前对象是否包含参数。
     * {@code getDecoder().parameters().containsKey(name)} 成立时返回 {@code true}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#hasParameter
     */
    @Override
    public boolean hasParameter(String name) {
        if (getDecoder().parameters().containsKey(name)) {
            return true;
        }
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return false;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return false;
        }
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                return true;
            }
        }
        return false;
    }

    /**
     * {@code postDecoder}为空时返回 {@code names}。其中读取解码器的步骤交给 {@link #getDecoder}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#parameterNames
     */
    @Override
    public Collection<String> parameterNames() {
        Set<String> names = getDecoder().parameters().keySet();
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return names;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas();
        if (items == null) {
            return names;
        }
        Set<String> allNames = null;
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.Attribute) {
                if (allNames == null) {
                    allNames = new LinkedHashSet<>(names);
                }
                allNames.add(item.getName());
            }
        }
        return allNames == null ? Collections.emptyList() : allNames;
    }

    /**
     * {@code postDecoder}为空时返回 {@code Collections.emptyList()}。
     * 内部调用 {@link #getPostDecoder}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#parts
     */
    @Override
    public Collection<FileUpload> parts() {
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return Collections.emptyList();
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas();
        if (items == null) {
            return Collections.emptyList();
        }
        List<FileUpload> fileUploads = new ArrayList<>();
        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.FileUpload) {
                fileUploads.add(HttpUtils.readUpload(item));
            }
        }
        return fileUploads;
    }

    /**
     * {@code postDecoder}为空时返回 {@code null}。内部调用 {@link #getPostDecoder}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#part
     */
    @Override
    public FileUpload part(String name) {
        HttpPostRequestDecoder postDecoder = getPostDecoder();
        if (postDecoder == null) {
            return null;
        }
        List<InterfaceHttpData> items = postDecoder.getBodyHttpDatas(name);
        if (items == null) {
            return null;
        }

        for (int i = 0, size = items.size(); i < size; i++) {
            InterfaceHttpData item = items.get(i);
            if (item.getHttpDataType() == HttpDataType.FileUpload) {
                return HttpUtils.readUpload(item);
            }
        }
        return null;
    }

    /**
     * 读取解码器。内部调用 {@link #charset}。
     *
     * @return 解码器
     */
    private QueryStringDecoder getDecoder() {
        if (decoder == null) {
            String charset = charset();
            if (charset == null) {
                decoder = new QueryStringDecoder(uri);
            } else {
                decoder = new QueryStringDecoder(uri, Charset.forName(charset));
            }
        }
        return decoder;
    }

    /**
     * 内部调用 {@link #charset}。
     */
    private HttpPostRequestDecoder getPostDecoder() {
        HttpPostRequestDecoder postDecoder = this.postDecoder;
        if (postDecoder == null) {
            if (postParsed) {
                return null;
            }
            if (inputStream != null && HttpMethods.supportBody(method)) {
                postDecoder = HttpUtils.createPostRequestDecoder(this, inputStream, charset());
                this.postDecoder = postDecoder;
            }
            postParsed = true;
        }
        return postDecoder;
    }

    /**
     * 其中读取属性集合的步骤交给 {@link #getAttributes}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#attribute
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T attribute(String name) {
        return (T) getAttributes().get(name);
    }

    /**
     * 移除属性。具体调用 {@code getAttributes().remove(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#removeAttribute
     */
    @Override
    public void removeAttribute(String name) {
        getAttributes().remove(name);
    }

    /**
     * 设置属性。具体调用 {@code getAttributes().put(name, value)}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpRequest#setAttribute
     */
    @Override
    public void setAttribute(String name, Object value) {
        getAttributes().put(name, value);
    }

    /**
     * 检查当前对象是否包含属性。
     * 判定条件为 {@code attributes != null && attributes.containsKey(name)}。
     *
     * @param name 名称
     * @see org.apache.dubbo.remoting.http12.HttpRequest#hasAttribute
     */
    @Override
    public boolean hasAttribute(String name) {
        return attributes != null && attributes.containsKey(name);
    }

    /**
     * 结果取自 {@code getAttributes().keySet()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#attributeNames
     */
    @Override
    public Collection<String> attributeNames() {
        return getAttributes().keySet();
    }

    /**
     * 结果取自 {@code getAttributes()}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#attributes
     */
    @Override
    public Map<String, Object> attributes() {
        return getAttributes();
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    private Map<String, Object> getAttributes() {
        Map<String, Object> attributes = this.attributes;
        if (attributes == null) {
            attributes = new HashMap<>();
            this.attributes = attributes;
        }
        return attributes;
    }

    /**
     * 读取输入流。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#inputStream
     */
    @Override
    public InputStream inputStream() {
        return inputStream;
    }

    /**
     * 将 {@code is} 保存到字段 {@code inputStream}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpRequest#setInputStream
     */
    @Override
    public void setInputStream(InputStream is) {
        inputStream = is;
        if (HttpMethods.isPost(method)) {
            postDecoder = null;
            postParsed = false;
        }
    }

    /**
     * 转换为字符串。内部调用 {@link #fieldToString}。
     */
    @Override
    public String toString() {
        return "DefaultHttpRequest{" + fieldToString() + '}';
    }

    /**
     * 内部调用 {@link #contentType}。
     */
    protected final String fieldToString() {
        return "method='" + method + '\'' + ", uri='" + uri + '\'' + ", contentType='" + contentType() + '\'';
    }
}
