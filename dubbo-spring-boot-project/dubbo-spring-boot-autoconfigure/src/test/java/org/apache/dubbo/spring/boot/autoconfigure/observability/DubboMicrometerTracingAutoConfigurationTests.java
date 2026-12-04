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

import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.handler.DefaultTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingReceiverTracingObservationHandler;
import io.micrometer.tracing.handler.PropagatingSenderTracingObservationHandler;
import io.micrometer.tracing.handler.TracingObservationHandler;
import io.micrometer.tracing.propagation.Propagator;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * {@link org.apache.dubbo.spring.boot.autoconfigure.observability.DubboMicrometerTracingAutoConfiguration} 的测试。
 * 可从 {@code shouldSupplyBeans} 查看测试输入和断言。
 *
 * Tests for {@link DubboMicrometerTracingAutoConfiguration}
 */
class DubboMicrometerTracingAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DubboMicrometerTracingAutoConfiguration.class))
            .withPropertyValues("dubbo.tracing.enabled=true");

    @Test
    void shouldSupplyBeans() {
        this.contextRunner
                .withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
                .run((context) -> {
                    assertThat(context).hasSingleBean(DefaultTracingObservationHandler.class);
                    assertThat(context).hasSingleBean(PropagatingReceiverTracingObservationHandler.class);
                    assertThat(context).hasSingleBean(PropagatingSenderTracingObservationHandler.class);
                });
    }

    @Test
    @SuppressWarnings("rawtypes")
    void shouldSupplyBeansInCorrectOrder() {
        this.contextRunner
                .withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
                .run((context) -> {
                    List<TracingObservationHandler> tracingObservationHandlers = context.getBeanProvider(
                                    TracingObservationHandler.class)
                            .orderedStream()
                            .collect(Collectors.toList());
                    assertThat(tracingObservationHandlers).hasSize(3);
                    assertThat(tracingObservationHandlers.get(0))
                            .isInstanceOf(PropagatingReceiverTracingObservationHandler.class);
                    assertThat(tracingObservationHandlers.get(1))
                            .isInstanceOf(PropagatingSenderTracingObservationHandler.class);
                    assertThat(tracingObservationHandlers.get(2)).isInstanceOf(DefaultTracingObservationHandler.class);
                });
    }

    /**
     * 本用例执行 {@code this.contextRunner.withUserConfiguration}。
     */
    @Test
    void shouldBackOffOnCustomBeans() {
        this.contextRunner.withUserConfiguration(CustomConfiguration.class).run((context) -> {
            assertThat(context).hasBean("customDefaultTracingObservationHandler");
            assertThat(context).hasSingleBean(DefaultTracingObservationHandler.class);
            assertThat(context).hasBean("customPropagatingReceiverTracingObservationHandler");
            assertThat(context).hasSingleBean(PropagatingReceiverTracingObservationHandler.class);
            assertThat(context).hasBean("customPropagatingSenderTracingObservationHandler");
            assertThat(context).hasSingleBean(PropagatingSenderTracingObservationHandler.class);
        });
    }

    @Test
    void shouldNotSupplyBeansIfMicrometerIsMissing() {
        this.contextRunner
                .withClassLoader(new FilteredClassLoader("io.micrometer"))
                .run((context) -> {
                    assertThat(context).doesNotHaveBean(DefaultTracingObservationHandler.class);
                    assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
                    assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
                });
    }

    /**
     * 本用例执行 {@code this.contextRunner.withUserConfiguration}。
     */
    @Test
    void shouldNotSupplyBeansIfTracerIsMissing() {
        this.contextRunner.withUserConfiguration(PropagatorConfiguration.class).run((context) -> {
            assertThat(context).doesNotHaveBean(DefaultTracingObservationHandler.class);
            assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
            assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
        });
    }

    /**
     * 本用例执行 {@code this.contextRunner.withUserConfiguration}。
     */
    @Test
    void shouldNotSupplyBeansIfPropagatorIsMissing() {
        this.contextRunner.withUserConfiguration(TracerConfiguration.class).run((context) -> {
            assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
            assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
        });
    }

    @Test
    void shouldNotSupplyBeansIfTracingIsDisabled() {
        this.contextRunner
                .withUserConfiguration(TracerConfiguration.class, PropagatorConfiguration.class)
                .withPropertyValues("dubbo.tracing.enabled=false")
                .run((context) -> {
                    assertThat(context).doesNotHaveBean(DefaultTracingObservationHandler.class);
                    assertThat(context).doesNotHaveBean(PropagatingReceiverTracingObservationHandler.class);
                    assertThat(context).doesNotHaveBean(PropagatingSenderTracingObservationHandler.class);
                });
    }

    /**
     * 供Spring Boot 集成测试使用的 {@code TracerConfiguration}。可从 {@code tracer} 访问这个对象。
     */
    @Configuration(proxyBeanMethods = false)
    private static class TracerConfiguration {

        /**
         * 结果取自 {@code mock(Tracer.class)}。
         */
        @Bean
        Tracer tracer() {
            return mock(Tracer.class);
        }
    }

    /**
     * 供Spring Boot 集成测试使用的 {@code PropagatorConfiguration}。
     * 可从 {@code propagator} 访问这个对象。
     */
    @Configuration(proxyBeanMethods = false)
    private static class PropagatorConfiguration {

        /**
         * 结果取自 {@code mock(Propagator.class)}。
         */
        @Bean
        Propagator propagator() {
            return mock(Propagator.class);
        }
    }

    /**
     * 供Spring Boot 集成测试使用的 {@code CustomConfiguration}。
     * 可从 {@code customDefaultTracingObservationHandler} 访问这个对象。
     */
    @Configuration(proxyBeanMethods = false)
    private static class CustomConfiguration {

        /**
         * 结果取自 {@code mock(DefaultTracingObservationHandler.class)}。
         */
        @Bean
        DefaultTracingObservationHandler customDefaultTracingObservationHandler() {
            return mock(DefaultTracingObservationHandler.class);
        }

        /**
         * 结果取自 {@code mock(PropagatingReceiverTracingObservationHandler.class)}。
         */
        @Bean
        PropagatingReceiverTracingObservationHandler<?> customPropagatingReceiverTracingObservationHandler() {
            return mock(PropagatingReceiverTracingObservationHandler.class);
        }

        /**
         * 结果取自 {@code mock(PropagatingSenderTracingObservationHandler.class)}。
         */
        @Bean
        PropagatingSenderTracingObservationHandler<?> customPropagatingSenderTracingObservationHandler() {
            return mock(PropagatingSenderTracingObservationHandler.class);
        }
    }
}
