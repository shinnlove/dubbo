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
package org.apache.dubbo.metrics.model;

import org.apache.dubbo.common.utils.ConfigUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;

import static org.apache.dubbo.common.constants.MetricsConstants.TAG_APPLICATION_NAME;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_HOSTNAME;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_IP;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_PID;
import static org.apache.dubbo.common.constants.MetricsConstants.TAG_THREAD_NAME;
import static org.apache.dubbo.common.utils.NetUtils.getLocalHost;
import static org.apache.dubbo.common.utils.NetUtils.getLocalHostName;

/**
 * 运行指标采集中的 {@code ThreadPoolMetric}。
 * 承接 {@link org.apache.dubbo.metrics.model.Metric} 的约定。
 */
public class ThreadPoolMetric implements Metric {

    /** 应用名称。由 {@link #setApplicationName} 更新，{@link #getApplicationName} 读取。 */
    private String applicationName;

    /** 线程池名称。由 {@link #setThreadPoolName} 更新，{@link #getThreadPoolName} 读取。 */
    private String threadPoolName;

    /** 线程池执行器。由 {@link #setThreadPoolExecutor} 更新，{@link #getThreadPoolExecutor} 读取。 */
    private ThreadPoolExecutor threadPoolExecutor;

    /**
     * 构造时保存应用名称、线程池执行器、线程池名称。
     *
     * @param applicationName 应用名称
     * @param threadPoolName 线程池名称
     * @param threadPoolExecutor 线程池执行器
     */
    public ThreadPoolMetric(String applicationName, String threadPoolName, ThreadPoolExecutor threadPoolExecutor) {
        this.applicationName = applicationName;
        this.threadPoolExecutor = threadPoolExecutor;
        this.threadPoolName = threadPoolName;
    }

    /**
     * 读取线程池名称。
     *
     * @return 线程池名称
     */
    public String getThreadPoolName() {
        return threadPoolName;
    }

    /**
     * 设置线程池名称。
     *
     * @param threadPoolName 线程池名称
     */
    public void setThreadPoolName(String threadPoolName) {
        this.threadPoolName = threadPoolName;
    }

    /**
     * 读取线程池执行器。
     *
     * @return 线程池执行器
     */
    public ThreadPoolExecutor getThreadPoolExecutor() {
        return threadPoolExecutor;
    }

    /**
     * 设置线程池执行器。
     *
     * @param threadPoolExecutor 线程池执行器
     */
    public void setThreadPoolExecutor(ThreadPoolExecutor threadPoolExecutor) {
        this.threadPoolExecutor = threadPoolExecutor;
    }

    /**
     * 读取应用名称。
     *
     * @return 应用名称
     */
    public String getApplicationName() {
        return applicationName;
    }

    /**
     * 设置应用名称。
     *
     * @param applicationName 应用名称
     */
    public void setApplicationName(String applicationName) {
        this.applicationName = applicationName;
    }

    /**
     * 按本类型的相等规则比较两个对象。{@code this == o} 成立时返回 {@code true}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ThreadPoolMetric that = (ThreadPoolMetric) o;
        return Objects.equals(applicationName, that.applicationName)
                && Objects.equals(threadPoolName, that.threadPoolName);
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(applicationName, threadPoolName)}。
     */
    @Override
    public int hashCode() {
        return Objects.hash(applicationName, threadPoolName);
    }

    /**
     * 读取标签集合。通过 {@code tags} 记录键值映射。
     *
     * @see org.apache.dubbo.metrics.model.Metric#getTags
     */
    @Override
    public Map<String, String> getTags() {
        Map<String, String> tags = new HashMap<>();
        tags.put(TAG_IP, getLocalHost());
        tags.put(TAG_PID, ConfigUtils.getPid() + "");
        tags.put(TAG_HOSTNAME, getLocalHostName());
        tags.put(TAG_APPLICATION_NAME, applicationName);
        tags.put(TAG_THREAD_NAME, threadPoolName);
        return tags;
    }

    /**
     * 结果取自 {@code threadPoolExecutor.getCorePoolSize()}。
     */
    public double getCorePoolSize() {
        return threadPoolExecutor.getCorePoolSize();
    }

    /**
     * 结果取自 {@code threadPoolExecutor.getLargestPoolSize()}。
     */
    public double getLargestPoolSize() {
        return threadPoolExecutor.getLargestPoolSize();
    }

    /**
     * 结果取自 {@code threadPoolExecutor.getMaximumPoolSize()}。
     */
    public double getMaximumPoolSize() {
        return threadPoolExecutor.getMaximumPoolSize();
    }

    /**
     * 读取活跃状态数量。结果取自 {@code threadPoolExecutor.getActiveCount()}。
     *
     * @return 活跃状态数量
     */
    public double getActiveCount() {
        return threadPoolExecutor.getActiveCount();
    }

    /**
     * 读取池大小。结果取自 {@code threadPoolExecutor.getPoolSize()}。
     *
     * @return 池大小
     */
    public double getPoolSize() {
        return threadPoolExecutor.getPoolSize();
    }

    /**
     * 读取队列大小。结果取自 {@code threadPoolExecutor.getQueue().size()}。
     *
     * @return 队列大小
     */
    public double getQueueSize() {
        return threadPoolExecutor.getQueue().size();
    }
}
