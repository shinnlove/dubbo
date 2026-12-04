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

/**
 * HTTP 消息与传输的接口。调用方可通过 {@code headers} 使用这一契约。
 */
public interface HttpMetadata {

    /**
     * 实现 {@code headers} 时返回 {@code HttpHeaders} 类型的结果。
     */
    HttpHeaders headers();

    /**
     * 结果取自 {@code header(HttpHeaderNames.CONTENT_TYPE.getKey())}。
     */
    default String contentType() {
        return header(HttpHeaderNames.CONTENT_TYPE.getKey());
    }

    /**
     * 结果取自 {@code headers().getFirst(name)}。
     *
     * @param name 名称
     */
    default String header(CharSequence name) {
        return headers().getFirst(name);
    }

    /**
     * 内部调用 {@link #headers}。
     *
     * @param name 名称
     * @param value 值
     */
    default HttpMetadata header(CharSequence name, String value) {
        headers().set(name, value);
        return this;
    }
}
