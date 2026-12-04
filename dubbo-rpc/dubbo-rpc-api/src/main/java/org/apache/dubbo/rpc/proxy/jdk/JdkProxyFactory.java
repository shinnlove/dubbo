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
package org.apache.dubbo.rpc.proxy.jdk;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.proxy.AbstractProxyFactory;
import org.apache.dubbo.rpc.proxy.AbstractProxyInvoker;
import org.apache.dubbo.rpc.proxy.InvokerInvocationHandler;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 使用 JDK 动态代理和反射。
 * 消费端代理把接口方法交给 InvocationHandler，提供端根据方法名和完整形参类型取 Method，再在业务对象上调用。
 *
 * JdkRpcProxyFactory
 */
public class JdkProxyFactory extends AbstractProxyFactory {

    /**
     * 以业务接口的类加载器创建 JDK 代理，业务方法交给 {@link org.apache.dubbo.rpc.proxy.InvokerInvocationHandler#invoke}。
     *
     * @param <T> 业务接口类型
     * @param invoker 调用器
     * @param interfaces 消费端代理需要实现的接口集合
     * @return 供消费者按业务接口调用的代理对象
     * @see org.apache.dubbo.rpc.proxy.AbstractProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker,Class[])
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getProxy(Invoker<T> invoker, Class<?>[] interfaces) {
        return (T) Proxy.newProxyInstance(
                invoker.getInterface().getClassLoader(), interfaces, new InvokerInvocationHandler(invoker));
    }

    /**
     * 返回匿名 {@link org.apache.dubbo.rpc.proxy.AbstractProxyInvoker}。
     * 其 doInvoke 用实现类的 getMethod 按形参类型定位重载，再用 Method.invoke 执行业务对象。
     *
     * @param <T> 业务接口类型
     * @param proxy 提供者业务实现对象
     * @param type 对外发布的业务接口类型
     * @param url 本次操作使用的 URL
     * @return 用于执行目标调用的 Invoker
     * @see org.apache.dubbo.rpc.ProxyFactory#getInvoker
     */
    @Override
    public <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) {
        return new AbstractProxyInvoker<T>(proxy, type, url) {
            /**
             * 提供端的 JDK 反射分派点。以方法名和声明的形参类型定位重载，在实际业务对象上执行。
             *
             * @param proxy 服务实现对象
             * @param methodName Java 方法名
             * @param parameterTypes 接口声明的形参类型
             * @param arguments 实参数组
             * @return 业务方法返回的值
             * @throws Throwable 方法查找或反射调用失败
             * @see org.apache.dubbo.rpc.proxy.AbstractProxyInvoker#doInvoke
             */
            @Override
            protected Object doInvoke(T proxy, String methodName, Class<?>[] parameterTypes, Object[] arguments)
                    throws Throwable {
                // 用完整形参类型查公开方法。即便实参为 null，也保留了重载选择所需的信息。
                Method method = proxy.getClass().getMethod(methodName, parameterTypes);
                return method.invoke(proxy, arguments);
            }
        };
    }
}
