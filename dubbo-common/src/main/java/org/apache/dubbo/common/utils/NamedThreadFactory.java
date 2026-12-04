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
package org.apache.dubbo.common.utils;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 框架公共工具中的工厂。承接 {@code ThreadFactory} 的约定。
 *
 * InternalThreadFactory.
 */
public class NamedThreadFactory implements ThreadFactory {

    protected static final AtomicInteger POOL_SEQ = new AtomicInteger(1);

    /** 保存 {@link #getThreadNum} 返回的值。 */
    protected final AtomicInteger mThreadNum = new AtomicInteger(1);

    protected final String mPrefix;

    protected final boolean mDaemon;

    /**
     * 沿用本类的构造流程，以 {@code "pool-" + POOL_SEQ.getAndIncrement(), false} 作为委托参数。
     */
    public NamedThreadFactory() {
        this("pool-" + POOL_SEQ.getAndIncrement(), false);
    }

    /**
     * 沿用本类的构造流程，以 {@code prefix, false} 作为委托参数。
     *
     * @param prefix 前缀
     */
    public NamedThreadFactory(String prefix) {
        this(prefix, false);
    }

    /**
     * 构造时保存{@code mDaemon}。
     *
     * @param prefix 前缀
     */
    public NamedThreadFactory(String prefix, boolean daemon) {
        mPrefix = prefix + "-thread-";
        mDaemon = daemon;
    }

    /**
     * 新建线程。相关处理委托给 {@code ret.setDaemon}。
     */
    @Override
    public Thread newThread(Runnable runnable) {
        String name = mPrefix + mThreadNum.getAndIncrement();
        Thread ret = new Thread(runnable, name);
        ret.setDaemon(mDaemon);
        return ret;
    }

    // for test
    /**
     * 返回字段 {@code mThreadNum}。
     *
     * @return 线程数量
     */
    public AtomicInteger getThreadNum() {
        return mThreadNum;
    }
}
