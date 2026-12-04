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

import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.rest.RestConstants;

import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;

import java.util.Collections;
import java.util.Enumeration;

/**
 * Triple 协议调用中的 {@code DummyFilterConfig}。承接 {@code FilterConfig} 的约定。
 */
final class DummyFilterConfig implements FilterConfig {

    /** 过滤器名称。保存 {@link #getFilterName} 返回的值。 */
    private final String filterName;

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 保存 {@link #getServletContext} 返回的值。 */
    private final ServletContext servletContext;

    /**
     * 构造时保存过滤器名称、框架作用域模型、{@code servletContext}。
     *
     * @param filterName 过滤器名称
     * @param frameworkModel 框架作用域模型
     */
    public DummyFilterConfig(String filterName, FrameworkModel frameworkModel, ServletContext servletContext) {
        this.filterName = filterName;
        this.frameworkModel = frameworkModel;
        this.servletContext = servletContext;
    }

    /**
     * 读取过滤器名称。
     *
     * @return 过滤器名称
     */
    @Override
    public String getFilterName() {
        return filterName;
    }

    /**
     * 返回字段 {@code servletContext}。
     */
    @Override
    public ServletContext getServletContext() {
        return servletContext;
    }

    /**
     * 读取初始化参数。相关处理委托给 {@code ConfigurationUtils.getGlobalConfiguration}。
     *
     * @param name 名称
     * @return 初始化参数
     */
    @Override
    public String getInitParameter(String name) {
        String prefix = RestConstants.CONFIG_PREFIX + "filter-config.";
        Configuration conf = ConfigurationUtils.getGlobalConfiguration(frameworkModel.defaultApplication());
        String value = conf.getString(prefix + filterName + "." + name);
        if (value == null) {
            value = conf.getString(prefix + name);
        }
        return value;
    }

    /**
     * 读取初始化参数名称集合。结果取自 {@code Collections.emptyEnumeration()}。
     *
     * @return 初始化参数名称集合
     */
    @Override
    public Enumeration<String> getInitParameterNames() {
        return Collections.emptyEnumeration();
    }
}
