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
package org.apache.dubbo.qos.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * QoS 管理命令使用的注解。可通过 {@code name、summary、example} 指定相应的元数据。
 *
 * Command
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Cmd {

    /**
     * 实现 {@code name} 时返回 {@code String} 类型的结果。
     *
     * Command name
     *
     * @return command name
     */
    String name();

    /**
     * 实现 {@code summary} 时返回 {@code String} 类型的结果。
     *
     * Command description
     *
     * @return command description
     */
    String summary();

    /**
     * 声明注解属性 {@code example}。缺省值为 {}。
     *
     * Command example
     *
     * @return command example
     */
    String[] example() default {};

    /**
     * 声明注解属性 {@code sort}。缺省值为 {@code 0}。
     *
     * Command order in help
     *
     * @return command order in help
     */
    int sort() default 0;

    /**
     * 声明注解属性 {@code requiredPermissionLevel}。
     * 缺省值为 {@code PermissionLevel.PROTECTED}。
     *
     * Command required access permission level
     *
     * @return command permission level
     */
    PermissionLevel requiredPermissionLevel() default PermissionLevel.PROTECTED;
}
