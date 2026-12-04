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
package com.alibaba.dubbo.rpc;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Result}。
 */
@Deprecated
public interface Result extends org.apache.dubbo.rpc.Result {

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setValue
     */
    @Override
    default void setValue(Object value) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.rpc.Result#setException
     */
    @Override
    default void setException(Throwable t) {}

    /**
     * 读取对象调用附加信息。结果取自 {@code Collections.emptyMap()}。
     *
     * @see org.apache.dubbo.rpc.Result#getObjectAttachments
     */
    @Override
    default Map<String, Object> getObjectAttachments() {
        return Collections.emptyMap();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#addObjectAttachments
     */
    @Override
    default void addObjectAttachments(Map<String, Object> map) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#setObjectAttachments
     */
    @Override
    default void setObjectAttachments(Map<String, Object> map) {}

    /**
     * 读取对象调用附加项。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String)
     */
    @Override
    default Object getObjectAttachment(String key) {
        return null;
    }

    /**
     * 读取对象调用附加项。该实现固定返回 {@code null}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String,Object)
     */
    @Override
    default Object getObjectAttachment(String key, Object defaultValue) {
        return null;
    }

    /**
     * 读取结果。结果取自 {@code getValue()}。
     *
     * @see com.alibaba.dubbo.rpc.Result#getValue()
     * @deprecated Replace to getValue()
     * @return 结果
     */
    @Deprecated
    default Object getResult() {
        return getValue();
    }

    /**
     * RPC 调用中的 {@code CompatibleResult}。
     * 承接 {@link com.alibaba.dubbo.rpc.Result} 的约定。
     */
    class CompatibleResult implements Result {
        /** 委托对象。保存 {@link #getDelegate} 返回的值。 */
        private org.apache.dubbo.rpc.Result delegate;

        /**
         * 构造时保存委托对象。
         *
         * @param result 结果
         */
        public CompatibleResult(org.apache.dubbo.rpc.Result result) {
            this.delegate = result;
        }

        /**
         * 读取委托对象。
         *
         * @return 委托对象
         */
        public org.apache.dubbo.rpc.Result getDelegate() {
            return delegate;
        }

        /**
         * 结果取自 {@code delegate.whenCompleteWithContext(fn)}。
         *
         * @see org.apache.dubbo.rpc.Result#whenCompleteWithContext
         */
        @Override
        public org.apache.dubbo.rpc.Result whenCompleteWithContext(
                BiConsumer<org.apache.dubbo.rpc.Result, Throwable> fn) {
            return delegate.whenCompleteWithContext(fn);
        }

        /**
         * 读取值。结果取自 {@code delegate.getValue()}。
         *
         * @see org.apache.dubbo.rpc.Result#getValue
         */
        @Override
        public Object getValue() {
            return delegate.getValue();
        }

        /**
         * 设置值。具体调用 {@code delegate.setValue(value)}。
         *
         * @param value 值
         * @see com.alibaba.dubbo.rpc.Result#setValue
         */
        @Override
        public void setValue(Object value) {
            delegate.setValue(value);
        }

        /**
         * 读取异常。结果取自 {@code delegate.getException()}。
         *
         * @see org.apache.dubbo.rpc.Result#getException
         */
        @Override
        public Throwable getException() {
            return delegate.getException();
        }

        /**
         * 设置异常。具体调用 {@code delegate.setException(t)}。
         *
         * @see com.alibaba.dubbo.rpc.Result#setException
         */
        @Override
        public void setException(Throwable t) {
            delegate.setException(t);
        }

        /**
         * 检查当前对象是否包含异常。判定条件为 {@code delegate.hasException()}。
         *
         * @see org.apache.dubbo.rpc.Result#hasException
         */
        @Override
        public boolean hasException() {
            return delegate.hasException();
        }

        /**
         * 结果取自 {@code delegate.recreate()}。
         *
         * @see org.apache.dubbo.rpc.Result#recreate
         */
        @Override
        public Object recreate() throws Throwable {
            return delegate.recreate();
        }

        /**
         * 读取调用附加信息。结果取自 {@code delegate.getAttachments()}。
         *
         * @see org.apache.dubbo.rpc.Result#getAttachments
         */
        @Override
        public Map<String, String> getAttachments() {
            return delegate.getAttachments();
        }

        /**
         * 添加调用附加信息。具体调用 {@code delegate.addAttachments(map)}。
         *
         * @param map 映射表
         * @see org.apache.dubbo.rpc.Result#addAttachments
         */
        @Override
        public void addAttachments(Map<String, String> map) {
            delegate.addAttachments(map);
        }

        /**
         * 设置调用附加信息。具体调用 {@code delegate.setAttachments(map)}。
         *
         * @param map 映射表
         * @see org.apache.dubbo.rpc.Result#setAttachments
         */
        @Override
        public void setAttachments(Map<String, String> map) {
            delegate.setAttachments(map);
        }

        /**
         * 读取调用附加项。结果取自 {@code delegate.getAttachment(key)}。
         *
         * @param key 键
         * @see org.apache.dubbo.rpc.Result#getAttachment(String)
         */
        @Override
        public String getAttachment(String key) {
            return delegate.getAttachment(key);
        }

        /**
         * 读取调用附加项。结果取自 {@code delegate.getAttachment(key, defaultValue)}。
         *
         * @param key 键
         * @param defaultValue 缺省值
         * @see org.apache.dubbo.rpc.Result#getAttachment(String,String)
         */
        @Override
        public String getAttachment(String key, String defaultValue) {
            return delegate.getAttachment(key, defaultValue);
        }

        /**
         * 设置调用附加项。具体调用 {@code delegate.setAttachment(key, value)}。
         *
         * @param key 键
         * @param value 值
         * @see org.apache.dubbo.rpc.Result#setAttachment(String,String)
         */
        @Override
        public void setAttachment(String key, String value) {
            delegate.setAttachment(key, value);
        }

        /**
         * 设置调用附加项。具体调用 {@code delegate.setAttachment(key, value)}。
         *
         * @param key 键
         * @param value 值
         * @see org.apache.dubbo.rpc.Result#setAttachment(String,Object)
         */
        @Override
        public void setAttachment(String key, Object value) {
            delegate.setAttachment(key, value);
        }

        /**
         * 设置对象调用附加项。具体调用 {@code delegate.setObjectAttachment(key, value)}。
         *
         * @param key 键
         * @param value 值
         * @see org.apache.dubbo.rpc.Result#setObjectAttachment
         */
        @Override
        public void setObjectAttachment(String key, Object value) {
            delegate.setObjectAttachment(key, value);
        }

        /**
         * 结果取自 {@code delegate.thenApply(fn)}。
         *
         * @see org.apache.dubbo.rpc.Result#thenApply
         */
        @Override
        public <U> CompletableFuture<U> thenApply(Function<org.apache.dubbo.rpc.Result, ? extends U> fn) {
            return delegate.thenApply(fn);
        }

        /**
         * 结果取自 {@code delegate.get()}。
         *
         * @see org.apache.dubbo.rpc.Result#get()
         */
        @Override
        public org.apache.dubbo.rpc.Result get() throws InterruptedException, ExecutionException {
            return delegate.get();
        }

        /**
         * 结果取自 {@code delegate.get(timeout, unit)}。
         *
         * @param timeout 超时时间
         * @see org.apache.dubbo.rpc.Result#get(long,java.util.concurrent.TimeUnit)
         */
        @Override
        public org.apache.dubbo.rpc.Result get(long timeout, TimeUnit unit)
                throws InterruptedException, ExecutionException, TimeoutException {
            return delegate.get(timeout, unit);
        }
    }
}
