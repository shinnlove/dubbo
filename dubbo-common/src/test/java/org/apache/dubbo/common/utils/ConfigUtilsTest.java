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
package org.apache.dubbo.common.utils;

import org.apache.dubbo.common.config.CompositeConfiguration;
import org.apache.dubbo.common.config.InmemoryConfiguration;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.threadpool.ThreadPool;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link org.apache.dubbo.common.utils.ConfigUtils} 的测试。
 * 可从 {@code testIsNotEmpty} 查看测试输入和断言。
 */
class ConfigUtilsTest {
    /** 由 {@link #setUp} 更新的状态。 */
    private Properties properties;

    /**
     * 执行用例前调用 {@code ConfigUtils.getProperties}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        properties = ConfigUtils.getProperties(Collections.emptySet());
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     */
    @AfterEach
    public void tearDown() throws Exception {}

    /**
     * 本用例执行 {@code ConfigUtils.isNotEmpty}。
     */
    @Test
    void testIsNotEmpty() throws Exception {
        assertThat(ConfigUtils.isNotEmpty("abc"), is(true));
    }

    /**
     * 本用例执行 {@code ConfigUtils.isEmpty}。
     */
    @Test
    void testIsEmpty() throws Exception {
        assertThat(ConfigUtils.isEmpty(null), is(true));
        assertThat(ConfigUtils.isEmpty(""), is(true));
        assertThat(ConfigUtils.isEmpty("false"), is(true));
        assertThat(ConfigUtils.isEmpty("FALSE"), is(true));
        assertThat(ConfigUtils.isEmpty("0"), is(true));
        assertThat(ConfigUtils.isEmpty("null"), is(true));
        assertThat(ConfigUtils.isEmpty("NULL"), is(true));
        assertThat(ConfigUtils.isEmpty("n/a"), is(true));
        assertThat(ConfigUtils.isEmpty("N/A"), is(true));
    }

    /**
     * 本用例执行 {@code ConfigUtils.isDefault}。
     */
    @Test
    void testIsDefault() throws Exception {
        assertThat(ConfigUtils.isDefault("true"), is(true));
        assertThat(ConfigUtils.isDefault("TRUE"), is(true));
        assertThat(ConfigUtils.isDefault("default"), is(true));
        assertThat(ConfigUtils.isDefault("DEFAULT"), is(true));
    }

    /**
     * 核对 {@code merged} 的结果，预期为 {@code asList("fixed", "cached", "aaa", "bbb", "default.custom")}。
     */
    @Test
    void testMergeValues() {
        List<String> merged = ConfigUtils.mergeValues(
                ApplicationModel.defaultModel().getExtensionDirector(),
                ThreadPool.class,
                "aaa,bbb,default.custom",
                asList("fixed", "default.limited", "cached"));
        assertEquals(asList("fixed", "cached", "aaa", "bbb", "default.custom"), merged);
    }

    /**
     * 核对 {@code merged} 的结果，预期为 {@code asList("aaa", "bbb", "fixed", "cached", "zzz")}。
     */
    @Test
    void testMergeValuesAddDefault() {
        List<String> merged = ConfigUtils.mergeValues(
                ApplicationModel.defaultModel().getExtensionDirector(),
                ThreadPool.class,
                "aaa,bbb,default,zzz",
                asList("fixed", "default.limited", "cached"));
        assertEquals(asList("aaa", "bbb", "fixed", "cached", "zzz"), merged);
    }

    /**
     * 核对 {@code merged} 的结果，预期为 {@code Collections.emptyList()}。
     */
    @Test
    void testMergeValuesDeleteDefault() {
        List<String> merged = ConfigUtils.mergeValues(
                ApplicationModel.defaultModel().getExtensionDirector(),
                ThreadPool.class,
                "-default",
                asList("fixed", "default.limited", "cached"));
        assertEquals(Collections.emptyList(), merged);
    }

    /**
     * 核对 {@code merged} 的结果，预期为 {@code asList("aaa")}。
     */
    @Test
    void testMergeValuesDeleteDefault_2() {
        List<String> merged = ConfigUtils.mergeValues(
                ApplicationModel.defaultModel().getExtensionDirector(),
                ThreadPool.class,
                "-default,aaa",
                asList("fixed", "default.limited", "cached"));
        assertEquals(asList("aaa"), merged);
    }

    /**
     * 核对 {@code merged} 的结果，预期为 {@code asList("cached", "aaa")}。
     *
     * The user configures -default, which will delete all the default parameters
     */
    @Test
    void testMergeValuesDelete() {
        List<String> merged = ConfigUtils.mergeValues(
                ApplicationModel.defaultModel().getExtensionDirector(),
                ThreadPool.class,
                "-fixed,aaa",
                asList("fixed", "default.limited", "cached"));
        assertEquals(asList("cached", "aaa"), merged);
    }

    /**
     * 核对 {@code s} 的结果，预期为 {@code "1ABC2ABC3"}。
     */
    @Test
    void testReplaceProperty() throws Exception {
        String s = ConfigUtils.replaceProperty("1${a.b.c}2${a.b.c}3", Collections.singletonMap("a.b.c", "ABC"));
        assertEquals("1ABC2ABC3", s);
        s = ConfigUtils.replaceProperty("1${a.b.c}2${a.b.c}3", Collections.<String, String>emptyMap());
        assertEquals("1${a.b.c}2${a.b.c}3", s);
    }

    /**
     * 核对 {@code s} 的结果，预期为 {@code interfaceName}。
     */
    @Test
    void testReplaceProperty2() {

        InmemoryConfiguration configuration1 = new InmemoryConfiguration();
        configuration1.getProperties().put("zookeeper.address", "127.0.0.1");

        InmemoryConfiguration configuration2 = new InmemoryConfiguration();
        configuration2.getProperties().put("zookeeper.port", "2181");

        CompositeConfiguration compositeConfiguration = new CompositeConfiguration();
        compositeConfiguration.addConfiguration(configuration1);
        compositeConfiguration.addConfiguration(configuration2);

        String s = ConfigUtils.replaceProperty(
                "zookeeper://${zookeeper.address}:${zookeeper.port}", compositeConfiguration);
        assertEquals("zookeeper://127.0.0.1:2181", s);

        // should not replace inner class name
        String interfaceName = "dubbo.service.io.grpc.examples.helloworld.DubboGreeterGrpc$IGreeter";
        s = ConfigUtils.replaceProperty(interfaceName, compositeConfiguration);
        Assertions.assertEquals(interfaceName, s);
    }

    /**
     * 本用例执行 {@code SystemPropertyConfigUtils.clearSystemProperty}。
     * 同时涉及 {@code SystemPropertyConfigUtils.getSystemProperty}。
     */
    @Test
    void testGetProperties1() throws Exception {
        try {
            SystemPropertyConfigUtils.getSystemProperty(CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY);
            SystemPropertyConfigUtils.setSystemProperty(
                    CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY, "properties.load");
            Properties p = ConfigUtils.getProperties(Collections.emptySet());
            assertThat((String) p.get("a"), equalTo("12"));
            assertThat((String) p.get("b"), equalTo("34"));
            assertThat((String) p.get("c"), equalTo("56"));
        } finally {
            SystemPropertyConfigUtils.clearSystemProperty(CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY);
        }
    }

    /**
     * 本用例执行 {@code p.get}。
     * 同时涉及 {@code SystemPropertyConfigUtils.clearSystemProperty}。
     */
    @Test
    void testGetProperties2() throws Exception {
        SystemPropertyConfigUtils.clearSystemProperty(CommonConstants.DubboProperty.DUBBO_PROPERTIES_KEY);
        Properties p = ConfigUtils.getProperties(Collections.emptySet());
        assertThat((String) p.get("dubbo"), equalTo("properties"));
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testLoadPropertiesNoFile() throws Exception {
        Properties p = ConfigUtils.loadProperties(Collections.emptySet(), "notExisted", true);
        Properties expected = new Properties();
        assertEquals(expected, p);

        p = ConfigUtils.loadProperties(Collections.emptySet(), "notExisted", false);
        assertEquals(expected, p);
    }

    /**
     * 本用例执行 {@code properties.getProperty}。
     */
    @Test
    void testGetProperty() throws Exception {
        assertThat(properties.getProperty("dubbo"), equalTo("properties"));
    }

    /**
     * 本用例执行 {@code properties.getProperty}。
     */
    @Test
    void testGetPropertyDefaultValue() throws Exception {
        assertThat(properties.getProperty("not-exist", "default"), equalTo("default"));
    }

    /**
     * 本用例执行 {@code ConfigUtils.getSystemProperty}。
     */
    @Test
    void testGetSystemProperty() throws Exception {
        try {
            System.setProperty("dubbo", "system-only");
            assertThat(ConfigUtils.getSystemProperty("dubbo"), equalTo("system-only"));
        } finally {
            System.clearProperty("dubbo");
        }
    }

    /**
     * 本用例执行 {@code p.get}。同时涉及 {@code ConfigUtils.loadProperties}。
     */
    @Test
    void testLoadProperties() throws Exception {
        Properties p = ConfigUtils.loadProperties(Collections.emptySet(), "dubbo.properties");
        assertThat((String) p.get("dubbo"), equalTo("properties"));
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testLoadPropertiesOneFile() throws Exception {
        Properties p = ConfigUtils.loadProperties(Collections.emptySet(), "properties.load", false);

        Properties expected = new Properties();
        expected.put("a", "12");
        expected.put("b", "34");
        expected.put("c", "56");

        assertEquals(expected, p);
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testLoadPropertiesOneFileAllowMulti() throws Exception {
        Properties p = ConfigUtils.loadProperties(Collections.emptySet(), "properties.load", true);

        Properties expected = new Properties();
        expected.put("a", "12");
        expected.put("b", "34");
        expected.put("c", "56");

        assertEquals(expected, p);
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testLoadPropertiesOneFileNotRootPath() throws Exception {
        Properties p = ConfigUtils.loadProperties(
                Collections.emptySet(), "META-INF/dubbo/internal/org.apache.dubbo.common.threadpool.ThreadPool", false);

        Properties expected = new Properties();
        expected.put("fixed", "org.apache.dubbo.common.threadpool.support.fixed.FixedThreadPool");
        expected.put("cached", "org.apache.dubbo.common.threadpool.support.cached.CachedThreadPool");
        expected.put("limited", "org.apache.dubbo.common.threadpool.support.limited.LimitedThreadPool");
        expected.put("eager", "org.apache.dubbo.common.threadpool.support.eager.EagerThreadPool");

        assertEquals(expected, p);
    }

    /**
     * 本用例执行 {@code expected.getMessage}。同时涉及 {@code ConfigUtils.loadProperties}。
     */
    @Disabled("Not know why disabled, the original link explaining this was reachable.")
    @Test
    void testLoadPropertiesMultiFileNotRootPathException() throws Exception {
        try {
            ConfigUtils.loadProperties(
                    Collections.emptySet(), "META-INF/services/org.apache.dubbo.common.status.StatusChecker", false);
            Assertions.fail();
        } catch (IllegalStateException expected) {
            assertThat(
                    expected.getMessage(),
                    containsString(
                            "only 1 META-INF/services/org.apache.dubbo.common.status.StatusChecker file is expected, but 2 dubbo.properties files found on class path:"));
        }
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testLoadPropertiesMultiFileNotRootPath() throws Exception {

        Properties p = ConfigUtils.loadProperties(
                Collections.emptySet(), "META-INF/dubbo/internal/org.apache.dubbo.common.status.StatusChecker", true);

        Properties expected = new Properties();
        expected.put("memory", "org.apache.dubbo.common.status.support.MemoryStatusChecker");
        expected.put("load", "org.apache.dubbo.common.status.support.LoadStatusChecker");
        expected.put("aa", "12");

        assertEquals(expected, p);
    }

    /**
     * 本用例执行 {@code ConfigUtils.getPid}。
     */
    @Test
    void testGetPid() throws Exception {
        assertThat(ConfigUtils.getPid(), greaterThan(0));
    }

    /**
     * 核对 {@code p} 的结果，预期为 {@code expected}。
     */
    @Test
    void testPropertiesWithStructedValue() throws Exception {
        Properties p = ConfigUtils.loadProperties(Collections.emptySet(), "parameters.properties", false);

        Properties expected = new Properties();
        expected.put("dubbo.parameters", "[{a:b},{c_.d: r*}]");

        assertEquals(expected, p);
    }

    /**
     * 验证 {@code rule} 有值。
     */
    @Test
    void testLoadMigrationRule() {
        Set<ClassLoader> classLoaderSet = new HashSet<>();
        classLoaderSet.add(ClassUtils.getClassLoader());
        String rule = ConfigUtils.loadMigrationRule(classLoaderSet, "dubbo-migration.yaml");
        Assertions.assertNotNull(rule);
    }
}
