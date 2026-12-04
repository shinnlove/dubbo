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
package org.apache.dubbo.rpc.protocol.tri.stream;

import org.apache.dubbo.rpc.TriRpcStatus;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/**
 * 测试使用的 {@code MockClientStreamListener}，以 {@link org.apache.dubbo.rpc.protocol.tri.stream.ClientStream.Listener} 作为协作契约。
 */
public class MockClientStreamListener implements ClientStream.Listener {

    /** 由 {@link #onComplete} 更新的状态。 */
    public TriRpcStatus status;

    /** 测试使用的消息。 */
    public byte[] message;

    /** 由 {@link #onStart} 更新的状态。 */
    public boolean started;

    /**
     * 将 {@code true} 保存到字段 {@code started}。
     */
    @Override
    public void onStart() {
        started = true;
    }

    /**
     * 设置状态。
     *
     * @param status 状态
     * @param attachments 调用附加信息
     */
    @Override
    public void onComplete(TriRpcStatus status, Map<String, Object> attachments) {
        this.status = status;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void onClose() {}

    /**
     * 处理消息。相关处理委托给 {@code buffer.write}。
     *
     * @param message 消息
     * @param messageLength 消息长度
     */
    @Override
    public void onMessage(InputStream message, int messageLength, boolean isNeedReturnException) {
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] tmp = new byte[4096];
            int len;
            while ((len = message.read(tmp)) != -1) {
                buffer.write(tmp, 0, len);
            }
            this.message = buffer.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param status 状态
     */
    @Override
    public void onCancelByRemote(TriRpcStatus status) {}
}
