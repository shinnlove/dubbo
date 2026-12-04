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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.proxy.jdk.JdkProxyFactory;

import java.util.Arrays;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_FAILED;

/**
 * 业务接口代理中的工厂。承接 {@link org.apache.dubbo.rpc.proxy.AbstractProxyFactory} 的约定。
 */
public abstract class AbstractFallbackJdkProxyFactory extends AbstractProxyFactory {

    /** 记录 AbstractFallbackJdkProxyFactory 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(this.getClass());

    /** 在 {@link #getInvoker} 中通过 {@code getInvoker} 访问的 {@code JdkProxyFactory}。 */
    private final JdkProxyFactory jdkProxyFactory = new JdkProxyFactory();

    /**
     * 读取调用器。其中读取调用器的步骤交给 {@link #doGetInvoker}。
     *
     * @param proxy 提供者业务实现对象
     * @param type 对外发布的业务接口类型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.ProxyFactory#getInvoker
     */
    @Override
    public <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException {
        try {
            return doGetInvoker(proxy, type, url);
        } catch (Throwable throwable) {
            // try fall back to JDK proxy factory
            String factoryName = getClass().getSimpleName();
            try {
                Invoker<T> invoker = jdkProxyFactory.getInvoker(proxy, type, url);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by " + factoryName + " failed. Fallback to use JDK proxy success. "
                                + "Interfaces: " + type,
                        throwable);
                // log out error
                return invoker;
            } catch (Throwable fromJdk) {
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by " + factoryName
                                + " failed. Fallback to use JDK proxy is also failed. " + "Interfaces: " + type
                                + " Javassist Error.",
                        throwable);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by " + factoryName
                                + " failed. Fallback to use JDK proxy is also failed. " + "Interfaces: " + type
                                + " JDK Error.",
                        fromJdk);
                throw throwable;
            }
        }
    }

    /**
     * 读取代理对象。其中读取代理对象的步骤交给 {@link #doGetProxy}。
     *
     * @param invoker 调用器
     * @param interfaces 消费端代理需要实现的接口集合
     * @see org.apache.dubbo.rpc.proxy.AbstractProxyFactory#getProxy(org.apache.dubbo.rpc.Invoker,Class[])
     */
    @Override
    public <T> T getProxy(Invoker<T> invoker, Class<?>[] interfaces) {
        try {
            return doGetProxy(invoker, interfaces);
        } catch (Throwable throwable) {
            // try fall back to JDK proxy factory
            String factoryName = getClass().getSimpleName();
            try {
                T proxy = jdkProxyFactory.getProxy(invoker, interfaces);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by " + factoryName + " failed. Fallback to use JDK proxy success. "
                                + "Interfaces: " + Arrays.toString(interfaces),
                        throwable);
                return proxy;
            } catch (Throwable fromJdk) {
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by " + factoryName
                                + " failed. Fallback to use JDK proxy is also failed. " + "Interfaces: "
                                + Arrays.toString(interfaces) + " Javassist Error.",
                        throwable);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by " + factoryName
                                + " failed. Fallback to use JDK proxy is also failed. " + "Interfaces: "
                                + Arrays.toString(interfaces) + " JDK Error.",
                        fromJdk);
                throw throwable;
            }
        }
    }

    /**
     * 读取调用器。
     *
     * @param proxy 提供者业务实现对象
     * @param type 对外发布的业务接口类型
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    protected abstract <T> Invoker<T> doGetInvoker(T proxy, Class<T> type, URL url);

    /**
     * 读取代理对象。
     *
     * @param invoker 调用器
     * @param types 类型集合
     */
    protected abstract <T> T doGetProxy(Invoker<T> invoker, Class<?>[] types);
}
