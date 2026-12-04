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

import org.apache.dubbo.common.BaseServiceMetadata;
import org.apache.dubbo.config.AbstractInterfaceConfig;
import org.apache.dubbo.config.ReferenceConfigBase;
import org.apache.dubbo.config.ServiceConfigBase;

import java.util.Objects;
import java.util.Set;

/**
 * 保存服务运行时模型所需的服务键、代理对象对象、{@code destroyRunner}。
 */
public class ServiceModel {
    /** 服务键。由 {@link #setServiceKey} 更新，{@link #getServiceKey} 读取。 */
    private String serviceKey;

    /** 代理对象对象。由 {@link #setProxyObject} 更新，{@link #getProxyObject} 读取。 */
    private Object proxyObject;

    /** 由 {@link #setDestroyRunner} 更新，{@link #getDestroyRunner} 读取。 */
    private Runnable destroyRunner;

    /** 类加载器。由 {@link #setClassLoader} 更新，{@link #getClassLoader} 读取。 */
    private ClassLoader classLoader;

    /** 接口类加载器。保存 {@link #getInterfaceClassLoader} 返回的值。 */
    private final ClassLoader interfaceClassLoader;

    /** 模块作用域模型。保存 {@link #getModuleModel} 返回的值。 */
    private final ModuleModel moduleModel;

    /** 服务模型。保存 {@link #getServiceModel} 返回的值。 */
    private final ServiceDescriptor serviceModel;

    /** 配置。由 {@link #setConfig} 更新，{@link #getConfig} 读取。 */
    private AbstractInterfaceConfig config;

    /** 服务元数据。保存 {@link #getServiceMetadata} 返回的值。 */
    private final ServiceMetadata serviceMetadata;

    /**
     * 沿用本类的构造流程，以 {@code proxyObject, serviceKey, serviceModel, moduleModel, null, interfaceClassLoader} 作为委托参数。
     *
     * @param proxyObject 代理对象对象
     * @param serviceKey 服务键
     * @param serviceModel 服务模型
     * @param moduleModel 模块作用域模型
     * @param interfaceClassLoader 接口类加载器
     */
    public ServiceModel(
            Object proxyObject,
            String serviceKey,
            ServiceDescriptor serviceModel,
            ModuleModel moduleModel,
            ClassLoader interfaceClassLoader) {
        this(proxyObject, serviceKey, serviceModel, moduleModel, null, interfaceClassLoader);
    }

    /**
     * 构造时保存代理对象对象、服务键、服务模型。
     */
    public ServiceModel(
            Object proxyObject,
            String serviceKey,
            ServiceDescriptor serviceModel,
            ModuleModel moduleModel,
            ServiceMetadata serviceMetadata,
            ClassLoader interfaceClassLoader) {
        this.proxyObject = proxyObject;
        this.serviceKey = serviceKey;
        this.serviceModel = serviceModel;
        this.moduleModel = ScopeModelUtil.getModuleModel(moduleModel);
        this.serviceMetadata = serviceMetadata;
        this.interfaceClassLoader = interfaceClassLoader;
        if (serviceMetadata != null) {
            serviceMetadata.setServiceModel(this);
        }
        if (interfaceClassLoader != null) {
            this.classLoader = interfaceClassLoader;
        }
        if (this.classLoader == null) {
            this.classLoader = Thread.currentThread().getContextClassLoader();
        }
    }

    /**
     * 读取配置。
     *
     * @return 配置
     */
    @Deprecated
    public AbstractInterfaceConfig getConfig() {
        return config;
    }

    /**
     * 设置配置。
     *
     * @param config 配置
     */
    @Deprecated
    public void setConfig(AbstractInterfaceConfig config) {
        this.config = config;
    }

    /**
     * 读取消费者引用配置。配置为空时返回 {@code null}。
     *
     * ServiceModel should be decoupled from AbstractInterfaceConfig and removed in a future version
     * @return
     */
    @Deprecated
    public ReferenceConfigBase<?> getReferenceConfig() {
        if (config == null) {
            return null;
        }
        if (config instanceof ReferenceConfigBase) {
            return (ReferenceConfigBase<?>) config;
        } else {
            throw new IllegalArgumentException("Current ServiceModel is not a ConsumerModel");
        }
    }

    /**
     * 读取服务发布配置。配置为空时返回 {@code null}。
     *
     * ServiceModel should be decoupled from AbstractInterfaceConfig and removed in a future version
     * @return
     */
    @Deprecated
    public ServiceConfigBase<?> getServiceConfig() {
        if (config == null) {
            return null;
        }
        if (config instanceof ServiceConfigBase) {
            return (ServiceConfigBase<?>) config;
        } else {
            throw new IllegalArgumentException("Current ServiceModel is not a ProviderModel");
        }
    }

    /**
     * 读取服务键。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return serviceKey;
    }

    /**
     * 设置代理对象对象。
     *
     * @param proxyObject 代理对象对象
     */
    public void setProxyObject(Object proxyObject) {
        this.proxyObject = proxyObject;
    }

    /**
     * 读取代理对象对象。
     *
     * @return 代理对象对象
     */
    public Object getProxyObject() {
        return proxyObject;
    }

    /**
     * 读取服务模型。
     *
     * @return 服务模型
     */
    public ServiceDescriptor getServiceModel() {
        return serviceModel;
    }

    /**
     * 设置类加载器。
     *
     * @param classLoader 类加载器
     */
    public void setClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    /**
     * 读取类加载器。
     *
     * @return 类加载器
     */
    public ClassLoader getClassLoader() {
        return classLoader;
    }

    /**
     * 结果取自 {@code serviceModel.getAllMethods()}。
     *
     * Return all method models for the current service
     *
     * @return method model list
     */
    public Set<MethodDescriptor> getAllMethods() {
        return serviceModel.getAllMethods();
    }

    /**
     * 读取服务接口类。结果取自 {@code serviceModel.getServiceInterfaceClass()}。
     *
     * @return 服务接口类
     */
    public Class<?> getServiceInterfaceClass() {
        return serviceModel.getServiceInterfaceClass();
    }

    /**
     * 设置服务键。
     *
     * @param serviceKey 服务键
     */
    public void setServiceKey(String serviceKey) {
        this.serviceKey = serviceKey;
        if (serviceMetadata != null) {
            serviceMetadata.setServiceKey(serviceKey);
            serviceMetadata.setGroup(BaseServiceMetadata.groupFromServiceKey(serviceKey));
        }
    }

    /**
     * 读取服务名。结果取自 {@code this.serviceMetadata.getServiceKey()}。
     *
     * @return 服务名
     */
    public String getServiceName() {
        return this.serviceMetadata.getServiceKey();
    }

    /**
     * 读取服务元数据。
     *
     * @return serviceMetadata
     */
    public ServiceMetadata getServiceMetadata() {
        return serviceMetadata;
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
     * 返回字段 {@code destroyRunner}。
     */
    public Runnable getDestroyRunner() {
        return destroyRunner;
    }

    /**
     * 将 {@code destroyRunner} 保存到字段 {@code destroyRunner}。
     */
    public void setDestroyRunner(Runnable destroyRunner) {
        this.destroyRunner = destroyRunner;
    }

    /**
     * 读取接口类加载器。
     *
     * @return 接口类加载器
     */
    public ClassLoader getInterfaceClassLoader() {
        return interfaceClassLoader;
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
        ServiceModel that = (ServiceModel) o;
        return Objects.equals(serviceKey, that.serviceKey)
                && Objects.equals(proxyObject, that.proxyObject)
                && Objects.equals(destroyRunner, that.destroyRunner)
                && Objects.equals(classLoader, that.classLoader)
                && Objects.equals(interfaceClassLoader, that.interfaceClassLoader)
                && Objects.equals(moduleModel, that.moduleModel)
                && Objects.equals(serviceModel, that.serviceModel)
                && Objects.equals(serviceMetadata, that.serviceMetadata);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     */
    @Override
    public int hashCode() {
        return Objects.hash(
                serviceKey,
                proxyObject,
                destroyRunner,
                classLoader,
                interfaceClassLoader,
                moduleModel,
                serviceModel,
                serviceMetadata);
    }
}
