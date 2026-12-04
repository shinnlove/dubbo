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

import org.apache.dubbo.common.convert.Converter;
import org.apache.dubbo.common.convert.ConverterUtil;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.lang.reflect.Array;

import static java.lang.reflect.Array.newInstance;

/**
 * 在 Dubbo SPI 配置中以 {@code string-to-array} 登记到 {@link org.apache.dubbo.common.convert.multiple.MultiValueConverter}。
 * 所在模块负责配置值类型转换。
 *
 * The class to convert {@link String} to array-type object
 *
 * @since 2.7.6
 */
public class StringToArrayConverter implements StringToMultiValueConverter {
    /** 转换器工具。 */
    private ConverterUtil converterUtil;

    /**
     * 使用框架作用域模型 创建 {@code StringToArrayConverter}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public StringToArrayConverter(FrameworkModel frameworkModel) {
        converterUtil = frameworkModel.getBeanFactory().getBean(ConverterUtil.class);
    }

    /**
     * {@code multiValueType != null && multiValueType.isArray()} 成立时返回 {@code true}。
     * 相关处理委托给 {@code multiValueType.isArray}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public boolean accept(Class<String> type, Class<?> multiValueType) {
        if (multiValueType != null && multiValueType.isArray()) {
            return true;
        }
        return false;
    }

    /**
     * 相关处理委托给 {@code Array.set}。
     *
     * @param size 大小
     * @param targetType 目标类型
     * @see org.apache.dubbo.common.convert.multiple.StringToMultiValueConverter#convert(String[],int,Class,Class)
     */
    @Override
    public Object convert(String[] segments, int size, Class<?> targetType, Class<?> elementType) {

        Class<?> componentType = targetType.getComponentType();

        Converter converter = converterUtil.getConverter(String.class, componentType);

        Object array = newInstance(componentType, size);

        for (int i = 0; i < size; i++) {
            Array.set(array, i, converter.convert(segments[i]));
        }

        return array;
    }

    /**
     * 读取优先级。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public int getPriority() {
        return MIN_PRIORITY;
    }
}
