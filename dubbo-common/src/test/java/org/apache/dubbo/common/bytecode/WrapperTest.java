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
package org.apache.dubbo.common.bytecode;

import org.apache.dubbo.common.utils.ClassUtils;

import java.util.Arrays;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@code Wrapper} 的测试。可从 {@code testMain} 查看测试输入和断言。
 */
class WrapperTest {
    /** 记录 WrapperTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(WrapperTest.class);

    /**
     * 核对 {@code 1.0f} 的结果，预期为 {@code propertyValues[1]}。
     */
    @Test
    void testMain() throws Exception {
        Wrapper w = Wrapper.getWrapper(I1.class);
        String[] ns = w.getDeclaredMethodNames();
        assertEquals(ns.length, 5);
        ns = w.getMethodNames();
        assertEquals(ns.length, 6);

        Object obj = new Impl1();
        assertEquals(w.getPropertyValue(obj, "name"), "you name");

        w.setPropertyValue(obj, "name", "changed");
        assertEquals(w.getPropertyValue(obj, "name"), "changed");

        w.invokeMethod(obj, "hello", new Class<?>[] {String.class}, new Object[] {"qianlei"});

        w.setPropertyValues(obj, new String[] {"name", "float"}, new Object[] {"mrh", 1.0f});
        Object[] propertyValues = w.getPropertyValues(obj, new String[] {"name", "float"});
        Assertions.assertEquals(propertyValues.length, 2);
        Assertions.assertEquals(propertyValues[0], "mrh");
        Assertions.assertEquals(propertyValues[1], 1.0f);
    }

    // bug: DUBBO-132
    /**
     * 本用例执行 {@code w.invokeMethod}。同时涉及 {@code Wrapper.getWrapper}。
     */
    @Test
    void test_unwantedArgument() throws Exception {
        Wrapper w = Wrapper.getWrapper(I1.class);
        Object obj = new Impl1();
        try {
            w.invokeMethod(
                    obj, "hello", new Class<?>[] {String.class, String.class}, new Object[] {"qianlei", "badboy"});
            fail();
        } catch (NoSuchMethodException expected) {
        }
    }

    // bug: DUBBO-425
    /**
     * 本用例执行 {@code Wrapper.getWrapper}。
     */
    @Test
    void test_makeEmptyClass() throws Exception {
        Wrapper.getWrapper(EmptyServiceImpl.class);
    }

    /**
     * 验证 {@code w.hasMethod("setFloatXXX")} 为假。
     */
    @Test
    void testHasMethod() throws Exception {
        Wrapper w = Wrapper.getWrapper(I1.class);
        Assertions.assertTrue(w.hasMethod("setName"));
        Assertions.assertTrue(w.hasMethod("hello"));
        Assertions.assertTrue(w.hasMethod("showInt"));
        Assertions.assertTrue(w.hasMethod("getFloat"));
        Assertions.assertTrue(w.hasMethod("setFloat"));
        Assertions.assertFalse(w.hasMethod("setFloatXXX"));
    }

    /**
     * 验证 {@code w.hasProperty(null)} 为假。
     */
    @Test
    void testWrapperObject() throws Exception {
        Wrapper w = Wrapper.getWrapper(Object.class);
        Assertions.assertEquals(4, w.getMethodNames().length);
        Assertions.assertEquals(4, w.getDeclaredMethodNames().length);
        Assertions.assertEquals(0, w.getPropertyNames().length);
        Assertions.assertNull(w.getPropertyType(null));
        Assertions.assertFalse(w.hasProperty(null));
    }

    /**
     * 验证该场景会抛出 {@code NoSuchPropertyException.class} 对应的异常。
     */
    @Test
    void testGetPropertyValue() throws Exception {
        Assertions.assertThrows(NoSuchPropertyException.class, () -> {
            Wrapper w = Wrapper.getWrapper(Object.class);
            w.getPropertyValue(null, null);
        });
    }

    /**
     * 验证该场景会抛出 {@code NoSuchPropertyException.class} 对应的异常。
     */
    @Test
    void testSetPropertyValue() throws Exception {
        Assertions.assertThrows(NoSuchPropertyException.class, () -> {
            Wrapper w = Wrapper.getWrapper(Object.class);
            w.setPropertyValue(null, null, null);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void testWrapPrimitive() throws Exception {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Wrapper.getWrapper(Byte.TYPE);
        });
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void testInvokeWrapperObject() throws Exception {
        Wrapper w = Wrapper.getWrapper(Object.class);
        Object instance = new Object();
        Assertions.assertEquals(instance.getClass(), w.invokeMethod(instance, "getClass", null, null));
        Assertions.assertEquals(instance.hashCode(), (int) w.invokeMethod(instance, "hashCode", null, null));
        Assertions.assertEquals(instance.toString(), w.invokeMethod(instance, "toString", null, null));
        Assertions.assertTrue((boolean)
                w.invokeMethod(instance, "equals", new Class[] {instance.getClass()}, new Object[] {instance}));
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> w.invokeMethod(
                        instance, "equals", new Class[] {instance.getClass()}, new Object[] {instance, instance}));
    }

    /**
     * 验证该场景会抛出 {@code NoSuchMethodException.class} 对应的异常。
     */
    @Test
    void testNoSuchMethod() throws Exception {
        Assertions.assertThrows(NoSuchMethodException.class, () -> {
            Wrapper w = Wrapper.getWrapper(Object.class);
            w.invokeMethod(new Object(), "__XX__", null, null);
        });
    }

    /**
     * 验证 {@code impl.getFloat2()} 为空。
     */
    @Test
    void testOverloadMethod() throws Exception {
        Wrapper w = Wrapper.getWrapper(I2.class);
        assertEquals(2, w.getMethodNames().length);

        Impl2 impl = new Impl2();

        w.invokeMethod(impl, "setFloat", new Class[] {float.class}, new Object[] {1F});
        assertEquals(1F, impl.getFloat1());
        assertNull(impl.getFloat2());

        w.invokeMethod(impl, "setFloat", new Class[] {Float.class}, new Object[] {2f});
        assertEquals(1F, impl.getFloat1());
        assertEquals(2F, impl.getFloat2());

        w.invokeMethod(impl, "setFloat", new Class[] {Float.class}, new Object[] {null});
        assertEquals(1F, impl.getFloat1());
        assertNull(impl.getFloat2());
    }

    /**
     * 本用例执行 {@code ClassUtils.getDeclaredMethodNames}。
     * 同时涉及 {@code Wrapper.getWrapper}。
     */
    @Test
    void test_getDeclaredMethodNames_ContainExtendsParentMethods() throws Exception {
        assertArrayEquals(
                new String[] {
                    "hello",
                },
                Wrapper.getWrapper(Parent1.class).getMethodNames());
        assertArrayEquals(
                new String[] {
                    "hello",
                },
                ClassUtils.getMethodNames(Parent1.class));

        assertArrayEquals(new String[] {}, Wrapper.getWrapper(Son.class).getDeclaredMethodNames());
        assertArrayEquals(new String[] {}, ClassUtils.getDeclaredMethodNames(Son.class));
    }

    /**
     * 本用例执行 {@code ClassUtils.getMethodNames}。同时涉及 {@code Wrapper.getWrapper}。
     */
    @Test
    void test_getMethodNames_ContainExtendsParentMethods() throws Exception {
        String[] methodNamesFromWrapepr = Wrapper.getWrapper(Son.class).getMethodNames();
        String[] methodNamesFromClassUtils = ClassUtils.getMethodNames(Son.class);

        Arrays.sort(methodNamesFromWrapepr);
        Arrays.sort(methodNamesFromClassUtils);

        assertArrayEquals(new String[] {"hello", "world"}, methodNamesFromWrapepr);
        assertArrayEquals(new String[] {"hello", "world"}, methodNamesFromClassUtils);
    }

    /**
     * 验证 {@code w.hasMethod("hashcode")} 为假。
     */
    @Test
    void testWrapImplClass() {
        Wrapper w = Wrapper.getWrapper(Impl0.class);

        String[] propertyNames = w.getPropertyNames();
        Assertions.assertArrayEquals(propertyNames, new String[] {"a", "b", "c"});
        // fields that do not contain the static|final|transient modifier
        Assertions.assertFalse(w.hasProperty("f"));
        Assertions.assertFalse(w.hasProperty("l"));
        Assertions.assertFalse(w.hasProperty("ch"));

        // only has public methods, do not contain the private or comes from object methods
        Assertions.assertTrue(w.hasMethod("publicMethod"));
        Assertions.assertFalse(w.hasMethod("privateMethod"));
        Assertions.assertFalse(w.hasMethod("hashcode"));
    }

    public interface I0 {
        /**
         * 测试服务的 {@code getName} 契约。调用方接收 {@code String} 类型的结果。
         *
         * @return 名称
         */
        String getName();
    }

    /**
     * 测试使用的 {@code I1}，以 {@link org.apache.dubbo.common.bytecode.WrapperTest.I0} 作为协作契约。
     */
    public interface I1 extends I0 {
        /**
         * 测试服务的 {@code setName} 契约。
         *
         * @param name 名称
         */
        void setName(String name);

        /**
         * 测试服务的 {@code hello} 契约。
         *
         * @param name 名称
         */
        void hello(String name);

        /**
         * 测试服务的 {@code showInt} 契约。调用方接收 {@code int} 类型的结果。
         */
        int showInt(int v);

        /**
         * 测试服务的 {@code getFloat} 契约。调用方接收 {@code float} 类型的结果。
         *
         * @return 单精度浮点数
         */
        float getFloat();

        /**
         * 测试服务的 {@code setFloat} 契约。
         */
        void setFloat(float f);
    }

    public interface I2 {
        /**
         * 测试服务的 {@code setFloat} 契约。
         */
        void setFloat(float f);

        /**
         * 测试服务的 {@code setFloat} 契约。
         */
        void setFloat(Float f);
    }

    /**
     * 供代理与字节码生成测试使用的 {@code EmptyService}。
     */
    public interface EmptyService {}

    public interface Parent1 {
        /**
         * 测试服务的 {@code hello} 契约。
         */
        void hello();
    }

    public interface Parent2 {
        /**
         * 测试服务的 {@code world} 契约。
         */
        void world();
    }

    /**
     * 测试使用的 {@code Son}，以 {@link org.apache.dubbo.common.bytecode.WrapperTest.Parent1} 作为协作契约。
     */
    public interface Son extends Parent1, Parent2 {}

    public static class Impl0 {
        public float a, b, c;
        public transient boolean f;
        public static long l = 1;
        public final char ch = 'c';

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        private void privateMethod() {}

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        public void publicMethod() {}
    }

    /**
     * 测试使用的 {@code Impl1}，以 {@link org.apache.dubbo.common.bytecode.WrapperTest.I1} 作为协作契约。
     */
    public static class Impl1 implements I1 {
        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name = "you name";

        /** 由 {@link #setFloat} 更新，{@link #getFloat} 读取。 */
        private float fv = 0;

        /**
         * 读取名称。
         *
         * @return 名称
         */
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }

        public void hello(String name) {
            logger.info("hello {}", name);
        }

        /**
         * 返回路径中使用 {@code v} 作为结果。
         */
        public int showInt(int v) {
            return v;
        }

        /**
         * 返回字段 {@code fv}。
         *
         * @return 单精度浮点数
         */
        public float getFloat() {
            return fv;
        }

        /**
         * 将 {@code f} 保存到字段 {@code fv}。
         */
        public void setFloat(float f) {
            fv = f;
        }
    }

    /**
     * 测试使用的 {@code Impl2}，以 {@link org.apache.dubbo.common.bytecode.WrapperTest.I2} 作为协作契约。
     */
    public static class Impl2 implements I2 {
        /** 由 {@code setFloat} 更新，{@link #getFloat1} 读取。 */
        private float float1;

        /** 由 {@code setFloat} 更新，{@link #getFloat2} 读取。 */
        private Float float2;

        /**
         * 将 {@code f} 保存到字段 {@code float1}。
         */
        @Override
        public void setFloat(float f) {
            this.float1 = f;
        }

        /**
         * 将 {@code f} 保存到字段 {@code float2}。
         */
        @Override
        public void setFloat(Float f) {
            this.float2 = f;
        }

        /**
         * 返回字段 {@code float1}。
         */
        public float getFloat1() {
            return float1;
        }

        /**
         * 返回字段 {@code float2}。
         */
        public Float getFloat2() {
            return float2;
        }
    }

    /**
     * 测试使用的 {@code EmptyServiceImpl}，以 {@link org.apache.dubbo.common.bytecode.WrapperTest.EmptyService} 作为协作契约。
     */
    public static class EmptyServiceImpl implements EmptyService {}
}
