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

import java.util.List;
import java.util.stream.Collectors;

import io.micrometer.observation.ObservationHandler;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * Spring Boot 集成中的处理器。承接 {@code BeanPostProcessor} 的约定。
 *
 * registry observationHandlers to observationConfig
 */
public class ObservationRegistryPostProcessor implements BeanPostProcessor {
    /** 在 {@link #postProcessAfterInitialization} 中通过 {@code ifAvailable} 访问的 {@code ObjectProvider}。 */
    private final ObjectProvider<ObservationHandlerGrouping> observationHandlerGrouping;

    /** 在 {@link #postProcessAfterInitialization} 中通过 {@code orderedStream} 访问的 {@code ObjectProvider}。 */
    private final ObjectProvider<ObservationHandler<?>> observationHandlers;

    /**
     * 构造时保存{@code observationHandlerGrouping}、{@code observationHandlers}。
     */
    public ObservationRegistryPostProcessor(
            ObjectProvider<ObservationHandlerGrouping> observationHandlerGrouping,
            ObjectProvider<ObservationHandler<?>> observationHandlers) {
        this.observationHandlerGrouping = observationHandlerGrouping;
        this.observationHandlers = observationHandlers;
    }

    /**
     * 相关处理委托给 {@code observationHandlers.orderedStream}。
     *
     * @param bean Bean对象
     * @param beanName Bean名称
     */
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof ObservationRegistry) {
            ObservationRegistry observationRegistry = (ObservationRegistry) bean;
            List<ObservationHandler<?>> observationHandlerList =
                    observationHandlers.orderedStream().collect(Collectors.toList());
            observationHandlerGrouping.ifAvailable(grouping -> {
                grouping.apply(observationHandlerList, observationRegistry.observationConfig());
            });
        }
        return bean;
    }
}
