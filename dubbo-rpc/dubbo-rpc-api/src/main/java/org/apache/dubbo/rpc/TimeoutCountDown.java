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

import java.util.concurrent.TimeUnit;

/**
 * 保存RPC 调用所需的{@code timeoutInMillis}、{@code deadlineInNanos}、{@code expired}。
 */
public final class TimeoutCountDown implements Comparable<TimeoutCountDown> {

    /**
     * 字符串常量，取值为 {@code "dubbo.rpc.call-deadline"}。
     *
     * Local invocation attribute; never serialized as an attachment or reset between attempts.
     */
    public static final String CALL_ATTRIBUTE = "dubbo.rpc.call-deadline";

    /**
     * 新建并返回 {@code TimeoutCountDown}。
     *
     * @param timeout 超时时间
     */
    public static TimeoutCountDown newCountDown(long timeout, TimeUnit unit) {
        return new TimeoutCountDown(timeout, unit);
    }

    /** 保存 {@link #getTimeoutInMilli} 返回的值。 */
    private final long timeoutInMillis;

    private final long deadlineInNanos;
    private volatile boolean expired;

    /**
     * 使用超时时间、{@code unit} 创建 {@code TimeoutCountDown}。
     *
     * @param timeout 超时时间
     */
    private TimeoutCountDown(long timeout, TimeUnit unit) {
        timeoutInMillis = TimeUnit.MILLISECONDS.convert(timeout, unit);
        deadlineInNanos = System.nanoTime() + TimeUnit.NANOSECONDS.convert(timeout, unit);
    }

    /**
     * 返回字段 {@code timeoutInMillis}。
     */
    public long getTimeoutInMilli() {
        return timeoutInMillis;
    }

    public boolean isExpired() {
        if (!expired) {
            if (deadlineInNanos - System.nanoTime() <= 0) {
                expired = true;
            } else {
                return false;
            }
        }
        return true;
    }

    /**
     * 相关处理委托给 {@code unit.convert}。
     */
    public long timeRemaining(TimeUnit unit) {
        final long currentNanos = System.nanoTime();
        if (!expired && deadlineInNanos - currentNanos <= 0) {
            expired = true;
        }
        return unit.convert(deadlineInNanos - currentNanos, TimeUnit.NANOSECONDS);
    }

    /**
     * 内部调用 {@link #isExpired}。
     */
    public long elapsedMillis() {
        if (isExpired()) {
            return timeoutInMillis
                    + TimeUnit.MILLISECONDS.convert(System.nanoTime() - deadlineInNanos, TimeUnit.NANOSECONDS);
        } else {
            return timeoutInMillis
                    - TimeUnit.MILLISECONDS.convert(deadlineInNanos - System.nanoTime(), TimeUnit.NANOSECONDS);
        }
    }

    /**
     * 转换为字符串。内部调用 {@link #timeRemaining}。
     */
    @Override
    public String toString() {
        long timeoutMillis = TimeUnit.MILLISECONDS.convert(deadlineInNanos, TimeUnit.NANOSECONDS);
        long remainingMillis = timeRemaining(TimeUnit.MILLISECONDS);

        StringBuilder buf = new StringBuilder();
        buf.append("Total timeout value - ");
        buf.append(timeoutMillis);
        buf.append(", times remaining - ");
        buf.append(remainingMillis);
        return buf.toString();
    }

    /**
     * 按本类型的自然顺序与另一对象比较。{@code delta < 0} 成立时返回 {@code -1}。
     */
    @Override
    public int compareTo(TimeoutCountDown another) {
        long delta = this.deadlineInNanos - another.deadlineInNanos;
        if (delta < 0) {
            return -1;
        } else if (delta > 0) {
            return 1;
        }
        return 0;
    }
}
