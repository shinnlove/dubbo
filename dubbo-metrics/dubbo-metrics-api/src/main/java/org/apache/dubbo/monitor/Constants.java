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
package org.apache.dubbo.monitor;

/**
 * 调用监控使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
@Deprecated
public interface Constants {
    /** 字符串常量，取值为 {@code "dubbo.provider"}。 */
    String DUBBO_PROVIDER = "dubbo.provider";

    /** 字符串常量，取值为 {@code "dubbo.consumer"}。 */
    String DUBBO_CONSUMER = "dubbo.consumer";

    /** 字符串常量，取值为 {@code "dubbo.provider.method"}。 */
    String DUBBO_PROVIDER_METHOD = "dubbo.provider.method";

    /** 字符串常量，取值为 {@code "dubbo.consumer.method"}。 */
    String DUBBO_CONSUMER_METHOD = "dubbo.consumer.method";

    /** 字符串常量，取值为 {@code "service"}。 */
    String SERVICE = "service";

    /** 字符串常量，取值为 {@code "dubbo"}。 */
    String DUBBO_GROUP = "dubbo";

    /** 字符串常量，取值为 {@code "logstat"}。 */
    String LOGSTAT_PROTOCOL = "logstat";

    /** 字符串常量，取值为 {@code "count"}。 */
    String COUNT_PROTOCOL = "count";

    /** 参数键，取值为 {@code "interval"}。 */
    String MONITOR_SEND_DATA_INTERVAL_KEY = "interval";

    /** {@code DEFAULT_MONITOR_SEND_DATA_INTERVAL}的取值为 {@code 60000}。 */
    int DEFAULT_MONITOR_SEND_DATA_INTERVAL = 60000;

    /** 参数键，取值为 {@code "success"}。 */
    String SUCCESS_KEY = "success";

    /** 参数键，取值为 {@code "failure"}。 */
    String FAILURE_KEY = "failure";

    /** 参数键，取值为 {@code "input"}。 */
    String INPUT_KEY = "input";

    /** 参数键，取值为 {@code "output"}。 */
    String OUTPUT_KEY = "output";

    /** 参数键，取值为 {@code "elapsed"}。 */
    String ELAPSED_KEY = "elapsed";

    /** 参数键，取值为 {@code "concurrent"}。 */
    String CONCURRENT_KEY = "concurrent";

    /** 参数键，取值为 {@code "max.input"}。 */
    String MAX_INPUT_KEY = "max.input";

    /** 参数键，取值为 {@code "max.output"}。 */
    String MAX_OUTPUT_KEY = "max.output";

    /** 参数键，取值为 {@code "max.elapsed"}。 */
    String MAX_ELAPSED_KEY = "max.elapsed";

    /** 参数键，取值为 {@code "max.concurrent"}。 */
    String MAX_CONCURRENT_KEY = "max.concurrent";
}
