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
package org.apache.dubbo.rpc.protocol.dubbo;

import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.rpc.Invocation;

import java.io.InputStream;

import static org.apache.dubbo.common.extension.ExtensionScope.FRAMEWORK;

/**
 * 经典 Dubbo 协议调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Extension of Byte Accessor, holding attributes as RpcInvocation objects
 * so that the decoded service can be used more flexibly
 * @since 3.2.0
 */
@SPI(scope = FRAMEWORK)
public interface ByteAccessor {

    /**
     * 读取本次RPC调用描述。
     *
     *  Get an enhanced DecodeableRpcInvocation subclass to allow custom decode.
     *  The parameters are the same as {@link DecodeableRpcInvocation}
     *
     * @param channel 通道
     * @param req 请求
     * @return 本次RPC调用描述
     */
    DecodeableRpcInvocation getRpcInvocation(Channel channel, Request req, InputStream is, byte proto);

    /**
     * 实现 {@code getRpcResult} 时以通道、响应为输入，返回 {@code DecodeableRpcResult} 类型的结果。
     *
     *  Get an enhanced DecodeableRpcResult subclass to allow custom decode.
     *  The parameters are the same as {@link DecodeableRpcResult}
     *
     * @param channel 通道
     * @param res 响应
     * @param invocation 本次调用描述
     */
    DecodeableRpcResult getRpcResult(Channel channel, Response res, InputStream is, Invocation invocation, byte proto);
}
