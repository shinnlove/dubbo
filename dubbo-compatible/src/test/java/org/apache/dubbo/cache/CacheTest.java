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

import org.apache.dubbo.rpc.RpcInvocation;

import java.util.List;
import java.util.Map;

import com.alibaba.dubbo.cache.Cache;
import com.alibaba.dubbo.cache.CacheFactory;
import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@code Cache} 的测试。可从 {@code testCacheFactory} 查看测试输入和断言。
 */
class CacheTest {

    /**
     * 核对 {@code v} 的结果，预期为 {@code "testValue"}。
     */
    @Test
    void testCacheFactory() {
        URL url = URL.valueOf("test://test:11/test?cache=jacache&.cache.write.expire=1");
        CacheFactory cacheFactory = new MyCacheFactory();
        Invocation invocation = new NullInvocation();
        Cache cache = cacheFactory.getCache(url, invocation);
        cache.put("testKey", "testValue");

        org.apache.dubbo.cache.CacheFactory factory = cacheFactory;
        org.apache.dubbo.common.URL u =
                org.apache.dubbo.common.URL.valueOf("test://test:11/test?cache=jacache&.cache.write.expire=1");
        org.apache.dubbo.rpc.Invocation inv = new RpcInvocation();
        org.apache.dubbo.cache.Cache c = factory.getCache(u, inv);
        String v = (String) c.get("testKey");
        Assertions.assertEquals("testValue", v);
    }

    /**
     * 测试使用的 {@code NullInvocation}，以 {@link com.alibaba.dubbo.rpc.Invocation} 作为协作契约。
     */
    static class NullInvocation implements Invocation {
        /**
         * 读取目标服务唯一名称。该实现固定返回 {@code null}。
         *
         * @return 目标服务唯一名称
         */
        @Override
        public String getTargetServiceUniqueName() {
            return null;
        }

        /**
         * 读取带协议的服务键。该实现固定返回 {@code null}。
         *
         * @return 带协议的服务键
         */
        @Override
        public String getProtocolServiceKey() {
            return null;
        }

        /**
         * 读取方法名。该实现固定返回 {@code null}。
         *
         * @return 方法名
         */
        @Override
        public String getMethodName() {
            return null;
        }

        /**
         * 读取方法的形参类型数组。
         *
         * @return 方法的形参类型数组
         */
        @Override
        public Class<?>[] getParameterTypes() {
            return new Class[0];
        }

        /**
         * 读取实参数组。
         *
         * @return 实参数组
         */
        @Override
        public Object[] getArguments() {
            return new Object[0];
        }

        /**
         * 读取调用附加信息。该实现固定返回 {@code null}。
         *
         * @return 调用附加信息
         */
        @Override
        public Map<String, String> getAttachments() {
            return null;
        }

        /**
         * 读取调用附加项。该实现固定返回 {@code null}。
         *
         * @param key 键
         * @return 调用附加项
         */
        @Override
        public String getAttachment(String key) {
            return null;
        }

        /**
         * 读取调用附加项。该实现固定返回 {@code null}。
         *
         * @param key 键
         * @param defaultValue 缺省值
         * @return 调用附加项
         */
        @Override
        public String getAttachment(String key, String defaultValue) {
            return null;
        }

        /**
         * 读取调用器。该实现固定返回 {@code null}。
         *
         * @return 用于执行目标调用的 Invoker
         */
        @Override
        public Invoker<?> getInvoker() {
            return null;
        }

        /**
         * 此实现固定返回 {@code null}。
         *
         * @param key 键
         * @param value 值
         */
        @Override
        public Object put(Object key, Object value) {
            return null;
        }

        /**
         * 此实现固定返回 {@code null}。
         *
         * @param key 键
         */
        @Override
        public Object get(Object key) {
            return null;
        }

        /**
         * 读取属性集合。该实现固定返回 {@code null}。
         *
         * @return 属性集合
         */
        @Override
        public Map<Object, Object> getAttributes() {
            return null;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param invoker 调用器
         */
        @Override
        public void addInvokedInvoker(org.apache.dubbo.rpc.Invoker<?> invoker) {}

        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        public List<org.apache.dubbo.rpc.Invoker<?>> getInvokedInvokers() {
            return null;
        }
    }
}
