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
package org.apache.dubbo.remoting.http12.rest;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * HTTP 消息与传输使用的注解。可通过 {@code value、group、version} 指定相应的元数据。
 *
 * Annotation for defining an operation in the OpenAPI specification for Dubbo services.
 *
 * <p>Example usage:</p>
 * <pre>
 * &#64;Operation(method = "GET", summary = "Retrieve user", tags = {"user", "retrieve"})
 * public User getUser(String id) {
 *     ...
 * }
 * </pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Operation {

    /**
     * 声明注解属性 {@code value}。缺省值为 {@code ""}。
     *
     * Alias for {@link #summary()}.
     */
    String value() default "";

    /**
     * 声明注解属性 {@code group}。缺省值为 {@code ""}。
     *
     * The operation group.
     */
    String group() default "";

    /**
     * 声明注解属性 {@code version}。缺省值为 {@code ""}。
     *
     * The operation version.
     */
    String version() default "";

    /**
     * 声明注解属性 {@code method}。缺省值为 {@code ""}。
     *
     * The HTTP method for this operation.
     */
    String method() default "";

    /**
     * 声明注解属性 {@code tags}。缺省值为 {}。
     *
     * The operation tags.
     */
    String[] tags() default {};

    /**
     * 声明注解属性 {@code id}。缺省值为 {@code ""}。
     *
     * The ID of this operation.
     *
     */
    String id() default "";

    /**
     * 声明注解属性 {@code summary}。缺省值为 {@code ""}。
     *
     * A brief description of this operation. Should be 120 characters or fewer.
     */
    String summary() default "";

    /**
     * 声明注解属性 {@code description}。缺省值为 {@code ""}。
     *
     * A verbose description of the operation.
     */
    String description() default "";

    /**
     * 声明注解属性 {@code deprecated}。缺省值为 {@code false}。
     *
     * Whether this operation is deprecated
     *
     * @return 条件是否成立
     */
    boolean deprecated() default false;

    /**
     * 声明注解属性 {@code hidden}。缺省值为 {@code ""}。
     *
     * Indicates whether the operation is hidden in OpenAPI.
     */
    String hidden() default "";

    /**
     * 声明注解属性 {@code extensions}。缺省值为 {}。
     *
     * The extensions of the OpenAPI.
     */
    String[] extensions() default {};
}
