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
package org.apache.dubbo.common.utils;

/**
 * 框架公共工具使用的枚举。可选值包括 {@code DISABLE}、{@code WARN}、{@code STRICT}。
 */
public enum SerializeCheckStatus {
    /**
     * Disable serialize check for all classes
     */
    DISABLE(0),

    /**
     * Only deny danger classes, warn if other classes are not in allow list
     */
    WARN(1),

    /**
     * Only allow classes in allow list, deny if other classes are not in allow list
     */
    STRICT(2);

    /** 级别。保存 {@link #level} 返回的值。 */
    private final int level;

    /**
     * 构造时保存级别。
     *
     * @param level 级别
     */
    SerializeCheckStatus(int level) {
        this.level = level;
    }

    /**
     * 读取级别。
     */
    public int level() {
        return level;
    }
}
