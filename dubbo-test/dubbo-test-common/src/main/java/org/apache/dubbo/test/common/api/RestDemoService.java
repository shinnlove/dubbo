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
package org.apache.dubbo.test.common.api;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

/**
 * 测试基础设施的接口。调用方可通过 {@code hello} 使用这一契约。
 */
@Path("/demoService")
public interface RestDemoService {
    /**
     * 实现 {@code hello} 时以{@code a}、{@code b}为输入，返回 {@code Integer} 类型的结果。
     */
    @GET
    @Path("/hello")
    Integer hello(@QueryParam("a") Integer a, @QueryParam("b") Integer b);

    /**
     * 实现 {@code error} 时返回 {@code String} 类型的结果。
     */
    @GET
    @Path("/error")
    String error();

    /**
     * 实现 {@code sayHello} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @POST
    @Path("/say")
    @Consumes({MediaType.TEXT_PLAIN})
    String sayHello(String name);

    /**
     * 读取远端应用名称。
     *
     * @return 远端应用名称
     */
    @GET
    @Path("/getRemoteApplicationName")
    String getRemoteApplicationName();
}
