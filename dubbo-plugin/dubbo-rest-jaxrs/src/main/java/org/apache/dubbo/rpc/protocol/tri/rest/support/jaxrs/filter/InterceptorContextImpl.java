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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.filter;

import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.HandlerMeta;

import javax.ws.rs.ext.InterceptorContext;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Collection;

/**
 * JAX-RS 注解适配中的 {@code InterceptorContextImpl}。
 * 承接 {@code InterceptorContext} 的约定。
 */
public abstract class InterceptorContextImpl implements InterceptorContext {

    /** 请求。 */
    protected final HttpRequest request;

    /**
     * 构造时保存请求。
     *
     * @param request 请求
     */
    public InterceptorContextImpl(HttpRequest request) {
        this.request = request;
    }

    /**
     * 读取属性。结果取自 {@code request.attribute(name)}。
     *
     * @param name 名称
     * @return 属性
     */
    @Override
    public Object getProperty(String name) {
        return request.attribute(name);
    }

    /**
     * 读取属性名称集合。结果取自 {@code request.parameterNames()}。
     *
     * @return 属性名称集合
     */
    @Override
    public Collection<String> getPropertyNames() {
        return request.parameterNames();
    }

    /**
     * 设置属性。具体调用 {@code request.setAttribute(name, object)}。
     *
     * @param name 名称
     * @param object 对象
     */
    @Override
    public void setProperty(String name, Object object) {
        request.setAttribute(name, object);
    }

    /**
     * 移除属性。具体调用 {@code request.removeAttribute(name)}。
     *
     * @param name 名称
     */
    @Override
    public void removeProperty(String name) {
        request.removeAttribute(name);
    }

    /**
     * 读取注解集合。结果取自 {@code getHandler().getMethod().getRawAnnotations()}。
     *
     * @return 注解集合
     */
    @Override
    public Annotation[] getAnnotations() {
        return getHandler().getMethod().getRawAnnotations();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param annotations 注解集合
     */
    @Override
    public void setAnnotations(Annotation[] annotations) {}

    /**
     * 读取类型。结果取自 {@code getHandler().getMethod().getReturnType()}。
     *
     * @return 类型
     */
    @Override
    public Class<?> getType() {
        return getHandler().getMethod().getReturnType();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param type 类型
     */
    @Override
    public void setType(Class<?> type) {}

    /**
     * 读取泛化调用标记类型。结果取自 {@code getHandler().getMethod().getGenericReturnType()}。
     *
     * @return 泛化调用标记类型
     */
    @Override
    public Type getGenericType() {
        return getHandler().getMethod().getGenericReturnType();
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param genericType 泛化调用标记类型
     */
    @Override
    public void setGenericType(Type genericType) {}

    /**
     * 读取处理器。结果取自 {@code request.attribute(RestConstants.HANDLER_ATTRIBUTE)}。
     *
     * @return 处理器
     */
    private HandlerMeta getHandler() {
        return request.attribute(RestConstants.HANDLER_ATTRIBUTE);
    }
}
