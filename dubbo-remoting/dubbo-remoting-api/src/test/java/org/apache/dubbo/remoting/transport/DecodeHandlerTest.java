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
import org.apache.dubbo.remoting.Decodeable;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * {@link org.apache.dubbo.remoting.transport.DecodeHandler} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 *
 * {@link DecodeHandler}
 */
class DecodeHandlerTest {

    /**
     * 验证 {@code mockResponseData.isDecoded()} 为真。
     */
    @Test
    void test() throws Exception {
        ChannelHandler handler = Mockito.mock(ChannelHandler.class);
        Channel channel = Mockito.mock(Channel.class);
        DecodeHandler decodeHandler = new DecodeHandler(handler);

        MockData mockData = new MockData();
        decodeHandler.received(channel, mockData);
        Assertions.assertTrue(mockData.isDecoded());

        MockData mockRequestData = new MockData();
        Request request = new Request(1);
        request.setData(mockRequestData);
        decodeHandler.received(channel, request);
        Assertions.assertTrue(mockRequestData.isDecoded());

        MockData mockResponseData = new MockData();
        Response response = new Response(1);
        response.setResult(mockResponseData);
        decodeHandler.received(channel, response);
        Assertions.assertTrue(mockResponseData.isDecoded());

        mockData.setThrowEx(true);
        decodeHandler.received(channel, mockData);
    }

    /**
     * 测试使用的 {@code MockData}，以 {@link org.apache.dubbo.remoting.Decodeable} 作为协作契约。
     */
    class MockData implements Decodeable {

        /** 由 {@link #decode} 更新，{@link #isDecoded} 读取。 */
        private boolean isDecoded = false;

        /** 由 {@link #setThrowEx} 更新的状态。 */
        private boolean throwEx = false;

        /**
         * 将 {@code true} 保存到字段 {@code isDecoded}。
         */
        @Override
        public void decode() throws Exception {
            if (throwEx) {
                throw new RuntimeException();
            }
            isDecoded = true;
        }

        /**
         * 返回字段 {@code isDecoded}。
         *
         * @return 条件是否成立
         */
        public boolean isDecoded() {
            return isDecoded;
        }

        /**
         * 将 {@code throwEx} 保存到字段 {@code throwEx}。
         */
        public void setThrowEx(boolean throwEx) {
            this.throwEx = throwEx;
        }
    }
}
