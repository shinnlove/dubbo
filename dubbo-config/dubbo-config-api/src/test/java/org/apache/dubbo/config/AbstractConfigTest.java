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

import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.api.Greeting;
import org.apache.dubbo.config.bootstrap.DubboBootstrap;
import org.apache.dubbo.config.context.ConfigMode;
import org.apache.dubbo.config.support.Nested;
import org.apache.dubbo.config.support.Parameter;
import org.apache.dubbo.config.utils.ConfigValidationUtils;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ScopeModel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * {@link org.apache.dubbo.config.AbstractConfig} 的测试。
 * 可从 {@code testValidateProtocolConfig} 查看测试输入和断言。
 */
class AbstractConfigTest {

    /**
     * 执行用例前调用 {@code DubboBootstrap.reset}，准备测试环境。
     */
    @BeforeEach
    public void beforeEach() {
        DubboBootstrap.reset();
    }

    /**
     * 用例结束后调用 {@code SysProps.clear}，完成测试清理。
     */
    @AfterEach
    public void afterEach() {
        SysProps.clear();
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.validateProtocolConfig}。
     * 同时涉及 {@code protocolConfig.setCodec}。
     */
    @Test
    void testValidateProtocolConfig() {
        ProtocolConfig protocolConfig = new ProtocolConfig();
        protocolConfig.setCodec("exchange");
        protocolConfig.setName("test");
        protocolConfig.setHost("host");
        ConfigValidationUtils.validateProtocolConfig(protocolConfig);
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.validateProtocolConfig}。
     * 同时涉及 {@code protocolConfig.setCodec}。
     */
    @Test
    void testValidateProtocolConfigSerialization() {
        ProtocolConfig protocolConfig = new ProtocolConfig();
        protocolConfig.setCodec("exchange");
        protocolConfig.setName("dubbo");
        protocolConfig.setHost("host");
        protocolConfig.setSerialization("fastjson2");
        protocolConfig.setPreferSerialization("hessian2");
        ConfigValidationUtils.validateProtocolConfig(protocolConfig);
    }

    @Test
    void testValidateProtocolConfigViolateSerialization() {

        Assertions.assertThrowsExactly(IllegalStateException.class, () -> {
            ProtocolConfig protocolConfig = new ProtocolConfig();
            protocolConfig.setCodec("exchange");
            protocolConfig.setName("dubbo");
            protocolConfig.setHost("host");
            protocolConfig.setSerialization("violate");
            protocolConfig.setPreferSerialization("violate");
            ConfigValidationUtils.validateProtocolConfig(protocolConfig);
        });
    }

    /**
     * 验证 {@code parameters.containsKey("prefix.secret")} 为假。
     */
    @Test
    void testAppendParameters1() {
        Map<String, String> parameters = new HashMap<String, String>();
        parameters.put("num", "ONE");
        AbstractConfig.appendParameters(parameters, new ParameterConfig(1, "hello/world", 30, "password"), "prefix");
        Assertions.assertEquals("one", parameters.get("prefix.key.1"));
        Assertions.assertEquals("two", parameters.get("prefix.key.2"));
        Assertions.assertEquals("ONE,1", parameters.get("prefix.num"));
        Assertions.assertEquals("hello%2Fworld", parameters.get("prefix.naming"));
        Assertions.assertEquals("30", parameters.get("prefix.age"));
        Assertions.assertFalse(parameters.containsKey("prefix.secret"));
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void testAppendParameters2() {
        Assertions.assertThrows(IllegalStateException.class, () -> {
            Map<String, String> parameters = new HashMap<String, String>();
            AbstractConfig.appendParameters(parameters, new ParameterConfig());
        });
    }

    /**
     * 验证 {@code parameters.isEmpty()} 为真。
     */
    @Test
    void testAppendParameters3() {
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractConfig.appendParameters(parameters, null);
        assertTrue(parameters.isEmpty());
    }

    /**
     * 核对 {@code parameters.get("age")} 的结果，预期为 {@code "30"}。
     */
    @Test
    void testAppendParameters4() {
        Map<String, String> parameters = new HashMap<String, String>();
        AbstractConfig.appendParameters(parameters, new ParameterConfig(1, "hello/world", 30, "password"));
        Assertions.assertEquals("one", parameters.get("key.1"));
        Assertions.assertEquals("two", parameters.get("key.2"));
        Assertions.assertEquals("1", parameters.get("num"));
        Assertions.assertEquals("hello%2Fworld", parameters.get("naming"));
        Assertions.assertEquals("30", parameters.get("age"));
    }

    /**
     * 验证 {@code attributes.containsKey("detail-address")} 为真。
     */
    @Test
    void testAppendAttributes1() {
        ParameterConfig config = new ParameterConfig(1, "hello/world", 30, "password", "BEIJING");
        Map<String, String> parameters = new HashMap<>();
        AbstractConfig.appendParameters(parameters, config);

        Map<String, String> attributes = new HashMap<>();
        AbstractConfig.appendAttributes(attributes, config);

        Assertions.assertEquals(null, parameters.get("secret"));
        Assertions.assertEquals(null, parameters.get("parameters"));
        // secret is excluded for url parameters, but keep for attributes
        Assertions.assertEquals(config.getSecret(), attributes.get("secret"));
        Assertions.assertEquals(config.getName(), attributes.get("name"));
        Assertions.assertEquals(String.valueOf(config.getNumber()), attributes.get("number"));
        Assertions.assertEquals(String.valueOf(config.getAge()), attributes.get("age"));
        Assertions.assertEquals(StringUtils.encodeParameters(config.getParameters()), attributes.get("parameters"));
        Assertions.assertTrue(parameters.containsKey("detail.address")); // detailAddress -> detail.address
        Assertions.assertTrue(attributes.containsKey("detail-address")); // detailAddress -> detail-address
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkExtension() {
        Assertions.assertThrows(
                IllegalStateException.class,
                () -> ConfigValidationUtils.checkExtension(
                        ApplicationModel.defaultModel(), Greeting.class, "hello", "world"));
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkMultiExtension1() {
        Assertions.assertThrows(
                IllegalStateException.class,
                () -> ConfigValidationUtils.checkMultiExtension(
                        ApplicationModel.defaultModel(), Greeting.class, "hello", "default,world"));
    }

    /**
     * 本用例执行 {@code ApplicationModel.defaultModel}。
     * 同时涉及 {@code ConfigValidationUtils.checkMultiExtension}。
     */
    @Test
    void checkMultiExtension2() {
        try {
            ConfigValidationUtils.checkMultiExtension(
                    ApplicationModel.defaultModel(), Greeting.class, "hello", "default,-world");
        } catch (Throwable t) {
            Assertions.fail(t);
        }
    }

    /**
     * 验证该场景会抛出 {@code IllegalStateException.class} 对应的异常。
     */
    @Test
    void checkMultiExtension3() {
        Assertions.assertThrows(
                IllegalStateException.class,
                () -> ConfigValidationUtils.checkMultiExtension(
                        ApplicationModel.defaultModel(), Greeting.class, "hello", "default ,     world"));
    }

    /**
     * 本用例执行 {@code ApplicationModel.defaultModel}。
     * 同时涉及 {@code ConfigValidationUtils.checkMultiExtension}。
     */
    @Test
    void checkMultiExtension4() {
        try {
            ConfigValidationUtils.checkMultiExtension(
                    ApplicationModel.defaultModel(), Greeting.class, "hello", "default  ,  -world   ");
        } catch (Throwable t) {
            Assertions.fail(t);
        }
    }

    @Test
    void checkLength() {
        Assertions.assertDoesNotThrow(() -> {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i <= 200; i++) {
                builder.append('a');
            }
            ConfigValidationUtils.checkLength("hello", builder.toString());
        });
    }

    @Test
    void checkPathLength() {
        Assertions.assertDoesNotThrow(() -> {
            StringBuilder builder = new StringBuilder();
            for (int i = 0; i <= 200; i++) {
                builder.append('a');
            }
            ConfigValidationUtils.checkPathLength("hello", builder.toString());
        });
    }

    @Test
    void checkName() {
        Assertions.assertDoesNotThrow(() -> ConfigValidationUtils.checkName("hello", "world%"));
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkNameHasSymbol}。
     */
    @Test
    void checkNameHasSymbol() {
        try {
            ConfigValidationUtils.checkNameHasSymbol("hello", ":*,/ -0123\tabcdABCD");
            ConfigValidationUtils.checkNameHasSymbol("mock", "force:return world");
        } catch (Exception e) {
            fail("the value should be legal.");
        }
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkKey}。
     */
    @Test
    void checkKey() {
        try {
            ConfigValidationUtils.checkKey("hello", "*,-0123abcdABCD");
        } catch (Exception e) {
            fail("the value should be legal.");
        }
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkMultiName}。
     */
    @Test
    void checkMultiName() {
        try {
            ConfigValidationUtils.checkMultiName("hello", ",-._0123abcdABCD");
        } catch (Exception e) {
            fail("the value should be legal.");
        }
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkPathName}。
     */
    @Test
    void checkPathName() {
        try {
            ConfigValidationUtils.checkPathName("hello", "/-$._0123abcdABCD");
        } catch (Exception e) {
            fail("the value should be legal.");
        }
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkMethodName}。
     */
    @Test
    void checkMethodName() {
        try {
            ConfigValidationUtils.checkMethodName("hello", "abcdABCD0123abcd");
        } catch (Exception e) {
            fail("the value should be legal.");
        }

        try {
            ConfigValidationUtils.checkMethodName("hello", "0a");
        } catch (Exception e) {
            // ignore
            fail("the value should be legal.");
        }
    }

    /**
     * 本用例执行 {@code ConfigValidationUtils.checkParameterName}。
     */
    @Test
    void checkParameterName() {
        Map<String, String> parameters = Collections.singletonMap("hello", ":*,/-._0123abcdABCD");
        try {
            ConfigValidationUtils.checkParameterName(parameters);
        } catch (Exception e) {
            fail("the value should be legal.");
        }
    }

    /**
     * 核对 {@code annotationConfig.getParameters().get("k2")} 的结果，预期为 {@code "v2"}。
     */
    @Test
    @Config(
            interfaceClass = Greeting.class,
            filter = {"f1, f2"},
            listener = {"l1, l2"},
            parameters = {"k1", "v1", "k2", "v2"})
    public void appendAnnotation() throws Exception {
        Config config = getClass().getMethod("appendAnnotation").getAnnotation(Config.class);
        AnnotationConfig annotationConfig = new AnnotationConfig();
        annotationConfig.appendAnnotation(Config.class, config);
        Assertions.assertSame(Greeting.class, annotationConfig.getInterface());
        Assertions.assertEquals("f1, f2", annotationConfig.getFilter());
        Assertions.assertEquals("l1, l2", annotationConfig.getListener());
        Assertions.assertEquals(2, annotationConfig.getParameters().size());
        Assertions.assertEquals("v1", annotationConfig.getParameters().get("k1"));
        Assertions.assertEquals("v2", annotationConfig.getParameters().get("k2"));
        assertThat(annotationConfig.toString(), Matchers.containsString("filter=\"f1, f2\" "));
        assertThat(annotationConfig.toString(), Matchers.containsString("listener=\"l1, l2\" "));
    }

    /**
     * 本用例执行 {@code overrideConfig.getKey2}。
     * 同时涉及 {@code overrideConfig.setAddress}。
     */
    @Test
    void testRefreshAll() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setAddress("override-config://127.0.0.1:2181");
            overrideConfig.setProtocol("override-config");
            overrideConfig.setEscape("override-config://");
            overrideConfig.setExclude("override-config");

            Map<String, String> external = new HashMap<>();
            external.put("dubbo.override.address", "external://127.0.0.1:2181");
            // @Parameter(exclude=true)
            external.put("dubbo.override.exclude", "external");
            // @Parameter(key="key1", useKeyAsProperty=false)
            external.put("dubbo.override.key", "external");
            // @Parameter(key="key2", useKeyAsProperty=true)
            external.put("dubbo.override.key2", "external");
            ApplicationModel.defaultModel().modelEnvironment().initialize();
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            SysProps.setProperty("dubbo.override.address", "system://127.0.0.1:2181");
            SysProps.setProperty("dubbo.override.protocol", "system");
            // this will not override, use 'key' instead, @Parameter(key="key1", useKeyAsProperty=false)
            SysProps.setProperty("dubbo.override.key1", "system");
            SysProps.setProperty("dubbo.override.key2", "system");

            // Load configuration from  system properties -> externalConfiguration -> RegistryConfig -> dubbo.properties
            overrideConfig.refresh();

            Assertions.assertEquals("system://127.0.0.1:2181", overrideConfig.getAddress());
            Assertions.assertEquals("system", overrideConfig.getProtocol());
            Assertions.assertEquals("override-config://", overrideConfig.getEscape());
            Assertions.assertEquals("external", overrideConfig.getKey());
            Assertions.assertEquals("system", overrideConfig.getKey2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code ApplicationModel.defaultModel}。
     * 同时涉及 {@code overrideConfig.setAddress}。
     */
    @Test
    void testRefreshSystem() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setAddress("override-config://127.0.0.1:2181");
            overrideConfig.setProtocol("override-config");
            overrideConfig.setEscape("override-config://");
            overrideConfig.setExclude("override-config");

            SysProps.setProperty("dubbo.override.address", "system://127.0.0.1:2181");
            SysProps.setProperty("dubbo.override.protocol", "system");
            SysProps.setProperty("dubbo.override.key", "system");

            overrideConfig.refresh();

            Assertions.assertEquals("system://127.0.0.1:2181", overrideConfig.getAddress());
            Assertions.assertEquals("system", overrideConfig.getProtocol());
            Assertions.assertEquals("override-config://", overrideConfig.getEscape());
            Assertions.assertEquals("system", overrideConfig.getKey());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code overrideConfig.getKey2}。
     * 同时涉及 {@code ApplicationModel.defaultModel}。
     */
    @Test
    void testRefreshProperties() throws Exception {
        try {
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(new HashMap<>());
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setAddress("override-config://127.0.0.1:2181");
            overrideConfig.setProtocol("override-config");
            overrideConfig.setEscape("override-config://");

            Properties properties = new Properties();
            properties.load(this.getClass().getResourceAsStream("/dubbo.properties"));
            ApplicationModel.defaultModel()
                    .modelEnvironment()
                    .getPropertiesConfiguration()
                    .setProperties(properties);

            overrideConfig.refresh();

            Assertions.assertEquals("override-config://127.0.0.1:2181", overrideConfig.getAddress());
            Assertions.assertEquals("override-config", overrideConfig.getProtocol());
            Assertions.assertEquals("override-config://", overrideConfig.getEscape());
            Assertions.assertEquals("properties", overrideConfig.getKey2());
            // Assertions.assertEquals("properties", overrideConfig.getUseKeyAsProperty());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code overrideConfig.getKey2}。
     * 同时涉及 {@code overrideConfig.setAddress}。
     */
    @Test
    void testRefreshExternal() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setAddress("override-config://127.0.0.1:2181");
            overrideConfig.setProtocol("override-config");
            overrideConfig.setEscape("override-config://");
            overrideConfig.setExclude("override-config");

            Map<String, String> external = new HashMap<>();
            external.put("dubbo.override.address", "external://127.0.0.1:2181");
            external.put("dubbo.override.protocol", "external");
            external.put("dubbo.override.escape", "external://");
            // @Parameter(exclude=true)
            external.put("dubbo.override.exclude", "external");
            // @Parameter(key="key1", useKeyAsProperty=false)
            external.put("dubbo.override.key", "external");
            // @Parameter(key="key2", useKeyAsProperty=true)
            external.put("dubbo.override.key2", "external");
            ApplicationModel.defaultModel().modelEnvironment().initialize();
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            overrideConfig.refresh();

            Assertions.assertEquals("external://127.0.0.1:2181", overrideConfig.getAddress());
            Assertions.assertEquals("external", overrideConfig.getProtocol());
            Assertions.assertEquals("external://", overrideConfig.getEscape());
            Assertions.assertEquals("external", overrideConfig.getExclude());
            Assertions.assertEquals("external", overrideConfig.getKey());
            Assertions.assertEquals("external", overrideConfig.getKey2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code overrideConfig.getKey2}。同时涉及 {@code overrideConfig.setId}。
     */
    @Test
    void testRefreshById() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setId("override-id");
            overrideConfig.setAddress("override-config://127.0.0.1:2181");
            overrideConfig.setProtocol("override-config");
            overrideConfig.setEscape("override-config://");
            overrideConfig.setExclude("override-config");

            Map<String, String> external = new HashMap<>();
            external.put("dubbo.overrides.override-id.address", "external-override-id://127.0.0.1:2181");
            external.put("dubbo.overrides.override-id.key", "external");
            external.put("dubbo.overrides.override-id.key2", "external");
            external.put("dubbo.override.address", "external://127.0.0.1:2181");
            external.put("dubbo.override.exclude", "external");
            ApplicationModel.defaultModel().modelEnvironment().initialize();
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            // refresh config
            overrideConfig.refresh();

            Assertions.assertEquals("external-override-id://127.0.0.1:2181", overrideConfig.getAddress());
            Assertions.assertEquals("override-config", overrideConfig.getProtocol());
            Assertions.assertEquals("override-config://", overrideConfig.getEscape());
            Assertions.assertEquals("external", overrideConfig.getKey());
            Assertions.assertEquals("external", overrideConfig.getKey2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code SysProps.setProperty}。同时涉及 {@code parameters.put}。
     */
    @Test
    void testRefreshParameters() {
        try {
            Map<String, String> parameters = new HashMap<>();
            parameters.put("key1", "value1");
            parameters.put("key2", "value2");
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setParameters(parameters);

            Map<String, String> external = new HashMap<>();
            external.put("dubbo.override.parameters", "[{key3:value3},{key4:value4},{key2:value5}]");
            ApplicationModel.defaultModel().modelEnvironment().initialize();
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            // refresh config
            overrideConfig.refresh();

            Assertions.assertEquals("value1", overrideConfig.getParameters().get("key1"));
            Assertions.assertEquals("value5", overrideConfig.getParameters().get("key2"));
            Assertions.assertEquals("value3", overrideConfig.getParameters().get("key3"));
            Assertions.assertEquals("value4", overrideConfig.getParameters().get("key4"));

            SysProps.setProperty("dubbo.override.parameters", "[{key3:value6}]");
            overrideConfig.refresh();

            Assertions.assertEquals("value6", overrideConfig.getParameters().get("key3"));
            Assertions.assertEquals("value4", overrideConfig.getParameters().get("key4"));
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code ApplicationModel.defaultModel}。
     * 同时涉及 {@code SysProps.setProperty}。
     */
    @Test
    void testRefreshParametersWithAttribute() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            SysProps.setProperty("dubbo.override.parameters.key00", "value00");
            overrideConfig.refresh();
            assertEquals("value00", overrideConfig.getParameters().get("key00"));
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code frameworkModel.destroy}。同时涉及 {@code SysProps.setProperty}。
     */
    @Test
    void testRefreshParametersWithOverrideConfigMode() {
        FrameworkModel frameworkModel = new FrameworkModel();
        try {
            // test OVERRIDE_ALL configMode
            {
                SysProps.setProperty(ConfigKeys.DUBBO_CONFIG_MODE, ConfigMode.OVERRIDE_ALL.name());
                SysProps.setProperty("dubbo.override.address", "system://127.0.0.1:2181");
                SysProps.setProperty("dubbo.override.protocol", "system");
                SysProps.setProperty("dubbo.override.parameters", "[{key1:systemValue1},{key2:systemValue2}]");

                ApplicationModel applicationModel1 = frameworkModel.newApplication();
                OverrideConfig overrideConfig = new OverrideConfig(applicationModel1);
                overrideConfig.setAddress("override-config://127.0.0.1:2181");
                overrideConfig.setProtocol("override-config");
                Map<String, String> parameters = new HashMap<>();
                parameters.put("key1", "value1");
                parameters.put("key3", "value3");
                overrideConfig.setParameters(parameters);

                // overrideConfig's config is overridden by system config
                overrideConfig.refresh();
                Assertions.assertEquals(overrideConfig.getAddress(), "system://127.0.0.1:2181");
                Assertions.assertEquals(overrideConfig.getProtocol(), "system");
                Assertions.assertEquals(
                        overrideConfig.getParameters(),
                        StringUtils.parseParameters("[{key1:systemValue1},{key2:systemValue2},{key3:value3}]"));
            }
            // test OVERRIDE_IF_ABSENT configMode
            {
                SysProps.setProperty(ConfigKeys.DUBBO_CONFIG_MODE, ConfigMode.OVERRIDE_IF_ABSENT.name());
                SysProps.setProperty("dubbo.override.address", "system://127.0.0.1:2181");
                SysProps.setProperty("dubbo.override.protocol", "system");
                SysProps.setProperty("dubbo.override.parameters", "[{key1:systemValue1},{key2:systemValue2}]");
                SysProps.setProperty("dubbo.override.key", "systemKey");

                ApplicationModel applicationModel = frameworkModel.newApplication();
                OverrideConfig overrideConfig = new OverrideConfig(applicationModel);
                overrideConfig.setAddress("override-config://127.0.0.1:2181");
                overrideConfig.setProtocol("override-config");
                Map<String, String> parameters = new HashMap<>();
                parameters.put("key1", "value1");
                parameters.put("key3", "value3");
                overrideConfig.setParameters(parameters);

                // overrideConfig's config is overridden/set by system config only when the overrideConfig's config is
                // absent/empty
                overrideConfig.refresh();
                Assertions.assertEquals(overrideConfig.getAddress(), "override-config://127.0.0.1:2181");
                Assertions.assertEquals(overrideConfig.getProtocol(), "override-config");
                Assertions.assertEquals(overrideConfig.getKey(), "systemKey");
                Assertions.assertEquals(
                        overrideConfig.getParameters(),
                        StringUtils.parseParameters("[{key1:value1},{key2:systemValue2},{key3:value3}]"));
            }

        } finally {
            frameworkModel.destroy();
        }
    }

    /**
     * 本用例执行 {@code overrideConfig.getNotConflictKey2}。
     * 同时涉及 {@code overrideConfig.setNotConflictKey}。
     */
    @Test
    void testOnlyPrefixedKeyTakeEffect() {
        try {
            OverrideConfig overrideConfig = new OverrideConfig();
            overrideConfig.setNotConflictKey("value-from-config");

            Map<String, String> external = new HashMap<>();
            external.put("notConflictKey", "value-from-external");
            external.put("dubbo.override.notConflictKey2", "value-from-external");

            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            overrideConfig.refresh();

            Assertions.assertEquals("value-from-config", overrideConfig.getNotConflictKey());
            Assertions.assertEquals("value-from-external", overrideConfig.getNotConflictKey2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 核对 {@code prefixMetadata.get("dubbo.override.exclude")} 的结果，预期为 {@code "override-config"}。
     */
    @Test
    void tetMetaData() {
        OverrideConfig overrideConfig = new OverrideConfig();
        overrideConfig.setId("override-id");
        overrideConfig.setAddress("override-config://127.0.0.1:2181");
        overrideConfig.setProtocol("override-config");
        overrideConfig.setEscape("override-config://");
        overrideConfig.setExclude("override-config");

        Map<String, String> metaData = overrideConfig.getMetaData();
        Assertions.assertEquals("override-config://127.0.0.1:2181", metaData.get("address"));
        Assertions.assertEquals("override-config", metaData.get("protocol"));
        Assertions.assertEquals("override-config://", metaData.get("escape"));
        Assertions.assertEquals("override-config", metaData.get("exclude"));
        Assertions.assertNull(metaData.get("key"));
        Assertions.assertNull(metaData.get("key2"));

        // with prefix
        Map<String, String> prefixMetadata =
                overrideConfig.getMetaData(OverrideConfig.getTypePrefix(OverrideConfig.class));
        Assertions.assertEquals("override-config://127.0.0.1:2181", prefixMetadata.get("dubbo.override.address"));
        Assertions.assertEquals("override-config", prefixMetadata.get("dubbo.override.protocol"));
        Assertions.assertEquals("override-config://", prefixMetadata.get("dubbo.override.escape"));
        Assertions.assertEquals("override-config", prefixMetadata.get("dubbo.override.exclude"));
    }

    /**
     * 验证{@code protocol2} 与 {@code protocol1} 取值不同。
     */
    @Test
    void testEquals() {
        ApplicationConfig application1 = new ApplicationConfig();
        ApplicationConfig application2 = new ApplicationConfig();
        application1.setName("app1");
        application2.setName("app2");
        Assertions.assertNotEquals(application1, application2);
        application1.setName("sameName");
        application2.setName("sameName");
        Assertions.assertEquals(application1, application2);

        ProtocolConfig protocol1 = new ProtocolConfig();
        protocol1.setName("dubbo");
        protocol1.setPort(1234);
        ProtocolConfig protocol2 = new ProtocolConfig();
        protocol2.setName("dubbo");
        protocol2.setPort(1235);
        Assertions.assertNotEquals(protocol1, protocol2);
    }

    /**
     * 验证{@code shanghai} 与 {@code hangzhou} 取值不同。
     */
    @Test
    void testRegistryConfigEquals() {
        RegistryConfig hangzhou = new RegistryConfig();
        hangzhou.setAddress("nacos://localhost:8848");
        HashMap<String, String> parameters = new HashMap<>();
        parameters.put("namespace", "hangzhou");
        hangzhou.setParameters(parameters);

        RegistryConfig shanghai = new RegistryConfig();
        shanghai.setAddress("nacos://localhost:8848");
        parameters = new HashMap<>();
        parameters.put("namespace", "shanghai");

        shanghai.setParameters(parameters);

        Assertions.assertNotEquals(hangzhou, shanghai);
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.ANNOTATION_TYPE})
    public @interface ConfigField {
        /**
         * 测试服务的 {@code value} 契约。调用方接收 {@code String} 类型的结果。
         */
        String value() default "";
    }

    /**
     * 供Dubbo 配置测试使用的 {@code Config}。可从 {@code interfaceClass} 访问这个对象。
     */
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
    public @interface Config {
        /**
         * 测试服务的 {@code interfaceClass} 契约。调用方接收 {@code Class<?>} 类型的结果。
         *
         * @return 对应的 Java 类型
         */
        Class<?> interfaceClass() default void.class;

        /**
         * 测试服务的 {@code interfaceName} 契约。调用方接收 {@code String} 类型的结果。
         */
        String interfaceName() default "";

        /**
         * 测试服务的 {@code filter} 契约。调用方接收 {@code String[]} 类型的结果。
         */
        String[] filter() default {};

        /**
         * 测试服务的 {@code listener} 契约。调用方接收 {@code String[]} 类型的结果。
         */
        String[] listener() default {};

        /**
         * 测试服务的 {@code parameters} 契约。调用方接收 {@code String[]} 类型的结果。
         */
        String[] parameters() default {};

        /**
         * 测试服务的 {@code configFields} 契约。调用方接收 {@code ConfigField[]} 类型的结果。
         */
        ConfigField[] configFields() default {};

        /**
         * 测试服务的 {@code configField} 契约。调用方接收 {@code ConfigField} 类型的结果。
         */
        ConfigField configField() default @ConfigField;
    }

    /**
     * 测试使用的 {@code OverrideConfig}，以 {@link org.apache.dubbo.config.AbstractConfig} 作为协作契约。
     */
    private static class OverrideConfig extends AbstractConfig {
        /** 由 {@link #setAddress} 更新，{@link #getAddress} 读取。 */
        public String address;

        /** 由 {@link #setProtocol} 更新，{@link #getProtocol} 读取。 */
        public String protocol;

        /** 由 {@link #setExclude} 更新，{@link #getExclude} 读取。 */
        public String exclude;

        /** 由 {@link #setKey} 更新，{@link #getKey} 读取。 */
        public String key;

        /** 由 {@link #setKey2} 更新，{@link #getKey2} 读取。 */
        public String key2;

        /** 由 {@link #setEscape} 更新，{@link #getEscape} 读取。 */
        public String escape;

        /** 由 {@link #setNotConflictKey} 更新，{@link #getNotConflictKey} 读取。 */
        public String notConflictKey;

        /** 由 {@link #setNotConflictKey2} 更新，{@link #getNotConflictKey2} 读取。 */
        public String notConflictKey2;

        /** 由 {@link #setParameters} 更新，{@link #getParameters} 读取。 */
        protected Map<String, String> parameters;

        public OverrideConfig() {}

        /**
         * 将 {@code scopeModel} 传给父类构造器。
         *
         * @param scopeModel 当前作用域模型
         */
        public OverrideConfig(ScopeModel scopeModel) {
            super(scopeModel);
        }

        /**
         * 读取地址。
         *
         * @return 地址
         */
        public String getAddress() {
            return address;
        }

        /**
         * 设置地址。
         *
         * @param address 地址
         */
        public void setAddress(String address) {
            this.address = address;
        }

        /**
         * 读取协议。
         *
         * @return 协议
         */
        public String getProtocol() {
            return protocol;
        }

        /**
         * 设置协议。
         *
         * @param protocol 协议
         */
        public void setProtocol(String protocol) {
            this.protocol = protocol;
        }

        /**
         * 返回字段 {@code exclude}。
         */
        @Parameter(excluded = true)
        public String getExclude() {
            return exclude;
        }

        /**
         * 将 {@code exclude} 保存到字段 {@code exclude}。
         */
        public void setExclude(String exclude) {
            this.exclude = exclude;
        }

        /**
         * 读取键。
         *
         * @return 键
         */
        @Parameter(key = "key1")
        public String getKey() {
            return key;
        }

        /**
         * 设置键。
         *
         * @param key 键
         */
        public void setKey(String key) {
            this.key = key;
        }

        /**
         * 返回字段 {@code key2}。
         */
        @Parameter(key = "mykey")
        public String getKey2() {
            return key2;
        }

        /**
         * 将 {@code key2} 保存到字段 {@code key2}。
         */
        public void setKey2(String key2) {
            this.key2 = key2;
        }

        /**
         * 返回字段 {@code escape}。
         */
        @Parameter(escaped = true)
        public String getEscape() {
            return escape;
        }

        /**
         * 将 {@code escape} 保存到字段 {@code escape}。
         */
        public void setEscape(String escape) {
            this.escape = escape;
        }

        /**
         * 返回字段 {@code notConflictKey}。
         */
        public String getNotConflictKey() {
            return notConflictKey;
        }

        /**
         * 将 {@code notConflictKey} 保存到字段 {@code notConflictKey}。
         */
        public void setNotConflictKey(String notConflictKey) {
            this.notConflictKey = notConflictKey;
        }

        /**
         * 返回字段 {@code notConflictKey2}。
         */
        public String getNotConflictKey2() {
            return notConflictKey2;
        }

        /**
         * 将 {@code notConflictKey2} 保存到字段 {@code notConflictKey2}。
         */
        public void setNotConflictKey2(String notConflictKey2) {
            this.notConflictKey2 = notConflictKey2;
        }

        /**
         * 读取参数集合。
         *
         * @return 参数集合
         */
        public Map<String, String> getParameters() {
            return parameters;
        }

        /**
         * 设置参数集合。
         *
         * @param parameters 参数集合
         */
        public void setParameters(Map<String, String> parameters) {
            this.parameters = parameters;
        }
    }

    /**
     * 供Dubbo 配置测试使用的 {@code ParameterConfig}。可从 {@code getDetailAddress} 访问这个对象。
     */
    private static class ParameterConfig {
        /** 由 {@link #setNumber} 更新，{@link #getNumber} 读取。 */
        private int number;

        /** 由 {@link #setName} 更新，{@link #getName} 读取。 */
        private String name;

        /** 由 {@link #setAge} 更新，{@link #getAge} 读取。 */
        private int age;

        /** 由 {@link #setSecret} 更新，{@link #getSecret} 读取。 */
        private String secret;

        /** 由 {@link #setDetailAddress} 更新，{@link #getDetailAddress} 读取。 */
        private String detailAddress;

        ParameterConfig() {}

        /**
         * 沿用本类的构造流程，以 {@code number, name, age, secret, ""} 作为委托参数。
         *
         * @param number 数值
         * @param name 名称
         */
        ParameterConfig(int number, String name, int age, String secret) {
            this(number, name, age, secret, "");
        }

        /**
         * 构造时保存数值、名称、{@code age}。
         *
         * @param number 数值
         * @param name 名称
         */
        ParameterConfig(int number, String name, int age, String secret, String detailAddress) {
            this.number = number;
            this.name = name;
            this.age = age;
            this.secret = secret;
            this.detailAddress = detailAddress;
        }

        /**
         * 返回字段 {@code detailAddress}。
         */
        public String getDetailAddress() {
            return detailAddress;
        }

        /**
         * 将 {@code detailAddress} 保存到字段 {@code detailAddress}。
         */
        public void setDetailAddress(String detailAddress) {
            this.detailAddress = detailAddress;
        }

        /**
         * 读取数值。
         *
         * @return 数值
         */
        @Parameter(key = "num", append = true)
        public int getNumber() {
            return number;
        }

        /**
         * 设置数值。
         *
         * @param number 数值
         */
        public void setNumber(int number) {
            this.number = number;
        }

        /**
         * 读取名称。
         *
         * @return 名称
         */
        @Parameter(key = "naming", append = true, escaped = true, required = true)
        public String getName() {
            return name;
        }

        /**
         * 设置名称。
         *
         * @param name 名称
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 返回字段 {@code age}。
         */
        public int getAge() {
            return age;
        }

        /**
         * 将 {@code age} 保存到字段 {@code age}。
         */
        public void setAge(int age) {
            this.age = age;
        }

        /**
         * 返回字段 {@code secret}。
         */
        @Parameter(excluded = true)
        public String getSecret() {
            return secret;
        }

        /**
         * 将 {@code secret} 保存到字段 {@code secret}。
         */
        public void setSecret(String secret) {
            this.secret = secret;
        }

        /**
         * 读取参数集合。通过 {@code map} 记录键值映射。
         *
         * @return 参数集合
         */
        public Map getParameters() {
            Map<String, String> map = new HashMap<String, String>();
            map.put("key.1", "one");
            map.put("key.2", "two");
            return map;
        }
    }

    /**
     * 测试使用的 {@code AnnotationConfig}，以 {@link org.apache.dubbo.config.AbstractConfig} 作为协作契约。
     */
    private static class AnnotationConfig extends AbstractConfig {
        /** 由 {@link #setInterface} 更新，{@link #getInterface} 读取。 */
        private Class interfaceClass;

        /** 由 {@link #setFilter} 更新，{@link #getFilter} 读取。 */
        private String filter;

        /** 由 {@link #setListener} 更新，{@link #getListener} 读取。 */
        private String listener;

        /** 由 {@link #setParameters} 更新，{@link #getParameters} 读取。 */
        private Map<String, String> parameters;

        /** 由 {@link #setConfigFields} 更新，{@link #getConfigFields} 读取。 */
        private String[] configFields;

        /**
         * 读取服务接口类型。
         *
         * @return 接口
         */
        public Class getInterface() {
            return interfaceClass;
        }

        /**
         * 将 {@code interfaceName} 保存到字段 {@code interfaceClass}。
         *
         * @param interfaceName 接口全名
         */
        public void setInterface(Class interfaceName) {
            this.interfaceClass = interfaceName;
        }

        /**
         * 读取过滤器。
         *
         * @return 过滤器
         */
        public String getFilter() {
            return filter;
        }

        /**
         * 设置过滤器。
         *
         * @param filter 过滤器
         */
        public void setFilter(String filter) {
            this.filter = filter;
        }

        /**
         * 读取监听器。
         *
         * @return 监听器
         */
        public String getListener() {
            return listener;
        }

        /**
         * 设置监听器。
         *
         * @param listener 监听器
         */
        public void setListener(String listener) {
            this.listener = listener;
        }

        /**
         * 读取参数集合。
         *
         * @return 参数集合
         */
        public Map<String, String> getParameters() {
            return parameters;
        }

        /**
         * 设置参数集合。
         *
         * @param parameters 参数集合
         */
        public void setParameters(Map<String, String> parameters) {
            this.parameters = parameters;
        }

        /**
         * 读取配置字段集合。
         *
         * @return 配置字段集合
         */
        public String[] getConfigFields() {
            return configFields;
        }

        /**
         * 设置配置字段集合。
         *
         * @param configFields 配置字段集合
         */
        public void setConfigFields(String[] configFields) {
            this.configFields = configFields;
        }
    }

    /**
     * 本用例执行 {@code configClass.getSimpleName}。
     * 同时涉及 {@code configClass.getDeclaredConstructor}。
     */
    @Test
    void testMetaData() throws Exception {

        // Expect empty metadata for new instance
        // Check and set default value of field in checkDefault() method

        List<Class<? extends AbstractConfig>> configClasses = Arrays.asList(
                ApplicationConfig.class,
                ConsumerConfig.class,
                ProviderConfig.class,
                ReferenceConfig.class,
                ServiceConfig.class,
                ProtocolConfig.class,
                RegistryConfig.class,
                ConfigCenterConfig.class,
                MetadataReportConfig.class,
                ModuleConfig.class,
                SslConfig.class,
                MetricsConfig.class,
                MonitorConfig.class,
                MethodConfig.class);

        for (Class<? extends AbstractConfig> configClass : configClasses) {
            AbstractConfig config = configClass.getDeclaredConstructor().newInstance();
            Map<String, String> metaData = config.getMetaData();
            Assertions.assertEquals(
                    0,
                    metaData.size(),
                    "Expect empty metadata for new instance but found: " + metaData + " of "
                            + configClass.getSimpleName());
        }
    }

    /**
     * 本用例执行 {@code outerConfig.getB}。同时涉及 {@code external.put}。
     */
    @Test
    void testRefreshNested() {
        try {
            OuterConfig outerConfig = new OuterConfig();

            Map<String, String> external = new HashMap<>();
            external.put("dubbo.outer.a1", "1");
            external.put("dubbo.outer.b.b1", "11");
            external.put("dubbo.outer.b.b2", "12");
            ApplicationModel.defaultModel().modelEnvironment().initialize();
            ApplicationModel.defaultModel().modelEnvironment().setExternalConfigMap(external);

            // refresh config
            outerConfig.refresh();

            Assertions.assertEquals(1, outerConfig.getA1());
            Assertions.assertEquals(11, outerConfig.getB().getB1());
            Assertions.assertEquals(12, outerConfig.getB().getB2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
        }
    }

    /**
     * 本用例执行 {@code outerConfig.getB}。同时涉及 {@code ApplicationModel.defaultModel}。
     */
    @Test
    void testRefreshNestedWithId() {
        try {
            System.setProperty("dubbo.outers.test.a1", "1");
            System.setProperty("dubbo.outers.test.b.b1", "11");
            System.setProperty("dubbo.outers.test.b.b2", "12");

            ApplicationModel.defaultModel().modelEnvironment().initialize();

            OuterConfig outerConfig = new OuterConfig("test");
            outerConfig.refresh();

            Assertions.assertEquals(1, outerConfig.getA1());
            Assertions.assertEquals(11, outerConfig.getB().getB1());
            Assertions.assertEquals(12, outerConfig.getB().getB2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
            System.clearProperty("dubbo.outers.test.a1");
            System.clearProperty("dubbo.outers.test.b.b1");
            System.clearProperty("dubbo.outers.test.b.b2");
        }
    }

    /**
     * 本用例执行 {@code outerConfig.getB}。同时涉及 {@code p.put}。
     */
    @Test
    void testRefreshNestedBySystemProperties() {
        try {
            Properties p = System.getProperties();
            p.put("dubbo.outer.a1", "1");
            p.put("dubbo.outer.b.b1", "11");
            p.put("dubbo.outer.b.b2", "12");

            ApplicationModel.defaultModel().modelEnvironment().initialize();

            OuterConfig outerConfig = new OuterConfig();
            outerConfig.refresh();

            Assertions.assertEquals(1, outerConfig.getA1());
            Assertions.assertEquals(11, outerConfig.getB().getB1());
            Assertions.assertEquals(12, outerConfig.getB().getB2());
        } finally {
            ApplicationModel.defaultModel().modelEnvironment().destroy();
            System.clearProperty("dubbo.outer.a1");
            System.clearProperty("dubbo.outer.b.b1");
            System.clearProperty("dubbo.outer.b.b2");
        }
    }

    /**
     * 测试使用的 {@code OuterConfig}，以 {@link org.apache.dubbo.config.AbstractConfig} 作为协作契约。
     */
    private static class OuterConfig extends AbstractConfig {
        /** 由 {@link #setA1} 更新，{@link #getA1} 读取。 */
        private Integer a1;

        /** 由 {@link #setB} 更新，{@link #getB} 读取。 */
        @Nested
        private InnerConfig b;

        OuterConfig() {}

        /**
         * 使用标识 创建 {@code OuterConfig}。
         *
         * @param id 标识
         */
        OuterConfig(String id) {
            this.setId(id);
        }

        /**
         * 返回字段 {@code a1}。
         */
        public Integer getA1() {
            return a1;
        }

        /**
         * 将 {@code a1} 保存到字段 {@code a1}。
         */
        public void setA1(Integer a1) {
            this.a1 = a1;
        }

        /**
         * 返回字段 {@code b}。
         */
        public InnerConfig getB() {
            return b;
        }

        /**
         * 将 {@code b} 保存到字段 {@code b}。
         */
        public void setB(InnerConfig b) {
            this.b = b;
        }
    }

    /**
     * 供Dubbo 配置测试使用的 {@code InnerConfig}。可从 {@code getB1} 访问这个对象。
     */
    public static class InnerConfig {
        /** 由 {@link #setB1} 更新，{@link #getB1} 读取。 */
        private Integer b1;

        /** 由 {@link #setB2} 更新，{@link #getB2} 读取。 */
        private Integer b2;

        /**
         * 返回字段 {@code b1}。
         */
        public Integer getB1() {
            return b1;
        }

        /**
         * 将 {@code b1} 保存到字段 {@code b1}。
         */
        public void setB1(Integer b1) {
            this.b1 = b1;
        }

        /**
         * 返回字段 {@code b2}。
         */
        public Integer getB2() {
            return b2;
        }

        /**
         * 将 {@code b2} 保存到字段 {@code b2}。
         */
        public void setB2(Integer b2) {
            this.b2 = b2;
        }
    }
}
