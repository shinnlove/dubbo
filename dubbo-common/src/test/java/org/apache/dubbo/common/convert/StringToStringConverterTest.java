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
package org.apache.dubbo.common.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.extension.ExtensionLoader.getExtensionLoader;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.common.convert.StringToStringConverter} 的测试。
 * 可从 {@code testAccept} 查看测试输入和断言。
 *
 * {@link StringToStringConverter} Test
 *
 * @since 2.7.6
 */
class StringToStringConverterTest {

    /** 测试使用的转换器。 */
    private StringToStringConverter converter;

    /**
     * 执行用例前调用 {@code getExtensionLoader}，准备测试环境。
     */
    @BeforeEach
    public void init() {
        converter =
                (StringToStringConverter) getExtensionLoader(Converter.class).getExtension("string-to-string");
    }

    /**
     * 验证 {@code converter.accept(String.class, String.class)} 为真。
     */
    @Test
    void testAccept() {
        assertTrue(converter.accept(String.class, String.class));
    }

    /**
     * 验证 {@code converter.convert(null)} 为空。
     */
    @Test
    void testConvert() {
        assertEquals("1", converter.convert("1"));
        assertNull(converter.convert(null));
    }
}
