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
package org.apache.dubbo.test.check.registrycenter.context;

import org.apache.dubbo.common.threadlocal.NamedInternalThreadFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.apache.commons.exec.ExecuteWatchdog;

/**
 * 服务注册与发现中的 {@code ZookeeperWindowsContext}。
 * 承接 {@link org.apache.dubbo.test.check.registrycenter.context.ZookeeperContext} 的约定。
 *
 * The global context for zookeeper on Windows OS.
 */
public class ZookeeperWindowsContext extends ZookeeperContext {

    /**
     * The default executor service to manage the lifecycle of zookeeper.
     */
    private final ExecutorService DEFAULT_EXECUTOR_SERVICE = new ThreadPoolExecutor(
            2,
            2,
            0,
            TimeUnit.MILLISECONDS,
            new SynchronousQueue<>(),
            new NamedInternalThreadFactory("mocked-zookeeper", true),
            new ThreadPoolExecutor.AbortPolicy());

    /**
     * Define the default {@link ExecuteWatchdog} for terminating all registered zookeeper processes.
     */
    private final ExecuteWatchdog WATCHDOG = new ExecuteWatchdog(ExecuteWatchdog.INFINITE_TIMEOUT);

    /**
     * 由 {@link #getWatchdog} 更新的状态。
     *
     * Set it to TRUE when using WatchDog.
     */
    private boolean usedWatchDog = false;

    /**
     * {@code processIds}的索引，映射类型为 {@code Map<Integer, Integer>}。
     *
     * The map to store the pair of clientPort and PID.
     */
    private Map<Integer, Integer> processIds = new HashMap<>();

    /**
     * 将处理委托给下层对象。具体调用 {@code this.processIds.put(clientPort, pid)}。
     *
     * Register the process id of zookeeper.
     *
     * @param clientPort the client port of zookeeper.
     * @param pid        the process id of zookeeper instance.
     */
    public void register(int clientPort, int pid) {
        this.processIds.put(clientPort, pid);
    }

    /**
     * 结果取自 {@code this.processIds.get(clientPort)}。
     *
     * Returns the pid of zookeeper instance with the given client port.
     *
     * @param clientPort the client port of zookeeper instance.
     * @return the pid of zookeeper instance.
     */
    public Integer getPid(int clientPort) {
        return this.processIds.get(clientPort);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.processIds.remove(clientPort)}。
     *
     * Remove the registered pid with the given client port.
     * @param clientPort the client port of zookeeper instance.
     */
    public void removePid(int clientPort) {
        this.processIds.remove(clientPort);
    }

    /**
     * 读取默认执行器服务。
     *
     * Returns the default executor service to manage the lifecycle of zookeeper.
     *
     * @return 线程池
     */
    public ExecutorService getExecutorService() {
        return DEFAULT_EXECUTOR_SERVICE;
    }

    /**
     * 将 {@code true} 保存到字段 {@code usedWatchDog}。
     *
     * Returns the {@link ExecuteWatchdog}.
     */
    public ExecuteWatchdog getWatchdog() {
        usedWatchDog = true;
        return WATCHDOG;
    }

    /**
     * 执行期间清空 {@code this.processIds}。
     *
     * Destroy all registered resources.
     */
    public void destroy() {
        this.processIds.clear();
        // check WatchDog used flag to avoid hanging at destroyProcess when WatchDog is not used.
        if (usedWatchDog) {
            this.WATCHDOG.destroyProcess();
        }
        try {
            DEFAULT_EXECUTOR_SERVICE.shutdownNow();
        } catch (SecurityException | NullPointerException ex) {
            return;
        }
        try {
            DEFAULT_EXECUTOR_SERVICE.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }
}
