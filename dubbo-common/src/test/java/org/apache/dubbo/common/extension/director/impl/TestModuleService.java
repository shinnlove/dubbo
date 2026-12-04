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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.director.FooAppProvider;
import org.apache.dubbo.common.extension.director.FooAppService;
import org.apache.dubbo.common.extension.director.FooFrameworkProvider;
import org.apache.dubbo.common.extension.director.FooFrameworkService;
import org.apache.dubbo.common.extension.director.FooModuleProvider;
import org.apache.dubbo.common.extension.director.FooModuleService;

/**
 * 测试使用的 {@code TestModuleService}，以 {@link org.apache.dubbo.common.extension.director.impl.BaseTestService} 作为协作契约。
 */
public class TestModuleService extends BaseTestService implements FooModuleService {

    /** 由 {@link #setFrameworkService} 更新，{@link #getFrameworkService} 读取。 */
    private FooFrameworkService frameworkService;

    /** 由 {@link #setFrameworkProvider} 更新，{@link #getFrameworkProvider} 读取。 */
    private FooFrameworkProvider frameworkProvider;

    /** 由 {@link #setAppService} 更新，{@link #getAppService} 读取。 */
    private FooAppService appService;

    /** 由 {@link #setAppProvider} 更新，{@link #getAppProvider} 读取。 */
    private FooAppProvider appProvider;

    /** 由 {@link #setModuleProvider} 更新，{@link #getModuleProvider} 读取。 */
    private FooModuleProvider moduleProvider;

    /**
     * 读取框架服务。
     *
     * @return 框架服务
     */
    public FooFrameworkService getFrameworkService() {
        return frameworkService;
    }

    /**
     * 设置框架服务。
     *
     * @param frameworkService 框架服务
     */
    public void setFrameworkService(FooFrameworkService frameworkService) {
        this.frameworkService = frameworkService;
    }

    /**
     * 读取应用提供者。
     *
     * @return 应用提供者
     */
    public FooAppProvider getAppProvider() {
        return appProvider;
    }

    /**
     * 设置应用提供者。
     *
     * @param appProvider 应用提供者
     */
    public void setAppProvider(FooAppProvider appProvider) {
        this.appProvider = appProvider;
    }

    /**
     * 读取模块提供者。
     *
     * @return 模块提供者
     */
    public FooModuleProvider getModuleProvider() {
        return moduleProvider;
    }

    /**
     * 设置模块提供者。
     *
     * @param moduleProvider 模块提供者
     */
    public void setModuleProvider(FooModuleProvider moduleProvider) {
        this.moduleProvider = moduleProvider;
    }

    /**
     * 读取框架提供者。
     *
     * @return 框架提供者
     */
    public FooFrameworkProvider getFrameworkProvider() {
        return frameworkProvider;
    }

    /**
     * 设置框架提供者。
     *
     * @param frameworkProvider 框架提供者
     */
    public void setFrameworkProvider(FooFrameworkProvider frameworkProvider) {
        this.frameworkProvider = frameworkProvider;
    }

    /**
     * 读取应用服务。
     *
     * @return 应用服务
     */
    public FooAppService getAppService() {
        return appService;
    }

    /**
     * 设置应用服务。
     *
     * @param appService 应用服务
     */
    public void setAppService(FooAppService appService) {
        this.appService = appService;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    public void process(URL url) {}
}
