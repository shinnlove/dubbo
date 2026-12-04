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
package org.apache.dubbo.registry.retry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.timer.Timeout;
import org.apache.dubbo.registry.support.FailbackRegistry;

/**
 * 服务注册与发现中的任务。
 * 承接 {@link org.apache.dubbo.registry.retry.AbstractRetryTask} 的约定。
 */
public final class FailedUnregisteredTask extends AbstractRetryTask {

    /** 字符串常量，取值为 {@code "retry unregister"}。 */
    private static final String NAME = "retry unregister";

    /**
     * 将 {@code url, registry, NAME} 传给父类构造器。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     */
    public FailedUnregisteredTask(URL url, FailbackRegistry registry) {
        super(url, registry, NAME);
    }

    /**
     * 相关处理委托给 {@code registry.removeFailedUnregisteredTask}。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     * @param timeout 超时时间
     * @see org.apache.dubbo.registry.retry.AbstractRetryTask#doRetry
     */
    @Override
    protected void doRetry(URL url, FailbackRegistry registry, Timeout timeout) {
        registry.doUnregister(url);
        registry.removeFailedUnregisteredTask(url);
    }
}
