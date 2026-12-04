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

import java.util.concurrent.Executor;

/**
 * RPC 调用中的 {@code DefaultExecutorSupport}。
 * 承接 {@link org.apache.dubbo.rpc.executor.ExecutorSupport} 的约定。
 */
public class DefaultExecutorSupport implements ExecutorSupport {
    /** 执行器仓库。 */
    private final ExecutorRepository executorRepository;

    private final URL url;

    /**
     * 构造时保存URL。
     *
     * @param url 本次操作使用的 URL
     */
    public DefaultExecutorSupport(URL url) {
        this.url = url;
        this.executorRepository = ExecutorRepository.getInstance(url.getOrDefaultApplicationModel());
    }

    /**
     * 读取执行器。结果取自 {@code executorRepository.getExecutor(url)}。
     *
     * @param data 数据
     * @see org.apache.dubbo.rpc.executor.ExecutorSupport#getExecutor
     */
    @Override
    public Executor getExecutor(Object data) {
        return executorRepository.getExecutor(url);
    }
}
