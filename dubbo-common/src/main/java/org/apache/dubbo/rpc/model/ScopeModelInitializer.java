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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

/**
 * 服务运行时模型的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.SELF)
public interface ScopeModelInitializer {

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param frameworkModel 框架作用域模型
     */
    default void initializeFrameworkModel(FrameworkModel frameworkModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param applicationModel 应用作用域模型
     */
    default void initializeApplicationModel(ApplicationModel applicationModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param moduleModel 模块作用域模型
     */
    default void initializeModuleModel(ModuleModel moduleModel) {}
}
