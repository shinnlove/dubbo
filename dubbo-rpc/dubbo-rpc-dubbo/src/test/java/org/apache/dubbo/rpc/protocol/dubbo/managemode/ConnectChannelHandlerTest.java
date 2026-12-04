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
package org.apache.dubbo.rpc.protocol.dubbo.managemode;

import org.apache.dubbo.remoting.ExecutionException;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;
import org.apache.dubbo.remoting.transport.dispatcher.connection.ConnectionOrderedChannelHandler;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * {@code ConnectChannelHandler} 的测试。可从 {@code testConnectBlocked} 查看测试输入和断言。
 */
class ConnectChannelHandlerTest extends WrappedChannelHandlerTest {

    /**
     * 执行用例前调用 {@code url.setScopeModel}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        url = url.setScopeModel(ApplicationModel.defaultModel());
        handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(true), url);
    }

    /**
     * 核对 {@code executor.getCompletedTaskCount()} 的结果，预期为 {@code taskCount}。
     */
    @Test
    void testConnectBlocked() throws RemotingException {
        handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(false), url);
        ThreadPoolExecutor executor = (ThreadPoolExecutor) getField(handler, "connectionExecutor", 1);
        Assertions.assertEquals(1, executor.getMaximumPoolSize());

        int runs = 20;
        int taskCount = runs * 2;
        for (int i = 0; i < runs; i++) {
            handler.connected(new MockedChannel());
            handler.disconnected(new MockedChannel());
            Assertions.assertTrue(executor.getActiveCount() <= 1, executor.getActiveCount() + " must <=1");
        }
        // queue.size
        Assertions.assertEquals(taskCount - 1, executor.getQueue().size());

        for (int i = 0; i < taskCount; i++) {
            if (executor.getCompletedTaskCount() < taskCount) {
                sleep(100);
            }
        }
        Assertions.assertEquals(taskCount, executor.getCompletedTaskCount());
    }

    /**
     * 本用例执行 {@code handler.connected}。
     */
    @Test // biz error should not throw and affect biz thread.
    public void testConnectBizError() throws RemotingException {
        handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(true), url);
        handler.connected(new MockedChannel());
    }

    /**
     * 本用例执行 {@code handler.disconnected}。
     */
    @Test // biz error should not throw and affect biz thread.
    public void testDisconnectBizError() throws RemotingException {
        handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(true), url);
        handler.disconnected(new MockedChannel());
    }

    /**
     * 验证该场景会抛出 {@code ExecutionException.class} 对应的异常。
     */
    @Test
    void testConnectExecuteError() throws RemotingException {
        Assertions.assertThrows(ExecutionException.class, () -> {
            handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(false), url);
            ThreadPoolExecutor executor = (ThreadPoolExecutor) getField(handler, "connectionExecutor", 1);
            executor.shutdown();
            handler.connected(new MockedChannel());
        });
    }

    /**
     * 验证该场景会抛出 {@code ExecutionException.class} 对应的异常。
     */
    @Test
    void testDisconnectExecuteError() throws RemotingException {
        Assertions.assertThrows(ExecutionException.class, () -> {
            handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(false), url);
            ThreadPoolExecutor executor = (ThreadPoolExecutor) getField(handler, "connectionExecutor", 1);
            executor.shutdown();
            handler.disconnected(new MockedChannel());
        });
    }

    // throw  ChannelEventRunnable.runtimeExeception(int logger) not in execute exception
    /**
     * 本用例执行 {@code handler.received}。
     */
    @Test // (expected = RemotingException.class)
    public void testMessageReceivedBizError() throws RemotingException {
        handler.received(new MockedChannel(), "");
    }

    // throw  ChannelEventRunnable.runtimeExeception(int logger) not in execute exception
    /**
     * 本用例执行 {@code handler.caught}。
     */
    @Test
    void testCaughtBizError() throws RemotingException {
        handler.caught(new MockedChannel(), new BizException());
    }

    /**
     * 验证该场景会抛出 {@code ExecutionException.class} 对应的异常。
     */
    @Test
    @Disabled("FIXME")
    public void testReceivedInvokeInExecutor() throws RemotingException {
        Assertions.assertThrows(ExecutionException.class, () -> {
            handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(false), url);
            ThreadPoolExecutor executor = (ThreadPoolExecutor) getField(handler, "SHARED_EXECUTOR", 1);
            executor.shutdown();
            executor = (ThreadPoolExecutor) getField(handler, "executor", 1);
            executor.shutdown();
            handler.received(new MockedChannel(), "");
        });
    }

    /**
     * 本用例执行 {@code handler.received}。同时涉及 {@code executor.shutdown}。
     *
     * Events do not pass through the thread pool and execute directly on the IO
     */
    @SuppressWarnings("deprecation")
    @Disabled("Heartbeat is processed in HeartbeatHandler not WrappedChannelHandler.")
    @Test
    void testReceivedEventInvokeDirect() throws RemotingException {
        handler = new ConnectionOrderedChannelHandler(new BizChannelHandler(false), url);
        ThreadPoolExecutor executor = (ThreadPoolExecutor) getField(handler, "SHARED_EXECUTOR", 1);
        executor.shutdown();
        executor = (ThreadPoolExecutor) getField(handler, "executor", 1);
        executor.shutdown();
        Request req = new Request();
        req.setHeartbeat(true);
        final AtomicInteger count = new AtomicInteger(0);
        handler.received(
                new MockedChannel() {
                    @Override
                    public void send(Object message) throws RemotingException {
                        Assertions.assertTrue(((Response) message).isHeartbeat(), "response.heartbeat");
                        count.incrementAndGet();
                    }
                },
                req);
        Assertions.assertEquals(1, count.get(), "channel.send must be invoke");
    }
}
