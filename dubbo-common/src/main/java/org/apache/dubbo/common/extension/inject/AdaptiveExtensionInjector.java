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
package org.apache.dubbo.common.extension.inject;

import org.apache.dubbo.common.context.Lifecycle;
import org.apache.dubbo.common.extension.Adaptive;
import org.apache.dubbo.common.extension.ExtensionAccessor;
import org.apache.dubbo.common.extension.ExtensionInjector;
import org.apache.dubbo.common.extension.ExtensionLoader;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 在 Dubbo SPI 配置中以 {@code adaptive} 登记到 {@link org.apache.dubbo.common.extension.ExtensionInjector}。
 * 所在模块负责Dubbo SPI 扩展加载。
 */
@Adaptive
public class AdaptiveExtensionInjector implements ExtensionInjector, Lifecycle {

    /** 在 {@link #getInstance} 中通过 {@code stream} 访问的 {@code Collection}。 */
    private Collection<ExtensionInjector> injectors = Collections.emptyList();

    /** 由 {@link #setExtensionAccessor} 更新的状态。 */
    private ExtensionAccessor extensionAccessor;

    public AdaptiveExtensionInjector() {}

    /**
     * 将 {@code extensionAccessor} 保存到字段 {@code extensionAccessor}。
     *
     * @see org.apache.dubbo.common.extension.ExtensionInjector#setExtensionAccessor
     */
    @Override
    public void setExtensionAccessor(final ExtensionAccessor extensionAccessor) {
        this.extensionAccessor = extensionAccessor;
    }

    /**
     * 相关处理委托给 {@code extensionAccessor.getExtensionLoader}。
     *
     * @see org.apache.dubbo.common.context.Lifecycle#initialize
     */
    @Override
    public void initialize() throws IllegalStateException {
        ExtensionLoader<ExtensionInjector> loader = extensionAccessor.getExtensionLoader(ExtensionInjector.class);
        injectors = loader.getSupportedExtensions().stream()
                .map(loader::getExtension)
                .collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
    }

    /**
     * 读取实例。相关处理委托给 {@code injectors.stream}。
     *
     * @param type 类型
     * @param name 名称
     * @see org.apache.dubbo.common.extension.ExtensionInjector#getInstance
     */
    @Override
    public <T> T getInstance(final Class<T> type, final String name) {
        return injectors.stream()
                .map(injector -> injector.getInstance(type, name))
                .filter(Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.context.Lifecycle#start
     */
    @Override
    public void start() throws IllegalStateException {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.context.Lifecycle#destroy
     */
    @Override
    public void destroy() throws IllegalStateException {}
}
