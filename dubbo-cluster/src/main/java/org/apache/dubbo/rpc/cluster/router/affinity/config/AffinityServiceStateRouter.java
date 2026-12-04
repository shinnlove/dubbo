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
package org.apache.dubbo.rpc.cluster.router.affinity.config;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;

/**
 * 消费者的候选地址路由中的 {@code AffinityServiceStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.affinity.config.AffinityListenableStateRouter} 的约定。
 *
 * Service level router, "server-unique-name.affinity-router"
 */
public class AffinityServiceStateRouter<T> extends AffinityListenableStateRouter<T> {
    /** 字符串常量，取值为 {@code "AFFINITY_SERVICE_ROUTER"}。 */
    public static final String NAME = "AFFINITY_SERVICE_ROUTER";

    /**
     * 将 {@code url, DynamicConfiguration.getRuleKey(url)} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public AffinityServiceStateRouter(URL url) {
        super(url, DynamicConfiguration.getRuleKey(url));
    }
}
