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
package org.apache.dubbo.config.nested;

import java.io.Serializable;

/**
 * Dubbo 配置中的 {@code SamplingConfig}。承接 {@code Serializable} 的约定。
 *
 * Configuration for the sampling.
 */
public class SamplingConfig implements Serializable {

    /** Java 序列化使用的类版本标识。 */
    private static final long serialVersionUID = -7456034528275916549L;

    /**
     * 由 {@link #setProbability} 更新，{@link #getProbability} 读取。
     *
     * Probability in the range from 0.0 to 1.0 that a trace will be sampled.
     */
    private float probability = 0.10f;

    public SamplingConfig() {}

    /**
     * 构造时保存{@code probability}。
     */
    public SamplingConfig(float probability) {
        this.probability = probability;
    }

    /**
     * 返回字段 {@code probability}。
     */
    public float getProbability() {
        return this.probability;
    }

    /**
     * 将 {@code probability} 保存到字段 {@code probability}。
     */
    public void setProbability(float probability) {
        this.probability = probability;
    }
}
