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
package org.apache.dubbo.remoting.http12.message;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.remoting.http12.exception.DecodeException;

import java.io.InputStream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.Charset;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * HTTP 消息与传输的接口。实现者通过 {@code decode} 参与处理。
 */
public interface HttpMessageDecoder extends CodecMediaType {

    /**
     * 实现 {@code decode} 时以输入流、目标类型为输入，返回 {@code Object} 类型的结果。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @param charset 字符集
     */
    Object decode(InputStream inputStream, Class<?> targetType, Charset charset) throws DecodeException;

    /**
     * {@code targetType instanceof Class} 成立时返回 {@code decode(inputStream, (Class<?>) targetType, charset)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     * @param charset 字符集
     */
    default Object decode(InputStream inputStream, Type targetType, Charset charset) throws DecodeException {
        if (targetType instanceof Class) {
            return decode(inputStream, (Class<?>) targetType, charset);
        }
        if (targetType instanceof ParameterizedType) {
            return decode(inputStream, (Class<?>) ((ParameterizedType) targetType).getRawType(), charset);
        }
        throw new DecodeException("targetType " + targetType + " is not a class");
    }

    default Object[] decode(InputStream inputStream, Class<?>[] targetTypes, Charset charset) throws DecodeException {
        return new Object[] {decode(inputStream, ArrayUtils.isEmpty(targetTypes) ? null : targetTypes[0], charset)};
    }

    /**
     * 结果取自 {@code decode(inputStream, targetType, UTF_8)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     */
    default Object decode(InputStream inputStream, Class<?> targetType) throws DecodeException {
        return decode(inputStream, targetType, UTF_8);
    }

    /**
     * 结果取自 {@code decode(inputStream, targetType, UTF_8)}。
     *
     * @param inputStream 输入流
     * @param targetType 目标类型
     */
    default Object decode(InputStream inputStream, Type targetType) throws DecodeException {
        return decode(inputStream, targetType, UTF_8);
    }

    /**
     * 结果取自 {@code decode(inputStream, targetTypes, UTF_8)}。
     *
     * @param inputStream 输入流
     * @param targetTypes 目标类型集合
     */
    default Object[] decode(InputStream inputStream, Class<?>[] targetTypes) throws DecodeException {
        return decode(inputStream, targetTypes, UTF_8);
    }
}
