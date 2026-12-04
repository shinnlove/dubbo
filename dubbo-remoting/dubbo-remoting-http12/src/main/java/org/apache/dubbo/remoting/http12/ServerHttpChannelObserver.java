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
package org.apache.dubbo.remoting.http12;

import org.apache.dubbo.common.stream.StreamObserver;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * HTTP 消息与传输的接口。
 * 承接 {@link org.apache.dubbo.common.stream.StreamObserver} 的约定。
 */
public interface ServerHttpChannelObserver<H extends HttpChannel> extends StreamObserver<Object>, AutoCloseable {

    /**
     * 读取HTTP通道。
     *
     * @return HTTP通道
     */
    H getHttpChannel();

    /**
     * 实现 {@code addHeadersCustomizer} 时以{@code headersCustomizer}为输入。
     */
    void addHeadersCustomizer(BiConsumer<HttpHeaders, Throwable> headersCustomizer);

    /**
     * 实现 {@code addTrailersCustomizer} 时以{@code trailersCustomizer}为输入。
     */
    void addTrailersCustomizer(BiConsumer<HttpHeaders, Throwable> trailersCustomizer);

    /**
     * 实现 {@code setExceptionCustomizer} 时以{@code exceptionCustomizer}为输入。
     */
    void setExceptionCustomizer(Function<Throwable, ?> exceptionCustomizer);

    void close();
}
