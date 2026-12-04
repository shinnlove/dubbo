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
package org.apache.dubbo.config.spring.context.event;

import org.apache.dubbo.common.deploy.DeployState;
import org.apache.dubbo.rpc.model.ModuleModel;

import org.springframework.context.ApplicationEvent;

/**
 * Spring 容器中的服务配置中的 {@code DubboModuleStateEvent}。
 * 承接 {@code ApplicationEvent} 的约定。
 *
 * Dubbo's module state event on starting/started/stopping/stopped
 */
public class DubboModuleStateEvent extends ApplicationEvent {

    /** 状态。保存 {@link #getState} 返回的值。 */
    private final DeployState state;

    /** 异常原因。保存 {@link #getCause} 返回的值。 */
    private Throwable cause;

    /**
     * 构造时保存状态。
     *
     * @param applicationModel 应用作用域模型
     * @param state 状态
     */
    public DubboModuleStateEvent(ModuleModel applicationModel, DeployState state) {
        super(applicationModel);
        this.state = state;
    }

    /**
     * 构造时保存状态、异常原因。
     *
     * @param applicationModel 应用作用域模型
     * @param state 状态
     * @param cause 异常原因
     */
    public DubboModuleStateEvent(ModuleModel applicationModel, DeployState state, Throwable cause) {
        super(applicationModel);
        this.state = state;
        this.cause = cause;
    }

    /**
     * 读取模块。
     *
     * @return 模块
     */
    public ModuleModel getModule() {
        return (ModuleModel) getSource();
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public DeployState getState() {
        return state;
    }

    /**
     * 读取异常原因。
     *
     * @return 异常原因
     */
    public Throwable getCause() {
        return cause;
    }
}
