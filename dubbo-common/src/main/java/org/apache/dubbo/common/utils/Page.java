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

import java.util.List;

/**
 * 框架公共工具的接口。调用方可通过 {@code getOffset} 使用这一契约。
 *
 * The model class of pagination
 *
 * @since 2.7.5
 */
public interface Page<T> {

    /**
     * 读取偏移量。
     *
     * Gets the offset of request
     *
     * @return positive integer
     */
    int getOffset();

    /**
     * 实现 {@code getPageSize} 时返回 {@code int} 类型的结果。
     *
     * Gets the size of request for pagination query
     *
     * @return positive integer
     */
    int getPageSize();

    /**
     * 读取总数大小。
     *
     * Gets the total amount of elements.
     *
     * @return the total amount of elements
     */
    int getTotalSize();

    /**
     * 实现 {@code getTotalPages} 时返回 {@code int} 类型的结果。
     *
     * Get the number of total pages.
     *
     * @return the number of total pages.
     */
    int getTotalPages();

    /**
     * 读取数据。
     *
     * The data of current page
     *
     * @return non-null {@link List}
     */
    List<T> getData();

    /**
     * 读取数据大小。结果取自 {@code getData().size()}。
     *
     * The size of {@link #getData() data}
     *
     * @return positive integer
     */
    default int getDataSize() {
        return getData().size();
    }

    /**
     * 检查当前对象是否包含下一项。
     *
     * It indicates has next page or not
     *
     * @return if has , return <code>true</code>, or <code>false</code>
     */
    boolean hasNext();

    /**
     * 检查当前对象是否包含数据。判定条件为 {@code getDataSize() > 0}。
     *
     * Returns whether the page has data at all.
     *
     * @return
     */
    default boolean hasData() {
        return getDataSize() > 0;
    }
}
