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

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Exporter}。
 */
@Deprecated
public interface Exporter<T> extends org.apache.dubbo.rpc.Exporter<T> {

    /**
     * 读取调用器。
     *
     * @see org.apache.dubbo.rpc.Exporter#getInvoker
     */
    @Override
    Invoker<T> getInvoker();

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    default void register() {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    default void unregister() {}

    /**
     * RPC 调用中的 {@code CompatibleExporter}。
     * 承接 {@link com.alibaba.dubbo.rpc.Exporter} 的约定。
     */
    class CompatibleExporter<T> implements Exporter<T> {

        /** 委托对象。 */
        private org.apache.dubbo.rpc.Exporter<T> delegate;

        /**
         * 构造时保存委托对象。
         *
         * @param delegate 委托对象
         */
        public CompatibleExporter(org.apache.dubbo.rpc.Exporter<T> delegate) {
            this.delegate = delegate;
        }

        /**
         * 新建并返回 {@code Invoker.CompatibleInvoker}。读取调用器。
         *
         * @see com.alibaba.dubbo.rpc.Exporter#getInvoker
         */
        @Override
        public Invoker<T> getInvoker() {
            return new Invoker.CompatibleInvoker<>(delegate.getInvoker());
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.unexport()}。
         *
         * @see org.apache.dubbo.rpc.Exporter#unexport
         */
        @Override
        public void unexport() {
            delegate.unexport();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.register()}。
         *
         * @see com.alibaba.dubbo.rpc.Exporter#register
         */
        @Override
        public void register() {
            delegate.register();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code delegate.unregister()}。
         *
         * @see com.alibaba.dubbo.rpc.Exporter#unregister
         */
        @Override
        public void unregister() {
            delegate.unregister();
        }
    }
}
