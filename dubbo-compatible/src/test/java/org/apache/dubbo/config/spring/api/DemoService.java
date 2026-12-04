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
package org.apache.dubbo.config.spring.api;

/**
 * 供Spring 容器中的服务配置测试使用的 {@code DemoService}。可从 {@code sayName} 访问这个对象。
 */
public interface DemoService {

    /**
     * 测试服务的 {@code sayName} 契约。调用方接收 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String sayName(String name);

    /**
     * 测试服务的 {@code getBox} 契约。调用方接收 {@code Box} 类型的结果。
     */
    Box getBox();
}
