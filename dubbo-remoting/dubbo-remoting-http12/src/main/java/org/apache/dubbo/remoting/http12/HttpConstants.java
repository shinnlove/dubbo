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
 * HTTP 消息与传输使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public final class HttpConstants {

    /** 字符串常量，取值为 {@code "trailers"}。 */
    public static final String TRAILERS = "trailers";

    /** 字符串常量，取值为 {@code "chunked"}。 */
    public static final String CHUNKED = "chunked";

    /** 字符串常量，取值为 {@code "no-cache"}。 */
    public static final String NO_CACHE = "no-cache";

    /** 字符串常量，取值为 {@code "x-forwarded-proto"}。 */
    public static final String X_FORWARDED_PROTO = "x-forwarded-proto";

    /** 字符串常量，取值为 {@code "x-forwarded-host"}。 */
    public static final String X_FORWARDED_HOST = "x-forwarded-host";

    /** 字符串常量，取值为 {@code "x-forwarded-port"}。 */
    public static final String X_FORWARDED_PORT = "x-forwarded-port";

    /** 字符串常量，取值为 {@code "https"}。 */
    public static final String HTTPS = "https";

    /** 字符串常量，取值为 {@code "http"}。 */
    public static final String HTTP = "http";

    private HttpConstants() {}
}
