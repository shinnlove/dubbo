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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.service;

import javax.ws.rs.BeanParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MultivaluedMap;

import org.jboss.resteasy.annotations.Form;

/**
 * 供JAX-RS 注解适配测试使用的 {@code JaxrsDemoService}。可从 {@code formTest} 访问这个对象。
 */
public interface JaxrsDemoService {

    /**
     * 测试服务的 {@code formTest} 契约。调用方接收 {@code UserForm} 类型的结果。
     */
    @POST
    @Path("/formTest")
    UserForm formTest(@Form(prefix = "user") UserForm userForm);

    /**
     * 测试服务的 {@code getTest} 契约。调用方接收 {@code User} 类型的结果。
     */
    @POST
    @Path("/beanTest/{id}")
    User getTest(@BeanParam User user);

    /**
     * 测试服务的 {@code convertTest} 契约。调用方接收 {@code User} 类型的结果。
     */
    @GET
    @Path("/convertTest")
    User convertTest(@QueryParam("user") User user);

    /**
     * 测试服务的 {@code multiValueMapTest} 契约。
     * 调用方接收 {@code MultivaluedMap<String, Integer>} 类型的结果。
     *
     * @param params 参数集合
     */
    @POST
    @Path("/multivaluedMapTest")
    MultivaluedMap<String, Integer> multiValueMapTest(MultivaluedMap<String, Integer> params);

    /**
     * 测试服务的 {@code pathParamTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @GET
    @Path("/pathParamTest/{name}")
    String pathParamTest(@PathParam("name") String name);
}
