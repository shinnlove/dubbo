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
package org.apache.dubbo.metadata;

/**
 * 服务元数据使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public interface MetadataConstants {
    String KEY_SEPARATOR = ":";

    /** 字符串常量，取值为 {@code "metadata"}。 */
    String DEFAULT_PATH_TAG = "metadata";

    /** 字符串常量，取值为 {@code "revision"}。 */
    String KEY_REVISION_PREFIX = "revision";

    String META_DATA_STORE_TAG = ".metaData";

    /** 参数键，取值为 {@code "dubbo.application.metadata.publish.delay"}。 */
    String METADATA_PUBLISH_DELAY_KEY = "dubbo.application.metadata.publish.delay";

    int DEFAULT_METADATA_PUBLISH_DELAY = 1000;

    /** 参数键，取值为 {@code "dubbo.application.metadata.proxy.delay"}。 */
    String METADATA_PROXY_TIMEOUT_KEY = "dubbo.application.metadata.proxy.delay";

    int DEFAULT_METADATA_TIMEOUT_VALUE = 5000;

    /** 参数键，取值为 {@code "report-consumer-definition"}。 */
    String REPORT_CONSUMER_URL_KEY = "report-consumer-definition";

    String PATH_SEPARATOR = "/";

    /** 参数键，取值为 {@code "namespace"}。 */
    String NAMESPACE_KEY = "namespace";
}
