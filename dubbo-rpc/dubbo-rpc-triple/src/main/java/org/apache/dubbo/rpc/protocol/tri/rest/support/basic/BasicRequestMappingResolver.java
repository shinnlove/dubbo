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
package org.apache.dubbo.rpc.protocol.tri.rest.support.basic;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.nested.RestConfig;
import org.apache.dubbo.remoting.http12.rest.Mapping;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.cors.CorsUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMapping;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMapping.Builder;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.CorsMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;
import org.apache.dubbo.rpc.protocol.tri.rest.util.TypeUtils;

import java.lang.reflect.Method;

/**
 * 在 Dubbo SPI 配置中以 {@code basic} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver}。
 * 所在模块负责Triple 协议调用。
 */
@Activate
public class BasicRequestMappingResolver implements RequestMappingResolver {

    /** 保存 {@link #getRestToolKit} 返回的值。 */
    private final RestToolKit toolKit;

    /** 由 {@link #setRestConfig} 更新的状态。 */
    private RestConfig restConfig;

    private CorsMeta globalCorsMeta;

    /**
     * 使用框架作用域模型 创建 {@code BasicRequestMappingResolver}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public BasicRequestMappingResolver(FrameworkModel frameworkModel) {
        toolKit = new BasicRestToolKit(frameworkModel);
    }

    /**
     * 返回字段 {@code toolKit}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#getRestToolKit
     */
    @Override
    public RestToolKit getRestToolKit() {
        return toolKit;
    }

    /**
     * 将 {@code restConfig} 保存到字段 {@code restConfig}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#setRestConfig
     */
    @Override
    public void setRestConfig(RestConfig restConfig) {
        this.restConfig = restConfig;
    }

    /**
     * 相关处理委托给 {@code methodMeta.findAnnotation}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#accept(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta)
     */
    @Override
    public boolean accept(MethodMeta methodMeta) {
        AnnotationMeta<Mapping> mapping = methodMeta.findAnnotation(Mapping.class);
        return mapping != null ? mapping.getAnnotation().enabled() : methodMeta.getMethodDescriptor() != null;
    }

    /**
     * 内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta)
     */
    @Override
    public RequestMapping resolve(ServiceMeta serviceMeta) {
        AnnotationMeta<Mapping> mapping = serviceMeta.findAnnotation(Mapping.class);
        Builder builder = builder(mapping);

        String[] paths = resolvePaths(mapping);
        if (paths.length == 0) {
            builder.path(serviceMeta.getServiceInterface());
        } else {
            builder.path(paths);
        }

        return builder.name(serviceMeta.getType().getSimpleName())
                .contextPath(serviceMeta.getContextPath())
                .build();
    }

    /**
     * 内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta)
     */
    @Override
    public RequestMapping resolve(MethodMeta methodMeta) {
        Method method = methodMeta.getMethod();
        AnnotationMeta<Mapping> mapping = methodMeta.findAnnotation(Mapping.class);
        if (mapping != null) {
            if (!mapping.getAnnotation().enabled()) {
                return null;
            }
        } else {
            Boolean enabled = restConfig.getEnableDefaultMapping();
            if (enabled != null && !enabled) {
                return null;
            }
        }

        Builder builder = builder(mapping);

        String[] paths = resolvePaths(mapping);
        if (paths.length == 0) {
            builder.path('/' + methodMeta.getMethodName()).sig(TypeUtils.buildSig(method));
        } else {
            builder.path(paths);
        }

        ServiceMeta serviceMeta = methodMeta.getServiceMeta();
        if (globalCorsMeta == null) {
            globalCorsMeta = CorsUtils.getGlobalCorsMeta(restConfig);
        }
        return builder.name(method.getName())
                .service(serviceMeta.getServiceGroup(), serviceMeta.getServiceVersion())
                .cors(globalCorsMeta)
                .build();
    }

    /**
     * 映射为空时返回 {@code builder}。相关处理委托给 {@code RequestMapping.builder}。
     *
     * @param mapping 映射
     */
    private Builder builder(AnnotationMeta<?> mapping) {
        Builder builder = RequestMapping.builder();
        if (mapping == null) {
            return builder;
        }
        builder.method(mapping.getStringArray("method"))
                .param(mapping.getStringArray("params"))
                .header(mapping.getStringArray("headers"))
                .consume(mapping.getStringArray("consumes"))
                .produce(mapping.getStringArray("produces"));
        return builder;
    }

    /**
     * 映射为空时返回 {@code StringUtils.EMPTY_STRING_ARRAY}。
     * 相关处理委托给 {@code mapping.getStringArray}。
     *
     * @param mapping 映射
     */
    private static String[] resolvePaths(AnnotationMeta<?> mapping) {
        if (mapping == null) {
            return StringUtils.EMPTY_STRING_ARRAY;
        }
        String[] paths = mapping.getStringArray("path");
        if (paths.length > 0) {
            return paths;
        }
        return mapping.getValueArray();
    }
}
