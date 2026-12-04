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
package org.apache.dubbo.remoting.exchange.support.header;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.support.DefaultFuture;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.remoting.exchange.support.header.HeaderExchangeChannel} 的测试。
 * 可从 {@code getOrAddChannelTest00} 查看测试输入和断言。
 */
class HeaderExchangeChannelTest {

    /** 由 {@link #setup} 更新的状态。 */
    private HeaderExchangeChannel header;

    /** 由 {@link #getOrAddChannelTest02} 更新的状态。 */
    private MockChannel channel;

    /** 测试场景使用的端点及参数。 */
    private URL url = URL.valueOf("dubbo://localhost:20880");

    private static final String CHANNEL_KEY = HeaderExchangeChannel.class.getName() + ".CHANNEL";

    /**
     * 将 {@code new HeaderExchangeChannel(channel)} 保存到字段 {@code header}。
     */
    @BeforeEach
    public void setup() {
        channel = new MockChannel() {
            @Override
            public URL getUrl() {
                return url;
            }
        };

        header = new HeaderExchangeChannel(channel);
    }

    /**
     * 验证 {@code ret} 有值。
     */
    @Test
    void getOrAddChannelTest00() {
        channel.setAttribute("CHANNEL_KEY", "attribute");
        HeaderExchangeChannel ret = HeaderExchangeChannel.getOrAddChannel(channel);
        Assertions.assertNotNull(ret);
    }

    /**
     * 核对 {@code HeaderExchangeChannel.class} 的结果，预期为 {@code channel.getAttribute(CHANNEL_KEY).getClass()}。
     */
    @Test
    void getOrAddChannelTest01() {
        channel = new MockChannel() {
            @Override
            public URL getUrl() {
                return url;
            }

            @Override
            public boolean isConnected() {
                return true;
            }
        };
        Assertions.assertNull(channel.getAttribute(CHANNEL_KEY));
        HeaderExchangeChannel ret = HeaderExchangeChannel.getOrAddChannel(channel);
        Assertions.assertNotNull(ret);
        Assertions.assertNotNull(channel.getAttribute(CHANNEL_KEY));
        Assertions.assertEquals(channel.getAttribute(CHANNEL_KEY).getClass(), HeaderExchangeChannel.class);
    }

    /**
     * 验证 {@code ret} 为空。
     */
    @Test
    void getOrAddChannelTest02() {
        channel = null;
        HeaderExchangeChannel ret = HeaderExchangeChannel.getOrAddChannel(channel);
        Assertions.assertNull(ret);
    }

    /**
     * 验证 {@code channel.getAttribute(CHANNEL_KEY)} 为空。
     */
    @Test
    void removeChannelIfDisconnectedTest() {
        Assertions.assertNull(channel.getAttribute(CHANNEL_KEY));
        channel.setAttribute(CHANNEL_KEY, header);
        channel.close();
        HeaderExchangeChannel.removeChannelIfDisconnected(channel);
        Assertions.assertNull(channel.getAttribute(CHANNEL_KEY));
    }

    /**
     * 本用例执行 {@code header.send}。同时涉及 {@code header.close}。
     */
    @Test
    void sendTest00() {
        boolean sent = true;
        String message = "this is a test message";
        try {
            header.close(1);
            header.send(message, sent);
        } catch (Exception e) {
            Assertions.assertTrue(e instanceof RemotingException);
        }
    }

    /**
     * 核对 {@code "this is a test message"} 的结果，预期为 {@code objects.get(0)}。
     */
    @Test
    void sendTest01() throws RemotingException {
        boolean sent = true;
        String message = "this is a test message";
        header.send(message, sent);
        List<Object> objects = channel.getSentObjects();
        Assertions.assertEquals(objects.get(0), "this is a test message");
    }

    /**
     * 核对 {@code "2.0.2"} 的结果，预期为 {@code request.getVersion()}。
     */
    @Test
    void sendTest02() throws RemotingException {
        boolean sent = true;
        int message = 1;
        header.send(message, sent);
        List<Object> objects = channel.getSentObjects();
        Assertions.assertEquals(objects.get(0).getClass(), Request.class);
        Request request = (Request) objects.get(0);
        Assertions.assertEquals(request.getVersion(), "2.0.2");
    }

    /**
     * 核对 {@code "this is a test message"} 的结果，预期为 {@code objects.get(0)}。
     */
    @Test
    void sendTest04() throws RemotingException {
        String message = "this is a test message";
        header.send(message);
        List<Object> objects = channel.getSentObjects();
        Assertions.assertEquals(objects.get(0), "this is a test message");
    }

    /**
     * 验证该场景会抛出 {@code RemotingException.class} 对应的异常。
     */
    @Test
    void requestTest01() throws RemotingException {
        Assertions.assertThrows(RemotingException.class, () -> {
            header.close(1000);
            Object requestObject = new Object();
            header.request(requestObject);
        });
    }

    /**
     * 核对 {@code requestObject} 的结果，预期为 {@code argumentCaptor.getValue().getData()}。
     */
    @Test
    void requestTest02() throws RemotingException {
        Channel channel = Mockito.mock(MockChannel.class);
        header = new HeaderExchangeChannel(channel);
        when(channel.getUrl()).thenReturn(url);
        Object requestObject = new Object();
        header.request(requestObject);
        ArgumentCaptor<Request> argumentCaptor = ArgumentCaptor.forClass(Request.class);
        verify(channel, times(1)).send(argumentCaptor.capture());
        Assertions.assertEquals(argumentCaptor.getValue().getData(), requestObject);
    }

    /**
     * 验证该场景会抛出 {@code RemotingException.class} 对应的异常。
     */
    @Test
    void requestTest03() throws RemotingException {
        Assertions.assertThrows(RemotingException.class, () -> {
            channel = new MockChannel() {
                @Override
                public void send(Object req) throws RemotingException {
                    throw new RemotingException(channel.getLocalAddress(), channel.getRemoteAddress(), "throw error");
                }
            };
            header = new HeaderExchangeChannel(channel);
            Object requestObject = new Object();
            header.request(requestObject, 1000);
        });
    }

    /**
     * 验证 {@code header.isClosed()} 为假。
     */
    @Test
    void isClosedTest() {
        Assertions.assertFalse(header.isClosed());
    }

    /**
     * 验证 {@code channel.isClosed()} 为真。
     */
    @Test
    void closeTest() {
        Assertions.assertFalse(channel.isClosed());
        header.close();
        Assertions.assertTrue(channel.isClosed());
    }

    /**
     * 验证 {@code channel.isClosed()} 为假。
     */
    @Test
    void closeWithTimeoutTest02() {
        Assertions.assertFalse(channel.isClosed());
        Request request = new Request();
        DefaultFuture.newFuture(channel, request, 100, null);
        header.close(100);
        // return directly
        header.close(1000);
    }

    /**
     * 本用例执行 {@code e.printStackTrace}。同时涉及 {@code channel.isClosing}。
     */
    @Test
    void startCloseTest() {
        try {
            boolean isClosing = channel.isClosing();
            Assertions.assertFalse(isClosing);
            header.startClose();
            isClosing = channel.isClosing();
            Assertions.assertTrue(isClosing);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 验证 {@code header.getLocalAddress()} 为空。
     */
    @Test
    void getLocalAddressTest() {
        Assertions.assertNull(header.getLocalAddress());
    }

    /**
     * 验证 {@code header.getRemoteAddress()} 为空。
     */
    @Test
    void getRemoteAddressTest() {
        Assertions.assertNull(header.getRemoteAddress());
    }

    /**
     * 核对 {@code URL.valueOf("dubbo://localhost:20880")} 的结果，预期为 {@code header.getUrl()}。
     */
    @Test
    void getUrlTest() {
        Assertions.assertEquals(header.getUrl(), URL.valueOf("dubbo://localhost:20880"));
    }

    /**
     * 验证 {@code header.isConnected()} 为假。
     */
    @Test
    void isConnectedTest() {
        Assertions.assertFalse(header.isConnected());
    }

    /**
     * 验证 {@code header.getChannelHandler()} 为空。
     */
    @Test
    void getChannelHandlerTest() {
        Assertions.assertNull(header.getChannelHandler());
    }

    /**
     * 验证 {@code header.getExchangeHandler()} 为空。
     */
    @Test
    void getExchangeHandlerTest() {
        Assertions.assertNull(header.getExchangeHandler());
    }

    /**
     * 验证 {@code header.hasAttribute("test")} 为真。
     */
    @Test
    void getAttributeAndSetAttributeTest() {
        header.setAttribute("test", "test");
        Assertions.assertEquals(header.getAttribute("test"), "test");
        Assertions.assertTrue(header.hasAttribute("test"));
    }

    /**
     * 验证 {@code header.hasAttribute("test")} 为假。
     */
    @Test
    void removeAttributeTest() {
        header.setAttribute("test", "test");
        Assertions.assertEquals(header.getAttribute("test"), "test");
        header.removeAttribute("test");
        Assertions.assertFalse(header.hasAttribute("test"));
    }

    /**
     * 验证 {@code header.hasAttribute("test")} 为真。
     */
    @Test
    void hasAttributeTest() {
        Assertions.assertFalse(header.hasAttribute("test"));
        header.setAttribute("test", "test");
        Assertions.assertTrue(header.hasAttribute("test"));
    }

    /**
     * 核对 {@code result} 的结果，预期为 {@code header.hashCode()}。
     */
    @Test
    void hashCodeTest() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((channel == null) ? 0 : channel.hashCode());

        Assertions.assertEquals(header.hashCode(), result);
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void equalsTest() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Assertions.assertEquals(header, new HeaderExchangeChannel(channel));
            header = new HeaderExchangeChannel(null);
            Assertions.assertNotEquals(header, new HeaderExchangeChannel(channel));
        });
    }

    /**
     * 核对 {@code channel.toString()} 的结果，预期为 {@code header.toString()}。
     */
    @Test
    void toStringTest() {
        Assertions.assertEquals(header.toString(), channel.toString());
    }
}
