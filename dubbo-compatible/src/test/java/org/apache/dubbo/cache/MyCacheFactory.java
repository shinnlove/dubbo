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

import com.alibaba.dubbo.cache.Cache;
import com.alibaba.dubbo.cache.support.AbstractCacheFactory;
import com.alibaba.dubbo.common.URL;

/**
 * 测试使用的 {@code MyCacheFactory}，以 {@link com.alibaba.dubbo.cache.support.AbstractCacheFactory} 作为协作契约。
 */
public class MyCacheFactory extends AbstractCacheFactory {

    /**
     * 新建并返回 {@code MyCache}。
     *
     * @param url 本次操作使用的 URL
     */
    @Override
    protected Cache createCache(URL url) {
        return new MyCache(url);
    }
}
