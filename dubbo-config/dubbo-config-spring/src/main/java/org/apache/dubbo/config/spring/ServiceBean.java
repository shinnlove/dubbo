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
package org.apache.dubbo.config.spring;

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.annotation.Service;
import org.apache.dubbo.config.spring.context.event.ServiceBeanExportedEvent;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.rpc.model.ModuleModel;

import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

/**
 * 提供者在 Spring 中的发布配置，继承 {@link org.apache.dubbo.config.ServiceConfig}。
 * ref 持有业务实现，配置完成后交给模块部署器统一决定导出时机。
 *
 * ServiceFactoryBean
 *
 * @export
 */
public class ServiceBean<T> extends ServiceConfig<T>
        implements InitializingBean,
                DisposableBean,
                ApplicationContextAware,
                BeanNameAware,
                ApplicationEventPublisherAware {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 213195494150089726L;

    /** 服务。保存 {@link #getService} 返回的值。 */
    private final transient Service service;

    /** Spring应用上下文。由 {@link #setApplicationContext} 更新的状态。 */
    private transient ApplicationContext applicationContext;

    /** Bean名称。由 {@link #setBeanName} 更新，{@link #getBeanName} 读取。 */
    private transient String beanName;

    /** 由 {@link #setApplicationEventPublisher} 更新的状态。 */
    private ApplicationEventPublisher applicationEventPublisher;

    /**
     * 使用模块作用域模型 创建 {@code ServiceBean}。
     *
     * @param moduleModel 模块作用域模型
     */
    @Autowired
    public ServiceBean(ModuleModel moduleModel) {
        super(moduleModel);
        this.service = null;
    }

    /**
     * 构造时保存Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     */
    public ServiceBean(ApplicationContext applicationContext) {
        super();
        this.service = null;
        this.applicationContext = applicationContext;
        this.setScopeModel(DubboBeanUtils.getModuleModel(applicationContext));
    }

    /**
     * 构造时保存Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     * @param moduleModel 模块作用域模型
     */
    public ServiceBean(ApplicationContext applicationContext, ModuleModel moduleModel) {
        super(moduleModel);
        this.service = null;
        this.applicationContext = applicationContext;
    }

    /**
     * 构造时保存服务、Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     * @param service 服务
     */
    public ServiceBean(ApplicationContext applicationContext, Service service) {
        super(service);
        this.service = service;
        this.applicationContext = applicationContext;
        this.setScopeModel(DubboBeanUtils.getModuleModel(applicationContext));
    }

    /**
     * 构造时保存服务、Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     * @param moduleModel 模块作用域模型
     * @param service 服务
     */
    public ServiceBean(ApplicationContext applicationContext, ModuleModel moduleModel, Service service) {
        super(moduleModel, service);
        this.service = service;
        this.applicationContext = applicationContext;
    }

    /**
     * 设置Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 将 {@code name} 保存到字段 {@code beanName}。
     *
     * @param name 名称
     */
    @Override
    public void setBeanName(String name) {
        this.beanName = name;
    }

    /**
     * 读取服务。
     *
     * Gets associated {@link Service}
     *
     * @return associated {@link Service}
     */
    public Service getService() {
        return service;
    }

    /**
     * 缺少服务路径时用接口名补齐，将自己加入当前模块的配置管理器，再把部署器标为待处理。
     *
     * @see org.springframework.beans.factory.InitializingBean#afterPropertiesSet
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        if (StringUtils.isEmpty(getPath())) {
            if (StringUtils.isNotEmpty(getInterface())) {
                setPath(getInterface());
            }
        }
        // register service bean
        ModuleModel moduleModel = DubboBeanUtils.getModuleModel(applicationContext);
        // 发布配置进入模块以后，部署器才能在启动时遍历到它。
        moduleModel.getConfigManager().addService(this);
        moduleModel.getDeployer().setPending();
    }

    /**
     * 读取Bean名称。
     *
     * Get the name of {@link ServiceBean}
     *
     * @return {@link ServiceBean}'s name
     * @since 2.6.5
     */
    @Parameter(excluded = true, attribute = false)
    public String getBeanName() {
        return this.beanName;
    }

    /**
     * 其中发布导出事件的步骤交给 {@link #publishExportEvent}。
     *
     * @since 2.6.5
     * @see org.apache.dubbo.config.ServiceConfig#exported
     */
    @Override
    protected void exported() {
        super.exported();
        // Publish ServiceBeanExportedEvent
        publishExportEvent();
    }

    /**
     * 发布导出事件。相关处理委托给 {@code applicationEventPublisher.publishEvent}。
     *
     * @since 2.6.5
     */
    private void publishExportEvent() {
        ServiceBeanExportedEvent exportEvent = new ServiceBeanExportedEvent(this);
        applicationEventPublisher.publishEvent(exportEvent);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() throws Exception {
        // no need to call unexport() here, see
        // org.apache.dubbo.config.spring.extension.SpringExtensionInjector.ShutdownHookListener
    }

    // merged from dubbox
    /**
     * 读取服务类。
     * {@code AopUtils.isAopProxy(ref)} 成立时返回 {@code AopUtils.getTargetClass(ref)}。
     *
     * @param ref 业务实现的引用
     * @return 服务类
     * @see org.apache.dubbo.config.ServiceConfigBase#getServiceClass
     */
    @Override
    protected Class getServiceClass(T ref) {
        if (AopUtils.isAopProxy(ref)) {
            return AopUtils.getTargetClass(ref);
        }
        return super.getServiceClass(ref);
    }

    /**
     * 将 {@code applicationEventPublisher} 保存到字段 {@code applicationEventPublisher}。
     *
     * @param applicationEventPublisher
     * @since 2.6.5
     */
    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }
}
