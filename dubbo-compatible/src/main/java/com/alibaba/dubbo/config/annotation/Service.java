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
package com.alibaba.dubbo.config.annotation;

import org.apache.dubbo.config.annotation.DubboService;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.config.annotation.Service}。
 *
 * Service annotation
 *
 * @see DubboService
 * @deprecated Recommend {@link DubboService} as the substitute
 */
@Deprecated
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
@Inherited
public @interface Service {

    /**
     * 声明注解属性 {@code interfaceClass}。缺省值为 {@code void.class}。
     *
     * @return 对应的 Java 类型
     */
    Class<?> interfaceClass() default void.class;

    /**
     * 声明注解属性 {@code interfaceName}。缺省值为 {@code ""}。
     */
    String interfaceName() default "";

    /**
     * 声明注解属性 {@code version}。缺省值为 {@code ""}。
     */
    String version() default "";

    /**
     * 声明注解属性 {@code group}。缺省值为 {@code ""}。
     */
    String group() default "";

    /**
     * 声明注解属性 {@code path}。缺省值为 {@code ""}。
     */
    String path() default "";

    /**
     * 声明注解属性 {@code export}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean export() default false;

    /**
     * 声明注解属性 {@code token}。缺省值为 {@code ""}。
     */
    String token() default "";

    /**
     * 声明注解属性 {@code deprecated}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean deprecated() default false;

    /**
     * 声明注解属性 {@code dynamic}。缺省值为 {@code true}。
     *
     * @return 条件是否成立
     */
    boolean dynamic() default true;

    /**
     * 声明注解属性 {@code accesslog}。缺省值为 {@code ""}。
     */
    String accesslog() default "";

    /**
     * 声明注解属性 {@code executes}。缺省值为 {@code -1}。
     */
    int executes() default -1;

    /**
     * 声明注解属性 {@code register}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean register() default false;

    /**
     * 声明注解属性 {@code weight}。缺省值为 {@code -1}。
     */
    int weight() default -1;

    /**
     * 声明注解属性 {@code document}。缺省值为 {@code ""}。
     */
    String document() default "";

    /**
     * 声明注解属性 {@code delay}。缺省值为 {@code -1}。
     */
    int delay() default -1;

    /**
     * 声明注解属性 {@code local}。缺省值为 {@code ""}。
     */
    String local() default "";

    /**
     * 声明注解属性 {@code stub}。缺省值为 {@code ""}。
     */
    String stub() default "";

    /**
     * 声明注解属性 {@code cluster}。缺省值为 {@code ""}。
     */
    String cluster() default "";

    /**
     * 声明注解属性 {@code proxy}。缺省值为 {@code ""}。
     */
    String proxy() default "";

    /**
     * 声明注解属性 {@code connections}。缺省值为 {@code -1}。
     */
    int connections() default -1;

    /**
     * 声明注解属性 {@code callbacks}。缺省值为 {@code -1}。
     */
    int callbacks() default -1;

    /**
     * 声明注解属性 {@code onconnect}。缺省值为 {@code ""}。
     */
    String onconnect() default "";

    /**
     * 声明注解属性 {@code ondisconnect}。缺省值为 {@code ""}。
     */
    String ondisconnect() default "";

    /**
     * 声明注解属性 {@code owner}。缺省值为 {@code ""}。
     */
    String owner() default "";

    /**
     * 声明注解属性 {@code layer}。缺省值为 {@code ""}。
     */
    String layer() default "";

    /**
     * 声明注解属性 {@code retries}。缺省值为 {@code -1}。
     */
    int retries() default -1;

    /**
     * 声明注解属性 {@code loadbalance}。缺省值为 {@code ""}。
     */
    String loadbalance() default "";

    /**
     * 声明注解属性 {@code async}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean async() default false;

    /**
     * 声明注解属性 {@code actives}。缺省值为 {@code -1}。
     */
    int actives() default -1;

    /**
     * 声明注解属性 {@code sent}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean sent() default false;

    /**
     * 声明注解属性 {@code mock}。缺省值为 {@code ""}。
     */
    String mock() default "";

    /**
     * 声明注解属性 {@code validation}。缺省值为 {@code ""}。
     */
    String validation() default "";

    /**
     * 声明注解属性 {@code timeout}。缺省值为 {@code -1}。
     */
    int timeout() default -1;

    /**
     * 声明注解属性 {@code cache}。缺省值为 {@code ""}。
     */
    String cache() default "";

    /**
     * 声明注解属性 {@code filter}。缺省值为 {}。
     */
    String[] filter() default {};

    /**
     * 声明注解属性 {@code listener}。缺省值为 {}。
     */
    String[] listener() default {};

    /**
     * 声明注解属性 {@code parameters}。缺省值为 {}。
     */
    String[] parameters() default {};

    /**
     * 声明注解属性 {@code application}。缺省值为 {@code ""}。
     *
     * Application associated name
     * @deprecated Do not set it and use the global Application Config
     */
    @Deprecated
    String application() default "";

    /**
     * 声明注解属性 {@code module}。缺省值为 {@code ""}。
     */
    String module() default "";

    /**
     * 声明注解属性 {@code provider}。缺省值为 {@code ""}。
     */
    String provider() default "";

    /**
     * 声明注解属性 {@code protocol}。缺省值为 {}。
     */
    String[] protocol() default {};

    /**
     * 声明注解属性 {@code monitor}。缺省值为 {@code ""}。
     */
    String monitor() default "";

    /**
     * 声明注解属性 {@code registry}。缺省值为 {}。
     */
    String[] registry() default {};
}
