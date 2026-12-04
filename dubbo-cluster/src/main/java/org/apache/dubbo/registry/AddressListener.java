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
package org.apache.dubbo.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.rpc.cluster.Directory;

import java.util.List;

/**
 * 服务注册与发现的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(scope = ExtensionScope.MODULE)
public interface AddressListener {

    /**
     * 实现 {@code notify} 时以地址集合、消费者URL为输入，返回 {@code List<URL>} 类型的结果。
     *
     * processing when receiving the address list
     *
     * @param addresses         provider address list
     * @param consumerUrl
     * @param registryDirectory
     */
    List<URL> notify(List<URL> addresses, URL consumerUrl, Directory registryDirectory);

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param consumerUrl 消费者URL
     * @param registryDirectory 注册中心调用目录
     */
    default void destroy(URL consumerUrl, Directory registryDirectory) {}
}
