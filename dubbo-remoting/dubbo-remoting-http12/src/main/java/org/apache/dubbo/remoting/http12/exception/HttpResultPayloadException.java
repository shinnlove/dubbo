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
package org.apache.dubbo.remoting.http12.exception;

import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.HttpStatus;

/**
 * HTTP 消息与传输中传递的异常类型。
 * 承接 {@link org.apache.dubbo.remoting.http12.exception.HttpStatusException} 的约定。
 */
public class HttpResultPayloadException extends HttpStatusException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 结果。 */
    private final HttpResult<?> result;

    /**
     * 构造时保存结果。
     *
     * @param result 结果
     */
    public HttpResultPayloadException(HttpResult<?> result) {
        super(result.getStatus());
        this.result = result;
    }

    /**
     * 使用状态代码、消息体 创建 {@code HttpResultPayloadException}。
     *
     * @param statusCode 状态代码
     * @param body 消息体
     */
    public HttpResultPayloadException(int statusCode, Object body) {
        super(statusCode);
        result = HttpResult.of(statusCode, body);
    }

    /**
     * 沿用本类的构造流程，以 {@code HttpStatus.OK.getCode(), body} 作为委托参数。
     *
     * @param body 消息体
     */
    public HttpResultPayloadException(Object body) {
        this(HttpStatus.OK.getCode(), body);
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     */
    @Override
    public synchronized Throwable fillInStackTrace() {
        return this;
    }

    /**
     * 读取结果。
     *
     * @return 结果
     */
    @SuppressWarnings("unchecked")
    public <T> HttpResult<T> getResult() {
        return (HttpResult<T>) result;
    }

    /**
     * 读取消息体。相关处理委托给 {@code result.getBody}。
     *
     * @return 消息体
     */
    @SuppressWarnings("unchecked")
    public <T> T getBody() {
        return (T) result.getBody();
    }

    /**
     * 读取消息。结果取自 {@code String.valueOf(result)}。
     *
     * @return 消息
     */
    @Override
    public String getMessage() {
        return String.valueOf(result);
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.remoting.http12.exception.HttpStatusException#toString
     */
    @Override
    public String toString() {
        return "HttpResultPayloadException{result=" + result + '}';
    }
}
