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
package org.apache.dubbo.config.spring.context;

import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ModelConstants;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.ApplicationContext;

/**
 * 保存Spring 容器中的服务配置所需的注册中心、Spring容器、Spring应用上下文。
 *
 * Dubbo spring initialization context object
 */
public class DubboSpringInitContext {

    /** 注册中心。由 {@link #setRegistry} 更新，{@link #getRegistry} 读取。 */
    private BeanDefinitionRegistry registry;

    /** Spring容器。由 {@link #setBeanFactory} 更新，{@link #getBeanFactory} 读取。 */
    private ConfigurableListableBeanFactory beanFactory;

    /** Spring应用上下文。由 {@link #setApplicationContext} 更新，{@link #getApplicationContext} 读取。 */
    private ApplicationContext applicationContext;

    /** 模块作用域模型。由 {@link #setModuleModel} 更新，{@link #getModuleModel} 读取。 */
    private ModuleModel moduleModel;

    /** 模块属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> moduleAttributes = new HashMap<>();

    /** 由 {@link #markAsBound} 更新的状态。 */
    private volatile boolean bound;

    /**
     * 将 {@code true} 保存到字段 {@code bound}。
     */
    public void markAsBound() {
        bound = true;
    }

    /**
     * 读取注册中心。
     *
     * @return 注册中心
     */
    public BeanDefinitionRegistry getRegistry() {
        return registry;
    }

    /**
     * 设置注册中心。
     *
     * @param registry Spring Bean 定义注册表
     */
    void setRegistry(BeanDefinitionRegistry registry) {
        this.registry = registry;
    }

    /**
     * 读取Spring容器。
     *
     * @return Spring容器
     */
    public ConfigurableListableBeanFactory getBeanFactory() {
        return beanFactory;
    }

    /**
     * 设置Spring容器。
     *
     * @param beanFactory Spring容器
     */
    void setBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    /**
     * 读取Spring应用上下文。
     *
     * @return Spring应用上下文
     */
    public ApplicationContext getApplicationContext() {
        return applicationContext;
    }

    /**
     * 设置Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     */
    void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 读取应用作用域模型。相关处理委托给 {@code moduleModel.getApplicationModel}。
     *
     * @return 应用作用域模型
     */
    public ApplicationModel getApplicationModel() {
        return (moduleModel == null) ? null : moduleModel.getApplicationModel();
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
     * 设置模块作用域模型。
     *
     * Change the binding ModuleModel, the ModuleModel and DubboBootstrap must be matched.
     *
     * @param moduleModel
     */
    public void setModuleModel(ModuleModel moduleModel) {
        if (bound) {
            throw new IllegalStateException("Cannot change ModuleModel after bound context");
        }
        this.moduleModel = moduleModel;
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code (boolean) moduleAttributes.get(ModelConstants.KEEP_RUNNING_ON_SPRING_CLOSED)}。
     *
     * @return 条件是否成立
     */
    public boolean isKeepRunningOnSpringClosed() {
        return (boolean) moduleAttributes.get(ModelConstants.KEEP_RUNNING_ON_SPRING_CLOSED);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.setModuleAttribute(ModelConstants.KEEP_RUNNING_ON_SPRING_CLOSED, keepRunningOnSpringClosed)}。
     *
     * Keep Dubbo running when spring is stopped
     * @param keepRunningOnSpringClosed
     */
    public void setKeepRunningOnSpringClosed(boolean keepRunningOnSpringClosed) {
        this.setModuleAttribute(ModelConstants.KEEP_RUNNING_ON_SPRING_CLOSED, keepRunningOnSpringClosed);
    }

    /**
     * 读取模块属性集合。
     *
     * @return 模块属性集合
     */
    public Map<String, Object> getModuleAttributes() {
        return moduleAttributes;
    }

    /**
     * 设置模块属性。具体调用 {@code this.moduleAttributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void setModuleAttribute(String key, Object value) {
        this.moduleAttributes.put(key, value);
    }
}
