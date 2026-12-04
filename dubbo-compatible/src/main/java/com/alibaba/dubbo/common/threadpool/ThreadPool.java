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
package com.alibaba.dubbo.common.threadpool;

import org.apache.dubbo.common.URL;

import java.util.concurrent.Executor;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.common.threadpool.ThreadPool}。
 */
@Deprecated
public interface ThreadPool extends org.apache.dubbo.common.threadpool.ThreadPool {

    /**
     * 读取执行器。
     *
     * @param url 本次操作使用的 URL
     * @return 执行器
     */
    Executor getExecutor(com.alibaba.dubbo.common.URL url);

    /**
     * 读取执行器。
     * 结果取自 {@code getExecutor(new com.alibaba.dubbo.common.DelegateURL(url))}。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.common.threadpool.ThreadPool#getExecutor
     */
    @Override
    default Executor getExecutor(URL url) {
        return getExecutor(new com.alibaba.dubbo.common.DelegateURL(url));
    }
}
