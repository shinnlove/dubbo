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
package org.apache.dubbo.common.utils;

import java.util.function.Supplier;

/**
 * 框架公共工具中的 {@code CacheableSupplier}。承接 {@code Supplier} 的约定。
 */
public class CacheableSupplier<T> implements Supplier<T> {

    /** 对象。保存 {@link #get} 返回的值。 */
    private volatile T object;

    /** 由 {@link #get} 查询的{@code Supplier<T>}。 */
    private final Supplier<T> supplier;

    /**
     * 构造时保存{@code supplier}。
     */
    public CacheableSupplier(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    /**
     * 新建并返回 {@code CacheableSupplier}。
     */
    public static <T> CacheableSupplier<T> newSupplier(Supplier<T> supplier) {
        return new CacheableSupplier<>(supplier);
    }

    /**
     * 返回路径中使用 {@code object} 作为结果。
     */
    @Override
    public T get() {
        if (this.object == null) {
            this.object = supplier.get();
        }
        return object;
    }
}
