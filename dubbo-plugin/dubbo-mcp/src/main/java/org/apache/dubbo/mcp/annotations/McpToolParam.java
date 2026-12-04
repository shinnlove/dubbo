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
package org.apache.dubbo.mcp.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * MCP 服务适配使用的注解。可通过 {@code name、description、required} 指定相应的元数据。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.PARAMETER, ElementType.FIELD})
public @interface McpToolParam {

    /**
     * 声明注解属性 {@code name}。缺省值为 {@code ""}。
     *
     * The name of the parameter. This will be the key in the JSON schema properties.
     * If not specified, the parameter name will be inferred from the method signature
     * or a default name like "arg0", "arg1", etc.
     */
    String name() default "";

    /**
     * 声明注解属性 {@code description}。缺省值为 {@code ""}。
     *
     * A description of the parameter. This will be used in the JSON schema for clarity.
     * If not specified, a default description will be generated.
     */
    String description() default "";

    /**
     * 声明注解属性 {@code required}。缺省值为 {@code false}。
     *
     * Specifies whether the parameter is required.
     *
     * @return 条件是否成立
     */
    boolean required() default false;
}
