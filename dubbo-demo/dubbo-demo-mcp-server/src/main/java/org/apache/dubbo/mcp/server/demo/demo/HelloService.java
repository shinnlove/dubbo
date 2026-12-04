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
package org.apache.dubbo.mcp.server.demo.demo;

import org.apache.dubbo.mcp.annotations.McpTool;
import org.apache.dubbo.remoting.http12.rest.Mapping;

/**
 * MCP 服务适配的接口。调用方可通过 {@code sayHello} 使用这一契约。
 */
@Mapping("")
public interface HelloService {
    /**
     * 实现 {@code sayHello} 时以名称为输入，返回 {@code String} 类型的结果。
     *
     * @param name 名称
     */
    @McpTool
    @Mapping("/hello")
    String sayHello(String name);

    /**
     * 实现 {@code greetComplex} 时以请求为输入，返回 {@code ComplexResponse} 类型的结果。
     *
     * @param request 请求
     */
    @McpTool
    @Mapping("/greetComplex")
    ComplexResponse greetComplex(ComplexRequest request);
}
