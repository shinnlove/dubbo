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
package org.apache.dubbo.configcenter.support.apollo;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangeType;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import com.google.common.util.concurrent.SettableFuture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@link org.apache.dubbo.configcenter.support.apollo.ApolloDynamicConfiguration} 的测试。
 * 可从 {@code testGetRule} 查看测试输入和断言。
 *
 * Apollo dynamic configuration mock test.
 * Notice: EmbeddedApollo(apollo mock server) only support < junit5, please not upgrade the junit version in this UT,
 * the junit version in this UT is junit4, and the dependency comes from apollo-mockserver.
 */
class ApolloDynamicConfigurationTest {
    private static final String SESSION_TIMEOUT_KEY = "session";
    private static final String DEFAULT_NAMESPACE = "dubbo";

    /** 由 {@link #testGetRule} 更新的状态。 */
    private static ApolloDynamicConfiguration apolloDynamicConfiguration;

    /** 由 {@link #setUp} 更新的状态。 */
    private static URL url;

    /** 由 {@link #setUp} 更新的状态。 */
    private static ApplicationModel applicationModel;

    /**
     * 测试中创建并持有的 {@code EmbeddedApolloJunit5} 实例。
     *
     * The constant embeddedApollo.
     */
    @RegisterExtension
    public static EmbeddedApolloJunit5 embeddedApollo = new EmbeddedApolloJunit5();

    /**
     * 执行用例前调用 {@code FrameworkModel.destroyAll}，准备测试环境。
     *
     * Sets up.
     */
    @BeforeEach
    public void setUp() {
        FrameworkModel.destroyAll();
        String apolloUrl = System.getProperty("apollo.configService");
        String urlForDubbo = "apollo://" + apolloUrl.substring(apolloUrl.lastIndexOf("/") + 1)
                + "/org.apache.dubbo.apollo.testService?namespace=dubbo&check=true";
        url = URL.valueOf(urlForDubbo).addParameter(SESSION_TIMEOUT_KEY, 15000);
        applicationModel = ApplicationModel.defaultModel();
    }

    //    /**
    //     * Embedded Apollo does not work as expected.
    //     */
    //    @Test
    //    public void testProperties() {
    //        URL url = this.url.addParameter(GROUP_KEY, "dubbo")
    //                .addParameter("namespace", "governance");
    //
    //        apolloDynamicConfiguration = new ApolloDynamicConfiguration(url);
    //        putData("dubbo", "dubbo.registry.address", "zookeeper://127.0.0.1:2181");
    //        assertEquals("zookeeper://127.0.0.1:2181", apolloDynamicConfiguration.getProperties(null, "dubbo"));
    //
    //        putData("governance", "router.tag", "router tag rule");
    //        assertEquals("router tag rule", apolloDynamicConfiguration.getConfig("router.tag", "governance"));
    //
    //    }

    /**
     * 验证 {@code apolloDynamicConfiguration.getConfig(mockKey, DEFAULT_NAMESPACE, 3000L)} 为空。
     *
     * Test get rule.
     */
    @Test
    void testGetRule() {
        String mockKey = "mockKey1";
        String mockValue = String.valueOf(new Random().nextInt());
        putMockRuleData(mockKey, mockValue, DEFAULT_NAMESPACE);
        apolloDynamicConfiguration = new ApolloDynamicConfiguration(url, applicationModel);
        assertEquals(mockValue, apolloDynamicConfiguration.getConfig(mockKey, DEFAULT_NAMESPACE, 3000L));

        mockKey = "notExistKey";
        assertNull(apolloDynamicConfiguration.getConfig(mockKey, DEFAULT_NAMESPACE, 3000L));
    }

    /**
     * 验证 {@code apolloDynamicConfiguration.getInternalProperty(mockKey)} 为空。
     *
     * Test get internal property.
     *
     * @throws InterruptedException the interrupted exception
     */
    @Test
    void testGetInternalProperty() throws InterruptedException {
        String mockKey = "mockKey2";
        String mockValue = String.valueOf(new Random().nextInt());
        putMockRuleData(mockKey, mockValue, DEFAULT_NAMESPACE);
        TimeUnit.MILLISECONDS.sleep(1000);
        apolloDynamicConfiguration = new ApolloDynamicConfiguration(url, applicationModel);
        assertEquals(mockValue, apolloDynamicConfiguration.getInternalProperty(mockKey));

        mockValue = "mockValue2";
        System.setProperty(mockKey, mockValue);
        assertEquals(mockValue, apolloDynamicConfiguration.getInternalProperty(mockKey));

        mockKey = "notExistKey";
        assertNull(apolloDynamicConfiguration.getInternalProperty(mockKey));
    }

    /**
     * 核对 {@code result.getChangeType()} 的结果，预期为 {@code ConfigChangeType.MODIFIED}。
     *
     * Test add listener.
     *
     * @throws Exception the exception
     */
    @Test
    void testAddListener() throws Exception {
        String mockKey = "mockKey3";
        String mockValue = String.valueOf(new Random().nextInt());

        final SettableFuture<org.apache.dubbo.common.config.configcenter.ConfigChangedEvent> future =
                SettableFuture.create();

        apolloDynamicConfiguration = new ApolloDynamicConfiguration(url, applicationModel);

        apolloDynamicConfiguration.addListener(mockKey, DEFAULT_NAMESPACE, new ConfigurationListener() {
            @Override
            public void process(org.apache.dubbo.common.config.configcenter.ConfigChangedEvent event) {
                future.set(event);
            }
        });

        putData(mockKey, mockValue);
        org.apache.dubbo.common.config.configcenter.ConfigChangedEvent result = future.get(3000, TimeUnit.MILLISECONDS);
        assertEquals(mockValue, result.getContent());
        assertEquals(mockKey, result.getKey());
        assertEquals(ConfigChangeType.MODIFIED, result.getChangeType());
    }

    /**
     * 写入数据。
     * 具体调用 {@code embeddedApollo.addOrModifyProperty(namespace, key, value)}。
     *
     * @param namespace 命名空间
     * @param key 键
     * @param value 值
     */
    private static void putData(String namespace, String key, String value) {
        embeddedApollo.addOrModifyProperty(namespace, key, value);
    }

    /**
     * 写入数据。
     * 具体调用 {@code embeddedApollo.addOrModifyProperty(DEFAULT_NAMESPACE, key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    private static void putData(String key, String value) {
        embeddedApollo.addOrModifyProperty(DEFAULT_NAMESPACE, key, value);
    }

    /**
     * 写入降级模拟规则数据。其中写入降级模拟数据的步骤交给 {@link #putMockData}。
     *
     * @param key 键
     * @param value 值
     * @param group 分组
     */
    private static void putMockRuleData(String key, String value, String group) {
        String fileName =
                ApolloDynamicConfigurationTest.class.getResource("/").getPath() + "mockdata-" + group + ".properties";
        putMockData(key, value, fileName);
    }

    /**
     * 写入降级模拟数据。相关处理委托给 {@code pro.setProperty}。
     *
     * @param key 键
     * @param value 值
     * @param fileName 文件名称
     */
    private static void putMockData(String key, String value, String fileName) {
        Properties pro = new Properties();
        FileOutputStream oFile = null;
        try {
            oFile = new FileOutputStream(fileName);
            pro.setProperty(key, value);
            pro.store(oFile, "put mock data");
        } catch (IOException exx) {
            fail(exx.getMessage());

        } finally {
            if (null != oFile) {
                try {
                    oFile.close();
                } catch (IOException e) {
                    fail(e.getMessage());
                }
            }
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * Tear down.
     */
    @AfterEach
    public void tearDown() {}
}
