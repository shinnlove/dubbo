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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.config.nested.RestConfig;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.cors.CorsUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMapping;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMapping.Builder;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.CorsMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;

/**
 * 在 Dubbo SPI 配置中以 {@code jaxrs} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver}。
 * 所在模块负责JAX-RS 注解适配。
 */
@Activate(onClass = {"javax.ws.rs.Path", "javax.ws.rs.container.ContainerRequestContext"})
public class JaxrsRequestMappingResolver implements RequestMappingResolver {

    /** 保存 {@link #getRestToolKit} 返回的值。 */
    private final RestToolKit toolKit;

    /** 由 {@link #setRestConfig} 更新的状态。 */
    private RestConfig restConfig;

    private CorsMeta globalCorsMeta;

    /**
     * 使用框架作用域模型 创建 {@code JaxrsRequestMappingResolver}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public JaxrsRequestMappingResolver(FrameworkModel frameworkModel) {
        toolKit = new JaxrsRestToolKit(frameworkModel);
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
     * 路径为空时返回 {@code null}。内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta)
     */
    @Override
    public RequestMapping resolve(ServiceMeta serviceMeta) {
        AnnotationMeta<?> path = serviceMeta.findAnnotation(Annotations.Path);
        if (path == null) {
            return null;
        }
        return builder(serviceMeta, path, null)
                .name(serviceMeta.getType().getSimpleName())
                .contextPath(serviceMeta.getContextPath())
                .build();
    }

    /**
     * 路径为空时返回 {@code null}。内部调用 {@link #builder}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.RequestMappingResolver#resolve(org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta)
     */
    @Override
    public RequestMapping resolve(MethodMeta methodMeta) {
        AnnotationMeta<?> path = methodMeta.findAnnotation(Annotations.Path);
        if (path == null) {
            return null;
        }
        AnnotationMeta<?> httpMethod = methodMeta.findMergedAnnotation(Annotations.HttpMethod);
        if (httpMethod == null) {
            return null;
        }
        ServiceMeta serviceMeta = methodMeta.getServiceMeta();
        if (globalCorsMeta == null) {
            globalCorsMeta = CorsUtils.getGlobalCorsMeta(restConfig);
        }
        return builder(methodMeta, path, httpMethod)
                .name(methodMeta.getMethodName())
                .contextPath(methodMeta.getServiceMeta().getContextPath())
                .service(serviceMeta.getServiceGroup(), serviceMeta.getServiceVersion())
                .cors(globalCorsMeta)
                .build();
    }

    /**
     * 相关处理委托给 {@code RequestMapping.builder}。
     *
     * @param path 路径
     * @param httpMethod HTTP请求方法
     */
    private Builder builder(AnnotationSupport meta, AnnotationMeta<?> path, AnnotationMeta<?> httpMethod) {
        Builder builder = RequestMapping.builder().path(path.getValue());
        if (httpMethod == null) {
            httpMethod = meta.findMergedAnnotation(Annotations.HttpMethod);
        }
        if (httpMethod != null) {
            builder.method(httpMethod.getValue());
        }
        AnnotationMeta<?> produces = meta.findAnnotation(Annotations.Produces);
        if (produces != null) {
            builder.produce(produces.getValueArray());
        }
        AnnotationMeta<?> consumes = meta.findAnnotation(Annotations.Consumes);
        if (consumes != null) {
            builder.consume(consumes.getValueArray());
        }
        return builder;
    }
}
