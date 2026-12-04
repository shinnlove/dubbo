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

import org.apache.dubbo.common.config.ConfigurationUtils;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.Disposable;
import org.apache.dubbo.common.threadlocal.NamedInternalThreadFactory;
import org.apache.dubbo.common.utils.NamedThreadFactory;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_SERVER_SHUTDOWN_TIMEOUT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_UNEXPECTED_EXECUTORS_SHUTDOWN;

/**
 * 线程池与任务调度中的 {@code FrameworkExecutorRepository}。
 * 承接 {@link org.apache.dubbo.common.resource.Disposable} 的约定。
 */
public class FrameworkExecutorRepository implements Disposable {
    /** 记录 FrameworkExecutorRepository 的运行日志。 */
    private static final ErrorTypeAwareLogger logger =
            LoggerFactory.getErrorTypeAwareLogger(FrameworkExecutorRepository.class);

    /** 共享执行器。保存 {@link #getSharedExecutor} 返回的值。 */
    private final ExecutorService sharedExecutor;

    /** 共享定时调度执行器。保存 {@link #getSharedScheduledExecutor} 返回的值。 */
    private final ScheduledExecutorService sharedScheduledExecutor;

    /** 在 构造函数 中通过 {@code addItem} 访问的 {@code Ring}。 */
    private final Ring<ScheduledExecutorService> scheduledExecutors = new Ring<>();

    /** 保存 {@link #getConnectivityScheduledExecutor} 返回的值。 */
    private final ScheduledExecutorService connectivityScheduledExecutor;

    /** 保存 {@link #getCacheRefreshingScheduledExecutor} 返回的值。 */
    private final ScheduledExecutorService cacheRefreshingScheduledExecutor;

    /** 保存 {@link #getMappingRefreshingExecutor} 返回的值。 */
    private final ExecutorService mappingRefreshingExecutor;

    /** 在 构造函数 中通过 {@code addItem} 访问的 {@code Ring}。 */
    public final Ring<ScheduledExecutorService> registryNotificationExecutorRing = new Ring<>();

    /** 在 构造函数 中通过 {@code addItem} 访问的 {@code Ring}。 */
    private final Ring<ScheduledExecutorService> serviceDiscoveryAddressNotificationExecutorRing = new Ring<>();

    /** 元数据重试执行器。保存 {@link #getMetadataRetryExecutor} 返回的值。 */
    private final ScheduledExecutorService metadataRetryExecutor;

    /** 池路由器执行器。保存 {@link #getPoolRouterExecutor} 返回的值。 */
    private final ExecutorService poolRouterExecutor;

    /** 在 构造函数 中通过 {@code addItem} 访问的 {@code Ring}。 */
    private final Ring<ExecutorService> executorServiceRing = new Ring<>();

    /** 内部服务执行器。保存 {@link #getInternalServiceExecutor} 返回的值。 */
    private final ExecutorService internalServiceExecutor;

    /**
     * 初始化 {@code FrameworkExecutorRepository}。
     * 相关处理委托给 {@code scheduledExecutors.addItem}。
     */
    public FrameworkExecutorRepository() {
        sharedExecutor = Executors.newCachedThreadPool(new NamedThreadFactory("Dubbo-framework-shared-handler", true));
        sharedScheduledExecutor =
                Executors.newScheduledThreadPool(8, new NamedThreadFactory("Dubbo-framework-shared-scheduler", true));

        int availableProcessors = Runtime.getRuntime().availableProcessors();
        for (int i = 0; i < availableProcessors; i++) {
            ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(
                    new NamedThreadFactory("Dubbo-framework-scheduler-" + i, true));
            scheduledExecutors.addItem(scheduler);

            executorServiceRing.addItem(new ThreadPoolExecutor(
                    1,
                    1,
                    0L,
                    TimeUnit.MILLISECONDS,
                    new LinkedBlockingQueue<>(1024),
                    new NamedInternalThreadFactory("Dubbo-framework-state-router-loop-" + i, true),
                    new ThreadPoolExecutor.AbortPolicy()));
        }

        connectivityScheduledExecutor = Executors.newScheduledThreadPool(
                availableProcessors, new NamedThreadFactory("Dubbo-framework-connectivity-scheduler", true));
        cacheRefreshingScheduledExecutor = Executors.newSingleThreadScheduledExecutor(
                new NamedThreadFactory("Dubbo-framework-cache-refreshing-scheduler", true));
        mappingRefreshingExecutor = Executors.newFixedThreadPool(
                availableProcessors, new NamedThreadFactory("Dubbo-framework-mapping-refreshing-scheduler", true));
        poolRouterExecutor = new ThreadPoolExecutor(
                1,
                10,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(1024),
                new NamedInternalThreadFactory("Dubbo-framework-state-router-pool-router", true),
                new ThreadPoolExecutor.AbortPolicy());

        for (int i = 0; i < availableProcessors; i++) {
            ScheduledExecutorService serviceDiscoveryAddressNotificationExecutor =
                    Executors.newSingleThreadScheduledExecutor(
                            new NamedThreadFactory("Dubbo-framework-SD-address-refresh-" + i));
            ScheduledExecutorService registryNotificationExecutor = Executors.newSingleThreadScheduledExecutor(
                    new NamedThreadFactory("Dubbo-framework-registry-notification-" + i));

            serviceDiscoveryAddressNotificationExecutorRing.addItem(serviceDiscoveryAddressNotificationExecutor);
            registryNotificationExecutorRing.addItem(registryNotificationExecutor);
        }

        metadataRetryExecutor =
                Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("Dubbo-framework-metadata-retry"));
        internalServiceExecutor = new ThreadPoolExecutor(
                0,
                100,
                60L,
                TimeUnit.SECONDS,
                new SynchronousQueue<>(),
                new NamedInternalThreadFactory("Dubbo-internal-service", true),
                new ThreadPoolExecutor.AbortPolicy());
    }

    /**
     * 结果取自 {@code scheduledExecutors.pollItem()}。
     *
     * Returns a scheduler from the scheduler list, call this method whenever you need a scheduler for a cron job.
     * If your cron cannot burden the possible schedule delay caused by sharing the same scheduler, please consider define a dedicated one.
     *
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService nextScheduledExecutor() {
        return scheduledExecutors.pollItem();
    }

    /**
     * 结果取自 {@code executorServiceRing.pollItem()}。
     */
    public ExecutorService nextExecutorExecutor() {
        return executorServiceRing.pollItem();
    }

    /**
     * 结果取自 {@code registryNotificationExecutorRing.pollItem()}。
     *
     * Scheduled executor handle registry notification.
     *
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService getRegistryNotificationExecutor() {
        return registryNotificationExecutorRing.pollItem();
    }

    /**
     * 结果取自 {@code serviceDiscoveryAddressNotificationExecutorRing.pollItem()}。
     */
    public ScheduledExecutorService getServiceDiscoveryAddressNotificationExecutor() {
        return serviceDiscoveryAddressNotificationExecutorRing.pollItem();
    }

    /**
     * 读取元数据重试执行器。
     *
     * @return 元数据重试执行器
     */
    public ScheduledExecutorService getMetadataRetryExecutor() {
        return metadataRetryExecutor;
    }

    /**
     * 读取内部服务执行器。
     *
     * @return 内部服务执行器
     */
    public ExecutorService getInternalServiceExecutor() {
        return internalServiceExecutor;
    }

    /**
     * 读取共享执行器。
     *
     * Get the default shared thread pool.
     *
     * @return ExecutorService
     */
    public ExecutorService getSharedExecutor() {
        return sharedExecutor;
    }

    /**
     * 读取共享定时调度执行器。
     *
     * Get the shared schedule executor
     *
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService getSharedScheduledExecutor() {
        return sharedScheduledExecutor;
    }

    /**
     * 读取池路由器执行器。
     *
     * @return 池路由器执行器
     */
    public ExecutorService getPoolRouterExecutor() {
        return poolRouterExecutor;
    }

    /**
     * 返回字段 {@code connectivityScheduledExecutor}。
     *
     * Scheduled executor handle connectivity check task
     *
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService getConnectivityScheduledExecutor() {
        return connectivityScheduledExecutor;
    }

    /**
     * 返回字段 {@code cacheRefreshingScheduledExecutor}。
     *
     * Scheduler used to refresh file based caches from memory to disk.
     *
     * @return ScheduledExecutorService
     */
    public ScheduledExecutorService getCacheRefreshingScheduledExecutor() {
        return cacheRefreshingScheduledExecutor;
    }

    /**
     * 返回字段 {@code mappingRefreshingExecutor}。
     *
     * Executor used to run async mapping tasks
     *
     * @return ExecutorService
     */
    public ExecutorService getMappingRefreshingExecutor() {
        return mappingRefreshingExecutor;
    }

    /**
     * 内部调用 {@link #shutdownExecutorService}。
     *
     * @see org.apache.dubbo.common.resource.Disposable#destroy
     */
    @Override
    public void destroy() {
        logger.info("destroying framework executor repository ..");
        shutdownExecutorService(poolRouterExecutor, "poolRouterExecutor");
        shutdownExecutorService(metadataRetryExecutor, "metadataRetryExecutor");
        shutdownExecutorService(internalServiceExecutor, "internalServiceExecutor");

        // scheduledExecutors
        shutdownExecutorServices(scheduledExecutors.listItems(), "scheduledExecutors");

        // executorServiceRing
        shutdownExecutorServices(executorServiceRing.listItems(), "executorServiceRing");

        // connectivityScheduledExecutor
        shutdownExecutorService(connectivityScheduledExecutor, "connectivityScheduledExecutor");
        shutdownExecutorService(cacheRefreshingScheduledExecutor, "cacheRefreshingScheduledExecutor");

        // shutdown share executor
        shutdownExecutorService(sharedExecutor, "sharedExecutor");
        shutdownExecutorService(sharedScheduledExecutor, "sharedScheduledExecutor");

        // serviceDiscoveryAddressNotificationExecutorRing
        shutdownExecutorServices(
                serviceDiscoveryAddressNotificationExecutorRing.listItems(),
                "serviceDiscoveryAddressNotificationExecutorRing");

        // registryNotificationExecutorRing
        shutdownExecutorServices(registryNotificationExecutorRing.listItems(), "registryNotificationExecutorRing");

        // mappingRefreshingExecutor
        shutdownExecutorService(mappingRefreshingExecutor, "mappingRefreshingExecutor");
    }

    /**
     * 内部调用 {@link #shutdownExecutorService}。
     *
     * @param executorServices 执行器服务集合
     * @param msg 消息
     */
    private void shutdownExecutorServices(List<? extends ExecutorService> executorServices, String msg) {
        for (ExecutorService executorService : executorServices) {
            shutdownExecutorService(executorService, msg);
        }
    }

    /**
     * 相关处理委托给 {@code executorService.shutdownNow}。
     *
     * @param executorService 线程池
     * @param name 名称
     */
    private void shutdownExecutorService(ExecutorService executorService, String name) {
        try {
            executorService.shutdownNow();
            if (!executorService.awaitTermination(
                    ConfigurationUtils.reCalShutdownTime(DEFAULT_SERVER_SHUTDOWN_TIMEOUT), TimeUnit.MILLISECONDS)) {
                logger.warn(
                        COMMON_UNEXPECTED_EXECUTORS_SHUTDOWN,
                        "",
                        "",
                        "Wait global executor service terminated timeout.");
            }
        } catch (Exception e) {
            String msg = "shutdown executor service [" + name + "] failed: ";
            logger.warn(COMMON_UNEXPECTED_EXECUTORS_SHUTDOWN, "", "", msg + e.getMessage(), e);
        }
    }
}
