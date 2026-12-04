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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.destination.loadbalance;

/**
 * 保存服务网格路由规则所需的简单、{@code consistentHash}。
 */
public class LoadBalancerSettings {
    /** 简单。由 {@link #setSimple} 更新，{@link #getSimple} 读取。 */
    private SimpleLB simple;

    /** 由 {@link #setConsistentHash} 更新，{@link #getConsistentHash} 读取。 */
    private ConsistentHashLB consistentHash;

    /**
     * 读取简单。
     *
     * @return 简单
     */
    public SimpleLB getSimple() {
        return simple;
    }

    /**
     * 设置简单。
     *
     * @param simple 简单
     */
    public void setSimple(SimpleLB simple) {
        this.simple = simple;
    }

    /**
     * 返回字段 {@code consistentHash}。
     */
    public ConsistentHashLB getConsistentHash() {
        return consistentHash;
    }

    /**
     * 将 {@code consistentHash} 保存到字段 {@code consistentHash}。
     */
    public void setConsistentHash(ConsistentHashLB consistentHash) {
        this.consistentHash = consistentHash;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "LoadBalancerSettings{" + "simple=" + simple + ", consistentHash=" + consistentHash + '}';
    }
}
