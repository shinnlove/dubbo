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
package org.apache.dubbo.config.spring.beans.factory.annotation;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.spring.util.AnnotationUtils;

import java.beans.PropertyDescriptor;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.PropertyValues;
import org.springframework.beans.factory.BeanClassLoaderAware;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.InjectionMetadata;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.config.InstantiationAwareBeanPostProcessor;
import org.springframework.beans.factory.support.MergedBeanDefinitionPostProcessor;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.env.Environment;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.StringUtils;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_DUBBO_BEAN_INITIALIZER;
import static org.springframework.core.BridgeMethodResolver.findBridgedMethod;
import static org.springframework.core.BridgeMethodResolver.isVisibilityBridgeMethodPair;

/**
 * Spring 容器中的服务配置中的处理器。承接 {@code InstantiationAwareBeanPostProcessor} 的约定。
 *
 * Abstract common {@link BeanPostProcessor} implementation for customized annotation that annotated injected-object.
 */
@SuppressWarnings("unchecked")
public abstract class AbstractAnnotationBeanPostProcessor
        implements InstantiationAwareBeanPostProcessor,
                MergedBeanDefinitionPostProcessor,
                BeanFactoryAware,
                BeanClassLoaderAware,
                EnvironmentAware,
                DisposableBean {

    /** 缓存大小的取值为 {@code Integer.getInteger("", 32)}。 */
    private static final int CACHE_SIZE = Integer.getInteger("", 32);

    /** 记录 AbstractAnnotationBeanPostProcessor 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /** 注解类型集合。保存 {@link #getAnnotationTypes} 返回的值。 */
    private final Class<? extends Annotation>[] annotationTypes;

    /** {@code injectionMetadataCache}的索引，映射类型为 {@code ConcurrentMap<String, AbstractAnnotationBeanPostProcessor.AnnotatedInjectionMetadata>}。 */
    private final ConcurrentMap<String, AbstractAnnotationBeanPostProcessor.AnnotatedInjectionMetadata>
            injectionMetadataCache = new ConcurrentHashMap<>(CACHE_SIZE);

    /** Spring容器。由 {@link #setBeanFactory} 更新，{@link #getBeanFactory} 读取。 */
    private ConfigurableListableBeanFactory beanFactory;

    /** 配置环境。由 {@link #setEnvironment} 更新，{@link #getEnvironment} 读取。 */
    private Environment environment;

    /** 类加载器。由 {@link #setBeanClassLoader} 更新，{@link #getClassLoader} 读取。 */
    private ClassLoader classLoader;

    /** 顺序。 */
    private int order = Ordered.LOWEST_PRECEDENCE;

    /**
     * 构造时保存注解类型集合。
     *
     * @param annotationTypes the multiple types of {@link Annotation annotations}
     */
    public AbstractAnnotationBeanPostProcessor(Class<? extends Annotation>... annotationTypes) {
        Assert.notEmpty(annotationTypes, "The argument of annotations' types must not empty");
        this.annotationTypes = annotationTypes;
    }

    /**
     * 相关处理委托给 {@code allElements.addAll}。
     */
    private static <T> Collection<T> combine(Collection<? extends T>... elements) {
        List<T> allElements = new ArrayList<>();
        for (Collection<? extends T> e : elements) {
            allElements.addAll(e);
        }
        return allElements;
    }

    /**
     * 读取注解类型。
     *
     * Annotation type
     *
     * @return non-null
     * @deprecated 2.7.3, uses {@link #getAnnotationTypes()}
     */
    @Deprecated
    public final Class<? extends Annotation> getAnnotationType() {
        return annotationTypes[0];
    }

    /**
     * 读取注解类型集合。
     *
     * @return 注解类型集合
     */
    protected final Class<? extends Annotation>[] getAnnotationTypes() {
        return annotationTypes;
    }

    /**
     * 将 {@code (ConfigurableListableBeanFactory) beanFactory} 保存到字段 {@code beanFactory}。
     *
     * @param beanFactory Spring容器
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        Assert.isInstanceOf(
                ConfigurableListableBeanFactory.class,
                beanFactory,
                "AnnotationInjectedBeanPostProcessor requires a ConfigurableListableBeanFactory");
        this.beanFactory = (ConfigurableListableBeanFactory) beanFactory;
    }

    /**
     * 查找字段注解元数据。相关处理委托给 {@code ReflectionUtils.doWithFields}。
     *
     * Finds {@link InjectionMetadata.InjectedElement} Metadata from annotated fields
     *
     * @param beanClass The {@link Class} of Bean
     * @return non-null {@link List}
     */
    private List<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> findFieldAnnotationMetadata(
            final Class<?> beanClass) {

        final List<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> elements = new LinkedList<>();

        ReflectionUtils.doWithFields(beanClass, field -> {
            for (Class<? extends Annotation> annotationType : getAnnotationTypes()) {

                AnnotationAttributes attributes =
                        AnnotationUtils.getAnnotationAttributes(field, annotationType, getEnvironment(), true, true);

                if (attributes != null) {

                    if (Modifier.isStatic(field.getModifiers())) {
                        if (logger.isWarnEnabled()) {
                            logger.warn(
                                    CONFIG_DUBBO_BEAN_INITIALIZER,
                                    "",
                                    "",
                                    "@" + annotationType.getName() + " is not supported on static fields: " + field);
                        }
                        return;
                    }

                    elements.add(new AnnotatedFieldElement(field, attributes));
                }
            }
        });

        return elements;
    }

    /**
     * 查找带注解的方法元数据。相关处理委托给 {@code ReflectionUtils.doWithMethods}。
     *
     * Finds {@link InjectionMetadata.InjectedElement} Metadata from annotated methods
     *
     * @param beanClass The {@link Class} of Bean
     * @return non-null {@link List}
     */
    private List<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> findAnnotatedMethodMetadata(
            final Class<?> beanClass) {

        final List<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> elements = new LinkedList<>();

        ReflectionUtils.doWithMethods(beanClass, method -> {
            Method bridgedMethod = findBridgedMethod(method);

            if (!isVisibilityBridgeMethodPair(method, bridgedMethod)) {
                return;
            }

            if (method.getAnnotation(Bean.class) != null) {
                // DO NOT inject to Java-config class's @Bean method
                return;
            }

            for (Class<? extends Annotation> annotationType : getAnnotationTypes()) {

                AnnotationAttributes attributes = AnnotationUtils.getAnnotationAttributes(
                        bridgedMethod, annotationType, getEnvironment(), true, true);

                if (attributes != null && method.equals(ClassUtils.getMostSpecificMethod(method, beanClass))) {
                    if (Modifier.isStatic(method.getModifiers())) {
                        throw new IllegalStateException("When using @" + annotationType.getName()
                                + " to inject interface proxy, it is not supported on static methods: " + method);
                    }
                    if (method.getParameterTypes().length != 1) {
                        throw new IllegalStateException("When using @" + annotationType.getName()
                                + " to inject interface proxy, the method must have only one parameter: " + method);
                    }
                    PropertyDescriptor pd = BeanUtils.findPropertyForMethod(bridgedMethod, beanClass);
                    elements.add(new AnnotatedMethodElement(method, pd, attributes));
                }
            }
        });

        return elements;
    }

    /**
     * 构造带注解的元数据。其中查找字段注解元数据的步骤交给 {@link #findFieldAnnotationMetadata}。
     *
     * @param beanClass Bean类型
     */
    private AbstractAnnotationBeanPostProcessor.AnnotatedInjectionMetadata buildAnnotatedMetadata(
            final Class<?> beanClass) {
        Collection<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> fieldElements =
                findFieldAnnotationMetadata(beanClass);
        Collection<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> methodElements =
                findAnnotatedMethodMetadata(beanClass);
        return new AnnotatedInjectionMetadata(beanClass, fieldElements, methodElements);
    }

    /**
     * 内部调用 {@link #needsRefreshInjectionMetadata}。
     *
     * @param beanName Bean名称
     * @param clazz Java类型
     */
    protected AnnotatedInjectionMetadata findInjectionMetadata(String beanName, Class<?> clazz, PropertyValues pvs) {
        // Fall back to class name as cache key, for backwards compatibility with custom callers.
        String cacheKey = (StringUtils.hasLength(beanName) ? beanName : clazz.getName());
        // Quick check on the concurrent map first, with minimal locking.
        AbstractAnnotationBeanPostProcessor.AnnotatedInjectionMetadata metadata =
                this.injectionMetadataCache.get(cacheKey);
        if (needsRefreshInjectionMetadata(metadata, clazz)) {
            synchronized (this.injectionMetadataCache) {
                metadata = this.injectionMetadataCache.get(cacheKey);

                if (needsRefreshInjectionMetadata(metadata, clazz)) {
                    if (metadata != null) {
                        metadata.clear(pvs);
                    }
                    try {
                        metadata = buildAnnotatedMetadata(clazz);
                        this.injectionMetadataCache.put(cacheKey, metadata);
                    } catch (NoClassDefFoundError err) {
                        throw new IllegalStateException(
                                "Failed to introspect object class [" + clazz.getName()
                                        + "] for annotation metadata: could not find class that it depends on",
                                err);
                    }
                }
            }
        }
        return metadata;
    }

    // Use custom check method to compatible with Spring 4.x
    /**
     * 检查当前状态。判定条件为 {@code (metadata == null || metadata.needsRefresh(clazz))}。
     *
     * @param metadata 元数据
     * @param clazz Java类型
     * @return 条件是否成立
     */
    private boolean needsRefreshInjectionMetadata(AnnotatedInjectionMetadata metadata, Class<?> clazz) {
        return (metadata == null || metadata.needsRefresh(clazz));
    }

    /**
     * 执行期间清空 {@code injectionMetadataCache}。
     */
    @Override
    public void destroy() throws Exception {

        injectionMetadataCache.clear();

        if (logger.isInfoEnabled()) {
            logger.info(getClass() + " was destroying!");
        }
    }

    /**
     * 设置类加载器。
     *
     * @param classLoader 类加载器
     */
    @Override
    public void setBeanClassLoader(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }

    /**
     * 设置配置环境。
     *
     * @param environment 配置环境
     */
    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    /**
     * 读取配置环境。
     *
     * @return 配置环境
     */
    protected Environment getEnvironment() {
        return environment;
    }

    /**
     * 读取类加载器。
     *
     * @return 类加载器
     */
    protected ClassLoader getClassLoader() {
        return classLoader;
    }

    /**
     * 读取Spring容器。
     *
     * @return Spring容器
     */
    protected ConfigurableListableBeanFactory getBeanFactory() {
        return beanFactory;
    }

    /**
     * 结果取自 {@code doGetInjectedBean(attributes, bean, beanName, injectedType, injectedElement)}。
     *
     * Get injected-object from specified {@link AnnotationAttributes annotation attributes} and Bean Class
     *
     * @param attributes      {@link AnnotationAttributes the annotation attributes}
     * @param bean            Current bean that will be injected
     * @param beanName        Current bean name that will be injected
     * @param injectedType    the type of injected-object
     * @param injectedElement {@link AnnotatedInjectElement}
     * @return An injected object
     * @throws Exception If getting is failed
     */
    protected Object getInjectedObject(
            AnnotationAttributes attributes,
            Object bean,
            String beanName,
            Class<?> injectedType,
            AnnotatedInjectElement injectedElement)
            throws Exception {
        return doGetInjectedBean(attributes, bean, beanName, injectedType, injectedElement);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Prepare injection data after found injection elements
     *
     * @param metadata
     * @throws Exception
     */
    protected void prepareInjection(AnnotatedInjectionMetadata metadata) throws Exception {}

    /**
     * 实现 {@code doGetInjectedBean} 时以属性集合、Bean对象为输入，返回 {@code Object} 类型的结果。
     *
     * Subclass must implement this method to get injected-object. The context objects could help this method if
     * necessary :
     * <ul>
     * <li>{@link #getBeanFactory() BeanFactory}</li>
     * <li>{@link #getClassLoader() ClassLoader}</li>
     * <li>{@link #getEnvironment() Environment}</li>
     * </ul>
     *
     * @param attributes      {@link AnnotationAttributes the annotation attributes}
     * @param bean            Current bean that will be injected
     * @param beanName        Current bean name that will be injected
     * @param injectedType    the type of injected-object
     * @param injectedElement {@link AnnotatedInjectElement}
     * @return The injected object
     * @throws Exception If resolving an injected object is failed.
     */
    protected abstract Object doGetInjectedBean(
            AnnotationAttributes attributes,
            Object bean,
            String beanName,
            Class<?> injectedType,
            AnnotatedInjectElement injectedElement)
            throws Exception;

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param beanClass Bean类型
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessBeforeInstantiation(Class<?> beanClass, String beanName) throws BeansException {
        return null;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     * @return 条件是否成立
     */
    @Override
    public boolean postProcessAfterInstantiation(Object bean, String beanName) throws BeansException {
        return true;
    }

    /**
     * 返回路径中使用 {@code bean} 作为结果。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    /**
     * 返回路径中使用 {@code bean} 作为结果。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    /**
     * Spring 容器中的服务配置中的 {@code AnnotatedInjectionMetadata}。
     * 承接 {@code InjectionMetadata} 的约定。
     *
     * {@link Annotation Annotated} {@link InjectionMetadata} implementation
     */
    protected static class AnnotatedInjectionMetadata extends InjectionMetadata {

        /** 目标类。 */
        private Class<?> targetClass;

        /** 保存 {@link #getFieldElements} 返回的值。 */
        private final Collection<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> fieldElements;

        /** 保存 {@link #getMethodElements} 返回的值。 */
        private final Collection<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> methodElements;

        /**
         * 构造时保存目标类、{@code fieldElements}、{@code methodElements}。
         *
         * @param targetClass 目标类
         */
        public AnnotatedInjectionMetadata(
                Class<?> targetClass,
                Collection<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> fieldElements,
                Collection<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> methodElements) {
            super(targetClass, combine(fieldElements, methodElements));
            this.targetClass = targetClass;
            this.fieldElements = fieldElements;
            this.methodElements = methodElements;
        }

        /**
         * 返回字段 {@code fieldElements}。
         */
        public Collection<AbstractAnnotationBeanPostProcessor.AnnotatedFieldElement> getFieldElements() {
            return fieldElements;
        }

        /**
         * 返回字段 {@code methodElements}。
         */
        public Collection<AbstractAnnotationBeanPostProcessor.AnnotatedMethodElement> getMethodElements() {
            return methodElements;
        }

        // @Override // since Spring 5.2.4
        /**
         * {@code this.targetClass == clazz} 成立时返回 {@code false}。
         * 相关处理委托给 {@code targetClass.isAssignableFrom}。
         *
         * @param clazz Java类型
         * @return 条件是否成立
         */
        protected boolean needsRefresh(Class<?> clazz) {
            if (this.targetClass == clazz) {
                return false;
            }
            // IGNORE Spring CGLIB enhanced class
            if (targetClass.isAssignableFrom(clazz) && clazz.getName().contains("$$EnhancerBySpringCGLIB$$")) {
                return false;
            }

            if (targetClass.isAssignableFrom(clazz) && clazz.getName().contains("$$SpringCGLIB$$")) {
                return false;
            }

            return true;
        }
    }

    /**
     * 保存Spring 容器中的服务配置所需的属性集合、{@code injectedObject}、{@code injectedType}。
     *
     * {@link Annotation Annotated} {@link Method} {@link InjectionMetadata.InjectedElement}
     */
    protected class AnnotatedInjectElement extends InjectionMetadata.InjectedElement {

        /** 属性集合。 */
        public final AnnotationAttributes attributes;

        public volatile Object injectedObject;

        /** 保存 {@link #getInjectedType} 返回的值。 */
        public Class<?> injectedType;

        /**
         * 构造时保存属性集合。
         *
         * @param attributes 属性集合
         */
        protected AnnotatedInjectElement(Member member, PropertyDescriptor pd, AnnotationAttributes attributes) {
            super(member, pd);
            this.attributes = attributes;
        }

        /**
         * 内部调用 {@link #getInjectedType}。
         *
         * @param bean Bean对象
         * @param beanName Bean名称
         */
        @Override
        protected void inject(Object bean, String beanName, PropertyValues pvs) throws Throwable {

            Object injectedObject = getInjectedObject(attributes, bean, beanName, getInjectedType(), this);

            if (member instanceof Field) {
                Field field = (Field) member;
                ReflectionUtils.makeAccessible(field);
                field.set(bean, injectedObject);
            } else if (member instanceof Method) {
                Method method = (Method) member;
                ReflectionUtils.makeAccessible(method);
                method.invoke(bean, injectedObject);
            }
        }

        /**
         * 相关处理委托给 {@code this.pd.getPropertyType}。
         *
         * @return 对应的 Java 类型
         */
        public Class<?> getInjectedType() throws ClassNotFoundException {
            if (injectedType == null) {
                if (this.isField) {
                    injectedType = ((Field) this.member).getType();
                } else if (this.pd != null) {
                    return this.pd.getPropertyType();
                } else {
                    Method method = (Method) this.member;
                    if (method.getParameterTypes().length > 0) {
                        injectedType = method.getParameterTypes()[0];
                    } else {
                        throw new IllegalStateException("get injected type failed");
                    }
                }
            }
            return injectedType;
        }

        /**
         * 读取属性名称。
         *
         * @return 属性名称
         */
        public String getPropertyName() {
            if (member instanceof Field) {
                Field field = (Field) member;
                return field.getName();
            } else if (this.pd != null) {
                // If it is method element, using propertyName of PropertyDescriptor
                return pd.getName();
            } else {
                Method method = (Method) this.member;
                return method.getName();
            }
        }
    }

    /**
     * Spring 容器中的服务配置中的 {@code AnnotatedMethodElement}。
     * 承接 {@link org.apache.dubbo.config.spring.beans.factory.annotation.AbstractAnnotationBeanPostProcessor.AnnotatedInjectElement} 的约定。
     */
    protected class AnnotatedMethodElement extends AnnotatedInjectElement {

        /** 方法。 */
        public final Method method;

        /**
         * 构造时保存方法。
         *
         * @param method 方法
         * @param attributes 属性集合
         */
        protected AnnotatedMethodElement(Method method, PropertyDescriptor pd, AnnotationAttributes attributes) {
            super(method, pd, attributes);
            this.method = method;
        }
    }

    /**
     * Spring 容器中的服务配置中的 {@code AnnotatedFieldElement}。
     * 承接 {@link org.apache.dubbo.config.spring.beans.factory.annotation.AbstractAnnotationBeanPostProcessor.AnnotatedInjectElement} 的约定。
     */
    public class AnnotatedFieldElement extends AnnotatedInjectElement {

        /** 字段。 */
        public final Field field;

        /**
         * 构造时保存字段。
         *
         * @param field 字段
         * @param attributes 属性集合
         */
        protected AnnotatedFieldElement(Field field, AnnotationAttributes attributes) {
            super(field, null, attributes);
            this.field = field;
        }
    }
}
