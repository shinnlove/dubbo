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

import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.rpc.model.ApplicationModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link org.apache.dubbo.common.convert.StringToLongConverter} 的测试。
 * 可从 {@code testAccept} 查看测试输入和断言。
 *
 * {@link StringToLongConverter} Test
 *
 * @since 2.7.6
 */
class StringToLongConverterTest {

    /** 测试使用的转换器。 */
    private StringToLongConverter converter;

    /**
     * 执行用例前调用 {@code getExtensionLoader}，准备测试环境。
     */
    @BeforeEach
    public void init() {
        converter = (StringToLongConverter) getExtensionLoader(Converter.class).getExtension("string-to-long");
    }

    /**
     * 验证 {@code converter.accept(String.class, Long.class)} 为真。
     */
    @Test
    void testAccept() {
        assertTrue(converter.accept(String.class, Long.class));
    }

    /**
     * 验证该场景会抛出 {@code NumberFormatException.class} 对应的异常。
     */
    @Test
    void testConvert() {
        assertEquals(Long.valueOf("1"), converter.convert("1"));
        assertNull(converter.convert(null));
        assertThrows(NumberFormatException.class, () -> {
            converter.convert("ttt");
        });
    }

    /**
     * 读取扩展加载器。
     * 结果取自 {@code ApplicationModel.defaultModel().getDefaultModule().getExtensionLoader(extClass)}。
     *
     * @return 扩展加载器
     */
    private <T> ExtensionLoader<T> getExtensionLoader(Class<T> extClass) {
        return ApplicationModel.defaultModel().getDefaultModule().getExtensionLoader(extClass);
    }
}
