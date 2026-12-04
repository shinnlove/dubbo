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
package org.apache.dubbo.common.concurrent;

import java.util.Queue;

/**
 * Dubbo 公共组件中的 {@code DiscardPolicy}。
 * 承接 {@link org.apache.dubbo.common.concurrent.Rejector} 的约定。
 *
 * A handler for rejected element that silently discards the rejected element.
 */
public class DiscardPolicy<E> implements Rejector<E> {

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param queue 队列
     * @see org.apache.dubbo.common.concurrent.Rejector#reject
     */
    @Override
    public void reject(final E e, final Queue<E> queue) {}
}
