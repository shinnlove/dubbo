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
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.argument.AbstractArgumentResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.NamedValueMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RequestUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

/**
 * 在 Dubbo SPI 配置中以 {@code spring-fallback} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver}。
 * 所在模块负责Spring 风格的 REST 接口适配。
 */
@Activate(order = Integer.MAX_VALUE - 10000, onClass = "org.springframework.web.bind.annotation.RequestMapping")
public class FallbackArgumentResolver extends AbstractArgumentResolver {

    /**
     * 检查当前状态。
     * 判定条件为 {@code param.getToolKit().getDialect() == RestConstants.DIALECT_SPRING_MVC}。
     *
     * @param param 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.ArgumentResolver#accept
     */
    @Override
    public boolean accept(ParameterMeta param) {
        return param.getToolKit().getDialect() == RestConstants.DIALECT_SPRING_MVC;
    }

    /**
     * 新建并返回 {@code NamedValueMeta}。
     *
     * @param param 参数
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.AbstractArgumentResolver#createNamedValueMeta
     */
    @Override
    protected NamedValueMeta createNamedValueMeta(ParameterMeta param) {
        return new NamedValueMeta(null, param.isAnnotated(Annotations.Nonnull));
    }

    /**
     * 解析值。{@code parameter.isStream()} 成立时返回 {@code null}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveValue
     */
    @Override
    protected Object resolveValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        ParameterMeta parameter = meta.parameter();
        if (parameter.isStream()) {
            return null;
        }
        if (parameter.isSimple()) {
            return request.parameter(meta.name());
        }
        return parameter.bind(request, response);
    }

    /**
     * 解析集合值。
     * {@code TypeUtils.isSimpleProperty(meta.nestedType(0))} 成立时返回 {@code request.parameterValues(meta.name())}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveCollectionValue
     */
    @Override
    protected Object resolveCollectionValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        if (TypeUtils.isSimpleProperty(meta.nestedType(0))) {
            return request.parameterValues(meta.name());
        }
        return null;
    }

    /**
     * 解析映射表值。
     * {@code TypeUtils.isSimpleProperty(meta.nestedType(1))} 成立时返回 {@code RequestUtils.getParametersMap(request)}。
     *
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.rest.argument.NamedValueArgumentResolverSupport#resolveMapValue
     */
    @Override
    protected Object resolveMapValue(NamedValueMeta meta, HttpRequest request, HttpResponse response) {
        if (TypeUtils.isSimpleProperty(meta.nestedType(1))) {
            return RequestUtils.getParametersMap(request);
        }
        return null;
    }
}
