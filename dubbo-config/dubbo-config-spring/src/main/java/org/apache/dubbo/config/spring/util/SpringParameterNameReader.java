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
package org.apache.dubbo.config.spring.util;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.utils.ParameterNameReader;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;

/**
 * 在 Dubbo SPI 配置中以 {@code spring} 登记到 {@link org.apache.dubbo.common.utils.ParameterNameReader}。
 * 所在模块负责Spring 容器中的服务配置。
 */
@Activate(onClass = "org.springframework.core.DefaultParameterNameDiscoverer")
public class SpringParameterNameReader implements ParameterNameReader {

    /** 在 {@code readParameterNames} 中通过 {@code getParameterNames} 访问的 {@code ParameterNameDiscoverer}。 */
    private final ParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

    /**
     * 读取参数名称集合。结果取自 {@code discoverer.getParameterNames(method)}。
     *
     * @param method 方法
     * @see org.apache.dubbo.common.utils.ParameterNameReader#readParameterNames(java.lang.reflect.Method)
     */
    @Override
    public String[] readParameterNames(Method method) {
        return discoverer.getParameterNames(method);
    }

    /**
     * 读取参数名称集合。结果取自 {@code discoverer.getParameterNames(ctor)}。
     *
     * @see org.apache.dubbo.common.utils.ParameterNameReader#readParameterNames(java.lang.reflect.Constructor)
     */
    @Override
    public String[] readParameterNames(Constructor<?> ctor) {
        return discoverer.getParameterNames(ctor);
    }
}
