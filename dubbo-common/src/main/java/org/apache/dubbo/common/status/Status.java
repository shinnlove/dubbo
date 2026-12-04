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
package org.apache.dubbo.common.status;

/**
 * 保存Dubbo 公共组件所需的级别、消息、描述。
 */
public class Status {

    /** 级别。保存 {@link #getLevel} 返回的值。 */
    private final Level level;

    /** 消息。保存 {@link #getMessage} 返回的值。 */
    private final String message;

    /** 描述。保存 {@link #getDescription} 返回的值。 */
    private final String description;

    /**
     * 沿用本类的构造流程，以 {@code level, null, null} 作为委托参数。
     *
     * @param level 级别
     */
    public Status(Level level) {
        this(level, null, null);
    }

    /**
     * 沿用本类的构造流程，以 {@code level, message, null} 作为委托参数。
     *
     * @param level 级别
     * @param message 消息
     */
    public Status(Level level, String message) {
        this(level, message, null);
    }

    /**
     * 构造时保存级别、消息、描述。
     *
     * @param level 级别
     * @param message 消息
     * @param description 描述
     */
    public Status(Level level, String message, String description) {
        this.level = level;
        this.message = message;
        this.description = description;
    }

    /**
     * 读取级别。
     *
     * @return 级别
     */
    public Level getLevel() {
        return level;
    }

    /**
     * 读取消息。
     *
     * @return 消息
     */
    public String getMessage() {
        return message;
    }

    /**
     * 读取描述。
     *
     * @return 描述
     */
    public String getDescription() {
        return description;
    }

    /**
     * Dubbo 公共组件使用的枚举。
     * 可选值包括 {@code OK}、{@code WARN}、{@code ERROR}、{@code UNKNOWN}。
     *
     * Level
     */
    public enum Level {
        /**
         * OK
         */
        OK,

        /**
         * WARN
         */
        WARN,

        /**
         * ERROR
         */
        ERROR,

        /**
         * UNKNOWN
         */
        UNKNOWN
    }
}
