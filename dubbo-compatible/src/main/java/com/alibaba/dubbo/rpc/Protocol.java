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

import org.apache.dubbo.rpc.ProtocolServer;

import java.util.Collections;
import java.util.List;

import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.Protocol}。
 */
@Deprecated
public interface Protocol extends org.apache.dubbo.rpc.Protocol {

    /**
     * 实现 {@code export} 时以调用器为输入，返回 {@code Exporter<T>} 类型的结果。
     *
     * @param invoker 调用器
     * @return 对应协议端点的导出句柄
     */
    <T> Exporter<T> export(Invoker<T> invoker) throws RpcException;

    /**
     * 实现 {@code refer} 时以{@code aClass}、URL为输入，返回 {@code Invoker<T>} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     * @return 供上层发起调用的 Invoker
     */
    <T> Invoker<T> refer(Class<T> aClass, URL url) throws RpcException;

    /**
     * 结果取自 {@code this.export(new Invoker.CompatibleInvoker<>(invoker))}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.Protocol#export
     */
    @Override
    default <T> org.apache.dubbo.rpc.Exporter<T> export(org.apache.dubbo.rpc.Invoker<T> invoker) throws RpcException {
        return this.export(new Invoker.CompatibleInvoker<>(invoker));
    }

    /**
     * 结果取自 {@code this.refer(aClass, new DelegateURL(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.Protocol#refer
     */
    @Override
    default <T> org.apache.dubbo.rpc.Invoker<T> refer(Class<T> aClass, org.apache.dubbo.common.URL url)
            throws RpcException {
        return this.refer(aClass, new DelegateURL(url));
    }

    /**
     * 结果取自 {@code Collections.emptyList()}。
     *
     * @see org.apache.dubbo.rpc.Protocol#getServers
     */
    @Override
    default List<ProtocolServer> getServers() {
        return Collections.emptyList();
    }
}
