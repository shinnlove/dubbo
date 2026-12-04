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
package org.apache.dubbo.rpc.executor;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.rpc.model.FrameworkServiceRepository;
import org.apache.dubbo.rpc.model.ProviderModel;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * RPC 调用中的 {@code AbstractIsolationExecutorSupport}。
 * 承接 {@link org.apache.dubbo.rpc.executor.ExecutorSupport} 的约定。
 */
public abstract class AbstractIsolationExecutorSupport implements ExecutorSupport {
    private final URL url;

    /** 执行器仓库。 */
    private final ExecutorRepository executorRepository;

    /** 框架服务仓库。 */
    private final FrameworkServiceRepository frameworkServiceRepository;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public AbstractIsolationExecutorSupport(URL url) {
        this.url = url;
        this.executorRepository = ExecutorRepository.getInstance(url.getOrDefaultApplicationModel());
        this.frameworkServiceRepository = url.getOrDefaultFrameworkModel().getServiceRepository();
    }

    /**
     * 读取执行器。提供者模型为空时返回 {@code executorRepository.getExecutor(url)}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.executor.ExecutorSupport#getExecutor
     */
    @Override
    public Executor getExecutor(Object data) {

        ProviderModel providerModel = getProviderModel(data);
        if (providerModel == null) {
            return executorRepository.getExecutor(url);
        }

        List<URL> serviceUrls = providerModel.getServiceUrls();
        if (serviceUrls == null || serviceUrls.isEmpty()) {
            return executorRepository.getExecutor(url);
        }

        for (URL serviceUrl : serviceUrls) {
            if (serviceUrl.getProtocol().equals(url.getProtocol()) && serviceUrl.getPort() == url.getPort()) {
                return executorRepository.getExecutor(providerModel, serviceUrl);
            }
        }
        return executorRepository.getExecutor(providerModel, serviceUrls.get(0));
    }

    /**
     * 读取服务键。该实现固定返回 {@code null}。
     *
     * @param data 数据
     * @return 服务键
     */
    protected String getServiceKey(Object data) {
        return null;
    }

    /**
     * 读取提供者模型。其中读取服务键的步骤交给 {@link #getServiceKey}。
     *
     * @param data 数据
     * @return 提供者模型
     */
    protected ProviderModel getProviderModel(Object data) {
        String serviceKey = getServiceKey(data);
        return serviceKey == null ? null : frameworkServiceRepository.lookupExportedService(serviceKey);
    }
}
