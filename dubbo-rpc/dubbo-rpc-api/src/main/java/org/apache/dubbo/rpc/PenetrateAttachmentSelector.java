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

import org.apache.dubbo.common.extension.SPI;

import java.util.Map;

/**
 * RPC 调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI
public interface PenetrateAttachmentSelector {

    /**
     * 实现 {@code select} 时以本次调用描述、客户端调用附加项为输入，返回 {@code Map<String, Object>} 类型的结果。
     *
     * Select some attachments to pass to next hop.
     * These attachments can fetch from {@link RpcContext#getServerAttachment()} or user defined.
     *
     * @return attachment pass to next hop
     * @param invocation 本次调用描述
     * @param clientAttachment 客户端调用附加项
     * @param serverAttachment 服务端调用附加项
     */
    Map<String, Object> select(
            Invocation invocation, RpcContextAttachment clientAttachment, RpcContextAttachment serverAttachment);

    /**
     * 实现 {@code selectReverse} 时以本次调用描述、客户端响应上下文为输入，返回 {@code Map<String, Object>} 类型的结果。
     *
     * @param invocation 本次调用描述
     * @param clientResponseContext 客户端响应上下文
     * @param serverResponseContext 服务端响应上下文
     */
    Map<String, Object> selectReverse(
            Invocation invocation,
            RpcContextAttachment clientResponseContext,
            RpcContextAttachment serverResponseContext);
}
