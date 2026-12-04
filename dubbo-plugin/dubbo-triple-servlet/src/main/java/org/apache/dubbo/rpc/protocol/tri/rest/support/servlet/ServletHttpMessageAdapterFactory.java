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
package org.apache.dubbo.rpc.protocol.tri.rest.support.servlet;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.HttpChannel;
import org.apache.dubbo.remoting.http12.HttpMetadata;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.message.HttpMessageAdapterFactory;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtension;

import javax.servlet.ServletContext;

/**
 * 在 Dubbo SPI 配置中以 {@code servlet} 登记到 {@link org.apache.dubbo.remoting.http12.message.HttpMessageAdapterFactory}。
 * 所在模块负责Triple 协议调用。
 */
@Activate(order = -100, onClass = "javax.servlet.http.HttpServletRequest")
public final class ServletHttpMessageAdapterFactory
        implements HttpMessageAdapterFactory<ServletHttpRequestAdapter, HttpMetadata, Void> {

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    private final ServletContext servletContext;
    private final HttpSessionFactory httpSessionFactory;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public ServletHttpMessageAdapterFactory(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        servletContext = (ServletContext) createDummyServletContext(frameworkModel);
        httpSessionFactory = getHttpSessionFactory(frameworkModel);
    }

    /**
     * 相关处理委托给 {@code frameworkModel.getActivateExtensions}。
     *
     * @param frameworkModel 框架作用域模型
     */
    private HttpSessionFactory getHttpSessionFactory(FrameworkModel frameworkModel) {
        for (RestExtension extension : frameworkModel.getActivateExtensions(RestExtension.class)) {
            if (extension instanceof HttpSessionFactory) {
                return (HttpSessionFactory) extension;
            }
        }
        return null;
    }

    /**
     * 新建并返回 {@code ServletHttpRequestAdapter}。
     *
     * @param rawRequest 原始内容请求
     * @param channel 通道
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageAdapterFactory#adaptRequest
     */
    @Override
    public ServletHttpRequestAdapter adaptRequest(HttpMetadata rawRequest, HttpChannel channel) {
        return new ServletHttpRequestAdapter(rawRequest, channel, servletContext, httpSessionFactory);
    }

    /**
     * 新建并返回 {@code ServletHttpResponseAdapter}。
     *
     * @param request 请求
     * @param rawRequest 原始内容请求
     * @param rawResponse 原始内容响应
     * @see org.apache.dubbo.remoting.http12.message.HttpMessageAdapterFactory
     */
    @Override
    public HttpResponse adaptResponse(ServletHttpRequestAdapter request, HttpMetadata rawRequest, Void rawResponse) {
        return new ServletHttpResponseAdapter();
    }

    /**
     * 新建并返回 {@code DummyFilterConfig}。
     *
     * @param filterName 过滤器名称
     */
    public Object adaptFilterConfig(String filterName) {
        return new DummyFilterConfig(filterName, frameworkModel, servletContext);
    }

    /**
     * 新建并返回 {@code DummyServletContext}。
     *
     * @param frameworkModel 框架作用域模型
     */
    private Object createDummyServletContext(FrameworkModel frameworkModel) {
        return new DummyServletContext(frameworkModel);
    }
}
