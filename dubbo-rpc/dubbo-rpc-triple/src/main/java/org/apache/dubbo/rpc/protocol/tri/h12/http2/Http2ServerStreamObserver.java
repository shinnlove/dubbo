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

import org.apache.dubbo.common.stream.ServerCallStreamObserver;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.h2.H2StreamChannel;
import org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.ServerStreamObserver;
import org.apache.dubbo.rpc.protocol.tri.TripleProtocol;
import org.apache.dubbo.rpc.protocol.tri.compressor.Compressor;
import org.apache.dubbo.rpc.protocol.tri.h12.AttachmentHolder;
import org.apache.dubbo.rpc.protocol.tri.h12.CompressibleEncoder;
import org.apache.dubbo.rpc.protocol.tri.stream.StreamUtils;

import java.util.Map;

/**
 * Triple 协议调用中的 {@code Http2ServerStreamObserver}。
 * 承接 {@link org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver} 的约定。
 * 主要处理入口为 {@code encodeTrailers}。
 */
public class Http2ServerStreamObserver extends Http2ServerChannelObserver
        implements ServerStreamObserver<Object>, ServerCallStreamObserver<Object>, AttachmentHolder {

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
    private Map<String, Object> attachments;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public Http2ServerStreamObserver(FrameworkModel frameworkModel, H2StreamChannel h2StreamChannel) {
        super(h2StreamChannel);
        this.frameworkModel = frameworkModel;
    }

    /**
     * 相关处理委托给 {@code compressibleEncoder.setCompressor}。
     *
     * @see org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver#setCompression
     */
    @Override
    public void setCompression(String compression) {
        CompressibleEncoder compressibleEncoder = new CompressibleEncoder(getResponseEncoder());
        compressibleEncoder.setCompressor(Compressor.getCompressor(frameworkModel, compression));
        setResponseEncoder(compressibleEncoder);
    }

    /**
     * 设置调用附加信息。
     *
     * @param attachments 调用附加信息
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AttachmentHolder#setResponseAttachments
     */
    @Override
    public void setResponseAttachments(Map<String, Object> attachments) {
        this.attachments = attachments;
    }

    /**
     * 读取调用附加信息。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.h12.AttachmentHolder#getResponseAttachments
     */
    @Override
    public Map<String, Object> getResponseAttachments() {
        return attachments;
    }

    /**
     * 相关处理委托给 {@code super.encodeTrailers}。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.h2.Http2ServerChannelObserver#encodeTrailers
     */
    @Override
    protected HttpMetadata encodeTrailers(Throwable throwable) {
        HttpMetadata metadata = super.encodeTrailers(throwable);
        HttpHeaders headers = metadata.headers();
        StreamUtils.putHeaders(headers, attachments, TripleProtocol.CONVERT_NO_LOWER_HEADER);
        return metadata;
    }
}
