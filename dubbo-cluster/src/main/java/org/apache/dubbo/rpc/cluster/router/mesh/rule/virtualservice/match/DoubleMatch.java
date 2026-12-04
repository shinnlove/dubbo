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
 * 保存服务网格路由规则所需的{@code exact}、{@code range}、{@code mod}。
 */
public class DoubleMatch {
    /** 由 {@link #setExact} 更新，{@link #getExact} 读取。 */
    private Double exact;

    /** 由 {@link #setRange} 更新，{@link #getRange} 读取。 */
    private DoubleRangeMatch range;

    /** 由 {@link #setMod} 更新，{@link #getMod} 读取。 */
    private Double mod;

    /**
     * 返回字段 {@code exact}。
     */
    public Double getExact() {
        return exact;
    }

    /**
     * 将 {@code exact} 保存到字段 {@code exact}。
     */
    public void setExact(Double exact) {
        this.exact = exact;
    }

    /**
     * 返回字段 {@code range}。
     */
    public DoubleRangeMatch getRange() {
        return range;
    }

    /**
     * 将 {@code range} 保存到字段 {@code range}。
     */
    public void setRange(DoubleRangeMatch range) {
        this.range = range;
    }

    /**
     * 返回字段 {@code mod}。
     */
    public Double getMod() {
        return mod;
    }

    /**
     * 将 {@code mod} 保存到字段 {@code mod}。
     */
    public void setMod(Double mod) {
        this.mod = mod;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code exact != null && mod == null} 成立时返回 {@code input.equals(exact)}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(Double input) {
        if (exact != null && mod == null) {
            return input.equals(exact);
        } else if (range != null) {
            return range.isMatch(input);
        } else if (exact != null) {
            Double result = input % mod;
            return result.equals(exact);
        }

        return false;
    }
}
