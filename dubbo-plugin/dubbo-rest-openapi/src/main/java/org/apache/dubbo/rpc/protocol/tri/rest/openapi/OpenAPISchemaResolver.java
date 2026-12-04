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

import org.apache.dubbo.rpc.protocol.tri.rest.mapping.meta.ParameterMeta;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.Schema;

import java.lang.reflect.Type;

/**
 * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
 */
public interface OpenAPISchemaResolver extends OpenAPIExtension {

    /**
     * 实现 {@code resolve} 时以参数、上下文为输入，返回 {@code Schema} 类型的结果。
     *
     * @param parameter 参数
     * @param context 上下文
     * @param chain 链
     */
    Schema resolve(ParameterMeta parameter, SchemaContext context, SchemaChain chain);

    /**
     * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
     */
    interface SchemaChain {

        /**
         * 实现 {@code resolve} 时以参数、上下文为输入，返回 {@code Schema} 类型的结果。
         *
         * @param parameter 参数
         * @param context 上下文
         */
        Schema resolve(ParameterMeta parameter, SchemaContext context);
    }

    /**
     * REST 接口的 OpenAPI 描述的接口。实现者通过 {@code resolve} 参与处理。
     */
    interface SchemaContext {

        /**
         * 实现 {@code defineSchema} 时以类型、模式定义为输入。
         *
         * @param type 类型
         * @param schema 模式定义
         */
        void defineSchema(Class<?> type, Schema schema);

        /**
         * 实现 {@code resolve} 时以参数为输入，返回 {@code Schema} 类型的结果。
         *
         * @param parameter 参数
         */
        Schema resolve(ParameterMeta parameter);

        /**
         * 实现 {@code resolve} 时以类型为输入，返回 {@code Schema} 类型的结果。
         *
         * @param type 类型
         */
        Schema resolve(Type type);
    }
}
