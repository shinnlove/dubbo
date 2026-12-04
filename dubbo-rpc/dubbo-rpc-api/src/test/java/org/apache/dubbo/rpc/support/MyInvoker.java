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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcException;

import java.util.concurrent.CompletableFuture;

/**
 * 测试使用的 {@code MyInvoker}，以 {@link org.apache.dubbo.rpc.Invoker} 作为协作契约。
 *
 * MockInvoker.java
 */
public class MyInvoker<T> implements Invoker<T> {

    /** 保存 {@link #getUrl} 返回的值。 */
    URL url;

    /** 保存 {@link #getInterface} 返回的值。 */
    Class<T> type;

    boolean hasException = false;

    /** 由 {@link #destroy} 更新，{@link #isDestroyed} 读取。 */
    boolean destroyed = false;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public MyInvoker(URL url) {
        this.url = url;
        type = (Class<T>) DemoService.class;
    }

    /**
     * 构造时保存URL、{@code hasException}。
     *
     * @param url 本次操作使用的 URL
     */
    public MyInvoker(URL url, boolean hasException) {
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
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        AppResponse result = new AppResponse();
        if (!hasException) {
            result.setValue("alibaba");
        } else {
            result.setException(new RuntimeException("mocked exception"));
        }

        return new AsyncRpcResult(CompletableFuture.completedFuture(result), invocation);
    }

    /**
     * 将 {@code true} 保存到字段 {@code destroyed}。
     */
    @Override
    public void destroy() {
        destroyed = true;
    }

    /**
     * 读取销毁标志。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * 转换为字符串。该实现固定返回 {@code "MyInvoker.toString()"}。
     */
    @Override
    public String toString() {
        return "MyInvoker.toString()";
    }
}
