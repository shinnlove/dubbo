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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.filter;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 测试使用的 {@code TraceFilter}，以 {@code ContainerRequestFilter} 作为协作契约。
 */
@Priority(Priorities.USER)
public class TraceFilter implements ContainerRequestFilter, ContainerResponseFilter {
    /** 记录 TraceFilter 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(TraceFilter.class);

    /**
     * 相关处理委托给 {@code requestContext.getUriInfo}。
     *
     * @param requestContext 请求上下文
     */
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        logger.info("Request filter invoked: {}", requestContext.getUriInfo().getAbsolutePath());
    }

    /**
     * 相关处理委托给 {@code containerResponseContext.setEntity}。
     */
    @Override
    public void filter(
            ContainerRequestContext containerRequestContext, ContainerResponseContext containerResponseContext)
            throws IOException {
        containerResponseContext.setEntity("response-filter");
        logger.info("Response filter invoked.");
    }
}
