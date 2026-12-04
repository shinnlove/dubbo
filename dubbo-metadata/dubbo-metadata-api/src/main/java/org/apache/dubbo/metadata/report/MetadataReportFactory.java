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
package org.apache.dubbo.metadata.report;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Adaptive;
import org.apache.dubbo.common.extension.SPI;

import static org.apache.dubbo.common.constants.CommonConstants.PROTOCOL_KEY;
import static org.apache.dubbo.metadata.report.MetadataReportFactory.DEFAULT;

/**
 * 服务元数据的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(DEFAULT)
public interface MetadataReportFactory {

    /** 字符串常量，取值为 {@code "redis"}。 */
    String DEFAULT = "redis";

    /**
     * 读取元数据报告器。
     *
     * @param url 本次操作使用的 URL
     * @return 元数据报告器
     */
    @Adaptive({PROTOCOL_KEY})
    MetadataReport getMetadataReport(URL url);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    default void destroy() {}
}
