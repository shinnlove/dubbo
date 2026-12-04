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
package org.apache.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.RpcException;

import java.util.List;

/**
 * 测试使用的 {@code NewRouter}，以 {@link org.apache.dubbo.rpc.cluster.Router} 作为协作契约。
 */
public class NewRouter implements Router {
    /**
     * 读取URL。该实现固定返回 {@code null}。
     *
     * @return URL
     */
    @Override
    public URL getUrl() {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param invokers 候选调用器集合
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     */
    @Override
    public <T> List<Invoker<T>> route(List<Invoker<T>> invokers, URL url, Invocation invocation) throws RpcException {
        return null;
    }

    /**
     * 判断运行时条件是否成立。该实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isRuntime() {
        return false;
    }

    /**
     * 此实现固定返回 {@code false}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean isForce() {
        return false;
    }

    /**
     * 读取优先级。该实现固定返回 {@code 0}。
     *
     * @return 优先级
     */
    @Override
    public int getPriority() {
        return 0;
    }
}
