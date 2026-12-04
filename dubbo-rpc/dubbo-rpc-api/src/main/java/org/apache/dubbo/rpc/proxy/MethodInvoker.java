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
package org.apache.dubbo.rpc.proxy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 业务接口代理的接口。实现者通过 {@code invoke} 参与处理。
 */
public interface MethodInvoker {

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * @param instance 实例
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    Object invoke(Object instance, String methodName, Class<?>[] parameterTypes, Object[] arguments) throws Throwable;

    /**
     * 业务接口代理中的 {@code SingleMethodInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.proxy.MethodInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     *
     * no overload method invoker
     */
    class SingleMethodInvoker implements MethodInvoker {

        /** 方法。 */
        private final Method method;

        /**
         * 构造时保存方法。
         *
         * @param method 方法
         */
        SingleMethodInvoker(Method method) {
            this.method = method;
        }

        /**
         * 结果取自 {@code method.invoke(instance, arguments)}。
         *
         * @param instance 实例
         * @param methodName 方法名
         * @param parameterTypes 方法的形参类型数组
         * @param arguments 实参数组
         * @see org.apache.dubbo.rpc.proxy.MethodInvoker#invoke
         */
        @Override
        public Object invoke(Object instance, String methodName, Class<?>[] parameterTypes, Object[] arguments)
                throws Throwable {
            return method.invoke(instance, arguments);
        }
    }

    /**
     * 业务接口代理中的 {@code OverloadMethodInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.proxy.MethodInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     *
     * overload method invoker
     */
    class OverloadMethodInvoker implements MethodInvoker {

        /** 方法集合。 */
        private final MethodMeta[] methods;

        /**
         * 使用方法集合 创建 {@code OverloadMethodInvoker}。
         *
         * @param methods 方法集合
         */
        OverloadMethodInvoker(List<Method> methods) {
            this.methods = methods.stream().map(MethodMeta::new).toArray(MethodMeta[]::new);
        }

        /**
         * 相关处理委托给 {@code meta.getParametersType}。
         *
         * @param instance 实例
         * @param methodName 方法名
         * @param parameterTypes 方法的形参类型数组
         * @param arguments 实参数组
         * @see org.apache.dubbo.rpc.proxy.MethodInvoker#invoke
         */
        @Override
        public Object invoke(Object instance, String methodName, Class<?>[] parameterTypes, Object[] arguments)
                throws Throwable {
            for (MethodMeta meta : methods) {
                if (Arrays.equals(meta.getParametersType(), parameterTypes)) {
                    return meta.getMethod().invoke(instance, arguments);
                }
            }
            throw new NoSuchMethodException(
                    instance.getClass().getName() + "." + methodName + Arrays.toString(parameterTypes));
        }

        /**
         * 保存业务接口代理所需的方法、参数集合类型。
         */
        private static class MethodMeta {

            /** 方法。保存 {@link #getMethod} 返回的值。 */
            private final Method method;

            /** 参数集合类型。保存 {@link #getParametersType} 返回的值。 */
            private final Class<?>[] parametersType;

            /**
             * 构造时保存方法。
             *
             * @param method 方法
             */
            private MethodMeta(Method method) {
                this.method = method;
                this.parametersType = method.getParameterTypes();
            }

            /**
             * 读取方法。
             *
             * @return 方法
             */
            public Method getMethod() {
                return method;
            }

            /**
             * 读取参数集合类型。
             *
             * @return 参数集合类型
             */
            public Class<?>[] getParametersType() {
                return parametersType;
            }
        }
    }

    /**
     * 业务接口代理中的 {@code CompositeMethodInvoker}。
     * 承接 {@link org.apache.dubbo.rpc.proxy.MethodInvoker} 的约定。
     * 主要处理入口为 {@code invoke}。
     */
    class CompositeMethodInvoker implements MethodInvoker {

        /** 候选调用器集合的索引，映射类型为 {@code Map<String, MethodInvoker>}。 */
        private final Map<String, MethodInvoker> invokers;

        /**
         * 构造时保存候选调用器集合。
         *
         * @param invokers 候选调用器集合
         */
        public CompositeMethodInvoker(Map<String, MethodInvoker> invokers) {
            this.invokers = invokers;
        }

        /**
         * 读取候选调用器集合。
         *
         * for test
         *
         * @return all MethodInvoker
         */
        Map<String, MethodInvoker> getInvokers() {
            return invokers;
        }

        /**
         * 调用器为空时抛出 {@code NoSuchMethodException}。通过 {@code invoker} 委托执行调用。
         *
         * @param instance 实例
         * @param methodName 方法名
         * @param parameterTypes 方法的形参类型数组
         * @param arguments 实参数组
         * @see org.apache.dubbo.rpc.proxy.MethodInvoker#invoke
         */
        @Override
        public Object invoke(Object instance, String methodName, Class<?>[] parameterTypes, Object[] arguments)
                throws Throwable {
            MethodInvoker invoker = invokers.get(methodName);
            if (invoker == null) {
                throw new NoSuchMethodException(
                        instance.getClass().getName() + "." + methodName + Arrays.toString(parameterTypes));
            }
            return invoker.invoke(instance, methodName, parameterTypes, arguments);
        }
    }

    /**
     * 新建实例。通过 {@code invokers} 记录键值映射。
     *
     * @param clazz Java类型
     */
    static MethodInvoker newInstance(Class<?> clazz) {
        Method[] methods = clazz.getMethods();
        Map<String, MethodInvoker> invokers = new HashMap<>();
        Map<String, List<Method>> map = new HashMap<>();
        for (Method method : methods) {
            map.computeIfAbsent(method.getName(), name -> new ArrayList<>()).add(method);
        }
        Set<Map.Entry<String, List<Method>>> entries = map.entrySet();
        for (Map.Entry<String, List<Method>> entry : entries) {
            String methodName = entry.getKey();
            List<Method> ms = entry.getValue();
            if (ms.size() == 1) {
                invokers.put(methodName, new SingleMethodInvoker(ms.get(0)));
                continue;
            }
            invokers.put(methodName, new OverloadMethodInvoker(ms));
        }
        return new CompositeMethodInvoker(invokers);
    }
}
