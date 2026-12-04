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
import org.apache.dubbo.registry.client.DefaultServiceInstance;
import org.apache.dubbo.registry.client.InstanceAddressURL;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Objects;

/**
 * 服务注册与发现中的 {@code XdsServiceInstance}。
 * 承接 {@link org.apache.dubbo.registry.client.DefaultServiceInstance} 的约定。
 */
public final class XdsServiceInstance extends DefaultServiceInstance {
    /** 端点。保存 {@link #getEndpoint} 返回的值。 */
    private final XdsEndpoint endpoint;

    /**
     * 构造时保存端点。
     *
     * @param endpoint 端点
     * @param metadata 元数据
     * @param applicationModel 应用作用域模型
     */
    public XdsServiceInstance(XdsEndpoint endpoint, MetadataInfo metadata, ApplicationModel applicationModel) {
        super(metadata.getApp(), endpoint.getHost(), endpoint.getPort(), applicationModel);
        this.endpoint = endpoint;
        setServiceMetadata(metadata);
        getMetadata().put("xds.target", endpoint.getTarget().toString());
        getMetadata().put("xds.cluster", endpoint.getCluster().getName());
    }

    /**
     * 读取端点。
     *
     * @return 端点
     */
    public XdsEndpoint getEndpoint() {
        return endpoint;
    }

    /**
     * 结果取自 {@code endpoint.identity()}。
     *
     * @see org.apache.dubbo.registry.client.ServiceInstance#getAddressIdentity
     */
    @Override
    public String getAddressIdentity() {
        return endpoint.identity();
    }

    /**
     * 转换为URL。相关处理委托给 {@code url.putAttribute}。
     *
     * @param protocol 协议
     * @see org.apache.dubbo.registry.client.DefaultServiceInstance#toURL
     */
    @Override
    public InstanceAddressURL toURL(String protocol) {
        InstanceAddressURL url = super.toURL(protocol);
        url.putAttribute(XdsEndpoint.ATTRIBUTE, endpoint);
        return url;
    }

    /**
     * 按本类型的相等规则比较两个对象。
     *
     * @param value 值
     * @see org.apache.dubbo.registry.client.DefaultServiceInstance#equals
     */
    @Override
    public boolean equals(Object value) {
        return value instanceof XdsServiceInstance
                && endpoint.equals(((XdsServiceInstance) value).endpoint)
                && getServiceMetadata().equals(((XdsServiceInstance) value).getServiceMetadata());
    }

    /**
     * 返回对象的散列值，供哈希集合定位条目。
     * 结果取自 {@code Objects.hash(endpoint, getServiceMetadata())}。
     *
     * @see org.apache.dubbo.registry.client.DefaultServiceInstance#hashCode
     */
    @Override
    public int hashCode() {
        return Objects.hash(endpoint, getServiceMetadata());
    }
}
