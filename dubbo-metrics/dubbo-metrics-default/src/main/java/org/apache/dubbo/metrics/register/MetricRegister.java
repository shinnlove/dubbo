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
package org.apache.dubbo.metrics.register;

import org.apache.dubbo.metrics.model.sample.MetricSample;

import io.micrometer.core.instrument.Meter;

/**
 * 运行指标采集的接口。调用方可通过 {@code register} 使用这一契约。
 */
public interface MetricRegister<S extends MetricSample, M extends Meter> {

    /**
     * 实现 {@code register} 时以采样样本为输入，返回 {@code M} 类型的结果。
     *
     * @param sample 采样样本
     */
    M register(S sample);
}
