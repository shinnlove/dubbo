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
package org.apache.dubbo.rpc.model;

import org.apache.dubbo.common.config.Environment;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;

import java.util.concurrent.locks.Lock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * {@link org.apache.dubbo.rpc.model.ScopeModelUtil} 的测试。
 * 可从 {@code test} 查看测试输入和断言。
 *
 * {@link ScopeModelUtil}
 */
class ScopeModelUtilTest {
    /** 由 {@link #setUp} 更新的状态。 */
    private FrameworkModel frameworkModel;

    /** 由 {@link #setUp} 更新的状态。 */
    private ApplicationModel applicationModel;

    /** 由 {@link #setUp} 更新的状态。 */
    private ModuleModel moduleModel;

    /**
     * 执行用例前调用 {@code frameworkModel.newApplication}，准备测试环境。
     */
    @BeforeEach
    public void setUp() {
        frameworkModel = new FrameworkModel();
        applicationModel = frameworkModel.newApplication();
        moduleModel = applicationModel.newModule();
    }

    /**
     * 用例结束后调用 {@code frameworkModel.destroy}，完成测试清理。
     */
    @AfterEach
    public void reset() {
        frameworkModel.destroy();
    }

    /**
     * 验证该场景会抛出 {@code IllegalArgumentException.class} 对应的异常。
     */
    @Test
    void test() {

        Assertions.assertEquals(ScopeModelUtil.getFrameworkModel(null), FrameworkModel.defaultModel());
        Assertions.assertEquals(ScopeModelUtil.getFrameworkModel(frameworkModel), frameworkModel);
        Assertions.assertEquals(ScopeModelUtil.getFrameworkModel(applicationModel), frameworkModel);
        Assertions.assertEquals(ScopeModelUtil.getFrameworkModel(moduleModel), frameworkModel);
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> ScopeModelUtil.getFrameworkModel(new MockScopeModel(null, null)));

        Assertions.assertEquals(ScopeModelUtil.getApplicationModel(null), ApplicationModel.defaultModel());
        Assertions.assertEquals(ScopeModelUtil.getApplicationModel(applicationModel), applicationModel);
        Assertions.assertEquals(ScopeModelUtil.getApplicationModel(moduleModel), applicationModel);
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> ScopeModelUtil.getApplicationModel(frameworkModel));

        Assertions.assertEquals(
                ScopeModelUtil.getModuleModel(null),
                ApplicationModel.defaultModel().getDefaultModule());
        Assertions.assertEquals(ScopeModelUtil.getModuleModel(moduleModel), moduleModel);
        Assertions.assertThrows(IllegalArgumentException.class, () -> ScopeModelUtil.getModuleModel(frameworkModel));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ScopeModelUtil.getModuleModel(applicationModel));

        Assertions.assertEquals(ScopeModelUtil.getOrDefault(null, SPIDemo1.class), FrameworkModel.defaultModel());
        Assertions.assertEquals(ScopeModelUtil.getOrDefault(null, SPIDemo2.class), ApplicationModel.defaultModel());
        Assertions.assertEquals(
                ScopeModelUtil.getOrDefault(null, SPIDemo3.class),
                ApplicationModel.defaultModel().getDefaultModule());
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> ScopeModelUtil.getOrDefault(null, SPIDemo4.class));

        Assertions.assertEquals(
                ScopeModelUtil.getExtensionLoader(SPIDemo1.class, null),
                FrameworkModel.defaultModel().getExtensionLoader(SPIDemo1.class));
        Assertions.assertEquals(
                ScopeModelUtil.getExtensionLoader(SPIDemo2.class, null),
                ApplicationModel.defaultModel().getExtensionLoader(SPIDemo2.class));
        Assertions.assertEquals(
                ScopeModelUtil.getExtensionLoader(SPIDemo3.class, null),
                ApplicationModel.defaultModel().getDefaultModule().getExtensionLoader(SPIDemo3.class));
        Assertions.assertThrows(
                IllegalArgumentException.class, () -> ScopeModelUtil.getExtensionLoader(SPIDemo4.class, null));
    }

    @SPI(scope = ExtensionScope.FRAMEWORK)
    interface SPIDemo1 {}

    @SPI(scope = ExtensionScope.APPLICATION)
    interface SPIDemo2 {}

    @SPI(scope = ExtensionScope.MODULE)
    interface SPIDemo3 {}

    interface SPIDemo4 {}

    /**
     * 测试使用的 {@code MockScopeModel}，以 {@link org.apache.dubbo.rpc.model.ScopeModel} 作为协作契约。
     */
    class MockScopeModel extends ScopeModel {
        /**
         * 将 {@code parent, scope, false} 传给父类构造器。
         *
         * @param parent 父级
         * @param scope 作用域
         */
        public MockScopeModel(ScopeModel parent, ExtensionScope scope) {
            super(parent, scope, false);
        }

        /**
         * 此实现保留该回调入口，调用时直接返回。
         */
        @Override
        protected void onDestroy() {}

        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        public Environment modelEnvironment() {
            return null;
        }

        /**
         * 此实现固定返回 {@code null}。
         */
        @Override
        protected Lock acquireDestroyLock() {
            return null;
        }
    }
}
