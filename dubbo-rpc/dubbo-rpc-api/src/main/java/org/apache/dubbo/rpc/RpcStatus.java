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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.ConcurrentHashMapUtils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 保存RPC 调用所需的多个值、活跃状态、总数。
 *
 * URL statistics. (API, Cached, ThreadSafe)
 *
 * @see org.apache.dubbo.rpc.filter.ActiveLimitFilter
 * @see org.apache.dubbo.rpc.filter.ExecuteLimitFilter
 * @see org.apache.dubbo.rpc.cluster.loadbalance.LeastActiveLoadBalance
 */
public class RpcStatus {

    private static final ConcurrentMap<String, RpcStatus> SERVICE_STATISTICS = new ConcurrentHashMap<>();

    private static final ConcurrentMap<String, ConcurrentMap<String, RpcStatus>> METHOD_STATISTICS =
            new ConcurrentHashMap<>();

    /** 多个值的索引，映射类型为 {@code ConcurrentMap<String, Object>}。 */
    private final ConcurrentMap<String, Object> values = new ConcurrentHashMap<>();

    /** 活跃状态。 */
    private final AtomicInteger active = new AtomicInteger();

    /** 总数。 */
    private final AtomicLong total = new AtomicLong();

    /** 失败。 */
    private final AtomicInteger failed = new AtomicInteger();

    /** 由 {@link #getTotalElapsed} 查询的{@code AtomicLong}。 */
    private final AtomicLong totalElapsed = new AtomicLong();

    /** 由 {@link #getFailedElapsed} 查询的{@code AtomicLong}。 */
    private final AtomicLong failedElapsed = new AtomicLong();

    /** 由 {@link #getMaxElapsed} 查询的{@code AtomicLong}。 */
    private final AtomicLong maxElapsed = new AtomicLong();

    /** 由 {@link #getFailedMaxElapsed} 查询的{@code AtomicLong}。 */
    private final AtomicLong failedMaxElapsed = new AtomicLong();

    /** 由 {@link #getSucceededMaxElapsed} 查询的{@code AtomicLong}。 */
    private final AtomicLong succeededMaxElapsed = new AtomicLong();

    private RpcStatus() {}

    /**
     * 读取状态。相关处理委托给 {@code url.toIdentityString}。
     *
     * @param url
     * @return status
     */
    public static RpcStatus getStatus(URL url) {
        String uri = url.toIdentityString();
        return ConcurrentHashMapUtils.computeIfAbsent(SERVICE_STATISTICS, uri, key -> new RpcStatus());
    }

    /**
     * 移除状态。通过 {@code SERVICE_STATISTICS} 移除相应条目。
     *
     * @param url
     */
    public static void removeStatus(URL url) {
        String uri = url.toIdentityString();
        SERVICE_STATISTICS.remove(uri);
    }

    /**
     * 读取状态。相关处理委托给 {@code url.toIdentityString}。
     *
     * @param url
     * @param methodName
     * @return status
     */
    public static RpcStatus getStatus(URL url, String methodName) {
        String uri = url.toIdentityString();
        ConcurrentMap<String, RpcStatus> map =
                ConcurrentHashMapUtils.computeIfAbsent(METHOD_STATISTICS, uri, k -> new ConcurrentHashMap<>());
        return ConcurrentHashMapUtils.computeIfAbsent(map, methodName, k -> new RpcStatus());
    }

    /**
     * 移除状态。通过 {@code map} 移除相应条目。
     *
     * @param url
     * @param methodName 方法名
     */
    public static void removeStatus(URL url, String methodName) {
        String uri = url.toIdentityString();
        ConcurrentMap<String, RpcStatus> map = METHOD_STATISTICS.get(uri);
        if (map != null) {
            map.remove(methodName);
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code beginCount(url, methodName, Integer.MAX_VALUE)}。
     *
     * @param url 本次操作使用的 URL
     * @param methodName 方法名
     */
    public static void beginCount(URL url, String methodName) {
        beginCount(url, methodName, Integer.MAX_VALUE);
    }

    /**
     * {@code methodStatus.active.get() == Integer.MAX_VALUE} 成立时返回 {@code false}。
     * 其中读取状态的步骤交给 {@code getStatus}。
     *
     * @param url
     * @param methodName 方法名
     * @param max 最大值
     * @return 条件是否成立
     */
    public static boolean beginCount(URL url, String methodName, int max) {
        max = (max <= 0) ? Integer.MAX_VALUE : max;
        RpcStatus appStatus = getStatus(url);
        RpcStatus methodStatus = getStatus(url, methodName);
        if (methodStatus.active.get() == Integer.MAX_VALUE) {
            return false;
        }
        for (int i; ; ) {
            i = methodStatus.active.get();

            if (i == Integer.MAX_VALUE || i + 1 > max) {
                return false;
            }

            if (methodStatus.active.compareAndSet(i, i + 1)) {
                break;
            }
        }

        appStatus.active.incrementAndGet();

        return true;
    }

    /**
     * 其中读取状态的步骤交给 {@code getStatus}。
     *
     * @param url
     * @param elapsed
     * @param succeeded
     * @param methodName 方法名
     */
    public static void endCount(URL url, String methodName, long elapsed, boolean succeeded) {
        endCount(getStatus(url), elapsed, succeeded);
        endCount(getStatus(url, methodName), elapsed, succeeded);
    }

    /**
     * 相关处理委托给 {@code status.totalElapsed.addAndGet}。
     *
     * @param status 状态
     */
    private static void endCount(RpcStatus status, long elapsed, boolean succeeded) {
        status.active.decrementAndGet();
        status.total.incrementAndGet();
        status.totalElapsed.addAndGet(elapsed);

        if (status.maxElapsed.get() < elapsed) {
            status.maxElapsed.set(elapsed);
        }

        if (succeeded) {
            if (status.succeededMaxElapsed.get() < elapsed) {
                status.succeededMaxElapsed.set(elapsed);
            }

        } else {
            status.failed.incrementAndGet();
            status.failedElapsed.addAndGet(elapsed);
            if (status.failedMaxElapsed.get() < elapsed) {
                status.failedMaxElapsed.set(elapsed);
            }
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code values.put(key, value)}。
     *
     * set value.
     *
     * @param key
     * @param value
     */
    public void set(String key, Object value) {
        values.put(key, value);
    }

    /**
     * 结果取自 {@code values.get(key)}。
     *
     * get value.
     *
     * @param key
     * @return value
     */
    public Object get(String key) {
        return values.get(key);
    }

    /**
     * 读取活跃状态。结果取自 {@code active.get()}。
     *
     * get active.
     *
     * @return active
     */
    public int getActive() {
        return active.get();
    }

    /**
     * 读取总数。结果取自 {@code total.longValue()}。
     *
     * get total.
     *
     * @return total
     */
    public long getTotal() {
        return total.longValue();
    }

    /**
     * 结果取自 {@code totalElapsed.get()}。
     *
     * get total elapsed.
     *
     * @return total elapsed
     */
    public long getTotalElapsed() {
        return totalElapsed.get();
    }

    /**
     * {@code total == 0} 成立时返回 {@code 0}。其中读取总数的步骤交给 {@link #getTotal}。
     *
     * get average elapsed.
     *
     * @return average elapsed
     */
    public long getAverageElapsed() {
        long total = getTotal();
        if (total == 0) {
            return 0;
        }
        return getTotalElapsed() / total;
    }

    /**
     * 结果取自 {@code maxElapsed.get()}。
     *
     * get max elapsed.
     *
     * @return max elapsed
     */
    public long getMaxElapsed() {
        return maxElapsed.get();
    }

    /**
     * 读取失败。结果取自 {@code failed.get()}。
     *
     * get failed.
     *
     * @return failed
     */
    public int getFailed() {
        return failed.get();
    }

    /**
     * 结果取自 {@code failedElapsed.get()}。
     *
     * get failed elapsed.
     *
     * @return failed elapsed
     */
    public long getFailedElapsed() {
        return failedElapsed.get();
    }

    /**
     * {@code failed == 0} 成立时返回 {@code 0}。其中读取失败的步骤交给 {@link #getFailed}。
     *
     * get failed average elapsed.
     *
     * @return failed average elapsed
     */
    public long getFailedAverageElapsed() {
        long failed = getFailed();
        if (failed == 0) {
            return 0;
        }
        return getFailedElapsed() / failed;
    }

    /**
     * 结果取自 {@code failedMaxElapsed.get()}。
     *
     * get failed max elapsed.
     *
     * @return failed max elapsed
     */
    public long getFailedMaxElapsed() {
        return failedMaxElapsed.get();
    }

    /**
     * 结果取自 {@code getTotal() - getFailed()}。
     *
     * get succeeded.
     *
     * @return succeeded
     */
    public long getSucceeded() {
        return getTotal() - getFailed();
    }

    /**
     * 结果取自 {@code getTotalElapsed() - getFailedElapsed()}。
     *
     * get succeeded elapsed.
     *
     * @return succeeded elapsed
     */
    public long getSucceededElapsed() {
        return getTotalElapsed() - getFailedElapsed();
    }

    /**
     * {@code succeeded == 0} 成立时返回 {@code 0}。内部调用 {@link #getSucceeded}。
     *
     * get succeeded average elapsed.
     *
     * @return succeeded average elapsed
     */
    public long getSucceededAverageElapsed() {
        long succeeded = getSucceeded();
        if (succeeded == 0) {
            return 0;
        }
        return getSucceededElapsed() / succeeded;
    }

    /**
     * 结果取自 {@code succeededMaxElapsed.get()}。
     *
     * get succeeded max elapsed.
     *
     * @return succeeded max elapsed.
     */
    public long getSucceededMaxElapsed() {
        return succeededMaxElapsed.get();
    }

    /**
     * {@code getTotalElapsed() >= 1000L} 成立时返回 {@code getTotal() / (getTotalElapsed() / 1000L)}。
     * 内部调用 {@link #getTotalElapsed}。
     *
     * Calculate average TPS (Transaction per second).
     *
     * @return tps
     */
    public long getAverageTps() {
        if (getTotalElapsed() >= 1000L) {
            return getTotal() / (getTotalElapsed() / 1000L);
        }
        return getTotal();
    }
}
