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

import org.apache.dubbo.common.URL;

import java.net.NetworkInterface;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.regex.Pattern;

/**
 * 框架常量使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface CommonConstants {

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DUBBO = "dubbo";

    /** 字符串常量，取值为 {@code "tri"}。 */
    String TRIPLE = "tri";

    /** 字符串常量，取值为 {@code "provider"}。 */
    String PROVIDER = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    String CONSUMER = "consumer";

    /** 字符串常量，取值为 {@code "callback"}。 */
    String CALLBACK = "callback";

    /** 参数键，取值为 {@code "application"}。 */
    String APPLICATION_KEY = "application";

    /** 参数键，取值为 {@code "application.version"}。 */
    String APPLICATION_VERSION_KEY = "application.version";

    /** 参数键，取值为 {@code "application-protocol"}。 */
    String APPLICATION_PROTOCOL_KEY = "application-protocol";

    /** 参数键，取值为 {@code "metadata-service-port"}。 */
    String METADATA_SERVICE_PORT_KEY = "metadata-service-port";

    /** 参数键，取值为 {@code "metadata-service-protocol"}。 */
    String METADATA_SERVICE_PROTOCOL_KEY = "metadata-service-protocol";

    /** 参数键，取值为 {@code "metrics-service-port"}。 */
    String METRICS_SERVICE_PORT_KEY = "metrics-service-port";

    /** 参数键，取值为 {@code "metrics-service-protocol"}。 */
    String METRICS_SERVICE_PROTOCOL_KEY = "metrics-service-protocol";

    /** 参数键，取值为 {@code "liveness-probe"}。 */
    String LIVENESS_PROBE_KEY = "liveness-probe";

    /** 参数键，取值为 {@code "readiness-probe"}。 */
    String READINESS_PROBE_KEY = "readiness-probe";

    /** 字符串常量，取值为 {@code "startup-probe"}。 */
    String STARTUP_PROBE = "startup-probe";

    /** 参数键，取值为 {@code "remote.application"}。 */
    String REMOTE_APPLICATION_KEY = "remote.application";

    /** 参数键，取值为 {@code "enabled"}。 */
    String ENABLED_KEY = "enabled";

    /** 参数键，取值为 {@code "disabled"}。 */
    String DISABLED_KEY = "disabled";

    /** 字符串常量，取值为 {@code "dubbo.properties"}。 */
    String DEFAULT_DUBBO_PROPERTIES = "dubbo.properties";

    /** 字符串常量，取值为 {@code "dubbo-migration.yaml"}。 */
    String DEFAULT_DUBBO_MIGRATION_FILE = "dubbo-migration.yaml";

    String ANY_VALUE = "*";

    /**
     * @since 2.7.8
     */
    char COMMA_SEPARATOR_CHAR = ',';

    String COMMA_SEPARATOR = ",";

    String DOT_SEPARATOR = ".";

    Pattern COMMA_SPLIT_PATTERN = Pattern.compile("\\s*[,]+\\s*");

    String PATH_SEPARATOR = "/";

    String PROTOCOL_SEPARATOR = "://";

    String PROTOCOL_SEPARATOR_ENCODED = URL.encode(PROTOCOL_SEPARATOR);

    String REGISTRY_SEPARATOR = "|";

    Pattern REGISTRY_SPLIT_PATTERN = Pattern.compile("\\s*[|;]+\\s*");

    Pattern D_REGISTRY_SPLIT_PATTERN = Pattern.compile("\\s*[|]+\\s*");

    String SEMICOLON_SEPARATOR = ";";

    Pattern SEMICOLON_SPLIT_PATTERN = Pattern.compile("\\s*[;]+\\s*");

    Pattern EQUAL_SPLIT_PATTERN = Pattern.compile("\\s*[=]+\\s*");

    /** 字符串常量，取值为 {@code "javassist"}。 */
    String DEFAULT_PROXY = "javassist";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DEFAULT_DIRECTORY = "dubbo";

    /** 参数键，取值为 {@code "protocol"}。 */
    String PROTOCOL_KEY = "protocol";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DEFAULT_PROTOCOL = "dubbo";

    /** 字符串常量，取值为 {@code "Dubbo"}。 */
    String DEFAULT_THREAD_NAME = "Dubbo";

    int DEFAULT_CORE_THREADS = 0;

    int DEFAULT_THREADS = 200;

    String EXECUTOR_SERVICE_COMPONENT_KEY = ExecutorService.class.getName();

    /** 参数键，取值为 {@code "CONSUMER_SHARED_SERVICE_EXECUTOR"}。 */
    String CONSUMER_SHARED_EXECUTOR_SERVICE_COMPONENT_KEY = "CONSUMER_SHARED_SERVICE_EXECUTOR";

    /** 参数键，取值为 {@code "threadpool"}。 */
    String THREADPOOL_KEY = "threadpool";

    /** 参数键，取值为 {@code "threadname"}。 */
    String THREAD_NAME_KEY = "threadname";

    /** 参数键，取值为 {@code "corethreads"}。 */
    String CORE_THREADS_KEY = "corethreads";

    /** 参数键，取值为 {@code "thread-pool-exhausted-listeners"}。 */
    String THREAD_POOL_EXHAUSTED_LISTENERS_KEY = "thread-pool-exhausted-listeners";

    /** 参数键，取值为 {@code "jsonCheckLevel"}。 */
    String JSON_CHECK_LEVEL_KEY = "jsonCheckLevel";

    /** 参数键，取值为 {@code "threads"}。 */
    String THREADS_KEY = "threads";

    /** 字符串常量，取值为 {@code "threads.virtual.core"}。 */
    String THREADS_VIRTUAL_CORE = "threads.virtual.core";

    /** 参数键，取值为 {@code "queues"}。 */
    String QUEUES_KEY = "queues";

    /** 参数键，取值为 {@code "alive"}。 */
    String ALIVE_KEY = "alive";

    /** 字符串常量，取值为 {@code "limited"}。 */
    String DEFAULT_THREADPOOL = "limited";

    /** 字符串常量，取值为 {@code "cached"}。 */
    String DEFAULT_CLIENT_THREADPOOL = "cached";

    /** 参数键，取值为 {@code "iothreads"}。 */
    String IO_THREADS_KEY = "iothreads";

    /** 参数键，取值为 {@code "keep.alive"}。 */
    String KEEP_ALIVE_KEY = "keep.alive";

    int DEFAULT_QUEUES = 0;

    int DEFAULT_ALIVE = 60 * 1000;

    /** 参数键，取值为 {@code "timeout"}。 */
    String TIMEOUT_KEY = "timeout";

    /** 默认超时时间的取值为 {@code 1000}。 */
    int DEFAULT_TIMEOUT = 1000;

    /** 参数键，取值为 {@code "session"}。 */
    String SESSION_KEY = "session";

    // used by invocation attachments to transfer timeout from Consumer to Provider.
    // works as a replacement of TIMEOUT_KEY on wire, which seems to be totally useless in previous releases).
    String TIMEOUT_ATTACHMENT_KEY = "_TO";

    String TIMEOUT_ATTACHMENT_KEY_LOWER = "_to";

    /** 参数键，取值为 {@code "timeout-countdown"}。 */
    String TIME_COUNTDOWN_KEY = "timeout-countdown";

    /** 参数键，取值为 {@code "enable-timeout-countdown"}。 */
    String ENABLE_TIMEOUT_COUNTDOWN_KEY = "enable-timeout-countdown";

    String REMOVE_VALUE_PREFIX = "-";

    String PROPERTIES_CHAR_SEPARATOR = "-";

    String UNDERLINE_SEPARATOR = "_";

    String SEPARATOR_REGEX = "_|-";

    String GROUP_CHAR_SEPARATOR = ":";

    String HIDE_KEY_PREFIX = ".";

    String DOT_REGEX = "\\.";

    /** 字符串常量，取值为 {@code "default."}。 */
    String DEFAULT_KEY_PREFIX = "default.";

    /** 参数键，取值为 {@code "default"}。 */
    String DEFAULT_KEY = "default";

    /** 参数键，取值为 {@code "preferred"}。 */
    String PREFERRED_KEY = "preferred";

    /**
     * {@code DEFAULT_SERVER_SHUTDOWN_TIMEOUT}的取值为 {@code 10000}。
     *
     * Default timeout value in milliseconds for server shutdown
     */
    int DEFAULT_SERVER_SHUTDOWN_TIMEOUT = 10000;

    /** 参数键，取值为 {@code "side"}。 */
    String SIDE_KEY = "side";

    /** 字符串常量，取值为 {@code "provider"}。 */
    String PROVIDER_SIDE = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    String CONSUMER_SIDE = "consumer";

    /** 参数键，取值为 {@code "anyhost"}。 */
    String ANYHOST_KEY = "anyhost";

    String ANYHOST_VALUE = "0.0.0.0";

    /** 参数键，取值为 {@code "localhost"}。 */
    String LOCALHOST_KEY = "localhost";

    String LOCALHOST_VALUE = "127.0.0.1";

    /** 参数键，取值为 {@code "methods"}。 */
    String METHODS_KEY = "methods";

    /** 参数键，取值为 {@code "method"}。 */
    String METHOD_KEY = "method";

    /** 参数键，取值为 {@code "pid"}。 */
    String PID_KEY = "pid";

    /** 参数键，取值为 {@code "timestamp"}。 */
    String TIMESTAMP_KEY = "timestamp";

    /** 参数键，取值为 {@code "group"}。 */
    String GROUP_KEY = "group";

    /** 参数键，取值为 {@code "path"}。 */
    String PATH_KEY = "path";

    /** 参数键，取值为 {@code "address"}。 */
    String ADDRESS_KEY = "address";

    /** 参数键，取值为 {@code "interface"}。 */
    String INTERFACE_KEY = "interface";

    /** 参数键，取值为 {@code "file"}。 */
    String FILE_KEY = "file";

    /** 参数键，取值为 {@code "filter"}。 */
    String FILTER_KEY = "filter";

    /** 字符串常量，取值为 {@code "dump.directory"}。 */
    String DUMP_DIRECTORY = "dump.directory";

    /** 字符串常量，取值为 {@code "dump.enable"}。 */
    String DUMP_ENABLE = "dump.enable";

    /** 参数键，取值为 {@code "classifier"}。 */
    String CLASSIFIER_KEY = "classifier";

    /** 参数键，取值为 {@code "version"}。 */
    String VERSION_KEY = "version";

    /** 参数键，取值为 {@code "revision"}。 */
    String REVISION_KEY = "revision";

    /** 参数键，取值为 {@code "metadata-type"}。 */
    String METADATA_KEY = "metadata-type";

    /** 参数键，取值为 {@code "report-metadata"}。 */
    String REPORT_METADATA_KEY = "report-metadata";

    /** 参数键，取值为 {@code "report-definition"}。 */
    String REPORT_DEFINITION_KEY = "report-definition";

    /** 字符串常量，取值为 {@code "local"}。 */
    String DEFAULT_METADATA_STORAGE_TYPE = "local";

    /** 字符串常量，取值为 {@code "remote"}。 */
    String REMOTE_METADATA_STORAGE_TYPE = "remote";

    /** 字符串常量，取值为 {@code "interface"}。 */
    String INTERFACE_REGISTER_MODE = "interface";

    /** 字符串常量，取值为 {@code "instance"}。 */
    String INSTANCE_REGISTER_MODE = "instance";

    /** 字符串常量，取值为 {@code "all"}。 */
    String DEFAULT_REGISTER_MODE = "all";

    /** 参数键，取值为 {@code "generic"}。 */
    String GENERIC_KEY = "generic";

    /**
     * 字符串常量，取值为 {@code "composite"}。
     *
     * The composite metadata storage type includes {@link #DEFAULT_METADATA_STORAGE_TYPE "local"} and
     * {@link #REMOTE_METADATA_STORAGE_TYPE "remote"}.
     *
     * @since 2.7.8
     */
    String COMPOSITE_METADATA_STORAGE_TYPE = "composite";

    /**
     * 字符串常量，取值为 {@code "refClass"}。
     *
     * Consumer side 's proxy class
     */
    String PROXY_CLASS_REF = "refClass";

    /**
     * generic call
     */
    String $INVOKE = "$invoke";

    String $INVOKE_ASYNC = "$invokeAsync";

    String GENERIC_PARAMETER_DESC = "Ljava/lang/String;[Ljava/lang/String;[Ljava/lang/Object;";

    /**
     * echo call
     */
    String $ECHO = "$echo";

    /**
     * 参数键，取值为 {@code "release"}。
     *
     * package version in the manifest
     */
    String RELEASE_KEY = "release";

    /** 字符串常量，取值为 {@code "com.google.protobuf.Message"}。 */
    String PROTOBUF_MESSAGE_CLASS_NAME = "com.google.protobuf.Message";

    int MAX_PROXY_COUNT = 65535;

    /** 参数键，取值为 {@code "monitor"}。 */
    String MONITOR_KEY = "monitor";

    /** 参数键，取值为 {@code "background"}。 */
    String BACKGROUND_KEY = "background";

    /** 参数键，取值为 {@code "cluster"}。 */
    String CLUSTER_KEY = "cluster";

    /** 字符串常量，取值为 {@code "mergeable"}。 */
    String MERGEABLE_CLUSTER_NAME = "mergeable";

    /** 参数键，取值为 {@code "username"}。 */
    String USERNAME_KEY = "username";

    /** 参数键，取值为 {@code "password"}。 */
    String PASSWORD_KEY = "password";

    /** 参数键，取值为 {@code "host"}。 */
    String HOST_KEY = "host";

    /** 参数键，取值为 {@code "port"}。 */
    String PORT_KEY = "port";

    /** 字符串常量，取值为 {@code "DUBBO_IP_TO_BIND"}。 */
    String DUBBO_IP_TO_BIND = "DUBBO_IP_TO_BIND";

    /**
     * 字符串常量，取值为 {@code "broadcast"}。
     *
     * broadcast cluster.
     */
    String BROADCAST_CLUSTER = "broadcast";

    /** 参数键，取值为 {@code "dubbo.service.shutdown.wait.seconds"}。 */
    @Deprecated
    String SHUTDOWN_WAIT_SECONDS_KEY = "dubbo.service.shutdown.wait.seconds";

    /** 参数键，取值为 {@code "dubbo.service.shutdown.wait"}。 */
    String SHUTDOWN_WAIT_KEY = "dubbo.service.shutdown.wait";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DUBBO_PROTOCOL = "dubbo";

    /** 字符串常量，取值为 {@code "dubbo.labels"}。 */
    String DUBBO_LABELS = "dubbo.labels";

    /** 字符串常量，取值为 {@code "dubbo.env.keys"}。 */
    String DUBBO_ENV_KEYS = "dubbo.env.keys";

    /** 参数键，取值为 {@code "config-file"}。 */
    String CONFIG_CONFIGFILE_KEY = "config-file";

    /** 参数键，取值为 {@code "highest-priority"}。 */
    String CONFIG_ENABLE_KEY = "highest-priority";

    /** 参数键，取值为 {@code "namespace"}。 */
    String CONFIG_NAMESPACE_KEY = "namespace";

    /** 参数键，取值为 {@code "check"}。 */
    String CHECK_KEY = "check";

    /** 参数键，取值为 {@code "backlog"}。 */
    String BACKLOG_KEY = "backlog";

    String HEARTBEAT_EVENT = null;

    /** 字符串常量，取值为 {@code "H"}。 */
    String MOCK_HEARTBEAT_EVENT = "H";

    /** 字符串常量，取值为 {@code "R"}。 */
    String READONLY_EVENT = "R";

    /** 字符串常量，取值为 {@code "W"}。 */
    String WRITEABLE_EVENT = "W";

    /** 参数键，取值为 {@code "reference.filter"}。 */
    String REFERENCE_FILTER_KEY = "reference.filter";

    /** 参数键，取值为 {@code "header.filter"}。 */
    String HEADER_FILTER_KEY = "header.filter";

    /** 参数键，取值为 {@code "invocation.interceptor"}。 */
    String INVOCATION_INTERCEPTOR_KEY = "invocation.interceptor";

    /** 参数键，取值为 {@code "invoker.listener"}。 */
    String INVOKER_LISTENER_KEY = "invoker.listener";

    /** 参数键，取值为 {@code "registry.protocol.listener"}。 */
    String REGISTRY_PROTOCOL_LISTENER_KEY = "registry.protocol.listener";

    /** 参数键，取值为 {@code "dubbo"}。 */
    String DUBBO_VERSION_KEY = "dubbo";

    /** 参数键，取值为 {@code "dubbo.tag"}。 */
    String TAG_KEY = "dubbo.tag";

    /**
     * 参数键，取值为 {@code "lazy"}。
     *
     * To decide whether to make connection when the client is created
     */
    String LAZY_CONNECT_KEY = "lazy";

    /** 参数键，取值为 {@code "dubbo.stub.event"}。 */
    String STUB_EVENT_KEY = "dubbo.stub.event";

    /** 参数键，取值为 {@code "reference.interceptor"}。 */
    String REFERENCE_INTERCEPTOR_KEY = "reference.interceptor";

    /** 参数键，取值为 {@code "service.filter"}。 */
    String SERVICE_FILTER_KEY = "service.filter";

    /** 参数键，取值为 {@code "exporter.listener"}。 */
    String EXPORTER_LISTENER_KEY = "exporter.listener";

    /**
     * 参数键，取值为 {@code "extra-keys"}。
     *
     * After simplify the registry, should add some parameter individually for provider.
     *
     * @since 2.7.0
     */
    String EXTRA_KEYS_KEY = "extra-keys";

    /** 字符串常量，取值为 {@code "nativejava"}。 */
    String GENERIC_SERIALIZATION_NATIVE_JAVA = "nativejava";

    /** 字符串常量，取值为 {@code "gson"}。 */
    String GENERIC_SERIALIZATION_GSON = "gson";

    /** 字符串常量，取值为 {@code "true"}。 */
    String GENERIC_SERIALIZATION_DEFAULT = "true";

    /** 字符串常量，取值为 {@code "bean"}。 */
    String GENERIC_SERIALIZATION_BEAN = "bean";

    /** 字符串常量，取值为 {@code "raw.return"}。 */
    String GENERIC_RAW_RETURN = "raw.return";

    /** 字符串常量，取值为 {@code "protobuf-json"}。 */
    String GENERIC_SERIALIZATION_PROTOBUF = "protobuf-json";

    /** 参数键，取值为 {@code "generic.include.class"}。 */
    String GENERIC_WITH_CLZ_KEY = "generic.include.class";

    /**
     * 字符串常量，取值为 {@code "file-cache"}。
     *
     * Whether to cache locally, default is true
     */
    String REGISTRY_LOCAL_FILE_CACHE_ENABLED = "file-cache";

    /** 参数键，取值为 {@code "metadata-info-cache.expire"}。 */
    String METADATA_INFO_CACHE_EXPIRE_KEY = "metadata-info-cache.expire";

    int DEFAULT_METADATA_INFO_CACHE_EXPIRE = 10 * 60 * 1000;

    /** 参数键，取值为 {@code "metadata-info-cache.size"}。 */
    String METADATA_INFO_CACHE_SIZE_KEY = "metadata-info-cache.size";

    /** 默认元数据信息缓存大小的取值为 {@code 16}。 */
    int DEFAULT_METADATA_INFO_CACHE_SIZE = 16;

    /**
     * 参数键，取值为 {@code "callbacks"}。
     *
     * The limit of callback service instances for one interface on every client
     */
    String CALLBACK_INSTANCES_LIMIT_KEY = "callbacks";

    /**
     * The default limit number for callback service instances
     *
     * @see #CALLBACK_INSTANCES_LIMIT_KEY
     */
    int DEFAULT_CALLBACK_INSTANCES = 1;

    /** 参数键，取值为 {@code "loadbalance"}。 */
    String LOADBALANCE_KEY = "loadbalance";

    /** 字符串常量，取值为 {@code "random"}。 */
    String DEFAULT_LOADBALANCE = "random";

    /** 参数键，取值为 {@code "retries"}。 */
    String RETRIES_KEY = "retries";

    /** 参数键，取值为 {@code "forks"}。 */
    String FORKS_KEY = "forks";

    /** 默认重试次数的取值为 {@code 2}。 */
    int DEFAULT_RETRIES = 2;

    int DEFAULT_FAILBACK_TIMES = 3;

    /** 字符串常量，取值为 {@code "interfaces"}。 */
    String INTERFACES = "interfaces";

    /** 参数键，取值为 {@code "ssl-enabled"}。 */
    String SSL_ENABLED_KEY = "ssl-enabled";

    /** 字符串常量，取值为 {@code "service.path.prefix"}。 */
    String SERVICE_PATH_PREFIX = "service.path.prefix";

    /** 字符串常量，取值为 {@code "servlet"}。 */
    String PROTOCOL_SERVER_SERVLET = "servlet";

    /** 字符串常量，取值为 {@code "server"}。 */
    String PROTOCOL_SERVER = "server";

    /** 参数键，取值为 {@code "ipv6"}。 */
    String IPV6_KEY = "ipv6";

    /**
     * 参数键，取值为 {@code "service-name-mapping.properties-path"}。
     *
     * The parameter key for the class path of the ServiceNameMapping {@link Properties} file
     *
     * @since 2.7.8
     */
    String SERVICE_NAME_MAPPING_PROPERTIES_FILE_KEY = "service-name-mapping.properties-path";

    /**
     * 字符串常量，取值为 {@code "META-INF/dubbo/service-name-mapping.properties"}。
     *
     * The default class path of the ServiceNameMapping {@link Properties} file
     *
     * @since 2.7.8
     */
    String DEFAULT_SERVICE_NAME_MAPPING_PROPERTIES_PATH = "META-INF/dubbo/service-name-mapping.properties";

    /** 字符串常量，取值为 {@code "dubbo.security.serialize.generic.native-java-enable"}。 */
    String ENABLE_NATIVE_JAVA_GENERIC_SERIALIZE = "dubbo.security.serialize.generic.native-java-enable";

    /** 字符串常量，取值为 {@code "security/serialize.blockedlist"}。 */
    String SERIALIZE_BLOCKED_LIST_FILE_PATH = "security/serialize.blockedlist";

    /** 字符串常量，取值为 {@code "security/serialize.allowlist"}。 */
    String SERIALIZE_ALLOW_LIST_FILE_PATH = "security/serialize.allowlist";

    /** 参数键，取值为 {@code "dubbo.application.serialize-check-status"}。 */
    String SERIALIZE_CHECK_STATUS_KEY = "dubbo.application.serialize-check-status";

    /** 字符串常量，取值为 {@code "dubbo.application.liveness-probe"}。 */
    String QOS_LIVE_PROBE_EXTENSION = "dubbo.application.liveness-probe";

    /** 字符串常量，取值为 {@code "dubbo.application.readiness-probe"}。 */
    String QOS_READY_PROBE_EXTENSION = "dubbo.application.readiness-probe";

    /** 字符串常量，取值为 {@code "dubbo.application.startup-probe"}。 */
    String QOS_STARTUP_PROBE_EXTENSION = "dubbo.application.startup-probe";

    /** 参数键，取值为 {@code "delay-notification"}。 */
    String REGISTRY_DELAY_NOTIFICATION_KEY = "delay-notification";

    /** 字符串常量，取值为 {@code "dubbo.application.url.cache.task.interval"}。 */
    String CACHE_CLEAR_TASK_INTERVAL = "dubbo.application.url.cache.task.interval";

    /** 字符串常量，取值为 {@code "dubbo.application.url.cache.clear.waiting"}。 */
    String CACHE_CLEAR_WAITING_THRESHOLD = "dubbo.application.url.cache.clear.waiting";

    /** 参数键，取值为 {@code "dubbo.application.cluster.interceptor.compatible"}。 */
    String CLUSTER_INTERCEPTOR_COMPATIBLE_KEY = "dubbo.application.cluster.interceptor.compatible";

    /** 字符串常量，取值为 {@code "UTF-8"}。 */
    String UTF8ENCODE = "UTF-8";

    /**
     * 字符串常量，取值为 {@code "classpath:"}。
     *
     * Pseudo URL prefix for loading from the class path: "classpath:".
     */
    String CLASSPATH_URL_PREFIX = "classpath:";

    String DEFAULT_VERSION = "0.0.0";

    /** 参数键，取值为 {@code "router"}。 */
    String ROUTER_KEY = "router";

    /** 参数键，取值为 {@code "export-async"}。 */
    String EXPORT_ASYNC_KEY = "export-async";

    /** 参数键，取值为 {@code "refer-async"}。 */
    String REFER_ASYNC_KEY = "refer-async";

    /** 参数键，取值为 {@code "export-background"}。 */
    String EXPORT_BACKGROUND_KEY = "export-background";

    /** 参数键，取值为 {@code "refer-background"}。 */
    String REFER_BACKGROUND_KEY = "refer-background";

    /** 参数键，取值为 {@code "export-thread-num"}。 */
    String EXPORT_THREAD_NUM_KEY = "export-thread-num";

    /** 参数键，取值为 {@code "refer-thread-num"}。 */
    String REFER_THREAD_NUM_KEY = "refer-thread-num";

    int DEFAULT_EXPORT_THREAD_NUM = 10;

    int DEFAULT_REFER_THREAD_NUM = 10;

    int DEFAULT_DELAY_NOTIFICATION_TIME = 5000;

    int DEFAULT_DELAY_EXECUTE_TIMES = 10;

    /**
     * 参数键，取值为 {@code "url-merge-processor"}。
     *
     * Url merge processor key
     */
    String URL_MERGE_PROCESSOR_KEY = "url-merge-processor";

    /** 字符串常量，取值为 {@code "dubbo.monitor.address"}。 */
    String DUBBO_MONITOR_ADDRESS = "dubbo.monitor.address";

    /** 参数键，取值为 {@code "service-name-mapping"}。 */
    String SERVICE_NAME_MAPPING_KEY = "service-name-mapping";

    /** 字符串常量，取值为 {@code "scopeModel"}。 */
    String SCOPE_MODEL = "scopeModel";

    /** 字符串常量，取值为 {@code "serviceModel"}。 */
    String SERVICE_MODEL = "serviceModel";

    /** 字符串常量，取值为 {@code "linux"}。 */
    String OS_LINUX_PREFIX = "linux";

    /** 字符串常量，取值为 {@code "win"}。 */
    String OS_WIN_PREFIX = "win";

    /** 字符串常量，取值为 {@code "dubbo.reconnect.reconnectTaskTryCount"}。 */
    String RECONNECT_TASK_TRY_COUNT = "dubbo.reconnect.reconnectTaskTryCount";

    int DEFAULT_RECONNECT_TASK_TRY_COUNT = 10;

    /** 字符串常量，取值为 {@code "dubbo.reconnect.reconnectTaskPeriod"}。 */
    String RECONNECT_TASK_PERIOD = "dubbo.reconnect.reconnectTaskPeriod";

    int DEFAULT_RECONNECT_TASK_PERIOD = 1000;

    /** 字符串常量，取值为 {@code "dubbo.reselect.count"}。 */
    String RESELECT_COUNT = "dubbo.reselect.count";

    int DEFAULT_RESELECT_COUNT = 10;

    /** 字符串常量，取值为 {@code "dubbo.connectivity.validation"}。 */
    String ENABLE_CONNECTIVITY_VALIDATION = "dubbo.connectivity.validation";

    /** 字符串常量，取值为 {@code "DUBBO_INTERNAL_APPLICATION"}。 */
    String DUBBO_INTERNAL_APPLICATION = "DUBBO_INTERNAL_APPLICATION";

    /** 参数键，取值为 {@code "retry-times"}。 */
    String RETRY_TIMES_KEY = "retry-times";

    /** 参数键，取值为 {@code "retry-period"}。 */
    String RETRY_PERIOD_KEY = "retry-period";

    /** 参数键，取值为 {@code "sync-report"}。 */
    String SYNC_REPORT_KEY = "sync-report";

    /** 参数键，取值为 {@code "cycle-report"}。 */
    String CYCLE_REPORT_KEY = "cycle-report";

    /** 参数键，取值为 {@code "WORKING_CLASSLOADER"}。 */
    String WORKING_CLASSLOADER_KEY = "WORKING_CLASSLOADER";

    /** 参数键，取值为 {@code "STAGED_CLASSLOADER"}。 */
    String STAGED_CLASSLOADER_KEY = "STAGED_CLASSLOADER";

    /** 参数键，取值为 {@code "PROVIDER_ASYNC"}。 */
    String PROVIDER_ASYNC_KEY = "PROVIDER_ASYNC";

    /** 参数键，取值为 {@code "register.ip"}。 */
    String REGISTER_IP_KEY = "register.ip";

    /** 参数键，取值为 {@code "currentClusterInvoker"}。 */
    String CURRENT_CLUSTER_INVOKER_KEY = "currentClusterInvoker";

    /** 参数键，取值为 {@code "ENABLE_ROUTER_SNAPSHOT_PRINT"}。 */
    String ENABLE_ROUTER_SNAPSHOT_PRINT_KEY = "ENABLE_ROUTER_SNAPSHOT_PRINT";

    /** 参数键，取值为 {@code "injvm-copy-util"}。 */
    String INJVM_COPY_UTIL_KEY = "injvm-copy-util";

    /** 参数键，取值为 {@code "injvm.ignore.same-module"}。 */
    String INJVM_IGNORE_SAME_MODULE_KEY = "injvm.ignore.same-module";

    /** 字符串常量，取值为 {@code "nativestub"}。 */
    String NATIVE_STUB = "nativestub";

    /** 字符串常量，取值为 {@code "metadata"}。 */
    String METADATA = "metadata";

    /** 字符串常量，取值为 {@code "dubbo.shutdownHook.listenIgnore"}。 */
    String IGNORE_LISTEN_SHUTDOWN_HOOK = "dubbo.shutdownHook.listenIgnore";

    /** 参数键，取值为 {@code "optimizer"}。 */
    String OPTIMIZER_KEY = "optimizer";

    /**
     * 字符串常量，取值为 {@code "mesh-enable"}。
     *
     * @since 3.1.0
     */
    String MESH_ENABLE = "mesh-enable";

    /**
     * {@code DEFAULT_MESH_PORT}的取值为 {@code 80}。
     *
     * @since 3.1.0
     */
    Integer DEFAULT_MESH_PORT = 80;

    /**
     * @since 3.1.0
     */
    String SVC = ".svc.";

    /**
     * 字符串常量，取值为 {@code "cluster.local"}。
     *
     * Domain name suffix used inside k8s.
     *
     * @since 3.1.0
     */
    String DEFAULT_CLUSTER_DOMAIN = "cluster.local";

    /**
     * 字符串常量，取值为 {@code "unloadClusterRelated"}。
     *
     * @since 3.1.0
     */
    String UNLOAD_CLUSTER_RELATED = "unloadClusterRelated";

    /**
     * 字符串常量，取值为 {@code "service-executor"}。
     *
     * used for thread isolation between services
     */
    String SERVICE_EXECUTOR = "service-executor";

    /** 字符串常量，取值为 {@code "executor-management-mode"}。 */
    String EXECUTOR_MANAGEMENT_MODE = "executor-management-mode";

    /** 字符串常量，取值为 {@code "default"}。 */
    String EXECUTOR_MANAGEMENT_MODE_DEFAULT = "default";

    /** 字符串常量，取值为 {@code "isolation"}。 */
    String EXECUTOR_MANAGEMENT_MODE_ISOLATION = "isolation";

    /**
     * 字符串常量，取值为 {@code "dubbo.jstack-dump.max-line"}。
     *
     * used in JVMUtil.java ,Control stack print lines, default is 32 lines
     */
    String DUBBO_JSTACK_MAXLINE = "dubbo.jstack-dump.max-line";

    /** 字符串常量，取值为 {@code "dubbo.jstack-dump.locked-synchronizers"}。 */
    String DUBBO_JSTACK_LOCKED_SYNCHRONIZERS = "dubbo.jstack-dump.locked-synchronizers";

    /** 参数键，取值为 {@code "encode.in.io"}。 */
    String ENCODE_IN_IO_THREAD_KEY = "encode.in.io";

    boolean DEFAULT_ENCODE_IN_IO_THREAD = false;

    /** 字符串常量，取值为 {@code "payload"}。 */
    String PAYLOAD = "payload";

    /** 字符串常量，取值为 {@code "dubbo.metrics.configcenter.enable"}。 */
    String DUBBO_METRICS_CONFIGCENTER_ENABLE = "dubbo.metrics.configcenter.enable";

    Integer TRI_EXCEPTION_CODE_NOT_EXISTS = 0;

    /** 参数键，取值为 {@code "serialize.packable.factory"}。 */
    String PACKABLE_METHOD_FACTORY_KEY = "serialize.packable.factory";

    String DUBBO_PACKABLE_METHOD_FACTORY = "dubbo.application.parameters." + PACKABLE_METHOD_FACTORY_KEY;

    /** 字符串常量，取值为 {@code "dubbo-tag"}。 */
    String DUBBO_TAG_HEADER = "dubbo-tag";

    /** 参数键，取值为 {@code "restServiceDeployerAttributeKey"}。 */
    String REST_SERVICE_DEPLOYER_URL_ATTRIBUTE_KEY = "restServiceDeployerAttributeKey";

    /** 字符串常量，取值为 {@code "POD_NAMESPACE"}。 */
    String POD_NAMESPACE = "POD_NAMESPACE";

    /** 字符串常量，取值为 {@code "CLUSTER_DOMAIN"}。 */
    String CLUSTER_DOMAIN = "CLUSTER_DOMAIN";

    /** 字符串常量，取值为 {@code "ext.protocol"}。 */
    String EXT_PROTOCOL = "ext.protocol";

    /** 字符串常量，取值为 {@code "preferred.protocol"}。 */
    String PREFERRED_PROTOCOL = "preferred.protocol";

    /** 字符串常量，取值为 {@code "isExtra"}。 */
    String IS_EXTRA = "isExtra";

    /** 参数键，取值为 {@code "zookeeper.ensemble.tracker"}。 */
    String ZOOKEEPER_ENSEMBLE_TRACKER_KEY = "zookeeper.ensemble.tracker";

    /** 参数键，取值为 {@code "META-INF/dubbo-versions"}。 */
    String DUBBO_VERSIONS_KEY = "META-INF/dubbo-versions";

    /** 字符串常量，取值为 {@code "triple."}。 */
    String TRIPLE_PREFIX = "triple.";

    /**
     * 框架常量的接口。用于标记具备这一角色的对象。
     *
     * System-related VM properties
     */
    interface SystemProperty {

        /** 字符串常量，取值为 {@code "user.home"}。 */
        String USER_HOME = "user.home";

        /** 字符串常量，取值为 {@code "java.version"}。 */
        String SYSTEM_JAVA_VERSION = "java.version";

        /** 字符串常量，取值为 {@code "java.io.tmpdir"}。 */
        String SYSTEM_JAVA_IO_TMPDIR = "java.io.tmpdir";

        /** 字符串常量，取值为 {@code "line.separator"}。 */
        String SYSTEM_LINE_SEPARATOR = "line.separator";

        /** 参数键，取值为 {@code "serialization.security.check"}。 */
        String SERIALIZATION_SECURITY_CHECK_KEY = "serialization.security.check";

        /** 参数键，取值为 {@code "byte.accessor"}。 */
        String SYSTEM_BYTE_ACCESSOR_KEY = "byte.accessor";

        /** 字符串常量，取值为 {@code "os.name"}。 */
        String SYSTEM_OS_NAME = "os.name";

        /** 字符串常量，取值为 {@code "os.version"}。 */
        String SYSTEM_OS_VERSION = "os.version";

        /** 字符串常量，取值为 {@code "java.runtime.name"}。 */
        String JAVA_RUNTIME_NAME = "java.runtime.name";

        /** 字符串常量，取值为 {@code "java.runtime.version"}。 */
        String JAVA_RUNTIME_VERSION = "java.runtime.version";

        /** 字符串常量，取值为 {@code "java.vm.name"}。 */
        String JAVA_VM_NAME = "java.vm.name";

        /** 字符串常量，取值为 {@code "java.vm.version"}。 */
        String JAVA_VM_VERSION = "java.vm.version";

        /** 字符串常量，取值为 {@code "java.vm.info"}。 */
        String JAVA_VM_INFO = "java.vm.info";

        /** 字符串常量，取值为 {@code "java.home"}。 */
        String JAVA_HOME = "java.home";

        /** 字符串常量，取值为 {@code "os.arch"}。 */
        String OS_ARCH = "os.arch";

        /** 字符串常量，取值为 {@code "file.encoding"}。 */
        String SYSTEM_FILE_ENCODING = "file.encoding";

        /** 字符串常量，取值为 {@code "sun.rmi.transport.tcp.responseTimeout"}。 */
        String SYSTEM_TCP_RESPONSE_TIMEOUT = "sun.rmi.transport.tcp.responseTimeout";
    }

    /**
     * 框架常量的接口。用于标记具备这一角色的对象。
     *
     * Third-party-related VM properties
     */
    interface ThirdPartyProperty {
        /** 参数键，取值为 {@code "netty.epoll.enable"}。 */
        String NETTY_EPOLL_ENABLE_KEY = "netty.epoll.enable";

        /** 字符串常量，取值为 {@code "future.sync.set"}。 */
        String SET_FUTURE_IN_SYNC_MODE = "future.sync.set";

        /** 字符串常量，取值为 {@code "future.clear.once"}。 */
        String CLEAR_FUTURE_AFTER_GET = "future.clear.once";

        /** 参数键，取值为 {@code "apollo.meta"}。 */
        String APOLLO_ADDR_KEY = "apollo.meta";

        /** 参数键，取值为 {@code "apollo.cluster"}。 */
        String APOLLO_CLUSTER_KEY = "apollo.cluster";

        /** 参数键，取值为 {@code "env"}。 */
        String APOLLO_ENV_KEY = "env";

        /** 参数键，取值为 {@code "app.id"}。 */
        String APOLLO_APPID_KEY = "app.id";

        /** 字符串常量，取值为 {@code "nacos.service.name.separator"}。 */
        String NACOS_SERVICE_NAME_SEPARATOR = "nacos.service.name.separator";

        /** 字符串常量，取值为 {@code "org.graalvm.nativeimage.imagecode"}。 */
        String GRAALVM_NATIVEIMAGE_IMAGECODE = "org.graalvm.nativeimage.imagecode";

        /**
         * 字符串常量，取值为 {@code "enableEmbeddedZookeeper"}。
         *
         * The JVM arguments to set if it can use embedded zookeeper, the default value is {@code true}.
         */
        String ZOOKEEPER_CONFIG_ENABLE_EMBEDDED = "enableEmbeddedZookeeper";
    }

    /**
     * 框架常量的接口。用于标记具备这一角色的对象。
     *
     * Dubbo custom VM properties
     */
    interface DubboProperty {
        /** 字符串常量，取值为 {@code "dubbo.migration-file.enable"}。 */
        String DUBBO_MIGRATION_FILE_ENABLE = "dubbo.migration-file.enable";

        /** 参数键，取值为 {@code "dubbo.migration.file"}。 */
        String DUBBO_MIGRATION_KEY = "dubbo.migration.file";

        /** 字符串常量，取值为 {@code "dubbo.application.logger"}。 */
        String DUBBO_APPLICATION_LOGGER = "dubbo.application.logger";

        /** 参数键，取值为 {@code "dubbo.properties.file"}。 */
        String DUBBO_PROPERTIES_KEY = "dubbo.properties.file";

        /** 字符串常量，取值为 {@code "dubbo.json-framework.prefer"}。 */
        String DUBBO_PREFER_JSON_FRAMEWORK_NAME = "dubbo.json-framework.prefer";

        /**
         * 字符串常量，取值为 {@code "dubbo.jstack-dump.max-line"}。
         *
         * used in JVMUtil.java ,Control stack print lines, default is 32 lines
         */
        String DUBBO_JSTACK_MAXLINE = "dubbo.jstack-dump.max-line";

        /** 字符串常量，取值为 {@code "dubbo.jstack-dump.locked-synchronizers"}。 */
        String DUBBO_JSTACK_LOCKED_SYNCHRONIZERS = "dubbo.jstack-dump.locked-synchronizers";

        /**
         * 字符串常量，取值为 {@code "dubbo.network.interface.ignored"}。
         *
         * The property name for {@link NetworkInterface#getDisplayName() the name of network interface} that the Dubbo
         * application will be ignored
         *
         * @since 2.7.6
         */
        String DUBBO_NETWORK_IGNORED_INTERFACE = "dubbo.network.interface.ignored";

        /**
         * 字符串常量，取值为 {@code "dubbo.network.interface.preferred"}。
         *
         * The property name for {@link NetworkInterface#getDisplayName() the name of network interface} that the Dubbo
         * application prefers
         *
         * @since 2.7.6
         */
        String DUBBO_PREFERRED_NETWORK_INTERFACE = "dubbo.network.interface.preferred";

        /**
         * 字符串常量，取值为 {@code "dubbo.network.interface.point-to-point.ignored"}。
         *
         * The property name for {@link NetworkInterface#isPointToPoint() return whether a network interface is a point
         * to point interface} that the Dubbo application will determine whether to ignore the point-to-point network
         * interface
         *
         * @since 3.3
         */
        String DUBBO_NETWORK_INTERFACE_POINT_TO_POINT_IGNORED = "dubbo.network.interface.point-to-point.ignored";

        /** 字符串常量，取值为 {@code "dubbo.security.serialize.allowedClassList"}。 */
        String DUBBO_CLASS_DESERIALIZE_ALLOWED_LIST = "dubbo.security.serialize.allowedClassList";

        /** 字符串常量，取值为 {@code "dubbo.security.serialize.blockedClassList"}。 */
        String DUBBO_CLASS_DESERIALIZE_BLOCKED_LIST = "dubbo.security.serialize.blockedClassList";

        /** 字符串常量，取值为 {@code "dubbo.security.serialize.openCheckClass"}。 */
        String DUBBO_CLASS_DESERIALIZE_OPEN_CHECK = "dubbo.security.serialize.openCheckClass";

        /** 字符串常量，取值为 {@code "dubbo.security.serialize.blockAllClassExceptAllow"}。 */
        String DUBBO_CLASS_DESERIALIZE_BLOCK_ALL = "dubbo.security.serialize.blockAllClassExceptAllow";

        /** 字符串常量，取值为 {@code "dubbo.resolve.file"}。 */
        String DUBBO_RESOLVE_FILE = "dubbo.resolve.file";

        /** 字符串常量，取值为 {@code "DUBBO_IP_TO_REGISTRY"}。 */
        String DUBBO_IP_TO_REGISTRY = "DUBBO_IP_TO_REGISTRY";

        /** 字符串常量，取值为 {@code "dubbo.monitor.address"}。 */
        String DUBBO_MONITOR_ADDRESS = "dubbo.monitor.address";

        /** 参数键，取值为 {@code "dubbo.container"}。 */
        String DUBBO_CONTAINER_KEY = "dubbo.container";

        /** 参数键，取值为 {@code "dubbo.shutdown.hook"}。 */
        String DUBBO_SHUTDOWN_HOOK_KEY = "dubbo.shutdown.hook";

        /** 字符串常量，取值为 {@code "dubbo.spring.config"}。 */
        String DUBBO_SPRING_CONFIG = "dubbo.spring.config";

        /** 字符串常量，取值为 {@code "dubbo.mapping.cache.filePath"}。 */
        String DUBBO_MAPPING_CACHE_FILEPATH = "dubbo.mapping.cache.filePath";

        /** 字符串常量，取值为 {@code "dubbo.mapping.cache.fileName"}。 */
        String DUBBO_MAPPING_CACHE_FILENAME = "dubbo.mapping.cache.fileName";

        /** 字符串常量，取值为 {@code "dubbo.mapping.cache.entrySize"}。 */
        String DUBBO_MAPPING_CACHE_ENTRYSIZE = "dubbo.mapping.cache.entrySize";

        /** 字符串常量，取值为 {@code "dubbo.mapping.cache.maxFileSize"}。 */
        String DUBBO_MAPPING_CACHE_MAXFILESIZE = "dubbo.mapping.cache.maxFileSize";

        /** 字符串常量，取值为 {@code "dubbo.meta.cache.filePath"}。 */
        String DUBBO_META_CACHE_FILEPATH = "dubbo.meta.cache.filePath";

        /** 字符串常量，取值为 {@code "dubbo.meta.cache.fileName"}。 */
        String DUBBO_META_CACHE_FILENAME = "dubbo.meta.cache.fileName";

        /** 字符串常量，取值为 {@code "dubbo.meta.cache.entrySize"}。 */
        String DUBBO_META_CACHE_ENTRYSIZE = "dubbo.meta.cache.entrySize";

        /** 字符串常量，取值为 {@code "dubbo.meta.cache.maxFileSize"}。 */
        String DUBBO_META_CACHE_MAXFILESIZE = "dubbo.meta.cache.maxFileSize";

        /** 字符串常量，取值为 {@code "dubbo.application.use-secure-random-request-id"}。 */
        String DUBBO_USE_SECURE_RANDOM_ID = "dubbo.application.use-secure-random-request-id";

        /** 参数键，取值为 {@code "dubbo.protocol.default-close-timeout"}。 */
        String DUBBO_CLOSE_TIMEOUT_CONFIG_KEY = "dubbo.protocol.default-close-timeout";

        /** 参数键，取值为 {@code "dubbo.protocol.default-heartbeat"}。 */
        String DUBBO_HEARTBEAT_CONFIG_KEY = "dubbo.protocol.default-heartbeat";

        /** 字符串常量，取值为 {@code "DUBBO_DEFAULT_SERIALIZATION"}。 */
        String DUBBO_DEFAULT_REMOTING_SERIALIZATION_PROPERTY = "DUBBO_DEFAULT_SERIALIZATION";

        /** 字符串常量，取值为 {@code "dubbo.hessian.allowNonSerializable"}。 */
        String DUBBO_HESSIAN_ALLOW_NON_SERIALIZABLE = "dubbo.hessian.allowNonSerializable";

        /** 字符串常量，取值为 {@code "dubbo.application.hessian2.whitelist"}。 */
        String DUBBO_HESSIAN_WHITELIST = "dubbo.application.hessian2.whitelist";

        /** 字符串常量，取值为 {@code "dubbo.application.hessian2.allow"}。 */
        String DUBBO_HESSIAN_ALLOW = "dubbo.application.hessian2.allow";

        /** 字符串常量，取值为 {@code "dubbo.application.hessian2.deny"}。 */
        String DUBBO_HESSIAN_DENY = "dubbo.application.hessian2.deny";

        /** 参数键，取值为 {@code "dubbo.application.manual-register"}。 */
        String DUBBO_MANUAL_REGISTER_KEY = "dubbo.application.manual-register";

        /** 字符串常量，取值为 {@code "dubbo.compact.enable"}。 */
        String DUBBO2_COMPACT_ENABLE = "dubbo.compact.enable";
    }
}
