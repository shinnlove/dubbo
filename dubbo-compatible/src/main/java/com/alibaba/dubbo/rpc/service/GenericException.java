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
package com.alibaba.dubbo.rpc.service;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.service.GenericException}。
 */
@Deprecated
public class GenericException extends org.apache.dubbo.rpc.service.GenericException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -1182299763306599962L;

    public GenericException() {}

    /**
     * 将 {@code exceptionMessage} 传给父类构造器。
     *
     * @param exceptionMessage 异常消息
     */
    public GenericException(String exceptionMessage) {
        super(exceptionMessage);
    }

    /**
     * 将 {@code exceptionClass, exceptionMessage} 传给父类构造器。
     *
     * @param exceptionClass 异常类
     * @param exceptionMessage 异常消息
     */
    public GenericException(String exceptionClass, String exceptionMessage) {
        super(exceptionClass, exceptionMessage);
    }

    /**
     * 将 {@code cause} 传给父类构造器。
     *
     * @param cause 异常原因
     */
    public GenericException(Throwable cause) {
        super(cause);
    }

    /**
     * 将 {@code message, cause, exceptionClass, exceptionMessage} 传给父类构造器。
     *
     * @param message 消息
     * @param cause 异常原因
     * @param exceptionClass 异常类
     * @param exceptionMessage 异常消息
     */
    public GenericException(String message, Throwable cause, String exceptionClass, String exceptionMessage) {
        super(message, cause, exceptionClass, exceptionMessage);
    }
}
