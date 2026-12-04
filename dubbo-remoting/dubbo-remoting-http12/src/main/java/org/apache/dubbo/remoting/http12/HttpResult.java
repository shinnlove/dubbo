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

import org.apache.dubbo.remoting.http12.exception.HttpResultPayloadException;
import org.apache.dubbo.remoting.http12.message.DefaultHttpResult.Builder;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code builder} 参与处理。
 */
public interface HttpResult<T> extends Serializable {

    /**
     * 读取状态。
     *
     * @return 状态
     */
    int getStatus();

    /**
     * 读取首部集合。
     *
     * @return 首部集合
     */
    Map<String, List<String>> getHeaders();

    /**
     * 读取消息体。
     *
     * @return 消息体
     */
    T getBody();

    /**
     * 新建并返回 {@code HttpResultPayloadException}。
     */
    default HttpResultPayloadException toPayload() {
        return new HttpResultPayloadException(this);
    }

    /**
     * 新建并返回 {@code Builder}。
     */
    static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().body(body).build()} 作为结果。
     *
     * @param body 消息体
     */
    static <T> HttpResult<T> of(T body) {
        return new Builder<T>().body(body).build();
    }

    /**
     * 内部调用 {@link #moved}。
     *
     * @param status 状态
     * @param body 消息体
     */
    static <T> HttpResult<T> of(int status, T body) {
        if (body instanceof String) {
            if (status == HttpStatus.MOVED_PERMANENTLY.getCode()) {
                return moved((String) body);
            } else if (status == HttpStatus.FOUND.getCode()) {
                return found((String) body);
            }
        }
        return new Builder<T>().status(status).body(body).build();
    }

    /**
     * 结果取自 {@code of(status.getCode(), body)}。
     *
     * @param status 状态
     * @param body 消息体
     */
    static <T> HttpResult<T> of(HttpStatus status, T body) {
        return of(status.getCode(), body);
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().status(status).build()} 作为结果。
     *
     * @param status 状态
     */
    static <T> HttpResult<T> status(int status) {
        return new Builder<T>().status(status).build();
    }

    /**
     * 结果取自 {@code status(status.getCode())}。
     *
     * @param status 状态
     */
    static <T> HttpResult<T> status(HttpStatus status) {
        return status(status.getCode());
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().status(HttpStatus.OK).build()} 作为结果。
     */
    static <T> HttpResult<T> ok() {
        return new Builder<T>().status(HttpStatus.OK).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().moved(url).build()} 作为结果。
     *
     * @param url 本次操作使用的 URL
     */
    static <T> HttpResult<T> moved(String url) {
        return new Builder<T>().moved(url).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().found(url).build()} 作为结果。
     *
     * @param url 本次操作使用的 URL
     */
    static <T> HttpResult<T> found(String url) {
        return new Builder<T>().found(url).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().status(HttpStatus.BAD_REQUEST).build()} 作为结果。
     */
    static <T> HttpResult<T> badRequest() {
        return new Builder<T>().status(HttpStatus.BAD_REQUEST).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<T>().status(HttpStatus.NOT_FOUND).build()} 作为结果。
     */
    static <T> HttpResult<T> notFound() {
        return new Builder<T>().status(HttpStatus.NOT_FOUND).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<String>().status(HttpStatus.INTERNAL_SERVER_ERROR).build()} 作为结果。
     */
    static HttpResult<String> error() {
        return new Builder<String>().status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    /**
     * 结果取自 {@code error(HttpStatus.INTERNAL_SERVER_ERROR, message)}。
     *
     * @param message 消息
     */
    static HttpResult<String> error(String message) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    /**
     * 返回路径中使用 {@code new Builder<String>().status(status).body(message).build()} 作为结果。
     *
     * @param status 状态
     * @param message 消息
     */
    static HttpResult<String> error(int status, String message) {
        return new Builder<String>().status(status).body(message).build();
    }

    /**
     * 返回路径中使用 {@code new Builder<String>().status(status).body(message).build()} 作为结果。
     *
     * @param status 状态
     * @param message 消息
     */
    static HttpResult<String> error(HttpStatus status, String message) {
        return new Builder<String>().status(status).body(message).build();
    }
}
