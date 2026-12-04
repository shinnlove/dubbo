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
package org.apache.dubbo.rpc.protocol.dubbo;

/**
 * 经典 Dubbo 协议调用使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {

    /** 参数键，取值为 {@code "shareconnections"}。 */
    String SHARE_CONNECTIONS_KEY = "shareconnections";

    /**
     * By default, a consumer JVM instance and a provider JVM instance share a long TCP connection (except when connections are set),
     * which can set the number of long TCP connections shared to avoid the bottleneck of sharing a single long TCP connection.
     */
    String DEFAULT_SHARE_CONNECTIONS = "1";

    /** 参数键，取值为 {@code "decode.in.io"}。 */
    String DECODE_IN_IO_THREAD_KEY = "decode.in.io";

    boolean DEFAULT_DECODE_IN_IO_THREAD = false;

    /**
     * 参数键，取值为 {@code "callback.service.instid"}。
     *
     * callback inst id
     */
    String CALLBACK_SERVICE_KEY = "callback.service.instid";

    /** 参数键，取值为 {@code "callback.service.proxy"}。 */
    String CALLBACK_SERVICE_PROXY_KEY = "callback.service.proxy";

    /** 字符串常量，取值为 {@code "is_callback_service"}。 */
    String IS_CALLBACK_SERVICE = "is_callback_service";

    /**
     * 参数键，取值为 {@code "channel.callback.invokers.key"}。
     *
     * Invokers in channel's callback
     */
    String CHANNEL_CALLBACK_KEY = "channel.callback.invokers.key";

    /**
     * 参数键，取值为 {@code "lazyclient_request_with_warning"}。
     *
     * when this warning rises from invocation, program probably have a bug.
     */
    String LAZY_REQUEST_WITH_WARNING_KEY = "lazyclient_request_with_warning";

    boolean DEFAULT_LAZY_REQUEST_WITH_WARNING = false;

    /** 参数键，取值为 {@code "onconnect"}。 */
    String ON_CONNECT_KEY = "onconnect";

    /** 参数键，取值为 {@code "ondisconnect"}。 */
    String ON_DISCONNECT_KEY = "ondisconnect";

    /** 字符串常量，取值为 {@code "async-method-info"}。 */
    String ASYNC_METHOD_INFO = "async-method-info";
}
