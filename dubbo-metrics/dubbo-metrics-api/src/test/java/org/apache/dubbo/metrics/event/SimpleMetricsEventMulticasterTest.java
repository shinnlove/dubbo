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
package org.apache.dubbo.metrics.event;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.context.ConfigManager;
import org.apache.dubbo.metrics.listener.AbstractMetricsListener;
import org.apache.dubbo.metrics.listener.MetricsLifeListener;
import org.apache.dubbo.rpc.model.ApplicationModel;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_DEFAULT;

/**
 * {@link org.apache.dubbo.metrics.event.SimpleMetricsEventMulticaster} 的测试。
 * 可从 {@code testPublishFinishEvent} 查看测试输入和断言。
 */
public class SimpleMetricsEventMulticasterTest {

    /** 由 {@link #setup} 更新的状态。 */
    private SimpleMetricsEventMulticaster eventMulticaster;

    /** 由 {@link #setup} 更新的状态。 */
    private Object[] objects;

    /** 测试中创建并持有的 {@code Object} 实例。 */
    private final Object obj = new Object();

    /** 由 {@link #setup} 更新的状态。 */
    private TimeCounterEvent requestEvent;

    /**
     * 执行用例前调用 {@code eventMulticaster.addListener}，准备测试环境。
     */
    @BeforeEach
    public void setup() {
        eventMulticaster = new SimpleMetricsEventMulticaster();
        objects = new Object[] {obj};
        eventMulticaster.addListener(new AbstractMetricsListener<MetricsEvent>() {
            @Override
            public void onEvent(MetricsEvent event) {
                objects[0] = new Object();
            }
        });
        ApplicationModel applicationModel = ApplicationModel.defaultModel();
        ApplicationConfig applicationConfig = new ApplicationConfig("provider-app");
        applicationConfig.setExecutorManagementMode(EXECUTOR_MANAGEMENT_MODE_DEFAULT);
        applicationModel.getApplicationConfigManager().setApplication(applicationConfig);
        ConfigManager configManager = new ConfigManager(applicationModel);
        configManager.setApplication(applicationConfig);
        applicationModel.setConfigManager(configManager);
        requestEvent = new TimeCounterEvent(applicationModel, null) {};
    }

    /**
     * 用例结束后调用 {@code ApplicationModel.defaultModel}，完成测试清理。
     */
    @AfterEach
    public void destroy() {
        ApplicationModel.defaultModel().destroy();
    }

    /**
     * 验证{@code objects[0]} 与 {@code obj} 引用同一对象。
     */
    @Test
    void testPublishFinishEvent() {

        // do nothing with no MetricsLifeListener
        eventMulticaster.publishFinishEvent(requestEvent);
        Assertions.assertSame(obj, objects[0]);

        // do onEventFinish with MetricsLifeListener
        eventMulticaster.addListener((new MetricsLifeListener<TimeCounterEvent>() {

            @Override
            public boolean isSupport(MetricsEvent event) {
                return event instanceof TimeCounterEvent;
            }

            @Override
            public void onEvent(TimeCounterEvent event) {}

            @Override
            public void onEventFinish(TimeCounterEvent event) {
                objects[0] = new Object();
            }

            @Override
            public void onEventError(TimeCounterEvent event) {}
        }));
        eventMulticaster.publishFinishEvent(requestEvent);
        Assertions.assertNotSame(obj, objects[0]);
    }
}
