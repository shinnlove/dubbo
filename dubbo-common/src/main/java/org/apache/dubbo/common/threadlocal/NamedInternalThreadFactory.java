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
package org.apache.dubbo.common.threadlocal;

import org.apache.dubbo.common.utils.NamedThreadFactory;

/**
 * Dubbo 公共组件中的工厂。
 * 承接 {@link org.apache.dubbo.common.utils.NamedThreadFactory} 的约定。
 *
 * NamedInternalThreadFactory
 * This is a threadFactory which produce {@link InternalThread}
 */
public class NamedInternalThreadFactory extends NamedThreadFactory {

    /**
     * 初始化 {@code NamedInternalThreadFactory}。
     */
    public NamedInternalThreadFactory() {
        super();
    }

    /**
     * 将 {@code prefix, false} 传给父类构造器。
     *
     * @param prefix 前缀
     */
    public NamedInternalThreadFactory(String prefix) {
        super(prefix, false);
    }

    /**
     * 将 {@code prefix, daemon} 传给父类构造器。
     *
     * @param prefix 前缀
     */
    public NamedInternalThreadFactory(String prefix, boolean daemon) {
        super(prefix, daemon);
    }

    /**
     * 新建线程。相关处理委托给 {@code ret.setDaemon}。
     *
     * @see org.apache.dubbo.common.utils.NamedThreadFactory#newThread
     */
    @Override
    public Thread newThread(Runnable runnable) {
        String name = mPrefix + mThreadNum.getAndIncrement();
        InternalThread ret = new InternalThread(InternalRunnable.Wrap(runnable), name);
        ret.setDaemon(mDaemon);
        return ret;
    }
}
