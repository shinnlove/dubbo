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
package org.apache.dubbo.remoting;

import java.util.Arrays;
import java.util.List;

/**
 * 远程通信使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface Constants {

    /** 参数键，取值为 {@code "buffer"}。 */
    String BUFFER_KEY = "buffer";

    /**
     * 默认缓冲区大小的取值为 {@code 8 * 1024}。
     *
     * default buffer size is 8k.
     */
    int DEFAULT_BUFFER_SIZE = 8 * 1024;

    /** 最大值缓冲区大小的取值为 {@code 16 * 1024}。 */
    int MAX_BUFFER_SIZE = 16 * 1024;

    /** 最小值缓冲区大小的取值为 {@code 1 * 1024}。 */
    int MIN_BUFFER_SIZE = 1 * 1024;

    /** 参数键，取值为 {@code "idle.timeout"}。 */
    String IDLE_TIMEOUT_KEY = "idle.timeout";

    /** 默认空闲超时时间的取值为 {@code 600 * 1000}。 */
    int DEFAULT_IDLE_TIMEOUT = 600 * 1000;

    /**
     * 参数键，取值为 {@code "accepts"}。
     *
     * max size of channel. default value is zero that means unlimited.
     */
    String ACCEPTS_KEY = "accepts";

    int DEFAULT_ACCEPTS = 0;

    /** 字符串常量，取值为 {@code "connect.queue.capacity"}。 */
    String CONNECT_QUEUE_CAPACITY = "connect.queue.capacity";

    /** 字符串常量，取值为 {@code "connect.queue.warning.size"}。 */
    String CONNECT_QUEUE_WARNING_SIZE = "connect.queue.warning.size";

    /** {@code DEFAULT_CONNECT_QUEUE_WARNING_SIZE}的取值为 {@code 1000}。 */
    int DEFAULT_CONNECT_QUEUE_WARNING_SIZE = 1000;

    /** 参数键，取值为 {@code "charset"}。 */
    String CHARSET_KEY = "charset";

    /** 字符串常量，取值为 {@code "UTF-8"}。 */
    String DEFAULT_CHARSET = "UTF-8";

    /**
     * Every heartbeat duration / HEARTBEAT_CHECK_TICK, check if a heartbeat should be sent. Every heartbeat timeout
     * duration / HEARTBEAT_CHECK_TICK, check if a connection should be closed on server side, and if reconnect on
     * client side
     */
    int HEARTBEAT_CHECK_TICK = 3;

    /**
     * the least heartbeat during is 1000 ms.
     */
    long LEAST_HEARTBEAT_DURATION = 1000;

    /**
     * the least reconnect during is 60000 ms.
     */
    long LEAST_RECONNECT_DURATION = 60000;

    /** 参数键，取值为 {@code "dubbo.application.least-reconnect-duration"}。 */
    String LEAST_RECONNECT_DURATION_KEY = "dubbo.application.least-reconnect-duration";

    /**
     * ticks per wheel.
     */
    int TICKS_PER_WHEEL = 128;

    /** 参数键，取值为 {@code "payload"}。 */
    String PAYLOAD_KEY = "payload";
    /**
     * 8M
     */
    int DEFAULT_PAYLOAD = 8 * 1024 * 1024;

    /** 参数键，取值为 {@code "connect.timeout"}。 */
    String CONNECT_TIMEOUT_KEY = "connect.timeout";

    /** {@code DEFAULT_CONNECT_TIMEOUT}的取值为 {@code 3000}。 */
    int DEFAULT_CONNECT_TIMEOUT = 3000;

    /** 参数键，取值为 {@code "serialization"}。 */
    String SERIALIZATION_KEY = "serialization";

    /**
     * 参数键，取值为 {@code "prefer.serialization"}。
     *
     * Prefer serialization
     */
    String PREFER_SERIALIZATION_KEY = "prefer.serialization";

    /** 参数键，取值为 {@code "codec"}。 */
    String CODEC_KEY = "codec";

    /** 参数键，取值为 {@code "codec.version"}。 */
    String CODEC_VERSION_KEY = "codec.version";

    /** 参数键，取值为 {@code "server"}。 */
    String SERVER_KEY = "server";

    /** 参数键，取值为 {@code "ispuserver"}。 */
    String IS_PU_SERVER_KEY = "ispuserver";

    /** 参数键，取值为 {@code "client"}。 */
    String CLIENT_KEY = "client";

    /** 字符串常量，取值为 {@code "netty"}。 */
    String DEFAULT_REMOTING_CLIENT = "netty";

    /** 参数键，取值为 {@code "transporter"}。 */
    String TRANSPORTER_KEY = "transporter";

    /** 字符串常量，取值为 {@code "netty"}。 */
    String DEFAULT_TRANSPORTER = "netty";

    /** 参数键，取值为 {@code "exchanger"}。 */
    String EXCHANGER_KEY = "exchanger";

    /** 字符串常量，取值为 {@code "header"}。 */
    String DEFAULT_EXCHANGER = "header";

    /** 参数键，取值为 {@code "dispacther"}。 */
    String DISPACTHER_KEY = "dispacther";

    int DEFAULT_IO_THREADS = Math.min(Runtime.getRuntime().availableProcessors() + 1, 32);

    /** 字符串常量，取值为 {@code "NettyServerBoss"}。 */
    String EVENT_LOOP_BOSS_POOL_NAME = "NettyServerBoss";

    /** 字符串常量，取值为 {@code "NettyServerWorker"}。 */
    String EVENT_LOOP_WORKER_POOL_NAME = "NettyServerWorker";

    /** 参数键，取值为 {@code "bind.ip"}。 */
    String BIND_IP_KEY = "bind.ip";

    /** 参数键，取值为 {@code "bind.port"}。 */
    String BIND_PORT_KEY = "bind.port";

    /** 字符串常量，取值为 {@code "bind.retry.times"}。 */
    String BIND_RETRY_TIMES = "bind.retry.times";

    /** 字符串常量，取值为 {@code "bind.retry.interval"}。 */
    String BIND_RETRY_INTERVAL = "bind.retry.interval";

    /** 参数键，取值为 {@code "sent"}。 */
    String SENT_KEY = "sent";

    /** 参数键，取值为 {@code "dispatcher"}。 */
    String DISPATCHER_KEY = "dispatcher";

    /** 参数键，取值为 {@code "channel.readonly"}。 */
    String CHANNEL_ATTRIBUTE_READONLY_KEY = "channel.readonly";

    /** 参数键，取值为 {@code "channel.readonly.sent"}。 */
    String CHANNEL_READONLYEVENT_SENT_KEY = "channel.readonly.sent";

    /** 参数键，取值为 {@code "channel.readonly.send"}。 */
    String CHANNEL_SEND_READONLYEVENT_KEY = "channel.readonly.send";

    /** 参数键，取值为 {@code "reconnect"}。 */
    String RECONNECT_KEY = "reconnect";

    int DEFAULT_RECONNECT_PERIOD = 2000;

    /** 参数键，取值为 {@code "channel.shutdown.timeout"}。 */
    String CHANNEL_SHUTDOWN_TIMEOUT_KEY = "channel.shutdown.timeout";

    /** 参数键，取值为 {@code "send.reconnect"}。 */
    String SEND_RECONNECT_KEY = "send.reconnect";

    /** 参数键，取值为 {@code "check"}。 */
    String CHECK_KEY = "check";

    /** 参数键，取值为 {@code "prompt"}。 */
    String PROMPT_KEY = "prompt";

    String DEFAULT_PROMPT = "dubbo>";

    /** 参数键，取值为 {@code "telnet"}。 */
    String TELNET_KEY = "telnet";

    /** 参数键，取值为 {@code "heartbeat"}。 */
    String HEARTBEAT_KEY = "heartbeat";

    int DEFAULT_HEARTBEAT = 60 * 1000;

    /** 参数键，取值为 {@code "heartbeat.timeout"}。 */
    String HEARTBEAT_TIMEOUT_KEY = "heartbeat.timeout";

    /** 参数键，取值为 {@code "close.timeout"}。 */
    String CLOSE_TIMEOUT_KEY = "close.timeout";

    /** 参数键，取值为 {@code "connections"}。 */
    String CONNECTIONS_KEY = "connections";

    int DEFAULT_BACKLOG = 1024;

    /** 字符串常量，取值为 {@code "Connection"}。 */
    String CONNECTION = "Connection";

    /** 字符串常量，取值为 {@code "keep-alive"}。 */
    String KEEP_ALIVE = "keep-alive";

    /** 字符串常量，取值为 {@code "Keep-Alive"}。 */
    String KEEP_ALIVE_HEADER = "Keep-Alive";

    /** 字符串常量，取值为 {@code "ok-http"}。 */
    String OK_HTTP = "ok-http";

    /** 字符串常量，取值为 {@code "url-connection"}。 */
    String URL_CONNECTION = "url-connection";

    /** 字符串常量，取值为 {@code "apache-http-client"}。 */
    String APACHE_HTTP_CLIENT = "apache-http-client";

    /** 字符串常量，取值为 {@code "netty4"}。 */
    String PORT_UNIFICATION_NETTY4_SERVER = "netty4";

    List<String> REST_SERVER = Arrays.asList("jetty", "tomcat", "netty");

    /** 参数键，取值为 {@code "content-length"}。 */
    String CONTENT_LENGTH_KEY = "content-length";

    /** 参数键，取值为 {@code "ssl-session"}。 */
    String SSL_SESSION_KEY = "ssl-session";

    /** 字符串常量，取值为 {@code "connectionHandler"}。 */
    String CONNECTION_HANDLER_NAME = "connectionHandler";
}
