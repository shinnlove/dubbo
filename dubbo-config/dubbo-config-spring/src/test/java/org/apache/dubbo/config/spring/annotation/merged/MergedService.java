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
package org.apache.dubbo.config.spring.annotation.merged;

import org.apache.dubbo.config.annotation.Service;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.core.annotation.AliasFor;

/**
 * 供Spring 容器中的服务配置测试使用的 {@code MergedService}。可从 {@code group} 访问这个对象。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
@Service
public @interface MergedService {

    /**
     * 测试服务的 {@code group} 契约。调用方接收 {@code String} 类型的结果。
     */
    @AliasFor(annotation = Service.class, attribute = "group")
    String group() default "dubbo";

    /**
     * 测试服务的 {@code version} 契约。调用方接收 {@code String} 类型的结果。
     */
    @AliasFor(annotation = Service.class, attribute = "version")
    String version() default "1.0.0";
}
