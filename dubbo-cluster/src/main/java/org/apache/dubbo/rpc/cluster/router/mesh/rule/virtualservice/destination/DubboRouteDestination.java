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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.destination;

/**
 * 保存服务网格路由规则所需的目的地、权重。
 */
public class DubboRouteDestination {
    /** 目的地。由 {@link #setDestination} 更新，{@link #getDestination} 读取。 */
    private DubboDestination destination;

    /** 权重。由 {@link #setWeight} 更新，{@link #getWeight} 读取。 */
    private int weight;

    /**
     * 读取目的地。
     *
     * @return 目的地
     */
    public DubboDestination getDestination() {
        return destination;
    }

    /**
     * 设置目的地。
     *
     * @param destination 目的地
     */
    public void setDestination(DubboDestination destination) {
        this.destination = destination;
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
}
