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
package com.alibaba.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.cluster.RuleConverter}。
 */
@Deprecated
public interface RuleConverter extends org.apache.dubbo.rpc.cluster.RuleConverter {

    /**
     * 实现 {@code convert} 时以订阅URL、来源为输入，返回 {@code List<com.alibaba.dubbo.common.URL>} 类型的结果。
     *
     * @param subscribeUrl 订阅URL
     * @param source 来源
     */
    List<com.alibaba.dubbo.common.URL> convert(com.alibaba.dubbo.common.URL subscribeUrl, Object source);

    /**
     * 相关处理委托给 {@code this.convert}。
     *
     * @param subscribeUrl 订阅URL
     * @param source 来源
     * @see org.apache.dubbo.rpc.cluster.RuleConverter#convert
     */
    @Override
    default List<URL> convert(URL subscribeUrl, Object source) {
        return this.convert(new com.alibaba.dubbo.common.DelegateURL(subscribeUrl), source).stream()
                .map(url -> url.getOriginalURL())
                .collect(Collectors.toList());
    }
}
