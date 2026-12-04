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

import java.io.OutputStream;
import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * HTTP 消息与传输的接口。调用方可通过 {@code status} 使用这一契约。
 */
public interface HttpResponse {

    /**
     * 实现 {@code status} 时返回 {@code int} 类型的结果。
     */
    int status();

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    void setStatus(int status);

    /**
     * 实现 {@code header} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String header(CharSequence name);

    /**
     * 实现 {@code dateHeader} 时以名称为输入，返回 {@code Date} 类型的结果。
     *
     * @param name 名称
     */
    Date dateHeader(CharSequence name);

    /**
     * 实现 {@code headerValues} 时以名称为输入，返回 {@code List<String>} 类型的结果。
     *
     * @param name 名称
     */
    List<String> headerValues(CharSequence name);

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
     * 添加首部。
     *
     * @param name 名称
     * @param value 值
     */
    void addHeader(CharSequence name, String value);

    /**
     * 添加首部。
     *
     * @param name 名称
     * @param value 值
     */
    void addHeader(CharSequence name, Date value);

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
     * @param value 值
     */
    void setHeader(CharSequence name, Date value);

    /**
     * 设置首部。
     *
     * @param name 名称
     * @param value 值
     */
    void setHeader(CharSequence name, List<String> value);

    /**
     * 实现 {@code addCookie} 时以{@code cookie}为输入。
     */
    void addCookie(HttpCookie cookie);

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
     * 设置字符集。
     *
     * @param charset 字符集
     */
    void setCharset(String charset);

    /**
     * 实现 {@code locale} 时返回 {@code String} 类型的结果。
     */
    String locale();

    /**
     * 实现 {@code setLocale} 时以{@code locale}为输入。
     */
    void setLocale(String locale);

    /**
     * 实现 {@code body} 时返回 {@code Object} 类型的结果。
     */
    Object body();

    /**
     * 设置消息体。
     *
     * @param body 消息体
     */
    void setBody(Object body);

    /**
     * 实现 {@code outputStream} 时返回 {@code OutputStream} 类型的结果。
     */
    OutputStream outputStream();

    /**
     * 设置输出流。
     */
    void setOutputStream(OutputStream os);

    /**
     * 实现 {@code sendRedirect} 时以{@code location}为输入。
     */
    void sendRedirect(String location);

    /**
     * 发送错误。
     *
     * @param status 状态
     */
    void sendError(int status);

    /**
     * 发送错误。
     *
     * @param status 状态
     * @param message 消息
     */
    void sendError(int status, String message);

    /**
     * 判断空值条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isEmpty();

    /**
     * 判断内容空值条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isContentEmpty();

    /**
     * 实现 {@code isCommitted} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isCommitted();

    void commit();

    /**
     * 实现 {@code setCommitted} 时以{@code committed}为输入。
     */
    void setCommitted(boolean committed);

    void reset();

    /**
     * 重置缓冲区。
     */
    void resetBuffer();

    /**
     * 转换为HTTP结果。
     */
    HttpResult<Object> toHttpResult();
}
