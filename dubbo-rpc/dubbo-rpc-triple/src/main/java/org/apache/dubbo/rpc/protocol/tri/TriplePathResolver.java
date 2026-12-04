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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.PathResolver;

import java.util.Map;

/**
 * 在 Dubbo SPI 配置中以 {@code tri} 登记到 {@link org.apache.dubbo.rpc.PathResolver}。
 * 所在模块负责Triple 协议调用。
 */
public class TriplePathResolver implements PathResolver {

    /** 记录 TriplePathResolver 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(TriplePathResolver.class);

    /** 映射的索引，映射类型为 {@code Map<String, Invoker<?>>}。 */
    private final Map<String, Invoker<?>> mapping = CollectionUtils.newConcurrentHashMap();

    /** {@code nativeStubs}的索引，映射类型为 {@code Map<String, Boolean>}。 */
    private final Map<String, Boolean> nativeStubs = CollectionUtils.newConcurrentHashMap();

    /**
     * 内部调用 {@link #register0}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.PathResolver#register
     */
    @Override
    public void register(Invoker<?> invoker) {
        URL url = invoker.getUrl();
        String serviceKey = url.getServiceKey();
        String serviceInterface = url.getServiceModel().getServiceModel().getInterfaceName();

        register0(serviceKey, serviceInterface, invoker, url);

        // Path pattern: '{interfaceName}' or '{contextPath}/{interfaceName}'
        String path = url.getPath();
        int index = path.lastIndexOf('/');
        String fallbackPath = index == -1 ? path : path.substring(0, index + 1) + serviceInterface;
        String wireKey = URL.buildKey(path, url.getGroup(), url.getVersion());
        if (!wireKey.equals(serviceKey)) {
            // IDL proto names and custom POJO paths may differ from the Java service interface.
            register0(wireKey, fallbackPath, invoker, url);
        } else if (!fallbackPath.equals(serviceInterface)) {
            registerFallback(fallbackPath, invoker, url);
        }
    }

    /**
     * 其中注册回退的步骤交给 {@link #registerFallback}。
     *
     * @param path 路径
     * @param fallbackPath 回退路径
     * @param invoker 调用器
     * @param url 本次操作使用的 URL
     */
    private void register0(String path, String fallbackPath, Invoker<?> invoker, URL url) {
        // register default mapping
        Invoker<?> previous = mapping.put(path, invoker);
        if (previous != null) {
            if (path.equals(fallbackPath)) {
                LOGGER.info(
                        "Already exists an invoker[{}] on path[{}], dubbo will override with invoker[{}]",
                        previous.getUrl(),
                        path,
                        url);
            } else {
                throw new IllegalStateException(String.format(
                        "Already exists an invoker[%s] on path[%s], failed to add invoker[%s], please use a unique path.",
                        previous.getUrl(), path, url));
            }
        } else {
            LOGGER.debug(
                    "Register triple grpc mapping: '{}' -> invoker[{}], service=[{}]",
                    path,
                    url,
                    ClassUtils.toShortString(url.getServiceModel().getProxyObject()));
        }

        // register fallback mapping
        if (TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT && !path.equals(fallbackPath)) {
            registerFallback(fallbackPath, invoker, url);
        }
    }

    /**
     * 注册回退。通过 {@code mapping} 保留先前已登记的值。
     *
     * @param fallbackPath 回退路径
     * @param invoker 调用器
     * @param url 本次操作使用的 URL
     */
    private void registerFallback(String fallbackPath, Invoker<?> invoker, URL url) {
        if (TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT) {
            Invoker<?> previous = mapping.putIfAbsent(fallbackPath, invoker);
            if (previous != null && previous != invoker) {
                LOGGER.info(
                        "Already exists an invoker[{}] on path[{}], dubbo will skip override with invoker[{}]",
                        previous.getUrl(),
                        fallbackPath,
                        url);
            } else {
                LOGGER.info(
                        "Register fallback triple grpc mapping: '{}' -> invoker[{}], service=[{}]",
                        fallbackPath,
                        url,
                        ClassUtils.toShortString(url.getServiceModel().getProxyObject()));
            }
        }
    }

    /**
     * 通过 {@code mapping} 移除相应条目。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.PathResolver#unregister
     */
    @Override
    public void unregister(Invoker<?> invoker) {
        URL url = invoker.getUrl();
        mapping.remove(url.getServiceKey(), invoker);
        mapping.remove(URL.buildKey(url.getPath(), url.getGroup(), url.getVersion()), invoker);
        String serviceInterface = url.getServiceModel().getServiceModel().getInterfaceName();
        mapping.remove(serviceInterface, invoker);
        String path = url.getPath();
        int index = path.lastIndexOf('/');
        String fallbackPath = index == -1 ? path : path.substring(0, index + 1) + serviceInterface;
        mapping.remove(fallbackPath, invoker);
    }

    /**
     * 结果取自 {@code mapping.put(path, invoker)}。
     *
     * @param path 路径
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.PathResolver#add
     */
    @Override
    public Invoker<?> add(String path, Invoker<?> invoker) {
        return mapping.put(path, invoker);
    }

    /**
     * 结果取自 {@code mapping.putIfAbsent(path, invoker)}。
     *
     * @param path 路径
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.PathResolver#addIfAbsent
     */
    @Override
    public Invoker<?> addIfAbsent(String path, Invoker<?> invoker) {
        return mapping.putIfAbsent(path, invoker);
    }

    /**
     * 相关处理委托给 {@code URL.buildKey}。
     *
     * @param path 路径
     * @param group 分组
     * @param version 版本
     * @see org.apache.dubbo.rpc.PathResolver#resolve
     */
    @Override
    public Invoker<?> resolve(String path, String group, String version) {
        Invoker<?> invoker = mapping.get(URL.buildKey(path, group, version));
        if (invoker == null && TripleProtocol.RESOLVE_FALLBACK_TO_DEFAULT) {
            invoker = mapping.get(URL.buildKey(path, group, TripleConstants.DEFAULT_VERSION));
            if (invoker == null) {
                invoker = mapping.get(path);
            }
        }
        return invoker;
    }

    /**
     * 检查当前状态。判定条件为 {@code nativeStubs.containsKey(path)}。
     *
     * @param path 路径
     * @return 条件是否成立
     */
    public boolean hasNativeStub(String path) {
        return nativeStubs.containsKey(path);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code nativeStubs.put(path, Boolean.TRUE)}。
     *
     * @param path 路径
     * @see org.apache.dubbo.rpc.PathResolver#addNativeStub
     */
    @Override
    public void addNativeStub(String path) {
        nativeStubs.put(path, Boolean.TRUE);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mapping.remove(path)}。
     *
     * @param path 路径
     * @see org.apache.dubbo.rpc.PathResolver#remove
     */
    @Override
    public void remove(String path) {
        mapping.remove(path);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code mapping.clear()}。
     *
     * @see org.apache.dubbo.rpc.PathResolver#destroy
     */
    @Override
    public void destroy() {
        mapping.clear();
    }
}
