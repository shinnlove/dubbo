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
package org.apache.dubbo.registry.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.registry.NotifyListener;
import org.apache.dubbo.registry.Registry;
import org.apache.dubbo.rpc.model.ApplicationModel;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@code AbstractRegistryFactory} 的测试。
 * 可从 {@code testRegistryFactoryCache} 查看测试输入和断言。
 */
class AbstractRegistryFactoryTest {

    /** 测试使用的注册中心工厂。 */
    private AbstractRegistryFactory registryFactory;

    /**
     * 执行用例前调用 {@code registryFactory.setApplicationModel}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        registryFactory = new AbstractRegistryFactory() {

            @Override
            protected Registry createRegistry(final URL url) {
                return new Registry() {

                    public URL getUrl() {
                        return url;
                    }

                    @Override
                    public boolean isAvailable() {
                        return false;
                    }

                    @Override
                    public void destroy() {}

                    @Override
                    public void register(URL url) {}

                    @Override
                    public void unregister(URL url) {}

                    @Override
                    public void subscribe(URL url, NotifyListener listener) {}

                    @Override
                    public void unsubscribe(URL url, NotifyListener listener) {}

                    @Override
                    public List<URL> lookup(URL url) {
                        return null;
                    }
                };
            }
        };
        registryFactory.setApplicationModel(ApplicationModel.defaultModel());
    }

    /**
     * 用例结束后调用 {@code ApplicationModel.defaultModel}，完成测试清理。
     */
    @AfterEach
    public void teardown() {
        ApplicationModel.defaultModel().destroy();
    }

    /**
     * 核对 {@code registry2} 的结果，预期为 {@code registry1}。
     */
    @Test
    void testRegistryFactoryCache() {
        URL url = URL.valueOf("dubbo://" + NetUtils.getLocalAddress().getHostAddress() + ":2233");
        Registry registry1 = registryFactory.getRegistry(url);
        Registry registry2 = registryFactory.getRegistry(url);
        Assertions.assertEquals(registry1, registry2);
    }

    /**
     * Registration center address `dubbo` does not resolve
     */
    // @Test
    /**
     * 相关处理委托给 {@code registryFactory.getRegistry}。
     */
    public void testRegistryFactoryIpCache() {
        Registry registry1 = registryFactory.getRegistry(
                URL.valueOf("dubbo://" + NetUtils.getLocalAddress().getHostName() + ":2233"));
        Registry registry2 = registryFactory.getRegistry(
                URL.valueOf("dubbo://" + NetUtils.getLocalAddress().getHostAddress() + ":2233"));
        Assertions.assertEquals(registry1, registry2);
    }

    /**
     * 本用例执行 {@code NetUtils.getLocalHost}。
     * 同时涉及 {@code registryFactory.getRegistry}。
     */
    @Test
    void testRegistryFactoryGroupCache() {
        Registry registry1 =
                registryFactory.getRegistry(URL.valueOf("dubbo://" + NetUtils.getLocalHost() + ":2233?group=aaa"));
        Registry registry2 =
                registryFactory.getRegistry(URL.valueOf("dubbo://" + NetUtils.getLocalHost() + ":2233?group=bbb"));
        Assertions.assertNotSame(registry1, registry2);
    }

    /**
     * 验证 {@code registries.contains(registry2)} 为假。
     */
    @Test
    void testDestroyAllRegistries() {
        Registry registry1 =
                registryFactory.getRegistry(URL.valueOf("dubbo://" + NetUtils.getLocalHost() + ":8888?group=xxx"));
        Registry registry2 =
                registryFactory.getRegistry(URL.valueOf("dubbo://" + NetUtils.getLocalHost() + ":9999?group=yyy"));
        Registry registry3 =
                new AbstractRegistry(URL.valueOf("dubbo://" + NetUtils.getLocalHost() + ":2020?group=yyy")) {
                    @Override
                    public boolean isAvailable() {
                        return true;
                    }
                };

        RegistryManager registryManager =
                ApplicationModel.defaultModel().getBeanFactory().getBean(RegistryManager.class);

        Collection<Registry> registries = registryManager.getRegistries();
        Assertions.assertTrue(registries.contains(registry1));
        Assertions.assertTrue(registries.contains(registry2));
        registry3.destroy();
        registries = registryManager.getRegistries();
        Assertions.assertFalse(registries.contains(registry3));
        registryManager.destroyAll();
        registries = registryManager.getRegistries();
        Assertions.assertFalse(registries.contains(registry1));
        Assertions.assertFalse(registries.contains(registry2));
    }
}
