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
package org.apache.dubbo.registry;

/**
 * 服务注册与发现使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {
    /** 参数键，取值为 {@code "register.ip"}。 */
    String REGISTER_IP_KEY = "register.ip";

    /** 参数键，取值为 {@code "register"}。 */
    String REGISTER_KEY = "register";

    /** 参数键，取值为 {@code "subscribe"}。 */
    String SUBSCRIBE_KEY = "subscribe";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DEFAULT_REGISTRY = "dubbo";

    /** 字符串常量，取值为 {@code "register"}。 */
    String REGISTER = "register";

    /** 字符串常量，取值为 {@code "unregister"}。 */
    String UNREGISTER = "unregister";

    /** 字符串常量，取值为 {@code "subscribe"}。 */
    String SUBSCRIBE = "subscribe";

    /** 字符串常量，取值为 {@code "unsubscribe"}。 */
    String UNSUBSCRIBE = "unsubscribe";

    String CONFIGURATORS_SUFFIX = ".configurators";

    /** 字符串常量，取值为 {@code "admin"}。 */
    String ADMIN_PROTOCOL = "admin";

    /** 字符串常量，取值为 {@code "provider"}。 */
    String PROVIDER_PROTOCOL = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    String CONSUMER_PROTOCOL = "consumer";

    /** 字符串常量，取值为 {@code "script"}。 */
    String SCRIPT_PROTOCOL = "script";

    /** 字符串常量，取值为 {@code "condition"}。 */
    String CONDITION_PROTOCOL = "condition";

    /** 字符串常量，取值为 {@code "trace"}。 */
    String TRACE_PROTOCOL = "trace";

    /**
     * 参数键，取值为 {@code "simplified"}。
     *
     * simple the registry for provider.
     *
     * @since 2.7.0
     */
    String SIMPLIFIED_KEY = "simplified";

    /**
     * 参数键，取值为 {@code "save.file"}。
     *
     * To decide whether register center saves file synchronously, the default value is asynchronously
     */
    String REGISTRY_FILESAVE_SYNC_KEY = "save.file";

    /**
     * 参数键，取值为 {@code "reconnect.period"}。
     *
     * Reconnection period in milliseconds for register center
     */
    String REGISTRY_RECONNECT_PERIOD_KEY = "reconnect.period";

    /** {@code DEFAULT_SESSION_TIMEOUT}的取值为 {@code 60 * 1000}。 */
    int DEFAULT_SESSION_TIMEOUT = 60 * 1000;

    /**
     * Default value for the times of retry: -1 (forever)
     */
    int DEFAULT_REGISTRY_RETRY_TIMES = -1;

    int DEFAULT_REGISTRY_RECONNECT_PERIOD = 3 * 1000;

    /**
     * Default value for the period of retry interval in milliseconds: 5000
     */
    int DEFAULT_REGISTRY_RETRY_PERIOD = 5 * 1000;

    /**
     * 参数键，取值为 {@code "retry.times"}。
     *
     * Most retry times
     */
    String REGISTRY_RETRY_TIMES_KEY = "retry.times";

    /**
     * 参数键，取值为 {@code "retry.period"}。
     *
     * Period of registry center's retry interval
     */
    String REGISTRY_RETRY_PERIOD_KEY = "retry.period";

    /** 参数键，取值为 {@code "session"}。 */
    String SESSION_TIMEOUT_KEY = "session";

    /**
     * 参数键，取值为 {@code "echoPollingCycle"}。
     *
     * To decide the frequency of checking Distributed Service Discovery Registry callback hook (in ms)
     */
    String ECHO_POLLING_CYCLE_KEY = "echoPollingCycle";

    /**
     * Default value for check frequency: 60000 (ms)
     */
    int DEFAULT_ECHO_POLLING_CYCLE = 60000;

    /** 参数键，取值为 {@code "migration.step"}。 */
    String MIGRATION_STEP_KEY = "migration.step";

    /** 参数键，取值为 {@code "migration.delay"}。 */
    String MIGRATION_DELAY_KEY = "migration.delay";

    /** 参数键，取值为 {@code "migration.force"}。 */
    String MIGRATION_FORCE_KEY = "migration.force";

    /** 参数键，取值为 {@code "migration.promotion"}。 */
    String MIGRATION_PROMOTION_KEY = "migration.promotion";

    /** 参数键，取值为 {@code "migration.threshold"}。 */
    String MIGRATION_THRESHOLD_KEY = "migration.threshold";

    /** 字符串常量，取值为 {@code "enable-26x-configuration-listen"}。 */
    String ENABLE_26X_CONFIGURATION_LISTEN = "enable-26x-configuration-listen";

    /** 字符串常量，取值为 {@code "enable-configuration-listen"}。 */
    String ENABLE_CONFIGURATION_LISTEN = "enable-configuration-listen";

    /**
     * 参数键，取值为 {@code "key"}。
     *
     * MIGRATION_RULE_XXX from remote configuration
     */
    String MIGRATION_RULE_KEY = "key";

    /** 参数键，取值为 {@code "step"}。 */
    String MIGRATION_RULE_STEP_KEY = "step";

    /** 参数键，取值为 {@code "threshold"}。 */
    String MIGRATION_RULE_THRESHOLD_KEY = "threshold";

    /** 参数键，取值为 {@code "proportion"}。 */
    String MIGRATION_RULE_PROPORTION_KEY = "proportion";

    /** 参数键，取值为 {@code "delay"}。 */
    String MIGRATION_RULE_DELAY_KEY = "delay";

    /** 参数键，取值为 {@code "force"}。 */
    String MIGRATION_RULE_FORCE_KEY = "force";

    /** 参数键，取值为 {@code "interfaces"}。 */
    String MIGRATION_RULE_INTERFACES_KEY = "interfaces";

    /** 参数键，取值为 {@code "applications"}。 */
    String MIGRATION_RULE_APPLICATIONS_KEY = "applications";

    /** 字符串常量，取值为 {@code "user.home"}。 */
    String USER_HOME = "user.home";

    String DUBBO_REGISTRY = "/.dubbo/dubbo-registry-";

    String CACHE = ".cache";

    int DEFAULT_CAS_RETRY_TIMES = 10;

    /** 参数键，取值为 {@code "dubbo.metadata-report.cas-retry-times"}。 */
    String CAS_RETRY_TIMES_KEY = "dubbo.metadata-report.cas-retry-times";

    int DEFAULT_CAS_RETRY_WAIT_TIME = 100;

    /** 参数键，取值为 {@code "dubbo.metadata-report.cas-retry-wait-time"}。 */
    String CAS_RETRY_WAIT_TIME_KEY = "dubbo.metadata-report.cas-retry-wait-time";
}
