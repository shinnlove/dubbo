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

import org.apache.dubbo.rpc.model.ScopeModel;

/**
 * Dubbo 公共组件的接口。调用方可通过 {@code onInitialize} 使用这一契约。
 */
public interface DeployListener<E extends ScopeModel> {
    /**
     * 实现 {@code onInitialize} 时以当前作用域模型为输入。
     *
     * Useful to inject some configuration like MetricsConfig, RegistryConfig, etc.
     *
     * @param scopeModel 当前作用域模型
     */
    void onInitialize(E scopeModel);

    /**
     * 实现 {@code onStarting} 时以当前作用域模型为输入。
     *
     * Triggered before starting module.
     *
     * @param scopeModel 当前作用域模型
     */
    void onStarting(E scopeModel);

    /**
     * 处理已启动。
     *
     * Triggered before registering and exposing the service.
     *
     * @param scopeModel 当前作用域模型
     */
    void onStarted(E scopeModel);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Triggered after deployer startup is complete.
     *
     * @param scopeModel 当前作用域模型
     */
    default void onCompletion(E scopeModel) {}

    /**
     * 实现 {@code onStopping} 时以当前作用域模型为输入。
     *
     * Triggered before the app is destroyed,
     * can do some customized things before offline the service and destroy reference.
     *
     * @param scopeModel 当前作用域模型
     */
    void onStopping(E scopeModel);

    /**
     * 处理已停止。
     *
     * Triggered after the application is destroyed,
     * can do some customized things after the service is offline and the reference is destroyed.
     *
     * @param scopeModel 当前作用域模型
     */
    void onStopped(E scopeModel);

    /**
     * 处理失败。
     *
     * Useful to do something when deployer was failed.
     *
     * @param scopeModel 当前作用域模型
     * @param cause 异常原因
     */
    void onFailure(E scopeModel, Throwable cause);
}
