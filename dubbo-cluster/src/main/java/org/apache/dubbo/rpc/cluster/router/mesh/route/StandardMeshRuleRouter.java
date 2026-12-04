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

import org.apache.dubbo.common.URL;

import static org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleConstants.STANDARD_ROUTER_KEY;

/**
 * 服务网格路由规则中的 {@code StandardMeshRuleRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.mesh.route.MeshRuleRouter} 的约定。
 */
public class StandardMeshRuleRouter<T> extends MeshRuleRouter<T> {

    /**
     * 将 {@code url} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public StandardMeshRuleRouter(URL url) {
        super(url);
    }

    /**
     * 返回路径中使用 {@code STANDARD_ROUTER_KEY} 作为结果。
     *
     * @see org.apache.dubbo.rpc.cluster.router.mesh.util.MeshRuleListener#ruleSuffix
     */
    @Override
    public String ruleSuffix() {
        return STANDARD_ROUTER_KEY;
    }
}
