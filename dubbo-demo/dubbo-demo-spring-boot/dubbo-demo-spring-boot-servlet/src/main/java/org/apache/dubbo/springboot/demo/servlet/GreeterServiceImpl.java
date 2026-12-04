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
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.remoting.http12.message.ServerSentEvent;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例服务中的 {@code GreeterServiceImpl}。
 * 承接 {@link org.apache.dubbo.springboot.demo.servlet.GreeterService} 的约定。
 */
@DubboService
public class GreeterServiceImpl implements GreeterService {

    /** 记录 GreeterServiceImpl 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(GreeterServiceImpl.class);

    /**
     * 内部调用 {@link #toReply}。
     *
     * @param request 请求
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHello
     */
    @Override
    public HelloReply sayHello(HelloRequest request) {
        LOGGER.info("Received sayHello request: {}", request.getName());
        return toReply("Hello " + request.getName());
    }

    /**
     * 相关处理委托给 {@code CompletableFuture.supplyAsync}。
     *
     * @param name 名称
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHelloAsync
     */
    @Override
    public CompletableFuture<String> sayHelloAsync(String name) {
        LOGGER.info("Received sayHelloAsync request: {}", name);
        return CompletableFuture.supplyAsync(() -> "Hello " + name);
    }

    /**
     * 内部调用 {@link #toReply}。
     *
     * @param request 请求
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHelloServerStream
     */
    @Override
    public void sayHelloServerStream(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
        LOGGER.info("Received sayHelloServerStream request");
        for (int i = 1; i < 6; i++) {
            LOGGER.info("sayHelloServerStream onNext: {} {} times", request.getName(), i);
            responseObserver.onNext(toReply("Hello " + request.getName() + ' ' + i + " times"));
        }
        LOGGER.info("sayHelloServerStream onCompleted");
        responseObserver.onCompleted();
    }

    /**
     * 内部调用 {@link #toReply}。
     *
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHelloServerStreamNoParameter
     */
    @Override
    public void sayHelloServerStreamNoParameter(StreamObserver<HelloReply> responseObserver) {
        LOGGER.info("Received sayHelloServerStreamNoParameter request");
        for (int i = 1; i < 6; i++) {
            LOGGER.info("sayHelloServerStreamNoParameter onNext:  {} times", i);
            responseObserver.onNext(toReply("Hello " + ' ' + i + " times"));
        }
        LOGGER.info("sayHelloServerStreamNoParameter onCompleted");
        responseObserver.onCompleted();
    }

    /**
     * 内部调用 {@link #toReply}。
     *
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHelloServerStreamSSE
     */
    @Override
    public void sayHelloServerStreamSSE(StreamObserver<ServerSentEvent<HelloReply>> responseObserver) {
        LOGGER.info("Received sayHelloServerStreamSSE request");
        responseObserver.onNext(ServerSentEvent.<HelloReply>builder()
                .retry(Duration.ofSeconds(20))
                .build());
        responseObserver.onNext(ServerSentEvent.<HelloReply>builder()
                .event("say")
                .comment("hello world")
                .build());
        for (int i = 1; i < 6; i++) {
            LOGGER.info("sayHelloServerStreamSSE onNext:  {} times", i);
            responseObserver.onNext(ServerSentEvent.<HelloReply>builder()
                    .data(toReply("Hello " + ' ' + i + " times"))
                    .build());
        }
        LOGGER.info("sayHelloServerStreamSSE onCompleted");
        responseObserver.onCompleted();
    }

    /**
     * 构造 {@code StreamObserver} 并返回给调用方。
     *
     * @see org.apache.dubbo.springboot.demo.servlet.GreeterService#sayHelloBiStream
     */
    @Override
    public StreamObserver<HelloRequest> sayHelloBiStream(StreamObserver<HelloReply> responseObserver) {
        LOGGER.info("Received sayHelloBiStream request");
        return new StreamObserver<HelloRequest>() {
            @Override
            public void onNext(HelloRequest request) {
                LOGGER.info("sayHelloBiStream onNext: {}", request.getName());
                responseObserver.onNext(toReply("Hello " + request.getName()));
            }

            @Override
            public void onError(Throwable throwable) {
                LOGGER.error("sayHelloBiStream onError", throwable);
            }

            @Override
            public void onCompleted() {
                LOGGER.info("sayHelloBiStream onCompleted");
            }
        };
    }

    /**
     * 相关处理委托给 {@code reply.setMessage}。
     *
     * @param message 消息
     */
    private static HelloReply toReply(String message) {
        HelloReply reply = new HelloReply();
        reply.setMessage(message);
        return reply;
    }
}
