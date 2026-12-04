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
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.concurrent.Future;

/**
 * Dubbo 公共组件的接口。实现者通过 {@code initialize} 参与处理。
 *
 * Export/refer services of module
 */
public interface ModuleDeployer extends Deployer<ModuleModel> {

    void initialize() throws IllegalStateException;

    /**
     * 实现 {@code start} 时返回 {@code Future} 类型的结果。
     *
     * @return 供调用者观察完成状态的 Future
     */
    Future start() throws IllegalStateException;

    /**
     * 读取启动异步结果。
     *
     * @return 启动异步结果
     */
    Future getStartFuture();

    void stop() throws IllegalStateException;

    void preDestroy() throws IllegalStateException;

    void postDestroy() throws IllegalStateException;

    /**
     * 判断初始化条件是否成立。
     *
     * @return 条件是否成立
     */
    boolean isInitialized();

    /**
     * 读取服务引用缓存。
     *
     * @return 服务引用缓存
     */
    ReferenceCache getReferenceCache();

    /**
     * 注册服务实例。
     */
    void registerServiceInstance();

    void prepare();

    void setPending();

    /**
     * 实现 {@code isBackground} 时返回 {@code boolean} 类型的结果。
     *
     * Whether start in background, do not await finish
     *
     * @return 条件是否成立
     */
    boolean isBackground();

    /**
     * 实现 {@code hasRegistryInteraction} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean hasRegistryInteraction();

    /**
     * 实现 {@code getApplicationDeployer} 时返回 {@code ApplicationDeployer} 类型的结果。
     */
    ApplicationDeployer getApplicationDeployer();
}
