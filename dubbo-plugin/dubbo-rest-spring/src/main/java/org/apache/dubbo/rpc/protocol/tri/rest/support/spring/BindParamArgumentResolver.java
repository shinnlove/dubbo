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

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.rest.ParamType;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.AbstractAnnotationBaseArgumentResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RequestUtils;

import java.lang.annotation.Annotation;

/**
 * 在 Dubbo SPI 配置中以 {@code spring-bind-param} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver}。
 * 所在模块负责Spring 风格的 REST 接口适配。
 */
@Activate(onClass = "org.springframework.web.bind.annotation.BindParam")
public final class BindParamArgumentResolver extends AbstractAnnotationBaseArgumentResolver {

    /**
     * 结果取自 {@code Annotations.BindParam.type()}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.AnnotationBaseArgumentResolver#accept()
     */
    @Override
    public Class<Annotation> accept() {
        return Annotations.BindParam.type();
    }

    /**
     * 读取参数类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#getParamType
     */
    @Override
    protected ParamType getParamType(NamedValueMeta meta) {
        return ParamType.Param;
    }

    /**
     * 新建并返回 {@code NamedValueMeta}。
     *
     * @param param 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.AbstractAnnotationBaseArgumentResolver#createNamedValueMeta
     */
    @Override
    protected NamedValueMeta createNamedValueMeta(ParameterMeta param, AnnotationMeta<Annotation> anno) {
        return new NamedValueMeta(anno.getValue(), param.isAnnotated(Annotations.Nonnull));
    }

    /**
     * 解析值。结果取自 {@code request.parameter(meta.name())}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveValue
     */
    @Override
    protected Object resolveValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        return request.parameter(meta.name());
    }

    /**
     * 解析集合值。结果取自 {@code request.parameterValues(meta.name())}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveCollectionValue
     */
    @Override
    protected Object resolveCollectionValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        return request.parameterValues(meta.name());
    }

    /**
     * 解析映射表值。结果取自 {@code RequestUtils.getParametersMap(request)}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveMapValue
     */
    @Override
    protected Object resolveMapValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        return RequestUtils.getParametersMap(request);
    }
}
