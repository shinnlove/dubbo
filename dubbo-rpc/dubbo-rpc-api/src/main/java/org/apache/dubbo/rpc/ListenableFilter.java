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
package org.apache.dubbo.rpc;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * RPC 调用中的过滤器。承接 {@link org.apache.dubbo.rpc.Filter} 的约定。
 *
 * It's recommended to implement Filter.Listener directly for callback registration, check the default implementation,
 * see {@link org.apache.dubbo.rpc.filter.ExceptionFilter}, for example.
 * <p>
 * If you do not want to share Listener instance between RPC calls. ListenableFilter can be used
 * to keep a 'one Listener each RPC call' model.
 */
@Deprecated
public abstract class ListenableFilter implements Filter {

    /** 监听器。保存 {@code listener} 返回的值。 */
    protected Listener listener = null;

    /** 监听器集合的索引，映射类型为 {@code ConcurrentMap<Invocation, Listener>}。 */
    protected final ConcurrentMap<Invocation, Listener> listeners = new ConcurrentHashMap<>();

    /**
     * 读取监听器。
     */
    public Listener listener() {
        return listener;
    }

    /**
     * 返回路径中使用 {@code invListener} 作为结果。
     *
     * @param invocation 本次调用描述
     */
    public Listener listener(Invocation invocation) {
        Listener invListener = listeners.get(invocation);
        if (invListener == null) {
            invListener = listener;
        }
        return invListener;
    }

    /**
     * 添加监听器。具体调用 {@code listeners.putIfAbsent(invocation, listener)}。
     *
     * @param invocation 本次调用描述
     * @param listener 监听器
     */
    public void addListener(Invocation invocation, Listener listener) {
        listeners.putIfAbsent(invocation, listener);
    }

    /**
     * 移除监听器。具体调用 {@code listeners.remove(invocation)}。
     *
     * @param invocation 本次调用描述
     */
    public void removeListener(Invocation invocation) {
        listeners.remove(invocation);
    }
}
