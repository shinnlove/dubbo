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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModel;
import org.apache.dubbo.rpc.model.ScopeModelAccessor;
import org.apache.dubbo.rpc.model.ScopeModelAware;

/**
 * 测试使用的 {@code MockScopeModelAware}，以 {@link org.apache.dubbo.rpc.model.ScopeModelAware} 作为协作契约。
 */
public class MockScopeModelAware implements ScopeModelAware, ScopeModelAccessor {

    /** 由 {@link #setScopeModel} 更新，{@link #getScopeModel} 读取。 */
    private ScopeModel scopeModel;

    /** 由 {@link #setFrameworkModel} 更新，{@link #getFrameworkModel} 读取。 */
    private FrameworkModel frameworkModel;

    /** 由 {@link #setApplicationModel} 更新，{@link #getApplicationModel} 读取。 */
    private ApplicationModel applicationModel;

    /** 由 {@link #setModuleModel} 更新，{@link #getModuleModel} 读取。 */
    private ModuleModel moduleModel;

    /**
     * 读取当前作用域模型。
     *
     * @return 当前作用域模型
     */
    @Override
    public ScopeModel getScopeModel() {
        return scopeModel;
    }

    /**
     * 读取框架作用域模型。
     *
     * @return 框架作用域模型
     */
    @Override
    public FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    @Override
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 读取模块作用域模型。
     *
     * @return 模块作用域模型
     */
    @Override
    public ModuleModel getModuleModel() {
        return moduleModel;
    }

    /**
     * 设置当前作用域模型。
     *
     * @param scopeModel 当前作用域模型
     */
    @Override
    public void setScopeModel(ScopeModel scopeModel) {
        this.scopeModel = scopeModel;
    }

    /**
     * 设置框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    @Override
    public void setFrameworkModel(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
    }

    /**
     * 设置应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    @Override
    public void setApplicationModel(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /**
     * 设置模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    @Override
    public void setModuleModel(ModuleModel moduleModel) {
        this.moduleModel = moduleModel;
    }
}
