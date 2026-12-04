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
package org.apache.dubbo.rpc.protocol.injvm;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.lang.reflect.Type;

/**
 * 同 JVM 服务调用的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.FRAMEWORK)
public interface ParamDeepCopyUtil {

    /**
     * 结果取自 {@code copy(url, src, targetClass, null)}。
     *
     * @param url 本次操作使用的 URL
     * @param targetClass 目标类
     */
    default <T> T copy(URL url, Object src, Class<T> targetClass) {
        return copy(url, src, targetClass, null);
    }

    /**
     * 实现 {@code copy} 时以URL、{@code src}为输入，返回 {@code T} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     * @param targetClass 目标类
     * @param type 类型
     */
    <T> T copy(URL url, Object src, Class<T> targetClass, Type type);
}
