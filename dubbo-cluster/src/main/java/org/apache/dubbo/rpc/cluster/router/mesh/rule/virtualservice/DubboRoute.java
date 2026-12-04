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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice;

import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.StringMatch;

import java.util.List;

/**
 * 保存服务网格路由规则所需的名称、服务集合、{@code routedetail}。
 */
public class DubboRoute {
    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 服务集合。由 {@link #setServices} 更新，{@link #getServices} 读取。 */
    private List<StringMatch> services;

    /** 由 {@link #setRoutedetail} 更新，{@link #getRoutedetail} 读取。 */
    private List<DubboRouteDetail> routedetail;

    /**
     * 读取名称。
     *
     * @return 名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 读取服务集合。
     *
     * @return 服务集合
     */
    public List<StringMatch> getServices() {
        return services;
    }

    /**
     * 设置服务集合。
     *
     * @param services 服务集合
     */
    public void setServices(List<StringMatch> services) {
        this.services = services;
    }

    /**
     * 返回字段 {@code routedetail}。
     */
    public List<DubboRouteDetail> getRoutedetail() {
        return routedetail;
    }

    /**
     * 将 {@code routedetail} 保存到字段 {@code routedetail}。
     */
    public void setRoutedetail(List<DubboRouteDetail> routedetail) {
        this.routedetail = routedetail;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboRoute{" + "name='" + name + '\'' + ", services=" + services + ", routedetail=" + routedetail + '}';
    }
}
