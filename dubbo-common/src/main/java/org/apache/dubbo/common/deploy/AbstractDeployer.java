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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_MONITOR_EXCEPTION;
import static org.apache.dubbo.common.deploy.DeployState.COMPLETION;
import static org.apache.dubbo.common.deploy.DeployState.FAILED;
import static org.apache.dubbo.common.deploy.DeployState.PENDING;
import static org.apache.dubbo.common.deploy.DeployState.STARTED;
import static org.apache.dubbo.common.deploy.DeployState.STARTING;
import static org.apache.dubbo.common.deploy.DeployState.STOPPED;
import static org.apache.dubbo.common.deploy.DeployState.STOPPING;

/**
 * 保存部署状态并同步通知监听器。
 * 阅读 <a href="https://github.com/shinnlove/dubbo/blob/3f7cd67fce4352e3e1c612b5f5f1e8e906adf0cc/dubbo-config/dubbo-config-api/src/main/java/org/apache/dubbo/config/deploy/DefaultModuleDeployer.java#L66">DefaultModuleDeployer</a> 的编排时，可在这里观察每次状态写入和事件的先后次序。
 */
public abstract class AbstractDeployer<E extends ScopeModel> implements Deployer<E> {

    /** 记录 AbstractDeployer 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractDeployer.class);

    /** 状态。由 {@link #setPending} 更新，{@link #getState} 读取。 */
    private volatile DeployState state = PENDING;

    /** 末项错误。由 {@link #setFailed} 更新，{@link #getError} 读取。 */
    private volatile Throwable lastError;

    /** 初始化标志。保存 {@link #isInitialized} 返回的值。 */
    protected volatile boolean initialized = false;

    /** 监听器集合。 */
    protected List<DeployListener<E>> listeners = new CopyOnWriteArrayList<>();

    /** 当前作用域模型。 */
    private E scopeModel;

    /**
     * 构造时保存当前作用域模型。
     *
     * @param scopeModel 当前作用域模型
     */
    public AbstractDeployer(E scopeModel) {
        this.scopeModel = scopeModel;
    }

    /**
     * 检查当前状态。判定条件为 {@code state == PENDING}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isPending
     */
    @Override
    public boolean isPending() {
        return state == PENDING;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code state == STARTING || state == STARTED || state == COMPLETION}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isRunning
     */
    @Override
    public boolean isRunning() {
        return state == STARTING || state == STARTED || state == COMPLETION;
    }

    /**
     * 判断已启动条件是否成立。判定条件为 {@code state == STARTED || state == COMPLETION}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isStarted
     */
    @Override
    public boolean isStarted() {
        return state == STARTED || state == COMPLETION;
    }

    /**
     * 检查当前状态。判定条件为 {@code state == COMPLETION}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isCompletion
     */
    @Override
    public boolean isCompletion() {
        return state == COMPLETION;
    }

    /**
     * 检查当前状态。判定条件为 {@code state == STARTING}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isStarting
     */
    @Override
    public boolean isStarting() {
        return state == STARTING;
    }

    /**
     * 检查当前状态。判定条件为 {@code state == STOPPING}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isStopping
     */
    @Override
    public boolean isStopping() {
        return state == STOPPING;
    }

    /**
     * 判断已停止条件是否成立。判定条件为 {@code state == STOPPED}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isStopped
     */
    @Override
    public boolean isStopped() {
        return state == STOPPED;
    }

    /**
     * 判断失败条件是否成立。判定条件为 {@code state == FAILED}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.deploy.Deployer#isFailed
     */
    @Override
    public boolean isFailed() {
        return state == FAILED;
    }

    /**
     * 读取状态。
     *
     * @return 状态
     * @see org.apache.dubbo.common.deploy.Deployer#getState
     */
    @Override
    public DeployState getState() {
        return state;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listeners.add(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.common.deploy.Deployer#addDeployListener
     */
    @Override
    public void addDeployListener(DeployListener<E> listener) {
        listeners.add(listener);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code listeners.remove(listener)}。
     *
     * @param listener 监听器
     * @see org.apache.dubbo.common.deploy.Deployer#removeDeployListener
     */
    @Override
    public void removeDeployListener(DeployListener<E> listener) {
        listeners.remove(listener);
    }

    /**
     * 将 {@code PENDING} 保存到字段 {@code state}。
     */
    public void setPending() {
        this.state = PENDING;
    }

    /**
     * 将 {@code STARTING} 保存到字段 {@code state}。
     */
    protected void setStarting() {
        this.state = STARTING;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onStarting(scopeModel);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle starting event",
                        e);
            }
        }
    }

    /**
     * 将 {@code STARTED} 保存到字段 {@code state}。
     */
    protected void setStarted() {
        this.state = STARTED;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onStarted(scopeModel);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle started event",
                        e);
            }
        }
    }

    /**
     * 将 {@code COMPLETION} 保存到字段 {@code state}。
     */
    protected void setCompletion() {
        this.state = COMPLETION;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onCompletion(scopeModel);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle completion event",
                        e);
            }
        }
    }

    /**
     * 将 {@code STOPPING} 保存到字段 {@code state}。
     */
    protected void setStopping() {
        this.state = STOPPING;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onStopping(scopeModel);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle stopping event",
                        e);
            }
        }
    }

    /**
     * 将 {@code STOPPED} 保存到字段 {@code state}。
     */
    protected void setStopped() {
        this.state = STOPPED;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onStopped(scopeModel);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle stopped event",
                        e);
            }
        }
    }

    /**
     * 设置失败。内部调用 {@link #getIdentifier}。
     *
     * @param error 错误
     */
    protected void setFailed(Throwable error) {
        this.state = FAILED;
        this.lastError = error;
        for (DeployListener<E> listener : listeners) {
            try {
                listener.onFailure(scopeModel, error);
            } catch (Throwable e) {
                logger.error(
                        COMMON_MONITOR_EXCEPTION,
                        "",
                        "",
                        getIdentifier() + " an exception occurred when handle failed event",
                        e);
            }
        }
    }

    /**
     * 读取末项错误。
     *
     * @return 错误
     * @see org.apache.dubbo.common.deploy.Deployer#getError
     */
    @Override
    public Throwable getError() {
        return lastError;
    }

    /**
     * 读取初始化标志。
     *
     * @return 条件是否成立
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * 结果取自 {@code scopeModel.getDesc()}。
     */
    protected String getIdentifier() {
        return scopeModel.getDesc();
    }
}
