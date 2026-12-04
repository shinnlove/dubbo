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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.remoting.http12.exception.DecodeException;
import org.apache.dubbo.remoting.http12.exception.EncodeException;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.remoting.http12.message.MediaType;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.PackableMethod;
import org.apache.dubbo.rpc.model.PackableMethodFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.DUBBO_PACKABLE_METHOD_FACTORY;

/**
 * Triple 协议调用中的编解码器。
 * 承接 {@link org.apache.dubbo.remoting.http12.message.HttpMessageCodec} 的约定。
 */
public class GrpcCompositeCodec implements HttpMessageCodec {

    /** 字符串常量，取值为 {@code "PACKABLE_METHOD_CACHE"}。 */
    private static final String PACKABLE_METHOD_CACHE = "PACKABLE_METHOD_CACHE";

    private final URL url;

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 媒体类型。 */
    private final String mediaType;

    /** 在 {@link #encode} 中通过 {@code packResponse} 访问的 {@code PackableMethod}。 */
    private PackableMethod packableMethod;

    /** 由 {@link #setDiagnosticSpan} 更新的状态。 */
    private DiagnosticSpan diagnosticSpan;

    /**
     * 将 {@code span} 保存到字段 {@code diagnosticSpan}。
     *
     * @param span 跨度
     */
    public void setDiagnosticSpan(DiagnosticSpan span) {
        diagnosticSpan = span;
    }

    /**
     * 构造时保存URL、框架作用域模型、媒体类型。
     *
     * @param url 本次操作使用的 URL
     * @param frameworkModel 框架作用域模型
     * @param mediaType 媒体类型
     */
    public GrpcCompositeCodec(URL url, FrameworkModel frameworkModel, String mediaType) {
        this.url = url;
        this.frameworkModel = frameworkModel;
        this.mediaType = mediaType;
    }

    /**
     * 相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param methodDescriptor 方法描述符
     */
    public void loadPackableMethod(MethodDescriptor methodDescriptor) {
        if (methodDescriptor instanceof PackableMethod) {
            packableMethod = (PackableMethod) methodDescriptor;
            return;
        }

        packableMethod = ConcurrentHashMapUtils.computeIfAbsent(
                UrlUtils.computeServiceAttribute(
                        url, PACKABLE_METHOD_CACHE, k -> new ConcurrentHashMap<MethodDescriptor, PackableMethod>()),
                methodDescriptor,
                md -> frameworkModel
                        .getExtensionLoader(PackableMethodFactory.class)
                        .getExtension(ConfigurationUtils.getGlobalConfiguration(url.getApplicationModel())
                                .getString(DUBBO_PACKABLE_METHOD_FACTORY, DEFAULT_KEY))
                        .create(methodDescriptor, url, mediaType));
    }

    /**
     * 其中写入长度的步骤交给 {@link #writeLength}。
     *
     * @param outputStream 输出流
     * @param data 数据
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageEncoder#encode(java.io.OutputStream,Object,java.nio.charset.Charset)
     */
    @Override
    public void encode(OutputStream outputStream, Object data, Charset charset) throws EncodeException {
        // protobuf
        // TODO int compressed = Identity.MESSAGE_ENCODING.equals(requestMetadata.compressor.getMessageEncoding()) ? 0 :
        // 1;
        try {
            int compressed = 0;
            outputStream.write(compressed);
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            packableMethod.packResponse(data, buffer);
            writeLength(outputStream, buffer.size());
            buffer.writeTo(outputStream);
            diagnostic(
                    "codec.provider.encode",
                    "success",
                    "",
                    RpcDiagnostics.fields("protocol", "tri", "messageLength", buffer.size()));
        } catch (HttpStatusException e) {
            diagnostic(
                    "codec.provider.encode",
                    "failure",
                    "SERIALIZATION",
                    RpcDiagnostics.fields(
                            "protocol", "tri", "exceptionType", e.getClass().getName()));
            throw e;
        } catch (Exception e) {
            diagnostic(
                    "codec.provider.encode",
                    "failure",
                    "SERIALIZATION",
                    RpcDiagnostics.fields(
                            "protocol", "tri", "exceptionType", e.getClass().getName()));
            throw new EncodeException(e);
        }
    }

    /**
     * 内部调用 {@link #diagnostic}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object decode(InputStream inputStream, Class<?> targetType, Charset charset) throws DecodeException {
        try {
            Object request = packableMethod.parseRequest(inputStream);
            diagnostic("codec.provider.decode", "success", "", RpcDiagnostics.fields("protocol", "tri"));
            return request;
        } catch (HttpStatusException e) {
            diagnostic(
                    "codec.provider.decode",
                    "failure",
                    "SERIALIZATION",
                    RpcDiagnostics.fields(
                            "protocol", "tri", "exceptionType", e.getClass().getName()));
            throw e;
        } catch (Exception e) {
            diagnostic(
                    "codec.provider.decode",
                    "failure",
                    "SERIALIZATION",
                    RpcDiagnostics.fields(
                            "protocol", "tri", "exceptionType", e.getClass().getName()));
            throw new DecodeException(e);
        }
    }

    /**
     * {@code message instanceof Object[]} 成立时返回 {@code (Object[]) message}。
     *
     * @param inputStream 输入流
     * @param targetTypes 目标类型集合
     * @param charset 字符集
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageDecoder#decode(java.io.InputStream,Class,java.nio.charset.Charset)
     */
    @Override
    public Object[] decode(InputStream inputStream, Class<?>[] targetTypes, Charset charset) throws DecodeException {
        Object message = decode(inputStream, ArrayUtils.isEmpty(targetTypes) ? null : targetTypes[0], charset);
        if (message instanceof Object[]) {
            return (Object[]) message;
        }
        return new Object[] {message};
    }

    /**
     * 写入长度。相关处理委托给 {@code outputStream.write}。
     *
     * @param outputStream 输出流
     * @param length 长度
     */
    private void writeLength(OutputStream outputStream, int length) {
        try {
            outputStream.write(((length >> 24) & 0xFF));
            outputStream.write(((length >> 16) & 0xFF));
            outputStream.write(((length >> 8) & 0xFF));
            outputStream.write((length & 0xFF));
        } catch (IOException e) {
            throw new EncodeException(e);
        }
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code DiagnosticSpan.observe(diagnosticSpan, phase, outcome, reason, details)}。
     */
    private void diagnostic(String phase, String outcome, String reason, Map<String, ?> details) {
        DiagnosticSpan.observe(diagnosticSpan, phase, outcome, reason, details);
    }

    /**
     * 返回路径中使用 {@code MediaType.APPLICATION_GRPC} 作为结果。
     *
     * @see org.apache.dubbo.remoting.http12.message.CodecMediaType#mediaType
     */
    @Override
    public MediaType mediaType() {
        return MediaType.APPLICATION_GRPC;
    }
}
