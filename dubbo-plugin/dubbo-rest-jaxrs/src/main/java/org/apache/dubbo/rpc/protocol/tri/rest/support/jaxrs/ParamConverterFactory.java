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
package org.apache.dubbo.rpc.protocol.tri.rest.support.jaxrs;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.utils.CollectionUtils;

import javax.ws.rs.ext.ParamConverter;
import javax.ws.rs.ext.ParamConverterProvider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_ERROR_LOAD_EXTENSION;
import static org.apache.dubbo.common.logger.LoggerFactory.getErrorTypeAwareLogger;

/**
 * JAX-RS 注解适配中的工厂。内部持有 {@code cache}。
 */
final class ParamConverterFactory {

    /** 记录 ParamConverterFactory 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = getErrorTypeAwareLogger(ParamConverterFactory.class);

    /** 缓存的索引，映射类型为 {@code Map<List<Object>, Optional<ParamConverter<?>>>}。 */
    private final Map<List<Object>, Optional<ParamConverter<?>>> cache = CollectionUtils.newConcurrentHashMap();

    /** 由 构造函数 添加元素的列表参数转换器提供者。 */
    private final List<ParamConverterProvider> providers = new ArrayList<>();

    /**
     * 初始化 {@code ParamConverterFactory}。通过 {@code providers} 追加条目。
     */
    ParamConverterFactory() {
        Iterator<ParamConverterProvider> it =
                ServiceLoader.load(ParamConverterProvider.class).iterator();
        while (it.hasNext()) {
            try {
                providers.add(it.next());
            } catch (Throwable t) {
                logger.error(COMMON_ERROR_LOAD_EXTENSION, "", "", "Failed to load ParamConverterProvider", t);
            }
        }
    }

    /**
     * 读取参数转换器。{@code providers.isEmpty()} 成立时返回 {@code null}。
     *
     * @param type 类型
     * @param genericType 泛化调用标记类型
     * @param annotations 注解集合
     * @return 参数转换器
     */
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getParamConverter(Class<T> type, Type genericType, Annotation[] annotations) {
        if (providers.isEmpty()) {
            return null;
        }
        List<Object> key = new ArrayList<>(annotations.length + 2);
        key.add(type);
        key.add(genericType);
        Collections.addAll(key, annotations);
        return (ParamConverter<T>) cache.computeIfAbsent(key, k -> {
                    for (ParamConverterProvider provider : providers) {
                        ParamConverter<T> converter = provider.getConverter(type, genericType, annotations);
                        if (converter != null) {
                            return Optional.of(converter);
                        }
                    }
                    return Optional.empty();
                })
                .orElse(null);
    }
}
