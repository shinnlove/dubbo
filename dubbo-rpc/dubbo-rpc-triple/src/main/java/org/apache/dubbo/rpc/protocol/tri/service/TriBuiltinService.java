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
package org.apache.dubbo.rpc.protocol.tri.service;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.config.Configuration;
import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.url.component.ServiceConfigURL;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.PathResolver;
import org.apache.dubbo.rpc.ProxyFactory;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.ModuleModel;

import java.util.concurrent.atomic.AtomicBoolean;

import io.grpc.health.v1.DubboHealthTriple;
import io.grpc.health.v1.Health;

import static org.apache.dubbo.common.constants.CommonConstants.ANYHOST_VALUE;
import static org.apache.dubbo.rpc.Constants.H2_SETTINGS_BUILTIN_SERVICE_INIT;
import static org.apache.dubbo.rpc.Constants.PROXY_KEY;

/**
 * 保存Triple 协议调用所需的代理工厂、服务路径解析器、{@code healthService}。
 *
 * tri internal service like grpc internal service
 *
 */
public class TriBuiltinService {

    /** 代理工厂。 */
    private ProxyFactory proxyFactory;

    /** 服务路径解析器。 */
    private PathResolver pathResolver;

    private Health healthService;

    /** 框架作用域模型。 */
    private FrameworkModel frameworkModel;

    private ReflectionV1AlphaService reflectionServiceV1Alpha;

    /** 保存 {@link #getHealthStatusManager} 返回的值。 */
    private HealthStatusManager healthStatusManager;

    /** 配置。 */
    private Configuration config = ConfigurationUtils.getGlobalConfiguration(ApplicationModel.defaultModel());

    /** 初始化。 */
    private final AtomicBoolean init = new AtomicBoolean();

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public TriBuiltinService(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        if (enable()) {
            init();
        }
    }

    /**
     * 内部调用 {@link #addSingleBuiltinService}。
     */
    public void init() {
        if (init.compareAndSet(false, true)) {
            healthStatusManager = new HealthStatusManager(new TriHealthImpl());
            healthService = healthStatusManager.getHealthService();
            reflectionServiceV1Alpha = new ReflectionV1AlphaService();
            proxyFactory = frameworkModel.getExtensionLoader(ProxyFactory.class).getAdaptiveExtension();
            pathResolver = frameworkModel.getExtensionLoader(PathResolver.class).getDefaultExtension();
            addSingleBuiltinService(DubboHealthTriple.SERVICE_NAME, healthService, Health.class);
            addSingleBuiltinService(
                    ReflectionV1AlphaService.SERVICE_NAME, reflectionServiceV1Alpha, ReflectionV1AlphaService.class);
        }
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code config.getBoolean(H2_SETTINGS_BUILTIN_SERVICE_INIT, false)}。
     *
     * @return 条件是否成立
     */
    public boolean enable() {
        return config.getBoolean(H2_SETTINGS_BUILTIN_SERVICE_INIT, false);
    }

    /**
     * 通过 {@code pathResolver} 追加条目。
     *
     * @param serviceName 服务名
     * @param interfaceClass 服务接口类型
     */
    private <T> void addSingleBuiltinService(String serviceName, T impl, Class<T> interfaceClass) {
        ModuleModel internalModule = ApplicationModel.defaultModel().getInternalModule();
        URL url = new ServiceConfigURL(CommonConstants.TRIPLE, null, null, ANYHOST_VALUE, 0, serviceName)
                .addParameter(PROXY_KEY, CommonConstants.NATIVE_STUB)
                .setScopeModel(internalModule);
        Invoker<?> invoker = proxyFactory.getInvoker(impl, interfaceClass, url);
        pathResolver.add(serviceName, invoker);
        internalModule.addDestroyListener(scopeModel -> pathResolver.remove(serviceName));
    }

    /**
     * 返回字段 {@code healthStatusManager}。
     */
    public HealthStatusManager getHealthStatusManager() {
        return healthStatusManager;
    }
}
