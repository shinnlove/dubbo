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
package org.apache.dubbo.common.deploy;

import org.apache.dubbo.common.config.ReferenceCache;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.concurrent.Future;

/**
 * Dubbo 公共组件的接口。实现者通过 {@code initialize} 参与处理。
 *
 * initialize and start application instance
 */
public interface ApplicationDeployer extends Deployer<ApplicationModel> {

    /**
     * Initialize the component
     */
    void initialize() throws IllegalStateException;

    /**
     * 实现 {@code start} 时返回 {@code Future} 类型的结果。
     *
     * Starts the component.
     * @return
     */
    Future start() throws IllegalStateException;

    /**
     * Stops the component.
     */
    void stop() throws IllegalStateException;

    /**
     * 读取启动异步结果。
     *
     * @return 启动异步结果
     */
    Future getStartFuture();

    /**
     * 准备应用实例。
     *
     * Register application instance and start internal services
     *
     * @param moduleModel 模块作用域模型
     */
    void prepareApplicationInstance(ModuleModel moduleModel);

    /**
     * 导出元数据服务。
     */
    void exportMetadataService();

    /**
     * 注册服务实例。
     */
    void registerServiceInstance();

    /**
     * 准备内部模块。
     *
     * Register application instance and start internal services
     */
    void prepareInternalModule();

    /**
     * Pre-processing before destroy model
     */
    void preDestroy();

    /**
     * Post-processing after destroy model
     */
    void postDestroy();

    /**
     * 判断初始化条件是否成立。
     *
     * Indicates that the Application is initialized or not.
     *
     * @return 条件是否成立
     */
    boolean isInitialized();

    /**
     * 读取应用作用域模型。
     *
     * @return 应用作用域模型
     */
    ApplicationModel getApplicationModel();

    /**
     * 读取服务引用缓存。
     *
     * @return 服务引用缓存
     */
    ReferenceCache getReferenceCache();

    /**
     * 实现 {@code isBackground} 时返回 {@code boolean} 类型的结果。
     *
     * Whether start in background, do not await finish
     *
     * @return 条件是否成立
     */
    boolean isBackground();

    /**
     * 检查状态。
     *
     * check all module state and update application state
     *
     * @param moduleModel 模块作用域模型
     * @param moduleState 模块状态
     */
    void checkState(ModuleModel moduleModel, DeployState moduleState);

    /**
     * 通知模块变化。
     *
     * module state changed callbacks
     *
     * @param moduleModel 模块作用域模型
     * @param state 状态
     */
    void notifyModuleChanged(ModuleModel moduleModel, DeployState state);

    /**
     * 刷新服务实例。
     *
     * refresh service instance
     */
    void refreshServiceInstance();

    /**
     * Increase the count of service update threads.
     * NOTE: should call ${@link ApplicationDeployer#decreaseServiceRefreshCount()} after update finished
     */
    void increaseServiceRefreshCount();

    /**
     * Decrease the count of service update threads
     */
    void decreaseServiceRefreshCount();
}
