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
package org.apache.dubbo.config.spring.context.annotation.consumer;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.context.annotation.DubboComponentScan;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * 供Spring 容器中的服务配置测试使用的 {@code ConsumerConfiguration}。
 * 可从 {@code applicationConfig} 访问这个对象。
 */
@Configuration("consumerConfiguration")
@DubboComponentScan(basePackageClasses = ConsumerConfiguration.class)
@PropertySource("META-INF/default.properties")
public class ConsumerConfiguration {

    /** 测试使用的远端URL。 */
    private static final String remoteURL = "dubbo://127.0.0.1:12345?version=2.5.7";

    /**
     * 相关处理委托给 {@code applicationConfig.setName}。
     *
     * Current application configuration, to replace XML config:
     * <prev>
     * &lt;dubbo:application name="dubbo-demo-application"/&gt;
     * </prev>
     *
     * @return {@link ApplicationConfig} Bean
     */
    @Bean("dubbo-demo-application")
    public ApplicationConfig applicationConfig() {
        ApplicationConfig applicationConfig = new ApplicationConfig();
        applicationConfig.setName("dubbo-demo-application");
        return applicationConfig;
    }

    /**
     * 相关处理委托给 {@code registryConfig.setAddress}。
     *
     * Current registry center configuration, to replace XML config:
     * <prev>
     * &lt;dubbo:registry address="N/A"/&gt;
     * </prev>
     *
     * @return {@link RegistryConfig} Bean
     */
    @Bean
    public RegistryConfig registryConfig() {
        RegistryConfig registryConfig = new RegistryConfig();
        registryConfig.setAddress("N/A");
        return registryConfig;
    }

    /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
    @Autowired
    private DemoService demoServiceFromAncestor;

    /** 由 {@code setDemoService} 更新，{@code getDemoService} 读取。 */
    @Reference(version = "2.5.7", url = remoteURL)
    private DemoService demoService;

    /**
     * 返回字段 {@code demoService}。
     */
    public DemoService getDemoService() {
        return demoService;
    }

    /**
     * 将 {@code demoService} 保存到字段 {@code demoService}。
     */
    public void setDemoService(DemoService demoService) {
        this.demoService = demoService;
    }

    /**
     * 新建并返回 {@code Child}。
     */
    @Bean
    public Child c() {
        return new Child();
    }

    public abstract static class Ancestor {

        /** 由 {@code setDemoServiceFromAncestor} 更新，{@code getDemoServiceFromAncestor} 读取。 */
        @Reference(version = "2.5.7", url = remoteURL)
        private DemoService demoServiceFromAncestor;

        /**
         * 返回字段 {@code demoServiceFromAncestor}。
         */
        public DemoService getDemoServiceFromAncestor() {
            return demoServiceFromAncestor;
        }

        /**
         * 将 {@code demoServiceFromAncestor} 保存到字段 {@code demoServiceFromAncestor}。
         */
        public void setDemoServiceFromAncestor(DemoService demoServiceFromAncestor) {
            this.demoServiceFromAncestor = demoServiceFromAncestor;
        }
    }

    /**
     * 测试使用的 {@code Parent}，以 {@link org.apache.dubbo.config.spring.context.annotation.consumer.ConsumerConfiguration.Ancestor} 作为协作契约。
     */
    public abstract static class Parent extends Ancestor {

        /** 由 {@code setDemoServiceFromParent} 更新，{@code getDemoServiceFromParent} 读取。 */
        private DemoService demoServiceFromParent;

        /**
         * 返回字段 {@code demoServiceFromParent}。
         */
        public DemoService getDemoServiceFromParent() {
            return demoServiceFromParent;
        }

        /**
         * 将 {@code demoServiceFromParent} 保存到字段 {@code demoServiceFromParent}。
         */
        @Reference(version = "2.5.7", url = remoteURL)
        public void setDemoServiceFromParent(DemoService demoServiceFromParent) {
            this.demoServiceFromParent = demoServiceFromParent;
        }
    }

    /**
     * 测试使用的 {@code Child}，以 {@link org.apache.dubbo.config.spring.context.annotation.consumer.ConsumerConfiguration.Parent} 作为协作契约。
     */
    public static class Child extends Parent {

        /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
        @Autowired
        private DemoService demoService;

        /** 由 {@code setDemoServiceFromChild} 更新，{@code getDemoServiceFromChild} 读取。 */
        @Reference(version = "2.5.7", url = remoteURL)
        private DemoService demoServiceFromChild;

        /**
         * 返回字段 {@code demoService}。
         */
        public DemoService getDemoService() {
            return demoService;
        }

        /**
         * 返回字段 {@code demoServiceFromChild}。
         */
        public DemoService getDemoServiceFromChild() {
            return demoServiceFromChild;
        }

        /**
         * 将 {@code demoServiceFromChild} 保存到字段 {@code demoServiceFromChild}。
         */
        public void setDemoServiceFromChild(DemoService demoServiceFromChild) {
            this.demoServiceFromChild = demoServiceFromChild;
        }
    }
}
