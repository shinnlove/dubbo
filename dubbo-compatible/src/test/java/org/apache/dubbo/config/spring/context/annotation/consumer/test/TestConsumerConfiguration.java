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
package org.apache.dubbo.config.spring.context.annotation.consumer.test;

import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.spring.api.DemoService;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 供Spring 容器中的服务配置测试使用的 {@code TestConsumerConfiguration}。
 * 可从 {@code getAutowiredDemoService} 访问这个对象。
 *
 * Test Consumer Configuration
 *
 * @since 2.5.7
 */
@EnableDubbo(scanBasePackageClasses = TestConsumerConfiguration.class)
@PropertySource("classpath:/META-INF/dubbb-consumer.properties")
@EnableTransactionManagement
public class TestConsumerConfiguration {

    /** 测试使用的远端URL。 */
    private static final String remoteURL = "dubbo://127.0.0.1:12345?version=2.5.7";

    /** 由 {@code setDemoService} 更新，{@code getDemoService} 读取。 */
    @Reference(
            id = "demoService",
            version = "2.5.7",
            url = remoteURL,
            application = "dubbo-demo-application",
            filter = "mymock")
    private DemoService demoService;

    /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
    @Autowired
    @Qualifier("demoServiceImpl")
    private DemoService autowiredDemoService;

    /** 从测试用 Spring 容器注入的 {@code DemoService}。 */
    @Autowired
    @Qualifier("demoService")
    private DemoService autowiredReferDemoService;

    /**
     * 返回字段 {@code autowiredDemoService}。
     */
    public DemoService getAutowiredDemoService() {
        return autowiredDemoService;
    }

    /**
     * 返回字段 {@code autowiredReferDemoService}。
     */
    public DemoService getAutowiredReferDemoService() {
        return autowiredReferDemoService;
    }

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
        @DubboReference(version = "2.5.7", url = remoteURL, filter = "mymock", application = "dubbo-demo-application")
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
     * 测试使用的 {@code Parent}，以 {@link org.apache.dubbo.config.spring.context.annotation.consumer.test.TestConsumerConfiguration.Ancestor} 作为协作契约。
     */
    public abstract static class Parent extends Ancestor {

        /** 由 {@link #setDemoServiceFromParent} 更新，{@link #getDemoServiceFromParent} 读取。 */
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
        @com.alibaba.dubbo.config.annotation.Reference(
                version = "2.5.7",
                url = remoteURL,
                filter = "mymock",
                application = "dubbo-demo-application")
        public void setDemoServiceFromParent(DemoService demoServiceFromParent) {
            this.demoServiceFromParent = demoServiceFromParent;
        }
    }

    /**
     * 测试使用的 {@code Child}，以 {@link org.apache.dubbo.config.spring.context.annotation.consumer.test.TestConsumerConfiguration.Parent} 作为协作契约。
     */
    public static class Child extends Parent {

        /** 由 {@code setDemoServiceFromChild} 更新，{@code getDemoServiceFromChild} 读取。 */
        @Reference(version = "2.5.7", url = remoteURL, filter = "mymock", application = "dubbo-demo-application")
        private DemoService demoServiceFromChild;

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
