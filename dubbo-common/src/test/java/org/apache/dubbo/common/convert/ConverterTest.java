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
import org.apache.dubbo.rpc.model.FrameworkModel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * {@link org.apache.dubbo.common.convert.Converter} 的测试。
 * 可从 {@code testGetConverter} 查看测试输入和断言。
 *
 * {@link Converter} Test-Cases
 *
 * @since 2.7.8
 */
class ConverterTest {

    /** 测试使用的转换器工具。 */
    private ConverterUtil converterUtil;

    /**
     * 执行用例前调用 {@code FrameworkModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        converterUtil = FrameworkModel.defaultModel().getBeanFactory().getBean(ConverterUtil.class);
    }

    /**
     * 用例结束后调用 {@code FrameworkModel.destroyAll}，完成测试清理。
     */
    @AfterEach
    public void tearDown() {
        FrameworkModel.destroyAll();
    }

    @Test
    void testGetConverter() {
        getExtensionLoader(Converter.class).getSupportedExtensionInstances().forEach(converter -> {
            assertSame(converter, converterUtil.getConverter(converter.getSourceType(), converter.getTargetType()));
        });
    }

    /**
     * 核对 {@code converterUtil.convertIfPossible("1", Double.class)} 的结果，预期为 {@code Double.valueOf(1)}。
     */
    @Test
    void testConvertIfPossible() {
        assertEquals(Integer.valueOf(2), converterUtil.convertIfPossible("2", Integer.class));
        assertEquals(Boolean.FALSE, converterUtil.convertIfPossible("false", Boolean.class));
        assertEquals(Double.valueOf(1), converterUtil.convertIfPossible("1", Double.class));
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
