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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.metadata.definition.TypeDefinitionBuilder;
import org.apache.dubbo.rpc.support.DemoService;
import org.apache.dubbo.rpc.support.DemoService1;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.when;

/**
 * {@link org.apache.dubbo.rpc.model.ReflectionServiceDescriptor} 的测试。
 * 可从 {@code addMethod} 查看测试输入和断言。
 */
class ReflectionServiceDescriptorTest {

    /** 测试中创建并持有的 {@code ReflectionServiceDescriptor} 实例。 */
    private final ReflectionServiceDescriptor service = new ReflectionServiceDescriptor(DemoService.class);

    /**
     * 核对 {@code service2.getMethods("sayHello2").size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addMethod() {
        ReflectionServiceDescriptor service2 = new ReflectionServiceDescriptor(DemoService.class);
        MethodDescriptor method = Mockito.mock(MethodDescriptor.class);
        when(method.getMethodName()).thenReturn("sayHello2");
        service2.addMethod(method);
        Assertions.assertEquals(1, service2.getMethods("sayHello2").size());
    }

    /**
     * 本用例执行 {@code e.getMessage}。
     */
    @Test
    void testStreamRpcTypeException() {
        try {
            new ReflectionServiceDescriptor(DemoService1.class);
        } catch (IllegalStateException e) {
            Assertions.assertTrue(e.getMessage().contains("Stream method could not be overloaded."));
        }
    }

    /**
     * 验证 {@code service.getFullServiceDefinition("demoService")} 有值。
     */
    @Test
    void getFullServiceDefinition() {
        TypeDefinitionBuilder.initBuilders(new FrameworkModel());
        Assertions.assertNotNull(service.getFullServiceDefinition("demoService"));
    }

    /**
     * 核对 {@code service.getInterfaceName()} 的结果，预期为 {@code DemoService.class.getName()}。
     */
    @Test
    void getInterfaceName() {
        Assertions.assertEquals(DemoService.class.getName(), service.getInterfaceName());
    }

    /**
     * 核对 {@code service.getServiceInterfaceClass()} 的结果，预期为 {@code DemoService.class}。
     */
    @Test
    void getServiceInterfaceClass() {
        Assertions.assertEquals(DemoService.class, service.getServiceInterfaceClass());
    }

    /**
     * 验证 {@code service.getAllMethods().isEmpty()} 为假。
     */
    @Test
    void getAllMethods() {
        Assertions.assertFalse(service.getAllMethods().isEmpty());
    }

    /**
     * 验证 {@code service.getMethod("sayHello", desc)} 有值。
     */
    @Test
    void getMethod() {
        String desc = ReflectUtils.getDesc(String.class);
        Assertions.assertNotNull(service.getMethod("sayHello", desc));
    }

    /**
     * 本用例执行 {@code service.getMethod}。
     */
    @Test
    void testGetMethod() {
        Assertions.assertNotNull(service.getMethod("sayHello", new Class[] {String.class}));
    }

    /**
     * 核对 {@code service.getMethods("sayHello").size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void getMethods() {
        Assertions.assertEquals(1, service.getMethods("sayHello").size());
    }

    /**
     * 核对 {@code service3} 的结果，预期为 {@code service2}。
     */
    @Test
    void testEquals() {
        ReflectionServiceDescriptor service2 = new ReflectionServiceDescriptor(DemoService.class);
        ReflectionServiceDescriptor service3 = new ReflectionServiceDescriptor(DemoService.class);
        Assertions.assertEquals(service2, service3);
    }

    /**
     * 核对 {@code service3.hashCode()} 的结果，预期为 {@code service2.hashCode()}。
     */
    @Test
    void testHashCode() {
        ReflectionServiceDescriptor service2 = new ReflectionServiceDescriptor(DemoService.class);
        ReflectionServiceDescriptor service3 = new ReflectionServiceDescriptor(DemoService.class);
        Assertions.assertEquals(service2.hashCode(), service3.hashCode());
    }
}
