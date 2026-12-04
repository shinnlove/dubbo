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
package org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.destination;

/**
 * 保存服务网格路由规则所需的主机名、{@code subset}、端口。
 */
public class DubboDestination {
    /** 主机名。由 {@link #setHost} 更新，{@link #getHost} 读取。 */
    private String host;

    /** 由 {@link #setSubset} 更新，{@link #getSubset} 读取。 */
    private String subset;

    /** 端口。由 {@link #setPort} 更新，{@link #getPort} 读取。 */
    private int port;

    /** 回退。由 {@link #setFallback} 更新，{@link #getFallback} 读取。 */
    private DubboRouteDestination fallback;

    /**
     * 读取主机名。
     *
     * @return 主机名
     */
    public String getHost() {
        return host;
    }

    /**
     * 设置主机名。
     *
     * @param host 主机名
     */
    public void setHost(String host) {
        this.host = host;
    }

    /**
     * 返回字段 {@code subset}。
     */
    public String getSubset() {
        return subset;
    }

    /**
     * 将 {@code subset} 保存到字段 {@code subset}。
     */
    public void setSubset(String subset) {
        this.subset = subset;
    }

    /**
     * 读取端口。
     *
     * @return 端口
     */
    public int getPort() {
        return port;
    }

    /**
     * 设置端口。
     *
     * @param port 端口
     */
    public void setPort(int port) {
        this.port = port;
    }

    /**
     * 读取回退。
     *
     * @return 回退
     */
    public DubboRouteDestination getFallback() {
        return fallback;
    }

    /**
     * 设置回退。
     *
     * @param fallback 回退
     */
    public void setFallback(DubboRouteDestination fallback) {
        this.fallback = fallback;
    }
}
