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
package org.apache.dubbo.metadata;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.apache.dubbo.common.constants.RegistryConstants.PROVIDED_BY;
import static org.apache.dubbo.common.constants.RegistryConstants.SUBSCRIBED_SERVICE_NAMES_KEY;
import static org.mockito.Mockito.*;

/**
 * {@link org.apache.dubbo.metadata.AbstractServiceNameMapping} 的测试。
 * 可从 {@code testGetServices} 查看测试输入和断言。
 *
 * @see AbstractServiceNameMapping
 */
class AbstractServiceNameMappingTest {

    /** 测试替身，用于控制 {@code ApplicationModel} 的返回行为或验证调用。 */
    private ApplicationModel applicationModel = Mockito.mock(ApplicationModel.class);

    /** 由 {@link #setUp} 更新的状态。 */
    private MockServiceNameMapping mapping;

    /** 由 {@link #setUp} 更新的状态。 */
    private MockServiceNameMapping2 mapping2;

    /** 由 {@link #testGetServices} 更新的状态。 */
    URL url = URL.valueOf("dubbo://127.0.0.1:21880/" + AbstractServiceNameMappingTest.class.getName());

    /**
     * 执行用例前调用 {@code org.apache.dubbo.rpc.model.FrameworkModel.defaultModel}，准备测试环境。
     */
    @BeforeEach
    public void setUp() throws Exception {
        org.apache.dubbo.rpc.model.FrameworkModel frameworkModel =
                org.apache.dubbo.rpc.model.FrameworkModel.defaultModel();
        frameworkModel
                .getBeanFactory()
                .getOrRegisterBean(org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository.class);
        org.apache.dubbo.config.context.ConfigManager configManager =
                Mockito.mock(org.apache.dubbo.config.context.ConfigManager.class);
        org.apache.dubbo.config.ApplicationConfig appConfig =
                Mockito.mock(org.apache.dubbo.config.ApplicationConfig.class);
        Mockito.when(applicationModel.getFrameworkModel()).thenReturn(frameworkModel);
        Mockito.when(applicationModel.getApplicationConfigManager()).thenReturn(configManager);
        Mockito.when(configManager.getApplication()).thenReturn(java.util.Optional.of(appConfig));
        Mockito.when(appConfig.getEnableFileCache()).thenReturn(Boolean.TRUE);
        Mockito.when(applicationModel.tryGetApplicationName()).thenReturn("unit-test");
        mapping = new MockServiceNameMapping(applicationModel);
        mapping2 = new MockServiceNameMapping2(applicationModel);
    }

    /**
     * 用例结束后调用 {@code mapping.removeCachedMapping}，完成测试清理。
     */
    @AfterEach
    public void clearup() {
        mapping.removeCachedMapping(ServiceNameMapping.buildMappingKey(url));
    }

    /**
     * 验证 {@code services.contains("app2")} 为真。
     */
    @Test
    void testGetServices() {
        url = url.addParameter(PROVIDED_BY, "app1,app2");
        Set<String> services = mapping.getMapping(url);
        Assertions.assertTrue(services.contains("app1"));
        Assertions.assertTrue(services.contains("app2"));

        //        // remove mapping cache, check get() works.
        //        mapping.removeCachedMapping(ServiceNameMapping.buildMappingKey(url));
        //        services = mapping.initInterfaceAppMapping(url);
        //        Assertions.assertTrue(services.contains("remote-app1"));
        //        Assertions.assertTrue(services.contains("remote-app2"));

        //        Assertions.assertNotNull(mapping.getCachedMapping(url));
        //        Assertions.assertIterableEquals(mapping.getCachedMapping(url), services);
    }

    /**
     * 验证 {@code services.contains("remote-app3")} 为真。
     */
    @Test
    void testGetAndListener() {
        URL registryURL = URL.valueOf("registry://127.0.0.1:7777/test");
        registryURL = registryURL.addParameter(SUBSCRIBED_SERVICE_NAMES_KEY, "registry-app1");

        Set<String> services = mapping2.getAndListen(registryURL, url, null);
        Assertions.assertTrue(services.contains("registry-app1"));

        // remove mapping cache, check get() works.
        mapping2.removeCachedMapping(ServiceNameMapping.buildMappingKey(url));
        mapping2.enabled = true;
        services = mapping2.getAndListen(registryURL, url, new MappingListener() {
            @Override
            public void onEvent(MappingChangedEvent event) {}

            @Override
            public void stop() {}
        });
        Assertions.assertTrue(services.contains("remote-app3"));
    }

    /**
     * 测试使用的 {@code MockServiceNameMapping}，以 {@link org.apache.dubbo.metadata.AbstractServiceNameMapping} 作为协作契约。
     */
    private class MockServiceNameMapping extends AbstractServiceNameMapping {

        /** 测试使用的启用标志。 */
        public boolean enabled = false;

        /**
         * 将 {@code applicationModel} 传给父类构造器。
         *
         * @param applicationModel 应用作用域模型
         */
        public MockServiceNameMapping(ApplicationModel applicationModel) {
            super(applicationModel);
        }

        /**
         * 新建并返回 {@code HashSet}。
         *
         * @param url 本次操作使用的 URL
         */
        @Override
        public Set<String> get(URL url) {
            return new HashSet<>(Arrays.asList("remote-app1", "remote-app2"));
        }

        /**
         * {@code !enabled} 成立时返回 {@code Collections.emptySet()}。
         *
         * @param url 本次操作使用的 URL
         * @param mappingListener 映射监听器
         */
        @Override
        public Set<String> getAndListen(URL url, MappingListener mappingListener) {
            if (!enabled) {
                return Collections.emptySet();
            }
            return new HashSet<>(Arrays.asList("remote-app3"));
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param url 本次操作使用的 URL
         * @param mappingListener 映射监听器
         */
        @Override
        protected void removeListener(URL url, MappingListener mappingListener) {}

        /**
         * 此实现固定返回 {@code false}。
         *
         * @param url 本次操作使用的 URL
         * @return 条件是否成立
         */
        @Override
        public boolean map(URL url) {
            return false;
        }

        /**
         * 此实现固定返回 {@code false}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean hasValidMetadataCenter() {
            return false;
        }
    }

    /**
     * 测试使用的 {@code MockServiceNameMapping2}，以 {@link org.apache.dubbo.metadata.AbstractServiceNameMapping} 作为协作契约。
     */
    private class MockServiceNameMapping2 extends AbstractServiceNameMapping {

        /** 测试使用的启用标志。 */
        public boolean enabled = false;

        /**
         * 将 {@code applicationModel} 传给父类构造器。
         *
         * @param applicationModel 应用作用域模型
         */
        public MockServiceNameMapping2(ApplicationModel applicationModel) {
            super(applicationModel);
        }

        /**
         * 结果取自 {@code Collections.emptySet()}。
         *
         * @param url 本次操作使用的 URL
         */
        @Override
        public Set<String> get(URL url) {
            return Collections.emptySet();
        }

        /**
         * {@code !enabled} 成立时返回 {@code Collections.emptySet()}。
         *
         * @param url 本次操作使用的 URL
         * @param mappingListener 映射监听器
         */
        @Override
        public Set<String> getAndListen(URL url, MappingListener mappingListener) {
            if (!enabled) {
                return Collections.emptySet();
            }
            return new HashSet<>(Arrays.asList("remote-app3"));
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         *
         * @param url 本次操作使用的 URL
         * @param mappingListener 映射监听器
         */
        @Override
        protected void removeListener(URL url, MappingListener mappingListener) {}

        /**
         * 此实现固定返回 {@code false}。
         *
         * @param url 本次操作使用的 URL
         * @return 条件是否成立
         */
        @Override
        public boolean map(URL url) {
            return false;
        }

        /**
         * 此实现固定返回 {@code false}。
         *
         * @return 条件是否成立
         */
        @Override
        public boolean hasValidMetadataCenter() {
            return false;
        }
    }
}
