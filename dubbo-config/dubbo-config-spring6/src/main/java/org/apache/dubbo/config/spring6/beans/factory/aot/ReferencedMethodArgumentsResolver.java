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
package org.apache.dubbo.config.spring6.beans.factory.aot;

import org.apache.dubbo.config.spring6.beans.factory.annotation.ReferenceAnnotationWithAotBeanPostProcessor;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.aot.hint.ExecutableMode;
import org.springframework.beans.BeansException;
import org.springframework.beans.TypeConverter;
import org.springframework.beans.factory.InjectionPoint;
import org.springframework.beans.factory.UnsatisfiedDependencyException;
import org.springframework.beans.factory.aot.AutowiredArguments;
import org.springframework.beans.factory.aot.AutowiredFieldValueResolver;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.beans.factory.config.DependencyDescriptor;
import org.springframework.beans.factory.support.RegisteredBean;
import org.springframework.core.MethodParameter;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;
import org.springframework.util.function.ThrowingConsumer;

/**
 * Spring 容器中的服务配置中的解析器。
 * 承接 {@link org.apache.dubbo.config.spring6.beans.factory.aot.AutowiredElementResolver} 的约定。
 *
 * Resolver used to support the autowiring of methods. Typically used in
 * AOT-processed applications as a targeted alternative to the
 * {@link ReferenceAnnotationWithAotBeanPostProcessor
 * ReferenceAnnotationBeanPostProcessor}.
 *
 * <p>When resolving arguments in a native image, the {@link Method} being used
 * must be marked with an {@link ExecutableMode#INTROSPECT introspection} hint
 * so that field annotations can be read. Full {@link ExecutableMode#INVOKE
 * invocation} hints are only required if the
 * {@link #resolveAndInvoke(RegisteredBean, Object)} method of this class is
 * being used (typically to support private methods).
 */
public final class ReferencedMethodArgumentsResolver extends AutowiredElementResolver {

    /** 方法名。 */
    private final String methodName;

    /** 方法的形参类型数组。 */
    private final Class<?>[] parameterTypes;

    /** 必填标志。 */
    private final boolean required;

    @Nullable
    private final String[] shortcuts;

    /**
     * 构造时保存方法名、方法的形参类型数组、必填标志。
     *
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param required 必填标志
     */
    private ReferencedMethodArgumentsResolver(
            String methodName, Class<?>[] parameterTypes, boolean required, @Nullable String[] shortcuts) {

        Assert.hasText(methodName, "'methodName' must not be empty");
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.required = required;
        this.shortcuts = shortcuts;
    }

    /**
     * 新建并返回 {@code ReferencedMethodArgumentsResolver}。
     *
     * Create a new {@link ReferencedMethodArgumentsResolver} for the specified
     * method where injection is optional.
     *
     * @param methodName     the method name
     * @param parameterTypes the factory method parameter types
     * @return a new {@link org.springframework.beans.factory.aot.AutowiredFieldValueResolver} instance
     */
    public static ReferencedMethodArgumentsResolver forMethod(String methodName, Class<?>... parameterTypes) {

        return new ReferencedMethodArgumentsResolver(methodName, parameterTypes, false, null);
    }

    /**
     * 新建并返回 {@code ReferencedMethodArgumentsResolver}。
     *
     * Create a new {@link ReferencedMethodArgumentsResolver} for the specified
     * method where injection is required.
     *
     * @param methodName     the method name
     * @param parameterTypes the factory method parameter types
     * @return a new {@link AutowiredFieldValueResolver} instance
     */
    public static ReferencedMethodArgumentsResolver forRequiredMethod(String methodName, Class<?>... parameterTypes) {

        return new ReferencedMethodArgumentsResolver(methodName, parameterTypes, true, null);
    }

    /**
     * 新建并返回 {@code ReferencedMethodArgumentsResolver}。
     *
     * Return a new {@link ReferencedMethodArgumentsResolver} instance
     * that uses direct bean name injection shortcuts for specific parameters.
     *
     * @param beanNames the bean names to use as shortcuts (aligned with the
     *                  method parameters)
     * @return a new {@link ReferencedMethodArgumentsResolver} instance that uses
     * the shortcuts
     */
    public ReferencedMethodArgumentsResolver withShortcut(String... beanNames) {
        return new ReferencedMethodArgumentsResolver(this.methodName, this.parameterTypes, this.required, beanNames);
    }

    /**
     * 相关处理委托给 {@code action.accept}。
     *
     * Resolve the method arguments for the specified registered bean and
     * provide it to the given action.
     *
     * @param registeredBean the registered bean
     * @param action         the action to execute with the resolved method arguments
     */
    public void resolve(RegisteredBean registeredBean, ThrowingConsumer<AutowiredArguments> action) {

        Assert.notNull(registeredBean, "'registeredBean' must not be null");
        Assert.notNull(action, "'action' must not be null");
        AutowiredArguments resolved = resolve(registeredBean);
        if (resolved != null) {
            action.accept(resolved);
        }
    }

    /**
     * 其中解析实参数组的步骤交给 {@link #resolveArguments}。
     *
     * Resolve the method arguments for the specified registered bean.
     *
     * @param registeredBean the registered bean
     * @return the resolved method arguments
     */
    @Nullable
    public AutowiredArguments resolve(RegisteredBean registeredBean) {
        Assert.notNull(registeredBean, "'registeredBean' must not be null");
        return resolveArguments(registeredBean, getMethod(registeredBean));
    }

    /**
     * 其中读取方法的步骤交给 {@link #getMethod}。
     *
     * Resolve the method arguments for the specified registered bean and invoke
     * the method using reflection.
     *
     * @param registeredBean the registered bean
     * @param instance       the bean instance
     */
    public void resolveAndInvoke(RegisteredBean registeredBean, Object instance) {
        Assert.notNull(registeredBean, "'registeredBean' must not be null");
        Assert.notNull(instance, "'instance' must not be null");
        Method method = getMethod(registeredBean);
        AutowiredArguments resolved = resolveArguments(registeredBean, method);
        if (resolved != null) {
            ReflectionUtils.makeAccessible(method);
            ReflectionUtils.invokeMethod(method, instance, resolved.toArray());
        }
    }

    /**
     * 解析实参数组。相关处理委托给 {@code descriptor.setContainingClass}。
     *
     * @param registeredBean 已注册Bean对象
     * @param method 方法
     */
    @Nullable
    private AutowiredArguments resolveArguments(RegisteredBean registeredBean, Method method) {

        String beanName = registeredBean.getBeanName();
        Class<?> beanClass = registeredBean.getBeanClass();
        ConfigurableBeanFactory beanFactory = registeredBean.getBeanFactory();
        Assert.isInstanceOf(AutowireCapableBeanFactory.class, beanFactory);
        AutowireCapableBeanFactory autowireCapableBeanFactory = (AutowireCapableBeanFactory) beanFactory;
        int argumentCount = method.getParameterCount();
        Object[] arguments = new Object[argumentCount];
        Set<String> autowiredBeanNames = new LinkedHashSet<>(argumentCount);
        TypeConverter typeConverter = beanFactory.getTypeConverter();
        for (int i = 0; i < argumentCount; i++) {
            MethodParameter parameter = new MethodParameter(method, i);
            DependencyDescriptor descriptor = new DependencyDescriptor(parameter, this.required);
            descriptor.setContainingClass(beanClass);
            String shortcut = (this.shortcuts != null) ? this.shortcuts[i] : null;
            if (shortcut != null) {
                descriptor = new ShortcutDependencyDescriptor(descriptor, shortcut, parameter.getParameterType());
            }
            try {
                Object injectedArgument = beanFactory.getBean(shortcut);
                Object argument = autowireCapableBeanFactory.resolveDependency(
                        descriptor, beanName, autowiredBeanNames, typeConverter);
                arguments[i] = injectedArgument;
            } catch (BeansException ex) {
                throw new UnsatisfiedDependencyException(null, beanName, new InjectionPoint(parameter), ex);
            }
        }
        registerDependentBeans(beanFactory, beanName, autowiredBeanNames);
        return AutowiredArguments.of(arguments);
    }

    /**
     * 读取方法。相关处理委托给 {@code ReflectionUtils.findMethod}。
     *
     * @param registeredBean 已注册Bean对象
     * @return 方法
     */
    private Method getMethod(RegisteredBean registeredBean) {
        Method method = ReflectionUtils.findMethod(registeredBean.getBeanClass(), this.methodName, this.parameterTypes);
        Assert.notNull(
                method,
                () -> "Method '" + this.methodName + "' with parameter types ["
                        + toCommaSeparatedNames(this.parameterTypes) + "] declared on "
                        + registeredBean.getBeanClass().getName() + " could not be found.");
        return method;
    }

    /**
     * 相关处理委托给 {@code Collectors.joining}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    private String toCommaSeparatedNames(Class<?>... parameterTypes) {
        return Arrays.stream(parameterTypes).map(Class::getName).collect(Collectors.joining(", "));
    }
}
