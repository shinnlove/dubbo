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
package org.apache.dubbo.config.spring.context.properties;

import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;

/**
 * Spring 容器中的服务配置中的 {@code AbstractDubboConfigBinder}。
 * 承接 {@link org.apache.dubbo.config.spring.context.properties.DubboConfigBinder} 的约定。
 *
 * Abstract {@link DubboConfigBinder} implementation
 */
public abstract class AbstractDubboConfigBinder implements DubboConfigBinder {

    /** 保存 {@link #getPropertySources} 返回的值。 */
    private Iterable<PropertySource<?>> propertySources;

    /** 由 {@link #setIgnoreUnknownFields} 更新，{@link #isIgnoreUnknownFields} 读取。 */
    private boolean ignoreUnknownFields = true;

    /** 由 {@link #setIgnoreInvalidFields} 更新，{@link #isIgnoreInvalidFields} 读取。 */
    private boolean ignoreInvalidFields = false;

    /**
     * 返回字段 {@code propertySources}。
     *
     * Get multiple {@link PropertySource propertySources}
     *
     * @return multiple {@link PropertySource propertySources}
     */
    protected Iterable<PropertySource<?>> getPropertySources() {
        return propertySources;
    }

    /**
     * 返回字段 {@code ignoreUnknownFields}。
     *
     * @return 条件是否成立
     */
    public boolean isIgnoreUnknownFields() {
        return ignoreUnknownFields;
    }

    /**
     * 将 {@code ignoreUnknownFields} 保存到字段 {@code ignoreUnknownFields}。
     *
     * @see org.apache.dubbo.config.spring.context.properties.DubboConfigBinder#setIgnoreUnknownFields
     */
    @Override
    public void setIgnoreUnknownFields(boolean ignoreUnknownFields) {
        this.ignoreUnknownFields = ignoreUnknownFields;
    }

    /**
     * 返回字段 {@code ignoreInvalidFields}。
     *
     * @return 条件是否成立
     */
    public boolean isIgnoreInvalidFields() {
        return ignoreInvalidFields;
    }

    /**
     * 将 {@code ignoreInvalidFields} 保存到字段 {@code ignoreInvalidFields}。
     *
     * @see org.apache.dubbo.config.spring.context.properties.DubboConfigBinder#setIgnoreInvalidFields
     */
    @Override
    public void setIgnoreInvalidFields(boolean ignoreInvalidFields) {
        this.ignoreInvalidFields = ignoreInvalidFields;
    }

    /**
     * 设置配置环境。
     *
     * @param environment 配置环境
     */
    @Override
    public final void setEnvironment(Environment environment) {

        if (environment instanceof ConfigurableEnvironment) {
            this.propertySources = ((ConfigurableEnvironment) environment).getPropertySources();
        }
    }
}
