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
package org.apache.dubbo.registry.retry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.timer.Timeout;
import org.apache.dubbo.common.timer.Timer;
import org.apache.dubbo.common.timer.TimerTask;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.registry.support.FailbackRegistry;
import org.apache.dubbo.registry.support.RegistryDiagnostics;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;

import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_EXECUTE_RETRYING_TASK;
import static org.apache.dubbo.registry.Constants.DEFAULT_REGISTRY_RETRY_PERIOD;
import static org.apache.dubbo.registry.Constants.DEFAULT_REGISTRY_RETRY_TIMES;
import static org.apache.dubbo.registry.Constants.REGISTRY_RETRY_PERIOD_KEY;
import static org.apache.dubbo.registry.Constants.REGISTRY_RETRY_TIMES_KEY;

/**
 * 服务注册与发现中的任务。承接 {@link org.apache.dubbo.common.timer.TimerTask} 的约定。
 */
public abstract class AbstractRetryTask implements TimerTask {

    /** 记录 AbstractRetryTask 的运行日志。 */
    protected final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(getClass());

    /**
     * url for retry task
     */
    protected final URL url;

    /**
     * 注册中心。
     *
     * registry for this task
     */
    protected final FailbackRegistry registry;

    /**
     * retry period
     */
    private final long retryPeriod;

    /**
     * 重试次数。
     *
     * define the most retry times
     */
    private final int retryTimes;

    /**
     * 任务名称。
     *
     * task name for this task
     */
    private final String taskName;

    /**
     * times of retry.
     * retry task is execute in single thread so that the times is not need volatile.
     */
    private int times = 1;

    /** 由 {@link #cancel} 更新，{@link #isCancel} 读取。 */
    private volatile boolean cancel;

    /**
     * 构造时保存URL、注册中心、任务名称。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     * @param taskName 任务名称
     */
    AbstractRetryTask(URL url, FailbackRegistry registry, String taskName) {
        if (url == null || StringUtils.isBlank(taskName)) {
            throw new IllegalArgumentException();
        }
        this.url = url;
        this.registry = registry;
        this.taskName = taskName;
        this.cancel = false;
        this.retryPeriod = url.getParameter(REGISTRY_RETRY_PERIOD_KEY, DEFAULT_REGISTRY_RETRY_PERIOD);
        this.retryTimes = url.getParameter(REGISTRY_RETRY_TIMES_KEY, DEFAULT_REGISTRY_RETRY_TIMES);
    }

    /**
     * 将 {@code true} 保存到字段 {@code cancel}。
     */
    public void cancel() {
        cancel = true;
    }

    /**
     * 返回字段 {@code cancel}。
     *
     * @return 条件是否成立
     */
    public boolean isCancel() {
        return cancel;
    }

    /**
     * 超时时间为空时抛出 {@code IllegalArgumentException}。内部调用 {@link #isCancel}。
     *
     * @param timeout 超时时间
     */
    protected void reput(Timeout timeout, long tick) {
        if (timeout == null) {
            throw new IllegalArgumentException();
        }

        Timer timer = timeout.timer();
        if (timer.isStop() || timeout.isCancelled() || isCancel()) {
            return;
        }
        times++;
        RegistryDiagnostics.record(
                registry.getUrl(),
                url,
                "registry.retry",
                "scheduled",
                "REGISTRY_UNAVAILABLE",
                RpcDiagnostics.fields("operation", taskName, "attempt", times, "delayMillis", tick));
        timer.newTimeout(timeout.task(), tick, TimeUnit.MILLISECONDS);
    }

    /**
     * 内部调用 {@link #isCancel}。
     *
     * @param timeout 超时时间
     * @see org.apache.dubbo.common.timer.TimerTask#run
     */
    @Override
    public void run(Timeout timeout) throws Exception {
        if (timeout.isCancelled() || timeout.timer().isStop() || isCancel()) {
            // other thread cancel this timeout or stop the timer.
            return;
        }
        if (retryTimes > 0 && times > retryTimes) {
            RegistryDiagnostics.record(
                    registry.getUrl(),
                    url,
                    "registry.retry",
                    "failure",
                    "RETRY_EXHAUSTED",
                    RpcDiagnostics.fields("operation", taskName, "attempt", times, "retryLimit", retryTimes));
            // 1-13 - failed to execute the retrying task.

            logger.warn(
                    REGISTRY_EXECUTE_RETRYING_TASK,
                    "registry center offline",
                    "Check the registry server.",
                    "Final failed to execute task " + taskName + ", url: " + url + ", retry " + retryTimes + " times.");

            return;
        }
        if (logger.isInfoEnabled()) {
            logger.info(taskName + " : " + url);
        }
        try {
            if (!registry.isAvailable()) {
                throw new IllegalStateException("Registry is not available.");
            }
            doRetry(url, registry, timeout);
            RegistryDiagnostics.record(
                    registry.getUrl(),
                    url,
                    taskName.replace("retry ", "registry."),
                    "success",
                    "",
                    RpcDiagnostics.fields("remoteAccepted", true, "retryAttempt", times));
            RegistryDiagnostics.record(
                    registry.getUrl(),
                    url,
                    "registry.retry",
                    "success",
                    "",
                    RpcDiagnostics.fields("operation", taskName, "attempt", times));
        } catch (Throwable t) { // Ignore all the exceptions and wait for the next retry
            RegistryDiagnostics.record(
                    registry.getUrl(),
                    url,
                    "registry.retry",
                    "failure",
                    "REGISTRY_UNAVAILABLE",
                    RpcDiagnostics.fields(
                            "operation",
                            taskName,
                            "attempt",
                            times,
                            "exceptionType",
                            t.getClass().getName()));

            // 1-13 - failed to execute the retrying task.

            logger.warn(
                    REGISTRY_EXECUTE_RETRYING_TASK,
                    "registry center offline",
                    "Check the registry server.",
                    "Failed to execute task " + taskName + ", url: " + url + ", waiting for again, cause:"
                            + t.getMessage(),
                    t);

            // reput this task when catch exception.
            reput(timeout, retryPeriod);
        }
    }

    /**
     * 实现 {@code doRetry} 时以URL、注册中心为输入。
     *
     * @param url 本次操作使用的 URL
     * @param registry 注册中心
     * @param timeout 超时时间
     */
    protected abstract void doRetry(URL url, FailbackRegistry registry, Timeout timeout);
}
