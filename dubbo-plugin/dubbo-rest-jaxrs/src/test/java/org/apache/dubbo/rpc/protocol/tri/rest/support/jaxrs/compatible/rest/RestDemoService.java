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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * 供JAX-RS 注解适配测试使用的 {@code RestDemoService}。可从 {@code hello} 访问这个对象。
 */
@Path("/demoService")
public interface RestDemoService {
    /**
     * 测试服务的 {@code hello} 契约。调用方接收 {@code Integer} 类型的结果。
     */
    @GET
    @Path("/hello")
    Integer hello(@QueryParam("a") Integer a, @QueryParam("b") Integer b);

    /**
     * 测试服务的 {@code findUserById} 契约。调用方接收 {@code Response} 类型的结果。
     *
     * @param id 标识
     */
    @GET
    @Path("/findUserById")
    Response findUserById(@QueryParam("id") Integer id);

    /**
     * 测试服务的 {@code error} 契约。调用方接收 {@code String} 类型的结果。
     */
    @GET
    @Path("/error")
    String error();

    /**
     * 测试服务的 {@code sayHello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @POST
    @Path("/say")
    @Consumes({MediaType.TEXT_PLAIN})
    String sayHello(String name);

    /**
     * 测试服务的 {@code testFormBody} 契约。调用方接收 {@code Long} 类型的结果。
     *
     * @param number 数值
     */
    @POST
    @Path("number")
    @Produces({MediaType.APPLICATION_FORM_URLENCODED})
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED})
    Long testFormBody(@FormParam("number") Long number);

    /**
     * 测试服务的 {@code isCalled} 契约。调用方接收 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isCalled();

    /**
     * 测试服务的 {@code deleteUserByUid} 契约。调用方接收 {@code String} 类型的结果。
     */
    @DELETE
    @Path("{uid}")
    String deleteUserByUid(@PathParam("uid") String uid);

    /**
     * 测试服务的 {@code deleteUserById} 契约。调用方接收 {@code Response} 类型的结果。
     */
    @DELETE
    @Path("/deleteUserById/{uid}")
    public Response deleteUserById(@PathParam("uid") String uid);
}
