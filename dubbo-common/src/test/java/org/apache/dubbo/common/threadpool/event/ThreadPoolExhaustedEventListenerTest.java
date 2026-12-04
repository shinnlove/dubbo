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
package org.apache.dubbo.common.threadpool.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code ThreadPoolExhaustedEventListener} 的测试。
 * 可从 {@code testOnEvent} 查看测试输入和断言。
 *
 * {@link ThreadPoolExhaustedEvent} Test
 */
class ThreadPoolExhaustedEventListenerTest {

    /** 由 {@link #init} 更新的状态。 */
    private MyListener listener;

    /**
     * 将 {@code new MyListener()} 保存到字段 {@code listener}。
     */
    @BeforeEach
    public void init() {
        this.listener = new MyListener();
    }

    /**
     * 核对 {@code listener.getThreadPoolExhaustedEvent()} 的结果，预期为 {@code exhaustedEvent}。
     */
    @Test
    void testOnEvent() {
        String msg =
                "Thread pool is EXHAUSTED! Thread Name: DubboServerHandler-127.0.0.1:12345, Pool Size: 1 (active: 0, core: 1, max: 1, largest: 1), Task: 6 (completed: 6), Executor status:(isShutdown:false, isTerminated:false, isTerminating:false), in dubbo://127.0.0.1:12345!, dubbo version: 2.7.3, current host: 127.0.0.1";
        ThreadPoolExhaustedEvent exhaustedEvent = new ThreadPoolExhaustedEvent(msg);
        listener.onEvent(exhaustedEvent);
        assertEquals(exhaustedEvent, listener.getThreadPoolExhaustedEvent());
    }

    /**
     * 测试使用的 {@code MyListener}，以 {@link org.apache.dubbo.common.threadpool.event.ThreadPoolExhaustedListener} 作为协作契约。
     */
    static class MyListener implements ThreadPoolExhaustedListener {

        /** 由 {@link #onEvent} 更新，{@link #getThreadPoolExhaustedEvent} 读取。 */
        private ThreadPoolExhaustedEvent threadPoolExhaustedEvent;

        /**
         * 将 {@code event} 保存到字段 {@code threadPoolExhaustedEvent}。
         *
         * @param event 事件
         */
        @Override
        public void onEvent(ThreadPoolExhaustedEvent event) {
            this.threadPoolExhaustedEvent = event;
        }

        /**
         * 返回字段 {@code threadPoolExhaustedEvent}。
         */
        public ThreadPoolExhaustedEvent getThreadPoolExhaustedEvent() {
            return threadPoolExhaustedEvent;
        }
    }
}
