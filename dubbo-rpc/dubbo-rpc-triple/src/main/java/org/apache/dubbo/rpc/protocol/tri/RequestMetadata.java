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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.remoting.http12.HttpHeaderNames;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.CancellationContext;
import org.apache.dubbo.rpc.TimeoutCountDown;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.PackableMethod;
import org.apache.dubbo.rpc.protocol.tri.compressor.Compressor;
import org.apache.dubbo.rpc.protocol.tri.compressor.Identity;
import org.apache.dubbo.rpc.protocol.tri.stream.StreamUtils;

import java.util.Map;

import io.netty.handler.codec.http.HttpHeaderValues;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.util.AsciiString;

/**
 * 保存Triple 协议调用所需的{@code diagnosticSpan}、协议方案、应用。
 */
public class RequestMetadata {

    public transient DiagnosticSpan diagnosticSpan;

    /** 协议方案。 */
    public AsciiString scheme;

    /** 应用。 */
    public String application;

    /** 服务。 */
    public String service;

    /** 版本。 */
    public String version;

    /** 分组。 */
    public String group;

    /** 地址。 */
    public String address;

    public String acceptEncoding;

    /** 超时时间。 */
    public String timeout;

    public TimeoutCountDown deadline;
    public UnaryRetryState.Attempt retryAttempt;

    /** 压缩器。 */
    public Compressor compressor;

    /** 取消信号上下文。 */
    public CancellationContext cancellationContext;

    /** 流取消信号。 */
    public CancellationContext streamCancellation;

    /** 方法。 */
    public MethodDescriptor method;

    public PackableMethod packableMethod;

    /** 调用附加信息的索引，映射类型为 {@code Map<String, Object>}。 */
    public Map<String, Object> attachments;

    public boolean convertNoLowerHeader;
    public boolean ignoreDefaultVersion;

    /**
     * 转换为首部集合。内部调用 {@link #setIfNotNull}。
     */
    public DefaultHttp2Headers toHeaders() {
        DefaultHttp2Headers header = new DefaultHttp2Headers(false);
        header.scheme(scheme)
                .authority(address)
                .method(HttpMethod.POST.asciiName())
                .path(RequestPath.toFullPath(service, method.getMethodName()))
                .set(HttpHeaderNames.CONTENT_TYPE.getKey(), MediaType.APPLICATION_GRPC_PROTO.getName())
                .set(HttpHeaderNames.TE.getKey(), HttpHeaderValues.TRAILERS);
        setIfNotNull(header, TripleHeaderEnum.TIMEOUT.getKey(), timeout);
        if (!ignoreDefaultVersion || !TripleConstants.DEFAULT_VERSION.equals(version)) {
            setIfNotNull(header, TripleHeaderEnum.SERVICE_VERSION.getKey(), version);
        }
        setIfNotNull(header, TripleHeaderEnum.SERVICE_GROUP.getKey(), group);
        setIfNotNull(header, TripleHeaderEnum.CONSUMER_APP_NAME_KEY.getKey(), application);
        setIfNotNull(header, TripleHeaderEnum.GRPC_ACCEPT_ENCODING.getKey(), acceptEncoding);
        if (!Identity.MESSAGE_ENCODING.equals(compressor.getMessageEncoding())) {
            setIfNotNull(header, TripleHeaderEnum.GRPC_ENCODING.getKey(), compressor.getMessageEncoding());
        }
        StreamUtils.putHeaders(header, attachments, convertNoLowerHeader);
        return header;
    }

    /**
     * 值为空时直接结束处理。相关处理委托给 {@code headers.set}。
     *
     * @param headers 首部集合
     * @param key 键
     * @param value 值
     */
    private void setIfNotNull(DefaultHttp2Headers headers, CharSequence key, CharSequence value) {
        if (value == null) {
            return;
        }
        headers.set(key, value);
    }
}
