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
 * Dubbo 公共组件中的适配器。
 * 承接 {@link org.apache.dubbo.common.deploy.DeployListener} 的约定。
 */
public class DeployListenerAdapter<E extends ScopeModel> implements DeployListener<E> {
    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onInitialize
     */
    @Override
    public void onInitialize(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarting
     */
    @Override
    public void onStarting(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarted
     */
    @Override
    public void onStarted(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onCompletion
     */
    @Override
    public void onCompletion(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopping
     */
    @Override
    public void onStopping(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopped
     */
    @Override
    public void onStopped(E scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @param cause 异常原因
     * @see org.apache.dubbo.common.deploy.DeployListener#onFailure
     */
    @Override
    public void onFailure(E scopeModel, Throwable cause) {}
}
