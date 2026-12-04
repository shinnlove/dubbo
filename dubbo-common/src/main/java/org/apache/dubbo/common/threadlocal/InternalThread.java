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

/**
 * 保存Dubbo 公共组件所需的线程本地映射表。
 */
public class InternalThread extends Thread {

    /** 线程本地映射表。由 {@link #setThreadLocalMap} 更新，{@link #threadLocalMap} 读取。 */
    private InternalThreadLocalMap threadLocalMap;

    public InternalThread() {}

    /**
     * 将 {@code target} 传给父类构造器。
     *
     * @param target 目标
     */
    public InternalThread(Runnable target) {
        super(target);
    }

    /**
     * 将 {@code group, target} 传给父类构造器。
     *
     * @param group 分组
     * @param target 目标
     */
    public InternalThread(ThreadGroup group, Runnable target) {
        super(group, target);
    }

    /**
     * 将 {@code name} 传给父类构造器。
     *
     * @param name 名称
     */
    public InternalThread(String name) {
        super(name);
    }

    /**
     * 将 {@code group, name} 传给父类构造器。
     *
     * @param group 分组
     * @param name 名称
     */
    public InternalThread(ThreadGroup group, String name) {
        super(group, name);
    }

    /**
     * 将 {@code target, name} 传给父类构造器。
     *
     * @param target 目标
     * @param name 名称
     */
    public InternalThread(Runnable target, String name) {
        super(target, name);
    }

    /**
     * 将 {@code group, target, name} 传给父类构造器。
     *
     * @param group 分组
     * @param target 目标
     * @param name 名称
     */
    public InternalThread(ThreadGroup group, Runnable target, String name) {
        super(group, target, name);
    }

    /**
     * 将 {@code group, target, name, stackSize} 传给父类构造器。
     *
     * @param group 分组
     * @param target 目标
     * @param name 名称
     */
    public InternalThread(ThreadGroup group, Runnable target, String name, long stackSize) {
        super(group, target, name, stackSize);
    }

    /**
     * 读取线程本地映射表。
     *
     * Returns the internal data structure that keeps the threadLocal variables bound to this thread.
     * Note that this method is for internal use only, and thus is subject to change at any time.
     */
    public final InternalThreadLocalMap threadLocalMap() {
        return threadLocalMap;
    }

    /**
     * 设置线程本地映射表。
     *
     * Sets the internal data structure that keeps the threadLocal variables bound to this thread.
     * Note that this method is for internal use only, and thus is subject to change at any time.
     *
     * @param threadLocalMap 线程本地映射表
     */
    public final void setThreadLocalMap(InternalThreadLocalMap threadLocalMap) {
        this.threadLocalMap = threadLocalMap;
    }
}
