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

import org.apache.dubbo.common.extension.ExtensionPostProcessor;

/**
 * 服务运行时模型中的处理器。
 * 承接 {@link org.apache.dubbo.common.extension.ExtensionPostProcessor} 的约定。
 */
public class ScopeModelAwareExtensionProcessor implements ExtensionPostProcessor, ScopeModelAccessor {
    /** 当前作用域模型。保存 {@link #getScopeModel} 返回的值。 */
    private ScopeModel scopeModel;

    /** 框架作用域模型。保存 {@link #getFrameworkModel} 返回的值。 */
    private FrameworkModel frameworkModel;

    /** 应用作用域模型。保存 {@link #getApplicationModel} 返回的值。 */
    private ApplicationModel applicationModel;

    /** 模块作用域模型。保存 {@link #getModuleModel} 返回的值。 */
    private ModuleModel moduleModel;

    /**
     * 构造时保存当前作用域模型。
     *
     * @param scopeModel 当前作用域模型
     */
    public ScopeModelAwareExtensionProcessor(ScopeModel scopeModel) {
        this.scopeModel = scopeModel;
        initialize();
    }

    /**
     * 相关处理委托给 {@code applicationModel.getFrameworkModel}。
     */
    private void initialize() {

        // NOTE: Do not create a new model or use the default application/module model here!
        // Only the visible and only matching scope model can be injected, that is, module -> application -> framework.
        // The converse is a one-to-many relationship and cannot be injected.
        // One framework may have multiple applications, and one application may have multiple modules.
        // So, the spi extension/bean of application scope can be injected its application model and framework model,
        // but the spi extension/bean of framework scope cannot be injected an application or module model.

        if (scopeModel instanceof FrameworkModel) {
            frameworkModel = (FrameworkModel) scopeModel;
        } else if (scopeModel instanceof ApplicationModel) {
            applicationModel = (ApplicationModel) scopeModel;
            frameworkModel = applicationModel.getFrameworkModel();
        } else if (scopeModel instanceof ModuleModel) {
            moduleModel = (ModuleModel) scopeModel;
            applicationModel = moduleModel.getApplicationModel();
            frameworkModel = applicationModel.getFrameworkModel();
        }
    }

    /**
     * 相关处理委托给 {@code modelAware.setScopeModel}。
     *
     * @param instance 实例
     * @param name 名称
     * @see org.apache.dubbo.common.extension.ExtensionPostProcessor#postProcessAfterInitialization
     */
    @Override
    public Object postProcessAfterInitialization(Object instance, String name) throws Exception {
        if (instance instanceof ScopeModelAware) {
            ScopeModelAware modelAware = (ScopeModelAware) instance;
            modelAware.setScopeModel(scopeModel);
            if (this.moduleModel != null) {
                modelAware.setModuleModel(this.moduleModel);
            }
            if (this.applicationModel != null) {
                modelAware.setApplicationModel(this.applicationModel);
            }
            if (this.frameworkModel != null) {
                modelAware.setFrameworkModel(this.frameworkModel);
            }
        }
        return instance;
    }

    /**
     * 读取当前作用域模型。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModelAccessor#getScopeModel
     */
    @Override
    public ScopeModel getScopeModel() {
        return scopeModel;
    }

    /**
     * 读取框架作用域模型。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModelAccessor#getFrameworkModel
     */
    @Override
    public FrameworkModel getFrameworkModel() {
        return frameworkModel;
    }

    /**
     * 读取应用作用域模型。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModelAccessor#getApplicationModel
     */
    @Override
    public ApplicationModel getApplicationModel() {
        return applicationModel;
    }

    /**
     * 读取模块作用域模型。
     *
     * @see org.apache.dubbo.rpc.model.ScopeModelAccessor#getModuleModel
     */
    @Override
    public ModuleModel getModuleModel() {
        return moduleModel;
    }
}
