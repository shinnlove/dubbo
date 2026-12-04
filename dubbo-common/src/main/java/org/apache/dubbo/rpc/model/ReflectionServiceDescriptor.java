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

import java.lang.reflect.Method;
import java.util.ArrayList;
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
 * 把接口的 Java 反射信息预先整理成方法索引。按方法名查找可能得到多个重载，再按参数描述符或参数类型缩小到具体方法。
 */
public class ReflectionServiceDescriptor implements ServiceDescriptor {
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
    public ReflectionServiceDescriptor(String interfaceName, Class<?> interfaceClass) {
        this.interfaceName = interfaceName;
        this.serviceInterfaceClass = interfaceClass;
    }

    /**
     * 添加方法。相关处理委托给 {@code methods.computeIfAbsent}。
     *
     * @param methodDescriptor 方法描述符
     */
    public void addMethod(MethodDescriptor methodDescriptor) {
        methods.computeIfAbsent(methodDescriptor.getMethodName(), k -> new ArrayList<>(1))
                .add(methodDescriptor);
    }

    /**
     * 构造时保存服务接口类。
     *
     * @param interfaceClass 服务接口类型
     */
    public ReflectionServiceDescriptor(Class<?> interfaceClass) {
        this.serviceInterfaceClass = interfaceClass;
        this.interfaceName = interfaceClass.getName();
        initMethods();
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
     * 遍历接口的公开方法，逐个创建 ReflectionMethodDescriptor，同时维护按名称和签名查找的索引。流式方法的重载在这里校验。
     */
    private void initMethods() {
        Method[] methodsToExport = this.serviceInterfaceClass.getMethods();
        for (Method method : methodsToExport) {
            method.setAccessible(true);

            MethodDescriptor methodDescriptor = new ReflectionMethodDescriptor(method);

            List<MethodDescriptor> methodModels = methods.computeIfAbsent(method.getName(), (k) -> new ArrayList<>(1));
            methodModels.add(methodDescriptor);
        }

        methods.forEach((methodName, methodList) -> {
            Map<String, MethodDescriptor> descMap = descToMethods.computeIfAbsent(methodName, k -> new HashMap<>());
            // not support BI_STREAM and SERVER_STREAM at the same time, for example,
            // void foo(Request, StreamObserver<Response>)  ---> SERVER_STREAM
            // StreamObserver<Response> foo(StreamObserver<Request>)   ---> BI_STREAM
            long streamMethodCount = methodList.stream()
                    .peek(methodModel -> descMap.put(methodModel.getParamDesc(), methodModel))
                    .map(MethodDescriptor::getRpcType)
                    .filter(rpcType -> rpcType == MethodDescriptor.RpcType.SERVER_STREAM
                            || rpcType == MethodDescriptor.RpcType.BI_STREAM)
                    .count();
            if (streamMethodCount > 1L)
                throw new IllegalStateException("Stream method could not be overloaded.There are " + streamMethodCount
                        + " stream method signatures. method(" + methodName + ")");
        });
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
     * @param methodName
     * @param params
     * @return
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
     * @param methodName
     * @param paramTypes
     * @return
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
        ReflectionServiceDescriptor that = (ReflectionServiceDescriptor) o;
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
