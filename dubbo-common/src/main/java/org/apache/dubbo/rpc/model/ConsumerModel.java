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

import org.apache.dubbo.common.utils.Assert;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/**
 * 在当前模块中保存某个消费者引用的接口及方法模型。代理拦截 Java Method 后可以直接定位相应方法配置。
 *
 * This model is bound to your reference's configuration, for example, group, version or method level configuration.
 */
public class ConsumerModel extends ServiceModel {
    /** 保存 {@link #getApps} 返回的值。 */
    private final Set<String> apps = new TreeSet<>();

    /** 方法配置集合的索引，映射类型为 {@code Map<String, AsyncMethodInfo>}。 */
    private final Map<String, AsyncMethodInfo> methodConfigs;

    /** {@code methodModels}的索引，映射类型为 {@code Map<Method, ConsumerMethodModel>}。 */
    private Map<Method, ConsumerMethodModel> methodModels = new HashMap<>();

    /**
     * 使用服务键、代理对象对象、服务描述符 创建 {@code ConsumerModel}。
     *
     * This constructor creates an instance of ConsumerModel and passed objects should not be null.
     * If service name, service instance, proxy object,methods should not be null. If these are null
     * then this constructor will throw {@link IllegalArgumentException}
     *
     * @param serviceKey  Name of the service.
     * @param proxyObject Proxy object.
     * @param serviceDescriptor 服务描述符
     * @param methodConfigs 方法配置集合
     * @param interfaceClassLoader 接口类加载器
     */
    public ConsumerModel(
            String serviceKey,
            Object proxyObject,
            ServiceDescriptor serviceDescriptor,
            Map<String, AsyncMethodInfo> methodConfigs,
            ClassLoader interfaceClassLoader) {

        super(proxyObject, serviceKey, serviceDescriptor, null, interfaceClassLoader);
        Assert.notEmptyString(serviceKey, "Service name can't be null or blank");

        this.methodConfigs = methodConfigs == null ? new HashMap<>() : methodConfigs;
    }

    /**
     * 使用服务键、代理对象对象、服务描述符 创建 {@code ConsumerModel}。
     *
     * @param serviceKey 服务键
     * @param proxyObject 代理对象对象
     * @param serviceDescriptor 服务描述符
     * @param metadata 元数据
     * @param methodConfigs 方法配置集合
     * @param interfaceClassLoader 接口类加载器
     */
    public ConsumerModel(
            String serviceKey,
            Object proxyObject,
            ServiceDescriptor serviceDescriptor,
            ServiceMetadata metadata,
            Map<String, AsyncMethodInfo> methodConfigs,
            ClassLoader interfaceClassLoader) {

        super(proxyObject, serviceKey, serviceDescriptor, null, metadata, interfaceClassLoader);
        Assert.notEmptyString(serviceKey, "Service name can't be null or blank");

        this.methodConfigs = methodConfigs == null ? new HashMap<>() : methodConfigs;
    }

    /**
     * 使用服务键、代理对象对象、服务描述符 创建 {@code ConsumerModel}。
     *
     * @param serviceKey 服务键
     * @param proxyObject 代理对象对象
     * @param serviceDescriptor 服务描述符
     * @param moduleModel 模块作用域模型
     * @param metadata 元数据
     * @param methodConfigs 方法配置集合
     * @param interfaceClassLoader 接口类加载器
     */
    public ConsumerModel(
            String serviceKey,
            Object proxyObject,
            ServiceDescriptor serviceDescriptor,
            ModuleModel moduleModel,
            ServiceMetadata metadata,
            Map<String, AsyncMethodInfo> methodConfigs,
            ClassLoader interfaceClassLoader) {
        super(proxyObject, serviceKey, serviceDescriptor, moduleModel, metadata, interfaceClassLoader);

        Assert.notEmptyString(serviceKey, "Service name can't be null or blank");

        this.methodConfigs = methodConfigs == null ? new HashMap<>() : methodConfigs;
    }

    /**
     * 读取方法配置。结果取自 {@code methodConfigs.get(methodName)}。
     *
     * @param methodName 方法名
     * @return 方法配置
     */
    public AsyncMethodInfo getMethodConfig(String methodName) {
        return methodConfigs.get(methodName);
    }

    /**
     * 返回字段 {@code apps}。
     */
    public Set<String> getApps() {
        return apps;
    }

    /**
     * 读取异步信息。结果取自 {@code methodConfigs.get(methodName)}。
     *
     * @param methodName 方法名
     * @return 异步信息
     */
    public AsyncMethodInfo getAsyncInfo(String methodName) {
        return methodConfigs.get(methodName);
    }

    /**
     * 通过 {@code methodModels} 记录键值映射。
     */
    public void initMethodModels() {
        Class<?>[] interfaceList;
        if (getProxyObject() == null) {
            Class<?> serviceInterfaceClass = getServiceInterfaceClass();
            if (serviceInterfaceClass != null) {
                interfaceList = new Class[] {serviceInterfaceClass};
            } else {
                interfaceList = new Class[0];
            }
        } else {
            interfaceList = getProxyObject().getClass().getInterfaces();
        }
        for (Class<?> interfaceClass : interfaceList) {
            for (Method method : interfaceClass.getMethods()) {
                methodModels.put(method, new ConsumerMethodModel(method));
            }
        }
    }

    /**
     * 读取方法模型。结果取自 {@code methodModels.get(method)}。
     *
     * Return method model for the given method on consumer side
     *
     * @param method method object
     * @return method model
     */
    public ConsumerMethodModel getMethodModel(Method method) {
        return methodModels.get(method);
    }

    /**
     * 读取方法模型。相关处理委托给 {@code methodModels.entrySet}。
     *
     * Return method model for the given method on consumer side
     *
     * @param method method object
     * @return method model
     */
    public ConsumerMethodModel getMethodModel(String method) {
        Optional<Map.Entry<Method, ConsumerMethodModel>> consumerMethodModelEntry = methodModels.entrySet().stream()
                .filter(entry -> entry.getKey().getName().equals(method))
                .findFirst();
        return consumerMethodModelEntry.map(Map.Entry::getValue).orElse(null);
    }

    /**
     * 读取方法模型。相关处理委托给 {@code methodModels.entrySet}。
     *
     * @param method   methodName
     * @param argsType method arguments type
     * @return
     */
    public ConsumerMethodModel getMethodModel(String method, String[] argsType) {
        Optional<ConsumerMethodModel> consumerMethodModel = methodModels.entrySet().stream()
                .filter(entry -> entry.getKey().getName().equals(method))
                .map(Map.Entry::getValue)
                .filter(methodModel -> Arrays.equals(argsType, methodModel.getParameterTypes()))
                .findFirst();
        return consumerMethodModel.orElse(null);
    }

    /**
     * 新建并返回 {@code ArrayList}。
     *
     * Return all method models for the current service
     *
     * @return method model list
     */
    public List<ConsumerMethodModel> getAllMethodModels() {
        return new ArrayList<>(methodModels.values());
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.model.ServiceModel#equals
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }
        ConsumerModel that = (ConsumerModel) o;
        return Objects.equals(apps, that.apps)
                && Objects.equals(methodConfigs, that.methodConfigs)
                && Objects.equals(methodModels, that.methodModels);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(super.hashCode(), apps, methodConfigs, methodModels)}。
     *
     * @see org.apache.dubbo.rpc.model.ServiceModel#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), apps, methodConfigs, methodModels);
    }
}
