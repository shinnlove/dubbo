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
package org.apache.dubbo.rpc.cluster.router.condition.config.model;

import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.cluster.router.state.BitList;

/**
 * 保存消费者的候选地址路由所需的权重、候选调用器集合。
 */
public class Destination<T> {
    /** 权重。由 {@link #setWeight} 更新，{@link #getWeight} 读取。 */
    private int weight;

    /** 候选调用器集合。由 {@link #setInvokers} 更新，{@link #getInvokers} 读取。 */
    private BitList<Invoker<T>> invokers;

    /**
     * 构造时保存权重、候选调用器集合。
     *
     * @param weight 权重
     * @param invokers 候选调用器集合
     */
    Destination(int weight, BitList<Invoker<T>> invokers) {
        this.weight = weight;
        this.invokers = invokers;
    }

    /**
     * 读取权重。
     *
     * @return 权重
     */
    public int getWeight() {
        return weight;
    }

    /**
     * 设置权重。
     *
     * @param weight 权重
     */
    public void setWeight(int weight) {
        this.weight = weight;
    }

    /**
     * 读取候选调用器集合。
     *
     * @return 候选调用器集合
     */
    public BitList<Invoker<T>> getInvokers() {
        return invokers;
    }

    /**
     * 设置候选调用器集合。
     *
     * @param invokers 候选调用器集合
     */
    public void setInvokers(BitList<Invoker<T>> invokers) {
        this.invokers = invokers;
    }
}
