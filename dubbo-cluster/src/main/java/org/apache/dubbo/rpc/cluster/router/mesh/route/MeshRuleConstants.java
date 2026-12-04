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
package org.apache.dubbo.rpc.cluster.router.mesh.route;

/**
 * 服务网格路由规则使用的常量。调用方通过这些名称共用配置键、默认值或约定值。
 */
public class MeshRuleConstants {
    /** 字符串常量，取值为 {@code "unknown"}。 */
    public static final String INVALID_APP_NAME = "unknown";

    /** 参数键，取值为 {@code "DestinationRule"}。 */
    public static final String DESTINATION_RULE_KEY = "DestinationRule";

    /** 参数键，取值为 {@code "VirtualService"}。 */
    public static final String VIRTUAL_SERVICE_KEY = "VirtualService";

    /** 参数键，取值为 {@code "kind"}。 */
    public static final String KIND_KEY = "kind";

    public static final String MESH_RULE_DATA_ID_SUFFIX = ".MESHAPPRULE";

    /** 参数键，取值为 {@code "name"}。 */
    public static final String NAME_KEY = "name";

    /** 参数键，取值为 {@code "metadata"}。 */
    public static final String METADATA_KEY = "metadata";

    /** 参数键，取值为 {@code "standard"}。 */
    public static final String STANDARD_ROUTER_KEY = "standard";
}
