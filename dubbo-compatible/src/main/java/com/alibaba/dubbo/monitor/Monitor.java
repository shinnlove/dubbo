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
package com.alibaba.dubbo.monitor;

import org.apache.dubbo.common.URL;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.monitor.Monitor}。
 */
@Deprecated
public interface Monitor extends org.apache.dubbo.monitor.Monitor {

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    com.alibaba.dubbo.common.URL getUrl();

    /**
     * 实现 {@code collect} 时以{@code statistics}为输入。
     */
    void collect(com.alibaba.dubbo.common.URL statistics);

    /**
     * 实现 {@code lookup} 时以查询参数为输入，返回 {@code List<com.alibaba.dubbo.common.URL>} 类型的结果。
     *
     * @param query 查询参数
     */
    List<com.alibaba.dubbo.common.URL> lookup(com.alibaba.dubbo.common.URL query);

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code this.collect(new com.alibaba.dubbo.common.DelegateURL(statistics))}。
     *
     * @see org.apache.dubbo.monitor.MonitorService#collect
     */
    @Override
    default void collect(URL statistics) {
        this.collect(new com.alibaba.dubbo.common.DelegateURL(statistics));
    }

    /**
     * 相关处理委托给 {@code this.lookup}。
     *
     * @param query 查询参数
     * @see org.apache.dubbo.monitor.MonitorService#lookup
     */
    @Override
    default List<URL> lookup(URL query) {
        return this.lookup(new com.alibaba.dubbo.common.DelegateURL(query)).stream()
                .map(url -> url.getOriginalURL())
                .collect(Collectors.toList());
    }
}
