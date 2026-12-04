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

/**
 * 保存Triple 协议调用所需的请求、{@code replayable}、关闭标志。
 *
 * A bounded immutable unary request shared by attempts; response commitment belongs to each attempt.
 */
public final class UnaryRetryState implements AutoCloseable {
    /** 字符串常量，取值为 {@code "dubbo.triple.unary-retry-attempt"}。 */
    public static final String ATTRIBUTE = "dubbo.triple.unary-retry-attempt";

    private static final int MAX_REQUEST_BYTES = 1024 * 1024;

    /** 请求。由 {@link #close} 更新，{@link #getRequest} 读取。 */
    private byte[] request;

    private boolean replayable = true;

    /** 关闭标志。由 {@link #close} 更新的状态。 */
    private boolean closed;

    /**
     * 读取请求。
     *
     * @return 请求
     */
    public synchronized byte[] getRequest() {
        return request;
    }

    /**
     * {@code closed} 成立时直接结束处理。
     *
     * @param bytes 字节数据
     */
    public synchronized void remember(byte[] bytes) {
        if (closed) {
            return;
        }
        if (bytes.length > MAX_REQUEST_BYTES) {
            replayable = false;
        } else {
            request = bytes;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code replayable && !closed}。
     *
     * @return 条件是否成立
     */
    public synchronized boolean isReplayable() {
        return replayable && !closed;
    }

    @Override
    public synchronized void close() {
        closed = true;
        request = null;
    }

    /**
     * 保存Triple 协议调用所需的状态、{@code committed}、{@code pushback}。
     */
    public static final class Attempt {
        /** 状态。保存 {@link #getState} 返回的值。 */
        private final UnaryRetryState state;

        /** 由 {@link #commit} 更新，{@link #isCommitted} 读取。 */
        private volatile boolean committed;

        /** 由 {@link #setPushback} 更新，{@link #getPushback} 读取。 */
        private volatile String pushback;

        /**
         * 构造时保存状态。
         *
         * @param state 状态
         */
        public Attempt(UnaryRetryState state) {
            this.state = state;
        }

        /**
         * 读取状态。
         *
         * @return 状态
         */
        public UnaryRetryState getState() {
            return state;
        }

        /**
         * 将 {@code true} 保存到字段 {@code committed}。
         */
        public void commit() {
            committed = true;
        }

        /**
         * 返回字段 {@code committed}。
         *
         * @return 条件是否成立
         */
        public boolean isCommitted() {
            return committed;
        }

        /**
         * 返回字段 {@code pushback}。
         */
        public String getPushback() {
            return pushback;
        }

        /**
         * 将 {@code value == null ? null : value.toString()} 保存到字段 {@code pushback}。
         *
         * @param value 值
         */
        public void setPushback(Object value) {
            pushback = value == null ? null : value.toString();
        }
    }
}
