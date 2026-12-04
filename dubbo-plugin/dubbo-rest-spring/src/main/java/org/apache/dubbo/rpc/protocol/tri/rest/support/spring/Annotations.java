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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring;

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationEnum;

import java.lang.annotation.Annotation;

/**
 * Spring 风格的 REST 接口适配使用的枚举。
 */
public enum Annotations implements AnnotationEnum {
    RequestMapping,
    PathVariable,
    MatrixVariable,
    RequestParam,
    RequestHeader,
    CookieValue,
    RequestAttribute,
    RequestPart,
    RequestBody,
    ModelAttribute,
    BindParam,
    ResponseStatus,
    CrossOrigin,
    ExceptionHandler,
    /** HTTP交换。 */
    HttpExchange("org.springframework.web.service.annotation.HttpExchange"),
    Nonnull("javax.annotation.Nonnull");

    /** 类名。保存 {@link #className} 返回的值。 */
    private final String className;

    /** 类型。保存 {@link #type} 返回的值。 */
    private Class<Annotation> type;

    /**
     * 初始化 {@code Annotations}。
     */
    Annotations() {
        className = "org.springframework.web.bind.annotation." + name();
    }

    /**
     * 构造时保存类名。
     *
     * @param className 类名
     */
    Annotations(String className) {
        this.className = className;
    }

    /**
     * 读取类名。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationEnum#className
     */
    @Override
    public String className() {
        return className;
    }

    /**
     * 返回路径中使用 {@code type} 作为结果。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationEnum#type
     */
    @Override
    public Class<Annotation> type() {
        if (type == null) {
            type = loadType();
        }
        return type;
    }
}
