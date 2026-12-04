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
package org.apache.dubbo.remoting.http12.command;

import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpChannelHolder;

import java.util.concurrent.CompletableFuture;

/**
 * HTTP 消息与传输中的 {@code HttpChannelQueueCommand}。
 * 承接 {@code CompletableFuture} 的约定。
 */
public abstract class HttpChannelQueueCommand extends CompletableFuture<Void>
        implements QueueCommand, HttpChannelHolder {

    /** HTTP通道持有者。由 {@link #setHttpChannel} 更新的状态。 */
    private HttpChannelHolder httpChannelHolder;

    /**
     * 设置HTTP通道持有者。
     *
     * @param httpChannelHolder HTTP通道持有者
     */
    public void setHttpChannel(HttpChannelHolder httpChannelHolder) {
        this.httpChannelHolder = httpChannelHolder;
    }

    /**
     * 读取HTTP通道。结果取自 {@code httpChannelHolder.getHttpChannel()}。
     *
     * @return HTTP通道
     */
    public HttpChannel getHttpChannel() {
        return httpChannelHolder.getHttpChannel();
    }
}
