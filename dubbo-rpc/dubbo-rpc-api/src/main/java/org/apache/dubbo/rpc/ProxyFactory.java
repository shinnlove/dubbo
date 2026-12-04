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
package org.apache.dubbo.rpc;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Adaptive;
import org.apache.dubbo.common.extension.SPI;

import static org.apache.dubbo.common.extension.ExtensionScope.FRAMEWORK;
import static org.apache.dubbo.rpc.Constants.PROXY_KEY;

/**
 * 桥接 Java 接口与 Dubbo 调用模型。消费端把 Invoker 包成业务接口，提供端把业务实现包成 Invoker。两侧转换方向相反。
 *
 * ProxyFactory. (API/SPI, Singleton, ThreadSafe)
 */
@SPI(value = "javassist", scope = FRAMEWORK)
public interface ProxyFactory {

    /**
     * 为消费端调用器生成 Java 代理，使业务代码可以按接口签名发起调用。
     *
     * create proxy.
     *
     * @param invoker
     * @return proxy
     * @param <T> 业务接口类型
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     */
    @Adaptive({PROXY_KEY})
    <T> T getProxy(Invoker<T> invoker) throws RpcException;

    /**
     * 为消费端调用器生成 Java 代理，使业务代码可以按接口签名发起调用。
     *
     * create proxy.
     *
     * @param invoker
     * @return proxy
     * @param <T> 业务接口类型
     * @param generic 泛化调用标记
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     */
    @Adaptive({PROXY_KEY})
    <T> T getProxy(Invoker<T> invoker, boolean generic) throws RpcException;

    /**
     * 把服务实现适配成提供端 Invoker。收到 Invocation 后，具体工厂决定怎样定位并执行实现类的方法。
     *
     * create invoker.
     *
     * @param <T>
     * @param proxy
     * @param type
     * @param url
     * @return invoker
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     */
    @Adaptive({PROXY_KEY})
    <T> Invoker<T> getInvoker(T proxy, Class<T> type, URL url) throws RpcException;
}
