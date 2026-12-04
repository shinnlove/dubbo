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
import org.apache.dubbo.remoting.http12.rest.ParamType;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.Messages;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST 方法参数解析中的解析器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver} 的约定。
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public final class CompositeArgumentResolver implements ArgumentResolver {

    /** 解析器映射表的索引，映射类型为 {@code Map<Class, AnnotationBaseArgumentResolver>}。 */
    private final Map<Class, AnnotationBaseArgumentResolver> resolverMap = new HashMap<>();

    /** 由 构造函数 添加元素的实参解析器。 */
    private final ArgumentResolver[] resolvers;

    /** 实参转换器。保存 {@link #getArgumentConverter} 返回的值。 */
    private final ArgumentConverter argumentConverter;

    /**
     * 使用框架作用域模型 创建 {@code CompositeArgumentResolver}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public CompositeArgumentResolver(FrameworkModel frameworkModel) {
        List<ArgumentResolver> extensions = frameworkModel.getActivateExtensions(ArgumentResolver.class);
        List<ArgumentResolver> resolvers = new ArrayList<>(extensions.size());
        for (ArgumentResolver resolver : extensions) {
            if (resolver instanceof AnnotationBaseArgumentResolver) {
                AnnotationBaseArgumentResolver aar = (AnnotationBaseArgumentResolver) resolver;
                resolverMap.put(aar.accept(), aar);
            } else {
                resolvers.add(resolver);
            }
        }
        this.resolvers = resolvers.toArray(new ArgumentResolver[0]);
        argumentConverter = new CompositeArgumentConverter(frameworkModel);
    }

    /**
     * 读取实参转换器。
     *
     * @return 实参转换器
     */
    public ArgumentConverter getArgumentConverter() {
        return argumentConverter;
    }

    /**
     * 此实现固定返回 {@code true}。
     *
     * @param parameter 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver#accept
     */
    @Override
    public boolean accept(ParameterMeta parameter) {
        return true;
    }

    /**
     * 相关处理委托给 {@code parameter.findAnnotations}。
     *
     * @param parameter 参数
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver#resolve
     */
    @Override
    public Object resolve(ParameterMeta parameter, HttpRequest request, HttpResponse response) {
        for (AnnotationMeta annotation : parameter.findAnnotations()) {
            AnnotationBaseArgumentResolver resolver = resolverMap.get(annotation.getAnnotationType());
            if (resolver != null) {
                Object value = resolver.resolve(parameter, annotation, request, response);
                return argumentConverter.convert(value, parameter);
            }
        }

        for (ArgumentResolver resolver : resolvers) {
            if (resolver.accept(parameter)) {
                Object value = resolver.resolve(parameter, request, response);
                return argumentConverter.convert(value, parameter);
            }
        }

        throw new IllegalStateException(Messages.ARGUMENT_COULD_NOT_RESOLVED.format(parameter.getDescription()));
    }

    /**
     * 相关处理委托给 {@code parameter.findAnnotations}。
     *
     * @param parameter 参数
     */
    public NamedValueMeta getNamedValueMeta(ParameterMeta parameter) {
        for (AnnotationMeta annotation : parameter.findAnnotations()) {
            AnnotationBaseArgumentResolver resolver = resolverMap.get(annotation.getAnnotationType());
            if (resolver != null) {
                return resolver.getNamedValueMeta(parameter, annotation);
            }
        }

        for (ArgumentResolver resolver : resolvers) {
            if (resolver.accept(parameter)) {
                if (resolver instanceof AbstractArgumentResolver) {
                    return ((AbstractArgumentResolver) resolver).getNamedValueMeta(parameter);
                } else {
                    return new NamedValueMeta().setParamType(ParamType.Attribute);
                }
            }
        }

        return null;
    }
}
