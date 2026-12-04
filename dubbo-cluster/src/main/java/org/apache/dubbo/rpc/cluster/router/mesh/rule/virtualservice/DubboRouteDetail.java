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

import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.destination.DubboRouteDestination;

import java.util.List;

/**
 * 保存服务网格路由规则所需的名称、匹配、路由。
 */
public class DubboRouteDetail {
    /** 名称。由 {@link #setName} 更新，{@link #getName} 读取。 */
    private String name;

    /** 匹配。由 {@link #setMatch} 更新，{@link #getMatch} 读取。 */
    private List<DubboMatchRequest> match;

    /** 路由。由 {@link #setRoute} 更新，{@link #getRoute} 读取。 */
    private List<DubboRouteDestination> route;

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
     * 读取匹配。
     *
     * @return 匹配
     */
    public List<DubboMatchRequest> getMatch() {
        return match;
    }

    /**
     * 设置匹配。
     *
     * @param match 匹配
     */
    public void setMatch(List<DubboMatchRequest> match) {
        this.match = match;
    }

    /**
     * 读取路由。
     *
     * @return 路由
     */
    public List<DubboRouteDestination> getRoute() {
        return route;
    }

    /**
     * 设置路由。
     *
     * @param route 路由
     */
    public void setRoute(List<DubboRouteDestination> route) {
        this.route = route;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "DubboRouteDetail{" + "name='" + name + '\'' + ", match=" + match + ", route=" + route + '}';
    }
}
