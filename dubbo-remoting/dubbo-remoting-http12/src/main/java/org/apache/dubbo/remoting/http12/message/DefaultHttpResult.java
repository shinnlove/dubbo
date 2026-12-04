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

import org.apache.dubbo.common.utils.DateUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.HttpStatus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * HTTP 消息与传输中的 {@code DefaultHttpResult}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpResult} 的约定。
 */
public class DefaultHttpResult<T> implements HttpResult<T> {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 状态。由 {@link #setStatus} 更新，{@link #getStatus} 读取。 */
    private int status;

    /** 首部集合的索引，映射类型为 {@code Map<String, List<String>>}。 */
    private Map<String, List<String>> headers;

    /** 消息体。由 {@link #setBody} 更新，{@link #getBody} 读取。 */
    private T body;

    /**
     * 读取状态。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResult#getStatus
     */
    @Override
    public int getStatus() {
        return status;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * 读取首部集合。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResult#getHeaders
     */
    @Override
    public Map<String, List<String>> getHeaders() {
        return headers;
    }

    /**
     * 设置首部集合。
     *
     * @param headers 首部集合
     */
    public void setHeaders(Map<String, List<String>> headers) {
        this.headers = headers;
    }

    /**
     * 读取消息体。
     *
     * @see org.apache.dubbo.remoting.http12.HttpResult#getBody
     */
    @Override
    public T getBody() {
        return body;
    }

    /**
     * 设置消息体。
     *
     * @param body 消息体
     */
    public void setBody(T body) {
        this.body = body;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DefaultHttpResult{" + "status=" + status + ", headers=" + headers + ", body=" + body + '}';
    }

    /**
     * HTTP 消息与传输中的构建器。处理入口为 {@code build}。
     */
    public static final class Builder<T> {

        /** 状态。由 {@code status} 更新的状态。 */
        private int status;

        /** 首部集合的索引，映射类型为 {@code Map<String, List<String>>}。 */
        private Map<String, List<String>> headers;

        /** 消息体。由 {@link #from} 更新的状态。 */
        private T body;

        /**
         * 设置状态。返回当前对象以便连续配置。
         *
         * @param status 状态
         */
        public Builder<T> status(int status) {
            this.status = status;
            return this;
        }

        /**
         * 将 {@code status.getCode()} 保存到字段 {@code status}。返回当前对象以便连续配置。
         *
         * @param status 状态
         */
        public Builder<T> status(HttpStatus status) {
            this.status = status.getCode();
            return this;
        }

        /**
         * 结果取自 {@code status(HttpStatus.OK.getCode())}。
         */
        public Builder<T> ok() {
            return status(HttpStatus.OK.getCode());
        }

        /**
         * 内部调用 {@code status}。
         *
         * @param url 本次操作使用的 URL
         */
        public Builder<T> moved(String url) {
            return status(HttpStatus.MOVED_PERMANENTLY).header(HttpHeaderNames.LOCATION.getName(), url);
        }

        /**
         * 结果取自 {@code status(HttpStatus.FOUND).header(HttpHeaderNames.LOCATION.getName(), url)}。
         *
         * @param url 本次操作使用的 URL
         */
        public Builder<T> found(String url) {
            return status(HttpStatus.FOUND).header(HttpHeaderNames.LOCATION.getName(), url);
        }

        /**
         * 结果取自 {@code status(HttpStatus.INTERNAL_SERVER_ERROR)}。
         */
        public Builder<T> error() {
            return status(HttpStatus.INTERNAL_SERVER_ERROR);
        }

        /**
         * {@code headers == null || headers.isEmpty()} 成立时返回 {@code this}。
         * 相关处理委托给 {@code hrs.putAll}。
         *
         * @param headers 首部集合
         */
        public Builder<T> headers(Map<String, List<String>> headers) {
            if (headers == null || headers.isEmpty()) {
                return this;
            }
            Map<String, List<String>> hrs = this.headers;
            if (hrs == null) {
                this.headers = new LinkedHashMap<>(headers);
            } else {
                hrs.putAll(headers);
            }
            return this;
        }

        /**
         * {@code headers == null || headers.isEmpty()} 成立时返回 {@code this}。
         * 通过 {@code hrs} 记录键值映射。
         *
         * @param headers 首部集合
         */
        public Builder<T> headers(HttpHeaders headers) {
            if (headers == null || headers.isEmpty()) {
                return this;
            }
            Map<String, List<String>> hrs = this.headers;
            if (hrs == null) {
                this.headers = hrs = new LinkedHashMap<>(headers.size());
            }
            for (Entry<CharSequence, String> entry : headers) {
                CharSequence key = entry.getKey();
                if (HttpHeaderNames.SET_COOKIE.getKey().equals(key)) {
                    hrs.computeIfAbsent(key.toString(), k -> new ArrayList<>(1)).add(entry.getValue());
                } else {
                    hrs.put(key.toString(), Collections.singletonList(entry.getValue()));
                }
            }
            return this;
        }

        /**
         * 内部调用 {@code headers}。
         *
         * @param key 键
         * @param values 多个值
         */
        public Builder<T> header(String key, List<String> values) {
            headers().put(key, values);
            return this;
        }

        /**
         * 内部调用 {@code headers}。
         *
         * @param key 键
         * @param values 多个值
         */
        public Builder<T> header(String key, String... values) {
            headers().put(key, Arrays.asList(values));
            return this;
        }

        /**
         * 内部调用 {@code headers}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> header(String key, String value) {
            headers().put(key, Collections.singletonList(value));
            return this;
        }

        /**
         * 结果取自 {@code StringUtils.isEmpty(value) ? this : header(key, value)}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> headerIf(String key, String value) {
            return StringUtils.isEmpty(value) ? this : header(key, value);
        }

        /**
         * 结果取自 {@code header(key, DateUtils.formatHeader(value))}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> header(String key, Date value) {
            return header(key, DateUtils.formatHeader(value));
        }

        /**
         * 结果取自 {@code header(key, String.valueOf(value))}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> header(String key, Object value) {
            return header(key, String.valueOf(value));
        }

        /**
         * 内部调用 {@code header}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> headerIf(String key, Object value) {
            return value == null ? this : header(key, value);
        }

        /**
         * 添加首部。内部调用 {@code headers}。
         *
         * @param key 键
         * @param value 值
         */
        public Builder<T> addHeader(String key, String value) {
            headers().computeIfAbsent(key, k -> new ArrayList<>()).add(value);
            return this;
        }

        /**
         * 结果取自 {@code headerIf(HttpHeaderNames.CONTENT_TYPE.getName(), value)}。
         *
         * @param value 值
         */
        public Builder<T> contentType(String value) {
            return headerIf(HttpHeaderNames.CONTENT_TYPE.getName(), value);
        }

        /**
         * 相关处理委托给 {@code result.getStatus}。
         *
         * @param result 结果
         */
        public Builder<T> from(HttpResult<T> result) {
            status = result.getStatus();
            headers = result.getHeaders() == null ? null : new LinkedHashMap<>(result.getHeaders());
            body = result.getBody();
            return this;
        }

        /**
         * 返回路径中使用 {@code headers} 作为结果。
         */
        private Map<String, List<String>> headers() {
            Map<String, List<String>> headers = this.headers;
            if (headers == null) {
                this.headers = headers = new LinkedHashMap<>();
            }
            return headers;
        }

        /**
         * 设置消息体。返回当前对象以便连续配置。
         *
         * @param body 消息体
         */
        public Builder<T> body(T body) {
            this.body = body;
            return this;
        }

        /**
         * 相关处理委托给 {@code result.setStatus}。
         */
        public DefaultHttpResult<T> build() {
            DefaultHttpResult<T> result = new DefaultHttpResult<>();
            result.setStatus(status);
            result.setHeaders(headers);
            result.setBody(body);
            return result;
        }
    }
}
