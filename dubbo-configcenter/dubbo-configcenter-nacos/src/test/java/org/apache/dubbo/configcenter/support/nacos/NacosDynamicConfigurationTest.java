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
package org.apache.dubbo.configcenter.support.nacos;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.configcenter.ConfigChangedEvent;
import org.apache.dubbo.common.config.configcenter.ConfigurationListener;
import org.apache.dubbo.common.config.configcenter.DynamicConfiguration;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for nacos config center support
 */
// FIXME: waiting for embedded Nacos support, then we can open the switch.
/**
 * {@link org.apache.dubbo.configcenter.support.nacos.NacosDynamicConfiguration} 的测试。
 * 可从 {@code testGetConfig} 查看测试输入和断言。
 */
@Disabled("https://github.com/alibaba/nacos/issues/1188")
class NacosDynamicConfigurationTest {
    /** 记录 NacosDynamicConfigurationTest 的运行日志。 */
    private static final Logger logger = LoggerFactory.getLogger(NacosDynamicConfigurationTest.class);

    private static final String SESSION_TIMEOUT_KEY = "session";

    /** 测试使用的配置。 */
    private static NacosDynamicConfiguration config;

    /**
     * 测试使用的Nacos客户端。
     *
     * A test client to put data to Nacos server for testing purpose
     */
    private static ConfigService nacosClient;

    /**
     * 核对 {@code config.getConfig("dubbo.properties", "test")} 的结果，预期为 {@code "aaa=bbb"}。
     */
    @Test
    void testGetConfig() throws Exception {
        put("org.apache.dubbo.nacos.testService.configurators", "hello");
        Thread.sleep(200);
        put("dubbo.properties", "test", "aaa=bbb");
        Thread.sleep(200);
        put("org.apache.dubbo.demo.DemoService:1.0.0.test:xxxx.configurators", "helloworld");
        Thread.sleep(200);
        Assertions.assertEquals(
                "hello",
                config.getConfig(
                        "org.apache.dubbo.nacos.testService.configurators", DynamicConfiguration.DEFAULT_GROUP));
        Assertions.assertEquals("aaa=bbb", config.getConfig("dubbo.properties", "test"));
        Assertions.assertEquals(
                "helloworld",
                config.getConfig(
                        "org.apache.dubbo.demo.DemoService:1.0.0.test:xxxx.configurators",
                        DynamicConfiguration.DEFAULT_GROUP));
    }

    /**
     * 核对 {@code listener4.getValue()} 的结果，预期为 {@code "new value2"}。
     */
    @Test
    void testAddListener() throws Exception {
        CountDownLatch latch = new CountDownLatch(4);
        TestListener listener1 = new TestListener(latch);
        TestListener listener2 = new TestListener(latch);
        TestListener listener3 = new TestListener(latch);
        TestListener listener4 = new TestListener(latch);

        config.addListener("AService.configurators", listener1);
        config.addListener("AService.configurators", listener2);
        config.addListener("testapp.tag-router", listener3);
        config.addListener("testapp.tag-router", listener4);

        put("AService.configurators", "new value1");
        Thread.sleep(200);
        put("testapp.tag-router", "new value2");
        Thread.sleep(200);
        put("testapp", "new value3");
        Thread.sleep(5000);

        latch.await();

        Assertions.assertEquals(1, listener1.getCount("AService.configurators"));
        Assertions.assertEquals(1, listener2.getCount("AService.configurators"));
        Assertions.assertEquals(1, listener3.getCount("testapp.tag-router"));
        Assertions.assertEquals(1, listener4.getCount("testapp.tag-router"));

        Assertions.assertEquals("new value1", listener1.getValue());
        Assertions.assertEquals("new value1", listener2.getValue());
        Assertions.assertEquals("new value2", listener3.getValue());
        Assertions.assertEquals("new value2", listener4.getValue());
    }
    //
    //    @Test
    //    public void testGetConfigKeys() {
    //
    //        put("key1", "a");
    //        put("key2", "b");
    //
    //        SortedSet<String> keys = config.getConfigKeys(DynamicConfiguration.DEFAULT_GROUP);
    //
    //        Assertions.assertFalse(keys.isEmpty());
    //
    //    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code put(key, DynamicConfiguration.DEFAULT_GROUP, value)}。
     *
     * @param key 键
     * @param value 值
     */
    private void put(String key, String value) {
        put(key, DynamicConfiguration.DEFAULT_GROUP, value);
    }

    /**
     * 相关处理委托给 {@code nacosClient.publishConfig}。
     *
     * @param key 键
     * @param group 分组
     * @param value 值
     */
    private void put(String key, String group, String value) {
        try {
            nacosClient.publishConfig(key, group, value);
        } catch (Exception e) {
            logger.error("Error put value to nacos.");
        }
    }

    /**
     * 执行用例前调用 {@code URL.valueOf}，准备测试环境。
     */
    @BeforeAll
    public static void setUp() {
        String urlForDubbo = "nacos://" + "127.0.0.1:8848" + "/org.apache.dubbo.nacos.testService";
        // timeout in 15 seconds.
        URL url = URL.valueOf(urlForDubbo).addParameter(SESSION_TIMEOUT_KEY, 15000);
        config = new NacosDynamicConfiguration(url, ApplicationModel.defaultModel());

        try {
            nacosClient = NacosFactory.createConfigService("127.0.0.1:8848");
        } catch (NacosException e) {
            e.printStackTrace();
        }
    }

    /**
     * 核对 {@code config.getProperties(key, group)} 的结果，预期为 {@code "test"}。
     */
    @Test
    void testPublishConfig() {
        String key = "user-service";
        String group = "org.apache.dubbo.service.UserService";
        String content = "test";

        assertTrue(config.publishConfig(key, group, content));
        assertEquals("test", config.getProperties(key, group));
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @AfterAll
    public static void tearDown() {}

    /**
     * 测试使用的 {@code TestListener}，以 {@link org.apache.dubbo.common.config.configcenter.ConfigurationListener} 作为协作契约。
     */
    private class TestListener implements ConfigurationListener {
        private CountDownLatch latch;

        /** 由 {@link #process} 更新，{@link #getValue} 读取。 */
        private String value;

        /** 测试使用的数量映射表。 */
        private Map<String, Integer> countMap = new HashMap<>();

        /**
         * 构造时保存{@code latch}。
         */
        public TestListener(CountDownLatch latch) {
            this.latch = latch;
        }

        /**
         * 通过 {@code countMap} 记录键值映射。
         *
         * @param event 事件
         */
        @Override
        public void process(ConfigChangedEvent event) {
            logger.info("{}: {}", this, event);
            Integer count = countMap.computeIfAbsent(event.getKey(), k -> 0);
            countMap.put(event.getKey(), ++count);
            value = event.getContent();
            latch.countDown();
        }

        /**
         * 读取数量。结果取自 {@code countMap.get(key)}。
         *
         * @param key 键
         * @return 数量
         */
        public int getCount(String key) {
            return countMap.get(key);
        }

        /**
         * 读取值。
         *
         * @return 值
         */
        public String getValue() {
            return value;
        }
    }
}
