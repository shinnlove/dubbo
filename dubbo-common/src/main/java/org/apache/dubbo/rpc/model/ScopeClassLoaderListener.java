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

/**
 * 服务运行时模型的接口。调用方可通过 {@code onAddClassLoader} 使用这一契约。
 */
public interface ScopeClassLoaderListener<T extends ScopeModel> {

    /**
     * 实现 {@code onAddClassLoader} 时以当前作用域模型、类加载器为输入。
     *
     * @param scopeModel 当前作用域模型
     * @param classLoader 类加载器
     */
    void onAddClassLoader(T scopeModel, ClassLoader classLoader);

    /**
     * 实现 {@code onRemoveClassLoader} 时以当前作用域模型、类加载器为输入。
     *
     * @param scopeModel 当前作用域模型
     * @param classLoader 类加载器
     */
    void onRemoveClassLoader(T scopeModel, ClassLoader classLoader);
}
