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
package org.apache.dubbo.common.threadpool.manager;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.executor.ExecutorSupport;
import org.apache.dubbo.rpc.executor.IsolationExecutorSupportFactory;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ProviderModel;

import java.util.concurrent.ExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.SERVICE_EXECUTOR;
import static org.apache.dubbo.common.constants.CommonConstants.THREAD_NAME_KEY;

/**
 * 在 Dubbo SPI 配置中以 {@code isolation} 登记到 {@link org.apache.dubbo.common.threadpool.manager.ExecutorRepository}。
 * 所在模块负责线程池与任务调度。
 *
 * Thread pool isolation between services, that is, a service has its own thread pool and not interfere with each other
 */
public class IsolationExecutorRepository extends DefaultExecutorRepository {

    /**
     * 将 {@code applicationModel} 传给父类构造器。
     *
     * @param applicationModel 应用作用域模型
     */
    public IsolationExecutorRepository(ApplicationModel applicationModel) {
        super(applicationModel);
    }

    /**
     * 相关处理委托给 {@code url.putAttribute}。
     *
     * @param url 本次操作使用的 URL
     * @param executorCacheKey 执行器缓存键
     * @see org.apache.dubbo.common.threadpool.manager.DefaultExecutorRepository#setThreadNameIfAbsent
     */
    @Override
    protected URL setThreadNameIfAbsent(URL url, String executorCacheKey) {
        if (url.getParameter(THREAD_NAME_KEY) == null) {
            url = url.putAttribute(THREAD_NAME_KEY, "isolation-" + executorCacheKey);
        }
        return url;
    }

    /**
     * 读取提供者键。
     * {@code url.getAttributes().containsKey(SERVICE_EXECUTOR)} 成立时返回 {@code url.getServiceKey()}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.threadpool.manager.DefaultExecutorRepository#getProviderKey(org.apache.dubbo.common.URL)
     */
    @Override
    protected String getProviderKey(URL url) {
        if (url.getAttributes().containsKey(SERVICE_EXECUTOR)) {
            return url.getServiceKey();
        } else {
            return super.getProviderKey(url);
        }
    }

    /**
     * 读取提供者键。
     * {@code url.getAttributes().containsKey(SERVICE_EXECUTOR)} 成立时返回 {@code providerModel.getServiceKey()}。
     *
     * @param providerModel 提供者模型
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.threadpool.manager.DefaultExecutorRepository#getProviderKey(org.apache.dubbo.rpc.model.ProviderModel,org.apache.dubbo.common.URL)
     */
    @Override
    protected String getProviderKey(ProviderModel providerModel, URL url) {
        if (url.getAttributes().containsKey(SERVICE_EXECUTOR)) {
            return providerModel.getServiceKey();
        } else {
            return super.getProviderKey(url);
        }
    }

    /**
     * 创建执行器。
     * {@code executor instanceof ExecutorService} 成立时返回 {@code (ExecutorService) executor}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.threadpool.manager.DefaultExecutorRepository#createExecutor
     */
    @Override
    protected ExecutorService createExecutor(URL url) {
        Object executor = url.getAttributes().get(SERVICE_EXECUTOR);
        if (executor instanceof ExecutorService) {
            return (ExecutorService) executor;
        }
        return super.createExecutor(url);
    }

    /**
     * 读取执行器支持工具。
     * 结果取自 {@code IsolationExecutorSupportFactory.getIsolationExecutorSupport(url)}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.threadpool.manager.DefaultExecutorRepository#getExecutorSupport
     */
    @Override
    public ExecutorSupport getExecutorSupport(URL url) {
        return IsolationExecutorSupportFactory.getIsolationExecutorSupport(url);
    }
}
