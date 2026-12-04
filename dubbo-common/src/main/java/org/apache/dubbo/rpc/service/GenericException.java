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
package org.apache.dubbo.rpc.service;

import org.apache.dubbo.common.utils.StringUtils;

/**
 * RPC 调用中传递的异常类型。
 *
 * GenericException
 *
 * @export
 */
public class GenericException extends RuntimeException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1182299763306599962L;

    /** 异常类。由 {@link #setExceptionClass} 更新，{@link #getExceptionClass} 读取。 */
    private String exceptionClass;

    /** 异常消息。由 {@link #setExceptionMessage} 更新，{@link #getExceptionMessage} 读取。 */
    private String exceptionMessage;

    public GenericException() {}

    /**
     * 构造时保存异常消息。
     *
     * @param exceptionMessage 异常消息
     */
    public GenericException(String exceptionMessage) {
        super(exceptionMessage);
        this.exceptionMessage = exceptionMessage;
    }

    /**
     * 构造时保存异常类、异常消息。
     *
     * @param exceptionClass 异常类
     * @param exceptionMessage 异常消息
     */
    public GenericException(String exceptionClass, String exceptionMessage) {
        super(exceptionMessage);
        this.exceptionClass = exceptionClass;
        this.exceptionMessage = exceptionMessage;
    }

    /**
     * 使用异常原因 创建 {@code GenericException}。
     *
     * @param cause 异常原因
     */
    public GenericException(Throwable cause) {
        super(StringUtils.toString(cause));
        this.exceptionClass = cause.getClass().getName();
        this.exceptionMessage = cause.getMessage();
    }

    /**
     * 构造时保存异常类、异常消息。
     *
     * @param message 消息
     * @param cause 异常原因
     * @param exceptionClass 异常类
     * @param exceptionMessage 异常消息
     */
    public GenericException(String message, Throwable cause, String exceptionClass, String exceptionMessage) {
        super(message, cause);
        this.exceptionClass = exceptionClass;
        this.exceptionMessage = exceptionMessage;
    }

    /**
     * 读取异常类。
     *
     * @return 异常类
     */
    public String getExceptionClass() {
        return exceptionClass;
    }

    /**
     * 设置异常类。
     *
     * @param exceptionClass 异常类
     */
    public void setExceptionClass(String exceptionClass) {
        this.exceptionClass = exceptionClass;
    }

    /**
     * 读取异常消息。
     *
     * @return 异常消息
     */
    public String getExceptionMessage() {
        return exceptionMessage;
    }

    /**
     * 设置异常消息。
     *
     * @param exceptionMessage 异常消息
     */
    public void setExceptionMessage(String exceptionMessage) {
        this.exceptionMessage = exceptionMessage;
    }
}
