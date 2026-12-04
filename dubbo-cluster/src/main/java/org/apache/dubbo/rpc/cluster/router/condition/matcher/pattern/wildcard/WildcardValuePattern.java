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
package org.apache.dubbo.rpc.cluster.router.condition.matcher.pattern.wildcard;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.utils.UrlUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.cluster.router.condition.matcher.pattern.ValuePattern;

/**
 * 在 Dubbo SPI 配置中以 {@code wildcard} 登记到 {@link org.apache.dubbo.rpc.cluster.router.condition.matcher.pattern.ValuePattern}。
 * 所在模块负责消费者的候选地址路由。
 *
 * Matches with patterns like 'key=hello', 'key=hello*', 'key=*hello', 'key=h*o' or 'key=*'
 * <p>
 * This pattern evaluator must be the last one being executed.
 */
@Activate(order = Integer.MAX_VALUE)
public class WildcardValuePattern implements ValuePattern {
    /**
     * 判断是否应匹配。该实现固定返回 {@code true}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.cluster.router.condition.matcher.pattern.ValuePattern#shouldMatch
     */
    @Override
    public boolean shouldMatch(String key) {
        return true;
    }

    /**
     * 检查当前状态。判定条件为 {@code UrlUtils.isMatchGlobPattern(pattern, value, url)}。
     *
     * @param pattern 模式
     * @param value 值
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.cluster.router.condition.matcher.pattern.ValuePattern#match
     */
    @Override
    public boolean match(String pattern, String value, URL url, Invocation invocation, boolean isWhenCondition) {
        return UrlUtils.isMatchGlobPattern(pattern, value, url);
    }
}
