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
package org.apache.dubbo.rpc.cluster.merger;

import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.rpc.cluster.Merger;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 在 Dubbo SPI 配置中以 {@code list} 登记到 {@link org.apache.dubbo.rpc.cluster.Merger}。
 * 所在模块负责多个调用结果的合并。
 */
public class ListMerger implements Merger<List<?>> {

    /**
     * {@code ArrayUtils.isEmpty(items)} 成立时返回 {@code Collections.emptyList()}。
     * 相关处理委托给 {@code Collectors.toList}。
     *
     * @see org.apache.dubbo.rpc.cluster.Merger#merge
     */
    @Override
    public List<Object> merge(List<?>... items) {
        if (ArrayUtils.isEmpty(items)) {
            return Collections.emptyList();
        }
        return Stream.of(items)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }
}
