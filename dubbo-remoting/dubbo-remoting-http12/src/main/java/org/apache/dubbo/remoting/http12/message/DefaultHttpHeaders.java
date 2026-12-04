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

import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.netty4.NettyHttpHeaders;

import java.util.Map.Entry;

import io.netty.handler.codec.CharSequenceValueConverter;
import io.netty.handler.codec.DefaultHeaders;
import io.netty.handler.codec.Headers;
import io.netty.util.AsciiString;

/**
 * HTTP 消息与传输中的 {@code DefaultHttpHeaders}。
 * 承接 {@link org.apache.dubbo.remoting.http12.netty4.NettyHttpHeaders} 的约定。
 */
public final class DefaultHttpHeaders extends NettyHttpHeaders<Headers<CharSequence, CharSequence, ?>> {

    /**
     * 将 {@code new HeadersMap()} 传给父类构造器。
     */
    public DefaultHttpHeaders() {
        super(new HeadersMap());
    }

    /**
     * 将 {@code new HeadersMap(headers)} 传给父类构造器。
     *
     * @param headers 首部集合
     */
    public DefaultHttpHeaders(Headers<CharSequence, CharSequence, ?> headers) {
        super(new HeadersMap(headers));
    }

    /**
     * 将 {@code new HeadersMap(headers)} 传给父类构造器。
     *
     * @param headers 首部集合
     */
    public DefaultHttpHeaders(HttpHeaders headers) {
        super(new HeadersMap(headers));
    }

    /**
     * HTTP 消息与传输中的 {@code HeadersMap}。承接 {@code DefaultHeaders} 的约定。
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static final class HeadersMap extends DefaultHeaders<CharSequence, CharSequence, HeadersMap> {

        /**
         * 沿用本类的构造流程，以 {@code 16} 作为委托参数。
         */
        HeadersMap() {
            this(16);
        }

        /**
         * 使用首部集合 创建 {@code HeadersMap}。
         *
         * @param headers 首部集合
         */
        HeadersMap(Headers<?, ?, ?> headers) {
            this(headers.size());
            addImpl((Headers) headers);
        }

        /**
         * 使用首部集合 创建 {@code HeadersMap}。
         *
         * @param headers 首部集合
         */
        HeadersMap(HttpHeaders headers) {
            this(headers.size());
            for (Entry<CharSequence, String> entry : headers) {
                add(entry.getKey(), entry.getValue());
            }
        }

        /**
         * 使用大小 创建 {@code HeadersMap}。
         *
         * @param size 大小
         */
        HeadersMap(int size) {
            super(
                    AsciiString.CASE_INSENSITIVE_HASHER,
                    CharSequenceValueConverter.INSTANCE,
                    NameValidator.NOT_NULL,
                    size,
                    (ValueValidator) ValueValidator.NO_VALIDATION);
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param validator 校验器
         * @param name 名称
         */
        @Override
        protected void validateName(NameValidator<CharSequence> validator, boolean forAdd, CharSequence name) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param validator 校验器
         * @param name 名称
         * @param value 值
         */
        @Override
        protected void validateValue(ValueValidator<CharSequence> validator, CharSequence name, CharSequence value) {}
    }
}
