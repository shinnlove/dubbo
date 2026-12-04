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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.stream.StreamObserver;

import java.util.concurrent.CompletableFuture;

/**
 * 供Triple 协议调用测试使用的 {@code DescriptorService}。可从 {@code unaryFuture} 访问这个对象。
 */
public interface DescriptorService {

    /**
     * 测试服务的 {@code unaryFuture} 契约。
     * 调用方接收 {@code CompletableFuture<String>} 类型的结果。
     *
     * @return 表示后续完成结果的 Future
     */
    CompletableFuture<String> unaryFuture();

    /**
     * 测试服务的 {@code noParameterMethod} 契约。
     */
    void noParameterMethod();

    /**
     * 测试服务的 {@code noParameterAndReturnProtobufMethod} 契约。
     * 调用方接收 {@code HelloReply} 类型的结果。
     *
     * unray return protobuf class
     *
     * @return protobuf class
     */
    HelloReply noParameterAndReturnProtobufMethod();

    /**
     * 测试服务的 {@code noParameterAndReturnJavaClassMethod} 契约。
     * 调用方接收 {@code String} 类型的结果。
     *
     * unray return java class
     *
     * @return
     */
    String noParameterAndReturnJavaClassMethod();

    /**
     * 测试服务的 {@code wrapBidirectionalStream} 契约。
     * 调用方接收 {@code StreamObserver<String>} 类型的结果。
     *
     * bi stream need wrapper
     *
     * @param streamObserver
     * @return
     */
    StreamObserver<String> wrapBidirectionalStream(StreamObserver<String> streamObserver);

    /**
     * 测试服务的 {@code bidirectionalStream} 契约。
     * 调用方接收 {@code StreamObserver<HelloReply>} 类型的结果。
     *
     * no need wrapper bi stream
     *
     * @param streamObserver
     * @return
     */
    StreamObserver<HelloReply> bidirectionalStream(StreamObserver<HelloReply> streamObserver);

    /**
     * 测试服务的 {@code sayHello} 契约。调用方接收 {@code HelloReply} 类型的结果。
     *
     * only for test.
     *
     * @param reply
     * @return
     */
    HelloReply sayHello(HelloReply reply);

    /**
     * 测试服务的 {@code sayHelloServerStream} 契约。
     *
     * @param request 请求
     */
    void sayHelloServerStream(HelloReply request, StreamObserver<HelloReply> reply);

    /**
     * 测试服务的 {@code sayHelloServerStream2} 契约。
     *
     * @param request 请求
     */
    void sayHelloServerStream2(Object request, StreamObserver<Object> reply);

    /**
     * 测试服务的 {@code serverStream1} 契约。
     *
     * obtain actual type in streamObserver
     *
     * @param request 请求
     */
    void serverStream1(Object request, StreamObserver<String> streamObserver);

    /**
     * 测试服务的 {@code serverStream2} 契约。
     *
     * @param request 请求
     */
    void serverStream2(Object request, StreamObserver<DataWrapper<String>> streamObserver);

    /**
     * 测试服务的 {@code biStream1} 契约。调用方接收 {@code StreamObserver<String>} 类型的结果。
     */
    StreamObserver<String> biStream1(StreamObserver<String> streamObserver);

    /**
     * 测试服务的 {@code biStream2} 契约。
     * 调用方接收 {@code StreamObserver<DataWrapper<String>>} 类型的结果。
     */
    StreamObserver<DataWrapper<String>> biStream2(StreamObserver<DataWrapper<String>> streamObserver);

    /**
     * 测试服务的 {@code iteratorServerStream} 契约。
     * 调用方接收 {@code java.util.Iterator<HelloReply>} 类型的结果。
     *
     *********************grpc*****************************
     *
     * @param request 请求
     */
    java.util.Iterator<HelloReply> iteratorServerStream(HelloReply request);

    /**
     * 测试服务的 {@code reactorMethod} 契约。
     * 调用方接收 {@code reactor.core.publisher.Mono<HelloReply>} 类型的结果。
     */
    reactor.core.publisher.Mono<HelloReply> reactorMethod(HelloReply reactorRequest);

    /**
     * 测试服务的 {@code reactorMethod2} 契约。
     * 调用方接收 {@code reactor.core.publisher.Mono<HelloReply>} 类型的结果。
     */
    reactor.core.publisher.Mono<HelloReply> reactorMethod2(reactor.core.publisher.Mono<HelloReply> reactorRequest);

    /**
     * 测试服务的 {@code rxJavaMethod} 契约。
     * 调用方接收 {@code io.reactivex.Single<HelloReply>} 类型的结果。
     */
    io.reactivex.Single<HelloReply> rxJavaMethod(io.reactivex.Single<HelloReply> replySingle);

    /**
     * 测试服务的 {@code testMultiProtobufParameters} 契约。
     *
     ********************test error****************
     */
    void testMultiProtobufParameters(HelloReply reply1, HelloReply reply2);

    /**
     * 测试服务的 {@code testDiffParametersAndReturn} 契约。调用方接收 {@code String} 类型的结果。
     */
    String testDiffParametersAndReturn(HelloReply reply1);

    /**
     * 测试服务的 {@code testDiffParametersAndReturn2} 契约。
     * 调用方接收 {@code HelloReply} 类型的结果。
     */
    HelloReply testDiffParametersAndReturn2(String reply1);

    /**
     * 测试服务的 {@code testErrorServerStream} 契约。
     *
     * @param request 请求
     */
    void testErrorServerStream(StreamObserver<HelloReply> reply, HelloReply request);

    /**
     * 测试服务的 {@code testErrorServerStream2} 契约。
     *
     * @param request 请求
     */
    void testErrorServerStream2(HelloReply request, HelloReply request2, StreamObserver<HelloReply> reply);

    /**
     * 测试服务的 {@code testErrorServerStream3} 契约。
     */
    void testErrorServerStream3(String aa, StreamObserver<HelloReply> reply);

    /**
     * 测试服务的 {@code testErrorServerStream4} 契约。
     */
    void testErrorServerStream4(String aa, String bb, StreamObserver<String> reply);

    /**
     * 测试服务的 {@code testErrorBiStream} 契约。
     * 调用方接收 {@code StreamObserver<HelloReply>} 类型的结果。
     */
    StreamObserver<HelloReply> testErrorBiStream(HelloReply reply, StreamObserver<HelloReply> observer);

    /**
     * 测试服务的 {@code testErrorBiStream2} 契约。
     * 调用方接收 {@code StreamObserver<HelloReply>} 类型的结果。
     */
    StreamObserver<HelloReply> testErrorBiStream2(String reply, StreamObserver<HelloReply> observer);

    /**
     * 测试服务的 {@code testErrorBiStream3} 契约。
     * 调用方接收 {@code StreamObserver<String>} 类型的结果。
     */
    StreamObserver<String> testErrorBiStream3(StreamObserver<HelloReply> observer);

    /**
     * 测试服务的 {@code testErrorBiStream4} 契约。
     * 调用方接收 {@code StreamObserver<String>} 类型的结果。
     */
    StreamObserver<String> testErrorBiStream4(StreamObserver<HelloReply> observer, String str);
}
