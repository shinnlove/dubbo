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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.condition;

import org.apache.dubbo.remoting.http12.HttpRequest;

/**
 * REST 请求到处理方法的映射的接口。调用方可通过 {@code combine} 使用这一契约。
 */
public interface Condition<T, R extends HttpRequest> {

    /**
     * 实现 {@code combine} 时以比较对象为输入，返回 {@code T} 类型的结果。
     *
     * @param other 比较对象
     */
    T combine(T other);

    /**
     * 实现 {@code match} 时以请求为输入，返回 {@code T} 类型的结果。
     *
     * @param request 请求
     */
    T match(R request);

    /**
     * 按本类型的自然顺序与另一对象比较。
     *
     * @param other 比较对象
     * @param request 请求
     */
    int compareTo(T other, R request);
}
