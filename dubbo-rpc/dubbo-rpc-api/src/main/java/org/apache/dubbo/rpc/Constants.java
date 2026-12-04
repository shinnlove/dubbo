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
package org.apache.dubbo.rpc;

/**
 * RPC 调用使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {
    /** 参数键，取值为 {@code "local"}。 */
    String LOCAL_KEY = "local";

    /** 参数键，取值为 {@code "stub"}。 */
    String STUB_KEY = "stub";

    /** 参数键，取值为 {@code "mock"}。 */
    String MOCK_KEY = "mock";

    /** 参数键，取值为 {@code "deprecated"}。 */
    String DEPRECATED_KEY = "deprecated";

    String $ECHO = "$echo";
    String $ECHO_PARAMETER_DESC = "Ljava/lang/Object;";

    /** 字符串常量，取值为 {@code "return "}。 */
    String RETURN_PREFIX = "return ";

    /** 字符串常量，取值为 {@code "throw"}。 */
    String THROW_PREFIX = "throw";

    /** 字符串常量，取值为 {@code "fail:"}。 */
    String FAIL_PREFIX = "fail:";

    /** 字符串常量，取值为 {@code "force:"}。 */
    String FORCE_PREFIX = "force:";

    /** 参数键，取值为 {@code "merger"}。 */
    String MERGER_KEY = "merger";

    /** 参数键，取值为 {@code "isserver"}。 */
    String IS_SERVER_KEY = "isserver";

    /** 字符串常量，取值为 {@code "dubbo.force.tag"}。 */
    String FORCE_USE_TAG = "dubbo.force.tag";

    /** 参数键，取值为 {@code "tps"}。 */
    String TPS_LIMIT_RATE_KEY = "tps";

    /** 参数键，取值为 {@code "tps.interval"}。 */
    String TPS_LIMIT_INTERVAL_KEY = "tps.interval";

    /** {@code DEFAULT_TPS_LIMIT_INTERVAL}的取值为 {@code 60 * 1000}。 */
    long DEFAULT_TPS_LIMIT_INTERVAL = 60 * 1000;

    /** 参数键，取值为 {@code "invocationid.autoattach"}。 */
    String AUTO_ATTACH_INVOCATIONID_KEY = "invocationid.autoattach";

    boolean DEFAULT_STUB_EVENT = false;

    /** 参数键，取值为 {@code "dubbo.stub.event.methods"}。 */
    String STUB_EVENT_METHODS_KEY = "dubbo.stub.event.methods";

    /** 参数键，取值为 {@code "dubbo.rpc.tri.compressor"}。 */
    String COMPRESSOR_KEY = "dubbo.rpc.tri.compressor";

    /** 参数键，取值为 {@code "proxy"}。 */
    String PROXY_KEY = "proxy";

    /** 参数键，取值为 {@code "executes"}。 */
    String EXECUTES_KEY = "executes";

    /** 参数键，取值为 {@code "accesslog"}。 */
    String ACCESS_LOG_KEY = "accesslog";

    /** 参数键，取值为 {@code "accesslog.fixed.path"}。 */
    String ACCESS_LOG_FIXED_PATH_KEY = "accesslog.fixed.path";

    /** 参数键，取值为 {@code "actives"}。 */
    String ACTIVES_KEY = "actives";

    /** 参数键，取值为 {@code "id"}。 */
    String ID_KEY = "id";

    /** 参数键，取值为 {@code "async"}。 */
    String ASYNC_KEY = "async";

    /** 参数键，取值为 {@code "return"}。 */
    String RETURN_KEY = "return";

    /** 参数键，取值为 {@code "token"}。 */
    String TOKEN_KEY = "token";

    /** 参数键，取值为 {@code "auth"}。 */
    String AUTH_KEY = "auth";

    /** 参数键，取值为 {@code "authenticator"}。 */
    String AUTHENTICATOR_KEY = "authenticator";

    /** 字符串常量，取值为 {@code "interface"}。 */
    String INTERFACE = "interface";

    /** 字符串常量，取值为 {@code "interfaces"}。 */
    String INTERFACES = "interfaces";

    /** 参数键，取值为 {@code "generic"}。 */
    String GENERIC_KEY = "generic";

    /** 字符串常量，取值为 {@code "injvm"}。 */
    String LOCAL_PROTOCOL = "injvm";

    /** 字符串常量，取值为 {@code "netty"}。 */
    String DEFAULT_REMOTING_SERVER = "netty";

    /** 参数键，取值为 {@code "scope"}。 */
    String SCOPE_KEY = "scope";

    /** 字符串常量，取值为 {@code "local"}。 */
    String SCOPE_LOCAL = "local";

    /** 字符串常量，取值为 {@code "remote"}。 */
    String SCOPE_REMOTE = "remote";

    /** 参数键，取值为 {@code "input"}。 */
    String INPUT_KEY = "input";

    /** 参数键，取值为 {@code "output"}。 */
    String OUTPUT_KEY = "output";

    /** 字符串常量，取值为 {@code "consumerModel"}。 */
    String CONSUMER_MODEL = "consumerModel";

    /** 字符串常量，取值为 {@code "methodModel"}。 */
    String METHOD_MODEL = "methodModel";

    /** 参数键，取值为 {@code "invocation"}。 */
    String INVOCATION_KEY = "invocation";

    /** 参数键，取值为 {@code "serialization_id"}。 */
    String SERIALIZATION_ID_KEY = "serialization_id";

    /** 参数键，取值为 {@code "http3"}。 */
    String HTTP3_KEY = "http3";

    /** 参数键，取值为 {@code "dubbo.rpc.tri.support-no-lower-header"}。 */
    String H2_SETTINGS_SUPPORT_NO_LOWER_HEADER_KEY = "dubbo.rpc.tri.support-no-lower-header";

    /** 参数键，取值为 {@code "dubbo.rpc.tri.ignore-1.0.0-version"}。 */
    String H2_SETTINGS_IGNORE_1_0_0_KEY = "dubbo.rpc.tri.ignore-1.0.0-version";

    /** 参数键，取值为 {@code "dubbo.rpc.tri.resolve-fallback-to-default"}。 */
    String H2_SETTINGS_RESOLVE_FALLBACK_TO_DEFAULT_KEY = "dubbo.rpc.tri.resolve-fallback-to-default";

    /** 字符串常量，取值为 {@code "dubbo.tri.builtin.service.init"}。 */
    String H2_SETTINGS_BUILTIN_SERVICE_INIT = "dubbo.tri.builtin.service.init";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.json-framework"}。 */
    String H2_SETTINGS_JSON_FRAMEWORK_NAME = "dubbo.protocol.triple.rest.json-framework";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.max-message-size"}。 */
    String H2_SETTINGS_MAX_MESSAGE_SIZE = "dubbo.protocol.triple.max-message-size";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.disallowed-content-types"}。 */
    String H2_SETTINGS_DISALLOWED_CONTENT_TYPES = "dubbo.protocol.triple.rest.disallowed-content-types";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.openapi"}。 */
    String H2_SETTINGS_OPENAPI_PREFIX = "dubbo.protocol.triple.rest.openapi";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.verbose"}。 */
    String H2_SETTINGS_VERBOSE_ENABLED = "dubbo.protocol.triple.verbose";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.enabled"}。 */
    String H2_SETTINGS_REST_ENABLED = "dubbo.protocol.triple.rest.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.rest.openapi.enabled"}。 */
    String H2_SETTINGS_OPENAPI_ENABLED = "dubbo.protocol.triple.rest.openapi.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.servlet.enabled"}。 */
    String H2_SETTINGS_SERVLET_ENABLED = "dubbo.protocol.triple.servlet.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.http3.enabled"}。 */
    String H3_SETTINGS_HTTP3_ENABLED = "dubbo.protocol.triple.http3.enabled";

    /** 字符串常量，取值为 {@code "dubbo.protocol.triple.http3.negotiation"}。 */
    String H3_SETTINGS_HTTP3_NEGOTIATION = "dubbo.protocol.triple.http3.negotiation";

    /** 参数键，取值为 {@code "lb_adaptive"}。 */
    String ADAPTIVE_LOADBALANCE_ATTACHMENT_KEY = "lb_adaptive";

    /** 字符串常量，取值为 {@code "adaptive_startTime"}。 */
    String ADAPTIVE_LOADBALANCE_START_TIME = "adaptive_startTime";
}
