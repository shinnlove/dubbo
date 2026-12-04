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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring.service;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.protocol.tri.rest.service.Book;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.Group;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.UserEx;

import java.util.List;
import java.util.Map;

import io.grpc.health.v1.HealthCheckRequest;
import io.grpc.health.v1.HealthCheckResponse;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 供Spring 风格的 REST 接口适配测试使用的 {@code SpringDemoService}。
 * 可从 {@code hello} 访问这个对象。
 */
@RequestMapping("/spring")
public interface SpringDemoService {

    /**
     * 测试服务的 {@code hello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping
    String hello(String name);

    /**
     * 测试服务的 {@code argTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping
    String argTest(String name, int age);

    /**
     * 测试服务的 {@code beanArgTest} 契约。调用方接收 {@code Book} 类型的结果。
     */
    @RequestMapping
    Book beanArgTest(@RequestBody(required = false) Book book, Integer quote);

    /**
     * 测试服务的 {@code beanArgTest2} 契约。调用方接收 {@code Book} 类型的结果。
     */
    @RequestMapping
    Book beanArgTest2(@RequestBody Book book);

    /**
     * 测试服务的 {@code advanceBeanArgTest} 契约。调用方接收 {@code UserEx} 类型的结果。
     */
    @RequestMapping("/bean")
    UserEx advanceBeanArgTest(UserEx user);

    /**
     * 测试服务的 {@code listArgBodyTest} 契约。调用方接收 {@code List<Integer>} 类型的结果。
     *
     * @param list 列表
     */
    @RequestMapping
    List<Integer> listArgBodyTest(@RequestBody List<Integer> list, int age);

    /**
     * 测试服务的 {@code listArgBodyTest2} 契约。调用方接收 {@code List<Integer>} 类型的结果。
     *
     * @param list 列表
     */
    @RequestMapping
    List<Integer> listArgBodyTest2(List<Integer> list, int age);

    /**
     * 测试服务的 {@code mapArgBodyTest} 契约。
     * 调用方接收 {@code Map<Integer, List<Long>>} 类型的结果。
     *
     * @param map 映射表
     */
    @RequestMapping
    Map<Integer, List<Long>> mapArgBodyTest(@RequestBody Map<Integer, List<Long>> map, int age);

    /**
     * 测试服务的 {@code mapArgBodyTest2} 契约。
     * 调用方接收 {@code Map<Integer, List<Long>>} 类型的结果。
     *
     * @param map 映射表
     */
    @RequestMapping
    Map<Integer, List<Long>> mapArgBodyTest2(Map<Integer, List<Long>> map, int age);

    /**
     * 测试服务的 {@code beanBodyTest} 契约。调用方接收 {@code List<Group>} 类型的结果。
     */
    @RequestMapping
    List<Group> beanBodyTest(@RequestBody List<Group> groups, int age);

    /**
     * 测试服务的 {@code beanBodyTest2} 契约。调用方接收 {@code List<Group>} 类型的结果。
     */
    @RequestMapping
    List<Group> beanBodyTest2(List<Group> groups, int age);

    /**
     * 测试服务的 {@code multiValueMapTest} 契约。
     * 调用方接收 {@code MultiValueMap<String, Integer>} 类型的结果。
     *
     * @param params 参数集合
     */
    @RequestMapping
    MultiValueMap<String, Integer> multiValueMapTest(MultiValueMap<String, Integer> params);

    /**
     * 测试服务的 {@code buy} 契约。调用方接收 {@code Book} 类型的结果。
     */
    @RequestMapping
    Book buy(Book book);

    /**
     * 测试服务的 {@code buy} 契约。调用方接收 {@code Book} 类型的结果。
     *
     * @param count 数量
     */
    @RequestMapping("/buy2")
    Book buy(Book book, int count);

    /**
     * 测试服务的 {@code say} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     * @param count 数量
     */
    @RequestMapping
    String say(String name, Long count);

    /**
     * 测试服务的 {@code say} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping
    String say(String name);

    /**
     * 测试服务的 {@code argNameTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping
    String argNameTest(String name);

    /**
     * 测试服务的 {@code pbServerStream} 契约。
     *
     * @param request 请求
     */
    @RequestMapping
    void pbServerStream(@RequestBody HealthCheckRequest request, StreamObserver<HealthCheckResponse> responseObserver);

    /**
     * 测试服务的 {@code springPathVariableTest} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping("/pathVariableTest/{name}")
    String springPathVariableTest(@PathVariable("name") String name);
}
