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
package com.alibaba.dubbo.rpc.cluster;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.cluster.Router;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.cluster.RouterFactory}。
 */
@Deprecated
public interface RouterFactory extends org.apache.dubbo.rpc.cluster.RouterFactory {

    /**
     * 读取路由器。
     *
     * @param url 本次操作使用的 URL
     * @return 路由器
     */
    com.alibaba.dubbo.rpc.cluster.Router getRouter(com.alibaba.dubbo.common.URL url);

    /**
     * 读取路由器。
     * 结果取自 {@code this.getRouter(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.cluster.RouterFactory#getRouter
     */
    @Override
    default Router getRouter(URL url) {
        return this.getRouter(new com.alibaba.dubbo.common.DelegateURL(url));
    }
}
