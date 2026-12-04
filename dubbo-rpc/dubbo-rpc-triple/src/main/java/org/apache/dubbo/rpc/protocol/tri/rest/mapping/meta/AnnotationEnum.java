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
package org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta;

import org.apache.dubbo.common.utils.ClassUtils;

import java.lang.annotation.Annotation;

/**
 * REST 请求到处理方法的映射的接口。实现者通过 {@code loadType} 参与处理。
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public interface AnnotationEnum {

    /**
     * 实现 {@code className} 时返回 {@code String} 类型的结果。
     */
    String className();

    /**
     * 实现 {@code type} 时返回 {@code Class<Annotation>} 类型的结果。
     *
     * @return 对应的 Java 类型
     */
    Class<Annotation> type();

    /**
     * 加载类型。内部调用 {@link #className}。
     *
     * @return 对应的 Java 类型
     */
    default Class<Annotation> loadType() {
        try {
            return (Class) ClassUtils.loadClass(className());
        } catch (Throwable t) {
            return (Class) NotFound.class;
        }
    }

    /**
     * 判断存在条件是否成立。判定条件为 {@code type() != (Class) NotFound.class}。
     *
     * @return 条件是否成立
     */
    default boolean isPresent() {
        return type() != (Class) NotFound.class;
    }

    /**
     * REST 请求到处理方法的映射使用的注解。作为标记附着在声明上。
     */
    @interface NotFound {}
}
