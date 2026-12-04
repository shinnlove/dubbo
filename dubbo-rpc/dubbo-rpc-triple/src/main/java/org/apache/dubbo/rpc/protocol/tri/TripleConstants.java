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

import io.netty.util.AsciiString;

/**
 * Triple 协议调用使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public final class TripleConstants {

    public static final String DEFAULT_VERSION = "1.0.0";

    /** 参数键，取值为 {@code "serialization"}。 */
    public static final String SERIALIZATION_KEY = "serialization";

    /** 字符串常量，取值为 {@code "hessian4"}。 */
    public static final String HESSIAN4 = "hessian4";

    /** 字符串常量，取值为 {@code "hessian2"}。 */
    public static final String HESSIAN2 = "hessian2";

    public static final String HEADER_BIN_SUFFIX = "-bin";

    public static final AsciiString HTTPS_SCHEME = AsciiString.of("https");
    public static final AsciiString HTTP_SCHEME = AsciiString.of("http");

    /** 参数键，取值为 {@code "tri.remote.address"}。 */
    public static final String REMOTE_ADDRESS_KEY = "tri.remote.address";

    /** 参数键，取值为 {@code "tri.handler.type"}。 */
    public static final String HANDLER_TYPE_KEY = "tri.handler.type";

    /** 参数键，取值为 {@code "tri.http.request"}。 */
    public static final String HTTP_REQUEST_KEY = "tri.http.request";

    /** 参数键，取值为 {@code "tri.http.response"}。 */
    public static final String HTTP_RESPONSE_KEY = "tri.http.response";

    /** 字符串常量，取值为 {@code "rest"}。 */
    public static final String TRIPLE_HANDLER_TYPE_REST = "rest";

    /** 字符串常量，取值为 {@code "grpc"}。 */
    public static final String TRIPLE_HANDLER_TYPE_GRPC = "grpc";

    /** 参数键，取值为 {@code "Upgrade"}。 */
    public static final String UPGRADE_HEADER_KEY = "Upgrade";

    private TripleConstants() {}
}
