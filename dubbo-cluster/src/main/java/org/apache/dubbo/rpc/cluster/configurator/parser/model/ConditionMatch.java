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
package org.apache.dubbo.rpc.cluster.configurator.parser.model;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.AddressMatch;
import org.apache.dubbo.rpc.cluster.router.mesh.rule.virtualservice.match.ListStringMatch;

import java.util.List;

import static org.apache.dubbo.common.constants.CommonConstants.APPLICATION_KEY;

/**
 * 保存消费端集群调用所需的地址、提供者地址、服务。
 */
public class ConditionMatch {
    /** 地址。由 {@link #setAddress} 更新，{@link #getAddress} 读取。 */
    private AddressMatch address;

    /** 提供者地址。由 {@link #setProviderAddress} 更新，{@link #getProviderAddress} 读取。 */
    private AddressMatch providerAddress;

    /** 服务。由 {@link #setService} 更新，{@link #getService} 读取。 */
    private ListStringMatch service;

    /** 应用。由 {@link #setApp} 更新，{@link #getApp} 读取。 */
    private ListStringMatch app;

    /** 参数。由 {@link #setParam} 更新，{@link #getParam} 读取。 */
    private List<ParamMatch> param;

    /**
     * 读取地址。
     *
     * @return 地址
     */
    public AddressMatch getAddress() {
        return address;
    }

    /**
     * 设置地址。
     *
     * @param address 地址
     */
    public void setAddress(AddressMatch address) {
        this.address = address;
    }

    /**
     * 读取提供者地址。
     *
     * @return 提供者地址
     */
    public AddressMatch getProviderAddress() {
        return providerAddress;
    }

    /**
     * 设置提供者地址。
     *
     * @param providerAddress 提供者地址
     */
    public void setProviderAddress(AddressMatch providerAddress) {
        this.providerAddress = providerAddress;
    }

    /**
     * 读取服务。
     *
     * @return 服务
     */
    public ListStringMatch getService() {
        return service;
    }

    /**
     * 设置服务。
     *
     * @param service 服务
     */
    public void setService(ListStringMatch service) {
        this.service = service;
    }

    /**
     * 读取应用。
     *
     * @return 应用
     */
    public ListStringMatch getApp() {
        return app;
    }

    /**
     * 设置应用。
     *
     * @param app 应用
     */
    public void setApp(ListStringMatch app) {
        this.app = app;
    }

    /**
     * 读取参数。
     *
     * @return 参数
     */
    public List<ParamMatch> getParam() {
        return param;
    }

    /**
     * 设置参数。
     *
     * @param param 参数
     */
    public void setParam(List<ParamMatch> param) {
        this.param = param;
    }

    /**
     * 判断匹配条件是否成立。
     * {@code getAddress() != null && !getAddress().isMatch(host)} 成立时返回 {@code false}。
     *
     * @param host 主机名
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public boolean isMatch(String host, URL url) {
        if (getAddress() != null && !getAddress().isMatch(host)) {
            return false;
        }

        if (getProviderAddress() != null && !getProviderAddress().isMatch(url.getAddress())) {
            return false;
        }

        if (getService() != null && !getService().isMatch(url.getServiceKey())) {
            return false;
        }

        if (getApp() != null && !getApp().isMatch(url.getParameter(APPLICATION_KEY))) {
            return false;
        }

        if (getParam() != null) {
            for (ParamMatch match : param) {
                if (!match.isMatch(url)) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "ConditionMatch{" + "address='"
                + address + '\'' + "providerAddress='"
                + providerAddress + '\'' + ", service='"
                + service + '\'' + ", app='"
                + app + '\'' + ", param='"
                + param + '\'' + '}';
    }
}
