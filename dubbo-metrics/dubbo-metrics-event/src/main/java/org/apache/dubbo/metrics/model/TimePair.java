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

/**
 * 保存运行指标采集所需的{@code begin}、{@code end}。相关操作从 {@code start} 进入。
 */
public class TimePair {

    private final long begin;

    /** 由 {@link #end} 更新的状态。 */
    private long end;

    /** 空值。保存 {@link #empty} 返回的值。 */
    private static final TimePair empty = new TimePair(0L);

    /**
     * 构造时保存{@code begin}。
     *
     * @param currentTimeMillis 当前时间毫秒
     */
    public TimePair(long currentTimeMillis) {
        this.begin = currentTimeMillis;
    }

    /**
     * 新建并返回 {@code TimePair}。
     */
    public static TimePair start() {
        return new TimePair(System.currentTimeMillis());
    }

    /**
     * 将 {@code System.currentTimeMillis()} 保存到字段 {@code end}。
     */
    public void end() {
        this.end = System.currentTimeMillis();
    }

    /**
     * 返回路径中使用 {@code end - begin} 作为结果。
     */
    public long calc() {
        return end - begin;
    }

    /**
     * 读取空值。
     */
    public static TimePair empty() {
        return empty;
    }
}
