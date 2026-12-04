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

/**
 * HTTP 消息与传输中传递的异常类型。
 * 承接 {@link org.apache.dubbo.remoting.http12.exception.HttpStatusException} 的约定。
 */
public class DecodeException extends HttpStatusException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /**
     * 将 {@code 500} 传给父类构造器。
     */
    public DecodeException() {
        super(500);
    }

    /**
     * 将 {@code 500, message} 传给父类构造器。
     *
     * @param message 消息
     */
    public DecodeException(String message) {
        super(500, message);
    }

    /**
     * 将 {@code 500, cause} 传给父类构造器。
     *
     * @param cause 异常原因
     */
    public DecodeException(Throwable cause) {
        super(500, cause);
    }

    /**
     * 将 {@code 500, message, cause} 传给父类构造器。
     *
     * @param message 消息
     * @param cause 异常原因
     */
    public DecodeException(String message, Throwable cause) {
        super(500, message, cause);
    }
}
