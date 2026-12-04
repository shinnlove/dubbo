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
package org.apache.dubbo.config.spring.filter;

import org.apache.dubbo.rpc.Filter;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Protocol;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.cluster.LoadBalance;

/**
 * 测试使用的 {@code MockFilter}，以 {@link org.apache.dubbo.rpc.Filter} 作为协作契约。
 */
public class MockFilter implements Filter {

    /** 由 {@code setLoadBalance} 更新，{@code getLoadBalance} 读取。 */
    private LoadBalance loadBalance;

    /** 由 {@code setProtocol} 更新，{@code getProtocol} 读取。 */
    private Protocol protocol;

    /** 由 {@code setMockDao} 更新，{@code getMockDao} 读取。 */
    private MockDao mockDao;

    /**
     * 返回字段 {@code mockDao}。
     */
    public MockDao getMockDao() {
        return mockDao;
    }

    /**
     * 将 {@code mockDao} 保存到字段 {@code mockDao}。
     */
    public void setMockDao(MockDao mockDao) {
        this.mockDao = mockDao;
    }

    /**
     * 读取负载均衡策略。
     *
     * @return 负载均衡策略
     */
    public LoadBalance getLoadBalance() {
        return loadBalance;
    }

    /**
     * 设置负载均衡策略。
     *
     * @param loadBalance 负载均衡策略
     */
    public void setLoadBalance(LoadBalance loadBalance) {
        this.loadBalance = loadBalance;
    }

    /**
     * 读取协议。
     *
     * @return 协议
     */
    public Protocol getProtocol() {
        return protocol;
    }

    /**
     * 设置协议。
     *
     * @param protocol 协议
     */
    public void setProtocol(Protocol protocol) {
        this.protocol = protocol;
    }

    /**
     * 结果取自 {@code invoker.invoke(invocation)}。
     *
     * @param invoker 调用器
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    public Result invoke(Invoker<?> invoker, Invocation invocation) throws RpcException {
        return invoker.invoke(invocation);
    }
}
