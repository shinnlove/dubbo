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
package org.apache.dubbo.metrics.config;

/**
 * Dubbo 配置使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface ConfigCenterMetricsConstants {

    /** 字符串常量，取值为 {@code "configFileKey"}。 */
    String ATTACHMENT_KEY_CONFIG_FILE = "configFileKey";

    /** 字符串常量，取值为 {@code "configGroup"}。 */
    String ATTACHMENT_KEY_CONFIG_GROUP = "configGroup";

    /** 字符串常量，取值为 {@code "configProtocol"}。 */
    String ATTACHMENT_KEY_CONFIG_PROTOCOL = "configProtocol";

    /** 字符串常量，取值为 {@code "configChangeType"}。 */
    String ATTACHMENT_KEY_CHANGE_TYPE = "configChangeType";
}
