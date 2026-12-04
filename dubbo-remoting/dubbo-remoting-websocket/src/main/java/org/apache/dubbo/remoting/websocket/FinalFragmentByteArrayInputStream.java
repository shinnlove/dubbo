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

import java.io.ByteArrayInputStream;

/**
 * 远程通信中的 {@code FinalFragmentByteArrayInputStream}。
 * 承接 {@code ByteArrayInputStream} 的约定。
 */
public class FinalFragmentByteArrayInputStream extends ByteArrayInputStream implements FinalFragment {

    /** 保存 {@link #isFinalFragment} 返回的值。 */
    private final boolean finalFragment;

    /**
     * 沿用本类的构造流程，以 {@code buf, 0, buf.length} 作为委托参数。
     *
     * @param buf 缓冲区
     */
    public FinalFragmentByteArrayInputStream(byte[] buf) {
        this(buf, 0, buf.length);
    }

    /**
     * 沿用本类的构造流程，以 {@code buf, 0, buf.length, finalFragment} 作为委托参数。
     *
     * @param buf 缓冲区
     */
    public FinalFragmentByteArrayInputStream(byte[] buf, boolean finalFragment) {
        this(buf, 0, buf.length, finalFragment);
    }

    /**
     * 沿用本类的构造流程，以 {@code buf, offset, length, false} 作为委托参数。
     *
     * @param buf 缓冲区
     * @param offset 偏移量
     * @param length 长度
     */
    public FinalFragmentByteArrayInputStream(byte[] buf, int offset, int length) {
        this(buf, offset, length, false);
    }

    /**
     * 构造时保存{@code finalFragment}。
     *
     * @param buf 缓冲区
     * @param offset 偏移量
     * @param length 长度
     */
    public FinalFragmentByteArrayInputStream(byte[] buf, int offset, int length, boolean finalFragment) {
        super(buf, offset, length);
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
