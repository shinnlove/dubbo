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
package org.apache.dubbo.springboot.idl.demo.provider;

import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.demo.hello.GreeterService;
import org.apache.dubbo.demo.hello.HelloReply;
import org.apache.dubbo.demo.hello.HelloRequest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 示例服务中的 {@code GreeterServiceImpl}。承接 {@code GreeterService} 的约定。
 */
@DubboService
public class GreeterServiceImpl implements GreeterService {

    /** 记录 GreeterServiceImpl 的运行日志。 */
    private static final Logger LOGGER = LoggerFactory.getLogger(GreeterServiceImpl.class);

    /**
     * 内部调用 {@link #toReply}。
     *
     * @param request 请求
     */
    @Override
    public HelloReply sayHello(HelloRequest request) {
        LOGGER.info("Received sayHello request: {}", request.getName());
        return toReply("Hello " + request.getName());
    }

    /**
     * 相关处理委托给 {@code HelloReply.newBuilder}。
     *
     * @param request 请求
     * @return 表示后续完成结果的 Future
     */
    @Override
    public CompletableFuture<HelloReply> sayHelloAsync(HelloRequest request) {
        LOGGER.info("Received sayHelloAsync request: {}", request.getName());
        HelloReply.newBuilder().setMessage("Hello " + request.getName());
        return CompletableFuture.supplyAsync(() ->
                HelloReply.newBuilder().setMessage("Hello " + request.getName()).build());
    }

    /**
     * 相关处理委托给 {@code TimeUnit.SECONDS.sleep}。
     *
     * @param request 请求
     */
    @Override
    public void sayHelloStream(HelloRequest request, StreamObserver<HelloReply> responseObserver) {
        LOGGER.info("Received sayHelloStream request: {}", request.getName());
        for (int i = 0; i < 5; i++) {
            try {
                TimeUnit.SECONDS.sleep(1);
            } catch (InterruptedException e) {
                responseObserver.onError(e);
            }
            responseObserver.onNext(HelloReply.newBuilder()
                    .setMessage(i + "# Hello " + request.getName())
                    .build());
        }
        responseObserver.onCompleted();
    }

    /**
     * 结果取自 {@code HelloReply.newBuilder().setMessage(message).build()}。
     *
     * @param message 消息
     */
    private static HelloReply toReply(String message) {
        return HelloReply.newBuilder().setMessage(message).build();
    }
}
