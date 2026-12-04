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
package org.apache.dubbo.remoting.http12.h1;

import org.apache.dubbo.remoting.http12.HttpInputMessage;

import java.io.InputStream;

/**
 * HTTP 消息与传输中的 {@code Http1InputMessage}。
 * 承接 {@link org.apache.dubbo.remoting.http12.HttpInputMessage} 的约定。
 */
public final class Http1InputMessage implements HttpInputMessage {

    /** 消息体。保存 {@link #getBody} 返回的值。 */
    private final InputStream body;

    /**
     * 构造时保存消息体。
     *
     * @param body 消息体
     */
    public Http1InputMessage(InputStream body) {
        this.body = body;
    }

    /**
     * 读取消息体。
     *
     * @see org.apache.dubbo.remoting.http12.HttpInputMessage#getBody
     */
    @Override
    public InputStream getBody() {
        return body;
    }
}
