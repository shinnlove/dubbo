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
package org.apache.dubbo.common.resource;

import org.apache.dubbo.common.concurrent.CallableSafeInitializer;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Dubbo 公共组件中的 {@code GlobalResourceInitializer}。
 * 承接 {@link org.apache.dubbo.common.concurrent.CallableSafeInitializer} 的约定。
 * 主要处理入口为 {@code initialize}。
 *
 * A initializer to release resource automatically on dubbo shutdown
 */
public class GlobalResourceInitializer<T> extends CallableSafeInitializer<T> {

    /**
     * The Dispose action to be executed on shutdown.
     */
    private Consumer<T> disposeAction;

    private Disposable disposable;

    /**
     * 将 {@code initializer} 传给父类构造器。
     */
    public GlobalResourceInitializer(Callable<T> initializer) {
        super(initializer);
    }

    /**
     * 构造时保存{@code disposeAction}。
     */
    public GlobalResourceInitializer(Callable<T> initializer, Consumer<T> disposeAction) {
        super(initializer);
        this.disposeAction = disposeAction;
    }

    /**
     * 构造时保存{@code disposable}。
     */
    public GlobalResourceInitializer(Callable<T> callable, Disposable disposable) {
        super(callable);
        this.disposable = disposable;
    }

    /**
     * 相关处理委托给 {@code super.initialize}。
     *
     * @see org.apache.dubbo.common.concurrent.CallableSafeInitializer#initialize
     */
    @Override
    protected T initialize() {
        T value = super.initialize();
        // register disposable to release automatically
        if (this.disposable != null) {
            GlobalResourcesRepository.getInstance().registerDisposable(this.disposable);
        } else {
            GlobalResourcesRepository.getInstance().registerDisposable(() -> this.remove(disposeAction));
        }
        return value;
    }
}
