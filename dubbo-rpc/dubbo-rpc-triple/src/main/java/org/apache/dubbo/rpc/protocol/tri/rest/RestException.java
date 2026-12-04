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
package org.apache.dubbo.rpc.protocol.tri.rest;

import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;

/**
 * Triple 协议调用中传递的异常类型。
 * 承接 {@link org.apache.dubbo.remoting.http12.exception.HttpStatusException} 的约定。
 */
public class RestException extends HttpStatusException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 消息。 */
    private final Messages message;

    private final String displayMessage;

    /**
     * 使用消息 创建 {@code RestException}。
     *
     * @param message 消息
     */
    public RestException(String message) {
        super(500, message);
        this.message = Messages.INTERNAL_ERROR;
        displayMessage = null;
    }

    /**
     * 使用异常原因 创建 {@code RestException}。
     *
     * @param cause 异常原因
     */
    public RestException(Throwable cause) {
        super(500, ExceptionUtils.unwrap(cause));
        message = Messages.INTERNAL_ERROR;
        displayMessage = null;
    }

    /**
     * 使用消息、异常原因 创建 {@code RestException}。
     *
     * @param message 消息
     * @param cause 异常原因
     */
    public RestException(String message, Throwable cause) {
        super(500, message, ExceptionUtils.unwrap(cause));
        this.message = Messages.INTERNAL_ERROR;
        displayMessage = null;
    }

    /**
     * 构造时保存消息。
     *
     * @param message 消息
     * @param arguments 实参数组
     */
    public RestException(Messages message, Object... arguments) {
        super(message.statusCode(), message.format(arguments));
        this.message = message;
        displayMessage = message.formatDisplay(arguments);
    }

    /**
     * 构造时保存消息。
     *
     * @param cause 异常原因
     * @param message 消息
     * @param arguments 实参数组
     */
    public RestException(Throwable cause, Messages message, Object... arguments) {
        super(message.statusCode(), message.format(arguments), ExceptionUtils.unwrap(cause));
        this.message = message;
        displayMessage = message.formatDisplay(arguments);
    }

    /**
     * 读取错误代码。结果取自 {@code message.name()}。
     *
     * @return 错误代码
     */
    public String getErrorCode() {
        return message.name();
    }

    /**
     * 返回路径中使用 {@code displayMessage == null ? getMessage() : displayMessage} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.exception.HttpStatusException#getDisplayMessage
     */
    @Override
    public String getDisplayMessage() {
        return displayMessage == null ? getMessage() : displayMessage;
    }

    /**
     * 转换为字符串。其中读取错误代码的步骤交给 {@link #getErrorCode}。
     *
     * @see org.apache.dubbo.remoting.http12.exception.HttpStatusException#toString
     */
    @Override
    public String toString() {
        return getClass().getName() + ": status=" + getStatusCode() + ", " + getErrorCode() + ", " + getMessage();
    }
}
