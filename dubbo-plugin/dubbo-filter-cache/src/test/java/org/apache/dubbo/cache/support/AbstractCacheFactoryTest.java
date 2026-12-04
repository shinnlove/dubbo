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
package org.apache.dubbo.cache.support;

import org.apache.dubbo.cache.Cache;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.RpcInvocation;

/**
 * {@code AbstractCacheFactory} 的测试。
 */
public abstract class AbstractCacheFactoryTest {

    /**
     * 其中读取缓存工厂的步骤交给 {@link #getCacheFactory}。
     */
    protected Cache constructCache() {
        URL url = URL.valueOf("test://test:11/test?cache=lru");
        Invocation invocation = new RpcInvocation();
        return getCacheFactory().getCache(url, invocation);
    }

    /**
     * 测试服务的 {@code getCacheFactory} 契约。调用方接收 {@code AbstractCacheFactory} 类型的结果。
     *
     * @return 缓存工厂
     */
    protected abstract AbstractCacheFactory getCacheFactory();
}
