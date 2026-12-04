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
package org.apache.dubbo.rpc.protocol.tri.rest.openapi;

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.BeanMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.BeanMeta.PropertyMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;

/**
 * REST 接口的 OpenAPI 描述的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.OpenAPIExtension} 的约定。
 */
public interface OpenAPISchemaPredicate extends OpenAPIExtension {

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param clazz Java类型
     * @param parameter 参数
     * @return 布尔结果
     */
    default Boolean acceptClass(Class<?> clazz, ParameterMeta parameter) {
        return null;
    }

    /**
     * 此实现固定返回 {@code null}。
     *
     * @param bean Bean对象
     * @param property 属性
     * @return 布尔结果
     */
    default Boolean acceptProperty(BeanMeta bean, PropertyMeta property) {
        return null;
    }
}
