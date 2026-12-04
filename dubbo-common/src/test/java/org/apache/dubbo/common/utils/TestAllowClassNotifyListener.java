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

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 测试使用的 {@code TestAllowClassNotifyListener}，以 {@link org.apache.dubbo.common.utils.AllowClassNotifyListener} 作为协作契约。
 */
public class TestAllowClassNotifyListener implements AllowClassNotifyListener {
    /** 测试使用的状态。 */
    private static final AtomicReference<SerializeCheckStatus> status = new AtomicReference<>();

    private static final AtomicReference<Set<String>> allowedList = new AtomicReference<>();
    private static final AtomicReference<Set<String>> disAllowedList = new AtomicReference<>();

    /** 测试中创建并持有的 {@code AtomicBoolean} 实例。 */
    private static final AtomicBoolean checkSerializable = new AtomicBoolean();

    /** 测试中创建并持有的 {@code AtomicInteger} 实例。 */
    private static final AtomicInteger count = new AtomicInteger(0);

    /**
     * 通知前缀。相关处理委托给 {@code TestAllowClassNotifyListener.allowedList.set}。
     */
    @Override
    public void notifyPrefix(Set<String> allowedList, Set<String> disAllowedList) {
        TestAllowClassNotifyListener.allowedList.set(allowedList);
        TestAllowClassNotifyListener.disAllowedList.set(disAllowedList);
        count.incrementAndGet();
    }

    /**
     * 相关处理委托给 {@code TestAllowClassNotifyListener.status.set}。
     *
     * @param status 状态
     */
    @Override
    public void notifyCheckStatus(SerializeCheckStatus status) {
        TestAllowClassNotifyListener.status.set(status);
        count.incrementAndGet();
    }

    /**
     * 相关处理委托给 {@code TestAllowClassNotifyListener.checkSerializable.set}。
     */
    @Override
    public void notifyCheckSerializable(boolean checkSerializable) {
        TestAllowClassNotifyListener.checkSerializable.set(checkSerializable);
        count.incrementAndGet();
    }

    /**
     * 读取状态。结果取自 {@code status.get()}。
     *
     * @return 状态
     */
    public static SerializeCheckStatus getStatus() {
        return status.get();
    }

    /**
     * 结果取自 {@code allowedList.get()}。
     */
    public static Set<String> getAllowedList() {
        return allowedList.get();
    }

    /**
     * 结果取自 {@code disAllowedList.get()}。
     */
    public static Set<String> getDisAllowedList() {
        return disAllowedList.get();
    }

    /**
     * 检查当前状态。判定条件为 {@code checkSerializable.get()}。
     *
     * @return 条件是否成立
     */
    public static boolean isCheckSerializable() {
        return checkSerializable.get();
    }

    /**
     * 读取数量。结果取自 {@code count.get()}。
     *
     * @return 数量
     */
    public static int getCount() {
        return count.get();
    }

    /**
     * 设置数量。具体调用 {@code TestAllowClassNotifyListener.count.set(count)}。
     *
     * @param count 数量
     */
    public static void setCount(int count) {
        TestAllowClassNotifyListener.count.set(count);
    }
}
