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

import org.apache.dubbo.common.URL;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 在当前模块中关联一个已发布服务的业务实例、接口方法模型与注册状态。
 *
 * ProviderModel is about published services
 */
public class ProviderModel extends ServiceModel {
    /** URL集合。保存 {@link #getStatedUrl} 返回的值。 */
    private final List<RegisterStatedURL> urls;

    /** 方法集合的索引，映射类型为 {@code Map<String, List<ProviderMethodModel>>}。 */
    private final Map<String, List<ProviderMethodModel>> methods = new HashMap<>();

    /**
     * 服务URL集合。由 {@link #setServiceUrls} 更新，{@link #getServiceUrls} 读取。
     *
     * The url of the reference service
     */
    private List<URL> serviceUrls = new ArrayList<>();

    /** 由 {@link #updateLastInvokeTime} 更新，{@link #getLastInvokeTime} 读取。 */
    private volatile long lastInvokeTime = 0;

    /**
     * 使用服务键、服务实例、服务描述符 创建 {@code ProviderModel}。
     *
     * @param serviceKey 服务键
     * @param serviceInstance 服务实例
     * @param serviceDescriptor 服务描述符
     * @param interfaceClassLoader 接口类加载器
     */
    public ProviderModel(
            String serviceKey,
            Object serviceInstance,
            ServiceDescriptor serviceDescriptor,
            ClassLoader interfaceClassLoader) {
        super(serviceInstance, serviceKey, serviceDescriptor, null, interfaceClassLoader);
        if (null == serviceInstance) {
            throw new IllegalArgumentException("Service[" + serviceKey + "]Target is NULL.");
        }

        this.urls = new CopyOnWriteArrayList<>();
    }

    /**
     * 使用服务键、服务实例、服务描述符 创建 {@code ProviderModel}。
     *
     * @param serviceKey 服务键
     * @param serviceInstance 服务实例
     * @param serviceDescriptor 服务描述符
     * @param serviceMetadata 服务元数据
     * @param interfaceClassLoader 接口类加载器
     */
    public ProviderModel(
            String serviceKey,
            Object serviceInstance,
            ServiceDescriptor serviceDescriptor,
            ServiceMetadata serviceMetadata,
            ClassLoader interfaceClassLoader) {
        super(serviceInstance, serviceKey, serviceDescriptor, null, serviceMetadata, interfaceClassLoader);
        if (null == serviceInstance) {
            throw new IllegalArgumentException("Service[" + serviceKey + "]Target is NULL.");
        }

        initMethod(serviceDescriptor.getServiceInterfaceClass());
        this.urls = new ArrayList<>(1);
    }

    /**
     * 使用服务键、服务实例、服务模型 创建 {@code ProviderModel}。
     *
     * @param serviceKey 服务键
     * @param serviceInstance 服务实例
     * @param serviceModel 服务模型
     * @param moduleModel 模块作用域模型
     * @param serviceMetadata 服务元数据
     * @param interfaceClassLoader 接口类加载器
     */
    public ProviderModel(
            String serviceKey,
            Object serviceInstance,
            ServiceDescriptor serviceModel,
            ModuleModel moduleModel,
            ServiceMetadata serviceMetadata,
            ClassLoader interfaceClassLoader) {
        super(serviceInstance, serviceKey, serviceModel, moduleModel, serviceMetadata, interfaceClassLoader);
        if (null == serviceInstance) {
            throw new IllegalArgumentException("Service[" + serviceKey + "]Target is NULL.");
        }

        initMethod(serviceModel.getServiceInterfaceClass());
        this.urls = new ArrayList<>(1);
    }

    /**
     * 读取服务实例。结果取自 {@code getProxyObject()}。
     *
     * @return 服务实例
     */
    public Object getServiceInstance() {
        return getProxyObject();
    }

    /**
     * 读取URL集合。
     */
    public List<RegisterStatedURL> getStatedUrl() {
        return urls;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.urls.add(url)}。
     *
     * @param url 本次操作使用的 URL
     */
    public void addStatedUrl(RegisterStatedURL url) {
        this.urls.add(url);
    }

    /**
     * 保存服务运行时模型所需的注册中心URL、提供者URL、已注册。
     */
    public static class RegisterStatedURL {
        /** 注册中心URL。由 {@link #setRegistryUrl} 更新，{@link #getRegistryUrl} 读取。 */
        private volatile URL registryUrl;

        /** 提供者URL。由 {@link #setProviderUrl} 更新，{@link #getProviderUrl} 读取。 */
        private volatile URL providerUrl;

        /** 已注册。由 {@link #setRegistered} 更新，{@link #isRegistered} 读取。 */
        private volatile boolean registered;

        /**
         * 构造时保存提供者URL、已注册、注册中心URL。
         *
         * @param providerUrl 提供者URL
         * @param registryUrl 注册中心URL
         * @param registered 已注册
         */
        public RegisterStatedURL(URL providerUrl, URL registryUrl, boolean registered) {
            this.providerUrl = providerUrl;
            this.registered = registered;
            this.registryUrl = registryUrl;
        }

        /**
         * 读取提供者URL。
         *
         * @return 提供者URL
         */
        public URL getProviderUrl() {
            return providerUrl;
        }

        /**
         * 设置提供者URL。
         *
         * @param providerUrl 提供者URL
         */
        public void setProviderUrl(URL providerUrl) {
            this.providerUrl = providerUrl;
        }

        /**
         * 读取已注册。
         *
         * @return 条件是否成立
         */
        public boolean isRegistered() {
            return registered;
        }

        /**
         * 设置已注册。
         *
         * @param registered 已注册
         */
        public void setRegistered(boolean registered) {
            this.registered = registered;
        }

        /**
         * 读取注册中心URL。
         *
         * @return 注册中心URL
         */
        public URL getRegistryUrl() {
            return registryUrl;
        }

        /**
         * 设置注册中心URL。
         *
         * @param registryUrl 注册中心URL
         */
        public void setRegistryUrl(URL registryUrl) {
            this.registryUrl = registryUrl;
        }
    }

    /**
     * 相关处理委托给 {@code result.addAll}。
     */
    public List<ProviderMethodModel> getAllMethodModels() {
        List<ProviderMethodModel> result = new ArrayList<>();
        for (List<ProviderMethodModel> models : methods.values()) {
            result.addAll(models);
        }
        return result;
    }

    /**
     * 读取方法模型。相关处理委托给 {@code methodModel.getMethodArgTypes}。
     *
     * @param methodName 方法名
     * @return 方法模型
     */
    public ProviderMethodModel getMethodModel(String methodName, String[] argTypes) {
        List<ProviderMethodModel> methodModels = methods.get(methodName);
        if (methodModels != null) {
            for (ProviderMethodModel methodModel : methodModels) {
                if (Arrays.equals(argTypes, methodModel.getMethodArgTypes())) {
                    return methodModel;
                }
            }
        }
        return null;
    }

    /**
     * 读取方法模型列表。
     *
     * @param methodName 方法名
     * @return 方法模型列表
     */
    public List<ProviderMethodModel> getMethodModelList(String methodName) {
        List<ProviderMethodModel> resultList = methods.get(methodName);
        return resultList == null ? Collections.emptyList() : resultList;
    }

    /**
     * 初始化方法。相关处理委托给 {@code method.setAccessible}。
     *
     * @param serviceInterfaceClass 服务接口类
     */
    private void initMethod(Class<?> serviceInterfaceClass) {
        Method[] methodsToExport = serviceInterfaceClass.getMethods();

        for (Method method : methodsToExport) {
            method.setAccessible(true);

            List<ProviderMethodModel> methodModels = methods.computeIfAbsent(method.getName(), k -> new ArrayList<>());
            methodModels.add(new ProviderMethodModel(method));
        }
    }

    /**
     * 读取服务URL集合。
     *
     * @return 服务URL集合
     */
    public List<URL> getServiceUrls() {
        return serviceUrls;
    }

    /**
     * 将 {@code urls} 保存到字段 {@code serviceUrls}。
     *
     * @param urls URL集合
     */
    public void setServiceUrls(List<URL> urls) {
        this.serviceUrls = urls;
    }

    /**
     * 返回字段 {@code lastInvokeTime}。
     */
    public long getLastInvokeTime() {
        return lastInvokeTime;
    }

    /**
     * 将 {@code System.currentTimeMillis()} 保存到字段 {@code lastInvokeTime}。
     */
    public void updateLastInvokeTime() {
        this.lastInvokeTime = System.currentTimeMillis();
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
        ProviderModel that = (ProviderModel) o;
        return Objects.equals(urls, that.urls) && Objects.equals(methods, that.methods);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(super.hashCode(), urls, methods)}。
     *
     * @see org.apache.dubbo.rpc.model.ServiceModel#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), urls, methods);
    }
}
