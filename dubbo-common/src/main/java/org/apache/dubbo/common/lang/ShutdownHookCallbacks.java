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
package org.apache.dubbo.common.lang;

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

import static java.util.Collections.sort;
import static org.apache.dubbo.common.function.ThrowableAction.execute;

/**
 * Dubbo 公共组件中的 {@code ShutdownHookCallbacks}。
 * 承接 {@link org.apache.dubbo.common.resource.Disposable} 的约定。
 * 主要处理入口为 {@code loadCallbacks}。
 *
 * The composed {@link ShutdownHookCallback} class to manipulate one and more {@link ShutdownHookCallback} instances
 *
 * @since 2.7.5
 */
public class ShutdownHookCallbacks implements Disposable {

    /** 保存 {@link #getCallbacks} 返回的值。 */
    private final List<ShutdownHookCallback> callbacks = new LinkedList<>();

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public ShutdownHookCallbacks(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
        loadCallbacks();
    }

    /**
     * 添加回调。通过 {@code this.callbacks} 追加条目。
     *
     * @param callback 回调
     */
    public ShutdownHookCallbacks addCallback(ShutdownHookCallback callback) {
        synchronized (this) {
            if (!callbacks.contains(callback)) {
                this.callbacks.add(callback);
            }
        }
        return this;
    }

    /**
     * 返回路径中使用 {@code this.callbacks} 作为结果。
     */
    public Collection<ShutdownHookCallback> getCallbacks() {
        synchronized (this) {
            sort(this.callbacks);
            return this.callbacks;
        }
    }

    /**
     * 执行期间清空 {@code callbacks}。
     */
    public void destroy() {
        synchronized (this) {
            callbacks.clear();
        }
    }

    /**
     * 相关处理委托给 {@code applicationModel.getExtensionLoader}。
     */
    private void loadCallbacks() {
        ExtensionLoader<ShutdownHookCallback> loader = applicationModel.getExtensionLoader(ShutdownHookCallback.class);
        loader.getSupportedExtensionInstances().forEach(this::addCallback);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code getCallbacks().forEach(callback -> execute(callback::callback))}。
     */
    public void callback() {
        getCallbacks().forEach(callback -> execute(callback::callback));
    }
}
