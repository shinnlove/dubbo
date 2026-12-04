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
package org.apache.dubbo.config.spring.reference;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.spring.ReferenceBean;
import org.apache.dubbo.config.spring.util.DubboBeanUtils;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_DUBBO_BEAN_INITIALIZER;

/**
 * 维护 Spring 引用名称、配置键和 {@link org.apache.dubbo.config.spring.ReferenceBean} 之间的对应关系。
 * 把收集到的声明转换成模块可部署的引用配置。
 */
public class ReferenceBeanManager implements ApplicationContextAware {
    /** 字符串常量，取值为 {@code "dubboReferenceBeanManager"}。 */
    public static final String BEAN_NAME = "dubboReferenceBeanManager";

    /** 记录 ReferenceBeanManager 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    // reference key -> reference bean names
    /** 服务引用键映射表的索引，映射类型为 {@code ConcurrentMap<String, CopyOnWriteArrayList<String>>}。 */
    private ConcurrentMap<String, CopyOnWriteArrayList<String>> referenceKeyMap = new ConcurrentHashMap<>();

    // reference alias -> reference bean name
    /** {@code referenceAliasMap}的索引，映射类型为 {@code ConcurrentMap<String, String>}。 */
    private ConcurrentMap<String, String> referenceAliasMap = new ConcurrentHashMap<>();

    // reference bean name -> ReferenceBean
    /** 服务引用Bean对象映射表的索引，映射类型为 {@code ConcurrentMap<String, ReferenceBean>}。 */
    private ConcurrentMap<String, ReferenceBean> referenceBeanMap = new ConcurrentHashMap<>();

    // reference key -> ReferenceConfig instance
    /** 服务引用配置映射表的索引，映射类型为 {@code ConcurrentMap<String, ReferenceConfig>}。 */
    private ConcurrentMap<String, ReferenceConfig> referenceConfigMap = new ConcurrentHashMap<>();

    /** Spring应用上下文。由 {@link #setApplicationContext} 更新的状态。 */
    private ApplicationContext applicationContext;

    /** 初始化标志。由 {@link #prepareReferenceBeans} 更新的状态。 */
    private volatile boolean initialized = false;

    /** 模块作用域模型。由 {@link #prepareReferenceBeans} 更新的状态。 */
    private ModuleModel moduleModel;

    /**
     * 添加服务引用。内部调用 {@link #getReferenceKeyByBeanName}。
     *
     * @param referenceBean 服务引用Bean对象
     */
    public void addReference(ReferenceBean referenceBean) throws Exception {
        String referenceBeanName = referenceBean.getId();
        Assert.notEmptyString(referenceBeanName, "The id of ReferenceBean cannot be empty");

        if (!initialized) {
            // TODO add issue url to describe early initialization
            logger.warn(
                    CONFIG_DUBBO_BEAN_INITIALIZER,
                    "",
                    "",
                    "Early initialize reference bean before DubboConfigBeanInitializer,"
                            + " the BeanPostProcessor has not been loaded at this time, which may cause abnormalities in some components (such as seata): "
                            + referenceBeanName
                            + " = " + ReferenceBeanSupport.generateReferenceKey(referenceBean, applicationContext));
        }
        String referenceKey = getReferenceKeyByBeanName(referenceBeanName);
        if (StringUtils.isEmpty(referenceKey)) {
            referenceKey = ReferenceBeanSupport.generateReferenceKey(referenceBean, applicationContext);
        }
        ReferenceBean oldReferenceBean = referenceBeanMap.get(referenceBeanName);
        if (oldReferenceBean != null) {
            if (referenceBean != oldReferenceBean) {
                String oldReferenceKey =
                        ReferenceBeanSupport.generateReferenceKey(oldReferenceBean, applicationContext);
                throw new IllegalStateException("Found duplicated ReferenceBean with id: " + referenceBeanName
                        + ", old: " + oldReferenceKey + ", new: " + referenceKey);
            }
            return;
        }
        referenceBeanMap.put(referenceBeanName, referenceBean);
        // save cache, map reference key to referenceBeanName
        this.registerReferenceKeyAndBeanName(referenceKey, referenceBeanName);

        // if add reference after prepareReferenceBeans(), should init it immediately.
        if (initialized) {
            initReferenceBean(referenceBean);
        }
    }

    /**
     * 相关处理委托给 {@code referenceKeyMap.entrySet}。
     *
     * @param referenceBeanName 服务引用Bean对象名称
     */
    private String getReferenceKeyByBeanName(String referenceBeanName) {
        Set<Map.Entry<String, CopyOnWriteArrayList<String>>> entries = referenceKeyMap.entrySet();
        for (Map.Entry<String, CopyOnWriteArrayList<String>> entry : entries) {
            if (entry.getValue().contains(referenceBeanName)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code list.addIfAbsent}。
     *
     * @param referenceKey 服务引用键
     */
    public void registerReferenceKeyAndBeanName(String referenceKey, String referenceBeanNameOrAlias) {
        CopyOnWriteArrayList<String> list = ConcurrentHashMapUtils.computeIfAbsent(
                referenceKeyMap, referenceKey, (key) -> new CopyOnWriteArrayList<>());
        if (list.addIfAbsent(referenceBeanNameOrAlias)) {
            // register bean name as alias
            referenceAliasMap.put(referenceBeanNameOrAlias, list.get(0));
        }
    }

    /**
     * 内部调用 {@link #transformName}。
     */
    public ReferenceBean getById(String referenceBeanNameOrAlias) {
        String referenceBeanName = transformName(referenceBeanNameOrAlias);
        return referenceBeanMap.get(referenceBeanName);
    }

    // convert reference name/alias to referenceBeanName
    /**
     * 相关处理委托给 {@code referenceAliasMap.getOrDefault}。
     */
    private String transformName(String referenceBeanNameOrAlias) {
        return referenceAliasMap.getOrDefault(referenceBeanNameOrAlias, referenceBeanNameOrAlias);
    }

    /**
     * 相关处理委托给 {@code referenceKeyMap.getOrDefault}。
     *
     * @param key 键
     */
    public List<String> getBeanNamesByKey(String key) {
        return Collections.unmodifiableList(referenceKeyMap.getOrDefault(key, new CopyOnWriteArrayList<>()));
    }

    /**
     * 新建并返回 {@code HashSet}。读取引用集合。
     *
     * @return 引用集合
     */
    public Collection<ReferenceBean> getReferences() {
        return new HashSet<>(referenceBeanMap.values());
    }

    /**
     * 设置Spring应用上下文。
     *
     * @param applicationContext Spring应用上下文
     * @throws BeansException Spring 容器处理 Bean 时发生错误
     */
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    /**
     * 其中读取引用集合的步骤交给 {@link #getReferences}。
     *
     * Initialize all reference beans, call at Dubbo starting
     *
     * @throws Exception
     */
    public void prepareReferenceBeans() throws Exception {
        // get moduleModel here (called by DubboConfigBeanInitializer#afterPropertiesSet) to avoid getting null result.
        moduleModel = DubboBeanUtils.getModuleModel(applicationContext);
        initialized = true;
        for (ReferenceBean referenceBean : getReferences()) {
            initReferenceBean(referenceBean);
        }
    }

    /**
     * 根据引用 Bean 的属性初始化或关联 ReferenceConfig。惰性代理随后从这份配置取得调用目标。
     *
     * NOTE: This method should only call after all dubbo config beans and all property resolvers is loaded.
     *
     * @param referenceBean
     * @throws Exception
     */
    public synchronized void initReferenceBean(ReferenceBean referenceBean) throws Exception {

        if (referenceBean.getReferenceConfig() != null) {
            return;
        }

        // TOTO check same unique service name but difference reference key (means difference attributes).

        // reference key
        String referenceKey = getReferenceKeyByBeanName(referenceBean.getId());
        if (StringUtils.isEmpty(referenceKey)) {
            referenceKey = ReferenceBeanSupport.generateReferenceKey(referenceBean, applicationContext);
        }

        ReferenceConfig referenceConfig = referenceConfigMap.get(referenceKey);
        if (referenceConfig == null) {
            // create real ReferenceConfig
            Map<String, Object> referenceAttributes = ReferenceBeanSupport.getReferenceAttributes(referenceBean);
            referenceConfig = ReferenceCreator.create(referenceAttributes, applicationContext)
                    .defaultInterfaceClass(referenceBean.getObjectType())
                    .build();

            // set id if it is not a generated name
            if (referenceBean.getId() != null && !referenceBean.getId().contains("#")) {
                referenceConfig.setId(referenceBean.getId());
            }

            // cache referenceConfig
            referenceConfigMap.put(referenceKey, referenceConfig);

            // register ReferenceConfig
            moduleModel.getConfigManager().addReference(referenceConfig);
            moduleModel.getDeployer().setPending();
        }

        // associate referenceConfig to referenceBean
        referenceBean.setKeyAndReferenceConfig(referenceKey, referenceConfig);
    }
}
