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
package org.apache.dubbo.rpc.filter.tps;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 保存RPC 调用过滤所需的名称、{@code lastResetTime}、间隔。
 *
 * Judge whether a particular invocation of service provider method should be allowed within a configured time interval.
 * As a state it contain name of key ( e.g. method), last invocation time, interval and rate count.
 */
class StatItem {

    /** 名称。 */
    private final String name;

    /** 由 {@link #isAllowable} 查询的{@code AtomicLong}。 */
    private final AtomicLong lastResetTime;

    /** 间隔。保存 {@link #getInterval} 返回的值。 */
    private final long interval;

    /** 令牌。 */
    private final AtomicInteger token;

    /** 保存 {@link #getRate} 返回的值。 */
    private final int rate;

    /**
     * 构造时保存名称、{@code rate}、间隔。
     *
     * @param name 名称
     * @param interval 间隔
     */
    StatItem(String name, int rate, long interval) {
        this.name = name;
        this.rate = rate;
        this.interval = interval;
        this.lastResetTime = new AtomicLong(System.currentTimeMillis());
        this.token = new AtomicInteger(rate);
    }

    /**
     * 相关处理委托给 {@code token.set}。
     *
     * @return 条件是否成立
     */
    public boolean isAllowable() {
        long now = System.currentTimeMillis();
        if (now > lastResetTime.get() + interval) {
            token.set(rate);
            lastResetTime.set(now);
        }

        return token.decrementAndGet() >= 0;
    }

    /**
     * 读取间隔。
     *
     * @return 间隔
     */
    public long getInterval() {
        return interval;
    }

    /**
     * 返回字段 {@code rate}。
     */
    public int getRate() {
        return rate;
    }

    /**
     * 结果取自 {@code lastResetTime.get()}。
     */
    long getLastResetTime() {
        return lastResetTime.get();
    }

    /**
     * 读取令牌。结果取自 {@code token.get()}。
     *
     * @return 令牌
     */
    int getToken() {
        return token.get();
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "StatItem " + "[name=" + name + ", " + "rate = " + rate + ", " + "interval = " + interval + ']';
    }
}
