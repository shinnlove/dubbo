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
package org.apache.dubbo.aot.api;

import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 预编译元数据中的 {@code ResourcePatternDescriber}。
 * 承接 {@link org.apache.dubbo.aot.api.ConditionalDescriber} 的约定。
 *
 * A describer that describes resources that should be made available at runtime.
 */
public class ResourcePatternDescriber implements ConditionalDescriber {

    /** 模式。保存 {@link #getPattern} 返回的值。 */
    private final String pattern;

    /** 保存 {@link #getReachableType} 返回的值。 */
    private final String reachableType;

    /**
     * 构造时保存模式、{@code reachableType}。
     *
     * @param pattern 模式
     */
    public ResourcePatternDescriber(String pattern, String reachableType) {
        this.pattern = pattern;
        this.reachableType = reachableType;
    }

    /**
     * 读取模式。
     *
     * @return 模式
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * 返回字段 {@code reachableType}。
     *
     * @see org.apache.dubbo.aot.api.ConditionalDescriber#getReachableType
     */
    @Override
    public String getReachableType() {
        return reachableType;
    }

    /**
     * 相关处理委托给 {@code this.pattern.startsWith}。
     */
    public Pattern toRegex() {
        String prefix = (this.pattern.startsWith("*") ? ".*" : "");
        String suffix = (this.pattern.endsWith("*") ? ".*" : "");
        String regex = Arrays.stream(this.pattern.split("\\*"))
                .filter(s -> !s.isEmpty())
                .map(Pattern::quote)
                .collect(Collectors.joining(".*", prefix, suffix));
        return Pattern.compile(regex);
    }
}
