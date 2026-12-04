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
package org.apache.dubbo.service;

import java.util.List;

/**
 * 供org.apache.dubbo.service测试使用的 {@code DemoService}。
 * 可从 {@code sayHello} 访问这个对象。
 */
public interface DemoService {
    /**
     * 测试服务的 {@code sayHello} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String sayHello(String name);

    /**
     * 测试服务的 {@code timestamp} 契约。调用方接收 {@code long} 类型的结果。
     */
    long timestamp();

    /**
     * 测试服务的 {@code getThreadName} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @return 线程名
     */
    String getThreadName();

    /**
     * 测试服务的 {@code getSize} 契约。调用方接收 {@code int} 类型的结果。
     *
     * @return 大小
     */
    int getSize(String[] strs);

    /**
     * 测试服务的 {@code getSize} 契约。调用方接收 {@code int} 类型的结果。
     *
     * @return 大小
     */
    int getSize(Object[] os);

    /**
     * 测试服务的 {@code invoke} 契约。调用方接收 {@code Object} 类型的结果。
     *
     * @param service 服务
     * @param method 方法
     */
    Object invoke(String service, String method) throws Exception;

    /**
     * 测试服务的 {@code stringLength} 契约。调用方接收 {@code int} 类型的结果。
     */
    int stringLength(String str);

    /**
     * 测试服务的 {@code enumlength} 契约。调用方接收 {@code Type} 类型的结果。
     *
     * @param types 类型集合
     */
    Type enumlength(Type... types);

    //  Type enumlength(Type type);

    /**
     * 测试服务的 {@code get} 契约。调用方接收 {@code String} 类型的结果。
     */
    String get(CustomArgument arg1);

    /**
     * 测试服务的 {@code getbyte} 契约。调用方接收 {@code byte} 类型的结果。
     *
     * @return 字节
     */
    byte getbyte(byte arg);

    /**
     * 测试服务的 {@code complexCompute} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param input 输入
     */
    String complexCompute(String input, ComplexObject co);

    /**
     * 测试服务的 {@code findComplexObject} 契约。调用方接收 {@code ComplexObject} 类型的结果。
     */
    ComplexObject findComplexObject(
            String var1, int var2, long l, String[] var3, List<Integer> var4, ComplexObject.TestEnum testEnum);
}
