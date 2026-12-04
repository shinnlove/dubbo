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
package org.apache.dubbo.test.common;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 测试基础设施中的 {@code SysProps}。可从 {@code reset} 查看具体处理。
 *
 * Use to set and clear System property
 */
public class SysProps {

    /** 映射表的索引，映射类型为 {@code Map<String, String>}。 */
    private static Map<String, String> map = new LinkedHashMap<>();

    /**
     * 执行期间清空 {@code map}。
     */
    public static void reset() {
        for (String key : map.keySet()) {
            System.clearProperty(key);
        }
        map.clear();
    }

    /**
     * 设置属性。通过 {@code map} 记录键值映射。
     *
     * @param key 键
     * @param value 值
     */
    public static void setProperty(String key, String value) {
        map.put(key, value);
        System.setProperty(key, value);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code reset()}。
     */
    public static void clear() {
        reset();
    }
}
