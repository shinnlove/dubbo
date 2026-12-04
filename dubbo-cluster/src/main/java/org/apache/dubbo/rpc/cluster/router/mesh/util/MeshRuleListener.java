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
package org.apache.dubbo.rpc.cluster.router.mesh.util;

import java.util.List;
import java.util.Map;

/**
 * 服务网格路由规则的接口。调用方可通过 {@code onRuleChange} 使用这一契约。
 */
public interface MeshRuleListener {
    /**
     * 处理规则变更。
     *
     * @param appName 应用名称
     * @param rules 规则集合
     */
    void onRuleChange(String appName, List<Map<String, Object>> rules);

    /**
     * 清除规则。
     *
     * @param appName 应用名称
     */
    void clearRule(String appName);

    /**
     * 实现 {@code ruleSuffix} 时返回 {@code String} 类型的结果。
     */
    String ruleSuffix();
}
