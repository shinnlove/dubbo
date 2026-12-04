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
package org.apache.dubbo.config.spring.isolation.spring.annotation;

import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.ProtocolConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.ServiceConfig;
import org.apache.dubbo.config.spring.SysProps;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.apache.dubbo.config.spring.isolation.spring.BaseTest;
import org.apache.dubbo.config.spring.isolation.spring.support.DemoServiceExecutor;
import org.apache.dubbo.config.spring.isolation.spring.support.HelloServiceExecutor;

import java.util.Map;
import java.util.concurrent.Executor;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_ISOLATION;

/**
 * {@code AnnotationIsolation} 的测试。可从 {@code test} 查看测试输入和断言。
 */
public class AnnotationIsolationTest extends BaseTest {

    // SysProps set inside the test would otherwise leak into other test classes running in the
    // same JVM: Dubbo resolves dubbo.metrics.* from System properties with the highest precedence.
    /**
     * 用例结束后调用 {@code SysProps.clear}，完成测试清理。
     */
    @AfterEach
    public void afterEach() {
        SysProps.clear();
    }

    /**
     * 本用例执行 {@code providerContext.start}。同时涉及 {@code SysProps.clear}。
     */
    @Test
    public void test() throws Exception {
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
        // start provider app
        AnnotationConfigApplicationContext providerContext =
                new AnnotationConfigApplicationContext(ProviderConfiguration.class);
        providerContext.start();

        // start consumer app
        AnnotationConfigApplicationContext consumerContext =
                new AnnotationConfigApplicationContext(ConsumerConfiguration.class);
        consumerContext.start();

        // getAndSet serviceConfig
        setServiceConfig(providerContext);

        // assert isolation of executor
        assertExecutor(providerContext, consumerContext);

        // close context
        providerContext.close();
        consumerContext.close();
    }

    /**
     * 设置服务发布配置。相关处理委托给 {@code providerContext.getBeansOfType}。
     *
     * @param providerContext 提供者上下文
     */
    private void setServiceConfig(AnnotationConfigApplicationContext providerContext) {
        Map<String, ServiceConfig> serviceConfigMap = providerContext.getBeansOfType(ServiceConfig.class);
        serviceConfig1 =
                serviceConfigMap.get("ServiceBean:org.apache.dubbo.config.spring.api.DemoService:1.0.0:Group1");
        serviceConfig2 =
                serviceConfigMap.get("ServiceBean:org.apache.dubbo.config.spring.api.HelloService:2.0.0:Group2");
        serviceConfig3 =
                serviceConfigMap.get("ServiceBean:org.apache.dubbo.config.spring.api.HelloService:3.0.0:Group3");
    }

    // note scanBasePackages, refer three service with dubbo and tri protocol
    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ConsumerConfiguration}。
     * 可从 {@code registryConfig} 访问这个对象。
     */
    @Configuration
    @EnableDubbo(scanBasePackages = "org.apache.dubbo.demo.consumer.comp")
    @ComponentScan(value = {"org.apache.dubbo.config.spring.isolation.spring.annotation.consumer"})
    static class ConsumerConfiguration {
        /**
         * 相关处理委托给 {@code registryConfig.setAddress}。
         */
        @Bean
        public RegistryConfig registryConfig() {
            RegistryConfig registryConfig = new RegistryConfig();
            registryConfig.setAddress("zookeeper://127.0.0.1:2181");
            return registryConfig;
        }

        /**
         * 返回路径中使用 {@code applicationConfig} 作为结果。
         */
        @Bean
        public ApplicationConfig applicationConfig() {
            ApplicationConfig applicationConfig = new ApplicationConfig("consumer-app");
            return applicationConfig;
        }
    }

    // note scanBasePackages, expose three service with dubbo and tri protocol
    /**
     * 供Spring 容器中的服务配置测试使用的 {@code ProviderConfiguration}。
     * 可从 {@code registryConfig} 访问这个对象。
     */
    @Configuration
    @EnableDubbo(scanBasePackages = "org.apache.dubbo.config.spring.isolation.spring.annotation.provider")
    static class ProviderConfiguration {
        /**
         * 相关处理委托给 {@code registryConfig.setAddress}。
         */
        @Bean
        public RegistryConfig registryConfig() {
            RegistryConfig registryConfig = new RegistryConfig();
            registryConfig.setAddress("zookeeper://127.0.0.1:2181");
            return registryConfig;
        }

        // NOTE: we need config executor-management-mode="isolation"
        /**
         * 相关处理委托给 {@code applicationConfig.setExecutorManagementMode}。
         */
        @Bean
        public ApplicationConfig applicationConfig() {
            ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");

            applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_ISOLATION);
            return applicationConfig;
        }

        // expose services with dubbo protocol
        /**
         * 相关处理委托给 {@code NetUtils.getAvailablePort}。
         */
        @Bean
        public ProtocolConfig dubbo() {
            ProtocolConfig protocolConfig = new ProtocolConfig("dubbo", NetUtils.getAvailablePort());
            return protocolConfig;
        }

        // expose services with tri protocol
        /**
         * 相关处理委托给 {@code NetUtils.getAvailablePort}。
         */
        @Bean
        public ProtocolConfig tri() {
            ProtocolConfig protocolConfig = new ProtocolConfig("tri", NetUtils.getAvailablePort());
            return protocolConfig;
        }

        // customized thread pool
        /**
         * 新建并返回 {@code DemoServiceExecutor}。
         */
        @Bean("executor-demo-service")
        public Executor demoServiceExecutor() {
            return new DemoServiceExecutor();
        }

        // customized thread pool
        /**
         * 新建并返回 {@code HelloServiceExecutor}。
         */
        @Bean("executor-hello-service")
        public Executor helloServiceExecutor() {
            return new HelloServiceExecutor();
        }
    }
}
