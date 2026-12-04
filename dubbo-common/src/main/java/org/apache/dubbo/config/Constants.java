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
package org.apache.dubbo.config;

import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.ACCEPT_FOREIGN_IP_WHITELIST_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_ENABLE_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_HOST_COMPATIBLE;
import static org.apache.dubbo.common.constants.QosConstants.QOS_PORT_COMPATIBLE;
import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_TYPE_KEY;

/**
 * Dubbo 配置使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {

    /** 参数键，取值为 {@code "status"}。 */
    String STATUS_KEY = "status";

    /** 参数键，取值为 {@code "contextpath"}。 */
    String CONTEXTPATH_KEY = "contextpath";

    /** 参数键，取值为 {@code "listener"}。 */
    String LISTENER_KEY = "listener";

    /** 参数键，取值为 {@code "layer"}。 */
    String LAYER_KEY = "layer";

    // General

    /**
     * 字符串常量，取值为 {@code "id"}。
     *
     * Config id
     */
    String ID = "id";

    /**
     * 字符串常量，取值为 {@code "name"}。
     *
     * Application name;
     */
    String NAME = "name";

    /**
     * 字符串常量，取值为 {@code "owner"}。
     *
     * Application owner name;
     */
    String OWNER = "owner";

    /**
     * 字符串常量，取值为 {@code "organization"}。
     *
     * Running application organization name.
     */
    String ORGANIZATION = "organization";

    /**
     * 字符串常量，取值为 {@code "architecture"}。
     *
     * Application architecture name.
     */
    String ARCHITECTURE = "architecture";

    /**
     * 字符串常量，取值为 {@code "environment"}。
     *
     * Environment name
     */
    String ENVIRONMENT = "environment";

    /**
     * 字符串常量，取值为 {@code "test"}。
     *
     * Test environment key.
     */
    String TEST_ENVIRONMENT = "test";

    /**
     * 字符串常量，取值为 {@code "develop"}。
     *
     * Development environment key.
     */
    String DEVELOPMENT_ENVIRONMENT = "develop";

    /**
     * 字符串常量，取值为 {@code "product"}。
     *
     * Production environment key.
     */
    String PRODUCTION_ENVIRONMENT = "product";

    /** 参数键，取值为 {@code "config-file"}。 */
    String CONFIG_CONFIGFILE_KEY = "config-file";

    /** 参数键，取值为 {@code "highest-priority"}。 */
    String CONFIG_ENABLE_KEY = "highest-priority";

    /** 参数键，取值为 {@code "app-config-file"}。 */
    String CONFIG_APP_CONFIGFILE_KEY = "app-config-file";

    /** 字符串常量，取值为 {@code "multicast"}。 */
    String MULTICAST = "multicast";

    /** 字符串常量，取值为 {@code "DUBBO_PORT_TO_REGISTRY"}。 */
    String DUBBO_PORT_TO_REGISTRY = "DUBBO_PORT_TO_REGISTRY";

    /** 字符串常量，取值为 {@code "DUBBO_PORT_TO_BIND"}。 */
    String DUBBO_PORT_TO_BIND = "DUBBO_PORT_TO_BIND";

    /** 字符串常量，取值为 {@code "none"}。 */
    String SCOPE_NONE = "none";

    /** 参数键，取值为 {@code "oninvoke.method"}。 */
    String ON_INVOKE_METHOD_PARAMETER_KEY = "oninvoke.method";

    /** 参数键，取值为 {@code "onreturn.method"}。 */
    String ON_RETURN_METHOD_PARAMETER_KEY = "onreturn.method";

    /** 参数键，取值为 {@code "onthrow.method"}。 */
    String ON_THROW_METHOD_PARAMETER_KEY = "onthrow.method";

    /** 参数键，取值为 {@code "oninvoke.instance"}。 */
    String ON_INVOKE_INSTANCE_PARAMETER_KEY = "oninvoke.instance";

    /** 参数键，取值为 {@code "onreturn.instance"}。 */
    String ON_RETURN_INSTANCE_PARAMETER_KEY = "onreturn.instance";

    /** 参数键，取值为 {@code "onthrow.instance"}。 */
    String ON_THROW_INSTANCE_PARAMETER_KEY = "onthrow.instance";

    /** 参数键，取值为 {@code "oninvoke-method"}。 */
    String ON_INVOKE_METHOD_ATTRIBUTE_KEY = "oninvoke-method";

    /** 参数键，取值为 {@code "onreturn-method"}。 */
    String ON_RETURN_METHOD_ATTRIBUTE_KEY = "onreturn-method";

    /** 参数键，取值为 {@code "onthrow-method"}。 */
    String ON_THROW_METHOD_ATTRIBUTE_KEY = "onthrow-method";

    /** 参数键，取值为 {@code "oninvoke-instance"}。 */
    String ON_INVOKE_INSTANCE_ATTRIBUTE_KEY = "oninvoke-instance";

    /** 参数键，取值为 {@code "onreturn-instance"}。 */
    String ON_RETURN_INSTANCE_ATTRIBUTE_KEY = "onreturn-instance";

    /** 参数键，取值为 {@code "onthrow-instance"}。 */
    String ON_THROW_INSTANCE_ATTRIBUTE_KEY = "onthrow-instance";

    // FIXME: is this still useful?
    /** 参数键，取值为 {@code "shutdown.timeout"}。 */
    String SHUTDOWN_TIMEOUT_KEY = "shutdown.timeout";

    /** 字符串常量，取值为 {@code "dubbo.protocols."}。 */
    String PROTOCOLS_SUFFIX = "dubbo.protocols.";

    /** 字符串常量，取值为 {@code "dubbo.registries."}。 */
    String REGISTRIES_SUFFIX = "dubbo.registries.";

    /** 字符串常量，取值为 {@code "zookeeper"}。 */
    String ZOOKEEPER_PROTOCOL = "zookeeper";

    /** 参数键，取值为 {@code "register"}。 */
    String REGISTER_KEY = "register";

    /** 参数键，取值为 {@code "serialize.multiple"}。 */
    String MULTI_SERIALIZATION_KEY = "serialize.multiple";

    String[] DOT_COMPATIBLE_KEYS = new String[] {
        QOS_ENABLE_COMPATIBLE,
        QOS_HOST_COMPATIBLE,
        QOS_PORT_COMPATIBLE,
        ACCEPT_FOREIGN_IP_COMPATIBLE,
        ACCEPT_FOREIGN_IP_WHITELIST_COMPATIBLE,
        REGISTRY_TYPE_KEY
    };

    /** 字符串常量，取值为 {@code "ignoreCheckKeys"}。 */
    String IGNORE_CHECK_KEYS = "ignoreCheckKeys";

    /** 字符串常量，取值为 {@code "parameters"}。 */
    String PARAMETERS = "parameters";

    /** 字符串常量，取值为 {@code "DubboServerHandler"}。 */
    String SERVER_THREAD_POOL_NAME = "DubboServerHandler";

    String SERVER_THREAD_POOL_PREFIX = SERVER_THREAD_POOL_NAME + "-";

    /** 字符串常量，取值为 {@code "DubboClientHandler"}。 */
    String CLIENT_THREAD_POOL_NAME = "DubboClientHandler";

    String CLIENT_THREAD_POOL_PREFIX = CLIENT_THREAD_POOL_NAME + "-";

    /** 字符串常量，取值为 {@code "rest"}。 */
    String REST_PROTOCOL = "rest";

    /** 字符串常量，取值为 {@code "jdk"}。 */
    String DEFAULT_NATIVE_COMPILER = "jdk";

    /** 字符串常量，取值为 {@code "jdk"}。 */
    String DEFAULT_NATIVE_PROXY = "jdk";

    /** 字符串常量，取值为 {@code "DEFAULT_DUBBO_APP"}。 */
    String DEFAULT_APP_NAME = "DEFAULT_DUBBO_APP";
}
