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
package org.apache.dubbo.rpc.cluster.router;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

/**
 * 测试使用的 {@code MockInvoker}，以 {@link org.apache.dubbo.rpc.Invoker} 作为协作契约。
 */
public class MockInvoker<T> implements Invoker<T> {
    /** 保存 {@link #isAvailable} 返回的值。 */
    private boolean available = false;

    /** 保存 {@link #getUrl} 返回的值。 */
    private URL url;

    public MockInvoker() {}

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public MockInvoker(URL url) {
        super();
        this.url = url;
    }

    /**
     * 构造时保存URL、可用状态。
     *
     * @param url 本次操作使用的 URL
     * @param available 可用状态
     */
    public MockInvoker(URL url, boolean available) {
        super();
        this.url = url;
        this.available = available;
    }

    /**
     * 构造时保存可用状态。
     *
     * @param available 可用状态
     */
    public MockInvoker(boolean available) {
        this.available = available;
    }

    /**
     * 读取接口。该实现固定返回 {@code null}。
     *
     * @return 接口
     */
    @Override
    public Class<T> getInterface() {
        return null;
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return url;
    }

    /**
     * 读取可用状态。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return available;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        return null;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}
}
