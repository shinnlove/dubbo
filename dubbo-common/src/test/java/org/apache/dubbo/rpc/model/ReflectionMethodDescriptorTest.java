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
import org.apache.dubbo.rpc.model.MethodDescriptor.RpcType;
import org.apache.dubbo.rpc.support.DemoService;

import java.lang.reflect.Type;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.rpc.model.ReflectionMethodDescriptor} 的测试。
 * 可从 {@code getMethodName} 查看测试输入和断言。
 */
class ReflectionMethodDescriptorTest {

    /** 测试使用的方法。 */
    private final ReflectionMethodDescriptor method;

    {
        try {
            method = new ReflectionMethodDescriptor(DemoService.class.getDeclaredMethod("sayHello", String.class));
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 核对 {@code method.getMethodName()} 的结果，预期为 {@code "sayHello"}。
     */
    @Test
    void getMethodName() {
        Assertions.assertEquals("sayHello", method.getMethodName());
    }

    /**
     * 核对 {@code method.getMethod().getName()} 的结果，预期为 {@code "sayHello"}。
     */
    @Test
    void getMethod() {
        Assertions.assertEquals("sayHello", method.getMethod().getName());
    }

    /**
     * 本用例执行 {@code method.getCompatibleParamSignatures}。
     * 同时涉及 {@code String.class.getName}。
     */
    @Test
    void getCompatibleParamSignatures() {
        Assertions.assertArrayEquals(new String[] {String.class.getName()}, method.getCompatibleParamSignatures());
    }

    /**
     * 本用例执行 {@code method.getParameterClasses}。
     */
    @Test
    void getParameterClasses() {
        Assertions.assertArrayEquals(new Class[] {String.class}, method.getParameterClasses());
    }

    /**
     * 核对 {@code method.getParamDesc()} 的结果，预期为 {@code ReflectUtils.getDesc(String.class)}。
     */
    @Test
    void getParamDesc() {
        Assertions.assertEquals(ReflectUtils.getDesc(String.class), method.getParamDesc());
    }

    /**
     * 核对 {@code method.getReturnClass()} 的结果，预期为 {@code String.class}。
     */
    @Test
    void getReturnClass() {
        Assertions.assertEquals(String.class, method.getReturnClass());
    }

    /**
     * 本用例执行 {@code method.getReturnTypes}。
     */
    @Test
    void getReturnTypes() {
        Assertions.assertArrayEquals(new Type[] {String.class, String.class}, method.getReturnTypes());
    }

    /**
     * 核对 {@code method.getRpcType()} 的结果，预期为 {@code RpcType.UNARY}。
     */
    @Test
    void getRpcType() {
        Assertions.assertEquals(RpcType.UNARY, method.getRpcType());
    }

    /**
     * 验证 {@code method.isGeneric()} 为假。
     */
    @Test
    void isGeneric() {
        Assertions.assertFalse(method.isGeneric());
    }

    /**
     * 核对 {@code method.getAttribute(attr)} 的结果，预期为 {@code attr}。
     */
    @Test
    void addAttribute() {
        String attr = "attr";
        method.addAttribute(attr, attr);
        Assertions.assertEquals(attr, method.getAttribute(attr));
    }

    /**
     * 本用例执行 {@code method2.addAttribute}。
     * 同时涉及 {@code DemoService.class.getDeclaredMethod}。
     */
    @Test
    void testEquals() {
        try {
            MethodDescriptor method2 =
                    new ReflectionMethodDescriptor(DemoService.class.getDeclaredMethod("sayHello", String.class));
            method.addAttribute("attr", "attr");
            method2.addAttribute("attr", "attr");
            Assertions.assertEquals(method, method2);
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 本用例执行 {@code method2.hashCode}。
     * 同时涉及 {@code DemoService.class.getDeclaredMethod}。
     */
    @Test
    void testHashCode() {
        try {
            MethodDescriptor method2 =
                    new ReflectionMethodDescriptor(DemoService.class.getDeclaredMethod("sayHello", String.class));
            method.addAttribute("attr", "attr");
            method2.addAttribute("attr", "attr");
            Assertions.assertEquals(method.hashCode(), method2.hashCode());
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(e);
        }
    }
}
