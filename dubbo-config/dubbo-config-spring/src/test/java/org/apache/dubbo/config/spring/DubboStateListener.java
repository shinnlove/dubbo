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
package org.apache.dubbo.config.spring;

import org.apache.dubbo.common.deploy.DeployState;
import org.apache.dubbo.config.spring.context.event.DubboApplicationStateEvent;

import org.springframework.context.ApplicationListener;

/**
 * 测试使用的 {@code DubboStateListener}，以 {@code ApplicationListener} 作为协作契约。
 */
public class DubboStateListener implements ApplicationListener<DubboApplicationStateEvent> {

    /** 由 {@link #onApplicationEvent} 更新，{@link #getState} 读取。 */
    private DeployState state;

    /**
     * 将 {@code event.getState()} 保存到字段 {@code state}。
     *
     * @param event 事件
     */
    @Override
    public void onApplicationEvent(DubboApplicationStateEvent event) {
        state = event.getState();
    }

    /**
     * 读取状态。
     *
     * @return 状态
     */
    public DeployState getState() {
        return state;
    }
}
