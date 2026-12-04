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
package org.apache.dubbo.remoting.transport;

import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.RemotingException;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * {@link org.apache.dubbo.remoting.transport.ChannelHandlerDispatcher} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 */
class ChannelHandlerDispatcherTest {

    /**
     * 用例结束后调用 {@code MockChannelHandler.reset}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        MockChannelHandler.reset();
    }

    /**
     * 验证 {@code channelHandlerDispatcher.getChannelHandlers().contains(channelHandler1)} 为假。
     */
    @Test
    void test() {
        ChannelHandlerDispatcher channelHandlerDispatcher = new ChannelHandlerDispatcher();
        MockChannelHandler channelHandler1 = new MockChannelHandler();
        MockChannelHandler channelHandler2 = new MockChannelHandler();
        channelHandlerDispatcher.addChannelHandler(channelHandler1);
        channelHandlerDispatcher.addChannelHandler(channelHandler2);
        Collection<ChannelHandler> channelHandlers = channelHandlerDispatcher.getChannelHandlers();
        Assertions.assertTrue(channelHandlers.contains(channelHandler1));
        Assertions.assertTrue(channelHandlers.contains(channelHandler2));

        Channel channel = Mockito.mock(Channel.class);
        channelHandlerDispatcher.sent(channel, "test");
        channelHandlerDispatcher.connected(channel);
        channelHandlerDispatcher.disconnected(channel);
        channelHandlerDispatcher.caught(channel, null);
        channelHandlerDispatcher.received(channel, "test");

        Assertions.assertEquals(MockChannelHandler.getSentCount(), 2);
        Assertions.assertEquals(MockChannelHandler.getConnectedCount(), 2);
        Assertions.assertEquals(MockChannelHandler.getDisconnectedCount(), 2);
        Assertions.assertEquals(MockChannelHandler.getCaughtCount(), 2);
        Assertions.assertEquals(MockChannelHandler.getReceivedCount(), 2);

        channelHandlerDispatcher = channelHandlerDispatcher.removeChannelHandler(channelHandler1);
        Assertions.assertFalse(channelHandlerDispatcher.getChannelHandlers().contains(channelHandler1));
    }

    /**
     * 核对 {@code channelHandlerDispatcher4.getChannelHandlers().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void constructorNullObjectTest() {
        ChannelHandlerDispatcher channelHandlerDispatcher = new ChannelHandlerDispatcher(null, null);
        Assertions.assertEquals(0, channelHandlerDispatcher.getChannelHandlers().size());
        ChannelHandlerDispatcher channelHandlerDispatcher1 = new ChannelHandlerDispatcher((MockChannelHandler) null);
        Assertions.assertEquals(
                0, channelHandlerDispatcher1.getChannelHandlers().size());
        ChannelHandlerDispatcher channelHandlerDispatcher2 =
                new ChannelHandlerDispatcher(null, new MockChannelHandler());
        Assertions.assertEquals(
                1, channelHandlerDispatcher2.getChannelHandlers().size());
        ChannelHandlerDispatcher channelHandlerDispatcher3 =
                new ChannelHandlerDispatcher(Collections.singleton(new MockChannelHandler()));
        Assertions.assertEquals(
                1, channelHandlerDispatcher3.getChannelHandlers().size());
        Collection<ChannelHandler> mockChannelHandlers = new HashSet<>();
        mockChannelHandlers.add(new MockChannelHandler());
        mockChannelHandlers.add(null);
        ChannelHandlerDispatcher channelHandlerDispatcher4 = new ChannelHandlerDispatcher(mockChannelHandlers);
        Assertions.assertEquals(
                1, channelHandlerDispatcher4.getChannelHandlers().size());
    }
}

/**
 * 测试使用的 {@code MockChannelHandler}，以 {@link org.apache.dubbo.remoting.transport.ChannelHandlerAdapter} 作为协作契约。
 */
class MockChannelHandler extends ChannelHandlerAdapter {
    /** 由 {@link #reset} 更新，{@link #getSentCount} 读取。 */
    private static int sentCount = 0;

    /** 由 {@link #reset} 更新，{@link #getConnectedCount} 读取。 */
    private static int connectedCount = 0;

    /** 由 {@link #reset} 更新，{@link #getDisconnectedCount} 读取。 */
    private static int disconnectedCount = 0;

    /** 由 {@link #reset} 更新，{@link #getReceivedCount} 读取。 */
    private static int receivedCount = 0;

    /** 由 {@link #reset} 更新，{@link #getCaughtCount} 读取。 */
    private static int caughtCount = 0;

    /**
     * 相关处理委托给 {@code super.connected}。
     *
     * @param channel 通道
     */
    @Override
    public void connected(Channel channel) throws RemotingException {
        connectedCount++;
        super.connected(channel);
    }

    /**
     * 相关处理委托给 {@code super.disconnected}。
     *
     * @param channel 通道
     */
    @Override
    public void disconnected(Channel channel) throws RemotingException {
        disconnectedCount++;
        super.disconnected(channel);
    }

    /**
     * 相关处理委托给 {@code super.sent}。
     *
     * @param channel 通道
     * @param message 消息
     */
    @Override
    public void sent(Channel channel, Object message) throws RemotingException {
        sentCount++;
        super.sent(channel, message);
    }

    /**
     * 相关处理委托给 {@code super.received}。
     *
     * @param channel 通道
     * @param message 消息
     */
    @Override
    public void received(Channel channel, Object message) throws RemotingException {
        receivedCount++;
        super.received(channel, message);
    }

    /**
     * 相关处理委托给 {@code super.caught}。
     *
     * @param channel 通道
     * @param exception 异常
     */
    @Override
    public void caught(Channel channel, Throwable exception) throws RemotingException {
        caughtCount++;
        super.caught(channel, exception);
    }

    /**
     * 返回字段 {@code sentCount}。
     */
    public static int getSentCount() {
        return sentCount;
    }

    /**
     * 读取已连接数量。
     *
     * @return 已连接数量
     */
    public static int getConnectedCount() {
        return connectedCount;
    }

    /**
     * 读取断连数量。
     *
     * @return 断连数量
     */
    public static int getDisconnectedCount() {
        return disconnectedCount;
    }

    /**
     * 返回字段 {@code receivedCount}。
     */
    public static int getReceivedCount() {
        return receivedCount;
    }

    /**
     * 返回字段 {@code caughtCount}。
     */
    public static int getCaughtCount() {
        return caughtCount;
    }

    public static void reset() {
        sentCount = 0;
        connectedCount = 0;
        disconnectedCount = 0;
        receivedCount = 0;
        caughtCount = 0;
    }
}
