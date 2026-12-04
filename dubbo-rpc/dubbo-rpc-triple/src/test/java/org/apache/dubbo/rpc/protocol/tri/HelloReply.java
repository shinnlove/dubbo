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
package org.apache.dubbo.rpc.protocol.tri;

import com.google.protobuf.Message;

/**
 * 测试使用的 {@code HelloReply}，以 {@code com.google.protobuf.GeneratedMessageV3} 作为协作契约。
 */
public final class HelloReply extends com.google.protobuf.GeneratedMessageV3 {

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    protected FieldAccessorTable internalGetFieldAccessorTable() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param builderParent 构建器父级
     */
    @Override
    protected Message.Builder newBuilderForType(BuilderParent builderParent) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Message.Builder newBuilderForType() {
        return null;
    }

    /**
     * 转换为构建器。该实现固定返回 {@code null}。
     */
    @Override
    public Message.Builder toBuilder() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     */
    @Override
    public Message getDefaultInstanceForType() {
        return null;
    }
}
