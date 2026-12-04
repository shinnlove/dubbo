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
package org.apache.dubbo.spring.boot.autoconfigure.observability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

/**
 * 保存Spring Boot 集成所需的{@code categories}。
 *
 * Groups {@link ObservationHandler ObservationHandlers} by type.
 * copy from {@link org.springframework.boot.actuate.autoconfigure.observation.ObservationHandlerGrouping}
 * this class is available starting from Boot 3.0. It's not available if you're using Boot < 3.0
 */
class ObservationHandlerGrouping {

    private final List<Class<? extends ObservationHandler>> categories;

    /**
     * 沿用本类的构造流程，以 {@code Collections.singletonList(category)} 作为委托参数。
     */
    ObservationHandlerGrouping(Class<? extends ObservationHandler> category) {
        this(Collections.singletonList(category));
    }

    /**
     * 构造时保存{@code categories}。
     */
    ObservationHandlerGrouping(List<Class<? extends ObservationHandler>> categories) {
        this.categories = categories;
    }

    /**
     * 内部调用 {@link #findCategory}。
     *
     * @param config 配置
     */
    void apply(List<ObservationHandler<?>> handlers, ObservationRegistry.ObservationConfig config) {
        MultiValueMap<Class<? extends ObservationHandler>, ObservationHandler<?>> groupings =
                new LinkedMultiValueMap<>();
        List<ObservationHandler<?>> handlersWithoutCategory = new ArrayList<>();
        for (ObservationHandler<?> handler : handlers) {
            Class<? extends ObservationHandler> category = findCategory(handler);
            if (category != null) {
                groupings.add(category, handler);
            } else {
                handlersWithoutCategory.add(handler);
            }
        }
        for (Class<? extends ObservationHandler> category : this.categories) {
            List<ObservationHandler<?>> handlerGroup = groupings.get(category);
            if (!CollectionUtils.isEmpty(handlerGroup)) {
                config.observationHandler(
                        new ObservationHandler.FirstMatchingCompositeObservationHandler(handlerGroup));
            }
        }
        for (ObservationHandler<?> observationHandler : handlersWithoutCategory) {
            config.observationHandler(observationHandler);
        }
    }

    /**
     * 相关处理委托给 {@code category.isInstance}。
     *
     * @param handler 处理器
     * @return 对应的 Java 类型
     */
    private Class<? extends ObservationHandler> findCategory(ObservationHandler<?> handler) {
        for (Class<? extends ObservationHandler> category : this.categories) {
            if (category.isInstance(handler)) {
                return category;
            }
        }
        return null;
    }
}
