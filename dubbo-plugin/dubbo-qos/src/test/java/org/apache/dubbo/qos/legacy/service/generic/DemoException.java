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
package org.apache.dubbo.qos.legacy.service.generic;

/**
 * 测试使用的 {@code DemoException}，以 {@code Exception} 作为协作契约。
 */
public class DemoException extends Exception {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -8213943026163641747L;

    /**
     * 初始化 {@code DemoException}。
     */
    public DemoException() {
        super();
    }

    /**
     * 将 {@code message, cause} 传给父类构造器。
     *
     * @param message 消息
     * @param cause 异常原因
     */
    public DemoException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 将 {@code message} 传给父类构造器。
     *
     * @param message 消息
     */
    public DemoException(String message) {
        super(message);
    }

    /**
     * 将 {@code cause} 传给父类构造器。
     *
     * @param cause 异常原因
     */
    public DemoException(Throwable cause) {
        super(cause);
    }
}
