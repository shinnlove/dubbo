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
package org.apache.dubbo.remoting.websocket;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;

/**
 * 远程通信中的 {@code FinalFragmentByteBufInputStream}。
 * 承接 {@code ByteBufInputStream} 的约定。
 */
public class FinalFragmentByteBufInputStream extends ByteBufInputStream implements FinalFragment {

    /** 保存 {@link #isFinalFragment} 返回的值。 */
    private final boolean finalFragment;

    /**
     * 沿用本类的构造流程，以 {@code buffer, buffer.readableBytes()} 作为委托参数。
     *
     * @param buffer 缓冲区
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer) {
        this(buffer, buffer.readableBytes());
    }

    /**
     * 沿用本类的构造流程，以 {@code buffer, length, false} 作为委托参数。
     *
     * @param buffer 缓冲区
     * @param length 长度
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer, int length) {
        this(buffer, length, false);
    }

    /**
     * 沿用本类的构造流程，以 {@code buffer, buffer.readableBytes(), releaseOnClose} 作为委托参数。
     *
     * @param buffer 缓冲区
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer, boolean releaseOnClose) {
        this(buffer, buffer.readableBytes(), releaseOnClose);
    }

    /**
     * 沿用本类的构造流程，以 {@code buffer, buffer.readableBytes(), releaseOnClose, finalFragment} 作为委托参数。
     *
     * @param buffer 缓冲区
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer, boolean releaseOnClose, boolean finalFragment) {
        this(buffer, buffer.readableBytes(), releaseOnClose, finalFragment);
    }

    /**
     * 沿用本类的构造流程，以 {@code buffer, length, releaseOnClose, false} 作为委托参数。
     *
     * @param buffer 缓冲区
     * @param length 长度
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer, int length, boolean releaseOnClose) {
        this(buffer, length, releaseOnClose, false);
    }

    /**
     * 构造时保存{@code finalFragment}。
     *
     * @param buffer 缓冲区
     * @param length 长度
     */
    public FinalFragmentByteBufInputStream(ByteBuf buffer, int length, boolean releaseOnClose, boolean finalFragment) {
        super(buffer, length, releaseOnClose);
        this.finalFragment = finalFragment;
    }

    /**
     * 返回字段 {@code finalFragment}。
     *
     * @see org.apache.dubbo.remoting.websocket.FinalFragment#isFinalFragment
     */
    @Override
    public boolean isFinalFragment() {
        return finalFragment;
    }
}
