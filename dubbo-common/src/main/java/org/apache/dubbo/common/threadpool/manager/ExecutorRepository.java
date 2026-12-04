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
package org.apache.dubbo.common.threadpool.manager;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.ExtensionLoader;
import org.apache.dubbo.common.extension.ExtensionScope;
import org.apache.dubbo.common.extension.SPI;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.rpc.executor.ExecutorSupport;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.ServiceModel;

import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.apache.dubbo.common.constants.CommonConstants.EXECUTOR_MANAGEMENT_MODE_ISOLATION;

/**
 * 线程池与任务调度的 SPI 契约，由作用域中的扩展加载器按名称查找实现。
 */
@SPI(value = "isolation", scope = ExtensionScope.APPLICATION)
public interface ExecutorRepository {

    /**
     * 实现 {@code createExecutorIfAbsent} 时以URL为输入，返回 {@code ExecutorService} 类型的结果。
     *
     * Called by both Client and Server. TODO, consider separate these two parts.
     * When the Client or Server starts for the first time, generate a new threadpool according to the parameters specified.
     *
     * @param url
     * @return
     */
    ExecutorService createExecutorIfAbsent(URL url);

    /**
     * 读取执行器。
     *
     * Be careful,The semantics of this method are getOrDefaultExecutor
     *
     * @param url
     * @return
     */
    ExecutorService getExecutor(URL url);

    /**
     * 读取执行器。
     *
     * @param serviceModel 服务模型
     * @param url 本次操作使用的 URL
     * @return 执行器
     */
    ExecutorService getExecutor(ServiceModel serviceModel, URL url);

    /**
     * 实现 {@code updateThreadpool} 时以URL、执行器为输入。
     *
     * Modify some of the threadpool's properties according to the url, for example, coreSize, maxSize, ...
     *
     * @param url
     * @param executor
     */
    void updateThreadpool(URL url, ExecutorService executor);

    /**
     * 读取服务导出执行器。
     *
     * @return 服务导出执行器
     */
    ScheduledExecutorService getServiceExportExecutor();

    /**
     * The executor only used in bootstrap currently, we should call this method to release the resource
     * after the async export is done.
     */
    void shutdownServiceExportExecutor();

    /**
     * 实现 {@code getServiceReferExecutor} 时返回 {@code ExecutorService} 类型的结果。
     */
    ExecutorService getServiceReferExecutor();

    /**
     * The executor only used in bootstrap currently, we should call this method to release the resource
     * after the async refer is done.
     */
    void shutdownServiceReferExecutor();

    /**
     * Destroy all executors that are not in shutdown state
     */
    void destroyAll();

    /**
     * 实现 {@code nextScheduledExecutor} 时返回 {@code ScheduledExecutorService} 类型的结果。
     *
     * Returns a scheduler from the scheduler list, call this method whenever you need a scheduler for a cron job.
     * If your cron cannot burden the possible schedule delay caused by sharing the same scheduler, please consider define a dedicate one.
     *
     * @deprecated use {@link FrameworkExecutorRepository#nextScheduledExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService nextScheduledExecutor();

    /**
     * 实现 {@code nextExecutorExecutor} 时返回 {@code ExecutorService} 类型的结果。
     *
     * @deprecated use {@link FrameworkExecutorRepository#nextExecutorExecutor()} instead
     * @return ExecutorService
     */
    @Deprecated
    ExecutorService nextExecutorExecutor();

    /**
     * 实现 {@code getServiceDiscoveryAddressNotificationExecutor} 时返回 {@code ScheduledExecutorService} 类型的结果。
     *
     * @deprecated use {@link FrameworkExecutorRepository#getServiceDiscoveryAddressNotificationExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getServiceDiscoveryAddressNotificationExecutor();

    /**
     * 读取元数据重试执行器。
     *
     * @deprecated use {@link FrameworkExecutorRepository#getMetadataRetryExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getMetadataRetryExecutor();

    /**
     * 实现 {@code getRegistryNotificationExecutor} 时返回 {@code ScheduledExecutorService} 类型的结果。
     *
     * Scheduled executor handle registry notification.
     *
     * @deprecated use {@link FrameworkExecutorRepository#getRegistryNotificationExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getRegistryNotificationExecutor();

    /**
     * 读取共享执行器。
     *
     * Get the default shared threadpool.
     *
     * @deprecated use {@link FrameworkExecutorRepository#getSharedExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ExecutorService getSharedExecutor();

    /**
     * 读取共享定时调度执行器。
     *
     * Get the shared schedule executor
     *
     * @deprecated use {@link FrameworkExecutorRepository#getSharedScheduledExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getSharedScheduledExecutor();

    /**
     * 读取池路由器执行器。
     *
     * @deprecated use {@link FrameworkExecutorRepository#getPoolRouterExecutor()} instead
     * @return ExecutorService
     */
    @Deprecated
    ExecutorService getPoolRouterExecutor();

    /**
     * 实现 {@code getConnectivityScheduledExecutor} 时返回 {@code ScheduledExecutorService} 类型的结果。
     *
     * Scheduled executor handle connectivity check task
     *
     * @deprecated use {@link FrameworkExecutorRepository#getConnectivityScheduledExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getConnectivityScheduledExecutor();

    /**
     * 实现 {@code getCacheRefreshingScheduledExecutor} 时返回 {@code ScheduledExecutorService} 类型的结果。
     *
     * Scheduler used to refresh file based caches from memory to disk.
     *
     * @deprecated use {@link FrameworkExecutorRepository#getCacheRefreshingScheduledExecutor()} instead
     * @return ScheduledExecutorService
     */
    @Deprecated
    ScheduledExecutorService getCacheRefreshingScheduledExecutor();

    /**
     * 实现 {@code getMappingRefreshingExecutor} 时返回 {@code ExecutorService} 类型的结果。
     *
     * Executor used to run async mapping tasks
     *
     * @deprecated use {@link FrameworkExecutorRepository#getMappingRefreshingExecutor()} instead
     * @return ExecutorService
     */
    @Deprecated
    ExecutorService getMappingRefreshingExecutor();

    /**
     * 读取执行器支持工具。
     *
     * @param url 本次操作使用的 URL
     * @return 执行器支持工具
     */
    ExecutorSupport getExecutorSupport(URL url);

    /**
     * 读取实例。其中读取模式的步骤交给 {@link #getMode}。
     *
     * @param applicationModel 应用作用域模型
     * @return 实例
     */
    static ExecutorRepository getInstance(ApplicationModel applicationModel) {
        ExtensionLoader<ExecutorRepository> extensionLoader =
                applicationModel.getExtensionLoader(ExecutorRepository.class);
        String mode = getMode(applicationModel);
        return StringUtils.isNotEmpty(mode)
                ? extensionLoader.getExtension(mode)
                : extensionLoader.getDefaultExtension();
    }

    /**
     * 读取模式。相关处理委托给 {@code applicationModel.getApplicationConfigManager}。
     *
     * @param applicationModel 应用作用域模型
     * @return 模式
     */
    static String getMode(ApplicationModel applicationModel) {
        Optional<ApplicationConfig> optional =
                applicationModel.getApplicationConfigManager().getApplication();
        return optional.map(ApplicationConfig::getExecutorManagementMode).orElse(EXECUTOR_MANAGEMENT_MODE_ISOLATION);
    }
}
