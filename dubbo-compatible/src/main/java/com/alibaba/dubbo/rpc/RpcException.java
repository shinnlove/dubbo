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
package com.alibaba.dubbo.rpc;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.RpcException}。
 */
@Deprecated
public class RpcException extends org.apache.dubbo.rpc.RpcException {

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
     * 将 {@code code} 传给父类构造器。
     *
     * @param code 代码
     */
    public RpcException(int code) {
        super(code);
    }

    /**
     * 将 {@code code, message, cause} 传给父类构造器。
     *
     * @param code 代码
     * @param message 消息
     * @param cause 异常原因
     */
    public RpcException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    /**
     * 将 {@code code, message} 传给父类构造器。
     *
     * @param code 代码
     * @param message 消息
     */
    public RpcException(int code, String message) {
        super(code, message);
    }

    /**
     * 将 {@code code, cause} 传给父类构造器。
     *
     * @param code 代码
     * @param cause 异常原因
     */
    public RpcException(int code, Throwable cause) {
        super(code, cause);
    }

    /**
     * 检查当前状态。判定条件为 {@code isForbidden()}。
     *
     * @return 条件是否成立
     */
    public boolean isForbidded() {
        return isForbidden();
    }
}
