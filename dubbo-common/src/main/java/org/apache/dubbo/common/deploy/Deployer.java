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

import java.util.concurrent.Future;

/**
 * Dubbo 公共组件的接口。实现者通过 {@code initialize} 参与处理。
 */
public interface Deployer<E extends ScopeModel> {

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
     * 实现 {@code isPending} 时返回 {@code boolean} 类型的结果。
     *
     * @return true if the component is added and waiting to start
     */
    boolean isPending();

    /**
     * 实现 {@code isRunning} 时返回 {@code boolean} 类型的结果。
     *
     * @return true if the component is starting or has been started.
     */
    boolean isRunning();

    /**
     * 判断已启动条件是否成立。
     *
     * @return true if the component has been started.
     * @see #start()
     * @see #isStarting()
     */
    boolean isStarted();

    /**
     * 实现 {@code isCompletion} 时返回 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isCompletion();

    /**
     * 实现 {@code isStarting} 时返回 {@code boolean} 类型的结果。
     *
     * @return true if the component is starting.
     * @see #isStarted()
     */
    boolean isStarting();

    /**
     * 实现 {@code isStopping} 时返回 {@code boolean} 类型的结果。
     *
     * @return true if the component is stopping.
     * @see #isStopped()
     */
    boolean isStopping();

    /**
     * 判断已停止条件是否成立。
     *
     * @return true if the component is stopping.
     * @see #isStopped()
     */
    boolean isStopped();

    /**
     * 判断失败条件是否成立。
     *
     * @return true if the component has failed to start or has failed to stop.
     */
    boolean isFailed();

    /**
     * 读取状态。
     *
     * @return current state
     */
    DeployState getState();

    /**
     * 实现 {@code addDeployListener} 时以监听器为输入。
     *
     * @param listener 监听器
     */
    void addDeployListener(DeployListener<E> listener);

    /**
     * 实现 {@code removeDeployListener} 时以监听器为输入。
     *
     * @param listener 监听器
     */
    void removeDeployListener(DeployListener<E> listener);

    /**
     * 读取错误。
     *
     * @return 错误
     */
    Throwable getError();
}
