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
package org.apache.dubbo.common.extension.director.impl;

import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;
import org.apache.dubbo.rpc.model.ScopeModelAware;

/**
 * 测试使用的 {@code BaseTestService}，以 {@link org.apache.dubbo.rpc.model.ScopeModelAware} 作为协作契约。
 */
public class BaseTestService implements ScopeModelAware, Disposable {
    /** 由 {@link #setFrameworkModel} 更新，{@link #getFrameworkModel} 读取。 */
    private FrameworkModel frameworkModel;

    /** 由 {@link #setApplicationModel} 更新，{@link #getApplicationModel} 读取。 */
    private ApplicationModel applicationModel;

    /** 由 {@link #setModuleModel} 更新，{@link #getModuleModel} 读取。 */
    private ModuleModel moduleModel;

    /** 由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
    private volatile boolean destroyed;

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

    /**
     * 读取框架作用域模型。
     *
     * @return 框架作用域模型
     */
    public FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 读取模块作用域模型。
     *
     * @return 模块作用域模型
     */
    public ModuleModel getModuleModel() {
        return moduleModel;
    }

    /**
     * 将 {@code true} 保存到字段 {@code destroyed}。
     */
    @Override
    public void destroy() {
        this.destroyed = true;
    }

    /**
     * 读取销毁标志。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed;
    }
}
