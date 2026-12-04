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

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.metadata.definition.ServiceDefinitionBuilder;
import org.apache.dubbo.metadata.definition.model.FullServiceDefinition;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * 服务运行时模型中的 {@code StubServiceDescriptor}。
 * 承接 {@link org.apache.dubbo.rpc.model.ServiceDescriptor} 的约定。
 */
public class StubServiceDescriptor implements ServiceDescriptor {
    /** 接口全名。保存 {@link #getInterfaceName} 返回的值。 */
    private final String interfaceName;

    /** 服务接口类。保存 {@link #getServiceInterfaceClass} 返回的值。 */
    private final Class<?> serviceInterfaceClass;
    // to accelerate search
    /** 方法集合的索引，映射类型为 {@code Map<String, List<MethodDescriptor>>}。 */
    private final Map<String, List<MethodDescriptor>> methods = new HashMap<>();

    /** {@code descToMethods}的索引，映射类型为 {@code Map<String, Map<String, MethodDescriptor>>}。 */
    private final Map<String, Map<String, MethodDescriptor>> descToMethods = new HashMap<>();

    /** 在 {@link #getFullServiceDefinition} 中通过 {@code computeIfAbsent} 访问的 {@code ConcurrentNavigableMap}。 */
    private final ConcurrentNavigableMap<String, FullServiceDefinition> serviceDefinitions =
            new ConcurrentSkipListMap<>();

    /**
     * 构造时保存接口全名、服务接口类。
     *
     * @param interfaceName 接口全名
     * @param interfaceClass 服务接口类型
     */
    public StubServiceDescriptor(String interfaceName, Class<?> interfaceClass) {
        this.interfaceName = interfaceName;
        this.serviceInterfaceClass = interfaceClass;
    }

    /**
     * 添加方法。
     * {@code methods.containsKey(methodDescriptor.getJavaMethodName())} 成立时直接结束处理。
     *
     * @param methodDescriptor 方法描述符
     */
    public void addMethod(MethodDescriptor methodDescriptor) {
        doAddMethod(methodDescriptor.getMethodName(), methodDescriptor);
        if (methods.containsKey(methodDescriptor.getJavaMethodName())) {
            return;
        }
        doAddMethod(methodDescriptor.getJavaMethodName(), methodDescriptor);
    }

    /**
     * 添加方法。通过 {@code methods} 记录键值映射。
     *
     * @param methodName 方法名
     * @param methodDescriptor 方法描述符
     */
    private void doAddMethod(String methodName, MethodDescriptor methodDescriptor) {
        methods.put(methodName, Collections.singletonList(methodDescriptor));
        descToMethods
                .computeIfAbsent(methodName, k -> new HashMap<>())
                .put(methodDescriptor.getParamDesc(), methodDescriptor);
    }

    /**
     * 读取完整服务定义。相关处理委托给 {@code serviceDefinitions.computeIfAbsent}。
     *
     * @param serviceKey 服务键
     * @return 完整服务定义
     */
    public FullServiceDefinition getFullServiceDefinition(String serviceKey) {
        return serviceDefinitions.computeIfAbsent(
                serviceKey,
                (k) -> ServiceDefinitionBuilder.buildFullDefinition(serviceInterfaceClass, Collections.emptyMap()));
    }

    /**
     * 读取接口全名。
     *
     * @return 接口全名
     */
    public String getInterfaceName() {
        return interfaceName;
    }

    /**
     * 读取服务接口类。
     *
     * @return 服务接口类
     */
    public Class<?> getServiceInterfaceClass() {
        return serviceInterfaceClass;
    }

    /**
     * 相关处理委托给 {@code methods.forEach}。
     */
    public Set<MethodDescriptor> getAllMethods() {
        Set<MethodDescriptor> methodModels = new HashSet<>();
        methods.forEach((k, v) -> methodModels.addAll(v));
        return methodModels;
    }

    /**
     * 读取方法。
     * {@code CollectionUtils.isNotEmptyMap(methods)} 成立时返回 {@code methods.get(params)}。
     *
     * Does not use Optional as return type to avoid potential performance decrease.
     *
     *
     * @param methodName 方法名
     * @param params 参数集合
     * @return 方法
     */
    public MethodDescriptor getMethod(String methodName, String params) {
        Map<String, MethodDescriptor> methods = descToMethods.get(methodName);
        if (CollectionUtils.isNotEmptyMap(methods)) {
            return methods.get(params);
        }
        return null;
    }

    /**
     * 读取方法。相关处理委托给 {@code descriptor.getParameterClasses}。
     *
     * Does not use Optional as return type to avoid potential performance decrease.
     *
     *
     * @param methodName 方法名
     * @param paramTypes 参数类型集合
     * @return 方法
     */
    public MethodDescriptor getMethod(String methodName, Class<?>[] paramTypes) {
        List<MethodDescriptor> methodModels = methods.get(methodName);
        if (CollectionUtils.isNotEmpty(methodModels)) {
            for (MethodDescriptor descriptor : methodModels) {
                if (Arrays.equals(paramTypes, descriptor.getParameterClasses())) {
                    return descriptor;
                }
            }
        }
        return null;
    }

    /**
     * 读取方法集合。结果取自 {@code methods.get(methodName)}。
     *
     * @param methodName 方法名
     * @return 方法集合
     */
    public List<MethodDescriptor> getMethods(String methodName) {
        return methods.get(methodName);
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        StubServiceDescriptor that = (StubServiceDescriptor) o;
        return Objects.equals(interfaceName, that.interfaceName)
                && Objects.equals(serviceInterfaceClass, that.serviceInterfaceClass)
                && Objects.equals(methods, that.methods)
                && Objects.equals(descToMethods, that.descToMethods);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(interfaceName, serviceInterfaceClass, methods, descToMethods)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(interfaceName, serviceInterfaceClass, methods, descToMethods);
    }
}
