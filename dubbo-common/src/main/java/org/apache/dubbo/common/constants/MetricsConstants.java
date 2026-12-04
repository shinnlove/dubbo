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
public interface MetricsConstants {

    /** 字符串常量，取值为 {@code "prometheus"}。 */
    String PROTOCOL_PROMETHEUS = "prometheus";

    /** 字符串常量，取值为 {@code "default"}。 */
    String PROTOCOL_DEFAULT = "default";

    /** 字符串常量，取值为 {@code "ip"}。 */
    String TAG_IP = "ip";

    /** 字符串常量，取值为 {@code "pid"}。 */
    String TAG_PID = "pid";

    /** 字符串常量，取值为 {@code "hostname"}。 */
    String TAG_HOSTNAME = "hostname";

    /** 字符串常量，取值为 {@code "application.name"}。 */
    String TAG_APPLICATION_NAME = "application.name";

    /** 字符串常量，取值为 {@code "application.module.id"}。 */
    String TAG_APPLICATION_MODULE = "application.module.id";

    /** 参数键，取值为 {@code "interface"}。 */
    String TAG_INTERFACE_KEY = "interface";

    /** 参数键，取值为 {@code "method"}。 */
    String TAG_METHOD_KEY = "method";

    /** 参数键，取值为 {@code "group"}。 */
    String TAG_GROUP_KEY = "group";

    /** 参数键，取值为 {@code "version"}。 */
    String TAG_VERSION_KEY = "version";

    /** 参数键，取值为 {@code "application.version"}。 */
    String TAG_APPLICATION_VERSION_KEY = "application.version";

    /** 参数键，取值为 {@code "key"}。 */
    String TAG_KEY_KEY = "key";

    /** 字符串常量，取值为 {@code "config.center"}。 */
    String TAG_CONFIG_CENTER = "config.center";

    /** 字符串常量，取值为 {@code "change.type"}。 */
    String TAG_CHANGE_TYPE = "change.type";

    /** 字符串常量，取值为 {@code "error"}。 */
    String TAG_ERROR_CODE = "error";

    /** 参数键，取值为 {@code "enable.jvm"}。 */
    String ENABLE_JVM_METRICS_KEY = "enable.jvm";

    /** 参数键，取值为 {@code "enable.collector.sync"}。 */
    String ENABLE_COLLECTOR_SYNC_KEY = "enable.collector.sync";

    /** 参数键，取值为 {@code "collector.sync.period"}。 */
    String COLLECTOR_SYNC_PERIOD_KEY = "collector.sync.period";

    /** 参数键，取值为 {@code "aggregation"}。 */
    String AGGREGATION_COLLECTOR_KEY = "aggregation";

    /** 参数键，取值为 {@code "aggregation.enabled"}。 */
    String AGGREGATION_ENABLED_KEY = "aggregation.enabled";

    /** 参数键，取值为 {@code "aggregation.bucket.num"}。 */
    String AGGREGATION_BUCKET_NUM_KEY = "aggregation.bucket.num";

    /** 参数键，取值为 {@code "aggregation.time.window.seconds"}。 */
    String AGGREGATION_TIME_WINDOW_SECONDS_KEY = "aggregation.time.window.seconds";

    /** 参数键，取值为 {@code "histogram.enabled"}。 */
    String HISTOGRAM_ENABLED_KEY = "histogram.enabled";

    /** 参数键，取值为 {@code "prometheus.exporter.enabled"}。 */
    String PROMETHEUS_EXPORTER_ENABLED_KEY = "prometheus.exporter.enabled";

    /** 参数键，取值为 {@code "prometheus.exporter.enable.http.service.discovery"}。 */
    String PROMETHEUS_EXPORTER_ENABLE_HTTP_SERVICE_DISCOVERY_KEY = "prometheus.exporter.enable.http.service.discovery";

    /** 参数键，取值为 {@code "prometheus.exporter.http.service.discovery.url"}。 */
    String PROMETHEUS_EXPORTER_HTTP_SERVICE_DISCOVERY_URL_KEY = "prometheus.exporter.http.service.discovery.url";

    /** 参数键，取值为 {@code "prometheus.exporter.metrics.port"}。 */
    String PROMETHEUS_EXPORTER_METRICS_PORT_KEY = "prometheus.exporter.metrics.port";

    /** 参数键，取值为 {@code "prometheus.exporter.metrics.path"}。 */
    String PROMETHEUS_EXPORTER_METRICS_PATH_KEY = "prometheus.exporter.metrics.path";

    /** 参数键，取值为 {@code "prometheus.pushgateway.enabled"}。 */
    String PROMETHEUS_PUSHGATEWAY_ENABLED_KEY = "prometheus.pushgateway.enabled";

    /** 参数键，取值为 {@code "prometheus.pushgateway.base.url"}。 */
    String PROMETHEUS_PUSHGATEWAY_BASE_URL_KEY = "prometheus.pushgateway.base.url";

    /** 参数键，取值为 {@code "prometheus.pushgateway.username"}。 */
    String PROMETHEUS_PUSHGATEWAY_USERNAME_KEY = "prometheus.pushgateway.username";

    /** 参数键，取值为 {@code "prometheus.pushgateway.password"}。 */
    String PROMETHEUS_PUSHGATEWAY_PASSWORD_KEY = "prometheus.pushgateway.password";

    /** 参数键，取值为 {@code "prometheus.pushgateway.push.interval"}。 */
    String PROMETHEUS_PUSHGATEWAY_PUSH_INTERVAL_KEY = "prometheus.pushgateway.push.interval";

    /** 参数键，取值为 {@code "prometheus.pushgateway.job"}。 */
    String PROMETHEUS_PUSHGATEWAY_JOB_KEY = "prometheus.pushgateway.job";

    /** {@code PROMETHEUS_DEFAULT_METRICS_PORT}的取值为 {@code 20888}。 */
    int PROMETHEUS_DEFAULT_METRICS_PORT = 20888;

    String PROMETHEUS_DEFAULT_METRICS_PATH = "/metrics";

    /** {@code PROMETHEUS_DEFAULT_PUSH_INTERVAL}的取值为 {@code 30}。 */
    int PROMETHEUS_DEFAULT_PUSH_INTERVAL = 30;

    /** 字符串常量，取值为 {@code "default_dubbo_job"}。 */
    String PROMETHEUS_DEFAULT_JOB_NAME = "default_dubbo_job";

    /** 字符串常量，取值为 {@code "metric_filter_start_time"}。 */
    String METRIC_FILTER_START_TIME = "metric_filter_start_time";

    /** 字符串常量，取值为 {@code "thread.pool.name"}。 */
    String TAG_THREAD_NAME = "thread.pool.name";

    /** 字符串常量，取值为 {@code "otlp"}。 */
    String PROTOCOL_OTLP = "otlp";
}
