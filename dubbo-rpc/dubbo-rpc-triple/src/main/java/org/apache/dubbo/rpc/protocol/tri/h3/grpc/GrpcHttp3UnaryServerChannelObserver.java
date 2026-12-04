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
package org.apache.dubbo.rpc.protocol.tri.h3.grpc;

import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcUnaryServerChannelObserver;
import org.apache.dubbo.rpc.protocol.tri.h3.Helper;

/**
 * Triple 协议调用中的 {@code GrpcHttp3UnaryServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcUnaryServerChannelObserver} 的约定。
 * 主要处理入口为 {@code encodeHttpMetadata}。
 */
public class GrpcHttp3UnaryServerChannelObserver extends GrpcUnaryServerChannelObserver {

    /**
     * 将 {@code frameworkModel, h2StreamChannel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public GrpcHttp3UnaryServerChannelObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(frameworkModel, h2StreamChannel);
    }

    /**
     * 编码HTTP元数据。结果取自 {@code Helper.encodeHttpMetadata(endStream)}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver#encodeHttpMetadata
     */
    @Override
    protected HttpMetadata encodeHttpMetadata(boolean endStream) {
        return Helper.encodeHttpMetadata(endStream);
    }

    /**
     * 结果取自 {@code Helper.encodeTrailers()}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2ServerStreamObserver#encodeTrailers
     */
    @Override
    protected HttpMetadata encodeTrailers(Throwable throwable) {
        return Helper.encodeTrailers();
    }
}
