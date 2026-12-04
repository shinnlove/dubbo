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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.metadata.definition.model.FullServiceDefinition;

import java.util.List;
import java.util.Set;

/**
 * 描述服务接口及其可调用方法。提供者与消费者都可借它把接口签名转换成运行时方法描述。
 *
 * ServiceModel and ServiceMetadata are to some extent duplicated with each other. We should merge them in the future.
 */
public interface ServiceDescriptor {

    /**
     * 读取完整服务定义。
     *
     * @param serviceKey 服务键
     * @return 完整服务定义
     */
    FullServiceDefinition getFullServiceDefinition(String serviceKey);

    /**
     * 读取接口全名。
     *
     * @return 接口全名
     */
    String getInterfaceName();

    /**
     * 读取服务接口类。
     *
     * @return 服务接口类
     */
    Class<?> getServiceInterfaceClass();

    /**
     * 实现 {@code getAllMethods} 时返回 {@code Set<MethodDescriptor>} 类型的结果。
     */
    Set<MethodDescriptor> getAllMethods();

    /**
     * 读取方法。
     *
     * Does not use Optional as return type to avoid potential performance decrease.
     *
     *
     * @param methodName 方法名
     * @param params 参数集合
     * @return 方法
     */
    MethodDescriptor getMethod(String methodName, String params);

    /**
     * 读取方法。
     *
     * Does not use Optional as return type to avoid potential performance decrease.
     *
     *
     * @param methodName 方法名
     * @param paramTypes 参数类型集合
     * @return 方法
     */
    MethodDescriptor getMethod(String methodName, Class<?>[] paramTypes);

    /**
     * 读取方法集合。
     *
     * @param methodName 方法名
     * @return 方法集合
     */
    List<MethodDescriptor> getMethods(String methodName);
}
