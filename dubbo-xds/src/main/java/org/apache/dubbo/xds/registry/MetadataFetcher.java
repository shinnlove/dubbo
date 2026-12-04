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
package org.apache.dubbo.xds.registry;

import org.apache.dubbo.metadata.MetadataInfo;

/**
 * 服务注册与发现的接口。调用方可通过 {@code fetch} 使用这一契约。
 */
interface MetadataFetcher {
    /**
     * 实现 {@code fetch} 时以{@code business}、元数据为输入，返回 {@code MetadataInfo} 类型的结果。
     *
     * @param metadata 元数据
     * @param options 选项
     * @return 服务元数据
     */
    MetadataInfo fetch(XdsEndpoint business, XdsEndpoint metadata, MetadataEntryOptions options) throws Exception;
}
