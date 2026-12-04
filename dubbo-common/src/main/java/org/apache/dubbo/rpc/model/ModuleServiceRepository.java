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
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.config.ServiceConfigBase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * 保存服务运行时模型所需的模块作用域模型、服务集合、{@code consumers}。
 *
 * Service repository for module
 */
public class ModuleServiceRepository {

    /** 模块作用域模型。保存 {@link #getModuleModel} 返回的值。 */
    private final ModuleModel moduleModel;

    /**
     * 服务集合的索引，映射类型为 {@code ConcurrentMap<String, List<ServiceDescriptor>>}。
     *
     * services
     */
    private final ConcurrentMap<String, List<ServiceDescriptor>> services = new ConcurrentHashMap<>();

    /**
     * {@code consumers}的索引，映射类型为 {@code ConcurrentMap<String, List<ConsumerModel>>}。
     *
     * consumers ( key - group/interface:version value - consumerModel list)
     */
    private final ConcurrentMap<String, List<ConsumerModel>> consumers = new ConcurrentHashMap<>();

    /**
     * {@code providers}的索引，映射类型为 {@code ConcurrentMap<String, ProviderModel>}。
     *
     * providers
     */
    private final ConcurrentMap<String, ProviderModel> providers = new ConcurrentHashMap<>();

    /** 框架服务仓库。 */
    private final FrameworkServiceRepository frameworkServiceRepository;

    /**
     * 构造时保存模块作用域模型。
     *
     * @param moduleModel 模块作用域模型
     */
    public ModuleServiceRepository(ModuleModel moduleModel) {
        this.moduleModel = moduleModel;
        frameworkServiceRepository =
                ScopeModelUtil.getFrameworkModel(moduleModel).getServiceRepository();
    }

    /**
     * 读取模块作用域模型。
     *
     * @return 模块作用域模型
     */
    public ModuleModel getModuleModel() {
        return moduleModel;
    }

    /**
     * 注册消费者。相关处理委托给 {@code this.registerConsumer}。
     *
     * @deprecated Replaced to {@link ModuleServiceRepository#registerConsumer(ConsumerModel)}
     * @param serviceKey 服务键
     * @param serviceDescriptor 服务描述符
     * @param proxy 代理对象
     * @param serviceMetadata 服务元数据
     */
    @Deprecated
    public void registerConsumer(
            String serviceKey,
            ServiceDescriptor serviceDescriptor,
            ReferenceConfigBase<?> rc,
            Object proxy,
            ServiceMetadata serviceMetadata) {
        ClassLoader classLoader = null;
        if (rc != null) {
            classLoader = rc.getInterfaceClassLoader();
        }
        ConsumerModel consumerModel = new ConsumerModel(
                serviceMetadata.getServiceKey(), proxy, serviceDescriptor, serviceMetadata, null, classLoader);
        this.registerConsumer(consumerModel);
    }

    /**
     * 注册消费者。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param consumerModel 消费者模型
     */
    public void registerConsumer(ConsumerModel consumerModel) {
        ConcurrentHashMapUtils.computeIfAbsent(
                        consumers, consumerModel.getServiceKey(), (serviceKey) -> new CopyOnWriteArrayList<>())
                .add(consumerModel);
    }

    /**
     * 注册提供者。相关处理委托给 {@code this.registerProvider}。
     *
     * @deprecated Replaced to {@link ModuleServiceRepository#registerProvider(ProviderModel)}
     * @param serviceKey 服务键
     * @param serviceInstance 服务实例
     * @param serviceModel 服务模型
     * @param serviceConfig 服务发布配置
     * @param serviceMetadata 服务元数据
     */
    @Deprecated
    public void registerProvider(
            String serviceKey,
            Object serviceInstance,
            ServiceDescriptor serviceModel,
            ServiceConfigBase<?> serviceConfig,
            ServiceMetadata serviceMetadata) {
        ClassLoader classLoader = null;
        Class<?> cla = null;
        if (serviceConfig != null) {
            classLoader = serviceConfig.getInterfaceClassLoader();
            cla = serviceConfig.getInterfaceClass();
        }
        ProviderModel providerModel =
                new ProviderModel(serviceKey, serviceInstance, serviceModel, serviceMetadata, classLoader);
        this.registerProvider(providerModel);
    }

    /**
     * 注册提供者。通过 {@code providers} 保留先前已登记的值。
     *
     * @param providerModel 提供者模型
     */
    public void registerProvider(ProviderModel providerModel) {
        providers.putIfAbsent(providerModel.getServiceKey(), providerModel);
        frameworkServiceRepository.registerProvider(providerModel);
    }

    /**
     * 注册服务。相关处理委托给 {@code serviceDescriptor.getServiceInterfaceClass}。
     *
     * @param serviceDescriptor 服务描述符
     */
    public ServiceDescriptor registerService(ServiceDescriptor serviceDescriptor) {
        return registerService(serviceDescriptor.getServiceInterfaceClass(), serviceDescriptor);
    }

    /**
     * 注册服务。
     *
     * @param interfaceClazz 接口Java类型
     */
    public ServiceDescriptor registerService(Class<?> interfaceClazz) {
        ServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(interfaceClazz);
        return registerService(interfaceClazz, serviceDescriptor);
    }

    /**
     * 注册服务。通过 {@code serviceDescriptors} 追加条目。
     *
     * @param interfaceClazz 接口Java类型
     * @param serviceDescriptor 服务描述符
     */
    public ServiceDescriptor registerService(Class<?> interfaceClazz, ServiceDescriptor serviceDescriptor) {
        List<ServiceDescriptor> serviceDescriptors = ConcurrentHashMapUtils.computeIfAbsent(
                services, interfaceClazz.getName(), k -> new CopyOnWriteArrayList<>());
        synchronized (serviceDescriptors) {
            Optional<ServiceDescriptor> previous = serviceDescriptors.stream()
                    .filter(s -> s.getServiceInterfaceClass().equals(interfaceClazz))
                    .findFirst();
            if (previous.isPresent()) {
                return previous.get();
            } else {
                serviceDescriptors.add(serviceDescriptor);
                return serviceDescriptor;
            }
        }
    }

    /**
     * 注册服务。通过 {@code serviceDescriptors} 追加条目。
     *
     * See {@link #registerService(Class)}
     * <p>
     * we assume:
     * 1. services with different interfaces are not allowed to have the same path.
     * 2. services share the same interface but has different group/version can share the same path.
     * 3. path's default value is the name of the interface.
     *
     * @param path
     * @param interfaceClass
     * @return
     */
    public ServiceDescriptor registerService(String path, Class<?> interfaceClass) {
        ServiceDescriptor serviceDescriptor = registerService(interfaceClass);
        // if path is different with interface name, add extra path mapping
        if (!interfaceClass.getName().equals(path)) {
            List<ServiceDescriptor> serviceDescriptors =
                    ConcurrentHashMapUtils.computeIfAbsent(services, path, _k -> new CopyOnWriteArrayList<>());
            synchronized (serviceDescriptors) {
                Optional<ServiceDescriptor> previous = serviceDescriptors.stream()
                        .filter(s -> s.getServiceInterfaceClass().equals(serviceDescriptor.getServiceInterfaceClass()))
                        .findFirst();
                if (previous.isPresent()) {
                    return previous.get();
                } else {
                    serviceDescriptors.add(serviceDescriptor);
                    return serviceDescriptor;
                }
            }
        }
        return serviceDescriptor;
    }

    /**
     * 相关处理委托给 {@code frameworkServiceRepository.unregisterProvider}。
     *
     * @param serviceKey 服务键
     */
    @Deprecated
    public void reRegisterProvider(String newServiceKey, String serviceKey) {
        ProviderModel providerModel = this.providers.get(serviceKey);
        frameworkServiceRepository.unregisterProvider(providerModel);
        providerModel.setServiceKey(newServiceKey);
        this.providers.putIfAbsent(newServiceKey, providerModel);
        frameworkServiceRepository.registerProvider(providerModel);
        this.providers.remove(serviceKey);
    }

    /**
     * 通过 {@code this.consumers} 移除相应条目。
     *
     * @param serviceKey 服务键
     */
    @Deprecated
    public void reRegisterConsumer(String newServiceKey, String serviceKey) {
        List<ConsumerModel> consumerModel = this.consumers.get(serviceKey);
        consumerModel.forEach(c -> c.setServiceKey(newServiceKey));
        ConcurrentHashMapUtils.computeIfAbsent(this.consumers, newServiceKey, (k) -> new CopyOnWriteArrayList<>())
                .addAll(consumerModel);
        this.consumers.remove(serviceKey);
    }

    /**
     * 撤销注册服务。具体调用 {@code unregisterService(interfaceClazz.getName())}。
     *
     * @param interfaceClazz 接口Java类型
     */
    public void unregisterService(Class<?> interfaceClazz) {
        // TODO remove
        unregisterService(interfaceClazz.getName());
    }

    /**
     * 撤销注册服务。具体调用 {@code services.remove(path)}。
     *
     * @param path 路径
     */
    public void unregisterService(String path) {
        services.remove(path);
    }

    /**
     * 撤销注册提供者。相关处理委托给 {@code frameworkServiceRepository.unregisterProvider}。
     *
     * @param providerModel 提供者模型
     */
    public void unregisterProvider(ProviderModel providerModel) {
        frameworkServiceRepository.unregisterProvider(providerModel);
        providers.remove(providerModel.getServiceKey());
    }

    /**
     * 撤销注册消费者。
     * 具体调用 {@code consumers.get(consumerModel.getServiceKey()).remove(consumerModel)}。
     *
     * @param consumerModel 消费者模型
     */
    public void unregisterConsumer(ConsumerModel consumerModel) {
        consumers.get(consumerModel.getServiceKey()).remove(consumerModel);
    }

    /**
     * 相关处理委托给 {@code services.values}。
     */
    public List<ServiceDescriptor> getAllServices() {
        List<ServiceDescriptor> serviceDescriptors =
                services.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        return Collections.unmodifiableList(serviceDescriptors);
    }

    /**
     * 读取服务。
     * {@code CollectionUtils.isEmpty(serviceDescriptors)} 成立时返回 {@code null}。
     *
     * @param serviceName 服务名
     * @return 服务
     */
    public ServiceDescriptor getService(String serviceName) {
        // TODO, may need to distinguish service by class loader.
        List<ServiceDescriptor> serviceDescriptors = services.get(serviceName);
        if (CollectionUtils.isEmpty(serviceDescriptors)) {
            return null;
        }
        return serviceDescriptors.get(0);
    }

    /**
     * 查询服务。相关处理委托给 {@code services.containsKey}。
     *
     * @param interfaceName 接口全名
     */
    public ServiceDescriptor lookupService(String interfaceName) {
        if (interfaceName != null && services.containsKey(interfaceName)) {
            List<ServiceDescriptor> serviceDescriptors = services.get(interfaceName);
            return serviceDescriptors.size() > 0 ? serviceDescriptors.get(0) : null;
        } else {
            return null;
        }
    }

    /**
     * 查询方法。服务描述符为空时返回 {@code null}。
     *
     * @param interfaceName 接口全名
     * @param methodName 方法名
     */
    public MethodDescriptor lookupMethod(String interfaceName, String methodName) {
        ServiceDescriptor serviceDescriptor = lookupService(interfaceName);
        if (serviceDescriptor == null) {
            return null;
        }

        List<MethodDescriptor> methods = serviceDescriptor.getMethods(methodName);
        if (CollectionUtils.isEmpty(methods)) {
            return null;
        }
        return methods.iterator().next();
    }

    /**
     * 读取导出标志服务集合。
     * 结果取自 {@code Collections.unmodifiableList(new ArrayList<>(providers.values()))}。
     *
     * @return 导出标志服务集合
     */
    public List<ProviderModel> getExportedServices() {
        return Collections.unmodifiableList(new ArrayList<>(providers.values()));
    }

    /**
     * 查询导出标志服务。结果取自 {@code providers.get(serviceKey)}。
     *
     * @param serviceKey 服务键
     */
    public ProviderModel lookupExportedService(String serviceKey) {
        return providers.get(serviceKey);
    }

    /**
     * 相关处理委托给 {@code consumers.values}。
     */
    public List<ConsumerModel> getReferredServices() {
        List<ConsumerModel> consumerModels =
                consumers.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        return Collections.unmodifiableList(consumerModels);
    }

    /**
     * 相关处理委托给 {@code consumers.containsKey}。
     *
     * @deprecated Replaced to {@link ModuleServiceRepository#lookupReferredServices(String)}
     * @param serviceKey 服务键
     */
    @Deprecated
    public ConsumerModel lookupReferredService(String serviceKey) {
        if (consumers.containsKey(serviceKey)) {
            List<ConsumerModel> consumerModels = consumers.get(serviceKey);
            return consumerModels.size() > 0 ? consumerModels.get(0) : null;
        } else {
            return null;
        }
    }

    /**
     * 结果取自 {@code consumers.get(serviceKey)}。
     *
     * @param serviceKey 服务键
     */
    public List<ConsumerModel> lookupReferredServices(String serviceKey) {
        return consumers.get(serviceKey);
    }

    /**
     * 相关处理委托给 {@code frameworkServiceRepository.unregisterProvider}。
     */
    public void destroy() {
        for (ProviderModel providerModel : providers.values()) {
            frameworkServiceRepository.unregisterProvider(providerModel);
        }
        providers.clear();
        consumers.clear();
        services.clear();
    }
}
