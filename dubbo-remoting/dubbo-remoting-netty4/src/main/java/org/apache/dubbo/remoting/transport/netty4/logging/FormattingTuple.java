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
package org.apache.dubbo.remoting.transport.netty4.logging;

import org.apache.dubbo.common.utils.ArrayUtils;

/**
 * 保存Netty 4 传输所需的消息、异常对象、{@code argArray}。
 *
 * Holds the results of formatting done by {@link MessageFormatter}.
 */
class FormattingTuple {

    static final FormattingTuple NULL = new FormattingTuple(null);

    /** 消息。保存 {@link #getMessage} 返回的值。 */
    private final String message;

    /** 异常对象。保存 {@link #getThrowable} 返回的值。 */
    private final Throwable throwable;

    /** 保存 {@link #getArgArray} 返回的值。 */
    private final Object[] argArray;

    /**
     * 沿用本类的构造流程，以 {@code message, null, null} 作为委托参数。
     *
     * @param message 消息
     */
    FormattingTuple(String message) {
        this(message, null, null);
    }

    /**
     * 构造时保存消息、异常对象。
     *
     * @param message 消息
     * @param throwable 异常对象
     */
    FormattingTuple(String message, Object[] argArray, Throwable throwable) {
        this.message = message;
        this.throwable = throwable;
        if (throwable == null) {
            this.argArray = argArray;
        } else {
            this.argArray = trimmedCopy(argArray);
        }
    }

    /**
     * {@code ArrayUtils.isEmpty(argArray)} 成立时抛出 {@code IllegalStateException}。
     */
    static Object[] trimmedCopy(Object[] argArray) {
        if (ArrayUtils.isEmpty(argArray)) {
            throw new IllegalStateException("non-sensical empty or null argument array");
        }
        final int trimmedLen = argArray.length - 1;
        Object[] trimmed = new Object[trimmedLen];
        System.arraycopy(argArray, 0, trimmed, 0, trimmedLen);
        return trimmed;
    }

    /**
     * 读取消息。
     *
     * @return 消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 返回字段 {@code argArray}。
     */
    public Object[] getArgArray() {
        return argArray;
    }

    /**
     * 读取异常对象。
     *
     * @return 异常对象
     */
    public Throwable getThrowable() {
        return throwable;
    }
}
