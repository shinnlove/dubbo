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

import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 保存RPC 调用所需的{@code metricsStatistics}、当前提供者时间、{@code providerCPULoad}。
 *
 * adaptive Metrics statistics.
 */
public class AdaptiveMetrics {

    /** {@code metricsStatistics}的索引，映射类型为 {@code ConcurrentMap<String, AdaptiveMetrics>}。 */
    private final ConcurrentMap<String, AdaptiveMetrics> metricsStatistics = new ConcurrentHashMap<>();

    /** 当前提供者时间。 */
    private long currentProviderTime = 0;

    private double providerCPULoad = 0;
    private long lastLatency = 0;

    /** 当前时间。 */
    private long currentTime = 0;

    // Allow some time disorder
    private long pickTime = System.currentTimeMillis();

    private double beta = 0.5;

    /** 消费者请求。 */
    private final AtomicLong consumerReq = new AtomicLong();

    /** 消费者成功。 */
    private final AtomicLong consumerSuccess = new AtomicLong();

    /** 错误请求。 */
    private final AtomicLong errorReq = new AtomicLong();

    private double ewma = 0;

    /**
     * 读取负载。
     * {@code System.currentTimeMillis() - metrics.pickTime > timeout * 2} 成立时返回 {@code 0}。
     *
     * @param idKey 标识键
     * @param weight 权重
     * @param timeout 超时时间
     * @return 负载
     */
    public double getLoad(String idKey, int weight, int timeout) {
        AdaptiveMetrics metrics = getStatus(idKey);

        // If the time more than 2 times, mandatory selected
        if (System.currentTimeMillis() - metrics.pickTime > timeout * 2) {
            return 0;
        }

        if (metrics.currentTime > 0) {
            long multiple = (System.currentTimeMillis() - metrics.currentTime) / timeout + 1;
            if (multiple > 0) {
                if (metrics.currentProviderTime == metrics.currentTime) {
                    // penalty value
                    metrics.lastLatency = timeout * 2L;
                } else {
                    metrics.lastLatency = metrics.lastLatency >> multiple;
                }
                metrics.ewma = metrics.beta * metrics.ewma + (1 - metrics.beta) * metrics.lastLatency;
                metrics.currentTime = System.currentTimeMillis();
            }
        }

        long inflight = metrics.consumerReq.get() - metrics.consumerSuccess.get() - metrics.errorReq.get();
        return metrics.providerCPULoad
                * (Math.sqrt(metrics.ewma) + 1)
                * (inflight + 1)
                / ((((double) metrics.consumerSuccess.get() / (double) (metrics.consumerReq.get() + 1)) * weight) + 1);
    }

    /**
     * 读取状态。相关处理委托给 {@code ConcurrentHashMapUtils.computeIfAbsent}。
     *
     * @param idKey 标识键
     * @return 状态
     */
    public AdaptiveMetrics getStatus(String idKey) {
        return ConcurrentHashMapUtils.computeIfAbsent(metricsStatistics, idKey, k -> new AdaptiveMetrics());
    }

    /**
     * 添加消费者请求。其中读取状态的步骤交给 {@link #getStatus}。
     *
     * @param idKey 标识键
     */
    public void addConsumerReq(String idKey) {
        AdaptiveMetrics metrics = getStatus(idKey);
        metrics.consumerReq.incrementAndGet();
    }

    /**
     * 添加消费者成功。其中读取状态的步骤交给 {@link #getStatus}。
     *
     * @param idKey 标识键
     */
    public void addConsumerSuccess(String idKey) {
        AdaptiveMetrics metrics = getStatus(idKey);
        metrics.consumerSuccess.incrementAndGet();
    }

    /**
     * 添加错误请求。其中读取状态的步骤交给 {@link #getStatus}。
     *
     * @param idKey 标识键
     */
    public void addErrorReq(String idKey) {
        AdaptiveMetrics metrics = getStatus(idKey);
        metrics.errorReq.incrementAndGet();
    }

    /**
     * 其中读取状态的步骤交给 {@link #getStatus}。
     *
     * @param idKey 标识键
     * @param time 时间
     */
    public void setPickTime(String idKey, long time) {
        AdaptiveMetrics metrics = getStatus(idKey);
        metrics.pickTime = time;
    }

    /**
     * 设置提供者指标。{@code metrics.currentProviderTime > serviceTime} 成立时直接结束处理。
     *
     * @param idKey 标识键
     * @param metricsMap 指标映射表
     */
    public void setProviderMetrics(String idKey, Map<String, String> metricsMap) {

        AdaptiveMetrics metrics = getStatus(idKey);

        long serviceTime = Long.parseLong(Optional.ofNullable(metricsMap.get("curTime"))
                .filter(v -> StringUtils.isNumeric(v, false))
                .orElse("0"));
        // If server time is less than the current time, discard
        if (metrics.currentProviderTime > serviceTime) {
            return;
        }

        metrics.currentProviderTime = serviceTime;
        metrics.currentTime = serviceTime;
        metrics.providerCPULoad = Double.parseDouble(Optional.ofNullable(metricsMap.get("load"))
                .filter(v -> StringUtils.isNumeric(v, true))
                .orElse("0"));
        metrics.lastLatency = Long.parseLong((Optional.ofNullable(metricsMap.get("rt"))
                .filter(v -> StringUtils.isNumeric(v, false))
                .orElse("0")));

        metrics.beta = 0.5;
        // Vt =  β * Vt-1 + (1 -  β ) * θt
        metrics.ewma = metrics.beta * metrics.ewma + (1 - metrics.beta) * metrics.lastLatency;
    }
}
