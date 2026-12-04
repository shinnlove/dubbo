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
package org.apache.dubbo.spring.boot.actuate.endpoint;

import org.apache.dubbo.qos.command.ActuatorExecutor;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.spring.boot.actuate.endpoint.metadata.DubboMetadata;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.actuate.endpoint.annotation.Selector;
import org.springframework.lang.Nullable;

/**
 * 保存Spring Boot 集成所需的应用作用域模型、Dubbo元数据、{@code dubboActuatorProperties}。
 * 相关操作从 {@code invoke} 进入。
 *
 * Dubbo Actuator {@link Endpoint}
 *
 * @see Endpoint
 * @since 3.3.0
 */
@Endpoint(id = "dubbo")
public class DubboQosEndpoints {

    /** 应用作用域模型。 */
    @Autowired
    private ApplicationModel applicationModel;

    /** Dubbo元数据。 */
    @Autowired
    private DubboMetadata dubboMetadata;

    /** 在 {@link #handleCommand} 中通过 {@code isEnabled} 访问的 {@code DubboActuatorProperties}。 */
    @Autowired
    private DubboActuatorProperties dubboActuatorProperties;

    /**
     * 结果取自 {@code dubboMetadata.invoke()}。
     */
    @ReadOperation
    public Map<String, Object> invoke() {
        return dubboMetadata.invoke();
    }

    /**
     * 处理命令。相关处理委托给 {@code actuatorExecutor.execute}。
     *
     * @param command 命令
     * @param args 实参数组
     */
    @ReadOperation
    public String handleCommand(@Selector String command, @Nullable String[] args) {
        if (dubboActuatorProperties.isEnabled(command.toLowerCase())) {
            ActuatorExecutor actuatorExecutor =
                    applicationModel.getBeanFactory().getBean(ActuatorExecutor.class);
            return actuatorExecutor.execute(command, args);
        } else {
            return ("Invalid command or not enabled");
        }
    }
}
