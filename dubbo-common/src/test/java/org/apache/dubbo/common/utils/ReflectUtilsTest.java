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
package org.apache.dubbo.common.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@link org.apache.dubbo.common.utils.ReflectUtils} 的测试。
 * 可从 {@code testIsPrimitives} 查看测试输入和断言。
 */
class ReflectUtilsTest {
    /**
     * 验证 {@code ReflectUtils.isPrimitive(Map[].class)} 为假。
     */
    @Test
    void testIsPrimitives() {
        assertTrue(ReflectUtils.isPrimitives(boolean[].class));
        assertTrue(ReflectUtils.isPrimitives(byte.class));
        assertFalse(ReflectUtils.isPrimitive(Map[].class));
    }

    /**
     * 验证 {@code ReflectUtils.isPrimitive(Map.class)} 为假。
     */
    @Test
    void testIsPrimitive() {
        assertTrue(ReflectUtils.isPrimitive(boolean.class));
        assertTrue(ReflectUtils.isPrimitive(String.class));
        assertTrue(ReflectUtils.isPrimitive(Boolean.class));
        assertTrue(ReflectUtils.isPrimitive(Character.class));
        assertTrue(ReflectUtils.isPrimitive(Number.class));
        assertTrue(ReflectUtils.isPrimitive(Date.class));
        assertFalse(ReflectUtils.isPrimitive(Map.class));
    }

    /**
     * 本用例执行 {@code ReflectUtils.getBoxedClass}。
     */
    @Test
    void testGetBoxedClass() {
        assertThat(ReflectUtils.getBoxedClass(int.class), sameInstance(Integer.class));
        assertThat(ReflectUtils.getBoxedClass(boolean.class), sameInstance(Boolean.class));
        assertThat(ReflectUtils.getBoxedClass(long.class), sameInstance(Long.class));
        assertThat(ReflectUtils.getBoxedClass(float.class), sameInstance(Float.class));
        assertThat(ReflectUtils.getBoxedClass(double.class), sameInstance(Double.class));
        assertThat(ReflectUtils.getBoxedClass(char.class), sameInstance(Character.class));
        assertThat(ReflectUtils.getBoxedClass(byte.class), sameInstance(Byte.class));
        assertThat(ReflectUtils.getBoxedClass(short.class), sameInstance(Short.class));
        assertThat(ReflectUtils.getBoxedClass(String.class), sameInstance(String.class));
    }

    /**
     * 验证 {@code ReflectUtils.isCompatible(List.class, new ArrayList<String>())} 为真。
     */
    @Test
    void testIsCompatible() {
        assertTrue(ReflectUtils.isCompatible(short.class, (short) 1));
        assertTrue(ReflectUtils.isCompatible(int.class, 1));
        assertTrue(ReflectUtils.isCompatible(double.class, 1.2));
        assertTrue(ReflectUtils.isCompatible(Object.class, 1.2));
        assertTrue(ReflectUtils.isCompatible(List.class, new ArrayList<String>()));
    }

    /**
     * 本用例执行 {@code ReflectUtils.isCompatible}。
     */
    @Test
    void testIsCompatibleWithArray() {
        assertFalse(ReflectUtils.isCompatible(new Class[] {short.class, int.class}, new Object[] {(short) 1}));
        assertFalse(ReflectUtils.isCompatible(new Class[] {double.class}, new Object[] {"hello"}));
        assertTrue(ReflectUtils.isCompatible(new Class[] {double.class}, new Object[] {1.2}));
    }

    /**
     * 验证 {@code ReflectUtils.getCodeBase(ReflectUtils.class)} 有值。
     */
    @Test
    void testGetCodeBase() {
        assertNull(ReflectUtils.getCodeBase(null));
        assertNull(ReflectUtils.getCodeBase(String.class));
        assertNotNull(ReflectUtils.getCodeBase(ReflectUtils.class));
    }

    /**
     * 核对 {@code ReflectUtils.getName(Object[][].class)} 的结果，预期为 {@code "java.lang.Object[][]"}。
     */
    @Test
    void testGetName() {
        // getName
        assertEquals("boolean", ReflectUtils.getName(boolean.class));
        assertEquals("int[][][]", ReflectUtils.getName(int[][][].class));
        assertEquals("java.lang.Object[][]", ReflectUtils.getName(Object[][].class));
    }

    /**
     * 核对 {@code ReflectUtils.getDesc(Object[][].class)} 的结果，预期为 {@code "[[Ljava/lang/Object;"}。
     */
    @Test
    void testGetDesc() {
        // getDesc
        assertEquals("Z", ReflectUtils.getDesc(boolean.class));
        assertEquals("[[[I", ReflectUtils.getDesc(int[][][].class));
        assertEquals("[[Ljava/lang/Object;", ReflectUtils.getDesc(Object[][].class));
    }

    /**
     * 核对 {@code ReflectUtils.name2desc(ReflectUtils.getName(Object[][].class))} 的结果，预期为 {@code "[[Ljava/lang/Object;"}。
     */
    @Test
    void testName2desc() {
        // name2desc
        assertEquals("Z", ReflectUtils.name2desc(ReflectUtils.getName(boolean.class)));
        assertEquals("[[[I", ReflectUtils.name2desc(ReflectUtils.getName(int[][][].class)));
        assertEquals("[[Ljava/lang/Object;", ReflectUtils.name2desc(ReflectUtils.getName(Object[][].class)));
    }

    /**
     * 核对 {@code ReflectUtils.desc2name(ReflectUtils.getDesc(Object[][].class))} 的结果，预期为 {@code "java.lang.Object[][]"}。
     */
    @Test
    void testDesc2name() {
        // desc2name
        assertEquals("short[]", ReflectUtils.desc2name(ReflectUtils.getDesc(short[].class)));
        assertEquals("boolean[]", ReflectUtils.desc2name(ReflectUtils.getDesc(boolean[].class)));
        assertEquals("byte[]", ReflectUtils.desc2name(ReflectUtils.getDesc(byte[].class)));
        assertEquals("char[]", ReflectUtils.desc2name(ReflectUtils.getDesc(char[].class)));
        assertEquals("double[]", ReflectUtils.desc2name(ReflectUtils.getDesc(double[].class)));
        assertEquals("float[]", ReflectUtils.desc2name(ReflectUtils.getDesc(float[].class)));
        assertEquals("int[]", ReflectUtils.desc2name(ReflectUtils.getDesc(int[].class)));
        assertEquals("long[]", ReflectUtils.desc2name(ReflectUtils.getDesc(long[].class)));
        assertEquals("int", ReflectUtils.desc2name(ReflectUtils.getDesc(int.class)));
        assertEquals("void", ReflectUtils.desc2name(ReflectUtils.getDesc(void.class)));
        assertEquals("java.lang.Object[][]", ReflectUtils.desc2name(ReflectUtils.getDesc(Object[][].class)));
    }

    /**
     * 本用例执行 {@code ReflectUtils.getGenericClass}。
     */
    @Test
    void testGetGenericClass() {
        assertThat(ReflectUtils.getGenericClass(Foo1.class), sameInstance(String.class));
    }

    /**
     * 本用例执行 {@code ReflectUtils.getGenericClass}。
     */
    @Test
    void testGetGenericClassWithIndex() {
        assertThat(ReflectUtils.getGenericClass(Foo1.class, 0), sameInstance(String.class));
        assertThat(ReflectUtils.getGenericClass(Foo1.class, 1), sameInstance(Integer.class));
        assertThat(ReflectUtils.getGenericClass(Foo2.class, 0), sameInstance(List.class));
        assertThat(ReflectUtils.getGenericClass(Foo2.class, 1), sameInstance(int.class));
        assertThat(ReflectUtils.getGenericClass(Foo3.class, 0), sameInstance(Foo1.class));
        assertThat(ReflectUtils.getGenericClass(Foo3.class, 1), sameInstance(Foo2.class));
    }

    /**
     * 本用例执行 {@code Foo2.class.getDeclaredMethod}。
     * 同时涉及 {@code ReflectUtils.getName}。
     */
    @Test
    void testGetMethodName() throws Exception {
        assertThat(
                ReflectUtils.getName(Foo2.class.getDeclaredMethod("hello", int[].class)),
                equalTo("java.util.List hello(int[])"));
    }

    /**
     * 本用例执行 {@code m.getParameterTypes}。
     * 同时涉及 {@code Foo2.class.getDeclaredMethod}。
     */
    @Test
    void testGetSignature() throws Exception {
        Method m = Foo2.class.getDeclaredMethod("hello", int[].class);
        assertThat(ReflectUtils.getSignature("greeting", m.getParameterTypes()), equalTo("greeting([I)"));
    }

    /**
     * 本用例执行 {@code ReflectUtils.getName}。
     * 同时涉及 {@code Foo2.class.getConstructors}。
     */
    @Test
    void testGetConstructorName() {
        Constructor c = Foo2.class.getConstructors()[0];
        assertThat(ReflectUtils.getName(c), equalTo("(java.util.List,int[])"));
    }

    /**
     * 核对 {@code ReflectUtils.name2class(ReflectUtils.getName(ReflectUtilsTest[].class))} 的结果，预期为 {@code ReflectUtilsTest[].class}。
     */
    @Test
    void testName2Class() throws Exception {
        assertEquals(boolean.class, ReflectUtils.name2class("boolean"));
        assertEquals(boolean[].class, ReflectUtils.name2class("boolean[]"));
        assertEquals(int[][].class, ReflectUtils.name2class(ReflectUtils.getName(int[][].class)));
        assertEquals(ReflectUtilsTest[].class, ReflectUtils.name2class(ReflectUtils.getName(ReflectUtilsTest[].class)));
    }

    /**
     * 本用例执行 {@code Foo2.class.getDeclaredMethod}。
     * 同时涉及 {@code ReflectUtils.getDesc}。
     */
    @Test
    void testGetDescMethod() throws Exception {
        assertThat(
                ReflectUtils.getDesc(Foo2.class.getDeclaredMethod("hello", int[].class)),
                equalTo("hello([I)Ljava/util/List;"));
    }

    /**
     * 本用例执行 {@code Foo2.class.getConstructors}。
     * 同时涉及 {@code ReflectUtils.getDesc}。
     */
    @Test
    void testGetDescConstructor() {
        assertThat(ReflectUtils.getDesc(Foo2.class.getConstructors()[0]), equalTo("(Ljava/util/List;[I)V"));
    }

    /**
     * 本用例执行 {@code Foo2.class.getDeclaredMethod}。
     * 同时涉及 {@code ReflectUtils.getDescWithoutMethodName}。
     */
    @Test
    void testGetDescWithoutMethodName() throws Exception {
        assertThat(
                ReflectUtils.getDescWithoutMethodName(Foo2.class.getDeclaredMethod("hello", int[].class)),
                equalTo("([I)Ljava/util/List;"));
    }

    /**
     * 验证 {@code ReflectUtils.findMethodByMethodName(Foo.class, "hello")} 有值。
     */
    @Test
    void testFindMethodByMethodName1() throws Exception {
        assertNotNull(ReflectUtils.findMethodByMethodName(Foo.class, "hello"));
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testFindMethodByMethodName2() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            ReflectUtils.findMethodByMethodName(Foo2.class, "hello");
        });
    }

    /**
     * 验证 {@code constructor} 有值。
     */
    @Test
    void testFindConstructor() throws Exception {
        Constructor constructor = ReflectUtils.findConstructor(Foo3.class, Foo2.class);
        assertNotNull(constructor);
    }

    /**
     * 验证 {@code ReflectUtils.isInstance(new Foo1(), Foo.class.getName())} 为真。
     */
    @Test
    void testIsInstance() {
        assertTrue(ReflectUtils.isInstance(new Foo1(), Foo.class.getName()));
    }

    /**
     * 验证 {@code ReflectUtils.isBeanPropertyReadMethod(method)} 为假。
     */
    @Test
    void testIsBeanPropertyReadMethod() throws Exception {
        Method method = EmptyClass.class.getMethod("getProperty");
        assertTrue(ReflectUtils.isBeanPropertyReadMethod(method));
        method = EmptyClass.class.getMethod("getProperties");
        assertFalse(ReflectUtils.isBeanPropertyReadMethod(method));
        method = EmptyClass.class.getMethod("isProperty");
        assertFalse(ReflectUtils.isBeanPropertyReadMethod(method));
        method = EmptyClass.class.getMethod("getPropertyIndex", int.class);
        assertFalse(ReflectUtils.isBeanPropertyReadMethod(method));
    }

    /**
     * 核对 {@code ReflectUtils.getPropertyNameFromBeanReadMethod(method)} 的结果，预期为 {@code "set"}。
     */
    @Test
    void testGetPropertyNameFromBeanReadMethod() throws Exception {
        Method method = EmptyClass.class.getMethod("getProperty");
        assertEquals("property", ReflectUtils.getPropertyNameFromBeanReadMethod(method));
        method = EmptyClass.class.getMethod("isSet");
        assertEquals("set", ReflectUtils.getPropertyNameFromBeanReadMethod(method));
    }

    /**
     * 验证 {@code ReflectUtils.isBeanPropertyWriteMethod(method)} 为真。
     */
    @Test
    void testIsBeanPropertyWriteMethod() throws Exception {
        Method method = EmptyClass.class.getMethod("setProperty", EmptyProperty.class);
        assertTrue(ReflectUtils.isBeanPropertyWriteMethod(method));
        method = EmptyClass.class.getMethod("setSet", boolean.class);
        assertTrue(ReflectUtils.isBeanPropertyWriteMethod(method));
    }

    /**
     * 核对 {@code ReflectUtils.getPropertyNameFromBeanWriteMethod(method)} 的结果，预期为 {@code "property"}。
     */
    @Test
    void testGetPropertyNameFromBeanWriteMethod() throws Exception {
        Method method = EmptyClass.class.getMethod("setProperty", EmptyProperty.class);
        assertEquals("property", ReflectUtils.getPropertyNameFromBeanWriteMethod(method));
    }

    /**
     * 验证 {@code ReflectUtils.isPublicInstanceField(field)} 为假。
     */
    @Test
    void testIsPublicInstanceField() throws Exception {
        Field field = EmptyClass.class.getDeclaredField("set");
        assertTrue(ReflectUtils.isPublicInstanceField(field));
        field = EmptyClass.class.getDeclaredField("property");
        assertFalse(ReflectUtils.isPublicInstanceField(field));
    }

    /**
     * 本用例执行 {@code f.isAccessible}。
     * 同时涉及 {@code ReflectUtils.getBeanPropertyFields}。
     */
    @Test
    void testGetBeanPropertyFields() {
        Map<String, Field> map = ReflectUtils.getBeanPropertyFields(EmptyClass.class);
        assertThat(map.size(), is(2));
        assertThat(map, hasKey("set"));
        assertThat(map, hasKey("property"));
        for (Field f : map.values()) {
            if (!f.isAccessible()) {
                fail();
            }
        }
    }

    /**
     * 本用例执行 {@code m.isAccessible}。
     * 同时涉及 {@code ReflectUtils.getBeanPropertyReadMethods}。
     */
    @Test
    void testGetBeanPropertyReadMethods() {
        Map<String, Method> map = ReflectUtils.getBeanPropertyReadMethods(EmptyClass.class);
        assertThat(map.size(), is(2));
        assertThat(map, hasKey("set"));
        assertThat(map, hasKey("property"));
        for (Method m : map.values()) {
            if (!m.isAccessible()) {
                fail();
            }
        }
    }

    /**
     * 验证{@code ReflectUtils.desc2classArray(desc)} 与 {@code cs} 引用同一对象。
     */
    @Test
    void testDesc2Class() throws Exception {
        assertEquals(void.class, ReflectUtils.desc2class("V"));
        assertEquals(boolean.class, ReflectUtils.desc2class("Z"));
        assertEquals(boolean[].class, ReflectUtils.desc2class("[Z"));
        assertEquals(byte.class, ReflectUtils.desc2class("B"));
        assertEquals(char.class, ReflectUtils.desc2class("C"));
        assertEquals(double.class, ReflectUtils.desc2class("D"));
        assertEquals(float.class, ReflectUtils.desc2class("F"));
        assertEquals(int.class, ReflectUtils.desc2class("I"));
        assertEquals(long.class, ReflectUtils.desc2class("J"));
        assertEquals(short.class, ReflectUtils.desc2class("S"));
        assertEquals(String.class, ReflectUtils.desc2class("Ljava.lang.String;"));
        assertEquals(int[][].class, ReflectUtils.desc2class(ReflectUtils.getDesc(int[][].class)));
        assertEquals(ReflectUtilsTest[].class, ReflectUtils.desc2class(ReflectUtils.getDesc(ReflectUtilsTest[].class)));

        String desc;
        Class<?>[] cs;

        cs = new Class<?>[] {int.class, getClass(), String.class, int[][].class, boolean[].class};
        desc = ReflectUtils.getDesc(cs);
        assertSame(cs, ReflectUtils.desc2classArray(desc));

        cs = new Class<?>[] {};
        desc = ReflectUtils.getDesc(cs);
        assertSame(cs, ReflectUtils.desc2classArray(desc));

        cs = new Class<?>[] {void.class, String[].class, int[][].class, ReflectUtilsTest[][].class};
        desc = ReflectUtils.getDesc(cs);
        assertSame(cs, ReflectUtils.desc2classArray(desc));
    }

    protected void assertSame(Class<?>[] cs1, Class<?>[] cs2) throws Exception {
        assertEquals(cs1.length, cs2.length);
        for (int i = 0; i < cs1.length; i++) assertEquals(cs1[i], cs2[i]);
    }

    /**
     * 核对 {@code parameterTypes[0]} 的结果，预期为 {@code int.class}。
     */
    @Test
    void testFindMethodByMethodSignature() throws Exception {
        Method m = ReflectUtils.findMethodByMethodSignature(TestedClass.class, "method1", null);

        assertEquals("method1", m.getName());
        Class<?>[] parameterTypes = m.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(int.class, parameterTypes[0]);
    }

    /**
     * 本用例执行 {@code m.getParameterTypes}。
     * 同时涉及 {@code ReflectUtils.findMethodByMethodSignature}。
     */
    @Test
    void testFindMethodByMethodSignature_override() throws Exception {
        {
            Method m =
                    ReflectUtils.findMethodByMethodSignature(TestedClass.class, "overrideMethod", new String[] {"int"});

            assertEquals("overrideMethod", m.getName());
            Class<?>[] parameterTypes = m.getParameterTypes();
            assertEquals(1, parameterTypes.length);
            assertEquals(int.class, parameterTypes[0]);
        }
        {
            Method m = ReflectUtils.findMethodByMethodSignature(
                    TestedClass.class, "overrideMethod", new String[] {"java.lang.Integer"});

            assertEquals("overrideMethod", m.getName());
            Class<?>[] parameterTypes = m.getParameterTypes();
            assertEquals(1, parameterTypes.length);
            assertEquals(Integer.class, parameterTypes[0]);
        }
    }

    /**
     * 本用例执行 {@code expected.getMessage}。
     * 同时涉及 {@code ReflectUtils.findMethodByMethodSignature}。
     */
    @Test
    void testFindMethodByMethodSignatureOverrideMoreThan1() throws Exception {
        try {
            ReflectUtils.findMethodByMethodSignature(TestedClass.class, "overrideMethod", null);
            fail();
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), containsString("Not unique method for method name("));
        }
    }

    /**
     * 本用例执行 {@code expected.getMessage}。
     * 同时涉及 {@code ReflectUtils.findMethodByMethodSignature}。
     */
    @Test
    void testFindMethodByMethodSignatureNotFound() throws Exception {
        try {
            ReflectUtils.findMethodByMethodSignature(TestedClass.class, "doesNotExist", null);
            fail();
        } catch (NoSuchMethodException expected) {
            assertThat(expected.getMessage(), containsString("No such method "));
            assertThat(expected.getMessage(), containsString("in class"));
        }
    }

    /**
     * 验证 {@code object.getProperty()} 有值。
     */
    @Test
    void testGetEmptyObject() {
        assertTrue(ReflectUtils.getEmptyObject(Collection.class) instanceof Collection);
        assertTrue(ReflectUtils.getEmptyObject(List.class) instanceof List);
        assertTrue(ReflectUtils.getEmptyObject(Set.class) instanceof Set);
        assertTrue(ReflectUtils.getEmptyObject(Map.class) instanceof Map);
        assertTrue(ReflectUtils.getEmptyObject(Object[].class) instanceof Object[]);

        assertEquals("", ReflectUtils.getEmptyObject(String.class));
        assertEquals((short) 0, ReflectUtils.getEmptyObject(short.class));
        assertEquals((byte) 0, ReflectUtils.getEmptyObject(byte.class));
        assertEquals(0, ReflectUtils.getEmptyObject(int.class));
        assertEquals(0L, ReflectUtils.getEmptyObject(long.class));
        assertEquals((float) 0, ReflectUtils.getEmptyObject(float.class));
        assertEquals((double) 0, ReflectUtils.getEmptyObject(double.class));
        assertEquals('\0', ReflectUtils.getEmptyObject(char.class));
        assertEquals(Boolean.FALSE, ReflectUtils.getEmptyObject(boolean.class));

        EmptyClass object = (EmptyClass) ReflectUtils.getEmptyObject(EmptyClass.class);
        assertNotNull(object);
        assertNotNull(object.getProperty());
    }

    /**
     * 本用例执行 {@code ReflectUtils.class.getName}。
     * 同时涉及 {@code ReflectUtils.forName}。
     */
    @Test
    void testForName1() {
        assertThat(ReflectUtils.forName(ReflectUtils.class.getName()), sameInstance(ReflectUtils.class));
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testForName2() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            ReflectUtils.forName("a.c.d.e.F");
        });
    }

    /**
     * 核对 {@code types6[1].getTypeName()} 的结果，预期为 {@code "S"}。
     */
    @Test
    void testGetReturnTypes() throws Exception {
        Class<TypeClass> clazz = TypeClass.class;

        Type[] types = ReflectUtils.getReturnTypes(clazz.getMethod("getFuture"));
        Assertions.assertEquals("java.lang.String", types[0].getTypeName());
        Assertions.assertEquals("java.lang.String", types[1].getTypeName());

        Type[] types1 = ReflectUtils.getReturnTypes(clazz.getMethod("getString"));
        Assertions.assertEquals("java.lang.String", types1[0].getTypeName());
        Assertions.assertEquals("java.lang.String", types1[1].getTypeName());

        Type[] types2 = ReflectUtils.getReturnTypes(clazz.getMethod("getT"));
        Assertions.assertEquals("java.lang.String", types2[0].getTypeName());
        Assertions.assertEquals("T", types2[1].getTypeName());

        Type[] types3 = ReflectUtils.getReturnTypes(clazz.getMethod("getS"));
        Assertions.assertEquals("java.lang.Object", types3[0].getTypeName());
        Assertions.assertEquals("S", types3[1].getTypeName());

        Type[] types4 = ReflectUtils.getReturnTypes(clazz.getMethod("getListFuture"));
        Assertions.assertEquals("java.util.List", types4[0].getTypeName());
        Assertions.assertEquals("java.util.List<java.lang.String>", types4[1].getTypeName());

        Type[] types5 = ReflectUtils.getReturnTypes(clazz.getMethod("getGenericWithUpperFuture"));
        // T extends String, the first arg should be the upper bound of param
        Assertions.assertEquals("java.lang.String", types5[0].getTypeName());
        Assertions.assertEquals("T", types5[1].getTypeName());

        Type[] types6 = ReflectUtils.getReturnTypes(clazz.getMethod("getGenericFuture"));
        // default upper bound is Object
        Assertions.assertEquals("java.lang.Object", types6[0].getTypeName());
        Assertions.assertEquals("S", types6[1].getTypeName());
    }

    public interface TypeClass<T extends String, S> {

        /**
         * 测试服务的 {@code getFuture} 契约。调用方接收 {@code CompletableFuture<String>} 类型的结果。
         *
         * @return 异步结果
         */
        CompletableFuture<String> getFuture();

        /**
         * 测试服务的 {@code getString} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @return 字符串
         */
        String getString();

        /**
         * 测试服务的 {@code getT} 契约。调用方接收 {@code T} 类型的结果。
         */
        T getT();

        /**
         * 测试服务的 {@code getS} 契约。调用方接收 {@code S} 类型的结果。
         */
        S getS();

        /**
         * 测试服务的 {@code getListFuture} 契约。
         * 调用方接收 {@code CompletableFuture<List<String>>} 类型的结果。
         *
         * @return 列表异步结果
         */
        CompletableFuture<List<String>> getListFuture();

        /**
         * 测试服务的 {@code getGenericWithUpperFuture} 契约。
         * 调用方接收 {@code CompletableFuture<T>} 类型的结果。
         *
         * @return 表示后续完成结果的 Future
         */
        CompletableFuture<T> getGenericWithUpperFuture();

        /**
         * 测试服务的 {@code getGenericFuture} 契约。
         * 调用方接收 {@code CompletableFuture<S>} 类型的结果。
         *
         * @return 泛化调用标记异步结果
         */
        CompletableFuture<S> getGenericFuture();
    }

    public static class EmptyClass {
        /** 由 {@link #setProperty} 更新，{@link #getProperty} 读取。 */
        private EmptyProperty property;

        /** 由 {@link #setSet} 更新，{@link #isSet} 读取。 */
        public boolean set;

        public static String s;
        private transient int i;

        /**
         * 读取属性。
         *
         * @return 属性
         */
        public EmptyProperty getProperty() {
            return property;
        }

        /**
         * 读取属性。
         *
         * @return 属性下标
         */
        public EmptyProperty getPropertyIndex(int i) {
            return property;
        }

        /**
         * 读取属性集合。该实现固定返回 {@code null}。
         *
         * @return 属性集合
         */
        public static EmptyProperty getProperties() {
            return null;
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void isProperty() {}

        /**
         * 读取集合。
         *
         * @return 条件是否成立
         */
        public boolean isSet() {
            return set;
        }

        /**
         * 设置属性。
         *
         * @param property 属性
         */
        public void setProperty(EmptyProperty property) {
            this.property = property;
        }

        /**
         * 设置集合。
         *
         * @param set 集合
         */
        public void setSet(boolean set) {
            this.set = set;
        }
    }

    public static class EmptyProperty {}

    static class TestedClass {
        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void method1(int x) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void overrideMethod(int x) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void overrideMethod(Integer x) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void overrideMethod(String s) {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void overrideMethod(String s1, String s2) {}
    }

    interface Foo<A, B> {
        /**
         * 测试服务的 {@code hello} 契约。调用方接收 {@code A} 类型的结果。
         */
        A hello(B b);
    }

    /**
     * 测试使用的 {@code Foo1}，以 {@link org.apache.dubbo.common.utils.ReflectUtilsTest.Foo} 作为协作契约。
     */
    static class Foo1 implements Foo<String, Integer> {
        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        public String hello(Integer integer) {
            return null;
        }
    }

    /**
     * 测试使用的 {@code Foo2}，以 {@link org.apache.dubbo.common.utils.ReflectUtilsTest.Foo} 作为协作契约。
     */
    static class Foo2 implements Foo<List<String>, int[]> {
        /**
         * 使用列表、{@code ints} 创建 {@code Foo2}。
         *
         * @param list 列表
         */
        public Foo2(List<String> list, int[] ints) {}

        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        public List<String> hello(int[] ints) {
            return null;
        }
    }

    /**
     * 测试使用的 {@code Foo3}，以 {@link org.apache.dubbo.common.utils.ReflectUtilsTest.Foo} 作为协作契约。
     */
    static class Foo3 implements Foo<Foo1, Foo2> {
        /**
         * 使用{@code foo} 创建 {@code Foo3}。
         */
        public Foo3(Foo foo) {}

        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        public Foo1 hello(Foo2 foo2) {
            return null;
        }
    }
}
