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

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;

import java.lang.annotation.Annotation;

/**
 * Dubbo 公共组件中的 {@code Dubbo2CompactUtils}。可从 {@code loadClass} 查看具体处理。
 */
public class Dubbo2CompactUtils {
    /** 启用标志。保存 {@link #isEnabled} 返回的值。 */
    private static volatile boolean enabled = true;

    private static final Class<? extends Annotation> REFERENCE_CLASS;
    private static final Class<? extends Annotation> SERVICE_CLASS;
    private static final Class<?> ECHO_SERVICE_CLASS;
    private static final Class<?> GENERIC_SERVICE_CLASS;

    static {
        initEnabled();
        REFERENCE_CLASS = loadAnnotation("com.alibaba.dubbo.config.annotation.Reference");
        SERVICE_CLASS = loadAnnotation("com.alibaba.dubbo.config.annotation.Service");
        ECHO_SERVICE_CLASS = loadClass("com.alibaba.dubbo.rpc.service.EchoService");
        GENERIC_SERVICE_CLASS = loadClass("com.alibaba.dubbo.rpc.service.GenericService");
    }

    /**
     * 初始化启用标志。相关处理委托给 {@code SystemPropertyConfigUtils.getSystemProperty}。
     */
    private static void initEnabled() {
        try {
            String fromProp =
                    SystemPropertyConfigUtils.getSystemProperty(CommonConstants.DubboProperty.DUBBO2_COMPACT_ENABLE);
            if (StringUtils.isNotEmpty(fromProp)) {
                enabled = Boolean.parseBoolean(fromProp);
                return;
            }
            String fromEnv = System.getenv(CommonConstants.DubboProperty.DUBBO2_COMPACT_ENABLE);
            if (StringUtils.isNotEmpty(fromEnv)) {
                enabled = Boolean.parseBoolean(fromEnv);
                return;
            }
            fromEnv = System.getenv(StringUtils.toOSStyleKey(CommonConstants.DubboProperty.DUBBO2_COMPACT_ENABLE));
            enabled = !StringUtils.isNotEmpty(fromEnv) || Boolean.parseBoolean(fromEnv);
        } catch (Throwable t) {
            enabled = true;
        }
    }

    /**
     * 读取启用标志。
     *
     * @return 条件是否成立
     */
    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * 设置启用标志。
     *
     * @param enabled 启用标志
     */
    public static void setEnabled(boolean enabled) {
        Dubbo2CompactUtils.enabled = enabled;
    }

    /**
     * 加载类。相关处理委托给 {@code Class.forName}。
     *
     * @param name 名称
     * @return 对应的 Java 类型
     */
    private static Class<?> loadClass(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 加载注解。相关处理委托给 {@code Class.forName}。
     *
     * @param name 名称
     * @return 对应的 Java 类型
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends Annotation> loadAnnotation(String name) {
        try {
            Class<?> clazz = Class.forName(name);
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
     * 检查当前状态。判定条件为 {@code REFERENCE_CLASS != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isReferenceClassLoaded() {
        return REFERENCE_CLASS != null;
    }

    /**
     * 读取服务引用类。
     *
     * @return 服务引用类
     */
    public static Class<? extends Annotation> getReferenceClass() {
        return REFERENCE_CLASS;
    }

    /**
     * 检查当前状态。判定条件为 {@code SERVICE_CLASS != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isServiceClassLoaded() {
        return SERVICE_CLASS != null;
    }

    /**
     * 读取服务类。
     *
     * @return 服务类
     */
    public static Class<? extends Annotation> getServiceClass() {
        return SERVICE_CLASS;
    }

    /**
     * 检查当前状态。判定条件为 {@code ECHO_SERVICE_CLASS != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isEchoServiceClassLoaded() {
        return ECHO_SERVICE_CLASS != null;
    }

    /**
     * 返回字段 {@code ECHO_SERVICE_CLASS}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<?> getEchoServiceClass() {
        return ECHO_SERVICE_CLASS;
    }

    /**
     * 检查当前状态。判定条件为 {@code GENERIC_SERVICE_CLASS != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isGenericServiceClassLoaded() {
        return GENERIC_SERVICE_CLASS != null;
    }

    /**
     * 读取泛化调用标记服务类。
     *
     * @return 泛化调用标记服务类
     */
    public static Class<?> getGenericServiceClass() {
        return GENERIC_SERVICE_CLASS;
    }
}
