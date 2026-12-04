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
package org.apache.dubbo.common.beans.factory;

import org.apache.dubbo.common.beans.ScopeBeanException;
import org.apache.dubbo.common.beans.support.InstantiationStrategy;
import org.apache.dubbo.common.extension.ExtensionAccessor;
import org.apache.dubbo.common.extension.ExtensionAccessorAware;
import org.apache.dubbo.common.extension.ExtensionPostProcessor;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.resource.Initializable;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.Pair;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.TypeUtils;
import org.apache.dubbo.rpc.model.ScopeModelAccessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_FAILED_DESTROY_INVOKER;

/**
 * Dubbo 公共组件中的工厂。处理入口为 {@code createAndRegisterBean}。
 *
 * A bean factory for internal sharing.
 */
public final class ScopeBeanFactory {

    /** 记录 ScopeBeanFactory 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(ScopeBeanFactory.class);

    /** 父级。 */
    private final ScopeBeanFactory parent;

    /** 在 构造函数 中通过 {@code getExtensionDirector} 访问的 {@code ExtensionAccessor}。 */
    private final ExtensionAccessor extensionAccessor;

    private final List<ExtensionPostProcessor> extensionPostProcessors;

    /** {@code beanNameIdCounterMap}的索引，映射类型为 {@code Map<Class<?>, AtomicInteger>}。 */
    private final Map<Class<?>, AtomicInteger> beanNameIdCounterMap = CollectionUtils.newConcurrentHashMap();

    /** 由 {@code registerBean} 添加元素的列表Bean对象信息。 */
    private final List<BeanInfo> registeredBeanInfos = new CopyOnWriteArrayList<>();

    /** 由 {@code registerBeanDefinition} 添加元素的列表Bean对象定义。 */
    private final List<BeanDefinition<?>> registeredBeanDefinitions = new CopyOnWriteArrayList<>();

    /** 在 {@link #createAndRegisterBean} 中通过 {@code instantiate} 访问的 {@code InstantiationStrategy}。 */
    private InstantiationStrategy instantiationStrategy;

    /** 销毁标志。 */
    private final AtomicBoolean destroyed = new AtomicBoolean();

    /** 保存 {@link #getRegisteredClasses} 返回的值。 */
    private final Set<Class<?>> registeredClasses = new ConcurrentHashSet<>();

    /** Bean对象缓存的索引，映射类型为 {@code Map<Pair<Class<?>, String>, Optional<Object>>}。 */
    private final Map<Pair<Class<?>, String>, Optional<Object>> beanCache = CollectionUtils.newConcurrentHashMap();

    /**
     * 构造时保存父级、{@code extensionAccessor}。
     *
     * @param parent 父级
     */
    public ScopeBeanFactory(ScopeBeanFactory parent, ExtensionAccessor extensionAccessor) {
        this.parent = parent;
        this.extensionAccessor = extensionAccessor;
        extensionPostProcessors = extensionAccessor.getExtensionDirector().getExtensionPostProcessors();
        initInstantiationStrategy();
    }

    private void initInstantiationStrategy() {
        for (ExtensionPostProcessor extensionPostProcessor : extensionPostProcessors) {
            if (extensionPostProcessor instanceof ScopeModelAccessor) {
                instantiationStrategy = new InstantiationStrategy((ScopeModelAccessor) extensionPostProcessor);
                break;
            }
        }
        if (instantiationStrategy == null) {
            instantiationStrategy = new InstantiationStrategy();
        }
    }

    /**
     * 注册Bean对象。结果取自 {@code getOrRegisterBean(null, clazz)}。
     *
     * @param clazz Java类型
     */
    public <T> T registerBean(Class<T> clazz) throws ScopeBeanException {
        return getOrRegisterBean(null, clazz);
    }

    /**
     * 注册Bean对象。结果取自 {@code getOrRegisterBean(name, clazz)}。
     *
     * @param name 名称
     * @param clazz Java类型
     */
    public <T> T registerBean(String name, Class<T> clazz) throws ScopeBeanException {
        return getOrRegisterBean(name, clazz);
    }

    /**
     * 注册Bean定义。具体调用 {@code registerBeanDefinition(null, clazz)}。
     *
     * @param clazz Java类型
     */
    public <T> void registerBeanDefinition(Class<T> clazz) {
        registerBeanDefinition(null, clazz);
    }

    /**
     * 注册Bean定义。
     * 具体调用 {@code registeredBeanDefinitions.add(new BeanDefinition<>(name, clazz))}。
     *
     * @param name 名称
     * @param clazz Java类型
     */
    public <T> void registerBeanDefinition(String name, Class<T> clazz) {
        registeredBeanDefinitions.add(new BeanDefinition<>(name, clazz));
    }

    /**
     * 注册Spring容器。具体调用 {@code registerBeanFactory(null, factory)}。
     *
     * @param factory 工厂
     */
    public <T> void registerBeanFactory(Supplier<T> factory) {
        registerBeanFactory(null, factory);
    }

    /**
     * 注册Spring容器。Java类型为空时抛出 {@code ScopeBeanException}。
     *
     * @param name 名称
     * @param factory 工厂
     */
    @SuppressWarnings("unchecked")
    public <T> void registerBeanFactory(String name, Supplier<T> factory) {
        Class<T> clazz = (Class<T>) TypeUtils.getSuperGenericType(factory.getClass(), 0);
        if (clazz == null) {
            throw new ScopeBeanException("unable to determine bean class from factory's superclass or interface");
        }
        registeredBeanDefinitions.add(new BeanDefinition<>(name, clazz, factory));
    }

    /**
     * 实例有值时抛出 {@code ScopeBeanException}。其中检查销毁标志的步骤交给 {@link #checkDestroyed}。
     *
     * @param name 名称
     * @param clazz Java类型
     */
    private <T> T createAndRegisterBean(String name, Class<T> clazz) {
        checkDestroyed();
        T instance = getBean(name, clazz);
        if (instance != null) {
            throw new ScopeBeanException(
                    "already exists bean with same name and type, name=" + name + ", type=" + clazz.getName());
        }
        try {
            instance = instantiationStrategy.instantiate(clazz);
        } catch (Throwable e) {
            throw new ScopeBeanException("create bean instance failed, type=" + clazz.getName(), e);
        }
        registerBean(name, instance);
        return instance;
    }

    /**
     * 注册Bean对象。具体调用 {@code registerBean(null, bean)}。
     *
     * @param bean Bean对象
     */
    public void registerBean(Object bean) {
        registerBean(null, bean);
    }

    /**
     * 注册Bean对象。{@code containsBean(name, bean)} 成立时直接结束处理。
     *
     * @param name 名称
     * @param bean Bean对象
     */
    public void registerBean(String name, Object bean) {
        checkDestroyed();
        // avoid duplicated register same bean
        if (containsBean(name, bean)) {
            return;
        }

        Class<?> beanClass = bean.getClass();
        if (name == null) {
            name = beanClass.getName() + "#" + getNextId(beanClass);
        }
        initializeBean(name, bean);

        registeredBeanInfos.add(new BeanInfo(name, bean));
        beanCache.entrySet().removeIf(e -> e.getKey().getLeft().isAssignableFrom(beanClass));
    }

    /**
     * 结果取自 {@code getOrRegisterBean(null, type)}。
     *
     * @param type 类型
     */
    public <T> T getOrRegisterBean(Class<T> type) {
        return getOrRegisterBean(null, type);
    }

    /**
     * 其中读取Bean对象的步骤交给 {@code getBean}。
     *
     * @param name 名称
     * @param type 类型
     */
    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    public <T> T getOrRegisterBean(String name, Class<T> type) {
        T bean = getBean(name, type);
        if (bean == null) {
            // lock by type
            synchronized (type) {
                bean = getBean(name, type);
                if (bean == null) {
                    bean = createAndRegisterBean(name, type);
                }
            }
        }
        registeredClasses.add(type);
        return bean;
    }

    /**
     * 结果取自 {@code getOrRegisterBean(null, type, mappingFunction)}。
     *
     * @param type 类型
     */
    public <T> T getOrRegisterBean(Class<T> type, Function<? super Class<T>, ? extends T> mappingFunction) {
        return getOrRegisterBean(null, type, mappingFunction);
    }

    /**
     * 其中读取Bean对象的步骤交给 {@code getBean}。
     *
     * @param name 名称
     * @param type 类型
     */
    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    public <T> T getOrRegisterBean(
            String name, Class<T> type, Function<? super Class<T>, ? extends T> mappingFunction) {
        T bean = getBean(name, type);
        if (bean == null) {
            // lock by type
            synchronized (type) {
                bean = getBean(name, type);
                if (bean == null) {
                    bean = mappingFunction.apply(type);
                    registerBean(name, bean);
                }
            }
        }
        return bean;
    }

    /**
     * 初始化Bean对象。其中检查销毁标志的步骤交给 {@link #checkDestroyed}。
     *
     * @param name 名称
     * @param bean Bean对象
     */
    private void initializeBean(String name, Object bean) {
        checkDestroyed();
        try {
            if (bean instanceof ExtensionAccessorAware) {
                ((ExtensionAccessorAware) bean).setExtensionAccessor(extensionAccessor);
            }
            for (ExtensionPostProcessor processor : extensionPostProcessors) {
                processor.postProcessAfterInitialization(bean, name);
            }
            if (bean instanceof Initializable) {
                ((Initializable) bean).initialize(extensionAccessor);
            }
        } catch (Exception e) {
            throw new ScopeBeanException(
                    "register bean failed! name=" + name + ", type="
                            + bean.getClass().getName(),
                    e);
        }
    }

    /**
     * 其中初始化Bean对象的步骤交给 {@link #initializeBean}。
     *
     * @param type 类型
     */
    @SuppressWarnings("SynchronizationOnLocalVariableOrMethodParameter")
    private void initializeBeanDefinitions(Class<?> type) {
        for (int i = 0, size = registeredBeanDefinitions.size(); i < size; i++) {
            BeanDefinition<?> definition = registeredBeanDefinitions.get(i);
            if (definition.initialized) {
                continue;
            }

            Class<?> beanClass = definition.beanClass;
            if (!type.isAssignableFrom(beanClass)) {
                continue;
            }
            synchronized (type) {
                if (definition.initialized) {
                    continue;
                }

                Object bean;
                Supplier<?> factory = definition.beanFactory;
                if (factory == null) {
                    try {
                        bean = instantiationStrategy.instantiate(beanClass);
                    } catch (Throwable e) {
                        throw new ScopeBeanException("create bean instance failed, type=" + beanClass.getName(), e);
                    }
                } else {
                    initializeBean(definition.name, factory);
                    try {
                        bean = factory.get();
                    } catch (Exception e) {
                        throw new ScopeBeanException("create bean instance failed, type=" + beanClass.getName(), e);
                    }
                }
                registerBean(definition.name, bean);
                definition.initialized = true;
            }
        }
    }

    /**
     * 检查是否包含Bean对象。
     *
     * @param name 名称
     * @param bean Bean对象
     * @return 条件是否成立
     */
    private boolean containsBean(String name, Object bean) {
        for (BeanInfo beanInfo : registeredBeanInfos) {
            if (beanInfo.instance == bean && (name == null || name.equals(beanInfo.name))) {
                return true;
            }
        }
        return false;
    }

    /**
     * 读取下一项标识。
     *
     * @param beanClass Bean类型
     * @return 下一项标识
     */
    private int getNextId(Class<?> beanClass) {
        return beanNameIdCounterMap
                .computeIfAbsent(beanClass, key -> new AtomicInteger())
                .incrementAndGet();
    }

    /**
     * 内部调用 {@link #initializeBeanDefinitions}。
     *
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getBeansOfType(Class<T> type) {
        initializeBeanDefinitions(type);
        List<T> currentBeans = (List<T>) registeredBeanInfos.stream()
                .filter(beanInfo -> type.isInstance(beanInfo.instance))
                .map(beanInfo -> beanInfo.instance)
                .collect(Collectors.toList());
        if (parent != null) {
            currentBeans.addAll(parent.getBeansOfType(type));
        }
        return currentBeans;
    }

    /**
     * 读取Bean对象。结果取自 {@code getBean(null, type)}。
     *
     * @param type 类型
     * @return Bean对象
     */
    public <T> T getBean(Class<T> type) {
        return getBean(null, type);
    }

    /**
     * 读取Bean对象。
     * {@code bean == null && parent != null} 成立时返回 {@code parent.getBean(name, type)}。
     *
     * @param name 名称
     * @param type 类型
     * @return Bean对象
     */
    public <T> T getBean(String name, Class<T> type) {
        T bean = getBeanFromCache(name, type);
        if (bean == null && parent != null) {
            return parent.getBean(name, type);
        }
        return bean;
    }

    /**
     * 内部调用 {@link #initializeBeanDefinitions}。
     *
     * @param name 名称
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    private <T> T getBeanFromCache(String name, Class<T> type) {
        Pair<Class<?>, String> key = Pair.of(type, name);
        Optional<Object> value = beanCache.get(key);
        if (value == null) {
            initializeBeanDefinitions(type);
            value = beanCache.computeIfAbsent(key, k -> {
                try {
                    return Optional.ofNullable(getBeanInternal(name, type));
                } catch (ScopeBeanException e) {
                    return Optional.of(e);
                }
            });
        }
        Object bean = value.orElse(null);
        if (bean instanceof ScopeBeanException) {
            throw (ScopeBeanException) bean;
        }
        return (T) bean;
    }

    /**
     * 读取Bean对象内部。{@code type == Object.class} 成立时返回 {@code null}。
     *
     * @param name 名称
     * @param type 类型
     * @return Bean对象内部
     */
    @SuppressWarnings("unchecked")
    private <T> T getBeanInternal(String name, Class<T> type) {
        // All classes are derived from java.lang.Object, cannot filter bean by it
        if (type == Object.class) {
            return null;
        }
        List<BeanInfo> candidates = null;
        BeanInfo firstCandidate = null;
        for (BeanInfo beanInfo : registeredBeanInfos) {
            // if required bean type is same class/superclass/interface of the registered bean
            if (type.isAssignableFrom(beanInfo.instance.getClass())) {
                if (StringUtils.isEquals(beanInfo.name, name)) {
                    return (T) beanInfo.instance;
                } else {
                    // optimize for only one matched bean
                    if (firstCandidate == null) {
                        firstCandidate = beanInfo;
                    } else {
                        if (candidates == null) {
                            candidates = new ArrayList<>();
                            candidates.add(firstCandidate);
                        }
                        candidates.add(beanInfo);
                    }
                }
            }
        }

        // if bean name not matched and only single candidate
        if (candidates != null) {
            if (candidates.size() == 1) {
                return (T) candidates.get(0).instance;
            } else if (candidates.size() > 1) {
                List<String> candidateBeanNames =
                        candidates.stream().map(beanInfo -> beanInfo.name).collect(Collectors.toList());
                throw new ScopeBeanException("expected single matching bean but found " + candidates.size()
                        + " candidates for type [" + type.getName() + "]: " + candidateBeanNames);
            }
        } else if (firstCandidate != null) {
            return (T) firstCandidate.instance;
        }
        return null;
    }

    /**
     * 执行期间释放 {@code beanInstance}。
     */
    public void destroy() {
        if (destroyed.compareAndSet(false, true)) {
            for (BeanInfo beanInfo : registeredBeanInfos) {
                if (beanInfo.instance instanceof Disposable) {
                    try {
                        Disposable beanInstance = (Disposable) beanInfo.instance;
                        beanInstance.destroy();
                    } catch (Throwable e) {
                        LOGGER.error(
                                CONFIG_FAILED_DESTROY_INVOKER,
                                "",
                                "",
                                "An error occurred when destroy bean [name=" + beanInfo.name + ", bean="
                                        + beanInfo.instance + "]: " + e,
                                e);
                    }
                }
            }
            registeredBeanInfos.clear();
            registeredBeanDefinitions.clear();
            beanCache.clear();
        }
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code destroyed.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed.get();
    }

    /**
     * 检查销毁标志。{@code destroyed.get()} 成立时抛出 {@code IllegalStateException}。
     */
    private void checkDestroyed() {
        if (destroyed.get()) {
            throw new IllegalStateException("ScopeBeanFactory is destroyed");
        }
    }

    /**
     * 保存Dubbo 公共组件所需的名称、实例。
     */
    static final class BeanInfo {
        /** 名称。 */
        private final String name;

        /** 实例。 */
        private final Object instance;

        /**
         * 构造时保存名称、实例。
         *
         * @param name 名称
         * @param instance 实例
         */
        BeanInfo(String name, Object instance) {
            this.name = name;
            this.instance = instance;
        }
    }

    /**
     * 保存Dubbo 公共组件所需的名称、Bean类型、Spring容器。
     */
    static final class BeanDefinition<T> {

        /** 名称。 */
        private final String name;

        /** Bean类型。 */
        private final Class<T> beanClass;

        /** Spring容器。 */
        private final Supplier<T> beanFactory;

        /** 初始化标志。 */
        private volatile boolean initialized;

        /**
         * 构造时保存名称、Bean类型。
         *
         * @param name 名称
         * @param beanClass Bean类型
         */
        BeanDefinition(String name, Class<T> beanClass) {
            this.name = name;
            this.beanClass = beanClass;
            beanFactory = null;
        }

        /**
         * 构造时保存名称、Bean类型、Spring容器。
         *
         * @param name 名称
         * @param beanClass Bean类型
         * @param beanFactory Spring容器
         */
        BeanDefinition(String name, Class<T> beanClass, Supplier<T> beanFactory) {
            this.name = name;
            this.beanClass = beanClass;
            this.beanFactory = beanFactory;
        }
    }

    /**
     * 返回字段 {@code registeredClasses}。
     */
    public Set<Class<?>> getRegisteredClasses() {
        return registeredClasses;
    }
}
