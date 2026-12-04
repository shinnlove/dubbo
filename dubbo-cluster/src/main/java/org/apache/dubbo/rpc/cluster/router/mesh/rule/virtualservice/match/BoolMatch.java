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
 * 保存服务网格路由规则所需的{@code exact}。
 */
public class BoolMatch {
    /** 由 {@link #setExact} 更新，{@link #getExact} 读取。 */
    private Boolean exact;

    /**
     * 返回字段 {@code exact}。
     *
     * @return 布尔结果
     */
    public Boolean getExact() {
        return exact;
    }

    /**
     * 将 {@code exact} 保存到字段 {@code exact}。
     */
    public void setExact(Boolean exact) {
        this.exact = exact;
    }

    /**
     * 判断匹配条件是否成立。{@code exact}有值时返回 {@code input == exact}。
     *
     * @param input 输入
     * @return 条件是否成立
     */
    public boolean isMatch(boolean input) {
        if (exact != null) {
            return input == exact;
        }
        return false;
    }
}
