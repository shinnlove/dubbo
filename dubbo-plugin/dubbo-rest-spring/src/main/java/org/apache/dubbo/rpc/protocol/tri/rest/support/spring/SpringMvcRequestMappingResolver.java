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

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.nested.RestConfig;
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

import org.springframework.http.HttpStatus;

/**
 * 在 Dubbo SPI 配置中以 {@code spring} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver}。
 * 所在模块负责Spring 风格的 REST 接口适配。
 */
@Activate(onClass = "org.springframework.web.bind.annotation.RequestMapping")
public class SpringMvcRequestMappingResolver implements RequestMappingResolver {

    /** 保存 {@link #getRestToolKit} 返回的值。 */
    private final RestToolKit toolKit;

    /** 由 {@link #setRestConfig} 更新的状态。 */
    private RestConfig restConfig;

    /** 保存 {@link #buildCorsMeta} 返回的值。 */
    private CorsMeta globalCorsMeta;

    /**
     * 使用框架作用域模型 创建 {@code SpringMvcRequestMappingResolver}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public SpringMvcRequestMappingResolver(FrameworkModel frameworkModel) {
        toolKit = new SpringRestToolKit(frameworkModel);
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
     * 返回字段 {@code toolKit}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#getRestToolKit
     */
    @Override
    public RestToolKit getRestToolKit() {
        return toolKit;
    }

    /**
     * {@code requestMapping == null && httpExchange == null} 成立时返回 {@code null}。
     * 内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta)
     */
    @Override
    public RequestMapping resolve(ServiceMeta serviceMeta) {
        AnnotationMeta<?> requestMapping = serviceMeta.findMergedAnnotation(Annotations.RequestMapping);
        AnnotationMeta<?> httpExchange = serviceMeta.findMergedAnnotation(Annotations.HttpExchange);
        if (requestMapping == null && httpExchange == null) {
            return null;
        }

        String[] methods = requestMapping == null
                ? httpExchange.getStringArray("method")
                : requestMapping.getStringArray("method");
        String[] paths = requestMapping == null ? httpExchange.getValueArray() : requestMapping.getValueArray();
        return builder(requestMapping, httpExchange, serviceMeta.findMergedAnnotation(Annotations.ResponseStatus))
                .method(methods)
                .name(serviceMeta.getType().getSimpleName())
                .path(paths)
                .contextPath(serviceMeta.getContextPath())
                .cors(buildCorsMeta(serviceMeta.findMergedAnnotation(Annotations.CrossOrigin), methods))
                .build();
    }

    /**
     * 内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta)
     */
    @Override
    public RequestMapping resolve(MethodMeta methodMeta) {
        AnnotationMeta<?> requestMapping = methodMeta.findMergedAnnotation(Annotations.RequestMapping);
        AnnotationMeta<?> httpExchange = methodMeta.findMergedAnnotation(Annotations.HttpExchange);
        if (requestMapping == null && httpExchange == null) {
            AnnotationMeta<?> exceptionHandler = methodMeta.getAnnotation(Annotations.ExceptionHandler);
            if (exceptionHandler != null) {
                methodMeta.initParameters();
                methodMeta.getServiceMeta().addExceptionHandler(methodMeta);
            }
            return null;
        }

        ServiceMeta serviceMeta = methodMeta.getServiceMeta();
        String name = methodMeta.getMethodName();
        String[] methods = requestMapping == null
                ? httpExchange.getStringArray("method")
                : requestMapping.getStringArray("method");
        String[] paths = requestMapping == null ? httpExchange.getValueArray() : requestMapping.getValueArray();
        if (paths.length == 0) {
            paths = new String[] {'/' + name};
        }
        return builder(requestMapping, httpExchange, methodMeta.findMergedAnnotation(Annotations.ResponseStatus))
                .method(methods)
                .name(name)
                .path(paths)
                .contextPath(serviceMeta.getContextPath())
                .service(serviceMeta.getServiceGroup(), serviceMeta.getServiceVersion())
                .cors(buildCorsMeta(methodMeta.findMergedAnnotation(Annotations.CrossOrigin), methods))
                .build();
    }

    /**
     * 相关处理委托给 {@code RequestMapping.builder}。
     *
     * @param requestMapping 请求映射
     * @param httpExchange HTTP交换
     * @param responseStatus 响应状态
     */
    private Builder builder(
            AnnotationMeta<?> requestMapping, AnnotationMeta<?> httpExchange, AnnotationMeta<?> responseStatus) {
        Builder builder = RequestMapping.builder();
        if (responseStatus != null) {
            HttpStatus value = responseStatus.getEnum("value");
            builder.responseStatus(value.value());
            String reason = responseStatus.getString("reason");
            if (StringUtils.isNotEmpty(reason)) {
                builder.responseReason(reason);
            }
        }
        if (requestMapping == null) {
            return builder.consume(httpExchange.getStringArray("contentType"))
                    .produce(httpExchange.getStringArray("accept"));
        }
        return builder.param(requestMapping.getStringArray("params"))
                .header(requestMapping.getStringArray("headers"))
                .consume(requestMapping.getStringArray("consumes"))
                .produce(requestMapping.getStringArray("produces"));
    }

    /**
     * {@code crossOrigin}为空时返回 {@code globalCorsMeta}。
     * 相关处理委托给 {@code CorsUtils.getGlobalCorsMeta}。
     *
     * @param methods 方法集合
     */
    private CorsMeta buildCorsMeta(AnnotationMeta<?> crossOrigin, String[] methods) {
        if (globalCorsMeta == null) {
            globalCorsMeta = CorsUtils.getGlobalCorsMeta(restConfig);
        }
        if (crossOrigin == null) {
            return globalCorsMeta;
        }
        String[] allowedMethods = crossOrigin.getStringArray("methods");
        if (allowedMethods.length == 0) {
            allowedMethods = methods;
            if (allowedMethods.length == 0) {
                allowedMethods = new String[] {CommonConstants.ANY_VALUE};
            }
        }
        CorsMeta corsMeta = CorsMeta.builder()
                .allowedOrigins(crossOrigin.getStringArray("origins"))
                .allowedMethods(allowedMethods)
                .allowedHeaders(crossOrigin.getStringArray("allowedHeaders"))
                .exposedHeaders(crossOrigin.getStringArray("exposedHeaders"))
                .allowCredentials(crossOrigin.getString("allowCredentials"))
                .maxAge(crossOrigin.getNumber("maxAge"))
                .build();
        return globalCorsMeta.combine(corsMeta);
    }
}
