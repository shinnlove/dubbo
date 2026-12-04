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

import org.apache.dubbo.common.utils.Pair;
import org.apache.dubbo.remoting.http12.rest.OpenAPIRequest;
import org.apache.dubbo.rpc.protocol.tri.rest.openapi.model.OpenAPI;

import java.util.function.Function;

/**
 * REST 接口的 OpenAPI 描述的接口。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.openapi.OpenAPIExtension} 的约定。
 */
public interface OpenAPIDocumentPublisher extends OpenAPIExtension {

    /**
     * 实现 {@code publish} 时以{@code fn}为输入。
     */
    void publish(Function<OpenAPIRequest, Pair<OpenAPI, String>> fn);
}
