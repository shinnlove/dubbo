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
 * REST 方法参数解析中的解析器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport} 的约定。
 */
public abstract class AbstractAnnotationBaseArgumentResolver extends NamedValueArgumentResolverSupport
        implements AnnotationBaseArgumentResolver<Annotation> {

    /**
     * 结果取自 {@code resolve(getNamedValueMeta(parameter, annotation), request, response)}。
     *
     * @param parameter 参数
     * @param annotation 注解
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.AnnotationBaseArgumentResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta,org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta,org.apache.dubbo.remoting.http12.HttpRequest,org.apache.dubbo.remoting.http12.HttpResponse)
     */
    @Override
    public Object resolve(
            ParameterMeta parameter,
            AnnotationMeta<Annotation> annotation,
            HttpRequest request,
            HttpResponse response) {
        return resolve(getNamedValueMeta(parameter, annotation), request, response);
    }

    /**
     * 相关处理委托给 {@code cache.computeIfAbsent}。
     *
     * @param parameter 参数
     * @param annotation 注解
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.AnnotationBaseArgumentResolver#getNamedValueMeta
     */
    @Override
    public final NamedValueMeta getNamedValueMeta(ParameterMeta parameter, AnnotationMeta<Annotation> annotation) {
        return cache.computeIfAbsent(parameter, k -> updateNamedValueMeta(k, createNamedValueMeta(k, annotation)));
    }

    /**
     * 实现 {@code createNamedValueMeta} 时以参数、{@code anno}为输入，返回 {@code NamedValueMeta} 类型的结果。
     *
     * @param param 参数
     */
    protected abstract NamedValueMeta createNamedValueMeta(ParameterMeta param, AnnotationMeta<Annotation> anno);
}
