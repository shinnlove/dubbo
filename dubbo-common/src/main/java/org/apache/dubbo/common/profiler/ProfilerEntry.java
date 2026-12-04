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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 保存Dubbo 公共组件所需的{@code sub}、消息、父级。
 */
public class ProfilerEntry {
    /** 保存 {@link #getSub} 返回的值。 */
    private final List<ProfilerEntry> sub = new ArrayList<>(4);

    /** 消息。保存 {@link #getMessage} 返回的值。 */
    private final String message;

    /** 父级。保存 {@link #getParent} 返回的值。 */
    private final ProfilerEntry parent;

    /** 首项。保存 {@link #getFirst} 返回的值。 */
    private final ProfilerEntry first;

    /** 启动时间。保存 {@link #getStartTime} 返回的值。 */
    private final long startTime;

    /** 请求数量。保存 {@link #getRequestCount} 返回的值。 */
    private final AtomicInteger requestCount;

    /** 由 {@link #setEndTime} 更新，{@link #getEndTime} 读取。 */
    private long endTime;

    /**
     * 构造时保存消息。
     *
     * @param message 消息
     */
    public ProfilerEntry(String message) {
        this.message = message;
        this.parent = null;
        this.first = this;
        this.startTime = System.nanoTime();
        this.requestCount = new AtomicInteger(1);
    }

    /**
     * 构造时保存消息、父级、首项。
     *
     * @param message 消息
     * @param parentEntry 父级条目
     * @param firstEntry 首项条目
     */
    public ProfilerEntry(String message, ProfilerEntry parentEntry, ProfilerEntry firstEntry) {
        this.message = message;
        this.parent = parentEntry;
        this.first = firstEntry;
        this.startTime = System.nanoTime();
        this.requestCount = parentEntry.getRequestCount();
    }

    /**
     * 返回字段 {@code sub}。
     */
    public List<ProfilerEntry> getSub() {
        return sub;
    }

    /**
     * 读取消息。
     *
     * @return 消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 读取父级。
     *
     * @return 父级
     */
    public ProfilerEntry getParent() {
        return parent;
    }

    /**
     * 读取首项。
     *
     * @return 首项
     */
    public ProfilerEntry getFirst() {
        return first;
    }

    /**
     * 读取启动时间。
     *
     * @return 启动时间
     */
    public long getStartTime() {
        return startTime;
    }

    /**
     * 将 {@code endTime} 保存到字段 {@code endTime}。
     */
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    /**
     * 返回字段 {@code endTime}。
     */
    public long getEndTime() {
        return endTime;
    }

    /**
     * 读取请求数量。
     *
     * @return 请求数量
     */
    public AtomicInteger getRequestCount() {
        return requestCount;
    }
}
