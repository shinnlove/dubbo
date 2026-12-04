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
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * HTTP 消息与传输使用的注解。可通过 {@code value、group、version} 指定相应的元数据。
 *
 * Annotation for defining a schema in the OpenAPI specification for Dubbo services.
 *
 * <p>Example usage:</p>
 * <pre>
 * &#64;Schema(title = "User Schema", required = true)
 * public class User {
 *     &#64;Schema(title = "User name", example = "Tom")
 *     private String name;
 *     ...
 * }
 * </pre>
 */
@Target({ElementType.FIELD, ElementType.METHOD, ElementType.PARAMETER, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface Schema {

    /**
     * 声明注解属性 {@code value}。缺省值为 {@code ""}。
     *
     * Alias for {@link #title()}.
     */
    String value() default "";

    /**
     * 声明注解属性 {@code group}。缺省值为 {@code ""}。
     *
     * The schema group.
     */
    String group() default "";

    /**
     * 声明注解属性 {@code version}。缺省值为 {@code ""}。
     *
     * The schema version.
     */
    String version() default "";

    /**
     * 声明注解属性 {@code type}。缺省值为 {@code ""}。
     *
     * The type of the schema.
     */
    String type() default "";

    /**
     * 声明注解属性 {@code format}。缺省值为 {@code ""}。
     *
     * The schema's format
     */
    String format() default "";

    /**
     * 声明注解属性 {@code name}。缺省值为 {@code ""}。
     *
     * The name of the schema or property.
     *
     */
    String name() default "";

    /**
     * 声明注解属性 {@code title}。缺省值为 {@code ""}。
     *
     * A title to explain the purpose of the schema.
     *
     */
    String title() default "";

    /**
     * 声明注解属性 {@code description}。缺省值为 {@code ""}。
     *
     * The schema's description
     *
     */
    String description() default "";

    /**
     * 声明注解属性 {@code max}。缺省值为 {@code ""}。
     *
     * The maximum value or length of this schema
     *
     */
    String max() default "";

    /**
     * 声明注解属性 {@code min}。缺省值为 {@code ""}。
     *
     * The minimum value or length of this schema
     *
     */
    String min() default "";

    /**
     * 声明注解属性 {@code pattern}。缺省值为 {@code ""}。
     *
     * The pattern of this schema.
     *
     */
    String pattern() default "";

    /**
     * 声明注解属性 {@code example}。缺省值为 {@code ""}。
     *
     * An example of this schema.
     *
     */
    String example() default "";

    /**
     * 声明注解属性 {@code implementation}。缺省值为 {@code Void.class}。
     *
     * A class that implements this schema.
     *
     *
     * @return 对应的 Java 类型
     */
    Class<?> implementation() default Void.class;

    /**
     * 声明注解属性 {@code enumeration}。缺省值为 {}。
     *
     * A list of allowed schema values
     *
     */
    String[] enumeration() default {};

    /**
     * 声明注解属性 {@code required}。缺省值为 {@code false}。
     *
     * Whether this schema is required
     *
     *
     * @return 条件是否成立
     */
    boolean required() default false;

    /**
     * 声明注解属性 {@code defaultValue}。缺省值为 {@code ""}。
     *
     * The default value of this schema
     *
     */
    String defaultValue() default "";

    /**
     * 声明注解属性 {@code readOnly}。缺省值为 {@code false}。
     *
     * Whether this schema is read only
     *
     *
     * @return 条件是否成立
     */
    boolean readOnly() default false;

    /**
     * 声明注解属性 {@code writeOnly}。缺省值为 {@code false}。
     *
     * Whether this schema is written only
     *
     * @return 条件是否成立
     */
    boolean writeOnly() default false;

    /**
     * 声明注解属性 {@code flatten}。缺省值为 {@code false}。
     *
     * Whether to flatten the inherited fields from the parent class into the schema.
     * If set to {@code true}, the fields from the parent class will be included directly in the schema,
     * instead of being treated as a separate schema.
     *
     * @return 条件是否成立
     */
    boolean flatten() default false;

    /**
     * 声明注解属性 {@code nullable}。缺省值为 {@code false}。
     *
     * Whether this schema is nullable
     *
     * @return 条件是否成立
     */
    boolean nullable() default false;

    /**
     * 声明注解属性 {@code deprecated}。缺省值为 {@code false}。
     *
     * Whether this operation is deprecated
     *
     * @return 条件是否成立
     */
    boolean deprecated() default false;

    /**
     * 声明注解属性 {@code hidden}。缺省值为 {@code false}。
     *
     * Whether this schema is hidden.
     *
     * @return 条件是否成立
     */
    boolean hidden() default false;

    /**
     * 声明注解属性 {@code extensions}。缺省值为 {}。
     *
     * The extensions of the OpenAPI.
     */
    String[] extensions() default {};
}
