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
package org.apache.dubbo.config.bootstrap.builders;

import org.apache.dubbo.config.ModuleConfig;
import org.apache.dubbo.config.MonitorConfig;
import org.apache.dubbo.config.RegistryConfig;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.config.bootstrap.builders.ModuleBuilder} 的测试。
 * 可从 {@code name} 查看测试输入和断言。
 */
class ModuleBuilderTest {

    /**
     * 核对 {@code builder.build().getName()} 的结果，预期为 {@code "name"}。
     */
    @Test
    void name() {
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.name("name");
        Assertions.assertEquals("name", builder.build().getName());
    }

    /**
     * 核对 {@code builder.build().getVersion()} 的结果，预期为 {@code "version"}。
     */
    @Test
    void version() {
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.version("version");
        Assertions.assertEquals("version", builder.build().getVersion());
    }

    /**
     * 核对 {@code builder.build().getOwner()} 的结果，预期为 {@code "owner"}。
     */
    @Test
    void owner() {
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.owner("owner");
        Assertions.assertEquals("owner", builder.build().getOwner());
    }

    /**
     * 核对 {@code builder.build().getOrganization()} 的结果，预期为 {@code "organization"}。
     */
    @Test
    void organization() {
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.organization("organization");
        Assertions.assertEquals("organization", builder.build().getOrganization());
    }

    /**
     * 核对 {@code builder.build().getRegistries().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addRegistries() {
        RegistryConfig registry = new RegistryConfig();
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.addRegistries(Collections.singletonList(registry));
        Assertions.assertTrue(builder.build().getRegistries().contains(registry));
        Assertions.assertEquals(1, builder.build().getRegistries().size());
    }

    /**
     * 核对 {@code builder.build().getRegistries().size()} 的结果，预期为 {@code 1}。
     */
    @Test
    void addRegistry() {
        RegistryConfig registry = new RegistryConfig();
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.addRegistry(registry);
        Assertions.assertTrue(builder.build().getRegistries().contains(registry));
        Assertions.assertEquals(1, builder.build().getRegistries().size());
    }

    /**
     * 验证{@code builder.build().getMonitor()} 与 {@code monitor} 引用同一对象。
     */
    @Test
    void monitor() {
        MonitorConfig monitor = new MonitorConfig();
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.monitor(monitor);
        Assertions.assertSame(monitor, builder.build().getMonitor());
    }

    /**
     * 验证 {@code builder.build().isDefault()} 为真。
     */
    @Test
    void isDefault() {
        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.isDefault(true);
        Assertions.assertTrue(builder.build().isDefault());
    }

    /**
     * 验证 {@code config.isDefault()} 为假。
     */
    @Test
    void build() {
        RegistryConfig registry = new RegistryConfig();
        MonitorConfig monitor = new MonitorConfig();

        ModuleBuilder builder = ModuleBuilder.newBuilder();
        builder.name("name")
                .version("version")
                .owner("owner")
                .organization("organization")
                .addRegistry(registry)
                .monitor(monitor)
                .isDefault(false);

        ModuleConfig config = builder.build();
        ModuleConfig config2 = builder.build();

        Assertions.assertEquals("name", config.getName());
        Assertions.assertEquals("version", config.getVersion());
        Assertions.assertEquals("owner", config.getOwner());
        Assertions.assertEquals("organization", config.getOrganization());
        Assertions.assertTrue(builder.build().getRegistries().contains(registry));
        Assertions.assertSame(monitor, builder.build().getMonitor());
        Assertions.assertFalse(config.isDefault());
        Assertions.assertNotSame(config, config2);
    }
}
