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
package org.apache.dubbo.config.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 注解式服务配置使用的注解。可通过 {@code index、type、callback} 指定相应的元数据。
 *
 * @since 2.6.5
 *
 * 2018/9/29
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.ANNOTATION_TYPE})
@Inherited
public @interface Argument {
    // argument: index -1 represents not set
    /**
     * 声明注解属性 {@code index}。缺省值为 {@code -1}。
     */
    int index() default -1;

    // argument type
    /**
     * 声明注解属性 {@code type}。缺省值为 {@code ""}。
     */
    String type() default "";

    // callback interface
    /**
     * 声明注解属性 {@code callback}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean callback() default false;
}
