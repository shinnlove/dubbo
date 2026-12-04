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
package org.apache.dubbo.common.profiler;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Dubbo 公共组件中的 {@code ProfilerSwitch}。
 * 可从 {@code enableSimpleProfiler} 查看具体处理。
 *
 * TODO
 */
public class ProfilerSwitch {
    /** 由 {@link #enableDetailProfiler} 更新的{@code AtomicBoolean}。 */
    private static final AtomicBoolean enableDetailProfiler = new AtomicBoolean(false);

    /** 由 {@link #enableSimpleProfiler} 更新的{@code AtomicBoolean}。 */
    private static final AtomicBoolean enableSimpleProfiler = new AtomicBoolean(true);

    /** 由 {@link #getWarnPercent} 查询的{@code AtomicReference<Double>}。 */
    private static final AtomicReference<Double> warnPercent = new AtomicReference<>(0.75);

    /**
     * 将处理委托给下层对象。具体调用 {@code enableSimpleProfiler.set(true)}。
     */
    public static void enableSimpleProfiler() {
        enableSimpleProfiler.set(true);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code enableSimpleProfiler.set(false)}。
     */
    public static void disableSimpleProfiler() {
        enableSimpleProfiler.set(false);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code enableDetailProfiler.set(true)}。
     */
    public static void enableDetailProfiler() {
        enableDetailProfiler.set(true);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code enableDetailProfiler.set(false)}。
     */
    public static void disableDetailProfiler() {
        enableDetailProfiler.set(false);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code enableDetailProfiler.get() && enableSimpleProfiler.get()}。
     *
     * @return 条件是否成立
     */
    public static boolean isEnableDetailProfiler() {
        return enableDetailProfiler.get() && enableSimpleProfiler.get();
    }

    /**
     * 检查当前状态。判定条件为 {@code enableSimpleProfiler.get()}。
     *
     * @return 条件是否成立
     */
    public static boolean isEnableSimpleProfiler() {
        return enableSimpleProfiler.get();
    }

    /**
     * 结果取自 {@code warnPercent.get()}。
     */
    public static double getWarnPercent() {
        return warnPercent.get();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code warnPercent.set(percent)}。
     */
    public static void setWarnPercent(double percent) {
        warnPercent.set(percent);
    }
}
