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
package org.apache.dubbo.metrics.model;

import java.util.HashMap;
import java.util.Map;

import static org.apache.dubbo.common.constants.MetricsConstants.TAG_APPLICATION_NAME;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_ERROR_CODE;

/**
 * 运行指标采集中的 {@code ErrorCodeMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.Metric} 的约定。
 *
 * ErrorCodeMetric. Provide tags for error code metrics.
 */
public class ErrorCodeMetric implements Metric {

    /** 错误代码。保存 {@link #getErrorCode} 返回的值。 */
    private final String errorCode;

    /** 应用名称。 */
    private final String applicationName;

    /**
     * 构造时保存错误代码、应用名称。
     *
     * @param applicationName 应用名称
     * @param errorCode 错误代码
     */
    public ErrorCodeMetric(String applicationName, String errorCode) {
        this.errorCode = errorCode;
        this.applicationName = applicationName;
    }

    /**
     * 读取标签集合。通过 {@code tags} 记录键值映射。
     *
     * @see org.apache.dubbo.metrics.model.Metric#getTags
     */
    @Override
    public Map<String, String> getTags() {
        Map<String, String> tags = new HashMap<>();
        tags.put(TAG_ERROR_CODE, errorCode);
        tags.put(TAG_APPLICATION_NAME, applicationName);
        return tags;
    }

    /**
     * 读取错误代码。
     *
     * @return 错误代码
     */
    public String getErrorCode() {
        return errorCode;
    }
}
