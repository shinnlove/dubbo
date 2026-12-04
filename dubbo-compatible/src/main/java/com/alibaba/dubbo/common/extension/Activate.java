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
package com.alibaba.dubbo.common.extension;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.common.extension.Activate}。
 *
 * See @org.apache.dubbo.common.extension.Activate
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Deprecated
public @interface Activate {

    /**
     * 声明注解属性 {@code group}。缺省值为 {}。
     */
    String[] group() default {};

    /**
     * 声明注解属性 {@code value}。缺省值为 {}。
     */
    String[] value() default {};

    /**
     * 声明注解属性 {@code before}。缺省值为 {}。
     */
    @Deprecated
    String[] before() default {};

    /**
     * 声明注解属性 {@code after}。缺省值为 {}。
     */
    @Deprecated
    String[] after() default {};

    /**
     * 声明注解属性 {@code order}。缺省值为 {@code 0}。
     */
    int order() default 0;

    /**
     * 处理类。缺省值为 {}。
     *
     * Activate loadClass when the current extension when the specified className all match
     * @return className names to all match
     */
    String[] onClass() default {};
}
