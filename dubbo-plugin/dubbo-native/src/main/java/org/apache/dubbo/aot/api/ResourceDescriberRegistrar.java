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
package org.apache.dubbo.aot.api;

import org.apache.dubbo.common.extension.SPI;

import java.util.List;

/**
 * 预编译元数据的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI
public interface ResourceDescriberRegistrar {
    /**
     * 实现 {@code getResourcePatternDescribers} 时返回 {@code List<ResourcePatternDescriber>} 类型的结果。
     */
    List<ResourcePatternDescriber> getResourcePatternDescribers();

    /**
     * 实现 {@code getResourceBundleDescribers} 时返回 {@code List<ResourceBundleDescriber>} 类型的结果。
     */
    List<ResourceBundleDescriber> getResourceBundleDescribers();
}
