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
package org.apache.dubbo.cache;

import java.util.HashMap;
import java.util.Map;

import com.alibaba.dubbo.cache.Cache;
import com.alibaba.dubbo.common.URL;

/**
 * 测试使用的 {@code MyCache}，以 {@link com.alibaba.dubbo.cache.Cache} 作为协作契约。
 */
public class MyCache implements Cache {

    /** 测试使用的映射表。 */
    private Map<Object, Object> map = new HashMap<Object, Object>();

    /**
     * 使用URL 创建 {@code MyCache}。
     *
     * @param url 本次操作使用的 URL
     */
    public MyCache(URL url) {}

    /**
     * 将处理委托给下层对象。具体调用 {@code map.put(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    @Override
    public void put(Object key, Object value) {
        map.put(key, value);
    }

    /**
     * 结果取自 {@code map.get(key)}。
     *
     * @param key 键
     */
    @Override
    public Object get(Object key) {
        return map.get(key);
    }
}
