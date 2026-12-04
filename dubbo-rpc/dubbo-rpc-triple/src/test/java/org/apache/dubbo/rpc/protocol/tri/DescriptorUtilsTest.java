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
import org.apache.dubbo.remoting.http12.exception.UnimplementedException;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ReflectionServiceDescriptor;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * {@link org.apache.dubbo.rpc.protocol.tri.DescriptorUtils} 的测试。
 * 可从 {@code shouldSelectServerStreamMethodByWrapperArgTypesWhenUnaryMethodHasSameName} 查看测试输入和断言。
 */
class DescriptorUtilsTest {

    /**
     * 核对 {@code methodDescriptor.getRpcType()} 的结果，预期为 {@code MethodDescriptor.RpcType.SERVER_STREAM}。
     */
    @Test
    void shouldSelectServerStreamMethodByWrapperArgTypesWhenUnaryMethodHasSameName() throws Exception {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(OverloadedService.class);
        TripleCustomerProtocolWrapper.TripleRequestWrapper request =
                TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder()
                        .setSerializeType("hessian4")
                        .addArgTypes(String.class.getName())
                        .addArgTypes(StreamObserver.class.getName())
                        .build();

        MethodDescriptor methodDescriptor = DescriptorUtils.findTripleMethodDescriptor(
                serviceDescriptor, "sync", new ByteArrayInputStream(request.toByteArray()));

        assertEquals(MethodDescriptor.RpcType.SERVER_STREAM, methodDescriptor.getRpcType());
    }

    /**
     * 核对 {@code methodDescriptor.getRpcType()} 的结果，预期为 {@code MethodDescriptor.RpcType.UNARY}。
     */
    @Test
    void shouldSelectUnaryMethodByWrapperArgTypesWhenServerStreamMethodHasSameName() throws Exception {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(OverloadedService.class);
        TripleCustomerProtocolWrapper.TripleRequestWrapper request =
                TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder()
                        .setSerializeType("hessian4")
                        .addArgTypes(String.class.getName())
                        .build();

        MethodDescriptor methodDescriptor = DescriptorUtils.findTripleMethodDescriptor(
                serviceDescriptor, "sync", new ByteArrayInputStream(request.toByteArray()));

        assertEquals(MethodDescriptor.RpcType.UNARY, methodDescriptor.getRpcType());
    }

    /**
     * 核对 {@code methodDescriptor.getParameterClasses().length} 的结果，预期为 {@code 0}。
     */
    @Test
    void shouldSelectNoArgMethodByEmptyWrapperArgTypesWhenMethodIsOverloaded() throws Exception {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(NoArgOverloadedService.class);
        TripleCustomerProtocolWrapper.TripleRequestWrapper request =
                TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder()
                        .setSerializeType("hessian4")
                        .build();

        MethodDescriptor methodDescriptor = DescriptorUtils.findTripleMethodDescriptor(
                serviceDescriptor, "overload", new ByteArrayInputStream(request.toByteArray()));

        assertEquals(0, methodDescriptor.getParameterClasses().length);
    }

    /**
     * 验证该场景会抛出 {@code UnimplementedException.class} 对应的异常。
     */
    @Test
    void shouldRejectOverloadedMethodsWithoutMatchingWrapperArgTypes() {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(OverloadedService.class);
        TripleCustomerProtocolWrapper.TripleRequestWrapper request =
                TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder()
                        .setSerializeType("hessian4")
                        .build();

        assertThrows(
                UnimplementedException.class,
                () -> DescriptorUtils.findTripleMethodDescriptor(
                        serviceDescriptor, "sync", new ByteArrayInputStream(request.toByteArray())));
    }

    /**
     * 核对 {@code methodDescriptor.getRpcType()} 的结果，预期为 {@code MethodDescriptor.RpcType.UNARY}。
     */
    @Test
    void shouldFallbackToUnaryMethodForGeneratedPairWithoutWrapperArgTypes() throws Exception {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(GeneratedUnaryService.class);
        TripleCustomerProtocolWrapper.TripleRequestWrapper request =
                TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder()
                        .setSerializeType("hessian4")
                        .build();

        MethodDescriptor methodDescriptor = DescriptorUtils.findTripleMethodDescriptor(
                serviceDescriptor, "generated", new ByteArrayInputStream(request.toByteArray()));

        assertEquals(MethodDescriptor.RpcType.UNARY, methodDescriptor.getRpcType());
    }

    /**
     * 验证该场景会抛出 {@code UnimplementedException.class} 对应的异常。
     */
    @Test
    void shouldRejectAmbiguousTwoMethodReflectionOverload() {
        ReflectionServiceDescriptor serviceDescriptor =
                new ReflectionServiceDescriptor(AmbiguousReflectionService.class);

        assertThrows(
                UnimplementedException.class,
                () -> DescriptorUtils.findReflectionMethodDescriptor(serviceDescriptor, "ambiguous"));
    }

    /**
     * 验证该场景会抛出 {@code IOException.class} 对应的异常。
     */
    @Test
    void shouldSurfaceCorruptWrapperForGeneratedPair() {
        ReflectionServiceDescriptor serviceDescriptor = new ReflectionServiceDescriptor(GeneratedUnaryService.class);
        byte[] corruptWrapper = new byte[] {0x0A, 0x05, 'h', 'e'};

        assertThrows(
                IOException.class,
                () -> DescriptorUtils.findTripleMethodDescriptor(
                        serviceDescriptor, "generated", new ByteArrayInputStream(corruptWrapper)));
    }

    /**
     * 供Triple 协议调用测试使用的 {@code OverloadedService}。可从 {@code sync} 访问这个对象。
     */
    private interface OverloadedService {

        /**
         * 测试服务的 {@code sync} 契约。调用方接收 {@code DataWrapper<String>} 类型的结果。
         *
         * @param value 值
         */
        DataWrapper<String> sync(String value);

        /**
         * 测试服务的 {@code sync} 契约。
         *
         * @param value 值
         * @param response 响应
         */
        void sync(String value, StreamObserver<String> response);
    }

    /**
     * 供Triple 协议调用测试使用的 {@code NoArgOverloadedService}。
     * 可从 {@code overload} 访问这个对象。
     */
    private interface NoArgOverloadedService {

        /**
         * 测试服务的 {@code overload} 契约。调用方接收 {@code String} 类型的结果。
         */
        String overload();

        /**
         * 测试服务的 {@code overload} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param value 值
         */
        String overload(String value);
    }

    /**
     * 供Triple 协议调用测试使用的 {@code GeneratedUnaryService}。
     * 可从 {@code generated} 访问这个对象。
     */
    private interface GeneratedUnaryService {

        /**
         * 测试服务的 {@code generated} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param value 值
         */
        String generated(String value);

        /**
         * 测试服务的 {@code generated} 契约。
         *
         * @param value 值
         * @param response 响应
         */
        void generated(String value, StreamObserver<String> response);
    }

    /**
     * 供Triple 协议调用测试使用的 {@code AmbiguousReflectionService}。
     * 可从 {@code ambiguous} 访问这个对象。
     */
    private interface AmbiguousReflectionService {

        /**
         * 测试服务的 {@code ambiguous} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @param value 值
         */
        String ambiguous(String value);

        /**
         * 测试服务的 {@code ambiguous} 契约。
         *
         * @param value 值
         * @param response 响应
         */
        void ambiguous(String value, StreamObserver<Integer> response);
    }
}
