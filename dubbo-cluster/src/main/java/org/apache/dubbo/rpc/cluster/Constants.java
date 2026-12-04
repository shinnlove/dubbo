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
package org.apache.dubbo.rpc.cluster;

/**
 * 消费端集群调用使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {

    /** 参数键，取值为 {@code "failbacktasks"}。 */
    String FAIL_BACK_TASKS_KEY = "failbacktasks";

    int DEFAULT_FAILBACK_TASKS = 100;

    int DEFAULT_FORKS = 2;

    /** 参数键，取值为 {@code "weight"}。 */
    String WEIGHT_KEY = "weight";

    /** 默认权重的取值为 {@code 100}。 */
    int DEFAULT_WEIGHT = 100;

    /** 字符串常量，取值为 {@code "mock"}。 */
    String MOCK_PROTOCOL = "mock";

    /** 参数键，取值为 {@code "force"}。 */
    String FORCE_KEY = "force";

    /** 参数键，取值为 {@code "rawRule"}。 */
    String RAW_RULE_KEY = "rawRule";

    /** 参数键，取值为 {@code "valid"}。 */
    String VALID_KEY = "valid";

    /** 参数键，取值为 {@code "enabled"}。 */
    String ENABLED_KEY = "enabled";

    /** 参数键，取值为 {@code "dynamic"}。 */
    String DYNAMIC_KEY = "dynamic";

    /** 参数键，取值为 {@code "scope"}。 */
    String SCOPE_KEY = "scope";

    /** 参数键，取值为 {@code "key"}。 */
    String KEY_KEY = "key";

    /** 参数键，取值为 {@code "conditions"}。 */
    String CONDITIONS_KEY = "conditions";

    /** 参数键，取值为 {@code "affinityAware"}。 */
    String AFFINITY_KEY = "affinityAware";

    /** 参数键，取值为 {@code "tags"}。 */
    String TAGS_KEY = "tags";

    /**
     * 参数键，取值为 {@code "cluster.availablecheck"}。
     *
     * To decide whether to exclude unavailable invoker from the cluster
     */
    String CLUSTER_AVAILABLE_CHECK_KEY = "cluster.availablecheck";

    /**
     * The default value of cluster.availablecheck
     *
     * @see #CLUSTER_AVAILABLE_CHECK_KEY
     */
    boolean DEFAULT_CLUSTER_AVAILABLE_CHECK = true;

    /**
     * 参数键，取值为 {@code "sticky"}。
     *
     * To decide whether to enable sticky strategy for cluster
     */
    String CLUSTER_STICKY_KEY = "sticky";

    /**
     * The default value of sticky
     *
     * @see #CLUSTER_STICKY_KEY
     */
    boolean DEFAULT_CLUSTER_STICKY = false;

    /**
     * 字符串常量，取值为 {@code "invocation.need.mock"}。
     *
     * When this attribute appears in invocation's attachment, mock invoker will be used
     */
    String INVOCATION_NEED_MOCK = "invocation.need.mock";

    /**
     * 字符串常量，取值为 {@code "clean"}。
     *
     * when ROUTER_KEY's value is set to ROUTER_TYPE_CLEAR, RegistryDirectory will clean all current routers
     */
    String ROUTER_TYPE_CLEAR = "clean";

    /** 参数键，取值为 {@code "javascript"}。 */
    String DEFAULT_SCRIPT_TYPE_KEY = "javascript";

    /** 参数键，取值为 {@code "priority"}。 */
    String PRIORITY_KEY = "priority";

    /** 参数键，取值为 {@code "rule"}。 */
    String RULE_KEY = "rule";

    /** 参数键，取值为 {@code "type"}。 */
    String TYPE_KEY = "type";

    /** 参数键，取值为 {@code "runtime"}。 */
    String RUNTIME_KEY = "runtime";

    /** 参数键，取值为 {@code "warmup"}。 */
    String WARMUP_KEY = "warmup";

    int DEFAULT_WARMUP = 10 * 60 * 1000;

    /** 参数键，取值为 {@code "configVersion"}。 */
    String CONFIG_VERSION_KEY = "configVersion";

    /** 参数键，取值为 {@code "providerAddresses"}。 */
    String OVERRIDE_PROVIDERS_KEY = "providerAddresses";

    /**
     * 参数键，取值为 {@code "router"}。
     *
     * key for router type, for e.g., "script"/"file",  corresponding to ScriptRouterFactory.NAME, FileRouterFactory.NAME
     */
    String ROUTER_KEY = "router";

    /**
     * 参数键，取值为 {@code "refer"}。
     *
     * The key name for reference URL in register center
     */
    String REFER_KEY = "refer";

    /** 参数键，取值为 {@code "attribute"}。 */
    String ATTRIBUTE_KEY = "attribute";

    /**
     * 参数键，取值为 {@code "export"}。
     *
     * The key name for export URL in register center
     */
    String EXPORT_KEY = "export";

    /** 参数键，取值为 {@code "peer"}。 */
    String PEER_KEY = "peer";

    /** 参数键，取值为 {@code "CONSUMER_URL"}。 */
    String CONSUMER_URL_KEY = "CONSUMER_URL";

    /**
     * 字符串常量，取值为 {@code "arguments"}。
     *
     * prefix of arguments router key
     */
    String ARGUMENTS = "arguments";

    /** 字符串常量，取值为 {@code "need-reexport"}。 */
    String NEED_REEXPORT = "need-reexport";

    /**
     * 字符串常量，取值为 {@code "shortestResponseSlidePeriod"}。
     *
     * The key of shortestResponseSlidePeriod
     */
    String SHORTEST_RESPONSE_SLIDE_PERIOD = "shortestResponseSlidePeriod";

    /** 参数键，取值为 {@code "dubbo.router.should-fail-fast"}。 */
    String SHOULD_FAIL_FAST_KEY = "dubbo.router.should-fail-fast";

    /** 字符串常量，取值为 {@code "v2.7"}。 */
    String RULE_VERSION_V27 = "v2.7";

    /** 字符串常量，取值为 {@code "v3.0"}。 */
    String RULE_VERSION_V30 = "v3.0";

    /** 字符串常量，取值为 {@code "v3.1"}。 */
    String RULE_VERSION_V31 = "v3.1";

    /** 参数键，取值为 {@code "trafficDisable"}。 */
    public static final String TRAFFIC_DISABLE_KEY = "trafficDisable";

    /** 参数键，取值为 {@code "ratio"}。 */
    public static final String RATIO_KEY = "ratio";

    public static final int DefaultRouteRatio = 0;
    public static final int DefaultRouteConditionSubSetWeight = 100;

    /** 默认路由优先级。 */
    public static final int DefaultRoutePriority = 0;

    public static final double DefaultAffinityRatio = 0;
}
