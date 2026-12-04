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
package org.apache.dubbo.spring.boot.autoconfigure.observability.otel;

import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.utils.ClassUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.spring.boot.autoconfigure.DubboConfigurationProperties;
import org.apache.dubbo.spring.boot.autoconfigure.observability.DubboMicrometerTracingAutoConfiguration;
import org.apache.dubbo.spring.boot.autoconfigure.observability.ObservabilityUtils;
import org.apache.dubbo.spring.boot.autoconfigure.observability.annotation.ConditionalOnDubboTracingEnable;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import io.opentelemetry.api.common.AttributeKey;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import static org.apache.dubbo.spring.boot.util.DubboUtils.DUBBO_PREFIX;

/**
 * 保存Spring Boot 集成所需的Dubbo配置属性集合。
 *
 * provider OpenTelemetry when you are using Boot <3.0 or you are not using spring-boot-starter-actuator
 */
@ConditionalOnProperty(prefix = DUBBO_PREFIX, name = "enabled", matchIfMissing = true)
@AutoConfiguration(
        before = DubboMicrometerTracingAutoConfiguration.class,
        afterName = "org.springframework.boot.actuate.autoconfigure.tracing.OpenTelemetryAutoConfiguration")
@ConditionalOnDubboTracingEnable
@ConditionalOnClass(
        name = {
            "io.micrometer.tracing.otel.bridge.OtelTracer",
            "io.opentelemetry.sdk.trace.SdkTracerProvider",
            "io.opentelemetry.api.OpenTelemetry",
            "io.micrometer.tracing.SpanCustomizer"
        })
@EnableConfigurationProperties(DubboConfigurationProperties.class)
public class OpenTelemetryAutoConfiguration {

    /**
     * 字符串常量，取值为 {@code "unknown_dubbo_service"}。
     *
     * Default value for application name if {@code spring.application.name} is not set.
     */
    private static final String DEFAULT_APPLICATION_NAME = "unknown_dubbo_service";

    /** Dubbo配置属性集合。 */
    private final DubboConfigurationProperties dubboConfigProperties;

    /**
     * 构造时保存Dubbo配置属性集合。
     *
     * @param dubboConfigProperties Dubbo配置属性集合
     */
    OpenTelemetryAutoConfiguration(DubboConfigurationProperties dubboConfigProperties) {
        this.dubboConfigProperties = dubboConfigProperties;
    }

    /**
     * 相关处理委托给 {@code io.opentelemetry.sdk.OpenTelemetrySdk.builder}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.api.OpenTelemetry openTelemetry(
            io.opentelemetry.sdk.trace.SdkTracerProvider sdkTracerProvider,
            io.opentelemetry.context.propagation.ContextPropagators contextPropagators) {
        return io.opentelemetry.sdk.OpenTelemetrySdk.builder()
                .setTracerProvider(sdkTracerProvider)
                .setPropagators(contextPropagators)
                .build();
    }

    /**
     * 相关处理委托给 {@code dubboConfigProperties.getApplication}。
     *
     * @param environment 配置环境
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.sdk.trace.SdkTracerProvider otelSdkTracerProvider(
            Environment environment,
            ObjectProvider<io.opentelemetry.sdk.trace.SpanProcessor> spanProcessors,
            io.opentelemetry.sdk.trace.samplers.Sampler sampler) {
        String applicationName = dubboConfigProperties.getApplication().getName();
        if (StringUtils.isBlank(applicationName)) {
            applicationName = environment.getProperty("spring.application.name", DEFAULT_APPLICATION_NAME);
        }

        // Due to https://github.com/micrometer-metrics/tracing/issues/343
        String RESOURCE_ATTRIBUTES_CLASS_NAME = "io.opentelemetry.semconv.ResourceAttributes";
        boolean isLowVersion = !ClassUtils.isPresent(
                RESOURCE_ATTRIBUTES_CLASS_NAME, Thread.currentThread().getContextClassLoader());
        AttributeKey<String> serviceNameAttributeKey = AttributeKey.stringKey("service.name");
        String SERVICE_NAME = "SERVICE_NAME";

        if (isLowVersion) {
            RESOURCE_ATTRIBUTES_CLASS_NAME = "io.opentelemetry.semconv.resource.attributes.ResourceAttributes";
        }
        try {
            serviceNameAttributeKey = (AttributeKey<String>) ClassUtils.resolveClass(
                            RESOURCE_ATTRIBUTES_CLASS_NAME,
                            Thread.currentThread().getContextClassLoader())
                    .getDeclaredField(SERVICE_NAME)
                    .get(null);
        } catch (Throwable ignored) {
        }
        io.opentelemetry.sdk.trace.SdkTracerProviderBuilder builder =
                io.opentelemetry.sdk.trace.SdkTracerProvider.builder()
                        .setSampler(sampler)
                        .setResource(io.opentelemetry.sdk.resources.Resource.create(
                                io.opentelemetry.api.common.Attributes.of(serviceNameAttributeKey, applicationName)));
        spanProcessors.orderedStream().forEach(builder::addSpanProcessor);
        return builder.build();
    }

    /**
     * 相关处理委托给 {@code io.opentelemetry.context.propagation.ContextPropagators.create}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.context.propagation.ContextPropagators otelContextPropagators(
            ObjectProvider<io.opentelemetry.context.propagation.TextMapPropagator> textMapPropagators) {
        return io.opentelemetry.context.propagation.ContextPropagators.create(
                io.opentelemetry.context.propagation.TextMapPropagator.composite(
                        textMapPropagators.orderedStream().collect(Collectors.toList())));
    }

    /**
     * 相关处理委托给 {@code io.opentelemetry.sdk.trace.samplers.Sampler.traceIdRatioBased}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.sdk.trace.samplers.Sampler otelSampler() {
        io.opentelemetry.sdk.trace.samplers.Sampler rootSampler =
                io.opentelemetry.sdk.trace.samplers.Sampler.traceIdRatioBased(
                        this.dubboConfigProperties.getTracing().getSampling().getProbability());
        return io.opentelemetry.sdk.trace.samplers.Sampler.parentBased(rootSampler);
    }

    /**
     * 相关处理委托给 {@code io.opentelemetry.sdk.trace.export.BatchSpanProcessor.builder}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.sdk.trace.SpanProcessor otelSpanProcessor(
            ObjectProvider<io.opentelemetry.sdk.trace.export.SpanExporter> spanExporters,
            ObjectProvider<io.micrometer.tracing.exporter.SpanExportingPredicate> spanExportingPredicates,
            ObjectProvider<io.micrometer.tracing.exporter.SpanReporter> spanReporters,
            ObjectProvider<io.micrometer.tracing.exporter.SpanFilter> spanFilters) {
        return io.opentelemetry.sdk.trace.export.BatchSpanProcessor.builder(
                        new io.micrometer.tracing.otel.bridge.CompositeSpanExporter(
                                spanExporters.orderedStream().collect(Collectors.toList()),
                                spanExportingPredicates.orderedStream().collect(Collectors.toList()),
                                spanReporters.orderedStream().collect(Collectors.toList()),
                                spanFilters.orderedStream().collect(Collectors.toList())))
                .build();
    }

    /**
     * 结果取自 {@code openTelemetry.getTracer("org.apache.dubbo", Version.getVersion())}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.opentelemetry.api.trace.Tracer otelTracer(io.opentelemetry.api.OpenTelemetry openTelemetry) {
        return openTelemetry.getTracer("org.apache.dubbo", Version.getVersion());
    }

    /**
     * 相关处理委托给 {@code this.dubboConfigProperties.getTracing}。
     */
    @Bean
    @ConditionalOnMissingBean(io.micrometer.tracing.Tracer.class)
    io.micrometer.tracing.otel.bridge.OtelTracer micrometerOtelTracer(
            io.opentelemetry.api.trace.Tracer tracer,
            io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher eventPublisher,
            io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext otelCurrentTraceContext) {
        return new io.micrometer.tracing.otel.bridge.OtelTracer(
                tracer,
                otelCurrentTraceContext,
                eventPublisher,
                new io.micrometer.tracing.otel.bridge.OtelBaggageManager(
                        otelCurrentTraceContext,
                        this.dubboConfigProperties.getTracing().getBaggage().getRemoteFields(),
                        Collections.emptyList()));
    }

    /**
     * 新建并返回 {@code io.micrometer.tracing.otel.bridge.OtelPropagator}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.micrometer.tracing.otel.bridge.OtelPropagator otelPropagator(
            io.opentelemetry.context.propagation.ContextPropagators contextPropagators,
            io.opentelemetry.api.trace.Tracer tracer) {
        return new io.micrometer.tracing.otel.bridge.OtelPropagator(contextPropagators, tracer);
    }

    /**
     * 新建并返回 {@code OTelEventPublisher}。
     *
     * @param eventListeners 事件监听器集合
     */
    @Bean
    @ConditionalOnMissingBean
    io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher otelTracerEventPublisher(
            List<io.micrometer.tracing.otel.bridge.EventListener> eventListeners) {
        return new OTelEventPublisher(eventListeners);
    }

    /**
     * 相关处理委托给 {@code io.opentelemetry.context.ContextStorage.addWrapper}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext otelCurrentTraceContext(
            io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher publisher) {
        io.opentelemetry.context.ContextStorage.addWrapper(
                new io.micrometer.tracing.otel.bridge.EventPublishingContextWrapper(publisher));
        return new io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext();
    }

    /**
     * 新建并返回 {@code io.micrometer.tracing.otel.bridge.Slf4JEventListener}。
     */
    @Bean
    @ConditionalOnMissingBean
    io.micrometer.tracing.otel.bridge.Slf4JEventListener otelSlf4JEventListener() {
        return new io.micrometer.tracing.otel.bridge.Slf4JEventListener();
    }

    /**
     * 新建并返回 {@code io.micrometer.tracing.otel.bridge.OtelSpanCustomizer}。
     */
    @Bean
    @ConditionalOnMissingBean(io.micrometer.tracing.SpanCustomizer.class)
    io.micrometer.tracing.otel.bridge.OtelSpanCustomizer otelSpanCustomizer() {
        return new io.micrometer.tracing.otel.bridge.OtelSpanCustomizer();
    }

    /**
     * 保存Spring Boot 集成所需的Dubbo配置属性集合。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = ObservabilityUtils.DUBBO_TRACING_BAGGAGE, name = "enabled", matchIfMissing = true)
    static class BaggageConfiguration {

        /** Dubbo配置属性集合。 */
        private final DubboConfigurationProperties dubboConfigProperties;

        /**
         * 构造时保存Dubbo配置属性集合。
         *
         * @param dubboConfigProperties Dubbo配置属性集合
         */
        BaggageConfiguration(DubboConfigurationProperties dubboConfigProperties) {
            this.dubboConfigProperties = dubboConfigProperties;
        }

        /**
         * 相关处理委托给 {@code this.dubboConfigProperties.getTracing}。
         */
        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(
                prefix = ObservabilityUtils.DUBBO_TRACING_PROPAGATION,
                name = "type",
                havingValue = "W3C",
                matchIfMissing = true)
        @ConditionalOnClass(name = {"io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext"})
        io.opentelemetry.context.propagation.TextMapPropagator w3cTextMapPropagatorWithBaggage(
                io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext otelCurrentTraceContext) {
            List<String> remoteFields =
                    this.dubboConfigProperties.getTracing().getBaggage().getRemoteFields();
            return io.opentelemetry.context.propagation.TextMapPropagator.composite(
                    io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator.getInstance(),
                    io.opentelemetry.api.baggage.propagation.W3CBaggagePropagator.getInstance(),
                    new io.micrometer.tracing.otel.propagation.BaggageTextMapPropagator(
                            remoteFields,
                            new io.micrometer.tracing.otel.bridge.OtelBaggageManager(
                                    otelCurrentTraceContext, remoteFields, Collections.emptyList())));
        }

        /**
         * 相关处理委托给 {@code this.dubboConfigProperties.getTracing}。
         */
        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(prefix = ObservabilityUtils.DUBBO_TRACING_PROPAGATION, name = "type", havingValue = "B3")
        io.opentelemetry.context.propagation.TextMapPropagator b3BaggageTextMapPropagator(
                io.micrometer.tracing.otel.bridge.OtelCurrentTraceContext otelCurrentTraceContext) {
            List<String> remoteFields =
                    this.dubboConfigProperties.getTracing().getBaggage().getRemoteFields();
            return io.opentelemetry.context.propagation.TextMapPropagator.composite(
                    io.opentelemetry.extension.trace.propagation.B3Propagator.injectingSingleHeader(),
                    new io.micrometer.tracing.otel.propagation.BaggageTextMapPropagator(
                            remoteFields,
                            new io.micrometer.tracing.otel.bridge.OtelBaggageManager(
                                    otelCurrentTraceContext, remoteFields, Collections.emptyList())));
        }

        /**
         * 构造 {@code io.micrometer.tracing.otel.bridge.Slf4JBaggageEventListener} 并返回给调用方。
         */
        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(
                prefix = ObservabilityUtils.DUBBO_TRACING_BAGGAGE_CORRELATION,
                name = "enabled",
                matchIfMissing = true)
        io.micrometer.tracing.otel.bridge.Slf4JBaggageEventListener otelSlf4JBaggageEventListener() {
            return new io.micrometer.tracing.otel.bridge.Slf4JBaggageEventListener(this.dubboConfigProperties
                    .getTracing()
                    .getBaggage()
                    .getCorrelation()
                    .getFields());
        }
    }

    /**
     * Spring Boot 集成中的 {@code NoBaggageConfiguration}。
     * 可从 {@code b3TextMapPropagator} 查看具体处理。
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = ObservabilityUtils.DUBBO_TRACING_BAGGAGE, name = "enabled", havingValue = "false")
    static class NoBaggageConfiguration {

        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(prefix = ObservabilityUtils.DUBBO_TRACING_PROPAGATION, name = "type", havingValue = "B3")
        io.opentelemetry.extension.trace.propagation.B3Propagator b3TextMapPropagator() {
            return io.opentelemetry.extension.trace.propagation.B3Propagator.injectingSingleHeader();
        }

        /**
         * 结果取自 {@code io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator.getInstance()}。
         */
        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(
                prefix = ObservabilityUtils.DUBBO_TRACING_PROPAGATION,
                name = "type",
                havingValue = "W3C",
                matchIfMissing = true)
        io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator w3cTextMapPropagatorWithoutBaggage() {
            return io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator.getInstance();
        }
    }

    /**
     * Spring Boot 集成中的 {@code OTelEventPublisher}。
     * 承接 {@code io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher} 的约定。
     */
    static class OTelEventPublisher implements io.micrometer.tracing.otel.bridge.OtelTracer.EventPublisher {

        /** 监听器集合。 */
        private final List<io.micrometer.tracing.otel.bridge.EventListener> listeners;

        /**
         * 构造时保存监听器集合。
         *
         * @param listeners 监听器集合
         */
        OTelEventPublisher(List<io.micrometer.tracing.otel.bridge.EventListener> listeners) {
            this.listeners = listeners;
        }

        /**
         * 发布事件。相关处理委托给 {@code listener.onEvent}。
         *
         * @param event 事件
         */
        @Override
        public void publishEvent(Object event) {
            for (io.micrometer.tracing.otel.bridge.EventListener listener : this.listeners) {
                listener.onEvent(event);
            }
        }
    }
}
