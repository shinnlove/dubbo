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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.rest.util.PathUtils;
import org.apache.dubbo.rpc.protocol.tri.rest.util.RestToolKit;

import java.lang.reflect.AnnotatedElement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * REST 请求到处理方法的映射中的 {@code ServiceMeta}。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport} 的约定。
 */
public final class ServiceMeta extends AnnotationSupport {

    /** 保存 {@link #getHierarchy} 返回的值。 */
    private final List<Class<?>> hierarchy;

    /** 类型。保存 {@link #getType} 返回的值。 */
    private final Class<?> type;

    /** 服务。保存 {@link #getService} 返回的值。 */
    private final Object service;

    /** 服务描述符。保存 {@link #getServiceDescriptor} 返回的值。 */
    private final ServiceDescriptor serviceDescriptor;

    /** URL。保存 {@link #getUrl} 返回的值。 */
    private final URL url;

    /** 上下文路径。保存 {@link #getContextPath} 返回的值。 */
    private final String contextPath;

    /** 保存 {@link #getExceptionHandlers} 返回的值。 */
    private List<MethodMeta> exceptionHandlers;

    /**
     * 构造时保存服务描述符、服务、URL。
     *
     * @param serviceDescriptor 服务描述符
     * @param service 服务
     * @param url 本次操作使用的 URL
     */
    public ServiceMeta(
            Collection<Class<?>> hierarchy,
            ServiceDescriptor serviceDescriptor,
            Object service,
            URL url,
            RestToolKit toolKit) {
        super(toolKit);
        this.hierarchy = new ArrayList<>(hierarchy);
        this.serviceDescriptor = serviceDescriptor;
        type = this.hierarchy.get(0);
        this.service = service;
        this.url = url;
        contextPath = PathUtils.getContextPath(url);
    }

    /**
     * 返回字段 {@code hierarchy}。
     */
    public List<Class<?>> getHierarchy() {
        return hierarchy;
    }

    /**
     * 读取类型。
     *
     * @return 类型
     */
    public Class<?> getType() {
        return type;
    }

    /**
     * 读取服务描述符。
     *
     * @return 服务描述符
     */
    public ServiceDescriptor getServiceDescriptor() {
        return serviceDescriptor;
    }

    /**
     * 读取服务。
     *
     * @return 服务
     */
    public Object getService() {
        return service;
    }

    /**
     * 读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return url;
    }

    /**
     * 读取服务接口。结果取自 {@code url.getServiceInterface()}。
     *
     * @return 服务接口
     */
    public String getServiceInterface() {
        return url.getServiceInterface();
    }

    /**
     * 读取服务分组。结果取自 {@code url.getGroup()}。
     *
     * @return 服务分组
     */
    public String getServiceGroup() {
        return url.getGroup();
    }

    /**
     * 读取服务版本。结果取自 {@code url.getVersion()}。
     *
     * @return 服务版本
     */
    public String getServiceVersion() {
        return url.getVersion();
    }

    /**
     * 读取上下文路径。
     *
     * @return 上下文路径
     */
    public String getContextPath() {
        return contextPath;
    }

    /**
     * 返回字段 {@code exceptionHandlers}。
     */
    public List<MethodMeta> getExceptionHandlers() {
        return exceptionHandlers;
    }

    /**
     * 返回字段 {@code hierarchy}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElements
     */
    @Override
    public List<? extends AnnotatedElement> getAnnotatedElements() {
        return hierarchy;
    }

    /**
     * 结果取自 {@code hierarchy.get(0)}。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.AnnotationSupport#getAnnotatedElement
     */
    @Override
    protected AnnotatedElement getAnnotatedElement() {
        return hierarchy.get(0);
    }

    /**
     * 转换为字符串。其中读取服务接口的步骤交给 {@link #getServiceInterface}。
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(64);
        sb.append("ServiceMeta{interface=")
                .append(getServiceInterface())
                .append(", service=")
                .append(toShortString());
        if (StringUtils.isNotEmpty(contextPath)) {
            sb.append(", contextPath='").append(contextPath).append('\'');
        }
        String group = getServiceGroup();
        if (StringUtils.isNotEmpty(group)) {
            sb.append(", group='").append(group).append('\'');
        }
        String version = getServiceVersion();
        if (StringUtils.isNotEmpty(version)) {
            sb.append(", version='").append(version).append('\'');
        }
        sb.append('}');
        return sb.toString();
    }

    /**
     * 转换为短整型字符串。相关处理委托给 {@code type.getSimpleName}。
     */
    public String toShortString() {
        return type.getSimpleName() + '@' + Integer.toHexString(System.identityHashCode(service));
    }

    /**
     * 添加异常处理器。通过 {@code exceptionHandlers} 追加条目。
     */
    public void addExceptionHandler(MethodMeta methodMeta) {
        if (exceptionHandlers == null) {
            exceptionHandlers = new ArrayList<>();
        }
        exceptionHandlers.add(methodMeta);
    }
}
