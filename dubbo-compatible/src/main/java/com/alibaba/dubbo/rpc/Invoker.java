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

import org.apache.dubbo.rpc.AsyncRpcResult;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Invoker}。
 */
@Deprecated
public interface Invoker<T> extends org.apache.dubbo.rpc.Invoker<T> {

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    Result invoke(Invocation invocation) throws RpcException;

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    URL getUrl();

    /**
     * 读取原始。该实现固定返回 {@code null}。
     *
     * @return 原始
     */
    default org.apache.dubbo.rpc.Invoker<T> getOriginal() {
        return null;
    }

    // This method will never be called for a legacy invoker.
    /**
     * 此实现固定返回 {@code null}。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    default org.apache.dubbo.rpc.Result invoke(org.apache.dubbo.rpc.Invocation invocation)
            throws org.apache.dubbo.rpc.RpcException {
        return null;
    }

    /**
     * RPC 调用中的 {@code CompatibleInvoker}。
     * 承接 {@link com.alibaba.dubbo.rpc.Invoker} 的约定。主要处理入口为 {@code invoke}。
     */
    class CompatibleInvoker<T> implements Invoker<T> {

        /** 调用器。保存 {@link #getOriginal} 返回的值。 */
        private org.apache.dubbo.rpc.Invoker<T> invoker;

        /**
         * 构造时保存调用器。
         *
         * @param invoker 调用器
         */
        public CompatibleInvoker(org.apache.dubbo.rpc.Invoker<T> invoker) {
            this.invoker = invoker;
        }

        /**
         * 读取接口。结果取自 {@code invoker.getInterface()}。
         *
         * @see org.apache.dubbo.rpc.Invoker#getInterface
         */
        @Override
        public Class<T> getInterface() {
            return invoker.getInterface();
        }

        /**
         * 新建并返回 {@code Result.CompatibleResult}。
         *
         * @param invocation 本次调用描述
         * @see com.alibaba.dubbo.rpc.Invoker#invoke(com.alibaba.dubbo.rpc.Invocation)
         */
        @Override
        public org.apache.dubbo.rpc.Result invoke(org.apache.dubbo.rpc.Invocation invocation)
                throws org.apache.dubbo.rpc.RpcException {
            return new Result.CompatibleResult(invoker.invoke(invocation));
        }

        /**
         * 相关处理委托给 {@code asyncRpcResult.setValue}。
         *
         * @param invocation 本次调用描述
         * @see com.alibaba.dubbo.rpc.Invoker#invoke(com.alibaba.dubbo.rpc.Invocation)
         */
        @Override
        public Result invoke(Invocation invocation) throws RpcException {
            if (invoker instanceof Invoker) {
                Result result = ((Invoker) invoker).invoke(invocation);
                if (result instanceof Result.CompatibleResult) {
                    return result;
                } else {
                    AsyncRpcResult asyncRpcResult = AsyncRpcResult.newDefaultAsyncResult(invocation.getOriginal());
                    asyncRpcResult.setValue(result.getValue());
                    asyncRpcResult.setException(result.getException());
                    asyncRpcResult.setObjectAttachments(result.getObjectAttachments());

                    return new Result.CompatibleResult(asyncRpcResult);
                }
            }
            return new Result.CompatibleResult(invoker.invoke(invocation.getOriginal()));
        }

        /**
         * 新建并返回 {@code DelegateURL}。读取URL。
         *
         * @see com.alibaba.dubbo.rpc.Invoker#getUrl
         */
        @Override
        public URL getUrl() {
            return new DelegateURL(invoker.getUrl());
        }

        /**
         * 判断可用状态条件是否成立。判定条件为 {@code invoker.isAvailable()}。
         *
         * @see org.apache.dubbo.common.Node#isAvailable
         */
        @Override
        public boolean isAvailable() {
            return invoker.isAvailable();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code invoker.destroy()}。
         *
         * @see org.apache.dubbo.common.Node#destroy
         */
        @Override
        public void destroy() {
            invoker.destroy();
        }

        /**
         * 读取调用器。
         *
         * @see com.alibaba.dubbo.rpc.Invoker#getOriginal
         */
        @Override
        public org.apache.dubbo.rpc.Invoker<T> getOriginal() {
            return invoker;
        }

        /**
         * 返回对象的散列值，供哈希集合定位条目。结果取自 {@code invoker.hashCode()}。
         */
        @Override
        public int hashCode() {
            return invoker.hashCode();
        }

        /**
         * 按本类型的相等规则比较两个对象。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof CompatibleInvoker)) {
                return false;
            }
            return invoker.equals(o);
        }
    }
}
