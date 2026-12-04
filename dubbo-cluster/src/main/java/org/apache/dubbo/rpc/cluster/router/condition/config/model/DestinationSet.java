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

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 保存消费者的候选地址路由所需的{@code destinations}、{@code weightSum}、{@code random}。
 */
public class DestinationSet<T> {
    /** 保存 {@link #getDestinations} 返回的值。 */
    private final List<Destination<T>> destinations;

    /** 由 {@link #setWeightSum} 更新，{@link #getWeightSum} 读取。 */
    private long weightSum;

    /** 保存 {@link #getRandom} 返回的值。 */
    private final ThreadLocalRandom random;

    /**
     * 初始化 {@code DestinationSet}。相关处理委托给 {@code ThreadLocalRandom.current}。
     */
    public DestinationSet() {
        this.destinations = new ArrayList<>();
        this.weightSum = 0;
        this.random = ThreadLocalRandom.current();
    }

    /**
     * 添加目的地。通过 {@code destinations} 追加条目。
     *
     * @param weight 权重
     * @param invokers 候选调用器集合
     */
    public void addDestination(int weight, BitList<Invoker<T>> invokers) {
        destinations.add(new Destination(weight, invokers));
        weightSum += weight;
    }

    /**
     * {@code destinations.size() == 1} 成立时返回 {@code destinations.get(0).getInvokers()}。
     * 相关处理委托给 {@code random.nextLong}。
     */
    public BitList<Invoker<T>> randDestination() {
        if (destinations.size() == 1) {
            return destinations.get(0).getInvokers();
        }

        long sum = random.nextLong(weightSum);
        for (Destination destination : destinations) {
            sum -= destination.getWeight();
            if (sum <= 0) {
                return destination.getInvokers();
            }
        }
        return BitList.emptyList();
    }

    /**
     * 返回字段 {@code destinations}。
     */
    public List<Destination<T>> getDestinations() {
        return destinations;
    }

    /**
     * 返回字段 {@code weightSum}。
     */
    public long getWeightSum() {
        return weightSum;
    }

    /**
     * 将 {@code weightSum} 保存到字段 {@code weightSum}。
     */
    public void setWeightSum(long weightSum) {
        this.weightSum = weightSum;
    }

    /**
     * 返回字段 {@code random}。
     */
    public Random getRandom() {
        return random;
    }
}
