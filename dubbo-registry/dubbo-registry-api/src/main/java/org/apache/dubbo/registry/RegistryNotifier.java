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
package org.apache.dubbo.registry;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.diagnostics.RegistryPushTrace;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.manager.FrameworkExecutorRepository;

import java.util.Collections;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_DELAY_EXECUTE_TIMES;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_FAILED_NOTIFY_EVENT;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.REGISTRY_FAILED_NOTIFY_EVENT;

/**
 * 保存服务注册与发现所需的{@code lastExecuteTime}、URL、{@code pending}。
 */
public abstract class RegistryNotifier {

    /** 记录 RegistryNotifier 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(RegistryNotifier.class);

    private volatile long lastExecuteTime;
    private final URL url;

    /** 由 {@link #notify} 更新的状态。 */
    private volatile PendingNotification pending;

    private long notificationId;

    /** 延迟时间。保存 {@link #getDelayTime} 返回的值。 */
    private long delayTime;

    // should delay notify or not
    /** 由 {@link #notify} 查询的{@code AtomicBoolean}。 */
    private final AtomicBoolean shouldDelay = new AtomicBoolean(false);
    // for the first 10 notification will be notified immediately
    /** 在 {@link #notify} 中通过 {@code incrementAndGet} 访问的 {@code AtomicInteger}。 */
    private final AtomicInteger executeTime = new AtomicInteger(0);

    /** 在 {@link #notify} 中通过 {@code isShutdown} 访问的 {@code ScheduledExecutorService}。 */
    private ScheduledExecutorService scheduler;

    /**
     * 沿用本类的构造流程，以 {@code registryUrl, delayTime, null} 作为委托参数。
     *
     * @param registryUrl 注册中心URL
     * @param delayTime 延迟时间
     */
    public RegistryNotifier(URL registryUrl, long delayTime) {
        this(registryUrl, delayTime, null);
    }

    /**
     * 构造时保存URL、延迟时间。
     *
     * @param registryUrl 注册中心URL
     * @param delayTime 延迟时间
     */
    public RegistryNotifier(URL registryUrl, long delayTime, ScheduledExecutorService scheduler) {
        this.url = registryUrl;
        this.delayTime = delayTime;
        if (scheduler == null) {
            this.scheduler = registryUrl
                    .getOrDefaultFrameworkModel()
                    .getBeanFactory()
                    .getBean(FrameworkExecutorRepository.class)
                    .getRegistryNotificationExecutor();
        } else {
            this.scheduler = scheduler;
        }
    }

    /**
     * 内部调用 {@link #clear}。
     *
     * @param rawAddresses 原始内容地址集合
     */
    public synchronized void notify(Object rawAddresses) {
        long notifyTime = System.currentTimeMillis();
        long delta = (notifyTime - lastExecuteTime) - delayTime;

        // more than 10 calls && next execute time is in the future
        boolean delay = shouldDelay.get() && delta < 0;
        // when the scheduler is shutdown, no notification is sent
        if (scheduler.isShutdown()) {
            if (logger.isWarnEnabled()) {
                logger.warn(
                        COMMON_FAILED_NOTIFY_EVENT,
                        "",
                        "",
                        "Notification scheduler is off, no notifications are sent. Registry URL:  " + url);
            }
            return;
        }

        long requestedDelay = delay ? -delta : 0;
        PendingNotification current =
                new PendingNotification(++notificationId, rawAddresses, System.nanoTime(), requestedDelay);
        pending = current;
        NotificationTask task = new NotificationTask(this, current.id);
        try {
            if (delay) {
                scheduler.schedule(task, requestedDelay, TimeUnit.MILLISECONDS);
            } else {
                // check if more than 10 calls
                if (!shouldDelay.get() && executeTime.incrementAndGet() > DEFAULT_DELAY_EXECUTE_TIMES) {
                    shouldDelay.set(true);
                }
                scheduler.submit(task);
            }
        } catch (RuntimeException e) {
            clear(current);
            throw e;
        }
    }

    private synchronized void clear(PendingNotification notification) {
        if (pending == notification) {
            pending = null;
        }
    }

    /**
     * 读取延迟时间。
     *
     * @return 延迟时间
     */
    public long getDelayTime() {
        return delayTime;
    }

    /**
     * 实现 {@code doNotify} 时以原始内容地址集合为输入。
     *
     * notification of instance addresses (aka providers).
     *
     * @param rawAddresses data.
     */
    protected abstract void doNotify(Object rawAddresses);

    /**
     * 保存服务注册与发现所需的标识、地址集合、{@code queuedAtNanos}。
     */
    private static final class PendingNotification {
        /** 标识。 */
        private final long id;

        /** 地址集合。 */
        private final Object addresses;

        private final long queuedAtNanos;
        private final long requestedDelayMillis;

        /** 跟踪。 */
        private final RegistryPushTrace trace;

        /**
         * 构造时保存标识、地址集合、{@code queuedAtNanos}。
         *
         * @param id 标识
         * @param addresses 地址集合
         */
        private PendingNotification(long id, Object addresses, long queuedAtNanos, long requestedDelayMillis) {
            this.id = id;
            this.addresses = addresses;
            this.queuedAtNanos = queuedAtNanos;
            this.requestedDelayMillis = requestedDelayMillis;
            this.trace = RegistryPushTrace.current();
        }
    }

    /**
     * 服务注册与发现中的任务。内部持有 {@code listener}。
     */
    public static class NotificationTask implements Runnable {
        /** 监听器。 */
        private final RegistryNotifier listener;

        private final long notificationId;

        /**
         * 构造时保存监听器、{@code notificationId}。
         *
         * @param listener 监听器
         */
        public NotificationTask(RegistryNotifier listener, long notificationId) {
            this.listener = listener;
            this.notificationId = notificationId;
        }

        /**
         * 执行期间清空 {@code listener}。
         */
        @Override
        public void run() {
            PendingNotification notification = listener.pending;
            if (notification == null || notification.id != notificationId) {
                if (logger.isDebugEnabled()) {
                    logger.debug("Registry notification {} was superseded", notificationId);
                }
                return;
            }
            long started = System.nanoTime();
            boolean success = false;
            try {
                if (notification.trace != null) {
                    notification.trace.record(
                            "notification.dispatch",
                            "pending",
                            "",
                            Collections.singletonMap(
                                    "queueMicros",
                                    TimeUnit.NANOSECONDS.toMicros(started - notification.queuedAtNanos)));
                }
                RegistryPushTrace.run(notification.trace, () -> listener.doNotify(notification.addresses));
                listener.lastExecuteTime = System.currentTimeMillis();
                success = true;
            } catch (Throwable t) {
                logger.error(REGISTRY_FAILED_NOTIFY_EVENT, "", "", "Error occurred when notify directory. ", t);
            } finally {
                listener.clear(notification);
                if (notification.trace != null) {
                    notification.trace.record(
                            "notification.complete",
                            success ? "success" : "failure",
                            success ? "" : "NOTIFICATION_FAILED",
                            Collections.emptyMap());
                }
                if (logger.isDebugEnabled()) {
                    logger.debug(
                            "Registry notification {} at {} completed. Queue wait={} ms, scheduled delay={} ms, "
                                    + "refresh={} ms, success={}",
                            notificationId,
                            listener.url.getAddress(),
                            TimeUnit.NANOSECONDS.toMillis(started - notification.queuedAtNanos),
                            notification.requestedDelayMillis,
                            TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started),
                            success);
                }
            }
        }
    }
}
