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
package org.apache.dubbo.config.utils;

import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.utils.service.XxxService;

import java.util.concurrent.atomic.AtomicLong;

/**
 * 测试使用的 {@code XxxMockReferenceConfig}，以 {@link org.apache.dubbo.config.ReferenceConfig} 作为协作契约。
 */
public class XxxMockReferenceConfig extends ReferenceConfig<XxxService> {
    /** 测试中创建并持有的 {@code AtomicLong} 实例。 */
    static AtomicLong counter = new AtomicLong();

    /** 由 {@link #get} 更新，{@link #get} 读取。 */
    XxxService value;

    /** 由 {@link #destroy} 更新，{@link #isDestroyMethodRun} 读取。 */
    boolean destroyMethodRun = false;

    /**
     * 将处理委托给下层对象。具体调用 {@code counter.set(c)}。
     */
    public static void setCounter(long c) {
        counter.set(c);
    }

    /**
     * 检查当前状态。判定条件为 {@code value != null}。
     *
     * @return 条件是否成立
     */
    public boolean isGetMethodRun() {
        return value != null;
    }

    /**
     * 返回字段 {@code destroyMethodRun}。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyMethodRun() {
        return destroyMethodRun;
    }

    /**
     * 值有值时返回 {@code value}。执行期间递增 {@code counter}。
     */
    @Override
    public synchronized XxxService get(boolean check) {
        if (value != null) return value;

        counter.getAndIncrement();
        value = super.get(check);
        return value;
    }

    /**
     * 结果取自 {@code counter.get()}。
     */
    public long getCounter() {
        return counter.get();
    }

    /**
     * 将 {@code true} 保存到字段 {@code destroyMethodRun}。
     */
    @Override
    public synchronized void destroy() {
        super.destroy();
        destroyMethodRun = true;
    }
}
