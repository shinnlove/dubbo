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
package org.apache.dubbo.springboot.demo.servlet;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;

import java.util.concurrent.CompletableFuture;

/**
 * 示例服务的接口。调用方可通过 {@code sayHello} 使用这一契约。
 */
public interface GreeterService {

    /**
     * 实现 {@code sayHello} 时以请求为输入，返回 {@code HelloReply} 类型的结果。
     *
     * Sends a greeting
     *
     * @param request 请求
     */
    HelloReply sayHello(HelloRequest request);

    /**
     * 实现 {@code sayHelloAsync} 时以请求为输入，返回 {@code CompletableFuture<String>} 类型的结果。
     *
     * Sends a greeting asynchronously
     *
     * @param request 请求
     * @return 表示后续完成结果的 Future
     */
    CompletableFuture<String> sayHelloAsync(String request);

    /**
     * 实现 {@code sayHelloServerStream} 时以请求、{@code responseObserver}为输入。
     *
     * Sends a greeting with server streaming
     *
     * @param request 请求
     */
    void sayHelloServerStream(HelloRequest request, StreamObserver<HelloReply> responseObserver);

    /**
     * 实现 {@code sayHelloServerStreamNoParameter} 时以{@code responseObserver}为输入。
     */
    void sayHelloServerStreamNoParameter(StreamObserver<HelloReply> responseObserver);

    /**
     * 实现 {@code sayHelloServerStreamSSE} 时以{@code responseObserver}为输入。
     */
    void sayHelloServerStreamSSE(StreamObserver<ServerSentEvent<HelloReply>> responseObserver);

    /**
     * 实现 {@code sayHelloBiStream} 时以{@code responseObserver}为输入，返回 {@code StreamObserver<HelloRequest>} 类型的结果。
     *
     * Sends greetings with bi streaming
     */
    StreamObserver<HelloRequest> sayHelloBiStream(StreamObserver<HelloReply> responseObserver);
}
