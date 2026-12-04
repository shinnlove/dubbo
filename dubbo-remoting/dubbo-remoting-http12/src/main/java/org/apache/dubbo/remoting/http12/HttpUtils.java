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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.io.StreamUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.exception.DecodeException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import io.netty.buffer.UnpooledByteBufAllocator;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.cookie.Cookie;
import io.netty.handler.codec.http.cookie.CookieHeaderNames.SameSite;
import io.netty.handler.codec.http.cookie.DefaultCookie;
import io.netty.handler.codec.http.cookie.ServerCookieDecoder;
import io.netty.handler.codec.http.cookie.ServerCookieEncoder;
import io.netty.handler.codec.http.multipart.Attribute;
import io.netty.handler.codec.http.multipart.DefaultHttpDataFactory;
import io.netty.handler.codec.http.multipart.FileUpload;
import io.netty.handler.codec.http.multipart.HttpDataFactory;
import io.netty.handler.codec.http.multipart.HttpPostRequestDecoder;
import io.netty.handler.codec.http.multipart.InterfaceHttpData;

/**
 * HTTP 消息与传输中的 {@code HttpUtils}。可从 {@code decodeCookies} 查看具体处理。
 */
public final class HttpUtils {

    public static final ByteBufAllocator HEAP_ALLOC = new UnpooledByteBufAllocator(false, false);
    public static final HttpDataFactory DATA_FACTORY = new DefaultHttpDataFactory(DefaultHttpDataFactory.MINSIZE);
    public static final String CHARSET_PREFIX = "charset=";

    private HttpUtils() {}

    /**
     * 读取状态消息。结果取自 {@code HttpResponseStatus.valueOf(status).reasonPhrase()}。
     *
     * @param status 状态
     * @return 状态消息
     */
    public static String getStatusMessage(int status) {
        return HttpResponseStatus.valueOf(status).reasonPhrase();
    }

    /**
     * 转换为状态字符串。
     * {@code statusCode == 200} 成立时返回 {@code HttpStatus.OK.getStatusString()}。
     *
     * @param statusCode 状态代码
     */
    public static String toStatusString(int statusCode) {
        if (statusCode == 200) {
            return HttpStatus.OK.getStatusString();
        }
        if (statusCode == 500) {
            return HttpStatus.INTERNAL_SERVER_ERROR.getStatusString();
        }
        return Integer.toString(statusCode);
    }

    /**
     * {@code StringUtils.isEmpty(value)} 成立时返回 {@code cookies}。
     * 相关处理委托给 {@code ServerCookieDecoder.LAX.decodeAll}。
     *
     * @param value 值
     */
    public static List<HttpCookie> decodeCookies(String value) {
        List<HttpCookie> cookies = new ArrayList<>();
        if (StringUtils.isEmpty(value)) {
            return cookies;
        }
        for (Cookie c : ServerCookieDecoder.LAX.decodeAll(value)) {
            cookies.add(new HttpCookie(c.name(), c.value()));
        }
        return cookies;
    }

    /**
     * 解析字符集。相关处理委托给 {@code contentType.lastIndexOf}。
     *
     * @param contentType 内容类型
     */
    public static String parseCharset(String contentType) {
        String charset = null;
        if (contentType == null) {
            charset = StringUtils.EMPTY_STRING;
        } else {
            int index = contentType.lastIndexOf(CHARSET_PREFIX);
            if (index == -1) {
                charset = StringUtils.EMPTY_STRING;
            } else {
                charset = contentType.substring(index + CHARSET_PREFIX.length()).trim();
                int splits = charset.indexOf(CommonConstants.SEMICOLON_SEPARATOR);
                if (splits == -1) {
                    return charset;
                } else {
                    return charset.substring(0, splits).trim();
                }
            }
        }
        return charset;
    }

    /**
     * 相关处理委托给 {@code c.setPath}。
     */
    public static String encodeCookie(HttpCookie cookie) {
        DefaultCookie c = new DefaultCookie(cookie.name(), cookie.value());
        c.setPath(cookie.path());
        c.setDomain(cookie.domain());
        c.setMaxAge(cookie.maxAge());
        c.setSecure(cookie.secure());
        c.setHttpOnly(cookie.httpOnly());
        c.setSameSite(SameSite.valueOf(cookie.sameSite()));
        return ServerCookieEncoder.LAX.encode(c);
    }

    /**
     * 首部为空时返回 {@code new ArrayList<>()}。内部调用 {@link #parseQuality}。
     *
     * @param header 首部
     */
    public static List<String> parseAccept(String header) {
        if (header == null) {
            return new ArrayList<>();
        }
        List<Item<String>> mediaTypes = new ArrayList<>();
        for (String item : StringUtils.tokenize(header, ',')) {
            int index = item.indexOf(';');
            mediaTypes.add(new Item<>(StringUtils.substring(item, 0, index), parseQuality(item, index)));
        }
        return Item.sortAndGet(mediaTypes);
    }

    /**
     * 相关处理委托给 {@code expr.indexOf}。
     *
     * @param index 下标
     */
    public static float parseQuality(String expr, int index) {
        float quality = 1.0F;
        if (index != -1) {
            int qStart = expr.indexOf("q=", index + 1);
            if (qStart != -1) {
                qStart += 2;
                int qEnd = expr.indexOf(';', qStart);
                int commaIndex = expr.indexOf(',', qStart);
                if (commaIndex != -1 && (qEnd == -1 || commaIndex < qEnd)) {
                    qEnd = commaIndex;
                }
                String qString = (qEnd == -1 ? expr.substring(qStart) : expr.substring(qStart, qEnd)).trim();
                try {
                    quality = Float.parseFloat(qString);
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return quality;
    }

    /**
     * 首部为空时返回 {@code new ArrayList<>()}。内部调用 {@link #parseLocale}。
     *
     * @param header 首部
     */
    public static List<Locale> parseAcceptLanguage(String header) {
        if (header == null) {
            return new ArrayList<>();
        }
        List<Item<Locale>> locales = new ArrayList<>();
        for (String item : StringUtils.tokenize(header, ',')) {
            int index = item.indexOf(';');
            String locale = StringUtils.substring(item, 0, index).trim();
            if (!locale.isEmpty()) {
                locales.add(new Item<>(parseLocale(locale), parseQuality(item, index)));
            }
        }
        return Item.sortAndGet(locales);
    }

    /**
     * 首部为空时返回 {@code new ArrayList<>()}。内部调用 {@link #parseLocale}。
     *
     * @param header 首部
     */
    public static List<Locale> parseContentLanguage(String header) {
        if (header == null) {
            return new ArrayList<>();
        }
        List<Locale> locales = new ArrayList<>();
        for (String item : StringUtils.tokenize(header, ',')) {
            locales.add(parseLocale(item));
        }
        return locales;
    }

    public static Locale parseLocale(String locale) {
        String[] parts = StringUtils.tokenize(locale, '-', '_');
        switch (parts.length) {
            case 2:
                return new Locale(parts[0], parts[1]);
            case 3:
                return new Locale(parts[0], parts[1], parts[2]);
            default:
                return new Locale(parts[0]);
        }
    }

    /**
     * 字符集为空时返回 {@code new HttpPostRequestDecoder(DATA_FACTORY, nRequest)}。
     * 执行期间关闭 {@code inputStream}。
     *
     * @param request 请求
     * @param inputStream 输入流
     * @param charset 字符集
     */
    @SuppressWarnings("deprecation")
    public static HttpPostRequestDecoder createPostRequestDecoder(
            HttpRequest request, InputStream inputStream, String charset) {
        ByteBuf data;
        boolean canMark = inputStream.markSupported();
        try {
            if (canMark) {
                inputStream.mark(Integer.MAX_VALUE);
            }
            if (inputStream.available() == 0) {
                return null;
            } else {
                data = HEAP_ALLOC.buffer();
                ByteBufOutputStream os = new ByteBufOutputStream(data);
                StreamUtils.copy(inputStream, os);
            }
        } catch (IOException e) {
            throw new DecodeException("Error while reading post data: " + e.getMessage(), e);
        } finally {
            try {
                if (canMark) {
                    inputStream.reset();
                } else {
                    inputStream.close();
                }
            } catch (IOException ignored) {
            }
        }
        DefaultFullHttpRequest nRequest = new DefaultFullHttpRequest(
                HttpVersion.HTTP_1_1,
                HttpMethod.POST,
                request.uri(),
                data,
                new DefaultHttpHeaders(false),
                new DefaultHttpHeaders(false));
        HttpHeaders headers = nRequest.headers();
        request.headers().forEach(e -> headers.add(e.getKey(), e.getValue()));

        if (charset == null) {
            return new HttpPostRequestDecoder(DATA_FACTORY, nRequest);
        } else {
            return new HttpPostRequestDecoder(DATA_FACTORY, nRequest, Charset.forName(charset));
        }
    }

    /**
     * 相关处理委托给 {@code e.getMessage}。
     */
    public static String readPostValue(InterfaceHttpData item) {
        try {
            return ((Attribute) item).getValue();
        } catch (IOException e) {
            throw new DecodeException("Error while reading post value: " + e.getMessage(), e);
        }
    }

    /**
     * 新建并返回 {@code DefaultFileUploadAdapter}。
     */
    public static HttpRequest.FileUpload readUpload(InterfaceHttpData item) {
        return new DefaultFileUploadAdapter((FileUpload) item);
    }

    /**
     * HTTP 消息与传输中的适配器。
     * 承接 {@link org.apache.dubbo.remoting.http12.HttpRequest.FileUpload} 的约定。
     */
    private static final class DefaultFileUploadAdapter implements HttpRequest.FileUpload {
        /** 在 {@link #name} 中通过 {@code getName} 访问的 {@code FileUpload}。 */
        private final FileUpload fu;

        /** 输入流。保存 {@link #inputStream} 返回的值。 */
        private InputStream inputStream;

        /**
         * 构造时保存{@code fu}。
         */
        DefaultFileUploadAdapter(FileUpload fu) {
            this.fu = fu;
        }

        /**
         * 结果取自 {@code fu.getName()}。
         *
         * @see org.apache.dubbo.remoting.http12.HttpRequest.FileUpload#name
         */
        @Override
        public String name() {
            return fu.getName();
        }

        /**
         * 结果取自 {@code fu.getFilename()}。
         *
         * @see org.apache.dubbo.remoting.http12.HttpRequest.FileUpload#filename
         */
        @Override
        public String filename() {
            return fu.getFilename();
        }

        /**
         * 结果取自 {@code fu.getContentType()}。
         *
         * @see org.apache.dubbo.remoting.http12.HttpRequest.FileUpload#contentType
         */
        @Override
        public String contentType() {
            return fu.getContentType();
        }

        /**
         * 相关处理委托给 {@code fu.length}。
         *
         * @see org.apache.dubbo.remoting.http12.HttpRequest.FileUpload#size
         */
        @Override
        public int size() {
            return (int) fu.length();
        }

        /**
         * 相关处理委托给 {@code fu.content}。
         *
         * @see org.apache.dubbo.remoting.http12.HttpRequest.FileUpload#inputStream
         */
        @Override
        public InputStream inputStream() {
            if (inputStream == null) {
                inputStream = new ByteBufInputStream(fu.content());
            }
            return inputStream;
        }
    }

    /**
     * 保存HTTP 消息与传输所需的值、{@code q}。
     */
    private static final class Item<V> implements Comparable<Item<V>> {
        /** 值。 */
        private final V value;

        private final float q;

        /**
         * 构造时保存值、{@code q}。
         *
         * @param value 值
         */
        public Item(V value, float q) {
            this.value = value;
            this.q = q;
        }

        /**
         * 按本类型的自然顺序与另一对象比较。结果取自 {@code Float.compare(o.q, q)}。
         */
        @Override
        public int compareTo(Item<V> o) {
            return Float.compare(o.q, q);
        }

        /**
         * {@code size == 0} 成立时返回 {@code Collections.emptyList()}。
         * 通过 {@code values} 追加条目。
         */
        public static <T> List<T> sortAndGet(List<Item<T>> items) {
            int size = items.size();
            if (size == 0) {
                return Collections.emptyList();
            }
            if (size == 1) {
                return Collections.singletonList(items.get(0).value);
            }
            Collections.sort(items);
            List<T> values = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                values.add(items.get(i).value);
            }
            return values;
        }
    }
}
