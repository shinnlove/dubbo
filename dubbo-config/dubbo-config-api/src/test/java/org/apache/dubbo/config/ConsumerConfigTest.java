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
package org.apache.dubbo.config;

import org.apache.dubbo.common.utils.JsonUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.config.api.DemoService;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.SystemProperty.SYSTEM_TCP_RESPONSE_TIMEOUT;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

/**
 * {@code ConsumerConfig} 的测试。可从 {@code testTimeout} 查看测试输入和断言。
 */
class ConsumerConfigTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void setUp() {
        DubboBootstrap.reset();
        SysProps.clear();
        SysProps.setProperty("dubbo.metrics.enabled", "false");
        SysProps.setProperty("dubbo.metrics.protocol", "disabled");
    }

    /**
     * 用例结束后调用 {@code SysProps.clear}，完成测试清理。
     */
    @AfterEach
    public void afterEach() {
        SysProps.clear();
        DubboBootstrap.reset();
    }

    /**
     * 本用例执行 {@code SystemPropertyConfigUtils.getSystemProperty}。
     * 同时涉及 {@code SystemPropertyConfigUtils.clearSystemProperty}。
     */
    @Test
    void testTimeout() {
        SystemPropertyConfigUtils.clearSystemProperty(SYSTEM_TCP_RESPONSE_TIMEOUT);
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setTimeout(10);
        assertThat(consumer.getTimeout(), is(10));
        assertThat(SystemPropertyConfigUtils.getSystemProperty(SYSTEM_TCP_RESPONSE_TIMEOUT), equalTo("10"));
    }

    /**
     * 本用例执行 {@code consumer.isDefault}。同时涉及 {@code consumer.setDefault}。
     */
    @Test
    void testDefault() throws Exception {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setDefault(true);
        assertThat(consumer.isDefault(), is(true));
    }

    /**
     * 本用例执行 {@code consumer.getClient}。同时涉及 {@code consumer.setClient}。
     */
    @Test
    void testClient() {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setClient("client");
        assertThat(consumer.getClient(), equalTo("client"));
    }

    /**
     * 本用例执行 {@code consumer.getThreadpool}。同时涉及 {@code consumer.setThreadpool}。
     */
    @Test
    void testThreadpool() {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setThreadpool("fixed");
        assertThat(consumer.getThreadpool(), equalTo("fixed"));
    }

    /**
     * 本用例执行 {@code consumer.getCorethreads}。
     * 同时涉及 {@code consumer.setCorethreads}。
     */
    @Test
    void testCorethreads() {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setCorethreads(10);
        assertThat(consumer.getCorethreads(), equalTo(10));
    }

    /**
     * 本用例执行 {@code consumer.getThreads}。同时涉及 {@code consumer.setThreads}。
     */
    @Test
    void testThreads() {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setThreads(20);
        assertThat(consumer.getThreads(), equalTo(20));
    }

    /**
     * 本用例执行 {@code consumer.getQueues}。同时涉及 {@code consumer.setQueues}。
     */
    @Test
    void testQueues() {
        ConsumerConfig consumer = new ConsumerConfig();
        consumer.setQueues(5);
        assertThat(consumer.getQueues(), equalTo(5));
    }

    /**
     * 核对 {@code consumerConfig.getThreads()} 的结果，预期为 {@code 10}。
     */
    @Test
    void testOverrideConfigSingle() {
        SysProps.setProperty("dubbo.consumer.check", "false");
        SysProps.setProperty("dubbo.consumer.group", "demo");
        SysProps.setProperty("dubbo.consumer.threads", "10");

        ConsumerConfig consumerConfig = new ConsumerConfig();
        consumerConfig.setGroup("groupA");
        consumerConfig.setThreads(20);
        consumerConfig.setCheck(true);

        DubboBootstrap.getInstance()
                .application("demo-app")
                .consumer(consumerConfig)
                .initialize();

        Collection<ConsumerConfig> consumers = ApplicationModel.defaultModel()
                .getDefaultModule()
                .getConfigManager()
                .getConsumers();
        Assertions.assertEquals(1, consumers.size());
        Assertions.assertEquals(consumerConfig, consumers.iterator().next());
        Assertions.assertEquals(false, consumerConfig.isCheck());
        Assertions.assertEquals("demo", consumerConfig.getGroup());
        Assertions.assertEquals(10, consumerConfig.getThreads());

        DubboBootstrap.getInstance().destroy();
    }

    /**
     * 核对 {@code consumerConfig.getThreads()} 的结果，预期为 {@code 10}。
     */
    @Test
    void testOverrideConfigByPluralityId() {
        SysProps.setProperty("dubbo.consumer.group", "demoA"); // ignore
        SysProps.setProperty("dubbo.consumers.consumerA.check", "false");
        SysProps.setProperty("dubbo.consumers.consumerA.group", "demoB");
        SysProps.setProperty("dubbo.consumers.consumerA.threads", "10");

        ConsumerConfig consumerConfig = new ConsumerConfig();
        consumerConfig.setId("consumerA");
        consumerConfig.setGroup("groupA");
        consumerConfig.setThreads(20);
        consumerConfig.setCheck(true);

        DubboBootstrap.getInstance()
                .application("demo-app")
                .consumer(consumerConfig)
                .initialize();

        Collection<ConsumerConfig> consumers = ApplicationModel.defaultModel()
                .getDefaultModule()
                .getConfigManager()
                .getConsumers();
        Assertions.assertEquals(1, consumers.size());
        Assertions.assertEquals(consumerConfig, consumers.iterator().next());
        Assertions.assertEquals(false, consumerConfig.isCheck());
        Assertions.assertEquals("demoB", consumerConfig.getGroup());
        Assertions.assertEquals(10, consumerConfig.getThreads());

        DubboBootstrap.getInstance().destroy();
    }

    /**
     * 核对 {@code consumerConfig.getThreads()} 的结果，预期为 {@code 15}。
     */
    @Test
    void testOverrideConfigBySingularId() {
        // override success
        SysProps.setProperty("dubbo.consumer.group", "demoA");
        SysProps.setProperty("dubbo.consumer.threads", "15");
        // ignore singular format: dubbo.{tag-name}.{config-id}.{config-item}={config-value}
        SysProps.setProperty("dubbo.consumer.consumerA.check", "false");
        SysProps.setProperty("dubbo.consumer.consumerA.group", "demoB");
        SysProps.setProperty("dubbo.consumer.consumerA.threads", "10");

        ConsumerConfig consumerConfig = new ConsumerConfig();
        consumerConfig.setId("consumerA");
        consumerConfig.setGroup("groupA");
        consumerConfig.setThreads(20);
        consumerConfig.setCheck(true);

        DubboBootstrap.getInstance()
                .application("demo-app")
                .consumer(consumerConfig)
                .initialize();

        Collection<ConsumerConfig> consumers = ApplicationModel.defaultModel()
                .getDefaultModule()
                .getConfigManager()
                .getConsumers();
        Assertions.assertEquals(1, consumers.size());
        Assertions.assertEquals(consumerConfig, consumers.iterator().next());
        Assertions.assertEquals(true, consumerConfig.isCheck());
        Assertions.assertEquals("demoA", consumerConfig.getGroup());
        Assertions.assertEquals(15, consumerConfig.getThreads());

        DubboBootstrap.getInstance().destroy();
    }

    /**
     * 本用例执行 {@code consumerConfig.getThreads}。
     * 同时涉及 {@code ApplicationModel.defaultModel}。
     */
    @Test
    void testOverrideConfigByDubboProps() {
        ApplicationModel.defaultModel().getDefaultModule();
        ApplicationModel.defaultModel()
                .modelEnvironment()
                .getPropertiesConfiguration()
                .setProperty("dubbo.consumers.consumerA.check", "false");
        ApplicationModel.defaultModel()
                .modelEnvironment()
                .getPropertiesConfiguration()
                .setProperty("dubbo.consumers.consumerA.group", "demo");
        ApplicationModel.defaultModel()
                .modelEnvironment()
                .getPropertiesConfiguration()
                .setProperty("dubbo.consumers.consumerA.threads", "10");

        try {
            ConsumerConfig consumerConfig = new ConsumerConfig();
            consumerConfig.setId("consumerA");
            consumerConfig.setGroup("groupA");

            DubboBootstrap.getInstance()
                    .application("demo-app")
                    .consumer(consumerConfig)
                    .initialize();

            Collection<ConsumerConfig> consumers = ApplicationModel.defaultModel()
                    .getDefaultModule()
                    .getConfigManager()
                    .getConsumers();
            Assertions.assertEquals(1, consumers.size());
            Assertions.assertEquals(consumerConfig, consumers.iterator().next());
            Assertions.assertEquals(false, consumerConfig.isCheck());
            Assertions.assertEquals("groupA", consumerConfig.getGroup());
            Assertions.assertEquals(10, consumerConfig.getThreads());
        } finally {
            ApplicationModel.defaultModel()
                    .modelEnvironment()
                    .getPropertiesConfiguration()
                    .refresh();
            DubboBootstrap.getInstance().destroy();
        }
    }

    /**
     * 核对 {@code referenceConfig.isCheck()} 的结果，预期为 {@code false}。
     */
    @Test
    void testReferenceAndConsumerConfigOverlay() {
        SysProps.setProperty("dubbo.consumer.group", "demo");
        SysProps.setProperty("dubbo.consumer.threads", "12");
        SysProps.setProperty("dubbo.consumer.timeout", "1234");
        SysProps.setProperty("dubbo.consumer.init", "false");
        SysProps.setProperty("dubbo.consumer.check", "false");
        SysProps.setProperty("dubbo.registry.address", "N/A");

        ReferenceConfig referenceConfig = new ReferenceConfig();
        referenceConfig.setInterface(DemoService.class);

        DubboBootstrap.getInstance()
                .application("demo-app")
                .reference(referenceConfig)
                .initialize();

        Assertions.assertEquals("demo", referenceConfig.getGroup());
        Assertions.assertEquals(1234, referenceConfig.getTimeout());
        Assertions.assertEquals(false, referenceConfig.isInit());
        Assertions.assertEquals(false, referenceConfig.isCheck());

        DubboBootstrap.getInstance().destroy();
    }

    /**
     * 本用例执行 {@code metaData.size}。同时涉及 {@code consumerConfig.getMetaData}。
     */
    @Test
    void testMetaData() {
        ConsumerConfig consumerConfig = new ConsumerConfig();
        Map<String, String> metaData = consumerConfig.getMetaData();
        Assertions.assertEquals(0, metaData.size(), "Expect empty metadata but found: " + metaData);
    }

    /**
     * 本用例执行 {@code JsonUtils.toJson}。同时涉及 {@code consumerConfig.setCorethreads}。
     */
    @Test
    void testSerialize() {
        ConsumerConfig consumerConfig = new ConsumerConfig();
        consumerConfig.setCorethreads(1);
        consumerConfig.setQueues(1);
        consumerConfig.setThreads(1);
        consumerConfig.setThreadpool("Mock");
        consumerConfig.setGroup("Test");
        consumerConfig.setMeshEnable(false);
        consumerConfig.setReferThreadNum(2);
        consumerConfig.setShareconnections(2);
        consumerConfig.setTimeout(2);
        consumerConfig.setUrlMergeProcessor("test");
        consumerConfig.setReferBackground(false);
        consumerConfig.setActives(1);
        consumerConfig.setAsync(false);
        consumerConfig.setCache("false");
        consumerConfig.setCallbacks(1);
        consumerConfig.setConnections(1);
        consumerConfig.setInterfaceClassLoader(Thread.currentThread().getContextClassLoader());
        consumerConfig.setApplication(new ApplicationConfig());
        consumerConfig.setRegistries(Collections.singletonList(new RegistryConfig()));
        consumerConfig.setModule(new ModuleConfig());
        consumerConfig.setMetadataReportConfig(new MetadataReportConfig());
        consumerConfig.setMonitor(new MonitorConfig());
        consumerConfig.setConfigCenter(new ConfigCenterConfig());

        try {
            JsonUtils.toJson(consumerConfig);
        } catch (Throwable t) {
            Assertions.fail(t);
        }
    }
}
