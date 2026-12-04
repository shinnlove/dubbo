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
package org.apache.dubbo.rpc.protocol.tri.rest.service;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.remoting.http12.HttpMethods;
import org.apache.dubbo.remoting.http12.rest.Mapping;
import org.apache.dubbo.remoting.http12.rest.Param;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.Group;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.UserEx;

import java.util.List;
import java.util.Map;

import io.grpc.health.v1.HealthCheckRequest;
import io.grpc.health.v1.HealthCheckResponse;

import static org.apache.dubbo.remoting.http12.rest.ParamType.Body;
import static org.apache.dubbo.remoting.http12.rest.ParamType.PathVariable;

/**
 * 供Triple 协议调用测试使用的 {@code DemoService}。可从 {@code hello} 访问这个对象。
 */
@Mapping("/")
public interface DemoService {

    /**
     * 测试服务的 {@code hello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String hello(String name);

    /**
     * 测试服务的 {@code argTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String argTest(String name, int age);

    /**
     * 测试服务的 {@code beanArgTest} 契约。调用方接收 {@code Book} 类型的结果。
     */
    Book beanArgTest(Book book, Integer quote);

    /**
     * 测试服务的 {@code beanArgTest2} 契约。调用方接收 {@code Book} 类型的结果。
     */
    Book beanArgTest2(Book book);

    /**
     * 测试服务的 {@code advanceBeanArgTest} 契约。调用方接收 {@code UserEx} 类型的结果。
     */
    @Mapping("/bean")
    UserEx advanceBeanArgTest(UserEx user);

    /**
     * 测试服务的 {@code listArgBodyTest} 契约。调用方接收 {@code List<Integer>} 类型的结果。
     *
     * @param list 列表
     */
    List<Integer> listArgBodyTest(@Param(type = Body) List<Integer> list, int age);

    /**
     * 测试服务的 {@code listArgBodyTest2} 契约。调用方接收 {@code List<Integer>} 类型的结果。
     *
     * @param list 列表
     */
    List<Integer> listArgBodyTest2(List<Integer> list, int age);

    /**
     * 测试服务的 {@code mapArgBodyTest} 契约。
     * 调用方接收 {@code Map<Integer, List<Long>>} 类型的结果。
     *
     * @param map 映射表
     */
    Map<Integer, List<Long>> mapArgBodyTest(@Param(type = Body) Map<Integer, List<Long>> map, int age);

    /**
     * 测试服务的 {@code mapArgBodyTest2} 契约。
     * 调用方接收 {@code Map<Integer, List<Long>>} 类型的结果。
     *
     * @param map 映射表
     */
    Map<Integer, List<Long>> mapArgBodyTest2(Map<Integer, List<Long>> map, int age);

    /**
     * 测试服务的 {@code beanBodyTest} 契约。调用方接收 {@code List<Group>} 类型的结果。
     */
    List<Group> beanBodyTest(@Param(type = Body) List<Group> groups, int age);

    /**
     * 测试服务的 {@code beanBodyTest2} 契约。调用方接收 {@code List<Group>} 类型的结果。
     */
    List<Group> beanBodyTest2(List<Group> groups, int age);

    /**
     * 测试服务的 {@code buy} 契约。调用方接收 {@code Book} 类型的结果。
     */
    Book buy(Book book);

    /**
     * 测试服务的 {@code buy} 契约。调用方接收 {@code Book} 类型的结果。
     *
     * @param count 数量
     */
    @Mapping("/buy2")
    Book buy(Book book, int count);

    /**
     * 测试服务的 {@code say} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     * @param count 数量
     */
    String say(String name, Long count);

    /**
     * 测试服务的 {@code say} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String say(String name);

    /**
     * 测试服务的 {@code argNameTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String argNameTest(String name);

    /**
     * 测试服务的 {@code pbServerStream} 契约。
     *
     * @param request 请求
     */
    void pbServerStream(HealthCheckRequest request, StreamObserver<HealthCheckResponse> responseObserver);

    /**
     * 测试服务的 {@code produceTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @Mapping(produces = "text/plain")
    String produceTest(String name);

    /**
     * 测试服务的 {@code mismatchTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @Mapping(method = HttpMethods.POST, consumes = "text/plain", produces = "text/plain", params = "name=world")
    String mismatchTest(String name);

    /**
     * 测试服务的 {@code pathVariableTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @Mapping("/pathVariableTest/{name}")
    String pathVariableTest(@Param(value = "name", type = PathVariable) String name);
}
