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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpConstants;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpVersion;
import org.apache.dubbo.remoting.http12.message.DefaultHttpRequest;

import javax.servlet.AsyncContext;
import javax.servlet.DispatcherType;
import javax.servlet.ReadListener;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletInputStream;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpUpgradeHandler;
import javax.servlet.http.Part;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.Principal;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Triple 协议调用中的适配器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.DefaultHttpRequest} 的约定。
 */
public class ServletHttpRequestAdapter extends DefaultHttpRequest implements HttpServletRequest {

    /** 保存 {@link #getServletContext} 返回的值。 */
    private final ServletContext servletContext;

    /** 在 {@code getSession} 中通过 {@code getSession} 访问的 {@code HttpSessionFactory}。 */
    private final HttpSessionFactory sessionFactory;

    /** 保存 {@link #getInputStream} 返回的值。 */
    private ServletInputStream sis;

    /** 读取器。保存 {@link #getReader} 返回的值。 */
    private BufferedReader reader;

    /**
     * 构造时保存{@code servletContext}、{@code sessionFactory}。
     *
     * @param metadata 元数据
     * @param channel 通道
     */
    public ServletHttpRequestAdapter(
            HttpMetadata metadata,
            HttpChannel channel,
            ServletContext servletContext,
            HttpSessionFactory sessionFactory) {
        super(metadata, channel);
        this.servletContext = servletContext;
        this.sessionFactory = sessionFactory;
    }

    /**
     * 结果取自 {@code header("www-authenticate")}。
     */
    @Override
    public String getAuthType() {
        return header("www-authenticate");
    }

    /**
     * 结果取自 {@code Helper.convertCookies(cookies())}。
     */
    @Override
    public Cookie[] getCookies() {
        return Helper.convertCookies(cookies());
    }

    /**
     * 相关处理委托给 {@code date.getTime}。
     *
     * @param name 名称
     */
    @Override
    public long getDateHeader(String name) {
        Date date = dateHeader(name);
        return date == null ? -1L : date.getTime();
    }

    /**
     * 读取首部。结果取自 {@code header(name)}。
     *
     * @param name 名称
     * @return 首部
     */
    @Override
    public String getHeader(String name) {
        return header(name);
    }

    /**
     * 读取首部集合。结果取自 {@code Collections.enumeration(headerValues(name))}。
     *
     * @param name 名称
     * @return 首部集合
     */
    @Override
    public Enumeration<String> getHeaders(String name) {
        return Collections.enumeration(headerValues(name));
    }

    /**
     * 读取首部名称集合。结果取自 {@code Collections.enumeration(headerNames())}。
     *
     * @return 首部名称集合
     */
    @Override
    public Enumeration<String> getHeaderNames() {
        return Collections.enumeration(headerNames());
    }

    /**
     * 读取整数首部。其中读取首部的步骤交给 {@link #getHeader}。
     *
     * @param name 名称
     * @return 整数首部
     */
    @Override
    public int getIntHeader(String name) {
        String headerValue = getHeader(name);
        try {
            return Integer.parseInt(headerValue);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 读取方法。结果取自 {@code method()}。
     *
     * @return 方法
     */
    @Override
    public String getMethod() {
        return method();
    }

    /**
     * 读取路径信息。该实现固定返回 {@code null}。
     *
     * @return 路径信息
     */
    @Override
    public String getPathInfo() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public String getPathTranslated() {
        return null;
    }

    /**
     * 读取上下文路径。该实现固定返回 {@code ""}。
     *
     * @return 上下文路径
     */
    @Override
    public String getContextPath() {
        return "";
    }

    /**
     * 读取查询字符串。结果取自 {@code query()}。
     *
     * @return 查询字符串
     */
    @Override
    public String getQueryString() {
        return query();
    }

    @Override
    public String getRemoteUser() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isUserInRole(String role) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Principal getUserPrincipal() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getRequestedSessionId() {
        throw new UnsupportedOperationException();
    }

    /**
     * 结果取自 {@code path()}。
     */
    @Override
    public String getRequestURI() {
        return path();
    }

    /**
     * 读取请求URL。其中读取协议方案的步骤交给 {@link #getScheme}。
     *
     * @return 请求URL
     */
    @Override
    public StringBuffer getRequestURL() {
        StringBuffer url = new StringBuffer(32);
        String scheme = getScheme();
        int port = getServerPort();
        url.append(scheme).append("://").append(getServerName());
        if (HttpConstants.HTTP.equals(scheme) && port != 80 || HttpConstants.HTTPS.equals(scheme) && port != 443) {
            url.append(':');
            url.append(port);
        }
        url.append(path());
        return url;
    }

    /**
     * 结果取自 {@code path()}。
     */
    @Override
    public String getServletPath() {
        return path();
    }

    /**
     * {@code sessionFactory}为空时抛出 {@code UnsupportedOperationException}。
     * 相关处理委托给 {@code sessionFactory.getSession}。
     */
    @Override
    public HttpSession getSession(boolean create) {
        if (sessionFactory == null) {
            throw new UnsupportedOperationException("No HttpSessionFactory found");
        }
        return sessionFactory.getSession(this, create);
    }

    /**
     * 结果取自 {@code getSession(true)}。
     */
    @Override
    public HttpSession getSession() {
        return getSession(true);
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public String changeSessionId() {
        return null;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isRequestedSessionIdValid() {
        return true;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isRequestedSessionIdFromCookie() {
        return true;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isRequestedSessionIdFromURL() {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    public boolean isRequestedSessionIdFromUrl() {
        return false;
    }

    @Override
    public boolean authenticate(HttpServletResponse response) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void login(String username, String password) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void logout() {
        throw new UnsupportedOperationException();
    }

    /**
     * 结果取自 {@code Helper.convertParts(parts())}。
     */
    @Override
    public Collection<Part> getParts() {
        return Helper.convertParts(parts());
    }

    /**
     * 结果取自 {@code Helper.convert(part(name))}。
     *
     * @param name 名称
     */
    @Override
    public FileUploadPart getPart(String name) {
        return Helper.convert(part(name));
    }

    @Override
    public <T extends HttpUpgradeHandler> T upgrade(Class<T> handlerClass) {
        throw new UnsupportedOperationException();
    }

    /**
     * 读取属性。结果取自 {@code attribute(name)}。
     *
     * @param name 名称
     * @return 属性
     */
    @Override
    public Object getAttribute(String name) {
        return attribute(name);
    }

    /**
     * 读取属性名称集合。结果取自 {@code Collections.enumeration(attributeNames())}。
     *
     * @return 属性名称集合
     */
    @Override
    public Enumeration<String> getAttributeNames() {
        return Collections.enumeration(attributeNames());
    }

    /**
     * 读取字符编码方式。结果取自 {@code charset()}。
     *
     * @return 字符编码方式
     */
    @Override
    public String getCharacterEncoding() {
        return charset();
    }

    /**
     * 设置字符编码方式。具体调用 {@code setCharset(env)}。
     */
    @Override
    public void setCharacterEncoding(String env) {
        setCharset(env);
    }

    /**
     * 读取内容长度。结果取自 {@code contentLength()}。
     *
     * @return 内容长度
     */
    @Override
    public int getContentLength() {
        return contentLength();
    }

    /**
     * 读取内容长度长整型。结果取自 {@code contentLength()}。
     *
     * @return 内容长度长整型
     */
    @Override
    public long getContentLengthLong() {
        return contentLength();
    }

    /**
     * 读取内容类型。结果取自 {@code contentType()}。
     *
     * @return 内容类型
     */
    @Override
    public String getContentType() {
        return contentType();
    }

    /**
     * 读取输入流。
     *
     * @return 输入流
     */
    @Override
    public ServletInputStream getInputStream() {
        if (sis == null) {
            sis = new HttpInputStream(inputStream());
        }
        return sis;
    }

    /**
     * 读取参数。结果取自 {@code parameter(name)}。
     *
     * @param name 名称
     * @return 参数
     */
    @Override
    public String getParameter(String name) {
        return parameter(name);
    }

    /**
     * 读取参数名称集合。结果取自 {@code Collections.enumeration(parameterNames())}。
     *
     * @return 参数名称集合
     */
    @Override
    public Enumeration<String> getParameterNames() {
        return Collections.enumeration(parameterNames());
    }

    /**
     * 读取参数多个值。相关处理委托给 {@code values.toArray}。
     *
     * @param name 名称
     * @return 参数多个值
     */
    @Override
    public String[] getParameterValues(String name) {
        List<String> values = parameterValues(name);
        return values == null ? null : values.toArray(new String[0]);
    }

    /**
     * 读取参数映射表。{@code paramNames.isEmpty()} 成立时返回 {@code Collections.emptyMap()}。
     *
     * @return 参数映射表
     */
    @Override
    public Map<String, String[]> getParameterMap() {
        Collection<String> paramNames = parameterNames();
        if (paramNames.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String[]> result = CollectionUtils.newLinkedHashMap(paramNames.size());
        for (String paramName : paramNames) {
            result.put(paramName, getParameterValues(paramName));
        }
        return result;
    }

    /**
     * 读取协议。
     * 结果取自 {@code isHttp2() ? HttpVersion.HTTP2.getProtocol() : HttpVersion.HTTP1.getProtocol()}。
     *
     * @return 协议
     */
    @Override
    public String getProtocol() {
        return isHttp2() ? HttpVersion.HTTP2.getProtocol() : HttpVersion.HTTP1.getProtocol();
    }

    /**
     * 读取协议方案。结果取自 {@code scheme()}。
     *
     * @return 协议方案
     */
    @Override
    public String getScheme() {
        return scheme();
    }

    /**
     * 读取服务端名称。结果取自 {@code serverName()}。
     *
     * @return 服务端名称
     */
    @Override
    public String getServerName() {
        return serverName();
    }

    /**
     * 读取服务端端口。其中读取协议方案的步骤交给 {@link #getScheme}。
     *
     * @return 服务端端口
     */
    @Override
    public int getServerPort() {
        int port = serverPort();
        if (port < 0) {
            String scheme = getScheme();
            if (HttpConstants.HTTP.equals(scheme)) {
                return 80;
            }
            if (HttpConstants.HTTPS.equals(scheme)) {
                return 443;
            }
        }
        return port;
    }

    /**
     * 读取读取器。
     *
     * @return 读取器
     */
    @Override
    public BufferedReader getReader() {
        if (reader == null) {
            reader = new BufferedReader(new InputStreamReader(inputStream(), charsetOrDefault()));
        }
        return reader;
    }

    /**
     * 结果取自 {@code remoteAddr()}。
     */
    @Override
    public String getRemoteAddr() {
        return remoteAddr();
    }

    /**
     * 读取对端主机号。结果取自 {@code remoteHost()}。
     *
     * @return 对端主机号
     */
    @Override
    public String getRemoteHost() {
        return remoteHost();
    }

    /**
     * 结果取自 {@code locale()}。
     */
    @Override
    public Locale getLocale() {
        return locale();
    }

    /**
     * 结果取自 {@code Collections.enumeration(locales())}。
     */
    @Override
    public Enumeration<Locale> getLocales() {
        return Collections.enumeration(locales());
    }

    /**
     * 检查当前状态。判定条件为 {@code HttpConstants.HTTPS.equals(scheme())}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isSecure() {
        return HttpConstants.HTTPS.equals(scheme());
    }

    /**
     * 读取请求分派器。
     *
     * @param path 路径
     * @return 请求分派器
     */
    @Override
    public RequestDispatcher getRequestDispatcher(String path) {
        throw new UnsupportedOperationException();
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param path 路径
     */
    public String getRealPath(String path) {
        return null;
    }

    /**
     * 读取对端端口。结果取自 {@code remotePort()}。
     *
     * @return 对端端口
     */
    @Override
    public int getRemotePort() {
        return remotePort();
    }

    /**
     * 读取本地名称。结果取自 {@code localHost()}。
     *
     * @return 本地名称
     */
    @Override
    public String getLocalName() {
        return localHost();
    }

    /**
     * 结果取自 {@code localAddr()}。
     */
    @Override
    public String getLocalAddr() {
        return localAddr();
    }

    /**
     * 读取本地端口。结果取自 {@code localPort()}。
     *
     * @return 本地端口
     */
    @Override
    public int getLocalPort() {
        return localPort();
    }

    /**
     * 返回字段 {@code servletContext}。
     */
    @Override
    public ServletContext getServletContext() {
        return servletContext;
    }

    /**
     * 启动异步。
     */
    @Override
    public AsyncContext startAsync() throws IllegalStateException {
        throw new IllegalStateException();
    }

    /**
     * 启动异步。
     */
    @Override
    public AsyncContext startAsync(ServletRequest servletRequest, ServletResponse servletResponse)
            throws IllegalStateException {
        throw new IllegalStateException();
    }

    /**
     * 判断异步已启动条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAsyncStarted() {
        return false;
    }

    /**
     * 判断异步支持的条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAsyncSupported() {
        return false;
    }

    /**
     * 读取异步上下文。
     *
     * @return 异步上下文
     */
    @Override
    public AsyncContext getAsyncContext() {
        throw new IllegalStateException();
    }

    /**
     * 读取分派器类型。
     *
     * @return 分派器类型
     */
    @Override
    public DispatcherType getDispatcherType() {
        return DispatcherType.REQUEST;
    }

    /* jakarta placeholder */

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.remoting.http12.message.DefaultHttpRequest#toString
     */
    @Override
    public String toString() {
        return "ServletHttpRequestAdapter{" + fieldToString() + '}';
    }

    /**
     * Triple 协议调用中的 {@code HttpInputStream}。承接 {@code ServletInputStream} 的约定。
     * 主要处理入口为 {@code read}。
     */
    private static final class HttpInputStream extends ServletInputStream {

        /** 由 {@link #close} 关闭的输入流。 */
        private final InputStream is;

        /**
         * 构造时保存{@code is}。
         */
        HttpInputStream(InputStream is) {
            this.is = is;
        }

        /**
         * 结果取自 {@code is.read()}。
         */
        @Override
        public int read() throws IOException {
            return is.read();
        }

        /**
         * 结果取自 {@code is.read(b)}。
         */
        @Override
        public int read(byte[] b) throws IOException {
            return is.read(b);
        }

        /**
         * 结果取自 {@code is.read(b, off, len)}。
         */
        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return is.read(b, off, len);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code is.close()}。
         */
        @Override
        public void close() throws IOException {
            is.close();
        }

        /**
         * 相关处理委托给 {@code is.available}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isFinished() {
            try {
                return is.available() == 0;
            } catch (IOException e) {
                return false;
            }
        }

        /**
         * 此实现固定返回 {@code true}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean isReady() {
            return true;
        }

        /**
         * 设置读监听器。
         *
         * @param readListener 读监听器
         */
        @Override
        public void setReadListener(ReadListener readListener) {
            throw new UnsupportedOperationException();
        }
    }
}
