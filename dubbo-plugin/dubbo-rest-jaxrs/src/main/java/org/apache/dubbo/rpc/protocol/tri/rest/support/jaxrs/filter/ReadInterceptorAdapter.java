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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.filter;

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.rpc.protocol.tri.rest.filter.AbstractRestFilter;
import org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionAdapter;
import org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter;

import javax.ws.rs.ext.ReaderInterceptor;

/**
 * 在 Dubbo SPI 配置中以 {@code jaxrs-read-interceptor} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionAdapter}。
 * 所在模块负责JAX-RS 注解适配。
 */
@Activate(onClass = "javax.ws.rs.ext.ReaderInterceptor")
public final class ReadInterceptorAdapter implements RestExtensionAdapter<ReaderInterceptor> {

    /**
     * 检查当前状态。判定条件为 {@code extension instanceof ReaderInterceptor}。
     *
     * @param extension 扩展
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionAdapter#accept
     */
    @Override
    public boolean accept(Object extension) {
        return extension instanceof ReaderInterceptor;
    }

    /**
     * 新建并返回 {@code Filter}。
     *
     * @param extension 扩展
     * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestExtensionAdapter#adapt
     */
    @Override
    public RestFilter adapt(ReaderInterceptor extension) {
        return new Filter(extension);
    }

    /**
     * JAX-RS 注解适配中的过滤器。
     * 承接 {@link org.apache.dubbo.rpc.protocol.tri.rest.filter.AbstractRestFilter} 的约定。
     */
    private static final class Filter extends AbstractRestFilter<ReaderInterceptor> {

        /**
         * 将 {@code extension} 传给父类构造器。
         *
         * @param extension 扩展
         */
        public Filter(ReaderInterceptor extension) {
            super(extension);
        }

        /**
         * 将处理委托给下层对象。
         * 具体调用 {@code extension.aroundReadFrom(new ReaderInterceptorContextImpl(request, response, chain))}。
         *
         * @param request 请求
         * @param response 响应
         * @param chain 链
         * @see org.apache.dubbo.rpc.protocol.tri.rest.filter.RestFilter#doFilter
         */
        @Override
        public void doFilter(HttpRequest request, HttpResponse response, FilterChain chain) throws Exception {
            extension.aroundReadFrom(new ReaderInterceptorContextImpl(request, response, chain));
        }
    }
}
