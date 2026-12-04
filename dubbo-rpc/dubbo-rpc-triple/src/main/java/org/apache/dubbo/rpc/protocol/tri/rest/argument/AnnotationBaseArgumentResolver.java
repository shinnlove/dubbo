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
package org.apache.dubbo.rpc.protocol.tri.rest.argument;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

import java.lang.annotation.Annotation;

/**
 * REST 方法参数解析的接口。实现者通过 {@code resolve} 参与处理。
 */
public interface AnnotationBaseArgumentResolver<T extends Annotation> extends ArgumentResolver {

    /**
     * 实现 {@code accept} 时返回 {@code Class<T>} 类型的结果。
     *
     * @return 对应的 Java 类型
     */
    Class<T> accept();

    /**
     * 实现 {@code getNamedValueMeta} 时以参数、注解为输入，返回 {@code NamedValueMeta} 类型的结果。
     *
     * @param parameter 参数
     * @param annotation 注解
     */
    NamedValueMeta getNamedValueMeta(ParameterMeta parameter, AnnotationMeta<Annotation> annotation);

    /**
     * 实现 {@code resolve} 时以参数、注解为输入，返回 {@code Object} 类型的结果。
     *
     * @param parameter 参数
     * @param annotation 注解
     * @param request 请求
     * @param response 响应
     */
    Object resolve(ParameterMeta parameter, AnnotationMeta<T> annotation, HttpRequest request, HttpResponse response);

    /**
     * 此实现固定返回 {@code true}。
     *
     * @param parameter 参数
     * @return 条件是否成立
     */
    default boolean accept(ParameterMeta parameter) {
        return true;
    }

    @Override
    default Object resolve(ParameterMeta parameter, HttpRequest request, HttpResponse response) {
        throw new UnsupportedOperationException("Resolve without annotation is unsupported");
    }
}
