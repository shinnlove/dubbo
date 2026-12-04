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
import org.apache.dubbo.common.utils.Assert;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.remoting.http12.rest.Mapping;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.Group;
import org.apache.dubbo.rpc.protocol.tri.rest.service.User.UserEx;

import java.util.List;
import java.util.Map;

import io.grpc.health.v1.HealthCheckRequest;
import io.grpc.health.v1.HealthCheckResponse;
import io.grpc.health.v1.HealthCheckResponse.ServingStatus;

/**
 * 测试使用的 {@code DemoServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.service.DemoService} 作为协作契约。
 */
public class DemoServiceImpl implements DemoService {

    /**
     * 返回路径中使用 {@code "hello " + name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String hello(String name) {
        return "hello " + name;
    }

    /**
     * 返回路径中使用 {@code name + " is " + age + " years old"} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String argTest(String name, int age) {
        return name + " is " + age + " years old";
    }

    /**
     * 相关处理委托给 {@code book.setPrice}。
     */
    @Override
    public Book beanArgTest(Book book, Integer quote) {
        if (book == null) {
            book = new Book();
        }
        if (quote != null) {
            book.setPrice(quote);
        }
        return book;
    }

    /**
     * 结果取自 {@code beanArgTest(book, null)}。
     */
    @Override
    public Book beanArgTest2(Book book) {
        return beanArgTest(book, null);
    }

    /**
     * 返回路径中使用 {@code user} 作为结果。
     */
    @Override
    public UserEx advanceBeanArgTest(UserEx user) {
        return user;
    }

    /**
     * 返回路径中使用 {@code list} 作为结果。
     *
     * @param list 列表
     */
    @Override
    public List<Integer> listArgBodyTest(List<Integer> list, int age) {
        Assert.assertTrue(age == 2, "age must be 2");
        return list;
    }

    /**
     * 结果取自 {@code listArgBodyTest(list, age)}。
     *
     * @param list 列表
     */
    @Override
    public List<Integer> listArgBodyTest2(List<Integer> list, int age) {
        return listArgBodyTest(list, age);
    }

    /**
     * 返回路径中使用 {@code map} 作为结果。
     *
     * @param map 映射表
     */
    @Override
    public Map<Integer, List<Long>> mapArgBodyTest(Map<Integer, List<Long>> map, int age) {
        Assert.assertTrue(age == 2, "age must be 2");
        return map;
    }

    /**
     * 结果取自 {@code mapArgBodyTest(map, age)}。
     *
     * @param map 映射表
     */
    @Override
    public Map<Integer, List<Long>> mapArgBodyTest2(Map<Integer, List<Long>> map, int age) {
        return mapArgBodyTest(map, age);
    }

    /**
     * 返回路径中使用 {@code groups} 作为结果。
     */
    @Override
    public List<Group> beanBodyTest(List<Group> groups, int age) {
        Assert.assertTrue(age == 2, "age must be 2");
        return groups;
    }

    /**
     * 结果取自 {@code beanBodyTest(groups, age)}。
     */
    @Override
    public List<Group> beanBodyTest2(List<Group> groups, int age) {
        return beanBodyTest(groups, age);
    }

    /**
     * 返回路径中使用 {@code book} 作为结果。
     */
    @Override
    public Book buy(Book book) {
        return book;
    }

    /**
     * 返回路径中使用 {@code book} 作为结果。
     *
     * @param count 数量
     */
    @Override
    public Book buy(Book book, int count) {
        return book;
    }

    /**
     * 该实现固定返回 {@code "2"}。
     *
     * @param name 名称
     * @param count 数量
     */
    @Override
    public String say(String name, Long count) {
        return "2";
    }

    /**
     * 该实现固定返回 {@code "1"}。
     *
     * @param name 名称
     */
    @Override
    public String say(String name) {
        return "1";
    }

    /**
     * 该实现固定返回 {@code "ok"}。
     */
    @Mapping
    public String noInterface() {
        return "ok";
    }

    /**
     * 该实现固定返回 {@code "ok"}。
     */
    public String noInterfaceAndMapping() {
        return "ok";
    }

    /**
     * 返回路径中使用 {@code name1} 作为结果。
     */
    @Override
    public String argNameTest(String name1) {
        return name1;
    }

    /**
     * 相关处理委托给 {@code request.getService}。
     *
     * @param request 请求
     */
    @Override
    public void pbServerStream(HealthCheckRequest request, StreamObserver<HealthCheckResponse> responseObserver) {
        String service = request.getService();
        if (StringUtils.isNotEmpty(service)) {
            int count = Integer.parseInt(service);
            for (int i = 0; i < count; i++) {
                responseObserver.onNext(HealthCheckResponse.newBuilder()
                        .setStatus(ServingStatus.SERVING)
                        .build());
            }
        }
        responseObserver.onCompleted();
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String produceTest(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String mismatchTest(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String pathVariableTest(String name) {
        return name;
    }
}
