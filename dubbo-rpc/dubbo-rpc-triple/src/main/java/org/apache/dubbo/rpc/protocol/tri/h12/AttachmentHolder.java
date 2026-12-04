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
package org.apache.dubbo.rpc.protocol.tri.h12;

import java.util.Map;

/**
 * Triple 协议调用的接口。调用方可通过 {@code setResponseAttachments} 使用这一契约。
 */
public interface AttachmentHolder {

    /**
     * 设置响应调用附加信息。
     *
     * @param attachments 调用附加信息
     */
    void setResponseAttachments(Map<String, Object> attachments);

    /**
     * 读取响应调用附加信息。
     *
     * @return 响应调用附加信息
     */
    Map<String, Object> getResponseAttachments();
}
