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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match;

/**
 * 保存服务网格路由规则所需的启动、{@code end}。
 */
public class DoubleRangeMatch {
    /** 启动。由 {@link #setStart} 更新，{@link #getStart} 读取。 */
    private Double start;

    /** 由 {@link #setEnd} 更新，{@link #getEnd} 读取。 */
    private Double end;

    /**
     * 读取启动。
     *
     * @return 启动
     */
    public Double getStart() {
        return start;
    }

    /**
     * 设置启动。
     *
     * @param start 启动
     */
    public void setStart(Double start) {
        this.start = start;
    }

    /**
     * 返回字段 {@code end}。
     */
    public Double getEnd() {
        return end;
    }

    /**
     * 将 {@code end} 保存到字段 {@code end}。
     */
    public void setEnd(Double end) {
        this.end = end;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code start != null && end != null} 成立时返回 {@code input.compareTo(start) >= 0 && input.compareTo(end) < 0}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(Double input) {
        if (start != null && end != null) {
            return input.compareTo(start) >= 0 && input.compareTo(end) < 0;
        } else if (start != null) {
            return input.compareTo(start) >= 0;
        } else if (end != null) {
            return input.compareTo(end) < 0;
        } else {
            return false;
        }
    }
}
