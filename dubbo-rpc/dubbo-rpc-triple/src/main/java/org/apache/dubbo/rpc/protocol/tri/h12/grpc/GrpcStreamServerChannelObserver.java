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
package org.apache.dubbo.rpc.protocol.tri.h12.grpc;

import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.HttpUtils;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2StreamServerChannelObserver;

/**
 * Triple 协议调用中的 {@code GrpcStreamServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2StreamServerChannelObserver} 的约定。
 */
public class GrpcStreamServerChannelObserver extends Http2StreamServerChannelObserver {

    /**
     * 将 {@code frameworkModel, h2StreamChannel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public GrpcStreamServerChannelObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(frameworkModel, h2StreamChannel);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnError
     */
    @Override
    protected void doOnError(Throwable throwable) {}

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param headers 首部集合
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#customizeTrailers
     */
    @Override
    protected void customizeTrailers(HttpHeaders headers, Throwable throwable) {
        if (!isHeaderSent()) {
            // A trailers-only gRPC response carries the error in grpc-status, not in :status.
            headers.set(HttpHeaderNames.STATUS.getKey(), HttpUtils.toStatusString(HttpStatus.OK.getCode()));
        }
        super.customizeTrailers(headers, throwable);
    }

    /**
     * 读取内容类型。结果取自 {@code MediaType.APPLICATION_GRPC.getName()}。
     *
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#getContentType
     */
    @Override
    protected String getContentType() {
        return MediaType.APPLICATION_GRPC.getName();
    }
}
