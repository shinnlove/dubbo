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
package org.apache.dubbo.common.extension;

import org.apache.dubbo.rpc.model.ScopeModel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Dubbo SPI 扩展加载中的 {@code ExtensionDirector}。
 * 承接 {@link org.apache.dubbo.common.extension.ExtensionAccessor} 的约定。
 * 主要处理入口为 {@code createExtensionLoader}。
 *
 * ExtensionDirector is a scoped extension loader manager.
 *
 * <p></p>
 * <p>ExtensionDirector supports multiple levels, and the child can inherit the parent's extension instances. </p>
 * <p>The way to find and create an extension instance is similar to Java classloader.</p>
 */
public class ExtensionDirector implements ExtensionAccessor {

    /** {@code extensionLoadersMap}的索引，映射类型为 {@code ConcurrentMap<Class<?>, ExtensionLoader<?>>}。 */
    private final ConcurrentMap<Class<?>, ExtensionLoader<?>> extensionLoadersMap = new ConcurrentHashMap<>(64);

    /** 扩展作用域映射表的索引，映射类型为 {@code ConcurrentMap<Class<?>, ExtensionScope>}。 */
    private final ConcurrentMap<Class<?>, ExtensionScope> extensionScopeMap = new ConcurrentHashMap<>(64);

    /** 父级。保存 {@link #getParent} 返回的值。 */
    private final ExtensionDirector parent;

    /** 作用域。 */
    private final ExtensionScope scope;

    /** 保存 {@link #getExtensionPostProcessors} 返回的值。 */
    private final List<ExtensionPostProcessor> extensionPostProcessors = new ArrayList<>();

    /** 当前作用域模型。 */
    private final ScopeModel scopeModel;

    /** 销毁标志。 */
    private final AtomicBoolean destroyed = new AtomicBoolean();

    /**
     * 构造时保存父级、作用域、当前作用域模型。
     *
     * @param parent 父级
     * @param scope 作用域
     * @param scopeModel 当前作用域模型
     */
    public ExtensionDirector(ExtensionDirector parent, ExtensionScope scope, ScopeModel scopeModel) {
        this.parent = parent;
        this.scope = scope;
        this.scopeModel = scopeModel;
    }

    /**
     * 通过 {@code this.extensionPostProcessors} 追加条目。
     *
     * @param processor 处理器
     */
    public void addExtensionPostProcessor(ExtensionPostProcessor processor) {
        if (!this.extensionPostProcessors.contains(processor)) {
            this.extensionPostProcessors.add(processor);
        }
    }

    /**
     * 返回字段 {@code extensionPostProcessors}。
     */
    public List<ExtensionPostProcessor> getExtensionPostProcessors() {
        return extensionPostProcessors;
    }

    /**
     * 返回当前对象，供调用方继续链式操作。
     *
     * @see org.apache.dubbo.common.extension.ExtensionAccessor#getExtensionDirector
     */
    @Override
    public ExtensionDirector getExtensionDirector() {
        return this;
    }

    /**
     * 读取扩展加载器。类型为空时抛出 {@code IllegalArgumentException}。
     *
     * @param type 类型
     * @see org.apache.dubbo.common.extension.ExtensionAccessor#getExtensionLoader
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> ExtensionLoader<T> getExtensionLoader(Class<T> type) {
        checkDestroyed();
        if (type == null) {
            throw new IllegalArgumentException("Extension type == null");
        }
        if (!type.isInterface()) {
            throw new IllegalArgumentException("Extension type (" + type + ") is not an interface!");
        }
        if (!withExtensionAnnotation(type)) {
            throw new IllegalArgumentException("Extension type (" + type
                    + ") is not an extension, because it is NOT annotated with @" + SPI.class.getSimpleName() + "!");
        }

        // 1. find in local cache
        ExtensionLoader<T> loader = (ExtensionLoader<T>) extensionLoadersMap.get(type);

        ExtensionScope scope = extensionScopeMap.get(type);
        if (scope == null) {
            SPI annotation = type.getAnnotation(SPI.class);
            scope = annotation.scope();
            extensionScopeMap.put(type, scope);
        }

        if (loader == null && scope == ExtensionScope.SELF) {
            // create an instance in self scope
            loader = createExtensionLoader0(type);
        }

        // 2. find in parent
        if (loader == null) {
            if (this.parent != null) {
                loader = this.parent.getExtensionLoader(type);
            }
        }

        // 3. create it
        if (loader == null) {
            loader = createExtensionLoader(type);
        }

        return loader;
    }

    /**
     * 创建扩展加载器。内部调用 {@link #isScopeMatched}。
     *
     * @param type 类型
     */
    private <T> ExtensionLoader<T> createExtensionLoader(Class<T> type) {
        ExtensionLoader<T> loader = null;
        if (isScopeMatched(type)) {
            // if scope is matched, just create it
            loader = createExtensionLoader0(type);
        }
        return loader;
    }

    /**
     * 其中检查销毁标志的步骤交给 {@link #checkDestroyed}。
     *
     * @param type 类型
     */
    @SuppressWarnings("unchecked")
    private <T> ExtensionLoader<T> createExtensionLoader0(Class<T> type) {
        checkDestroyed();
        ExtensionLoader<T> loader;
        extensionLoadersMap.putIfAbsent(type, new ExtensionLoader<T>(type, this, scopeModel));
        loader = (ExtensionLoader<T>) extensionLoadersMap.get(type);
        return loader;
    }

    /**
     * 相关处理委托给 {@code type.getAnnotation}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    private boolean isScopeMatched(Class<?> type) {
        final SPI defaultAnnotation = type.getAnnotation(SPI.class);
        return defaultAnnotation.scope().equals(scope);
    }

    /**
     * 检查当前状态。判定条件为 {@code type.isAnnotationPresent(SPI.class)}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    private static boolean withExtensionAnnotation(Class<?> type) {
        return type.isAnnotationPresent(SPI.class);
    }

    /**
     * 读取父级。
     *
     * @return 父级
     */
    public ExtensionDirector getParent() {
        return parent;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    public void removeAllCachedLoader() {}

    /**
     * 执行期间释放 {@code extensionLoader}。
     */
    public void destroy() {
        if (destroyed.compareAndSet(false, true)) {
            for (ExtensionLoader<?> extensionLoader : extensionLoadersMap.values()) {
                extensionLoader.destroy();
            }
            extensionLoadersMap.clear();
            extensionScopeMap.clear();
            extensionPostProcessors.clear();
        }
    }

    /**
     * 检查销毁标志。{@code destroyed.get()} 成立时抛出 {@code IllegalStateException}。
     */
    private void checkDestroyed() {
        if (destroyed.get()) {
            throw new IllegalStateException("ExtensionDirector is destroyed");
        }
    }
}
