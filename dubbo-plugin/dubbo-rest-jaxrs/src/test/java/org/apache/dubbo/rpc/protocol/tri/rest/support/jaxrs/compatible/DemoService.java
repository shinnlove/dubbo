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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible;

import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;

import java.util.List;
import java.util.Map;
import java.util.Set;

import io.netty.handler.codec.http.DefaultFullHttpRequest;
import org.jboss.resteasy.annotations.Form;

/**
 * 供JAX-RS 注解适配测试使用的 {@code DemoService}。可从 {@code hello} 访问这个对象。
 */
@Path("/demoService")
public interface DemoService {
    /**
     * 测试服务的 {@code hello} 契约。调用方接收 {@code Integer} 类型的结果。
     */
    @GET
    @Path("/hello")
    Integer hello(@QueryParam("a") Integer a, @QueryParam("b") Integer b);

    /**
     * 测试服务的 {@code error} 契约。调用方接收 {@code String} 类型的结果。
     */
    @GET
    @Path("/error")
    @Consumes({MediaType.TEXT_PLAIN})
    @Produces({MediaType.TEXT_PLAIN})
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
    Long testFormBody(@FormParam("number") Long number);

    /**
     * 测试服务的 {@code isCalled} 契约。调用方接收 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isCalled();

    /**
     * 测试服务的 {@code primitiveInt} 契约。调用方接收 {@code int} 类型的结果。
     */
    @GET
    @Path("/primitive")
    int primitiveInt(@QueryParam("a") int a, @QueryParam("b") int b);

    /**
     * 测试服务的 {@code primitiveLong} 契约。调用方接收 {@code long} 类型的结果。
     */
    @GET
    @Path("/primitiveLong")
    long primitiveLong(@QueryParam("a") long a, @QueryParam("b") Long b);

    /**
     * 测试服务的 {@code primitiveByte} 契约。调用方接收 {@code long} 类型的结果。
     */
    @GET
    @Path("/primitiveByte")
    long primitiveByte(@QueryParam("a") byte a, @QueryParam("b") Long b);

    /**
     * 测试服务的 {@code primitiveShort} 契约。调用方接收 {@code long} 类型的结果。
     */
    @POST
    @Path("/primitiveShort")
    long primitiveShort(@QueryParam("a") short a, @QueryParam("b") Long b, int c);

    /**
     * 测试服务的 {@code request} 契约。
     *
     * @param defaultFullHttpRequest 默认完整HTTP请求
     */
    @GET
    @Path("/request")
    void request(DefaultFullHttpRequest defaultFullHttpRequest);

    /**
     * 测试服务的 {@code testMapParam} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param params 参数集合
     */
    @GET
    @Path("testMapParam")
    @Produces({MediaType.TEXT_PLAIN})
    @Consumes({MediaType.TEXT_PLAIN})
    String testMapParam(@QueryParam("test") Map<String, String> params);

    /**
     * 测试服务的 {@code testMapHeader} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param headers 首部集合
     */
    @GET
    @Path("testMapHeader")
    @Produces({MediaType.TEXT_PLAIN})
    @Consumes({MediaType.TEXT_PLAIN})
    String testMapHeader(@HeaderParam("test") Map<String, String> headers);

    /**
     * 测试服务的 {@code testMapForm} 契约。调用方接收 {@code List<String>} 类型的结果。
     *
     * @param params 参数集合
     */
    @POST
    @Path("testMapForm")
    @Produces({MediaType.APPLICATION_JSON})
    @Consumes({MediaType.APPLICATION_FORM_URLENCODED})
    List<String> testMapForm(MultivaluedMap<String, String> params);

    /**
     * 测试服务的 {@code header} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param header 首部
     */
    @POST
    @Path("/header")
    @Consumes({MediaType.TEXT_PLAIN})
    String header(@HeaderParam("header") String header);

    /**
     * 测试服务的 {@code headerInt} 契约。调用方接收 {@code int} 类型的结果。
     *
     * @param header 首部
     */
    @POST
    @Path("/headerInt")
    @Consumes({MediaType.TEXT_PLAIN})
    int headerInt(@HeaderParam("header") int header);

    /**
     * 测试服务的 {@code noStringParam} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param param 参数
     */
    @POST
    @Path("/noStringParam")
    @Consumes({MediaType.TEXT_PLAIN})
    String noStringParam(@QueryParam("param") String param);

    /**
     * 测试服务的 {@code noStringHeader} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param header 首部
     */
    @POST
    @Path("/noStringHeader")
    @Consumes({MediaType.TEXT_PLAIN})
    String noStringHeader(@HeaderParam("header") String header);

    /**
     * 测试服务的 {@code noIntHeader} 契约。调用方接收 {@code int} 类型的结果。
     *
     * @param header 首部
     */
    @POST
    @Path("/noIntHeader")
    @Consumes({MediaType.TEXT_PLAIN})
    int noIntHeader(int header);

    /**
     * 测试服务的 {@code noIntParam} 契约。调用方接收 {@code int} 类型的结果。
     *
     * @param header 首部
     */
    @POST
    @Path("/noIntParam")
    @Consumes({MediaType.TEXT_PLAIN})
    int noIntParam(int header);

    /**
     * 测试服务的 {@code noBodyArg} 契约。调用方接收 {@code User} 类型的结果。
     */
    @POST
    @Path("/noBodyArg")
    @Consumes({MediaType.APPLICATION_JSON})
    User noBodyArg(User user);

    /**
     * 测试服务的 {@code list} 契约。调用方接收 {@code List<User>} 类型的结果。
     */
    @POST
    @Path("/list")
    List<User> list(List<User> users);

    /**
     * 测试服务的 {@code set} 契约。调用方接收 {@code Set<User>} 类型的结果。
     */
    @POST
    @Path("/set")
    Set<User> set(Set<User> users);

    /**
     * 测试服务的 {@code array} 契约。调用方接收 {@code User[]} 类型的结果。
     */
    @POST
    @Path("/array")
    User[] array(User[] users);

    /**
     * 测试服务的 {@code stringMap} 契约。调用方接收 {@code Map<String, User>} 类型的结果。
     */
    @POST
    @Path("/stringMap")
    Map<String, User> stringMap(Map<String, User> userMap);

    /**
     * 测试服务的 {@code userMap} 契约。调用方接收 {@code Map<User, User>} 类型的结果。
     */
    @POST
    @Path("/map")
    Map<User, User> userMap(Map<User, User> userMap);

    /**
     * 测试服务的 {@code formBody} 契约。调用方接收 {@code User} 类型的结果。
     */
    @POST
    @Path("/formBody")
    User formBody(@Form User user);
}
