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

import java.io.Serializable;
import java.util.List;

/**
 * 框架公共工具中的 {@code DefaultPage}。
 * 承接 {@link org.apache.dubbo.common.utils.Page} 的约定。
 *
 * The default implementation of {@link Page}
 *
 * @since 2.7.5
 */
public class DefaultPage<T> implements Page<T>, Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = 1099331838954070419L;

    /** 请求偏移量。保存 {@link #getOffset} 返回的值。 */
    private final int requestOffset;

    /** 保存 {@link #getPageSize} 返回的值。 */
    private final int pageSize;

    /** 总数大小。保存 {@link #getTotalSize} 返回的值。 */
    private final int totalSize;

    /** 数据。保存 {@link #getData} 返回的值。 */
    private final List<T> data;

    /** 保存 {@link #getTotalPages} 返回的值。 */
    private final int totalPages;

    /** 保存 {@link #hasNext} 返回的值。 */
    private final boolean hasNext;

    /**
     * 构造时保存请求偏移量、{@code pageSize}、数据。
     *
     * @param requestOffset 请求偏移量
     * @param data 数据
     * @param totalSize 总数大小
     */
    public DefaultPage(int requestOffset, int pageSize, List<T> data, int totalSize) {
        this.requestOffset = requestOffset;
        this.pageSize = pageSize;
        this.data = data;
        this.totalSize = totalSize;
        int remain = totalSize % pageSize;
        this.totalPages = remain > 0 ? (totalSize / pageSize) + 1 : totalSize / pageSize;
        this.hasNext = totalSize - requestOffset - pageSize > 0;
    }

    /**
     * 读取请求偏移量。
     *
     * @see org.apache.dubbo.common.utils.Page#getOffset
     */
    @Override
    public int getOffset() {
        return requestOffset;
    }

    /**
     * 返回字段 {@code pageSize}。
     *
     * @see org.apache.dubbo.common.utils.Page#getPageSize
     */
    @Override
    public int getPageSize() {
        return pageSize;
    }

    /**
     * 读取总数大小。
     *
     * @see org.apache.dubbo.common.utils.Page#getTotalSize
     */
    @Override
    public int getTotalSize() {
        return totalSize;
    }

    /**
     * 返回字段 {@code totalPages}。
     *
     * @see org.apache.dubbo.common.utils.Page#getTotalPages
     */
    @Override
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * 读取数据。
     *
     * @see org.apache.dubbo.common.utils.Page#getData
     */
    @Override
    public List<T> getData() {
        return data;
    }

    /**
     * 返回字段 {@code hasNext}。
     *
     * @see org.apache.dubbo.common.utils.Page#hasNext
     */
    @Override
    public boolean hasNext() {
        return hasNext;
    }
}
