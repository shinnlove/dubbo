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
package org.apache.dubbo.config.spring.reference;

/**
 * Spring 容器中的服务配置的接口。用于标记具备这一角色的对象。
 *
 * Attribute names of {@link org.apache.dubbo.config.annotation.DubboReference}
 * and {@link org.apache.dubbo.config.ReferenceConfig}
 */
public interface ReferenceAttributes {

    /** 字符串常量，取值为 {@code "id"}。 */
    String ID = "id";

    /** 字符串常量，取值为 {@code "interface"}。 */
    String INTERFACE = "interface";

    /** 字符串常量，取值为 {@code "interfaceName"}。 */
    String INTERFACE_NAME = "interfaceName";

    /** 字符串常量，取值为 {@code "interfaceClass"}。 */
    String INTERFACE_CLASS = "interfaceClass";

    /** 字符串常量，取值为 {@code "actualInterface"}。 */
    String ACTUAL_INTERFACE = "actualInterface";

    /** 字符串常量，取值为 {@code "generic"}。 */
    String GENERIC = "generic";

    /** 字符串常量，取值为 {@code "registry"}。 */
    String REGISTRY = "registry";

    /** 字符串常量，取值为 {@code "registries"}。 */
    String REGISTRIES = "registries";

    /** 字符串常量，取值为 {@code "registryIds"}。 */
    String REGISTRY_IDS = "registryIds";

    /** 字符串常量，取值为 {@code "group"}。 */
    String GROUP = "group";

    /** 字符串常量，取值为 {@code "version"}。 */
    String VERSION = "version";

    /** 字符串常量，取值为 {@code "arguments"}。 */
    String ARGUMENTS = "arguments";

    /** 字符串常量，取值为 {@code "methods"}。 */
    String METHODS = "methods";

    /** 字符串常量，取值为 {@code "parameters"}。 */
    String PARAMETERS = "parameters";

    /** 字符串常量，取值为 {@code "providedBy"}。 */
    String PROVIDED_BY = "providedBy";

    /** 字符串常量，取值为 {@code "providerPort"}。 */
    String PROVIDER_PORT = "providerPort";

    /** 字符串常量，取值为 {@code "url"}。 */
    String URL = "url";

    /** 字符串常量，取值为 {@code "client"}。 */
    String CLIENT = "client";

    //    /**
    //     * When enable, prefer to call local service in the same JVM if it's present, default value is true
    //     * @deprecated using scope="local" or scope="remote" instead
    //     */
    //    @Deprecated
    /** 字符串常量，取值为 {@code "injvm"}。 */
    String INJVM = "injvm";

    /** 字符串常量，取值为 {@code "check"}。 */
    String CHECK = "check";

    /** 字符串常量，取值为 {@code "init"}。 */
    String INIT = "init";

    /** 字符串常量，取值为 {@code "lazy"}。 */
    String LAZY = "lazy";

    /** 字符串常量，取值为 {@code "stubevent"}。 */
    String STUBEVENT = "stubevent";

    /** 字符串常量，取值为 {@code "reconnect"}。 */
    String RECONNECT = "reconnect";

    /** 字符串常量，取值为 {@code "sticky"}。 */
    String STICKY = "sticky";

    /** 字符串常量，取值为 {@code "proxy"}。 */
    String PROXY = "proxy";

    /** 字符串常量，取值为 {@code "stub"}。 */
    String STUB = "stub";

    /** 字符串常量，取值为 {@code "cluster"}。 */
    String CLUSTER = "cluster";

    /** 字符串常量，取值为 {@code "connections"}。 */
    String CONNECTIONS = "connections";

    /** 字符串常量，取值为 {@code "callbacks"}。 */
    String CALLBACKS = "callbacks";

    /** 字符串常量，取值为 {@code "onconnect"}。 */
    String ONCONNECT = "onconnect";

    /** 字符串常量，取值为 {@code "ondisconnect"}。 */
    String ONDISCONNECT = "ondisconnect";

    /** 字符串常量，取值为 {@code "owner"}。 */
    String OWNER = "owner";

    /** 字符串常量，取值为 {@code "layer"}。 */
    String LAYER = "layer";

    /** 字符串常量，取值为 {@code "retries"}。 */
    String RETRIES = "retries";

    /** 字符串常量，取值为 {@code "loadbalance"}。 */
    String LOAD_BALANCE = "loadbalance";

    /** 字符串常量，取值为 {@code "async"}。 */
    String ASYNC = "async";

    /** 字符串常量，取值为 {@code "actives"}。 */
    String ACTIVES = "actives";

    /** 字符串常量，取值为 {@code "sent"}。 */
    String SENT = "sent";

    /** 字符串常量，取值为 {@code "mock"}。 */
    String MOCK = "mock";

    /** 字符串常量，取值为 {@code "validation"}。 */
    String VALIDATION = "validation";

    /** 字符串常量，取值为 {@code "timeout"}。 */
    String TIMEOUT = "timeout";

    /** 字符串常量，取值为 {@code "cache"}。 */
    String CACHE = "cache";

    /** 字符串常量，取值为 {@code "filter"}。 */
    String FILTER = "filter";

    /** 字符串常量，取值为 {@code "listener"}。 */
    String LISTENER = "listener";

    /** 字符串常量，取值为 {@code "application"}。 */
    String APPLICATION = "application";

    /** 字符串常量，取值为 {@code "module"}。 */
    String MODULE = "module";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    String CONSUMER = "consumer";

    /** 字符串常量，取值为 {@code "monitor"}。 */
    String MONITOR = "monitor";

    /** 字符串常量，取值为 {@code "protocol"}。 */
    String PROTOCOL = "protocol";

    /** 字符串常量，取值为 {@code "tag"}。 */
    String TAG = "tag";

    /** 字符串常量，取值为 {@code "merger"}。 */
    String MERGER = "merger";

    /** 字符串常量，取值为 {@code "services"}。 */
    String SERVICES = "services";

    /** 字符串常量，取值为 {@code "scope"}。 */
    String SCOPE = "scope";
}
