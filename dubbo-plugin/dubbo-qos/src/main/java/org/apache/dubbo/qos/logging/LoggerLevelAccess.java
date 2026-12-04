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
package org.apache.dubbo.qos.logging;

/**
 * QoS 管理命令的接口。调用方可通过 {@code backend} 使用这一契约。
 *
 * Optional control-plane capability; no change to the LoggerAdapter SPI or logging hot path.
 */
interface LoggerLevelAccess {
    /**
     * 实现 {@code backend} 时返回 {@code String} 类型的结果。
     */
    String backend();

    /**
     * 实现 {@code originalConfiguredLevel} 时返回 {@code String} 类型的结果。
     */
    String originalConfiguredLevel();

    /**
     * 实现 {@code configuredLevel} 时返回 {@code String} 类型的结果。
     */
    String configuredLevel() throws Exception;

    /**
     * 实现 {@code effectiveLevel} 时返回 {@code String} 类型的结果。
     */
    String effectiveLevel() throws Exception;

    /**
     * 判断当前条件是否成立。
     *
     * Must check the original adapter/context/configuration before any mutation or restoration.
     *
     * @return 条件是否成立
     */
    boolean isCurrent() throws Exception;

    /**
     * 设置级别。
     *
     * @param level 级别
     */
    void setLevel(String level) throws Exception;

    /** Restores the explicit level, including the original absence of an explicit setting. */
    void restore() throws Exception;

    /**
     * QoS 管理命令的接口。实现者通过 {@code resolve} 参与处理。
     */
    interface Resolver {
        /**
         * 实现 {@code resolve} 时以名称为输入，返回 {@code LoggerLevelAccess} 类型的结果。
         *
         * @param name 名称
         */
        LoggerLevelAccess resolve(String name) throws Exception;
    }
}
