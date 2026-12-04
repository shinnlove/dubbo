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
package org.apache.dubbo.rpc.protocol.tri.rest.filter;

import org.apache.dubbo.common.logger.Logger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter.Listener;

/**
 * 测试使用的 {@code TestRestFilter}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter} 作为协作契约。
 */
public class TestRestFilter implements RestFilter, Listener {

    /** 记录 TestRestFilter 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(TestRestFilter.class);

    /** 保存 {@link #getPriority} 返回的值。 */
    private final int priority;

    /** 保存 {@link #getPatterns} 返回的值。 */
    private final String[] patterns;

    /**
     * 沿用本类的构造流程，以 {@code 50} 作为委托参数。
     */
    public TestRestFilter() {
        this(50);
    }

    /**
     * 构造时保存优先级、{@code patterns}。
     *
     * @param priority 优先级
     */
    public TestRestFilter(int priority, String... patterns) {
        this.priority = priority;
        this.patterns = patterns;
    }

    /**
     * 读取优先级。
     *
     * @return 优先级
     */
    @Override
    public int getPriority() {
        return priority;
    }

    /**
     * 返回字段 {@code patterns}。
     */
    @Override
    public String[] getPatterns() {
        return patterns;
    }

    /**
     * 相关处理委托给 {@code request.path}。
     *
     * @param request 请求
     * @param response 响应
     * @param chain 链
     */
    @Override
    public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
        LOGGER.info("{} path '{}' doFilter", request.path(), this);
        chain.doFilter(request, response);
    }

    /**
     * 处理响应。相关处理委托给 {@code request.path}。
     *
     * @param result 结果
     * @param request 请求
     * @param response 响应
     */
    @Override
    public void onResponse(Result result, HttpRequest request, HttpResponse response) throws Exception {
        LOGGER.info("{} path '{}' onResponse", request.path(), this);
    }

    /**
     * 处理错误。相关处理委托给 {@code request.path}。
     *
     * @param request 请求
     * @param response 响应
     */
    @Override
    public void onError(Throwable t, HttpRequest request, HttpResponse response) throws Exception {
        LOGGER.info("{} path '{}' onError", request.path(), this);
    }
}
