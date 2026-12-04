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

import org.apache.dubbo.common.lang.Prioritized;

/**
 * 测试使用的 {@code DefaultCharSequence}，以 {@code CharSequence} 作为协作契约。
 *
 * Default {@link CharSequence}
 *
 * @since 2.7.5
 */
public class DefaultCharSequence implements CharSequence, Prioritized {
    /**
     * 该实现固定返回 {@code 0}。
     */
    @Override
    public int length() {
        return 0;
    }

    /**
     * 该实现固定返回 {@code 0}。
     *
     * @param index 下标
     */
    @Override
    public char charAt(int index) {
        return 0;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param start 启动
     */
    @Override
    public CharSequence subSequence(int start, int end) {
        return null;
    }

    /**
     * 读取优先级。
     *
     * @return 优先级
     */
    @Override
    public int getPriority() {
        return MAX_PRIORITY;
    }
}
