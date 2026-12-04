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

import org.apache.dubbo.common.convert.ConverterUtil;
import org.apache.dubbo.common.convert.StringConverter;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Collection;
import java.util.Optional;

import static org.apache.dubbo.common.utils.ClassUtils.getAllInterfaces;
import static org.apache.dubbo.common.utils.ClassUtils.isAssignableFrom;
import static org.apache.dubbo.common.utils.TypeUtils.findActualTypeArgument;

/**
 * 配置值类型转换中的转换器。
 * 承接 {@link org.apache.dubbo.common.convert.multiple.StringToMultiValueConverter} 的约定。
 *
 * The class to convert {@link String} to {@link Iterable}-based value
 *
 * @since 2.7.6
 */
public abstract class StringToIterableConverter<T extends Iterable> implements StringToMultiValueConverter {
    /** 转换器工具。 */
    private ConverterUtil converterUtil;

    /**
     * 使用框架作用域模型 创建 {@code StringToIterableConverter}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public StringToIterableConverter(FrameworkModel frameworkModel) {
        converterUtil = frameworkModel.getBeanFactory().getBean(ConverterUtil.class);
    }

    /**
     * 检查当前状态。判定条件为 {@code isAssignableFrom(getSupportedType(), multiValueType)}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public boolean accept(Class<String> type, Class<?> multiValueType) {
        return isAssignableFrom(getSupportedType(), multiValueType);
    }

    /**
     * 其中读取字符串转换器的步骤交给 {@link #getStringConverter}。
     *
     * @param size 大小
     * @see org.apache.dubbo.common.convert.multiple.StringToMultiValueConverter#convert(String[],int,Class,Class)
     */
    @Override
    public final Object convert(String[] segments, int size, Class<?> multiValueType, Class<?> elementType) {

        Optional<StringConverter> stringConverter = getStringConverter(elementType);

        return stringConverter
                .map(converter -> {
                    T convertedObject = createMultiValue(size, multiValueType);

                    if (convertedObject instanceof Collection) {
                        Collection collection = (Collection) convertedObject;
                        for (int i = 0; i < size; i++) {
                            String segment = segments[i];
                            Object element = converter.convert(segment);
                            collection.add(element);
                        }
                        return collection;
                    }

                    return convertedObject;
                })
                .orElse(null);
    }

    /**
     * 实现 {@code createMultiValue} 时以大小、{@code multiValueType}为输入，返回 {@code T} 类型的结果。
     *
     * @param size 大小
     */
    protected abstract T createMultiValue(int size, Class<?> multiValueType);

    /**
     * 读取字符串转换器。相关处理委托给 {@code converterUtil.getConverter}。
     *
     * @return 字符串转换器
     */
    protected Optional<StringConverter> getStringConverter(Class<?> elementType) {
        StringConverter converter = (StringConverter) converterUtil.getConverter(String.class, elementType);
        return Optional.ofNullable(converter);
    }

    /**
     * 读取支持的类型。
     * 结果取自 {@code findActualTypeArgument(getClass(), StringToIterableConverter.class, 0)}。
     *
     * @return 支持的类型
     */
    protected final Class<T> getSupportedType() {
        return findActualTypeArgument(getClass(), StringToIterableConverter.class, 0);
    }

    /**
     * 读取优先级。其中读取支持的类型的步骤交给 {@link #getSupportedType}。
     *
     * @see org.apache.dubbo.common.lang.Prioritized#getPriority
     */
    @Override
    public final int getPriority() {
        int level = getAllInterfaces(getSupportedType(), type -> isAssignableFrom(Iterable.class, type))
                .size();
        return MIN_PRIORITY - level;
    }
}
