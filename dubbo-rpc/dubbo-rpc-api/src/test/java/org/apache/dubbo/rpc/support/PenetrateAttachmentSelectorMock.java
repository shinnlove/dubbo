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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.PenetrateAttachmentSelector;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcContextAttachment;

import java.util.Map;

/**
 * 测试使用的 {@code PenetrateAttachmentSelectorMock}，以 {@link org.apache.dubbo.rpc.PenetrateAttachmentSelector} 作为协作契约。
 */
public class PenetrateAttachmentSelectorMock implements PenetrateAttachmentSelector {

    /**
     * 通过 {@code objectAttachments} 记录键值映射。
     *
     * @param invocation 本次调用描述
     * @param clientAttachment 客户端调用附加项
     * @param serverAttachment 服务端调用附加项
     */
    @Override
    public Map<String, Object> select(
            Invocation invocation, RpcContextAttachment clientAttachment, RpcContextAttachment serverAttachment) {
        Map<String, Object> objectAttachments = RpcContext.getServerAttachment().getObjectAttachments();
        objectAttachments.put("testKey", "testVal");
        return objectAttachments;
    }

    /**
     * 通过 {@code objectAttachments} 记录键值映射。
     *
     * @param invocation 本次调用描述
     * @param clientResponseContext 客户端响应上下文
     * @param serverResponseContext 服务端响应上下文
     */
    @Override
    public Map<String, Object> selectReverse(
            Invocation invocation,
            RpcContextAttachment clientResponseContext,
            RpcContextAttachment serverResponseContext) {
        Map<String, Object> objectAttachments =
                RpcContext.getServerResponseContext().getObjectAttachments();
        objectAttachments.put("reverseKey", "reverseVal");
        return objectAttachments;
    }
}
