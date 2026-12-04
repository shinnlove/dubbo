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
package org.apache.dubbo.common.constants;

/**
 * 框架常量使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface RegistryConstants {

    /** 参数键，取值为 {@code "registry"}。 */
    String REGISTRY_KEY = "registry";

    /** 参数键，取值为 {@code "REGISTRY_CLUSTER"}。 */
    String REGISTRY_CLUSTER_KEY = "REGISTRY_CLUSTER";

    /** 参数键，取值为 {@code "registry-cluster-type"}。 */
    String REGISTRY_CLUSTER_TYPE_KEY = "registry-cluster-type";

    /** 字符串常量，取值为 {@code "registry"}。 */
    String REGISTRY_PROTOCOL = "registry";

    /** 参数键，取值为 {@code "dynamic"}。 */
    String DYNAMIC_KEY = "dynamic";

    /** 参数键，取值为 {@code "category"}。 */
    String CATEGORY_KEY = "category";

    /** 字符串常量，取值为 {@code "providers"}。 */
    String PROVIDERS_CATEGORY = "providers";

    /** 字符串常量，取值为 {@code "consumers"}。 */
    String CONSUMERS_CATEGORY = "consumers";

    /** 字符串常量，取值为 {@code "routers"}。 */
    String ROUTERS_CATEGORY = "routers";

    /** 字符串常量，取值为 {@code "dynamicrouters"}。 */
    String DYNAMIC_ROUTERS_CATEGORY = "dynamicrouters";

    String DEFAULT_CATEGORY = PROVIDERS_CATEGORY;

    /** 字符串常量，取值为 {@code "configurators"}。 */
    String CONFIGURATORS_CATEGORY = "configurators";

    String ALL_CATEGORIES = "providers,configurators,routers";

    /** 字符串常量，取值为 {@code "dynamicconfigurators"}。 */
    String DYNAMIC_CONFIGURATORS_CATEGORY = "dynamicconfigurators";

    /** 字符串常量，取值为 {@code "appdynamicconfigurators"}。 */
    String APP_DYNAMIC_CONFIGURATORS_CATEGORY = "appdynamicconfigurators";

    String ROUTERS_SUFFIX = ".routers";

    /** 字符串常量，取值为 {@code "empty"}。 */
    String EMPTY_PROTOCOL = "empty";

    /** 字符串常量，取值为 {@code "route"}。 */
    String ROUTE_PROTOCOL = "route";

    /** 字符串常量，取值为 {@code "script"}。 */
    String ROUTE_SCRIPT_PROTOCOL = "script";

    /** 字符串常量，取值为 {@code "override"}。 */
    String OVERRIDE_PROTOCOL = "override";

    /** 参数键，取值为 {@code "compatible_config"}。 */
    String COMPATIBLE_CONFIG_KEY = "compatible_config";

    /** 参数键，取值为 {@code "register-mode"}。 */
    String REGISTER_MODE_KEY = "register-mode";

    /** 参数键，取值为 {@code "dubbo.application.register-mode"}。 */
    String DUBBO_REGISTER_MODE_DEFAULT_KEY = "dubbo.application.register-mode";

    /** 参数键，取值为 {@code "dubbo.application.publish-interface"}。 */
    String DUBBO_PUBLISH_INTERFACE_DEFAULT_KEY = "dubbo.application.publish-interface";

    /** 参数键，取值为 {@code "dubbo.application.publish-instance"}。 */
    String DUBBO_PUBLISH_INSTANCE_DEFAULT_KEY = "dubbo.application.publish-instance";

    /** 字符串常量，取值为 {@code "interface"}。 */
    String DEFAULT_REGISTER_MODE_INTERFACE = "interface";

    /** 字符串常量，取值为 {@code "instance"}。 */
    String DEFAULT_REGISTER_MODE_INSTANCE = "instance";

    /** 字符串常量，取值为 {@code "all"}。 */
    String DEFAULT_REGISTER_MODE_ALL = "all";

    /**
     * 参数键，取值为 {@code "registry-type"}。
     *
     * The parameter key of Dubbo Registry type
     *
     * @since 2.7.5
     */
    String REGISTRY_TYPE_KEY = "registry-type";

    /**
     * 字符串常量，取值为 {@code "service"}。
     *
     * The parameter value of Service-Oriented Registry type
     *
     * @since 2.7.5
     */
    String SERVICE_REGISTRY_TYPE = "service";

    /**
     * 字符串常量，取值为 {@code "service-discovery-registry"}。
     *
     * The protocol for Service Discovery
     *
     * @since 2.7.5
     */
    String SERVICE_REGISTRY_PROTOCOL = "service-discovery-registry";

    /**
     * 参数键，取值为 {@code "subscribed-services"}。
     *
     * Specify registry level services consumer needs to subscribe to, multiple values should be separated using ",".
     */
    String SUBSCRIBED_SERVICE_NAMES_KEY = "subscribed-services";

    /** 字符串常量，取值为 {@code "provided-by"}。 */
    String PROVIDED_BY = "provided-by";

    /**
     * 字符串常量，取值为 {@code "provider-port"}。
     *
     * The provider tri port
     *
     * @since 3.1.0
     */
    String PROVIDER_PORT = "provider-port";

    /**
     * 字符串常量，取值为 {@code "provider-namespace"}。
     *
     * provider namespace
     *
     * @since 3.1.1
     */
    String PROVIDER_NAMESPACE = "provider-namespace";

    /**
     * 参数键，取值为 {@code "instances-request-size"}。
     *
     * The request size of service instances
     *
     * @since 2.7.5
     */
    String INSTANCES_REQUEST_SIZE_KEY = "instances-request-size";

    /**
     * 默认实例集合请求大小的取值为 {@code 100}。
     *
     * The default request size of service instances
     */
    int DEFAULT_INSTANCES_REQUEST_SIZE = 100;

    /** 参数键，取值为 {@code "accepts"}。 */
    String ACCEPTS_KEY = "accepts";

    /** 字符串常量，取值为 {@code "registry_zone"}。 */
    String REGISTRY_ZONE = "registry_zone";

    /** 字符串常量，取值为 {@code "registry_zone_force"}。 */
    String REGISTRY_ZONE_FORCE = "registry_zone_force";

    /** 参数键，取值为 {@code "zone"}。 */
    String ZONE_KEY = "zone";

    /** 字符串常量，取值为 {@code "org.apache.dubbo.registry.RegistryService"}。 */
    String REGISTRY_SERVICE_REFERENCE_PATH = "org.apache.dubbo.registry.RegistryService";

    /** 字符串常量，取值为 {@code "INIT"}。 */
    String INIT = "INIT";

    float DEFAULT_HASHMAP_LOAD_FACTOR = 0.75f;

    /** 参数键，取值为 {@code "enable-empty-protection"}。 */
    String ENABLE_EMPTY_PROTECTION_KEY = "enable-empty-protection";

    boolean DEFAULT_ENABLE_EMPTY_PROTECTION = false;

    /** 参数键，取值为 {@code "register-consumer-url"}。 */
    String REGISTER_CONSUMER_URL_KEY = "register-consumer-url";

    /** 字符串常量，取值为 {@code "registry-protocol-type"}。 */
    String REGISTRY_PROTOCOL_TYPE = "registry-protocol-type";

    /**
     * 字符串常量，取值为 {@code "nacos.register-compatible"}。
     *
     * export noting suffix servicename
     * by default, dubbo export servicename is "${interface}:${version}:", this servicename with ':' suffix
     * for compatible, we should export noting suffix servicename, eg: ${interface}:${version}
     */
    String NACOS_REGISTER_COMPATIBLE = "nacos.register-compatible";
}
