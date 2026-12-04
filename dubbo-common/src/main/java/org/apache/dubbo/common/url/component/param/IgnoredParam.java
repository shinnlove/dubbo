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
package org.apache.dubbo.common.url.component.param;

import java.util.HashSet;

/**
 * Dubbo URL 参数模型中的 {@code IgnoredParam}。可从 {@code ignore} 查看具体处理。
 */
public class IgnoredParam {
    private static final HashSet<String> IGNORED = new HashSet<>();

    static {
        IGNORED.add("timestamp");
    }

    /**
     * 检查当前状态。判定条件为 {@code IGNORED.contains(key)}。
     *
     * @param key 键
     * @return 条件是否成立
     */
    static boolean ignore(String key) {
        return IGNORED.contains(key);
    }
}
