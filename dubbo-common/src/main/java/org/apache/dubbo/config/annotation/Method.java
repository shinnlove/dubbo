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
 * 注解式服务配置使用的注解。可通过 {@code name、timeout、retries} 指定相应的元数据。
 *
 * @since 2.6.5
 *  *
 *  * 2018/9/29
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.ANNOTATION_TYPE})
@Inherited
public @interface Method {
    /**
     * 实现 {@code name} 时返回 {@code String} 类型的结果。
     */
    String name();

    /**
     * 声明注解属性 {@code timeout}。缺省值为 {@code -1}。
     */
    int timeout() default -1;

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
     * 声明注解属性 {@code sent}。缺省值为 {@code true}。
     *
     * @return 条件是否成立
     */
    boolean sent() default true;

    /**
     * 声明注解属性 {@code actives}。缺省值为 {@code -1}。
     */
    int actives() default -1;

    /**
     * 声明注解属性 {@code executes}。缺省值为 {@code -1}。
     */
    int executes() default -1;

    /**
     * 声明注解属性 {@code deprecated}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean deprecated() default false;

    /**
     * 声明注解属性 {@code sticky}。缺省值为 {@code false}。
     *
     * @return 条件是否成立
     */
    boolean sticky() default false;

    /**
     * 声明注解属性 {@code isReturn}。缺省值为 {@code true}。
     *
     * @return 条件是否成立
     */
    boolean isReturn() default true;

    /**
     * 声明注解属性 {@code oninvoke}。缺省值为 {@code ""}。
     */
    String oninvoke() default "";

    /**
     * 声明注解属性 {@code onreturn}。缺省值为 {@code ""}。
     */
    String onreturn() default "";

    /**
     * 声明注解属性 {@code onthrow}。缺省值为 {@code ""}。
     */
    String onthrow() default "";

    /**
     * 声明注解属性 {@code cache}。缺省值为 {@code ""}。
     */
    String cache() default "";

    /**
     * 声明注解属性 {@code validation}。缺省值为 {@code ""}。
     */
    String validation() default "";

    /**
     * 声明注解属性 {@code merger}。缺省值为 {@code ""}。
     */
    String merger() default "";

    /**
     * 声明注解属性 {@code arguments}。缺省值为 {}。
     */
    Argument[] arguments() default {};

    /**
     * 声明注解属性 {@code parameters}。缺省值为 {}。
     *
     * Customized parameter key-value pair, for example: {key1, value1, key2, value2} or {"key1=value1", "key2=value2"}
     */
    String[] parameters() default {};
}
