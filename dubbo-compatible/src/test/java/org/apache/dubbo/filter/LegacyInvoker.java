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
package org.apache.dubbo.filter;

import org.apache.dubbo.service.DemoService;

import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;
import com.alibaba.dubbo.rpc.Result;
import com.alibaba.dubbo.rpc.RpcException;
import com.alibaba.dubbo.rpc.RpcResult;

/**
 * 测试使用的 {@code LegacyInvoker}，以 {@link com.alibaba.dubbo.rpc.Invoker} 作为协作契约。
 */
public class LegacyInvoker<T> implements Invoker<T> {

    /** 保存 {@link #getUrl} 返回的值。 */
    URL url;

    /** 保存 {@link #getInterface} 返回的值。 */
    Class<T> type;

    boolean hasException = false;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public LegacyInvoker(URL url) {
        this.url = url;
        type = (Class<T>) DemoService.class;
    }

    /**
     * 构造时保存URL、{@code hasException}。
     *
     * @param url 本次操作使用的 URL
     */
    public LegacyInvoker(URL url, boolean hasException) {
        this.url = url;
        type = (Class<T>) DemoService.class;
        this.hasException = hasException;
    }

    /**
     * 读取类型。
     *
     * @return 接口
     */
    @Override
    public Class<T> getInterface() {
        return type;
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
     * 判断可用状态条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isAvailable() {
        return false;
    }

    /**
     * 相关处理委托给 {@code result.setValue}。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    public Result invoke(Invocation invocation) throws RpcException {
        RpcResult result = new RpcResult();
        if (!hasException) {
            result.setValue("alibaba");
        } else {
            result.setException(new RuntimeException("mocked exception"));
        }
        return result;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @Override
    public void destroy() {}
}
