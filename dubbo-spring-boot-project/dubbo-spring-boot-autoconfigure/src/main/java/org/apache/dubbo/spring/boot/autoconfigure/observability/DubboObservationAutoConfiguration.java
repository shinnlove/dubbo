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

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.config.spring.context.event.DubboConfigInitEvent;
import org.apache.dubbo.qos.protocol.QosProtocolWrapper;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.spring.boot.autoconfigure.observability.annotation.ConditionalOnDubboTracingEnable;

import java.util.Arrays;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.observation.DefaultMeterObservationHandler;
import io.micrometer.core.instrument.observation.MeterObservationHandler;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.handler.TracingAwareMeterObservationHandler;
import io.micrometer.tracing.handler.TracingObservationHandler;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import static org.apache.dubbo.spring.boot.util.DubboUtils.DUBBO_PREFIX;

/**
 * Spring Boot 集成中的 {@code DubboObservationAutoConfiguration}。
 * 承接 {@code BeanFactoryAware} 的约定。
 *
 * Register observationRegistry to ApplicationModel.
 * Create observationRegistry when you are using Boot <3.0 or you are not using spring-boot-starter-actuator
 */
@ConditionalOnProperty(prefix = DUBBO_PREFIX, name = "enabled", matchIfMissing = true)
@AutoConfiguration(
        after = DubboMicrometerTracingAutoConfiguration.class,
        afterName = "org.springframework.boot.actuate.autoconfigure.observation.ObservationAutoConfiguration")
@ConditionalOnDubboTracingEnable
@ConditionalOnClass(name = {"io.micrometer.observation.Observation", "io.micrometer.tracing.Tracer"})
public class DubboObservationAutoConfiguration
        implements BeanFactoryAware, ApplicationListener<DubboConfigInitEvent>, Ordered {
    /** 记录 DubboObservationAutoConfiguration 的运行日志。 */
    private final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(QosProtocolWrapper.class);

    /**
     * 构造时保存应用作用域模型。
     *
     * @param applicationModel 应用作用域模型
     */
    public DubboObservationAutoConfiguration(ApplicationModel applicationModel) {
        this.applicationModel = applicationModel;
    }

    /** 应用作用域模型。 */
    private final ApplicationModel applicationModel;

    /** Spring容器。由 {@link #setBeanFactory} 更新的状态。 */
    private BeanFactory beanFactory;

    /**
     * 结果取自 {@code ObservationRegistry.create()}。
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(name = "io.micrometer.observation.ObservationRegistry")
    ObservationRegistry observationRegistry() {
        return ObservationRegistry.create();
    }

    /**
     * 新建并返回 {@code ObservationRegistryPostProcessor}。
     */
    @Bean
    @ConditionalOnMissingBean(
            type = "org.springframework.boot.actuate.autoconfigure.observation.ObservationRegistryPostProcessor")
    @ConditionalOnClass(name = "io.micrometer.observation.ObservationHandler")
    public ObservationRegistryPostProcessor dubboObservationRegistryPostProcessor(
            ObjectProvider<ObservationHandlerGrouping> observationHandlerGrouping,
            ObjectProvider<io.micrometer.observation.ObservationHandler<?>> observationHandlers) {
        return new ObservationRegistryPostProcessor(observationHandlerGrouping, observationHandlers);
    }

    /**
     * 设置Spring容器。
     *
     * @param beanFactory Spring容器
     */
    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    /**
     * 处理应用事件。相关处理委托给 {@code beanFactory.getBean}。
     *
     * @param event 事件
     */
    @Override
    public void onApplicationEvent(DubboConfigInitEvent event) {
        try {
            applicationModel
                    .getBeanFactory()
                    .registerBean(beanFactory.getBean(io.micrometer.observation.ObservationRegistry.class));
            applicationModel.getBeanFactory().registerBean(beanFactory.getBean(io.micrometer.tracing.Tracer.class));
            applicationModel
                    .getBeanFactory()
                    .registerBean(beanFactory.getBean(io.micrometer.tracing.propagation.Propagator.class));
        } catch (NoSuchBeanDefinitionException e) {
            logger.info("Please use a version of micrometer higher than 1.10.0: " + e.getMessage());
        }
    }

    /**
     * 读取顺序。
     *
     * @return 顺序
     */
    @Override
    public int getOrder() {
        return HIGHEST_PRECEDENCE;
    }

    /**
     * Spring Boot 集成中的 {@code OnlyMetricsConfiguration}。
     * 可从 {@code metricsObservationHandlerGrouping} 查看具体处理。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(MeterRegistry.class)
    @ConditionalOnMissingClass("io.micrometer.tracing.Tracer")
    @ConditionalOnMissingBean(
            type = "org.springframework.boot.actuate.autoconfigure.observation.ObservationRegistryPostProcessor")
    static class OnlyMetricsConfiguration {

        /**
         * 新建并返回 {@code ObservationHandlerGrouping}。
         */
        @Bean
        @ConditionalOnClass(name = "io.micrometer.core.instrument.observation.MeterObservationHandler")
        ObservationHandlerGrouping metricsObservationHandlerGrouping() {
            return new ObservationHandlerGrouping(MeterObservationHandler.class);
        }
    }

    /**
     * Spring Boot 集成中的 {@code OnlyTracingConfiguration}。
     * 可从 {@code tracingObservationHandlerGrouping} 查看具体处理。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(io.micrometer.tracing.Tracer.class)
    @ConditionalOnMissingClass("io.micrometer.core.instrument.MeterRegistry")
    @ConditionalOnMissingBean(
            type = "org.springframework.boot.actuate.autoconfigure.observation.ObservationRegistryPostProcessor")
    static class OnlyTracingConfiguration {

        /**
         * 新建并返回 {@code ObservationHandlerGrouping}。
         */
        @Bean
        @ConditionalOnClass(name = "io.micrometer.tracing.handler.TracingObservationHandler")
        ObservationHandlerGrouping tracingObservationHandlerGrouping() {
            return new ObservationHandlerGrouping(TracingObservationHandler.class);
        }
    }

    /**
     * Spring Boot 集成中的 {@code MetricsWithTracingConfiguration}。
     * 可从 {@code metricsAndTracingObservationHandlerGrouping} 查看具体处理。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({MeterRegistry.class, io.micrometer.tracing.Tracer.class})
    @ConditionalOnMissingBean(
            type = "org.springframework.boot.actuate.autoconfigure.observation.ObservationRegistryPostProcessor")
    static class MetricsWithTracingConfiguration {

        /**
         * 新建并返回 {@code ObservationHandlerGrouping}。
         */
        @Bean
        @ConditionalOnClass(
                name = {
                    "io.micrometer.tracing.handler.TracingObservationHandler",
                    "io.micrometer.core.instrument.observation.MeterObservationHandler"
                })
        ObservationHandlerGrouping metricsAndTracingObservationHandlerGrouping() {
            return new ObservationHandlerGrouping(
                    Arrays.asList(TracingObservationHandler.class, MeterObservationHandler.class));
        }
    }

    /**
     * Spring Boot 集成中的 {@code MeterObservationHandlerConfiguration}。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnBean(MeterRegistry.class)
    @ConditionalOnMissingBean(MeterObservationHandler.class)
    static class MeterObservationHandlerConfiguration {

        /**
         * Spring Boot 集成中的 {@code OnlyMetricsMeterObservationHandlerConfiguration}。
         * 可从 {@code defaultMeterObservationHandler} 查看具体处理。
         */
        @ConditionalOnMissingBean(type = "io.micrometer.tracing.Tracer")
        @Configuration(proxyBeanMethods = false)
        static class OnlyMetricsMeterObservationHandlerConfiguration {

            /**
             * 新建并返回 {@code DefaultMeterObservationHandler}。
             */
            @Bean
            @ConditionalOnClass(name = {"io.micrometer.core.instrument.observation.DefaultMeterObservationHandler"})
            DefaultMeterObservationHandler defaultMeterObservationHandler(MeterRegistry meterRegistry) {
                return new DefaultMeterObservationHandler(meterRegistry);
            }
        }

        /**
         * Spring Boot 集成中的 {@code TracingAndMetricsObservationHandlerConfiguration}。
         * 可从 {@code tracingAwareMeterObservationHandler} 查看具体处理。
         */
        @ConditionalOnBean(io.micrometer.tracing.Tracer.class)
        @Configuration(proxyBeanMethods = false)
        static class TracingAndMetricsObservationHandlerConfiguration {

            /**
             * 构造 {@code TracingAwareMeterObservationHandler} 并返回给调用方。
             */
            @Bean
            @ConditionalOnClass(
                    name = {
                        "io.micrometer.tracing.handler.TracingAwareMeterObservationHandler",
                        "io.micrometer.tracing.Tracer",
                        "io.micrometer.core.instrument.MeterRegistry"
                    })
            TracingAwareMeterObservationHandler<Observation.Context> tracingAwareMeterObservationHandler(
                    MeterRegistry meterRegistry, Tracer tracer) {
                DefaultMeterObservationHandler delegate = new DefaultMeterObservationHandler(meterRegistry);
                return new TracingAwareMeterObservationHandler<>(delegate, tracer);
            }
        }
    }
}
