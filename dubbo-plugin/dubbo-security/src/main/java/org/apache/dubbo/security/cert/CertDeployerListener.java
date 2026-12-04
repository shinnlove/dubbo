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
package org.apache.dubbo.security.cert;

import org.apache.dubbo.common.deploy.ApplicationDeployListener;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;

import java.util.Objects;

/**
 * 在 Dubbo SPI 配置中以 {@code cert} 登记到 {@link org.apache.dubbo.common.deploy.ApplicationDeployListener}。
 * 所在模块负责org.apache.dubbo.security.cert。
 */
public class CertDeployerListener implements ApplicationDeployListener {
    /** 在 {@link #onStopping} 中通过 {@code disConnect} 访问的 {@code DubboCertManager}。 */
    private final DubboCertManager dubboCertManager;

    /**
     * 使用框架作用域模型 创建 {@code CertDeployerListener}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public CertDeployerListener(FrameworkModel frameworkModel) {
        dubboCertManager = frameworkModel.getBeanFactory().getBean(DubboCertManager.class);
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onInitialize
     */
    @Override
    public void onInitialize(ApplicationModel scopeModel) {}

    /**
     * 相关处理委托给 {@code scopeModel.getApplicationConfigManager}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarting
     */
    @Override
    public void onStarting(ApplicationModel scopeModel) {
        scopeModel.getApplicationConfigManager().getSsl().ifPresent(sslConfig -> {
            if (Objects.nonNull(sslConfig.getCaAddress()) && dubboCertManager != null) {
                CertConfig certConfig = new CertConfig(
                        sslConfig.getCaAddress(),
                        sslConfig.getEnvType(),
                        sslConfig.getCaCertPath(),
                        sslConfig.getOidcTokenPath());
                dubboCertManager.connect(certConfig);
            }
        });
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStarted
     */
    @Override
    public void onStarted(ApplicationModel scopeModel) {}

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onCompletion
     */
    @Override
    public void onCompletion(ApplicationModel scopeModel) {}

    /**
     * 相关处理委托给 {@code dubboCertManager.disConnect}。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopping
     */
    @Override
    public void onStopping(ApplicationModel scopeModel) {
        if (dubboCertManager != null) {
            dubboCertManager.disConnect();
        }
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @param scopeModel 当前作用域模型
     * @see org.apache.dubbo.common.deploy.DeployListener#onStopped
     */
    @Override
    public void onStopped(ApplicationModel scopeModel) {}

    /**
     * 处理失败。相关处理委托给 {@code dubboCertManager.disConnect}。
     *
     * @param scopeModel 当前作用域模型
     * @param cause 异常原因
     * @see org.apache.dubbo.common.deploy.DeployListener#onFailure
     */
    @Override
    public void onFailure(ApplicationModel scopeModel, Throwable cause) {
        if (dubboCertManager != null) {
            dubboCertManager.disConnect();
        }
    }
}
