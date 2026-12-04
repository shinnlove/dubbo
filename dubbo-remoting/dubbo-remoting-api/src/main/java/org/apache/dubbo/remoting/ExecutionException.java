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
package org.apache.dubbo.remoting;

import java.net.InetSocketAddress;

/**
 * 远程通信中传递的异常类型。承接 {@link org.apache.dubbo.remoting.RemotingException} 的约定。
 *
 * ReceiveException
 *
 * @export
 */
public class ExecutionException extends RemotingException {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -2531085236111056860L;

    /** 请求。保存 {@link #getRequest} 返回的值。 */
    private final Object request;

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param channel 通道
     * @param message 消息
     * @param cause 异常原因
     */
    public ExecutionException(Object request, Channel channel, String message, Throwable cause) {
        super(channel, message, cause);
        this.request = request;
    }

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param channel 通道
     * @param msg 消息
     */
    public ExecutionException(Object request, Channel channel, String msg) {
        super(channel, msg);
        this.request = request;
    }

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param channel 通道
     * @param cause 异常原因
     */
    public ExecutionException(Object request, Channel channel, Throwable cause) {
        super(channel, cause);
        this.request = request;
    }

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     * @param cause 异常原因
     */
    public ExecutionException(
            Object request,
            InetSocketAddress localAddress,
            InetSocketAddress remoteAddress,
            String message,
            Throwable cause) {
        super(localAddress, remoteAddress, message, cause);
        this.request = request;
    }

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param message 消息
     */
    public ExecutionException(
            Object request, InetSocketAddress localAddress, InetSocketAddress remoteAddress, String message) {
        super(localAddress, remoteAddress, message);
        this.request = request;
    }

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     * @param localAddress 本地地址
     * @param remoteAddress 对端地址
     * @param cause 异常原因
     */
    public ExecutionException(
            Object request, InetSocketAddress localAddress, InetSocketAddress remoteAddress, Throwable cause) {
        super(localAddress, remoteAddress, cause);
        this.request = request;
    }

    /**
     * 读取请求。
     *
     * @return 请求
     */
    public Object getRequest() {
        return request;
    }
}
