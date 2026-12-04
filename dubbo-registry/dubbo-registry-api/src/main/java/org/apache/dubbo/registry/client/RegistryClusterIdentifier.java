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
package org.apache.dubbo.registry.client;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.model.ScopeModelUtil;

import static org.apache.dubbo.common.constants.RegistryConstants.REGISTRY_CLUSTER_TYPE_KEY;

/**
 * 应用级服务发现的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI
public interface RegistryClusterIdentifier {
    /**
     * 实现 {@code providerKey} 时以URL为输入，返回 {@code String} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    String providerKey(URL url);

    /**
     * 实现 {@code consumerKey} 时以URL为输入，返回 {@code String} 类型的结果。
     *
     * @param url 本次操作使用的 URL
     */
    String consumerKey(URL url);

    /**
     * 读取扩展。相关处理委托给 {@code ScopeModelUtil.getExtensionLoader}。
     *
     * @param url 本次操作使用的 URL
     * @return 扩展
     */
    static RegistryClusterIdentifier getExtension(URL url) {
        ExtensionLoader<RegistryClusterIdentifier> loader =
                ScopeModelUtil.getExtensionLoader(RegistryClusterIdentifier.class, url.getScopeModel());
        return loader.getExtension(url.getParameter(REGISTRY_CLUSTER_TYPE_KEY, "default"));
    }
}
