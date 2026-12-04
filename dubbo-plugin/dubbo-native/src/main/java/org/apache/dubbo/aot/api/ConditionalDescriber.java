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
package org.apache.dubbo.aot.api;

/**
 * 预编译元数据的接口。调用方可通过 {@code getReachableType} 使用这一契约。
 *
 * A describer that describes the conditions for the configuration to take effect.
 */
public interface ConditionalDescriber {

    /**
     * 实现 {@code getReachableType} 时返回 {@code String} 类型的结果。
     */
    String getReachableType();
}
