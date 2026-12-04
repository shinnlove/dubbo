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
package org.apache.dubbo.rpc.protocol.tri.rest.support.spring.compatible;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 供Spring 风格的 REST 接口适配测试使用的 {@code SpringRestDemoService}。
 * 可从 {@code hello} 访问这个对象。
 */
@RequestMapping("/demoService")
public interface SpringRestDemoService {
    /**
     * 测试服务的 {@code hello} 契约。调用方接收 {@code Integer} 类型的结果。
     */
    @RequestMapping(value = "/hello", method = RequestMethod.GET)
    Integer hello(@RequestParam Integer a, @RequestParam Integer b);

    /**
     * 测试服务的 {@code error} 契约。调用方接收 {@code String} 类型的结果。
     */
    @RequestMapping(value = "/error", method = RequestMethod.GET, consumes = MediaType.TEXT_PLAIN_VALUE)
    String error();

    /**
     * 测试服务的 {@code sayHello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @RequestMapping(value = "/sayHello", method = RequestMethod.POST, consumes = MediaType.TEXT_PLAIN_VALUE)
    String sayHello(String name);

    /**
     * 测试服务的 {@code isCalled} 契约。调用方接收 {@code boolean} 类型的结果。
     *
     * @return 条件是否成立
     */
    boolean isCalled();

    /**
     * 测试服务的 {@code testFormBody} 契约。调用方接收 {@code String} 类型的结果。
     */
    @RequestMapping(
            value = "/testFormBody",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE,
            produces = MediaType.TEXT_PLAIN_VALUE)
    String testFormBody(@RequestBody User user);

    /**
     * 测试服务的 {@code testFormMapBody} 契约。调用方接收 {@code List<String>} 类型的结果。
     *
     * @param map 映射表
     */
    @RequestMapping(
            value = "/testFormMapBody",
            method = RequestMethod.POST,
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    List<String> testFormMapBody(@RequestBody LinkedMultiValueMap map);

    /**
     * 测试服务的 {@code testHeader} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param header 首部
     */
    @RequestMapping(value = "/testHeader", method = RequestMethod.POST, consumes = MediaType.TEXT_PLAIN_VALUE)
    String testHeader(@RequestHeader String header);

    /**
     * 测试服务的 {@code testHeaderInt} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param header 首部
     */
    @RequestMapping(value = "/testHeaderInt", method = RequestMethod.GET, consumes = MediaType.TEXT_PLAIN_VALUE)
    String testHeaderInt(@RequestHeader int header);

    /**
     * 测试服务的 {@code primitiveInt} 契约。调用方接收 {@code int} 类型的结果。
     */
    @RequestMapping(method = RequestMethod.GET, value = "/primitive")
    int primitiveInt(@RequestParam("a") int a, @RequestParam("b") int b);

    /**
     * 测试服务的 {@code primitiveLong} 契约。调用方接收 {@code long} 类型的结果。
     */
    @RequestMapping(method = RequestMethod.GET, value = "/primitiveLong")
    long primitiveLong(@RequestParam("a") long a, @RequestParam("b") Long b);

    /**
     * 测试服务的 {@code primitiveByte} 契约。调用方接收 {@code long} 类型的结果。
     */
    @RequestMapping(method = RequestMethod.GET, value = "/primitiveByte")
    long primitiveByte(@RequestParam("a") byte a, @RequestParam("b") Long b);

    /**
     * 测试服务的 {@code primitiveShort} 契约。调用方接收 {@code long} 类型的结果。
     */
    @RequestMapping(method = RequestMethod.POST, value = "/primitiveShort")
    long primitiveShort(@RequestParam("a") short a, @RequestParam("b") Long b, @RequestBody int c);
}
