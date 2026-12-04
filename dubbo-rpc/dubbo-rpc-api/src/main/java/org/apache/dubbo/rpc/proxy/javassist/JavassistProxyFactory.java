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
package org.apache.dubbo.rpc.proxy.javassist;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.bytecode.Proxy;
import org.apache.dubbo.common.bytecode.Wrapper;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.proxy.AbstractProxyFactory;
import org.apache.dubbo.rpc.proxy.AbstractProxyInvoker;
import org.apache.dubbo.rpc.proxy.InvokerInvocationHandler;
import org.apache.dubbo.rpc.proxy.jdk.JdkProxyFactory;

import java.util.Arrays;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_FAILED;

/**
 * 通过生成的代理类或 Wrapper 连接 Java 接口与 Invoker。
 * 消费端代理进入 {@link org.apache.dubbo.rpc.proxy.InvokerInvocationHandler}。
 * 提供端的 Wrapper 按签名分派到实现方法。
 *
 * JavassistRpcProxyFactory
 */
public class JavassistProxyFactory extends AbstractProxyFactory {
    /** 记录 JavassistProxyFactory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(JavassistProxyFactory.class);

    /** 在 {@link #getProxy} 中通过 {@code getProxy} 访问的 {@code JdkProxyFactory}。 */
    private final JdkProxyFactory jdkProxyFactory = new JdkProxyFactory();

    /**
     * 以接口数组生成代理并安装 InvokerInvocationHandler。
     * 若创建失败，尝试改用 {@link org.apache.dubbo.rpc.proxy.jdk.JdkProxyFactory} 生成代理。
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
        try {
            return (T) Proxy.getProxy(interfaces).newInstance(new InvokerInvocationHandler(invoker));
        } catch (Throwable fromJavassist) {
            // try fall back to JDK proxy factory
            try {
                T proxy = jdkProxyFactory.getProxy(invoker, interfaces);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy success. "
                                + "Interfaces: " + Arrays.toString(interfaces),
                        fromJavassist);
                return proxy;
            } catch (Throwable fromJdk) {
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + Arrays.toString(interfaces) + " Javassist Error.",
                        fromJavassist);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate proxy by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + Arrays.toString(interfaces) + " JDK Error.",
                        fromJdk);
                throw fromJavassist;
            }
        }
    }

    /**
     * 选取实现类或接口生成 Wrapper，匿名 AbstractProxyInvoker 的 doInvoke 调用 wrapper.invokeMethod。
     * 构造这条适配路径失败时再尝试 JDK 工厂。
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
        try {
            // TODO Wrapper cannot handle this scenario correctly: the classname contains '$'
            final Wrapper wrapper =
                    Wrapper.getWrapper(proxy.getClass().getName().indexOf('$') < 0 ? proxy.getClass() : type);
            return new AbstractProxyInvoker<T>(proxy, type, url) {
                /**
                 * 提供端的 Javassist 分派点。复用导出时取得的 Wrapper，在生成的分派代码中按签名调用业务实现。
                 *
                 * @param proxy 服务实现对象
                 * @param methodName Java 方法名
                 * @param parameterTypes 用于匹配重载的形参类型
                 * @param arguments 实参数组
                 * @return 业务方法的调用结果
                 * @throws Throwable 目标方法分派或执行失败
                 * @see org.apache.dubbo.rpc.proxy.AbstractProxyInvoker#doInvoke
                 */
                @Override
                protected Object doInvoke(T proxy, String methodName, Class<?>[] parameterTypes, Object[] arguments)
                        throws Throwable {
                    // 由已生成的 Wrapper 跳转到具体方法，重载匹配逻辑可在 Wrapper.makeWrapper 中查看。
                    return wrapper.invokeMethod(proxy, methodName, parameterTypes, arguments);
                }
            };
        } catch (Throwable fromJavassist) {
            // try fall back to JDK proxy factory
            try {
                Invoker<T> invoker = jdkProxyFactory.getInvoker(proxy, type, url);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by Javassist failed. Fallback to use JDK proxy success. "
                                + "Interfaces: " + type,
                        fromJavassist);
                // log out error
                return invoker;
            } catch (Throwable fromJdk) {
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + type + " Javassist Error.",
                        fromJavassist);
                logger.error(
                        PROXY_FAILED,
                        "",
                        "",
                        "Failed to generate invoker by Javassist failed. Fallback to use JDK proxy is also failed. "
                                + "Interfaces: " + type + " JDK Error.",
                        fromJdk);
                throw fromJavassist;
            }
        }
    }
}
