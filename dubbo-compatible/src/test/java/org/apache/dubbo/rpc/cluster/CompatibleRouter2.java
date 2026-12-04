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

import java.util.List;

import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.rpc.Invocation;
import com.alibaba.dubbo.rpc.Invoker;
import com.alibaba.dubbo.rpc.RpcException;
import com.alibaba.dubbo.rpc.cluster.Router;

/**
 * 测试使用的 {@code CompatibleRouter2}，以 {@link com.alibaba.dubbo.rpc.cluster.Router} 作为协作契约。
 */
public class CompatibleRouter2 implements Router {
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
     * 按本类型的自然顺序与另一对象比较。该实现固定返回 {@code 0}。
     */
    @Override
    public int compareTo(Router o) {
        return 0;
    }
}
