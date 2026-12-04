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
package org.apache.dubbo.metadata.definition.model;

import java.util.Map;

/**
 * 服务元数据中的 {@code FullServiceDefinition}。
 * 承接 {@link org.apache.dubbo.metadata.definition.model.ServiceDefinition} 的约定。
 *
 * 2018/10/25
 */
public class FullServiceDefinition extends ServiceDefinition {

    /** 参数集合的索引，映射类型为 {@code Map<String, String>}。 */
    private Map<String, String> parameters;

    /**
     * 读取参数集合。
     *
     * @return 参数集合
     */
    public Map<String, String> getParameters() {
        return parameters;
    }

    /**
     * 设置参数集合。
     *
     * @param parameters 参数集合
     */
    public void setParameters(Map<String, String> parameters) {
        this.parameters = parameters;
    }

    /**
     * 转换为字符串。
     *
     * @see org.apache.dubbo.metadata.definition.model.ServiceDefinition#toString
     */
    @Override
    public String toString() {
        return "FullServiceDefinition{" + "parameters=" + parameters + "} " + super.toString();
    }
}
