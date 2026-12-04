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
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.remoting.http12.message.DefaultHttpResponse;

import javax.servlet.ServletOutputStream;
import javax.servlet.WriteListener;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletResponse;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;

/**
 * Triple 协议调用中的适配器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.DefaultHttpResponse} 的约定。
 */
public class ServletHttpResponseAdapter extends DefaultHttpResponse implements HttpServletResponse {

    /** 保存 {@link #getOutputStream} 返回的值。 */
    private ServletOutputStream sos;

    /** 写入器。保存 {@link #getWriter} 返回的值。 */
    private PrintWriter writer;

    /**
     * 将处理委托给下层对象。具体调用 {@code addCookie(Helper.convert(cookie))}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#addCookie
     */
    @Override
    public void addCookie(Cookie cookie) {
        addCookie(Helper.convert(cookie));
    }

    /**
     * 检查是否包含首部。判定条件为 {@code hasHeader(name)}。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    @Override
    public boolean containsHeader(String name) {
        return hasHeader(name);
    }

    /**
     * 编码URL。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public String encodeURL(String url) {
        return url;
    }

    /**
     * 返回路径中使用 {@code url} 作为结果。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public String encodeRedirectURL(String url) {
        return url;
    }

    /**
     * 编码URL。
     *
     * @param url 本次操作使用的 URL
     */
    public String encodeUrl(String url) {
        return url;
    }

    /**
     * 返回路径中使用 {@code url} 作为结果。
     *
     * @param url 本次操作使用的 URL
     */
    public String encodeRedirectUrl(String url) {
        return url;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code sendRedirect(location)}。
     */
    public void sendRedirect(String location, int sc, boolean clearBuffer) {
        sendRedirect(location);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setHeader(name, new Date(date))}。
     *
     * @param name 名称
     */
    @Override
    public void setDateHeader(String name, long date) {
        setHeader(name, new Date(date));
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code addHeader(name, new Date(date))}。
     *
     * @param name 名称
     */
    @Override
    public void addDateHeader(String name, long date) {
        addHeader(name, new Date(date));
    }

    /**
     * 设置首部。具体调用 {@code super.setHeader(name, value)}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void setHeader(String name, String value) {
        super.setHeader(name, value);
    }

    /**
     * 添加首部。具体调用 {@code super.addHeader(name, value)}。
     *
     * @param name 名称
     * @param value 值
     * @see org.apache.dubbo.remoting.http12.HttpResponse
     */
    @Override
    public void addHeader(String name, String value) {
        super.addHeader(name, value);
    }

    /**
     * 设置整数首部。具体调用 {@code setHeader(name, String.valueOf(value))}。
     *
     * @param name 名称
     * @param value 值
     */
    @Override
    public void setIntHeader(String name, int value) {
        setHeader(name, String.valueOf(value));
    }

    /**
     * 添加整数首部。具体调用 {@code addHeader(name, String.valueOf(value))}。
     *
     * @param name 名称
     * @param value 值
     */
    @Override
    public void addIntHeader(String name, int value) {
        addHeader(name, String.valueOf(value));
    }

    /**
     * 设置状态。
     */
    public void setStatus(int sc, String sm) {
        setStatus(sc);
        setBody(sm);
    }

    /**
     * 读取状态。结果取自 {@code status()}。
     *
     * @return 状态
     */
    @Override
    public int getStatus() {
        return status();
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
     * 读取首部集合。结果取自 {@code headerValues(name)}。
     *
     * @param name 名称
     * @return 首部集合
     */
    @Override
    public Collection<String> getHeaders(String name) {
        return headerValues(name);
    }

    /**
     * 读取首部名称集合。结果取自 {@code headerNames()}。
     *
     * @return 首部名称集合
     */
    @Override
    public Collection<String> getHeaderNames() {
        return headerNames();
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
     * 读取内容类型。结果取自 {@code contentType()}。
     *
     * @return 内容类型
     */
    @Override
    public String getContentType() {
        return contentType();
    }

    /**
     * 读取输出流。
     *
     * @return 输出流
     */
    @Override
    public ServletOutputStream getOutputStream() {
        if (sos == null) {
            sos = new HttpOutputStream(outputStream());
        }
        return sos;
    }

    /**
     * 读取写入器。其中读取字符编码方式的步骤交给 {@link #getCharacterEncoding}。
     *
     * @return 写入器
     */
    @Override
    public PrintWriter getWriter() {
        if (writer == null) {
            String ce = getCharacterEncoding();
            Charset charset = ce == null ? StandardCharsets.UTF_8 : Charset.forName(ce);
            writer = new PrintWriter(new OutputStreamWriter(outputStream(), charset), true);
        }
        return writer;
    }

    /**
     * 设置字符编码方式。具体调用 {@code setCharset(charset)}。
     *
     * @param charset 字符集
     */
    @Override
    public void setCharacterEncoding(String charset) {
        setCharset(charset);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void setContentLength(int len) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void setContentLengthLong(long len) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param size 大小
     */
    @Override
    public void setBufferSize(int size) {}

    /**
     * 读取缓冲区大小。该实现固定返回 {@code 0}。
     *
     * @return 缓冲区大小
     */
    @Override
    public int getBufferSize() {
        return 0;
    }

    /**
     * 执行期间刷新 {@code os}。
     */
    @Override
    public void flushBuffer() throws IOException {
        //noinspection resource
        OutputStream os = outputStream();
        if (os instanceof BufferedOutputStream) {
            os.flush();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code setLocale(loc.toLanguageTag())}。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResponse#setLocale
     */
    @Override
    public void setLocale(Locale loc) {
        setLocale(loc.toLanguageTag());
    }

    /**
     * 相关处理委托给 {@code HttpUtils.parseContentLanguage}。
     */
    @Override
    public Locale getLocale() {
        Locale locale = CollectionUtils.first(HttpUtils.parseContentLanguage(locale()));
        return locale == null ? Locale.getDefault() : locale;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.remoting.http12.message.DefaultHttpResponse#toString
     */
    @Override
    public String toString() {
        return "ServletHttpResponseAdapter{" + fieldToString() + '}';
    }

    /**
     * Triple 协议调用中的 {@code HttpOutputStream}。承接 {@code ServletOutputStream} 的约定。
     * 主要处理入口为 {@code write}。
     */
    private static final class HttpOutputStream extends ServletOutputStream {

        /** 输出流。 */
        private final OutputStream outputStream;

        /**
         * 构造时保存输出流。
         *
         * @param outputStream 输出流
         */
        private HttpOutputStream(OutputStream outputStream) {
            this.outputStream = outputStream;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code outputStream.write(b)}。
         */
        @Override
        public void write(int b) throws IOException {
            outputStream.write(b);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code outputStream.write(b)}。
         */
        @Override
        public void write(byte[] b) throws IOException {
            outputStream.write(b);
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code outputStream.write(b, off, len)}。
         */
        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            outputStream.write(b, off, len);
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
         * 设置写监听器。
         *
         * @param writeListener 写监听器
         */
        @Override
        public void setWriteListener(WriteListener writeListener) {
            throw new UnsupportedOperationException();
        }
    }
}
