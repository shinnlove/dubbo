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

import org.apache.dubbo.remoting.http12.HttpConstants;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpOutputMessage;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.message.HttpMessageEncoder;
import org.apache.dubbo.remoting.http12.message.ServerSentEventEncoder;
import org.apache.dubbo.rpc.model.FrameworkModel;

/**
 * Triple 协议调用中的 {@code Http2SseServerChannelObserver}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.http2.Http2StreamServerChannelObserver} 的约定。
 * 主要处理入口为 {@code encodeHttpMetadata}。
 */
public final class Http2SseServerChannelObserver extends Http2StreamServerChannelObserver {

    /** 原始响应编码器。由 {@link #setResponseEncoder} 更新的状态。 */
    private HttpMessageEncoder originalResponseEncoder;

    /**
     * 将 {@code frameworkModel, h2StreamChannel} 传给父类构造器。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Http2SseServerChannelObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(frameworkModel, h2StreamChannel);
    }

    /**
     * 将 {@code responseEncoder} 保存到字段 {@code originalResponseEncoder}。
     *
     * @param responseEncoder 响应编码器
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#setResponseEncoder
     */
    @Override
    public void setResponseEncoder(HttpMessageEncoder responseEncoder) {
        super.setResponseEncoder(new ServerSentEventEncoder(responseEncoder));
        this.originalResponseEncoder = responseEncoder;
    }

    /**
     * 编码HTTP元数据。相关处理委托给 {@code super.encodeHttpMetadata}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver#encodeHttpMetadata
     */
    @Override
    protected HttpMetadata encodeHttpMetadata(boolean endStream) {
        return super.encodeHttpMetadata(endStream)
                .header(HttpHeaderNames.CACHE_CONTROL.getKey(), HttpConstants.NO_CACHE);
    }

    /**
     * 构造消息。相关处理委托给 {@code originalResponseEncoder.encode}。
     *
     * @param statusCode 状态代码
     * @param data 数据
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#buildMessage
     */
    @Override
    protected HttpOutputMessage buildMessage(int statusCode, Object data) throws Throwable {
        if (data instanceof HttpResult) {
            data = ((HttpResult<?>) data).getBody();

            if (data == null && statusCode != 200) {
                return null;
            }

            HttpOutputMessage message = encodeHttpOutputMessage(data);
            try {
                originalResponseEncoder.encode(message.getBody(), data);
            } catch (Throwable t) {
                message.close();
                throw t;
            }
            return message;
        }
        return super.buildMessage(statusCode, data);
    }

    /**
     * 处理完成状态。其中编码HTTP元数据的步骤交给 {@link #encodeHttpMetadata}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.AbstractServerHttpChannelObserver#doOnCompleted
     */
    @Override
    protected void doOnCompleted(Throwable throwable) {
        // if throwable is not null, the header will be flushed by super.doOnCompleted(throwable)
        if (!isHeaderSent() && throwable == null) {
            sendMetadata(encodeHttpMetadata(true));
        }
        super.doOnCompleted(throwable);
    }
}
