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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.rpc.model.BuiltinServiceDetector;

/**
 * 在 Dubbo SPI 配置中以 {@code metadataV2} 登记到 {@link org.apache.dubbo.rpc.model.BuiltinServiceDetector}。
 * 所在模块负责服务元数据。
 */
public class MetadataServiceV2Detector implements BuiltinServiceDetector {

    /** 记录 MetadataServiceV2Detector 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(MetadataServiceV2Detector.class);

    /** 字符串常量，取值为 {@code "metadataV2"}。 */
    public static final String NAME = "metadataV2";

    /**
     * 读取服务。
     * {@code ClassUtils.hasProtobuf()} 成立时返回 {@code MetadataServiceV2.class}。
     *
     * @see org.apache.dubbo.rpc.model.BuiltinServiceDetector#getService
     */
    @Override
    public Class<?> getService() {
        if (ClassUtils.hasProtobuf()) {
            return MetadataServiceV2.class;
        }
        logger.info("To use MetadataServiceV2, Protobuf dependencies are required. Fallback to MetadataService(V1).");
        return null;
    }

    /**
     * 检查当前状态。判定条件为 {@code ClassUtils.hasProtobuf()}。
     *
     * @return 条件是否成立
     */
    public static boolean support() {
        return ClassUtils.hasProtobuf();
    }
}
