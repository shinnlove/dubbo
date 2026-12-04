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

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * HTTP 消息与传输的接口。
 * 承接 {@link org.apache.dubbo.remoting.http12.RequestMetadata} 的约定。
 */
public interface HttpRequest extends RequestMetadata {

    /**
     * 实现 {@code isHttp2} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isHttp2();

    /**
     * 实现 {@code method} 时返回 {@code String} 类型的结果。
     */
    String method();

    /**
     * 设置方法。
     *
     * @param method 方法
     */
    void setMethod(String method);

    /**
     * 实现 {@code uri} 时返回 {@code String} 类型的结果。
     */
    String uri();

    /**
     * 实现 {@code setUri} 时以{@code uri}为输入。
     */
    void setUri(String uri);

    /**
     * 实现 {@code path} 时返回 {@code String} 类型的结果。
     */
    String path();

    /**
     * 实现 {@code rawPath} 时返回 {@code String} 类型的结果。
     */
    String rawPath();

    /**
     * 实现 {@code query} 时返回 {@code String} 类型的结果。
     */
    String query();

    /**
     * 实现 {@code header} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String header(CharSequence name);

    /**
     * 实现 {@code headerValues} 时以名称为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param name 名称
     */
    List<String> headerValues(CharSequence name);

    /**
     * 实现 {@code dateHeader} 时以名称为输入，返回 {@code Date} 类型的结果。
     *
     * @param name 名称
     */
    Date dateHeader(CharSequence name);

    /**
     * 检查当前对象是否包含首部。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    boolean hasHeader(CharSequence name);

    /**
     * 实现 {@code headerNames} 时返回 {@code Collection<String>} 类型的结果。
     */
    Collection<String> headerNames();

    /**
     * 实现 {@code headers} 时返回 {@code HttpHeaders} 类型的结果。
     */
    HttpHeaders headers();

    /**
     * 设置首部。
     *
     * @param name 名称
     * @param value 值
     */
    void setHeader(CharSequence name, String value);

    /**
     * 设置首部。
     *
     * @param name 名称
     * @param values 多个值
     */
    void setHeader(CharSequence name, List<String> values);

    /**
     * 设置首部。
     *
     * @param name 名称
     * @param value 值
     */
    void setHeader(CharSequence name, Date value);

    /**
     * 实现 {@code cookies} 时返回 {@code Collection<HttpCookie>} 类型的结果。
     */
    Collection<HttpCookie> cookies();

    /**
     * 实现 {@code cookie} 时以名称为输入，返回 {@code HttpCookie} 类型的结果。
     *
     * @param name 名称
     */
    HttpCookie cookie(String name);

    /**
     * 实现 {@code contentLength} 时返回 {@code int} 类型的结果。
     */
    int contentLength();

    /**
     * 实现 {@code contentType} 时返回 {@code String} 类型的结果。
     */
    String contentType();

    /**
     * 设置内容类型。
     *
     * @param contentType 内容类型
     */
    void setContentType(String contentType);

    /**
     * 实现 {@code mediaType} 时返回 {@code String} 类型的结果。
     */
    String mediaType();

    /**
     * 实现 {@code charset} 时返回 {@code String} 类型的结果。
     */
    String charset();

    /**
     * 实现 {@code charsetOrDefault} 时返回 {@code Charset} 类型的结果。
     */
    Charset charsetOrDefault();

    /**
     * 设置字符集。
     *
     * @param charset 字符集
     */
    void setCharset(String charset);

    /**
     * 实现 {@code accept} 时返回 {@code String} 类型的结果。
     */
    String accept();

    /**
     * 实现 {@code locale} 时返回 {@code Locale} 类型的结果。
     */
    Locale locale();

    /**
     * 实现 {@code locales} 时返回 {@code List<Locale>} 类型的结果。
     */
    List<Locale> locales();

    /**
     * 实现 {@code scheme} 时返回 {@code String} 类型的结果。
     */
    String scheme();

    /**
     * 实现 {@code serverHost} 时返回 {@code String} 类型的结果。
     */
    String serverHost();

    /**
     * 实现 {@code serverName} 时返回 {@code String} 类型的结果。
     */
    String serverName();

    /**
     * 实现 {@code serverPort} 时返回 {@code int} 类型的结果。
     */
    int serverPort();

    /**
     * 实现 {@code remoteHost} 时返回 {@code String} 类型的结果。
     */
    String remoteHost();

    /**
     * 实现 {@code remoteAddr} 时返回 {@code String} 类型的结果。
     */
    String remoteAddr();

    /**
     * 实现 {@code remotePort} 时返回 {@code int} 类型的结果。
     */
    int remotePort();

    /**
     * 实现 {@code localHost} 时返回 {@code String} 类型的结果。
     */
    String localHost();

    /**
     * 实现 {@code localAddr} 时返回 {@code String} 类型的结果。
     */
    String localAddr();

    /**
     * 实现 {@code localPort} 时返回 {@code int} 类型的结果。
     */
    int localPort();

    /**
     * 实现 {@code parameter} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String parameter(String name);

    /**
     * 实现 {@code parameter} 时以名称、缺省值为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     * @param defaultValue 缺省值
     */
    String parameter(String name, String defaultValue);

    /**
     * 实现 {@code parameterValues} 时以名称为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param name 名称
     */
    List<String> parameterValues(String name);

    /**
     * 实现 {@code queryParameter} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String queryParameter(String name);

    /**
     * 实现 {@code queryParameterValues} 时以名称为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param name 名称
     */
    List<String> queryParameterValues(String name);

    /**
     * 实现 {@code queryParameterNames} 时返回 {@code Collection<String>} 类型的结果。
     */
    Collection<String> queryParameterNames();

    /**
     * 实现 {@code queryParameters} 时返回 {@code Map<String, List<String>>} 类型的结果。
     */
    Map<String, List<String>> queryParameters();

    /**
     * 实现 {@code formParameter} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String formParameter(String name);

    /**
     * 实现 {@code formParameterValues} 时以名称为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param name 名称
     */
    List<String> formParameterValues(String name);

    /**
     * 实现 {@code formParameterNames} 时返回 {@code Collection<String>} 类型的结果。
     */
    Collection<String> formParameterNames();

    /**
     * 检查当前对象是否包含参数。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    boolean hasParameter(String name);

    /**
     * 实现 {@code parameterNames} 时返回 {@code Collection<String>} 类型的结果。
     */
    Collection<String> parameterNames();

    /**
     * 实现 {@code parts} 时返回 {@code Collection<FileUpload>} 类型的结果。
     */
    Collection<FileUpload> parts();

    /**
     * 实现 {@code part} 时以名称为输入，返回 {@code FileUpload} 类型的结果。
     *
     * @param name 名称
     */
    FileUpload part(String name);

    /**
     * 实现 {@code attribute} 时以名称为输入，返回 {@code T} 类型的结果。
     *
     * @param name 名称
     */
    <T> T attribute(String name);

    /**
     * 移除属性。
     *
     * @param name 名称
     */
    void removeAttribute(String name);

    /**
     * 设置属性。
     *
     * @param name 名称
     * @param value 值
     */
    void setAttribute(String name, Object value);

    /**
     * 检查当前对象是否包含属性。
     *
     * @param name 名称
     * @return 条件是否成立
     */
    boolean hasAttribute(String name);

    /**
     * 实现 {@code attributeNames} 时返回 {@code Collection<String>} 类型的结果。
     */
    Collection<String> attributeNames();

    /**
     * 实现 {@code attributes} 时返回 {@code Map<String, Object>} 类型的结果。
     */
    Map<String, Object> attributes();

    /**
     * 实现 {@code inputStream} 时返回 {@code InputStream} 类型的结果。
     */
    InputStream inputStream();

    /**
     * 设置输入流。
     */
    void setInputStream(InputStream is);

    /**
     * HTTP 消息与传输的接口。调用方可通过 {@code name} 使用这一契约。
     */
    interface FileUpload {

        /**
         * 实现 {@code name} 时返回 {@code String} 类型的结果。
         */
        String name();

        /**
         * 实现 {@code filename} 时返回 {@code String} 类型的结果。
         */
        String filename();

        /**
         * 实现 {@code contentType} 时返回 {@code String} 类型的结果。
         */
        String contentType();

        /**
         * 实现 {@code size} 时返回 {@code int} 类型的结果。
         */
        int size();

        /**
         * 实现 {@code inputStream} 时返回 {@code InputStream} 类型的结果。
         */
        InputStream inputStream();
    }
}
