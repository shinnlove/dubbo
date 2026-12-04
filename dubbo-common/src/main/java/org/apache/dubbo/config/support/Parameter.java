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
package org.apache.dubbo.config.support;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Dubbo 配置使用的注解。可通过 {@code key、required、excluded} 指定相应的元数据。
 *
 * Parameter
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD})
public @interface Parameter {

    /**
     * 声明注解属性 {@code key}。缺省值为 {@code ""}。
     *
     * Specify the parameter key when append parameters to url
     */
    String key() default "";

    /**
     * 声明注解属性 {@code required}。缺省值为 {@code false}。
     *
     * If required=true, the value must not be empty when append to url
     *
     * @return 条件是否成立
     */
    boolean required() default false;

    /**
     * 声明注解属性 {@code excluded}。缺省值为 {@code false}。
     *
     * If excluded=true, ignore it when append parameters to url
     *
     * @return 条件是否成立
     */
    boolean excluded() default false;

    /**
     * 声明注解属性 {@code escaped}。缺省值为 {@code false}。
     *
     * if escaped=true, escape it when append parameters to url
     *
     * @return 条件是否成立
     */
    boolean escaped() default false;

    /**
     * 声明注解属性 {@code attribute}。缺省值为 {@code true}。
     *
     * If attribute=false, ignore it when processing refresh()/getMetadata()/equals()/toString()
     *
     * @return 条件是否成立
     */
    boolean attribute() default true;

    /**
     * 声明注解属性 {@code append}。缺省值为 {@code false}。
     *
     * If append=true, append new value to exist value instead of overriding it.
     *
     * @return 条件是否成立
     */
    boolean append() default false;
}
