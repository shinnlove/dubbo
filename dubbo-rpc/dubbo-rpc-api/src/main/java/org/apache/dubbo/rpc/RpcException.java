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
package org.apache.dubbo.rpc;

import javax.naming.LimitExceededException;

/**
 * RPC 调用中传递的异常类型。
 *
 * RPC Exception. (API, Prototype, ThreadSafe)
 *
 * @serial Don't change the class name and properties.
 * @see org.apache.dubbo.rpc.Invoker#invoke(Invocation)
 * @since 1.0
 */
public class RpcException extends RuntimeException {

    public static final int UNKNOWN_EXCEPTION = 0;
    public static final int NETWORK_EXCEPTION = 1;
    public static final int TIMEOUT_EXCEPTION = 2;
    public static final int BIZ_EXCEPTION = 3;
    public static final int FORBIDDEN_EXCEPTION = 4;
    public static final int SERIALIZATION_EXCEPTION = 5;
    public static final int NO_INVOKER_AVAILABLE_AFTER_FILTER = 6;
    public static final int LIMIT_EXCEEDED_EXCEPTION = 7;
    public static final int TIMEOUT_TERMINATE = 8;
    public static final int REGISTRY_EXCEPTION = 9;
    public static final int ROUTER_CACHE_NOT_BUILD = 10;
    public static final int METHOD_NOT_FOUND = 11;
    public static final int VALIDATION_EXCEPTION = 12;
    public static final int AUTHORIZATION_EXCEPTION = 13;

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 7815426752583648734L;

    /**
     * 代码。由 {@link #setCode} 更新，{@link #getCode} 读取。
     *
     * RpcException cannot be extended, use error code for exception type to keep compatibility
     */
    private int code;

    /**
     * 初始化 {@code RpcException}。
     */
    public RpcException() {
        super();
    }

    /**
     * 将 {@code message, cause} 传给父类构造器。
     *
     * @param message 消息
     * @param cause 异常原因
     */
    public RpcException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 将 {@code message} 传给父类构造器。
     *
     * @param message 消息
     */
    public RpcException(String message) {
        super(message);
    }

    /**
     * 将 {@code cause} 传给父类构造器。
     *
     * @param cause 异常原因
     */
    public RpcException(Throwable cause) {
        super(cause);
    }

    /**
     * 构造时保存代码。
     *
     * @param code 代码
     */
    public RpcException(int code) {
        super();
        this.code = code;
    }

    /**
     * 构造时保存代码。
     *
     * @param code 代码
     * @param message 消息
     * @param cause 异常原因
     */
    public RpcException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /**
     * 构造时保存代码。
     *
     * @param code 代码
     * @param message 消息
     */
    public RpcException(int code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 构造时保存代码。
     *
     * @param code 代码
     * @param cause 异常原因
     */
    public RpcException(int code, Throwable cause) {
        super(cause);
        this.code = code;
    }

    /**
     * 读取代码。
     *
     * @return 代码
     */
    public int getCode() {
        return code;
    }

    /**
     * 设置代码。
     *
     * @param code 代码
     */
    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == BIZ_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isBiz() {
        return code == BIZ_EXCEPTION;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == FORBIDDEN_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isForbidden() {
        return code == FORBIDDEN_EXCEPTION;
    }

    /**
     * 判断超时时间条件是否成立。判定条件为 {@code code == TIMEOUT_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isTimeout() {
        return code == TIMEOUT_EXCEPTION;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == NETWORK_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isNetwork() {
        return code == NETWORK_EXCEPTION;
    }

    /**
     * 判断序列化方式条件是否成立。判定条件为 {@code code == SERIALIZATION_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isSerialization() {
        return code == SERIALIZATION_EXCEPTION;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == AUTHORIZATION_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isAuthorization() {
        return code == AUTHORIZATION_EXCEPTION;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == NO_INVOKER_AVAILABLE_AFTER_FILTER}。
     *
     * @return 条件是否成立
     */
    public boolean isNoInvokerAvailableAfterFilter() {
        return code == NO_INVOKER_AVAILABLE_AFTER_FILTER;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code code == LIMIT_EXCEEDED_EXCEPTION || getCause() instanceof LimitExceededException}。
     *
     * @return 条件是否成立
     */
    public boolean isLimitExceed() {
        return code == LIMIT_EXCEEDED_EXCEPTION || getCause() instanceof LimitExceededException;
    }

    /**
     * 检查当前状态。判定条件为 {@code code == VALIDATION_EXCEPTION}。
     *
     * @return 条件是否成立
     */
    public boolean isValidation() {
        return code == VALIDATION_EXCEPTION;
    }
}
