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
package org.apache.dubbo.remoting.http12.h2;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * HTTP 消息与传输的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 *
 * Decorates every selected listener, including the default non-SPI factory, before request dispatch.
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface Http2ServerTransportListenerDecorator {
    /**
     * 实现 {@code decorate} 时以监听器、通道为输入，返回 {@code Http2TransportListener} 类型的结果。
     *
     * @param listener 监听器
     * @param channel 通道
     * @param url 本次操作使用的 URL
     * @param framework 框架
     */
    Http2TransportListener decorate(
            Http2TransportListener listener, H2StreamChannel channel, URL url, FrameworkModel framework);
}
