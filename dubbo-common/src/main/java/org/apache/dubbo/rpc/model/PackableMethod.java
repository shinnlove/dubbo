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
package org.apache.dubbo.rpc.model;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * 服务运行时模型的接口。实现者通过 {@code parseRequest} 参与处理。
 *
 * A packable method is used to customize serialization for methods. It can provide a common wrapper
 * for RESP / Protobuf.
 */
public interface PackableMethod {

    /**
     * 解析请求。结果取自 {@code getRequestUnpack().unpack(data)}。
     *
     * @deprecated use {@link #parseRequest(InputStream)} instead
     * @param data 数据
     */
    @Deprecated
    default Object parseRequest(byte[] data) throws Exception {
        return getRequestUnpack().unpack(data);
    }

    /**
     * 解析响应。结果取自 {@code parseResponse(data, false)}。
     *
     * @deprecated use {@link #parseResponse(InputStream)} instead
     * @param data 数据
     */
    @Deprecated
    default Object parseResponse(byte[] data) throws Exception {
        return parseResponse(data, false);
    }

    /**
     * 解析响应。
     * {@code unPack instanceof WrapperUnPack} 成立时返回 {@code ((WrapperUnPack) unPack).unpack(data, isReturnTriException)}。
     *
     * @deprecated use {@link #parseResponse(InputStream, boolean)} instead
     * @param data 数据
     */
    @Deprecated
    default Object parseResponse(byte[] data, boolean isReturnTriException) throws Exception {
        UnPack unPack = getResponseUnpack();
        if (unPack instanceof WrapperUnPack) {
            return ((WrapperUnPack) unPack).unpack(data, isReturnTriException);
        }
        return unPack.unpack(data);
    }

    /**
     * 结果取自 {@code getRequestPack().pack(request)}。
     *
     * @deprecated use {@link #packRequest(Object, OutputStream)} instead
     * @param request 请求
     */
    @Deprecated
    default byte[] packRequest(Object request) throws Exception {
        return getRequestPack().pack(request);
    }

    /**
     * 结果取自 {@code getResponsePack().pack(response)}。
     *
     * @deprecated use {@link #packResponse(Object, OutputStream)} instead
     * @param response 响应
     */
    @Deprecated
    default byte[] packResponse(Object response) throws Exception {
        return getResponsePack().pack(response);
    }

    /**
     * 解析请求。结果取自 {@code getRequestUnpack().unpack(inputStream)}。
     *
     * @param inputStream 输入流
     */
    default Object parseRequest(InputStream inputStream) throws Exception {
        return getRequestUnpack().unpack(inputStream);
    }

    /**
     * 解析响应。结果取自 {@code parseResponse(inputStream, false)}。
     *
     * @param inputStream 输入流
     */
    default Object parseResponse(InputStream inputStream) throws Exception {
        return parseResponse(inputStream, false);
    }

    /**
     * 解析响应。内部调用 {@link #getResponseUnpack}。
     *
     * @param inputStream 输入流
     */
    default Object parseResponse(InputStream inputStream, boolean isReturnTriException) throws Exception {
        UnPack unPack = getResponseUnpack();
        if (unPack instanceof WrapperUnPack) {
            return ((WrapperUnPack) unPack).unpack(inputStream, isReturnTriException);
        }
        return unPack.unpack(inputStream);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code getRequestPack().pack(request, outputStream)}。
     *
     * @param request 请求
     * @param outputStream 输出流
     */
    default void packRequest(Object request, OutputStream outputStream) throws Exception {
        getRequestPack().pack(request, outputStream);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code getResponsePack().pack(response, outputStream)}。
     *
     * @param response 响应
     * @param outputStream 输出流
     */
    default void packResponse(Object response, OutputStream outputStream) throws Exception {
        getResponsePack().pack(response, outputStream);
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    default boolean needWrapper() {
        return false;
    }

    /**
     * 实现 {@code getRequestPack} 时返回 {@code Pack} 类型的结果。
     */
    Pack getRequestPack();

    /**
     * 实现 {@code getResponsePack} 时返回 {@code Pack} 类型的结果。
     */
    Pack getResponsePack();

    /**
     * 实现 {@code getResponseUnpack} 时返回 {@code UnPack} 类型的结果。
     */
    UnPack getResponseUnpack();

    /**
     * 实现 {@code getRequestUnpack} 时返回 {@code UnPack} 类型的结果。
     */
    UnPack getRequestUnpack();
}
