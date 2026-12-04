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
package org.apache.dubbo.rpc.protocol.tri.h3;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http3.Http3ServerTransportListenerFactory;
import org.apache.dubbo.remoting.http3.Http3TransportListener;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * 在 Dubbo SPI 配置中以 {@code default} 登记到 {@link org.apache.dubbo.remoting.http3.Http3ServerTransportListenerFactory}。
 * 所在模块负责Triple 协议调用。
 */
@Activate
public class GenericHttp3ServerTransportListenerFactory implements Http3ServerTransportListenerFactory {

    /**
     * 新建并返回 {@code GenericHttp3ServerTransportListener}。
     *
     * @param streamChannel 流通道
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     * @see org.apache.dubbo.remoting.http3.Http3ServerTransportListenerFactory#newInstance
     */
    @Override
    public Http3TransportListener newInstance(H2StreamChannel streamChannel, URL url, FrameworkModel frameworkModel) {
        return new GenericHttp3ServerTransportListener(streamChannel, url, frameworkModel);
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @param contentType 内容类型
     * @see org.apache.dubbo.remoting.http3.Http3ServerTransportListenerFactory#supportContentType
     */
    @Override
    public boolean supportContentType(String contentType) {
        return true;
    }
}
