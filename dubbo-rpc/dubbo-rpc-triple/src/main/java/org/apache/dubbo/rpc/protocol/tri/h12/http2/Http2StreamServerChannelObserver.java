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
package org.apache.dubbo.rpc.protocol.tri.h12.http2;

import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;

/**
 * Triple 协议调用中的 {@code Http2StreamServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2ServerStreamObserver} 的约定。
 */
public class Http2StreamServerChannelObserver extends Http2ServerStreamObserver {

    /**
     * 将 {@code frameworkModel, h2StreamChannel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Http2StreamServerChannelObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(frameworkModel, h2StreamChannel);
    }

    /**
     * 相关处理委托给 {@code ExceptionUtils.buildVerboseMessage}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#getDisplayMessage
     */
    @Override
    protected String getDisplayMessage(Throwable throwable) {
        return TripleProtocol.VERBOSE_ENABLED
                ? ExceptionUtils.buildVerboseMessage(throwable)
                : super.getDisplayMessage(throwable);
    }
}
