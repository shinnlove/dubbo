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
package org.apache.dubbo.cache.support.threadlocal;

import org.apache.dubbo.cache.Cache;
import org.apache.dubbo.cache.support.AbstractCacheFactory;
import org.apache.dubbo.cache.support.AbstractCacheFactoryTest;

import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

/**
 * {@link org.apache.dubbo.cache.support.threadlocal.ThreadLocalCacheFactory} 的测试。
 * 可从 {@code testThreadLocalCacheFactory} 查看测试输入和断言。
 */
class ThreadLocalCacheFactoryTest extends AbstractCacheFactoryTest {
    /**
     * 本用例执行 {@code super.constructCache}。
     */
    @Test
    void testThreadLocalCacheFactory() throws Exception {
        Cache cache = super.constructCache();
        assertThat(cache instanceof ThreadLocalCache, is(true));
    }

    /**
     * 新建并返回 {@code ThreadLocalCacheFactory}。读取缓存工厂。
     *
     * @return 缓存工厂
     */
    @Override
    protected AbstractCacheFactory getCacheFactory() {
        return new ThreadLocalCacheFactory();
    }
}
