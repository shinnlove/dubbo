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
package org.apache.dubbo.rpc.protocol.dubbo.pu;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.remoting.ChannelHandler;
import org.apache.dubbo.remoting.api.pu.ChannelOperator;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.verify;

/**
 * {@link org.apache.dubbo.rpc.protocol.dubbo.pu.DubboWireProtocol} 的测试。
 * 可从 {@code testConfigServerProtocolHandler} 查看测试输入和断言。
 */
class DubboWireProtocolTest {
    /** 注入测试替身后执行断言的被测对象。 */
    @InjectMocks
    private DubboWireProtocol dubboWireProtocol;

    /** 测试替身，用于控制 {@code ChannelOperator} 的返回行为或验证调用。 */
    @Mock
    private ChannelOperator channelOperator;

    /**
     * 执行用例前调用 {@code MockitoAnnotations.openMocks}，准备测试环境。
     */
    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this).close();
    }

    /**
     * 本用例执行 {@code dubboWireProtocol.configServerProtocolHandler}。
     */
    @Test
    void testConfigServerProtocolHandler() {
        URL url = URL.valueOf("dubbo://localhost:20880");
        List<ChannelHandler> handlers = new ArrayList<>();

        dubboWireProtocol.configServerProtocolHandler(url, channelOperator);

        verify(channelOperator).configChannelHandler(handlers);
    }
}
