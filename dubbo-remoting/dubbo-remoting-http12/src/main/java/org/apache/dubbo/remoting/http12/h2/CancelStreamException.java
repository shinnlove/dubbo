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
package org.apache.dubbo.remoting.http12.h2;

import org.apache.dubbo.remoting.http12.ErrorCodeHolder;

/**
 * HTTP 消息与传输中传递的异常类型。
 * 承接 {@link org.apache.dubbo.remoting.http12.ErrorCodeHolder} 的约定。
 */
public class CancelStreamException extends RuntimeException implements ErrorCodeHolder {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1L;

    /** 保存 {@link #isCancelByRemote} 返回的值。 */
    private final boolean cancelByRemote;

    /** 错误代码。保存 {@link #getErrorCode} 返回的值。 */
    private final long errorCode;

    /**
     * 构造时保存{@code cancelByRemote}、错误代码。
     *
     * @param errorCode 错误代码
     */
    private CancelStreamException(boolean cancelByRemote, long errorCode) {
        this.cancelByRemote = cancelByRemote;
        this.errorCode = errorCode;
    }

    /**
     * 返回字段 {@code cancelByRemote}。
     *
     * @return 条件是否成立
     */
    public boolean isCancelByRemote() {
        return cancelByRemote;
    }

    /**
     * 新建并返回 {@code CancelStreamException}。
     *
     * @param errorCode 错误代码
     */
    public static CancelStreamException fromRemote(long errorCode) {
        return new CancelStreamException(true, errorCode);
    }

    /**
     * 新建并返回 {@code CancelStreamException}。
     *
     * @param errorCode 错误代码
     */
    public static CancelStreamException fromLocal(long errorCode) {
        return new CancelStreamException(false, errorCode);
    }

    /**
     * 读取错误代码。
     *
     * @see org.apache.dubbo.remoting.http12.ErrorCodeHolder#getErrorCode
     */
    @Override
    public long getErrorCode() {
        return errorCode;
    }
}
