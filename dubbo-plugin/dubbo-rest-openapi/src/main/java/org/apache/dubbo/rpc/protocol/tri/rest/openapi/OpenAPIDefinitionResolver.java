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

import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.MethodMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ServiceMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Operation;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.PathItem;

import java.util.Collection;

/**
 * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
 */
public interface OpenAPIDefinitionResolver extends OpenAPIExtension {

    /**
     * 实现 {@code resolve} 时以打开API、{@code serviceMeta}为输入，返回 {@code OpenAPI} 类型的结果。
     *
     * @param openAPI 打开API
     * @param chain 链
     */
    OpenAPI resolve(OpenAPI openAPI, ServiceMeta serviceMeta, OpenAPIChain chain);

    /**
     * 实现 {@code resolve} 时以{@code pathItem}、{@code methodMeta}为输入，返回 {@code Collection<HttpMethods>} 类型的结果。
     *
     * @param context 上下文
     */
    Collection<HttpMethods> resolve(PathItem pathItem, MethodMeta methodMeta, OperationContext context);

    /**
     * 实现 {@code resolve} 时以{@code operation}、{@code methodMeta}为输入，返回 {@code Operation} 类型的结果。
     *
     * @param context 上下文
     * @param chain 链
     */
    Operation resolve(Operation operation, MethodMeta methodMeta, OperationContext context, OperationChain chain);

    /**
     * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
     */
    interface OpenAPIChain {

        /**
         * 实现 {@code resolve} 时以打开API、{@code serviceMeta}为输入，返回 {@code OpenAPI} 类型的结果。
         *
         * @param openAPI 打开API
         */
        OpenAPI resolve(OpenAPI openAPI, ServiceMeta serviceMeta);
    }

    /**
     * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
     */
    interface OperationChain {

        /**
         * 实现 {@code resolve} 时以{@code operation}、{@code methodMeta}为输入，返回 {@code Operation} 类型的结果。
         *
         * @param context 上下文
         */
        Operation resolve(Operation operation, MethodMeta methodMeta, OperationContext context);
    }

    /**
     * REST 接口的 OpenAPI 描述的接口。调用方可通过 {@code getGroup} 使用这一契约。
     */
    interface OperationContext {

        /**
         * 读取分组。
         *
         * @return 分组
         */
        String getGroup();

        /**
         * 读取打开API。
         *
         * @return 打开API
         */
        OpenAPI getOpenAPI();

        /**
         * 读取模式定义解析器。
         *
         * @return 模式定义解析器
         */
        SchemaResolver getSchemaResolver();

        /**
         * 读取扩展工厂。
         *
         * @return 扩展工厂
         */
        ExtensionFactory getExtensionFactory();

        /**
         * 读取属性。
         *
         * @param name 名称
         * @return 属性
         */
        <T> T getAttribute(String name);

        /**
         * 移除属性。
         *
         * @param name 名称
         */
        <T> T removeAttribute(String name);

        /**
         * 设置属性。
         *
         * @param name 名称
         * @param value 值
         */
        void setAttribute(String name, Object value);
    }
}
