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
package org.apache.dubbo.common.compact;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * Dubbo 公共组件中的 {@code Dubbo2ActivateUtils}。可从 {@code loadClass} 查看具体处理。
 */
public class Dubbo2ActivateUtils {
    private static final Class<? extends Annotation> ACTIVATE_CLASS;
    private static final Method GROUP_METHOD;
    private static final Method VALUE_METHOD;
    private static final Method BEFORE_METHOD;
    private static final Method AFTER_METHOD;
    private static final Method ORDER_METHOD;
    private static final Method ON_CLASS_METHOD;

    static {
        ACTIVATE_CLASS = loadClass();
        GROUP_METHOD = loadMethod("group");
        VALUE_METHOD = loadMethod("value");
        BEFORE_METHOD = loadMethod("before");
        AFTER_METHOD = loadMethod("after");
        ORDER_METHOD = loadMethod("order");
        ON_CLASS_METHOD = loadMethod("onClass");
    }

    /**
     * 加载类。相关处理委托给 {@code Class.forName}。
     *
     * @return 对应的 Java 类型
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends Annotation> loadClass() {
        try {
            Class<?> clazz = Class.forName("com.alibaba.dubbo.common.extension.Activate");
            if (clazz.isAnnotation()) {
                return (Class<? extends Annotation>) clazz;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 检查当前状态。判定条件为 {@code ACTIVATE_CLASS != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isActivateLoaded() {
        return ACTIVATE_CLASS != null;
    }

    /**
     * 返回字段 {@code ACTIVATE_CLASS}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<? extends Annotation> getActivateClass() {
        return ACTIVATE_CLASS;
    }

    /**
     * 加载方法。{@code ACTIVATE_CLASS}为空时返回 {@code null}。
     *
     * @param name 名称
     */
    private static Method loadMethod(String name) {
        if (ACTIVATE_CLASS == null) {
            return null;
        }
        try {
            return ACTIVATE_CLASS.getMethod(name);
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 读取分组。分组方法为空时返回 {@code null}。
     *
     * @param annotation 注解
     * @return 分组
     */
    public static String[] getGroup(Annotation annotation) {
        if (GROUP_METHOD == null) {
            return null;
        }
        try {
            Object result = GROUP_METHOD.invoke(annotation);
            if (result instanceof String[]) {
                return (String[]) result;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 读取值。值方法为空时返回 {@code null}。
     *
     * @param annotation 注解
     * @return 值
     */
    public static String[] getValue(Annotation annotation) {
        if (VALUE_METHOD == null) {
            return null;
        }
        try {
            Object result = VALUE_METHOD.invoke(annotation);
            if (result instanceof String[]) {
                return (String[]) result;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * {@code BEFORE_METHOD}为空时返回 {@code null}。通过 {@code BEFORE_METHOD} 委托执行调用。
     *
     * @param annotation 注解
     */
    public static String[] getBefore(Annotation annotation) {
        if (BEFORE_METHOD == null) {
            return null;
        }
        try {
            Object result = BEFORE_METHOD.invoke(annotation);
            if (result instanceof String[]) {
                return (String[]) result;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * {@code AFTER_METHOD}为空时返回 {@code null}。通过 {@code AFTER_METHOD} 委托执行调用。
     *
     * @param annotation 注解
     */
    public static String[] getAfter(Annotation annotation) {
        if (AFTER_METHOD == null) {
            return null;
        }
        try {
            Object result = AFTER_METHOD.invoke(annotation);
            if (result instanceof String[]) {
                return (String[]) result;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 读取顺序。顺序方法为空时返回 {@code 0}。
     *
     * @param annotation 注解
     * @return 顺序
     */
    public static int getOrder(Annotation annotation) {
        if (ORDER_METHOD == null) {
            return 0;
        }
        try {
            Object result = ORDER_METHOD.invoke(annotation);
            if (result instanceof Integer) {
                return (Integer) result;
            } else {
                return 0;
            }
        } catch (Throwable e) {
            return 0;
        }
    }

    /**
     * {@code ON_CLASS_METHOD}为空时返回 {@code null}。
     * 通过 {@code ON_CLASS_METHOD} 委托执行调用。
     *
     * @param annotation 注解
     */
    public static String[] getOnClass(Annotation annotation) {
        if (ON_CLASS_METHOD == null) {
            return null;
        }
        try {
            Object result = ON_CLASS_METHOD.invoke(annotation);
            if (result instanceof String[]) {
                return (String[]) result;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }
}
