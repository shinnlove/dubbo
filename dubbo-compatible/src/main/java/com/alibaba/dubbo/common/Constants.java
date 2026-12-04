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
package com.alibaba.dubbo.common;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.constants.FilterConstants;
import org.apache.dubbo.common.constants.QosConstants;
import org.apache.dubbo.common.constants.RegistryConstants;
import org.apache.dubbo.common.constants.RemotingConstants;

import java.util.concurrent.ExecutorService;
import java.util.regex.Pattern;

/**
 * Dubbo 公共组件使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
@Deprecated
public class Constants
        implements CommonConstants,
                QosConstants,
                FilterConstants,
                RegistryConstants,
                RemotingConstants,
                org.apache.dubbo.config.Constants,
                org.apache.dubbo.remoting.Constants,
                org.apache.dubbo.rpc.cluster.Constants,
                org.apache.dubbo.monitor.Constants,
                org.apache.dubbo.rpc.Constants,
                org.apache.dubbo.rpc.protocol.dubbo.Constants,
                org.apache.dubbo.common.serialize.Constants,
                org.apache.dubbo.common.config.configcenter.Constants,
                org.apache.dubbo.metadata.report.support.Constants,
                org.apache.dubbo.registry.Constants {
    /** 字符串常量，取值为 {@code "provider"}。 */
    public static final String PROVIDER = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    public static final String CONSUMER = "consumer";

    /** 字符串常量，取值为 {@code "register"}。 */
    public static final String REGISTER = "register";

    /** 字符串常量，取值为 {@code "unregister"}。 */
    public static final String UNREGISTER = "unregister";

    /** 字符串常量，取值为 {@code "subscribe"}。 */
    public static final String SUBSCRIBE = "subscribe";

    /** 字符串常量，取值为 {@code "unsubscribe"}。 */
    public static final String UNSUBSCRIBE = "unsubscribe";

    /** 参数键，取值为 {@code "category"}。 */
    public static final String CATEGORY_KEY = "category";

    /** 字符串常量，取值为 {@code "providers"}。 */
    public static final String PROVIDERS_CATEGORY = "providers";

    /** 字符串常量，取值为 {@code "consumers"}。 */
    public static final String CONSUMERS_CATEGORY = "consumers";

    /** 字符串常量，取值为 {@code "routers"}。 */
    public static final String ROUTERS_CATEGORY = "routers";

    /** 字符串常量，取值为 {@code "configurators"}。 */
    public static final String CONFIGURATORS_CATEGORY = "configurators";

    public static final String DEFAULT_CATEGORY = PROVIDERS_CATEGORY;

    /** 参数键，取值为 {@code "enabled"}。 */
    public static final String ENABLED_KEY = "enabled";

    /** 参数键，取值为 {@code "disabled"}。 */
    public static final String DISABLED_KEY = "disabled";

    /** 参数键，取值为 {@code "validation"}。 */
    public static final String VALIDATION_KEY = "validation";

    /** 参数键，取值为 {@code "cache"}。 */
    public static final String CACHE_KEY = "cache";

    /** 参数键，取值为 {@code "dynamic"}。 */
    public static final String DYNAMIC_KEY = "dynamic";

    /** 参数键，取值为 {@code "dubbo.properties.file"}。 */
    public static final String DUBBO_PROPERTIES_KEY = "dubbo.properties.file";

    /** 字符串常量，取值为 {@code "dubbo.properties"}。 */
    public static final String DEFAULT_DUBBO_PROPERTIES = "dubbo.properties";

    /** 参数键，取值为 {@code "sent"}。 */
    public static final String SENT_KEY = "sent";

    public static final boolean DEFAULT_SENT = false;

    /** 字符串常量，取值为 {@code "registry"}。 */
    public static final String REGISTRY_PROTOCOL = "registry";

    public static final String $INVOKE = "$invoke";

    public static final String $ECHO = "$echo";

    public static final int DEFAULT_IO_THREADS = Runtime.getRuntime().availableProcessors() + 1;

    /** 字符串常量，取值为 {@code "javassist"}。 */
    public static final String DEFAULT_PROXY = "javassist";

    public static final int DEFAULT_PAYLOAD = 8 * 1024 * 1024;

    /** 字符串常量，取值为 {@code "failover"}。 */
    public static final String DEFAULT_CLUSTER = "failover";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    public static final String DEFAULT_DIRECTORY = "dubbo";

    /** 字符串常量，取值为 {@code "random"}。 */
    public static final String DEFAULT_LOADBALANCE = "random";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    public static final String DEFAULT_PROTOCOL = "dubbo";

    /** 字符串常量，取值为 {@code "header"}。 */
    public static final String DEFAULT_EXCHANGER = "header";

    /** 字符串常量，取值为 {@code "netty"}。 */
    public static final String DEFAULT_TRANSPORTER = "netty";

    /** 字符串常量，取值为 {@code "netty"}。 */
    public static final String DEFAULT_REMOTING_SERVER = "netty";

    /** 字符串常量，取值为 {@code "netty"}。 */
    public static final String DEFAULT_REMOTING_CLIENT = "netty";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    public static final String DEFAULT_REMOTING_CODEC = "dubbo";

    /** 字符串常量，取值为 {@code "hessian2"}。 */
    public static final String DEFAULT_REMOTING_SERIALIZATION = "hessian2";

    /** 字符串常量，取值为 {@code "servlet"}。 */
    public static final String DEFAULT_HTTP_SERVER = "servlet";

    /** 字符串常量，取值为 {@code "jdk"}。 */
    public static final String DEFAULT_HTTP_CLIENT = "jdk";

    /** 字符串常量，取值为 {@code "json"}。 */
    public static final String DEFAULT_HTTP_SERIALIZATION = "json";

    /** 字符串常量，取值为 {@code "UTF-8"}。 */
    public static final String DEFAULT_CHARSET = "UTF-8";

    /** 默认权重的取值为 {@code 100}。 */
    public static final int DEFAULT_WEIGHT = 100;

    public static final int DEFAULT_FORKS = 2;

    /** 字符串常量，取值为 {@code "Dubbo"}。 */
    public static final String DEFAULT_THREAD_NAME = "Dubbo";

    public static final int DEFAULT_CORE_THREADS = 0;

    public static final int DEFAULT_THREADS = 200;

    public static final int DEFAULT_QUEUES = 0;

    public static final int DEFAULT_ALIVE = 60 * 1000;

    public static final int DEFAULT_CONNECTIONS = 0;

    public static final int DEFAULT_ACCEPTS = 0;

    /** 默认空闲超时时间的取值为 {@code 600 * 1000}。 */
    public static final int DEFAULT_IDLE_TIMEOUT = 600 * 1000;

    public static final int DEFAULT_HEARTBEAT = 60 * 1000;

    /** 默认超时时间的取值为 {@code 1000}。 */
    public static final int DEFAULT_TIMEOUT = 1000;

    /** {@code DEFAULT_CONNECT_TIMEOUT}的取值为 {@code 3000}。 */
    public static final int DEFAULT_CONNECT_TIMEOUT = 3000;

    /** 默认重试次数的取值为 {@code 2}。 */
    public static final int DEFAULT_RETRIES = 2;

    /** 默认缓冲区大小的取值为 {@code 8 * 1024}。 */
    public static final int DEFAULT_BUFFER_SIZE = 8 * 1024;

    /** 最大值缓冲区大小的取值为 {@code 16 * 1024}。 */
    public static final int MAX_BUFFER_SIZE = 16 * 1024;

    /** 最小值缓冲区大小的取值为 {@code 1 * 1024}。 */
    public static final int MIN_BUFFER_SIZE = 1 * 1024;

    public static final String REMOVE_VALUE_PREFIX = "-";

    public static final String HIDE_KEY_PREFIX = ".";

    /** 字符串常量，取值为 {@code "default."}。 */
    public static final String DEFAULT_KEY_PREFIX = "default.";

    /** 参数键，取值为 {@code "default"}。 */
    public static final String DEFAULT_KEY = "default";

    /** 参数键，取值为 {@code "loadbalance"}。 */
    public static final String LOADBALANCE_KEY = "loadbalance";

    /** 参数键，取值为 {@code "router"}。 */
    public static final String ROUTER_KEY = "router";

    /** 参数键，取值为 {@code "cluster"}。 */
    public static final String CLUSTER_KEY = "cluster";

    /** 参数键，取值为 {@code "registry"}。 */
    public static final String REGISTRY_KEY = "registry";

    /** 参数键，取值为 {@code "monitor"}。 */
    public static final String MONITOR_KEY = "monitor";

    /** 参数键，取值为 {@code "side"}。 */
    public static final String SIDE_KEY = "side";

    /** 字符串常量，取值为 {@code "provider"}。 */
    public static final String PROVIDER_SIDE = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    public static final String CONSUMER_SIDE = "consumer";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    public static final String DEFAULT_REGISTRY = "dubbo";

    /** 参数键，取值为 {@code "backup"}。 */
    public static final String BACKUP_KEY = "backup";

    /** 参数键，取值为 {@code "directory"}。 */
    public static final String DIRECTORY_KEY = "directory";

    /** 参数键，取值为 {@code "deprecated"}。 */
    public static final String DEPRECATED_KEY = "deprecated";

    /** 参数键，取值为 {@code "anyhost"}。 */
    public static final String ANYHOST_KEY = "anyhost";

    public static final String ANYHOST_VALUE = "0.0.0.0";

    /** 参数键，取值为 {@code "localhost"}。 */
    public static final String LOCALHOST_KEY = "localhost";

    public static final String LOCALHOST_VALUE = "127.0.0.1";

    /** 参数键，取值为 {@code "application"}。 */
    public static final String APPLICATION_KEY = "application";

    /** 参数键，取值为 {@code "local"}。 */
    public static final String LOCAL_KEY = "local";

    /** 参数键，取值为 {@code "stub"}。 */
    public static final String STUB_KEY = "stub";

    /** 参数键，取值为 {@code "mock"}。 */
    public static final String MOCK_KEY = "mock";

    /** 参数键，取值为 {@code "protocol"}。 */
    public static final String PROTOCOL_KEY = "protocol";

    /** 参数键，取值为 {@code "proxy"}。 */
    public static final String PROXY_KEY = "proxy";

    /** 参数键，取值为 {@code "weight"}。 */
    public static final String WEIGHT_KEY = "weight";

    /** 参数键，取值为 {@code "forks"}。 */
    public static final String FORKS_KEY = "forks";

    /** 字符串常量，取值为 {@code "limited"}。 */
    public static final String DEFAULT_THREADPOOL = "limited";

    /** 字符串常量，取值为 {@code "cached"}。 */
    public static final String DEFAULT_CLIENT_THREADPOOL = "cached";

    /** 参数键，取值为 {@code "threadpool"}。 */
    public static final String THREADPOOL_KEY = "threadpool";

    /** 参数键，取值为 {@code "threadname"}。 */
    public static final String THREAD_NAME_KEY = "threadname";

    /** 参数键，取值为 {@code "iothreads"}。 */
    public static final String IO_THREADS_KEY = "iothreads";

    /** 参数键，取值为 {@code "corethreads"}。 */
    public static final String CORE_THREADS_KEY = "corethreads";

    /** 参数键，取值为 {@code "threads"}。 */
    public static final String THREADS_KEY = "threads";

    /** 参数键，取值为 {@code "queues"}。 */
    public static final String QUEUES_KEY = "queues";

    /** 参数键，取值为 {@code "alive"}。 */
    public static final String ALIVE_KEY = "alive";

    /** 参数键，取值为 {@code "executes"}。 */
    public static final String EXECUTES_KEY = "executes";

    /** 参数键，取值为 {@code "buffer"}。 */
    public static final String BUFFER_KEY = "buffer";

    /** 参数键，取值为 {@code "payload"}。 */
    public static final String PAYLOAD_KEY = "payload";

    /** 参数键，取值为 {@code "reference.filter"}。 */
    public static final String REFERENCE_FILTER_KEY = "reference.filter";

    /** 参数键，取值为 {@code "invoker.listener"}。 */
    public static final String INVOKER_LISTENER_KEY = "invoker.listener";

    /** 参数键，取值为 {@code "service.filter"}。 */
    public static final String SERVICE_FILTER_KEY = "service.filter";

    /** 参数键，取值为 {@code "exporter.listener"}。 */
    public static final String EXPORTER_LISTENER_KEY = "exporter.listener";

    /** 参数键，取值为 {@code "accesslog"}。 */
    public static final String ACCESS_LOG_KEY = "accesslog";

    /** 参数键，取值为 {@code "actives"}。 */
    public static final String ACTIVES_KEY = "actives";

    /** 参数键，取值为 {@code "connections"}。 */
    public static final String CONNECTIONS_KEY = "connections";

    /** 参数键，取值为 {@code "accepts"}。 */
    public static final String ACCEPTS_KEY = "accepts";

    /** 参数键，取值为 {@code "idle.timeout"}。 */
    public static final String IDLE_TIMEOUT_KEY = "idle.timeout";

    /** 参数键，取值为 {@code "heartbeat"}。 */
    public static final String HEARTBEAT_KEY = "heartbeat";

    /** 参数键，取值为 {@code "heartbeat.timeout"}。 */
    public static final String HEARTBEAT_TIMEOUT_KEY = "heartbeat.timeout";

    /** 参数键，取值为 {@code "connect.timeout"}。 */
    public static final String CONNECT_TIMEOUT_KEY = "connect.timeout";

    /** 参数键，取值为 {@code "timeout"}。 */
    public static final String TIMEOUT_KEY = "timeout";

    /** 参数键，取值为 {@code "retries"}。 */
    public static final String RETRIES_KEY = "retries";

    /** 参数键，取值为 {@code "prompt"}。 */
    public static final String PROMPT_KEY = "prompt";

    public static final String DEFAULT_PROMPT = "dubbo>";

    /** 参数键，取值为 {@code "codec"}。 */
    public static final String CODEC_KEY = "codec";

    /** 参数键，取值为 {@code "serialization"}。 */
    public static final String SERIALIZATION_KEY = "serialization";

    /** 参数键，取值为 {@code "exchanger"}。 */
    public static final String EXCHANGER_KEY = "exchanger";

    /** 参数键，取值为 {@code "transporter"}。 */
    public static final String TRANSPORTER_KEY = "transporter";

    /** 参数键，取值为 {@code "server"}。 */
    public static final String SERVER_KEY = "server";

    /** 参数键，取值为 {@code "client"}。 */
    public static final String CLIENT_KEY = "client";

    /** 参数键，取值为 {@code "id"}。 */
    public static final String ID_KEY = "id";

    /** 参数键，取值为 {@code "async"}。 */
    public static final String ASYNC_KEY = "async";

    /** 参数键，取值为 {@code "return"}。 */
    public static final String RETURN_KEY = "return";

    /** 参数键，取值为 {@code "token"}。 */
    public static final String TOKEN_KEY = "token";

    /** 参数键，取值为 {@code "method"}。 */
    public static final String METHOD_KEY = "method";

    /** 参数键，取值为 {@code "methods"}。 */
    public static final String METHODS_KEY = "methods";

    /** 参数键，取值为 {@code "charset"}。 */
    public static final String CHARSET_KEY = "charset";

    /** 参数键，取值为 {@code "reconnect"}。 */
    public static final String RECONNECT_KEY = "reconnect";

    /** 参数键，取值为 {@code "send.reconnect"}。 */
    public static final String SEND_RECONNECT_KEY = "send.reconnect";

    public static final int DEFAULT_RECONNECT_PERIOD = 2000;

    /** 参数键，取值为 {@code "shutdown.timeout"}。 */
    public static final String SHUTDOWN_TIMEOUT_KEY = "shutdown.timeout";

    /** {@code DEFAULT_SHUTDOWN_TIMEOUT}的取值为 {@code 1000 * 60 * 15}。 */
    public static final int DEFAULT_SHUTDOWN_TIMEOUT = 1000 * 60 * 15;

    /** 参数键，取值为 {@code "pid"}。 */
    public static final String PID_KEY = "pid";

    /** 参数键，取值为 {@code "timestamp"}。 */
    public static final String TIMESTAMP_KEY = "timestamp";

    /** 参数键，取值为 {@code "warmup"}。 */
    public static final String WARMUP_KEY = "warmup";

    public static final int DEFAULT_WARMUP = 10 * 60 * 1000;

    /** 参数键，取值为 {@code "check"}。 */
    public static final String CHECK_KEY = "check";

    /** 参数键，取值为 {@code "register"}。 */
    public static final String REGISTER_KEY = "register";

    /** 参数键，取值为 {@code "subscribe"}。 */
    public static final String SUBSCRIBE_KEY = "subscribe";

    /** 参数键，取值为 {@code "group"}。 */
    public static final String GROUP_KEY = "group";

    /** 参数键，取值为 {@code "path"}。 */
    public static final String PATH_KEY = "path";

    /** 参数键，取值为 {@code "interface"}。 */
    public static final String INTERFACE_KEY = "interface";

    /** 参数键，取值为 {@code "generic"}。 */
    public static final String GENERIC_KEY = "generic";

    /** 参数键，取值为 {@code "file"}。 */
    public static final String FILE_KEY = "file";

    /** 参数键，取值为 {@code "wait"}。 */
    public static final String WAIT_KEY = "wait";

    /** 参数键，取值为 {@code "classifier"}。 */
    public static final String CLASSIFIER_KEY = "classifier";

    /** 参数键，取值为 {@code "version"}。 */
    public static final String VERSION_KEY = "version";

    /** 参数键，取值为 {@code "revision"}。 */
    public static final String REVISION_KEY = "revision";

    /** 参数键，取值为 {@code "dubbo"}。 */
    public static final String DUBBO_VERSION_KEY = "dubbo";

    /** 参数键，取值为 {@code "hessian.version"}。 */
    public static final String HESSIAN_VERSION_KEY = "hessian.version";

    /** 参数键，取值为 {@code "dispatcher"}。 */
    public static final String DISPATCHER_KEY = "dispatcher";

    /** 参数键，取值为 {@code "channel.handler"}。 */
    public static final String CHANNEL_HANDLER_KEY = "channel.handler";

    /** 字符串常量，取值为 {@code "default"}。 */
    public static final String DEFAULT_CHANNEL_HANDLER = "default";

    public static final String ANY_VALUE = "*";

    public static final String COMMA_SEPARATOR = ",";

    public static final Pattern COMMA_SPLIT_PATTERN = Pattern.compile("\\s*[,]+\\s*");

    public static final String PATH_SEPARATOR = "/";

    public static final String REGISTRY_SEPARATOR = "|";

    public static final Pattern REGISTRY_SPLIT_PATTERN = Pattern.compile("\\s*[|;]+\\s*");

    public static final String SEMICOLON_SEPARATOR = ";";

    public static final Pattern SEMICOLON_SPLIT_PATTERN = Pattern.compile("\\s*[;]+\\s*");

    /** 字符串常量，取值为 {@code "connect.queue.capacity"}。 */
    public static final String CONNECT_QUEUE_CAPACITY = "connect.queue.capacity";

    /** 字符串常量，取值为 {@code "connect.queue.warning.size"}。 */
    public static final String CONNECT_QUEUE_WARNING_SIZE = "connect.queue.warning.size";

    /** {@code DEFAULT_CONNECT_QUEUE_WARNING_SIZE}的取值为 {@code 1000}。 */
    public static final int DEFAULT_CONNECT_QUEUE_WARNING_SIZE = 1000;

    /** 参数键，取值为 {@code "channel.readonly"}。 */
    public static final String CHANNEL_ATTRIBUTE_READONLY_KEY = "channel.readonly";

    /** 参数键，取值为 {@code "channel.readonly.sent"}。 */
    public static final String CHANNEL_READONLYEVENT_SENT_KEY = "channel.readonly.sent";

    /** 参数键，取值为 {@code "channel.readonly.send"}。 */
    public static final String CHANNEL_SEND_READONLYEVENT_KEY = "channel.readonly.send";

    /** 字符串常量，取值为 {@code "count"}。 */
    public static final String COUNT_PROTOCOL = "count";

    /** 字符串常量，取值为 {@code "trace"}。 */
    public static final String TRACE_PROTOCOL = "trace";

    /** 字符串常量，取值为 {@code "empty"}。 */
    public static final String EMPTY_PROTOCOL = "empty";

    /** 字符串常量，取值为 {@code "admin"}。 */
    public static final String ADMIN_PROTOCOL = "admin";

    /** 字符串常量，取值为 {@code "provider"}。 */
    public static final String PROVIDER_PROTOCOL = "provider";

    /** 字符串常量，取值为 {@code "consumer"}。 */
    public static final String CONSUMER_PROTOCOL = "consumer";

    /** 字符串常量，取值为 {@code "route"}。 */
    public static final String ROUTE_PROTOCOL = "route";

    /** 字符串常量，取值为 {@code "script"}。 */
    public static final String SCRIPT_PROTOCOL = "script";

    /** 字符串常量，取值为 {@code "condition"}。 */
    public static final String CONDITION_PROTOCOL = "condition";

    /** 字符串常量，取值为 {@code "mock"}。 */
    public static final String MOCK_PROTOCOL = "mock";

    /** 字符串常量，取值为 {@code "return "}。 */
    public static final String RETURN_PREFIX = "return ";

    /** 字符串常量，取值为 {@code "throw"}。 */
    public static final String THROW_PREFIX = "throw";

    /** 字符串常量，取值为 {@code "fail:"}。 */
    public static final String FAIL_PREFIX = "fail:";

    /** 字符串常量，取值为 {@code "force:"}。 */
    public static final String FORCE_PREFIX = "force:";

    /** 参数键，取值为 {@code "force"}。 */
    public static final String FORCE_KEY = "force";

    /** 参数键，取值为 {@code "merger"}。 */
    public static final String MERGER_KEY = "merger";

    /** 参数键，取值为 {@code "cluster.availablecheck"}。 */
    public static final String CLUSTER_AVAILABLE_CHECK_KEY = "cluster.availablecheck";

    public static final boolean DEFAULT_CLUSTER_AVAILABLE_CHECK = true;

    /** 参数键，取值为 {@code "sticky"}。 */
    public static final String CLUSTER_STICKY_KEY = "sticky";

    public static final boolean DEFAULT_CLUSTER_STICKY = false;

    /** 参数键，取值为 {@code "lazy"}。 */
    public static final String LAZY_CONNECT_KEY = "lazy";

    /** 参数键，取值为 {@code "connect.lazy.initial.state"}。 */
    public static final String LAZY_CONNECT_INITIAL_STATE_KEY = "connect.lazy.initial.state";

    public static final boolean DEFAULT_LAZY_CONNECT_INITIAL_STATE = true;

    /** 参数键，取值为 {@code "save.file"}。 */
    public static final String REGISTRY_FILESAVE_SYNC_KEY = "save.file";

    /** 参数键，取值为 {@code "retry.period"}。 */
    public static final String REGISTRY_RETRY_PERIOD_KEY = "retry.period";

    public static final int DEFAULT_REGISTRY_RETRY_PERIOD = 5 * 1000;

    /** 参数键，取值为 {@code "reconnect.period"}。 */
    public static final String REGISTRY_RECONNECT_PERIOD_KEY = "reconnect.period";

    public static final int DEFAULT_REGISTRY_RECONNECT_PERIOD = 3 * 1000;

    /** 参数键，取值为 {@code "session"}。 */
    public static final String SESSION_TIMEOUT_KEY = "session";

    /** {@code DEFAULT_SESSION_TIMEOUT}的取值为 {@code 60 * 1000}。 */
    public static final int DEFAULT_SESSION_TIMEOUT = 60 * 1000;

    /** 参数键，取值为 {@code "export"}。 */
    public static final String EXPORT_KEY = "export";

    /** 参数键，取值为 {@code "refer"}。 */
    public static final String REFER_KEY = "refer";

    /** 参数键，取值为 {@code "callback.service.instid"}。 */
    public static final String CALLBACK_SERVICE_KEY = "callback.service.instid";

    /** 参数键，取值为 {@code "callbacks"}。 */
    public static final String CALLBACK_INSTANCES_LIMIT_KEY = "callbacks";

    public static final int DEFAULT_CALLBACK_INSTANCES = 1;

    /** 参数键，取值为 {@code "callback.service.proxy"}。 */
    public static final String CALLBACK_SERVICE_PROXY_KEY = "callback.service.proxy";

    /** 字符串常量，取值为 {@code "is_callback_service"}。 */
    public static final String IS_CALLBACK_SERVICE = "is_callback_service";

    /** 参数键，取值为 {@code "channel.callback.invokers.key"}。 */
    public static final String CHANNEL_CALLBACK_KEY = "channel.callback.invokers.key";

    /** 参数键，取值为 {@code "dubbo.service.shutdown.wait.seconds"}。 */
    @Deprecated
    public static final String SHUTDOWN_WAIT_SECONDS_KEY = "dubbo.service.shutdown.wait.seconds";

    /** 参数键，取值为 {@code "dubbo.service.shutdown.wait"}。 */
    public static final String SHUTDOWN_WAIT_KEY = "dubbo.service.shutdown.wait";

    /** 参数键，取值为 {@code "isserver"}。 */
    public static final String IS_SERVER_KEY = "isserver";

    /** {@code DEFAULT_SERVER_SHUTDOWN_TIMEOUT}的取值为 {@code 10000}。 */
    public static final int DEFAULT_SERVER_SHUTDOWN_TIMEOUT = 10000;

    /** 参数键，取值为 {@code "onconnect"}。 */
    public static final String ON_CONNECT_KEY = "onconnect";

    /** 参数键，取值为 {@code "ondisconnect"}。 */
    public static final String ON_DISCONNECT_KEY = "ondisconnect";

    /** 参数键，取值为 {@code "oninvoke.method"}。 */
    public static final String ON_INVOKE_METHOD_KEY = "oninvoke.method";

    /** 参数键，取值为 {@code "onreturn.method"}。 */
    public static final String ON_RETURN_METHOD_KEY = "onreturn.method";

    /** 参数键，取值为 {@code "onthrow.method"}。 */
    public static final String ON_THROW_METHOD_KEY = "onthrow.method";

    /** 参数键，取值为 {@code "oninvoke.instance"}。 */
    public static final String ON_INVOKE_INSTANCE_KEY = "oninvoke.instance";

    /** 参数键，取值为 {@code "onreturn.instance"}。 */
    public static final String ON_RETURN_INSTANCE_KEY = "onreturn.instance";

    /** 参数键，取值为 {@code "onthrow.instance"}。 */
    public static final String ON_THROW_INSTANCE_KEY = "onthrow.instance";

    /** 字符串常量，取值为 {@code "override"}。 */
    public static final String OVERRIDE_PROTOCOL = "override";

    /** 参数键，取值为 {@code "priority"}。 */
    public static final String PRIORITY_KEY = "priority";

    /** 参数键，取值为 {@code "rule"}。 */
    public static final String RULE_KEY = "rule";

    /** 参数键，取值为 {@code "type"}。 */
    public static final String TYPE_KEY = "type";

    /** 参数键，取值为 {@code "runtime"}。 */
    public static final String RUNTIME_KEY = "runtime";

    /** 字符串常量，取值为 {@code "clean"}。 */
    public static final String ROUTER_TYPE_CLEAR = "clean";

    /** 参数键，取值为 {@code "javascript"}。 */
    public static final String DEFAULT_SCRIPT_TYPE_KEY = "javascript";

    /** 参数键，取值为 {@code "dubbo.stub.event"}。 */
    public static final String STUB_EVENT_KEY = "dubbo.stub.event";

    public static final boolean DEFAULT_STUB_EVENT = false;

    /** 参数键，取值为 {@code "dubbo.stub.event.methods"}。 */
    public static final String STUB_EVENT_METHODS_KEY = "dubbo.stub.event.methods";

    /** 字符串常量，取值为 {@code "invocation.need.mock"}。 */
    public static final String INVOCATION_NEED_MOCK = "invocation.need.mock";

    /** 字符串常量，取值为 {@code "injvm"}。 */
    public static final String LOCAL_PROTOCOL = "injvm";

    /** 参数键，取值为 {@code "invocationid.autoattach"}。 */
    public static final String AUTO_ATTACH_INVOCATIONID_KEY = "invocationid.autoattach";

    /** 参数键，取值为 {@code "scope"}。 */
    public static final String SCOPE_KEY = "scope";

    /** 字符串常量，取值为 {@code "local"}。 */
    public static final String SCOPE_LOCAL = "local";

    /** 字符串常量，取值为 {@code "remote"}。 */
    public static final String SCOPE_REMOTE = "remote";

    /** 字符串常量，取值为 {@code "none"}。 */
    public static final String SCOPE_NONE = "none";

    /** 字符串常量，取值为 {@code "napoli"}。 */
    public static final String RELIABLE_PROTOCOL = "napoli";

    /** 参数键，取值为 {@code "tps"}。 */
    public static final String TPS_LIMIT_RATE_KEY = "tps";

    /** 参数键，取值为 {@code "tps.interval"}。 */
    public static final String TPS_LIMIT_INTERVAL_KEY = "tps.interval";

    /** {@code DEFAULT_TPS_LIMIT_INTERVAL}的取值为 {@code 60 * 1000}。 */
    public static final long DEFAULT_TPS_LIMIT_INTERVAL = 60 * 1000;

    /** 参数键，取值为 {@code "decode.in.io"}。 */
    public static final String DECODE_IN_IO_THREAD_KEY = "decode.in.io";

    public static final boolean DEFAULT_DECODE_IN_IO_THREAD = true;

    /** 参数键，取值为 {@code "input"}。 */
    public static final String INPUT_KEY = "input";

    /** 参数键，取值为 {@code "output"}。 */
    public static final String OUTPUT_KEY = "output";

    public static final String EXECUTOR_SERVICE_COMPONENT_KEY = ExecutorService.class.getName();

    /** 字符串常量，取值为 {@code "nativejava"}。 */
    public static final String GENERIC_SERIALIZATION_NATIVE_JAVA = "nativejava";

    /** 字符串常量，取值为 {@code "true"}。 */
    public static final String GENERIC_SERIALIZATION_DEFAULT = "true";

    /** 参数键，取值为 {@code "connected"}。 */
    public static final String INVOKER_CONNECTED_KEY = "connected";

    /** 参数键，取值为 {@code "inside.invokers"}。 */
    public static final String INVOKER_INSIDE_INVOKERS_KEY = "inside.invokers";

    /** 参数键，取值为 {@code "inside.invoker.count"}。 */
    public static final String INVOKER_INSIDE_INVOKER_COUNT_KEY = "inside.invoker.count";

    /** 字符串常量，取值为 {@code "cluster.switch.factor"}。 */
    public static final String CLUSTER_SWITCH_FACTOR = "cluster.switch.factor";

    /** 字符串常量，取值为 {@code "cluster.switch.log.error"}。 */
    public static final String CLUSTER_SWITCH_LOG_ERROR = "cluster.switch.log.error";

    public static final double DEFAULT_CLUSTER_SWITCH_FACTOR = 2;

    /** 参数键，取值为 {@code "dispather"}。 */
    public static final String DISPATHER_KEY = "dispather";
}
