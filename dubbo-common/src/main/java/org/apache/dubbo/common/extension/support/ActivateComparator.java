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
package org.apache.dubbo.common.extension.support;

import org.apache.dubbo.common.compact.Dubbo2ActivateUtils;
import org.apache.dubbo.common.compact.Dubbo2CompactUtils;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.extension.ExtensionDirector;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.utils.ArrayUtils;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dubbo SPI 扩展加载中的 {@code ActivateComparator}。承接 {@code Comparator} 的约定。
 * 主要处理入口为 {@code parseActivate}。
 *
 * OrderComparator
 */
public class ActivateComparator implements Comparator<Class<?>> {

    /** 由 构造函数 添加元素的列表扩展管理器。 */
    private final List<ExtensionDirector> extensionDirectors;

    /** {@code activateInfoMap}的索引，映射类型为 {@code Map<Class<?>, ActivateInfo>}。 */
    private final Map<Class<?>, ActivateInfo> activateInfoMap = new ConcurrentHashMap<>();

    /**
     * 使用扩展管理器 创建 {@code ActivateComparator}。
     *
     * @param extensionDirector 扩展管理器
     */
    public ActivateComparator(ExtensionDirector extensionDirector) {
        extensionDirectors = new ArrayList<>();
        extensionDirectors.add(extensionDirector);
    }

    /**
     * 构造时保存{@code extensionDirectors}。
     */
    public ActivateComparator(List<ExtensionDirector> extensionDirectors) {
        this.extensionDirectors = extensionDirectors;
    }

    /**
     * {@code o1 == null && o2 == null} 成立时返回 {@code 0}。
     * 其中查找SPI的步骤交给 {@link #findSpi}。
     */
    @Override
    public int compare(Class o1, Class o2) {
        if (o1 == null && o2 == null) {
            return 0;
        }
        if (o1 == null) {
            return -1;
        }
        if (o2 == null) {
            return 1;
        }
        if (o1.equals(o2)) {
            return 0;
        }

        Class<?> inf = findSpi(o1);

        ActivateInfo a1 = parseActivate(o1);
        ActivateInfo a2 = parseActivate(o2);

        if ((a1.applicableToCompare() || a2.applicableToCompare()) && inf != null) {
            if (a1.applicableToCompare()) {
                String n2 = null;
                for (ExtensionDirector director : extensionDirectors) {
                    ExtensionLoader<?> extensionLoader = director.getExtensionLoader(inf);
                    n2 = extensionLoader.getExtensionName(o2);
                    if (n2 != null) {
                        break;
                    }
                }

                if (a1.isLess(n2)) {
                    return -1;
                }

                if (a1.isMore(n2)) {
                    return 1;
                }
            }

            if (a2.applicableToCompare()) {
                String n1 = null;
                for (ExtensionDirector director : extensionDirectors) {
                    ExtensionLoader<?> extensionLoader = director.getExtensionLoader(inf);
                    n1 = extensionLoader.getExtensionName(o1);
                    if (n1 != null) {
                        break;
                    }
                }

                if (a2.isLess(n1)) {
                    return 1;
                }

                if (a2.isMore(n1)) {
                    return -1;
                }
            }

            return a1.order > a2.order ? 1 : -1;
        }

        // In order to avoid the problem of inconsistency between the loading order of two filters
        // in different loading scenarios without specifying the order attribute of the filter,
        // when the order is the same, compare its filterName
        if (a1.order > a2.order) {
            return 1;
        } else if (a1.order == a2.order) {
            return o1.getSimpleName().compareTo(o2.getSimpleName()) > 0 ? 1 : -1;
        } else {
            return -1;
        }
    }

    /**
     * 查找SPI。{@code clazz.getInterfaces().length == 0} 成立时返回 {@code null}。
     *
     * @param clazz Java类型
     * @return 对应的 Java 类型
     */
    private Class<?> findSpi(Class<?> clazz) {
        if (clazz.getInterfaces().length == 0) {
            return null;
        }

        for (Class<?> intf : clazz.getInterfaces()) {
            if (intf.isAnnotationPresent(SPI.class)) {
                return intf;
            }
            Class<?> result = findSpi(intf);
            if (result != null) {
                return result;
            }
        }

        return null;
    }

    /**
     * 信息有值时返回 {@code info}。通过 {@code activateInfoMap} 记录键值映射。
     *
     * @param clazz Java类型
     */
    @SuppressWarnings("deprecation")
    private ActivateInfo parseActivate(Class<?> clazz) {
        ActivateInfo info = activateInfoMap.get(clazz);
        if (info != null) {
            return info;
        }
        info = new ActivateInfo();
        if (clazz.isAnnotationPresent(Activate.class)) {
            Activate activate = clazz.getAnnotation(Activate.class);
            info.before = activate.before();
            info.after = activate.after();
            info.order = activate.order();
        } else if (Dubbo2CompactUtils.isEnabled()
                && Dubbo2ActivateUtils.isActivateLoaded()
                && clazz.isAnnotationPresent(Dubbo2ActivateUtils.getActivateClass())) {
            Annotation activate = clazz.getAnnotation(Dubbo2ActivateUtils.getActivateClass());
            info.before = Dubbo2ActivateUtils.getBefore(activate);
            info.after = Dubbo2ActivateUtils.getAfter(activate);
            info.order = Dubbo2ActivateUtils.getOrder(activate);
        } else {
            info.order = 0;
        }
        activateInfoMap.put(clazz, info);
        return info;
    }

    /**
     * 保存Dubbo SPI 扩展加载所需的{@code before}、{@code after}、顺序。
     */
    private static class ActivateInfo {
        private String[] before;
        private String[] after;

        /** 顺序。 */
        private int order;

        /**
         * 检查当前状态。
         * 判定条件为 {@code ArrayUtils.isNotEmpty(before) || ArrayUtils.isNotEmpty(after)}。
         *
         * @return 条件是否成立
         */
        private boolean applicableToCompare() {
            return ArrayUtils.isNotEmpty(before) || ArrayUtils.isNotEmpty(after);
        }

        /**
         * 检查当前状态。判定条件为 {@code Arrays.asList(before).contains(name)}。
         *
         * @param name 名称
         * @return 条件是否成立
         */
        private boolean isLess(String name) {
            return Arrays.asList(before).contains(name);
        }

        /**
         * 检查当前状态。判定条件为 {@code Arrays.asList(after).contains(name)}。
         *
         * @param name 名称
         * @return 条件是否成立
         */
        private boolean isMore(String name) {
            return Arrays.asList(after).contains(name);
        }
    }
}
