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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest;

/**
 * 测试使用的 {@code HttpMethodServiceImpl}，以 {@link org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs.compatible.rest.HttpMethodService} 作为协作契约。
 */
public class HttpMethodServiceImpl implements HttpMethodService {

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloPost(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloDelete(String name) {
        return name;
    }

    /**
     * 该实现固定返回 {@code "hello"}。
     */
    @Override
    public String sayHelloHead() {
        return "hello";
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloGet(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloPut(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloPatch(String name) {
        return name;
    }

    /**
     * 返回路径中使用 {@code name} 作为结果。
     *
     * @param name 名称
     */
    @Override
    public String sayHelloOptions(String name) {
        return name;
    }
}
