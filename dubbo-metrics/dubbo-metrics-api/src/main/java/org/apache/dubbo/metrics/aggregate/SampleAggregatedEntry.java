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
 * 保存运行指标采集所需的数量、最大值、最小值。
 */
public class SampleAggregatedEntry {

    /** 数量。由 {@link #setCount} 更新，{@link #getCount} 读取。 */
    private Long count;

    /** 最大值。由 {@link #setMax} 更新，{@link #getMax} 读取。 */
    private double max;

    /** 最小值。由 {@link #setMin} 更新，{@link #getMin} 读取。 */
    private double min;

    /** 由 {@link #setAvg} 更新，{@link #getAvg} 读取。 */
    private double avg;

    /** 总数。由 {@link #setTotal} 更新，{@link #getTotal} 读取。 */
    private double total;

    /**
     * 读取数量。
     *
     * @return 数量
     */
    public Long getCount() {
        return count;
    }

    /**
     * 设置数量。
     *
     * @param count 数量
     */
    public void setCount(Long count) {
        this.count = count;
    }

    /**
     * 读取最大值。
     *
     * @return 最大值
     */
    public double getMax() {
        return max;
    }

    /**
     * 设置最大值。
     *
     * @param max 最大值
     */
    public void setMax(double max) {
        this.max = max;
    }

    /**
     * 读取最小值。
     *
     * @return 最小值
     */
    public double getMin() {
        return min;
    }

    /**
     * 设置最小值。
     *
     * @param min 最小值
     */
    public void setMin(double min) {
        this.min = min;
    }

    /**
     * 返回字段 {@code avg}。
     */
    public double getAvg() {
        return avg;
    }

    /**
     * 将 {@code avg} 保存到字段 {@code avg}。
     */
    public void setAvg(double avg) {
        this.avg = avg;
    }

    /**
     * 读取总数。
     *
     * @return 总数
     */
    public double getTotal() {
        return total;
    }

    /**
     * 设置总数。
     *
     * @param total 总数
     */
    public void setTotal(double total) {
        this.total = total;
    }
}
