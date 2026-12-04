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
package org.apache.dubbo.common.convert.multiple;

import org.apache.dubbo.rpc.model.FrameworkModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static java.util.Objects.deepEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.common.convert.multiple.StringToArrayConverter} 的测试。
 * 可从 {@code testAccept} 查看测试输入和断言。
 *
 * {@link StringToArrayConverter} Test
 *
 * @since 2.7.6
 */
class StringToArrayConverterTest {

    /** 由 {@link #init} 更新的状态。 */
    private StringToArrayConverter converter;

    /**
     * 执行用例前调用 {@code FrameworkModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void init() {
        converter = new StringToArrayConverter(FrameworkModel.defaultModel());
    }

    /**
     * 验证 {@code converter.accept(null, null)} 为假。
     */
    @Test
    void testAccept() {
        assertTrue(converter.accept(String.class, char[].class));
        assertTrue(converter.accept(null, char[].class));
        assertFalse(converter.accept(null, String.class));
        assertFalse(converter.accept(null, String.class));
        assertFalse(converter.accept(null, null));
    }

    /**
     * 验证 {@code converter.convert(null, Integer[].class, null)} 为空。
     */
    @Test
    void testConvert() {
        assertTrue(deepEquals(new Integer[] {123}, converter.convert("123", Integer[].class, Integer.class)));
        assertTrue(deepEquals(new Integer[] {1, 2, 3}, converter.convert("1,2,3", Integer[].class, null)));
        assertNull(converter.convert("", Integer[].class, null));
        assertNull(converter.convert(null, Integer[].class, null));
    }

    /**
     * 核对 {@code converter.getSourceType()} 的结果，预期为 {@code String.class}。
     */
    @Test
    void testGetSourceType() {
        assertEquals(String.class, converter.getSourceType());
    }

    /**
     * 核对 {@code converter.getPriority()} 的结果，预期为 {@code Integer.MAX_VALUE}。
     */
    @Test
    void testGetPriority() {
        assertEquals(Integer.MAX_VALUE, converter.getPriority());
    }
}
