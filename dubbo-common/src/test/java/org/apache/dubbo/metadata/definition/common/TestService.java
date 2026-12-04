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
package org.apache.dubbo.metadata.definition.common;

/**
 * 供服务元数据测试使用的 {@code TestService}。可从 {@code m1} 访问这个对象。
 *
 * 16/9/22.
 */
public interface TestService {
    /**
     * 测试服务的 {@code m1} 契约。
     *
     *
     * @param innerClass
     * @return
     */
    void m1(OuterClass.InnerClass innerClass);

    /**
     * 测试服务的 {@code m2} 契约。
     *
     *
     * @param a
     */
    void m2(int[] a);

    /**
     * 测试服务的 {@code m3} 契约。调用方接收 {@code ResultWithRawCollections} 类型的结果。
     *
     *
     * @param s1
     * @return
     */
    ResultWithRawCollections m3(String s1);

    /**
     * 测试服务的 {@code m4} 契约。
     *
     *
     * @param color
     */
    void m4(ColorEnum color);

    /**
     * 测试服务的 {@code m5} 契约。调用方接收 {@code ClassExtendsMap} 类型的结果。
     *
     *
     * @param s1
     * @return
     */
    ClassExtendsMap m5(String s1);
}
