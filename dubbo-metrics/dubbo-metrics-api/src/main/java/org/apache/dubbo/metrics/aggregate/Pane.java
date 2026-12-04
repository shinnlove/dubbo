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
package org.apache.dubbo.metrics.aggregate;

/**
 * 保存运行指标采集所需的{@code intervalInMs}、{@code startInMs}、{@code endInMs}。
 *
 * The pane represents a window over a period of time.
 *
 * @param <T> The type of value the pane statistics.
 */
public class Pane<T> {

    /**
     * 保存 {@link #getIntervalInMs} 返回的值。
     *
     * Time interval of the pane in milliseconds.
     */
    private final long intervalInMs;

    /**
     * 由 {@link #setStartInMs} 更新，{@link #getStartInMs} 读取。
     *
     * Start timestamp of the pane in milliseconds.
     */
    private volatile long startInMs;

    /**
     * 由 {@link #setStartInMs} 更新，{@link #getEndInMs} 读取。
     *
     * End timestamp of the pane in milliseconds.
     * <p>
     * endInMs = startInMs + intervalInMs
     */
    private volatile long endInMs;

    /**
     * 值。由 {@link #setValue} 更新，{@link #getValue} 读取。
     *
     * Pane statistics value.
     */
    private T value;

    /**
     * 构造时保存{@code intervalInMs}、{@code startInMs}、值。
     *
     * @param intervalInMs interval of the pane in milliseconds.
     * @param startInMs    start timestamp of the pane in milliseconds.
     * @param value        the pane value.
     */
    public Pane(long intervalInMs, long startInMs, T value) {
        this.intervalInMs = intervalInMs;
        this.startInMs = startInMs;
        this.endInMs = this.startInMs + this.intervalInMs;
        this.value = value;
    }

    /**
     * 返回字段 {@code intervalInMs}。
     *
     * Get the interval of the pane in milliseconds.
     *
     * @return the interval of the pane in milliseconds.
     */
    public long getIntervalInMs() {
        return this.intervalInMs;
    }

    /**
     * 返回字段 {@code startInMs}。
     *
     * Get start timestamp of the pane in milliseconds.
     *
     * @return the start timestamp of the pane in milliseconds.
     */
    public long getStartInMs() {
        return this.startInMs;
    }

    /**
     * 返回字段 {@code endInMs}。
     *
     * Get end timestamp of the pane in milliseconds.
     *
     * @return the end timestamp of the pane in milliseconds.
     */
    public long getEndInMs() {
        return this.endInMs;
    }

    /**
     * 读取值。
     *
     * Get the pane statistics value.
     *
     * @return the pane statistics value.
     */
    public T getValue() {
        return this.value;
    }

    /**
     * Set the new start timestamp to the pane, for reset the instance.
     *
     * @param newStartInMs the new start timestamp.
     */
    public void setStartInMs(long newStartInMs) {
        this.startInMs = newStartInMs;
        this.endInMs = this.startInMs + this.intervalInMs;
    }

    /**
     * 将 {@code newData} 保存到字段 {@code value}。
     *
     * Set new value to the pane, for reset the instance.
     *
     * @param newData the new value.
     */
    public void setValue(T newData) {
        this.value = newData;
    }

    /**
     * 检查当前状态。判定条件为 {@code startInMs <= timeMillis && timeMillis < endInMs}。
     *
     * Check whether given timestamp is in current pane.
     *
     * @param timeMillis timestamp in milliseconds.
     * @return true if the given time is in current pane, otherwise false
     */
    public boolean isTimeInWindow(long timeMillis) {
        // [)
        return startInMs <= timeMillis && timeMillis < endInMs;
    }
}
