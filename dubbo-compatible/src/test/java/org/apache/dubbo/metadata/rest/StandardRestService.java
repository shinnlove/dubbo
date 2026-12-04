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
package org.apache.dubbo.metadata.rest;

import org.apache.dubbo.config.annotation.DubboService;

import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试使用的 {@code StandardRestService}，以 {@link org.apache.dubbo.metadata.rest.RestService} 作为协作契约。
 *
 * JAX-RS {@link RestService}
 */
@DubboService(
        version = "3.0.0",
        protocol = {"dubbo", "rest"},
        group = "standard")
@Path("/")
public class StandardRestService implements RestService {

    /**
     * 返回路径中使用 {@code param} 作为结果。
     *
     * @param param 参数
     */
    @Override
    @Path("param")
    @GET
    public String param(@QueryParam("param") String param) {
        return param;
    }

    /**
     * 返回路径中使用 {@code a + b} 作为结果。
     */
    @Override
    @Path("params")
    @POST
    public String params(@QueryParam("a") int a, @QueryParam("b") String b) {
        return a + b;
    }

    /**
     * 返回路径中使用 {@code result} 作为结果。
     *
     * @param header 首部
     * @param param 参数
     */
    @Override
    @Path("headers")
    @GET
    public String headers(
            @HeaderParam("h") String header, @HeaderParam("h2") String header2, @QueryParam("v") Integer param) {
        String result = header + " , " + header2 + " , " + param;
        return result;
    }

    /**
     * 返回路径中使用 {@code result} 作为结果。
     *
     * @param param 参数
     */
    @Override
    @Path("path-variables/{p1}/{p2}")
    @GET
    public String pathVariables(
            @PathParam("p1") String path1, @PathParam("p2") String path2, @QueryParam("v") String param) {
        String result = path1 + " , " + path2 + " , " + param;
        return result;
    }

    // @CookieParam does not support : https://github.com/OpenFeign/feign/issues/913
    // @CookieValue also does not support

    /**
     * 结果取自 {@code String.valueOf(form)}。
     */
    @Override
    @Path("form")
    @POST
    public String form(@FormParam("f") String form) {
        return String.valueOf(form);
    }

    /**
     * 相关处理委托给 {@code user.setId}。
     *
     * @param data 数据
     * @param param 参数
     */
    @Override
    @Path("request/body/map")
    @POST
    @Produces("application/json;charset=UTF-8")
    public User requestBodyMap(Map<String, Object> data, @QueryParam("param") String param) {
        User user = new User();
        user.setId(((Integer) data.get("id")).longValue());
        user.setName((String) data.get("name"));
        user.setAge((Integer) data.get("age"));
        return user;
    }

    /**
     * 通过 {@code map} 记录键值映射。
     */
    @Path("request/body/user")
    @POST
    @Override
    @Consumes("application/json;charset=UTF-8")
    public Map<String, Object> requestBodyUser(User user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("name", user.getName());
        map.put("age", user.getAge());
        return map;
    }
}
