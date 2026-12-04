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
package org.apache.dubbo.rpc.cluster.router.condition.config;

import org.apache.dubbo.common.URL;

/**
 * 消费者的候选地址路由中的 {@code AppStateRouter}。
 * 承接 {@link org.apache.dubbo.rpc.cluster.router.condition.config.ListenableStateRouter} 的约定。
 *
 * Application level router, "application.condition-router"
 */
public class AppStateRouter<T> extends ListenableStateRouter<T> {
    /** 字符串常量，取值为 {@code "APP_ROUTER"}。 */
    public static final String NAME = "APP_ROUTER";

    /**
     * 将 {@code url, url.getApplication()} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     */
    public AppStateRouter(URL url) {
        super(url, url.getApplication());
    }
}
