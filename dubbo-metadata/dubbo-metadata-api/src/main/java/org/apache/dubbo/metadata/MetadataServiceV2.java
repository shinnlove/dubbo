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
package org.apache.dubbo.metadata;

import java.util.concurrent.CompletableFuture;

/**
 * 服务元数据的接口。承接 {@link org.apache.dubbo.rpc.model.DubboStub} 的约定。
 */
public interface MetadataServiceV2 extends org.apache.dubbo.rpc.model.DubboStub {

    /** 字符串常量，取值为 {@code "org.apache.dubbo.metadata.MetadataServiceV2"}。 */
    String JAVA_SERVICE_NAME = "org.apache.dubbo.metadata.MetadataServiceV2";

    /** 字符串常量，取值为 {@code "org.apache.dubbo.metadata.MetadataServiceV2"}。 */
    String SERVICE_NAME = "org.apache.dubbo.metadata.MetadataServiceV2";

    /**
     * 读取服务元数据。
     *
     * <pre>
     *  Retrieves metadata information.
     * </pre>
     *
     * @param request 请求
     * @return 服务元数据
     */
    MetadataInfoV2 getMetadataInfo(MetadataRequest request);

    /**
     * 读取元数据信息异步。
     *
     * @param request 请求
     * @return 元数据信息异步
     */
    CompletableFuture<MetadataInfoV2> getMetadataInfoAsync(MetadataRequest request);

    /**
     * 读取打开API信息。
     *
     * <pre>
     *  Retrieves OpenAPI information.
     * </pre>
     *
     * @param request 请求
     * @return 打开API信息
     */
    OpenAPIInfo getOpenAPIInfo(OpenAPIRequest request);

    /**
     * 读取打开API信息异步。
     *
     * @param request 请求
     * @return 打开API信息异步
     */
    CompletableFuture<OpenAPIInfo> getOpenAPIInfoAsync(OpenAPIRequest request);
}
