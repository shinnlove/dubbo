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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.rpc.protocol.tri.rest.support.servlet.ServletHttpResponseAdapter} 的测试。
 */
class ServletHttpResponseAdapterTest {

    /**
     * 核对 {@code response.encodeRedirectUrl(url)} 的结果，预期为 {@code url}。
     *
     * @param url 本次操作使用的 URL
     */
    @ParameterizedTest
    @ValueSource(strings = {"/login?next=/orders", "http://example.com/a b?x=1#y", ""})
    void encodeUrlReturnsUrlUnchanged(String url) {
        ServletHttpResponseAdapter response = new ServletHttpResponseAdapter();
        assertEquals(url, response.encodeURL(url));
        assertEquals(url, response.encodeRedirectURL(url));
        assertEquals(url, response.encodeUrl(url));
        assertEquals(url, response.encodeRedirectUrl(url));
    }
}
