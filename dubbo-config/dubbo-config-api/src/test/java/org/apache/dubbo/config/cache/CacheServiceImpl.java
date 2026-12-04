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
package org.apache.dubbo.config.cache;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 测试使用的 {@code CacheServiceImpl}，以 {@link org.apache.dubbo.config.cache.CacheService} 作为协作契约。
 *
 * ValidationServiceImpl
 */
public class CacheServiceImpl implements CacheService {

    /** 测试中创建并持有的 {@code AtomicInteger} 实例。 */
    private final AtomicInteger i = new AtomicInteger();

    /**
     * 查找缓存。执行期间递增 {@code i}。
     *
     * @param id 标识
     */
    public String findCache(String id) {
        return "request: " + id + ", response: " + i.getAndIncrement();
    }
}
