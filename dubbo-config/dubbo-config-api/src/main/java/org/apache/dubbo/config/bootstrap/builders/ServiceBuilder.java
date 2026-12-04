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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.MethodConfig;
import org.apache.dubbo.config.ProviderConfig;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.ServiceConfigBase;

import java.util.ArrayList;
import java.util.List;

/**
 * Dubbo 启动配置中的构建器。
 * 承接 {@link org.apache.dubbo.config.bootstrap.builders.AbstractServiceBuilder} 的约定。
 *
 * This is a builder for build {@link ServiceConfigBase}.
 *
 * @since 2.7
 */
public class ServiceBuilder<U> extends AbstractServiceBuilder<ServiceConfig<U>, ServiceBuilder<U>> {
    /**
     * 接口全名。由 {@link #interfaceName} 更新的状态。
     *
     * The interface name of the exported service
     */
    private String interfaceName;

    /**
     * 服务接口类型。由 {@link #interfaceClass} 更新的状态。
     *
     * The interface class of the exported service
     */
    private Class<?> interfaceClass;

    /**
     * 业务实现的引用。由 {@link #ref} 更新的状态。
     *
     * The reference of the interface implementation
     */
    private U ref;

    /**
     * 路径。由 {@link #path} 更新的状态。
     *
     * The service name
     */
    private String path;

    /**
     * 方法集合。
     *
     * The method configuration
     */
    private List<MethodConfig> methods;

    /**
     * 提供者。由 {@link #provider} 更新的状态。
     *
     * The provider configuration
     */
    private ProviderConfig provider;

    /**
     * 由 {@link #providerIds} 更新的状态。
     *
     * The providerIds
     */
    private String providerIds;

    /**
     * 泛化调用标记。由 {@link #generic} 更新的状态。
     *
     * whether it is a GenericService
     */
    private String generic;

    /**
     * 新建并返回 {@code ServiceBuilder}。
     */
    public static <T> ServiceBuilder<T> newBuilder() {
        return new ServiceBuilder<>();
    }

    /**
     * 结果取自 {@code super.id(id)}。
     *
     * @param id 标识
     */
    public ServiceBuilder<U> id(String id) {
        return super.id(id);
    }

    /**
     * 设置接口全名。
     *
     * @param interfaceName 接口全名
     */
    public ServiceBuilder<U> interfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
        return getThis();
    }

    /**
     * 设置服务接口类型。
     *
     * @param interfaceClass 服务接口类型
     */
    public ServiceBuilder<U> interfaceClass(Class<?> interfaceClass) {
        this.interfaceClass = interfaceClass;
        return getThis();
    }

    /**
     * 设置业务实现的引用。
     *
     * @param ref 业务实现的引用
     */
    public ServiceBuilder<U> ref(U ref) {
        this.ref = ref;
        return getThis();
    }

    /**
     * 设置路径。
     *
     * @param path 路径
     */
    public ServiceBuilder<U> path(String path) {
        this.path = path;
        return getThis();
    }

    /**
     * 添加方法。内部调用 {@link #getThis}。
     *
     * @param method 方法
     */
    public ServiceBuilder<U> addMethod(MethodConfig method) {
        if (this.methods == null) {
            this.methods = new ArrayList<>();
        }
        this.methods.add(method);
        return getThis();
    }

    /**
     * 添加方法集合。内部调用 {@link #getThis}。
     *
     * @param methods 方法集合
     */
    public ServiceBuilder<U> addMethods(List<? extends MethodConfig> methods) {
        if (this.methods == null) {
            this.methods = new ArrayList<>();
        }
        this.methods.addAll(methods);
        return getThis();
    }

    /**
     * 设置提供者。
     *
     * @param provider 提供者
     */
    public ServiceBuilder<U> provider(ProviderConfig provider) {
        this.provider = provider;
        return getThis();
    }

    /**
     * 将 {@code providerIds} 保存到字段 {@code providerIds}。
     */
    public ServiceBuilder<U> providerIds(String providerIds) {
        this.providerIds = providerIds;
        return getThis();
    }

    /**
     * 设置泛化调用标记。
     *
     * @param generic 泛化调用标记
     */
    public ServiceBuilder<U> generic(String generic) {
        this.generic = generic;
        return getThis();
    }

    //    @Override
    //    public ServiceBuilder<U> mock(String mock) {
    //        throw new IllegalArgumentException("mock doesn't support on provider side");
    //    }

    //    @Override
    //    public ServiceBuilder<U> mock(Boolean mock) {
    //        throw new IllegalArgumentException("mock doesn't support on provider side");
    //    }

    /**
     * 相关处理委托给 {@code serviceConfig.setInterface}。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#build()
     */
    @Override
    public ServiceConfig<U> build() {
        ServiceConfig<U> serviceConfig = new ServiceConfig<>();
        super.build(serviceConfig);

        serviceConfig.setInterface(interfaceName);
        serviceConfig.setInterface(interfaceClass);
        serviceConfig.setRef(ref);
        serviceConfig.setPath(path);
        serviceConfig.setMethods(methods);
        serviceConfig.setProvider(provider);
        serviceConfig.setProviderIds(providerIds);
        serviceConfig.setGeneric(generic);

        return serviceConfig;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.config.bootstrap.builders.AbstractBuilder#getThis
     */
    @Override
    protected ServiceBuilder<U> getThis() {
        return this;
    }
}
