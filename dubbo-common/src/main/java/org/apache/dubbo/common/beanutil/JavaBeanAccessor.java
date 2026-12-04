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
package org.apache.dubbo.common.beanutil;

/**
 * Dubbo 公共组件使用的枚举。可选值包括 {@code FIELD}、{@code METHOD}、{@code ALL}。
 */
public enum JavaBeanAccessor {

    /**
     * Field accessor.
     */
    FIELD,
    /**
     * Method accessor.
     */
    METHOD,
    /**
     * Method prefer to field.
     */
    ALL;

    /**
     * 检查当前状态。判定条件为 {@code METHOD.equals(accessor) || ALL.equals(accessor)}。
     *
     * @return 条件是否成立
     */
    public static boolean isAccessByMethod(JavaBeanAccessor accessor) {
        return METHOD.equals(accessor) || ALL.equals(accessor);
    }

    /**
     * 检查当前状态。判定条件为 {@code FIELD.equals(accessor) || ALL.equals(accessor)}。
     *
     * @return 条件是否成立
     */
    public static boolean isAccessByField(JavaBeanAccessor accessor) {
        return FIELD.equals(accessor) || ALL.equals(accessor);
    }
}
