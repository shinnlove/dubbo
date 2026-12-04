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
package org.apache.dubbo.springboot.demo;

import java.util.concurrent.CompletableFuture;

/**
 * 示例服务的接口。调用方可通过 {@code sayHello} 使用这一契约。
 */
public interface DemoService {

    /**
     * 实现 {@code sayHello} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    String sayHello(String name);

    /**
     * 结果取自 {@code CompletableFuture.completedFuture(sayHello(name))}。
     *
     * @param name 名称
     * @return 表示后续完成结果的 Future
     */
    default CompletableFuture<String> sayHelloAsync(String name) {
        return CompletableFuture.completedFuture(sayHello(name));
    }
}
