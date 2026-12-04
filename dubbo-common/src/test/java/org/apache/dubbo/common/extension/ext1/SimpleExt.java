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
package org.apache.dubbo.common.extension.ext1;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Adaptive;
import org.apache.dubbo.common.extension.SPI;

/**
 * Simple extension, has no wrapper
 */
@SPI("impl1")
public interface SimpleExt {
    // @Adaptive example, do not specify a explicit key.
    /**
     * 测试服务的 {@code echo} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    @Adaptive
    String echo(URL url, String s);

    /**
     * 测试服务的 {@code yell} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    @Adaptive({"key1", "key2"})
    String yell(URL url, String s);

    // no @Adaptive
    /**
     * 测试服务的 {@code bang} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    String bang(URL url, int i);
}
