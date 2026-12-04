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

import java.util.function.Supplier;

/**
 * 框架公共工具中的 {@code Assert}。可从 {@code notNull} 查看具体处理。
 */
public abstract class Assert {

    protected Assert() {}

    /**
     * 对象为空时抛出 {@code IllegalArgumentException}。
     *
     * @param obj 对象
     * @param message 消息
     */
    public static void notNull(Object obj, String message) {
        if (obj == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * 对象为空时抛出 {@code IllegalArgumentException}。
     *
     * @param obj 对象
     * @param args 实参数组
     */
    public static void notNull(Object obj, String format, Object... args) {
        if (obj == null) {
            throw new IllegalArgumentException(String.format(format, args));
        }
    }

    /**
     * {@code StringUtils.isEmpty(str)} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param message 消息
     */
    public static void notEmptyString(String str, String message) {
        if (StringUtils.isEmpty(str)) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void notNull(Object obj, RuntimeException exception) {
        if (obj == null) {
            throw exception;
        }
    }

    /**
     * {@code !condition} 成立时抛出 {@code IllegalArgumentException}。
     *
     * @param message 消息
     */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * {@code !expression} 成立时抛出 {@code IllegalStateException}。
     * 内部调用 {@link #nullSafeGet}。
     */
    public static void assertTrue(boolean expression, Supplier<String> messageSupplier) {
        if (!expression) {
            throw new IllegalStateException(nullSafeGet(messageSupplier));
        }
    }

    /**
     * 返回路径中使用 {@code (messageSupplier != null ? messageSupplier.get() : null)} 作为结果。
     */
    private static String nullSafeGet(Supplier<String> messageSupplier) {
        return (messageSupplier != null ? messageSupplier.get() : null);
    }
}
