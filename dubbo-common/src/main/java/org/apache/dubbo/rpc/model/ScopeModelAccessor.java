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

/**
 * 服务运行时模型的接口。调用方可通过 {@code getScopeModel} 使用这一契约。
 *
 * An accessor for scope model, it can be use in interface default methods to get scope model.
 */
public interface ScopeModelAccessor {

    /**
     * 读取当前作用域模型。
     *
     * @return 当前作用域模型
     */
    ScopeModel getScopeModel();

    /**
     * 读取框架作用域模型。结果取自 {@code ScopeModelUtil.getFrameworkModel(getScopeModel())}。
     *
     * @return 框架作用域模型
     */
    default FrameworkModel getFrameworkModel() {
        return ScopeModelUtil.getFrameworkModel(getScopeModel());
    }

    /**
     * 读取应用作用域模型。
     * 结果取自 {@code ScopeModelUtil.getApplicationModel(getScopeModel())}。
     *
     * @return 应用作用域模型
     */
    default ApplicationModel getApplicationModel() {
        return ScopeModelUtil.getApplicationModel(getScopeModel());
    }

    /**
     * 读取模块作用域模型。结果取自 {@code ScopeModelUtil.getModuleModel(getScopeModel())}。
     *
     * @return 模块作用域模型
     */
    default ModuleModel getModuleModel() {
        return ScopeModelUtil.getModuleModel(getScopeModel());
    }
}
