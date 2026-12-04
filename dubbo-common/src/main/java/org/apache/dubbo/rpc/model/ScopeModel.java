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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.beans.factory.ScopeBeanFactory;
import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.extension.ExtensionAccessor;
import org.apache.dubbo.common.extension.ExtensionDirector;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ConcurrentHashSet;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Lock;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CONFIG_UNABLE_DESTROY_MODEL;

/**
 * 服务运行时模型中的 {@code ScopeModel}。
 * 承接 {@link org.apache.dubbo.common.extension.ExtensionAccessor} 的约定。
 * 主要处理入口为 {@code initialize}。
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public abstract class ScopeModel implements ExtensionAccessor {
    /** 记录 ScopeModel 的运行日志。 */
    protected static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(ScopeModel.class);

    /**
     * 内部标识。由 {@link #setInternalId} 更新，{@link #getInternalId} 读取。
     *
     * The internal id is used to represent the hierarchy of the model tree, such as:
     * <ol>
     *     <li>1</li>
     *     FrameworkModel (index=1)
     *     <li>1.2</li>
     *     FrameworkModel (index=1) -> ApplicationModel (index=2)
     *     <li>1.2.0</li>
     *     FrameworkModel (index=1) -> ApplicationModel (index=2) -> ModuleModel (index=0, internal module)
     *     <li>1.2.1</li>
     *     FrameworkModel (index=1) -> ApplicationModel (index=2) -> ModuleModel (index=1, first user module)
     * </ol>
     */
    private String internalId;

    /**
     * 模型名称。由 {@link #setModelName} 更新，{@link #getModelName} 读取。
     *
     * Public Model Name, can be set from user
     */
    private String modelName;

    /** 由 {@link #setModelName} 更新，{@link #getDesc} 读取。 */
    private String desc;

    /** 由 {@link #addClassLoader} 添加元素的集合类加载器。 */
    private final Set<ClassLoader> classLoaders = new ConcurrentHashSet<>();

    /** 父级。保存 {@link #getParent} 返回的值。 */
    private final ScopeModel parent;

    /** 作用域。保存 {@link #getScope} 返回的值。 */
    private final ExtensionScope scope;

    /** 扩展管理器。保存 {@link #getExtensionDirector} 返回的值。 */
    private volatile ExtensionDirector extensionDirector;

    /** Spring容器。保存 {@link #getBeanFactory} 返回的值。 */
    private volatile ScopeBeanFactory beanFactory;

    /** 由 {@link #addDestroyListener} 添加元素的{@code List<ScopeModelDestroyListener>}。 */
    private final List<ScopeModelDestroyListener> destroyListeners = new CopyOnWriteArrayList<>();

    /** 类加载器监听器集合。 */
    private final List<ScopeClassLoaderListener> classLoaderListeners = new CopyOnWriteArrayList<>();

    /** 属性集合的索引，映射类型为 {@code Map<String, Object>}。 */
    private final Map<String, Object> attributes = new ConcurrentHashMap<>();

    /** 销毁标志。 */
    private final AtomicBoolean destroyed = new AtomicBoolean(false);

    /** 内部作用域。保存 {@link #isInternal} 返回的值。 */
    private final boolean internalScope;

    protected final Object instLock = new Object();

    /**
     * 构造时保存父级、作用域、内部作用域。
     *
     * @param parent 父级
     * @param scope 作用域
     */
    protected ScopeModel(ScopeModel parent, ExtensionScope scope, boolean isInternal) {
        this.parent = parent;
        this.scope = scope;
        this.internalScope = isInternal;
    }

    /**
     * 其中添加类加载器的步骤交给 {@link #addClassLoader}。
     *
     * NOTE:
     * <ol>
     *  <li>The initialize method only be called in subclass.</li>
     * <li>
     * In subclass, the extensionDirector and beanFactory are available in initialize but not available in constructor.
     * </li>
     * </ol>
     */
    protected void initialize() {
        synchronized (instLock) {
            this.extensionDirector =
                    new ExtensionDirector(parent != null ? parent.getExtensionDirector() : null, scope, this);
            this.extensionDirector.addExtensionPostProcessor(new ScopeModelAwareExtensionProcessor(this));
            this.beanFactory = new ScopeBeanFactory(parent != null ? parent.getBeanFactory() : null, extensionDirector);

            // Add Framework's ClassLoader by default
            ClassLoader dubboClassLoader = ScopeModel.class.getClassLoader();
            if (dubboClassLoader != null) {
                this.addClassLoader(dubboClassLoader);
            }
        }
    }

    /**
     * 实现 {@code acquireDestroyLock} 时返回 {@code Lock} 类型的结果。
     */
    protected abstract Lock acquireDestroyLock();

    /**
     * 内部调用 {@link #acquireDestroyLock}。
     */
    public void destroy() {
        Lock lock = acquireDestroyLock();
        try {
            lock.lock();
            if (destroyed.compareAndSet(false, true)) {
                try {
                    onDestroy();
                    HashSet<ClassLoader> copyOfClassLoaders = new HashSet<>(classLoaders);
                    for (ClassLoader classLoader : copyOfClassLoaders) {
                        removeClassLoader(classLoader);
                    }
                    if (beanFactory != null) {
                        beanFactory.destroy();
                    }
                    if (extensionDirector != null) {
                        extensionDirector.destroy();
                    }
                } catch (Throwable t) {
                    LOGGER.error(CONFIG_UNABLE_DESTROY_MODEL, "", "", "Error happened when destroying ScopeModel.", t);
                }
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code destroyed.get()}。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed.get();
    }

    /**
     * 相关处理委托给 {@code destroyListener.onDestroy}。
     */
    protected void notifyDestroy() {
        for (ScopeModelDestroyListener destroyListener : destroyListeners) {
            destroyListener.onDestroy(this);
        }
    }

    /**
     * 相关处理委托给 {@code destroyListener.isProtocol}。
     */
    protected void notifyProtocolDestroy() {
        for (ScopeModelDestroyListener destroyListener : destroyListeners) {
            if (destroyListener.isProtocol()) {
                destroyListener.onDestroy(this);
            }
        }
    }

    /**
     * 相关处理委托给 {@code classLoaderListener.onAddClassLoader}。
     *
     * @param classLoader 类加载器
     */
    protected void notifyClassLoaderAdd(ClassLoader classLoader) {
        for (ScopeClassLoaderListener classLoaderListener : classLoaderListeners) {
            classLoaderListener.onAddClassLoader(this, classLoader);
        }
    }

    /**
     * 相关处理委托给 {@code classLoaderListener.onRemoveClassLoader}。
     *
     * @param classLoader 类加载器
     */
    protected void notifyClassLoaderDestroy(ClassLoader classLoader) {
        for (ScopeClassLoaderListener classLoaderListener : classLoaderListeners) {
            classLoaderListener.onRemoveClassLoader(this, classLoader);
        }
    }

    protected abstract void onDestroy();

    /**
     * 将处理委托给下层对象。具体调用 {@code destroyListeners.add(listener)}。
     *
     * @param listener 监听器
     */
    public final void addDestroyListener(ScopeModelDestroyListener listener) {
        destroyListeners.add(listener);
    }

    /**
     * 添加类加载器监听器。具体调用 {@code classLoaderListeners.add(listener)}。
     *
     * @param listener 监听器
     */
    public final void addClassLoaderListener(ScopeClassLoaderListener listener) {
        classLoaderListeners.add(listener);
    }

    /**
     * 读取属性集合。
     *
     * @return 属性集合
     */
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    /**
     * 读取属性。
     *
     * @param key 键
     * @param type 类型
     * @return 属性
     */
    public <T> T getAttribute(String key, Class<T> type) {
        return (T) attributes.get(key);
    }

    /**
     * 读取属性。结果取自 {@code attributes.get(key)}。
     *
     * @param key 键
     * @return 属性
     */
    public Object getAttribute(String key) {
        return attributes.get(key);
    }

    /**
     * 设置属性。具体调用 {@code attributes.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }

    /**
     * 读取扩展管理器。
     *
     * @see org.apache.dubbo.common.extension.ExtensionAccessor#getExtensionDirector
     */
    @Override
    public ExtensionDirector getExtensionDirector() {
        return extensionDirector;
    }

    /**
     * 读取Spring容器。
     *
     * @return Spring容器
     */
    public final ScopeBeanFactory getBeanFactory() {
        return beanFactory;
    }

    /**
     * 结果取自 {@code beanFactory.getOrRegisterBean(type)}。
     *
     * @param type 类型
     */
    public final <T> T getOrRegisterBean(Class<T> type) {
        return beanFactory.getOrRegisterBean(type);
    }

    /**
     * 读取Bean对象。结果取自 {@code beanFactory.getBean(type)}。
     *
     * @param type 类型
     * @return Bean对象
     */
    public final <T> T getBean(Class<T> type) {
        return beanFactory.getBean(type);
    }

    /**
     * 读取父级。
     *
     * @return 父级
     */
    public ScopeModel getParent() {
        return parent;
    }

    /**
     * 读取作用域。
     *
     * @return 作用域
     */
    public ExtensionScope getScope() {
        return scope;
    }

    /**
     * 添加类加载器。内部调用 {@link #notifyClassLoaderAdd}。
     *
     * @param classLoader 类加载器
     */
    public void addClassLoader(ClassLoader classLoader) {
        synchronized (instLock) {
            this.classLoaders.add(classLoader);
            if (parent != null) {
                parent.addClassLoader(classLoader);
            }
            extensionDirector.removeAllCachedLoader();
            notifyClassLoaderAdd(classLoader);
        }
    }

    /**
     * 移除类加载器。内部调用 {@link #checkIfClassLoaderCanRemoved}。
     *
     * @param classLoader 类加载器
     */
    public void removeClassLoader(ClassLoader classLoader) {
        synchronized (instLock) {
            if (checkIfClassLoaderCanRemoved(classLoader)) {
                this.classLoaders.remove(classLoader);
                if (parent != null) {
                    parent.removeClassLoader(classLoader);
                }
                extensionDirector.removeAllCachedLoader();
                notifyClassLoaderDestroy(classLoader);
            }
        }
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code classLoader != null && !classLoader.equals(ScopeModel.class.getClassLoader())}。
     *
     * @param classLoader 类加载器
     * @return 条件是否成立
     */
    protected boolean checkIfClassLoaderCanRemoved(ClassLoader classLoader) {
        return classLoader != null && !classLoader.equals(ScopeModel.class.getClassLoader());
    }

    /**
     * 结果取自 {@code Collections.unmodifiableSet(classLoaders)}。
     */
    public Set<ClassLoader> getClassLoaders() {
        return Collections.unmodifiableSet(classLoaders);
    }

    /**
     * 实现 {@code modelEnvironment} 时返回 {@code Environment} 类型的结果。
     *
     * Get current model's environment.
     * </br>
     * Note: This method should not start with `get` or it would be invoked due to Spring boot refresh.
     * @see <a href="https://github.com/apache/dubbo/issues/12542">Configuration refresh issue</a>
     */
    public abstract Environment modelEnvironment();

    /**
     * 读取模型配置环境。内部调用 {@link #modelEnvironment}。
     *
     * Get current model's environment.
     *
     * @see <a href="https://github.com/apache/dubbo/issues/12542">Configuration refresh issue</a>
     * @deprecated use modelEnvironment() instead
     * @return 模型配置环境
     */
    @Deprecated
    @SuppressWarnings("DeprecatedIsStillUsed")
    public final Environment getModelEnvironment() {
        try {
            return modelEnvironment();
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 读取内部标识。
     *
     * @return 内部标识
     */
    public String getInternalId() {
        return this.internalId;
    }

    /**
     * 设置内部标识。
     *
     * @param internalId 内部标识
     */
    void setInternalId(String internalId) {
        this.internalId = internalId;
    }

    /**
     * 构造内部标识。
     * {@code StringUtils.hasText(parentInternalId)} 成立时返回 {@code parentInternalId + "." + childIndex}。
     *
     * @param parentInternalId 父级内部标识
     * @param childIndex 子级下标
     */
    protected String buildInternalId(String parentInternalId, long childIndex) {
        // FrameworkModel    1
        // ApplicationModel  1.1
        // ModuleModel       1.1.1
        if (StringUtils.hasText(parentInternalId)) {
            return parentInternalId + "." + childIndex;
        } else {
            return "" + childIndex;
        }
    }

    /**
     * 读取模型名称。
     *
     * @return 模型名称
     */
    public String getModelName() {
        return modelName;
    }

    /**
     * 设置模型名称。内部调用 {@link #buildDesc}。
     *
     * @param modelName 模型名称
     */
    public void setModelName(String modelName) {
        this.modelName = modelName;
        this.desc = buildDesc();
    }

    /**
     * 读取内部作用域。
     *
     * @return 条件是否成立
     */
    public boolean isInternal() {
        return internalScope;
    }

    /**
     * 内部调用 {@link #buildDesc}。
     *
     * @return to describe string of this scope model
     */
    public String getDesc() {
        if (this.desc == null) {
            this.desc = buildDesc();
        }
        return this.desc;
    }

    /**
     * 其中读取内部标识的步骤交给 {@link #getInternalId}。
     */
    private String buildDesc() {
        // Dubbo Framework[1]
        // Dubbo Application[1.1](appName)
        // Dubbo Module[1.1.1](appName/moduleName)
        String type = this.getClass().getSimpleName().replace("Model", "");
        String desc = "Dubbo " + type + "[" + this.getInternalId() + "]";

        // append model name path
        String modelNamePath = this.getModelNamePath();
        if (StringUtils.hasText(modelNamePath)) {
            desc += "(" + modelNamePath + ")";
        }
        return desc;
    }

    /**
     * 读取模型名称路径。
     * {@code this instanceof ApplicationModel} 成立时返回 {@code safeGetAppName((ApplicationModel) this)}。
     *
     * @return 模型名称路径
     */
    private String getModelNamePath() {
        if (this instanceof ApplicationModel) {
            return safeGetAppName((ApplicationModel) this);
        } else if (this instanceof ModuleModel) {
            String modelName = this.getModelName();
            if (StringUtils.hasText(modelName)) {
                // appName/moduleName
                return safeGetAppName(((ModuleModel) this).getApplicationModel()) + "/" + modelName;
            }
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code applicationModel.getModelName}。
     *
     * @param applicationModel 应用作用域模型
     */
    private static String safeGetAppName(ApplicationModel applicationModel) {
        String modelName = applicationModel.getModelName();
        if (StringUtils.isBlank(modelName)) {
            modelName = "unknown"; // unknown application
        }
        return modelName;
    }

    /**
     * 转换为字符串。结果取自 {@code getDesc()}。
     */
    @Override
    public String toString() {
        return getDesc();
    }
}
