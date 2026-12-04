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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.GlobalResourceInitializer;
import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.timer.Timeout;
import org.apache.dubbo.common.timer.Timer;
import org.apache.dubbo.common.timer.TimerTask;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_STREAM_LISTENER;

/**
 * Triple 协议调用中的 {@code DeadlineFuture}。承接 {@code CompletableFuture} 的约定。
 */
public class DeadlineFuture extends CompletableFuture<AppResponse> {

    /** 记录 DeadlineFuture 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER = LoggerFactory.getErrorTypeAwareLogger(DeadlineFuture.class);

    /** 服务名。 */
    private final String serviceName;

    /** 方法名。 */
    private final String methodName;

    /** 地址。 */
    private final String address;

    /** 超时时间。 */
    private final int timeout;

    /** 启动。 */
    private final long start = System.currentTimeMillis();

    private final long startNanos = System.nanoTime();

    /** 由 {@link #setDiagnosticSpan} 更新的状态。 */
    private volatile DiagnosticSpan diagnosticSpan;

    /** 超时时间监听器集合。保存 {@link #getTimeoutListeners} 返回的值。 */
    private final List<Runnable> timeoutListeners = new CopyOnWriteArrayList<>();

    /** 由 {@link #doReceived} 原子更新的{@code AtomicBoolean}。 */
    private final AtomicBoolean completionStarted = new AtomicBoolean();

    private volatile boolean cancelledOrTimedOut;

    /** 超时时间任务。 */
    private final Timeout timeoutTask;

    /** 执行器。由 {@link #setExecutor} 更新，{@link #getExecutor} 读取。 */
    private ExecutorService executor;

    private static final GlobalResourceInitializer<Timer> TIME_OUT_TIMER = new GlobalResourceInitializer<>(
            () -> new HashedWheelTimer(new NamedThreadFactory("dubbo-future-timeout", true), 30, TimeUnit.MILLISECONDS),
            DeadlineFuture::destroy);

    /**
     * 构造时保存服务名、方法名、地址。
     *
     * @param serviceName 服务名
     * @param methodName 方法名
     * @param address 地址
     * @param timeout 超时时间
     * @param executor 执行器
     */
    private DeadlineFuture(
            String serviceName, String methodName, String address, int timeout, ExecutorService executor) {
        this.serviceName = serviceName;
        this.methodName = methodName;
        this.address = address;
        this.timeout = timeout;
        this.executor = executor;
        TimeoutCheckTask timeoutCheckTask = new TimeoutCheckTask();
        this.timeoutTask = TIME_OUT_TIMER.get().newTimeout(timeoutCheckTask, timeout, TimeUnit.MILLISECONDS);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code TIME_OUT_TIMER.remove(Timer::stop)}。
     */
    public static void destroy() {
        TIME_OUT_TIMER.remove(Timer::stop);
    }

    /**
     * 新建并返回 {@code DeadlineFuture}。
     *
     * init a DeadlineFuture 1.init a DeadlineFuture 2.timeout check
     *
     * @param timeout timeout in Mills
     * @return a new DeadlineFuture
     * @param serviceName 服务名
     * @param methodName 方法名
     * @param address 地址
     * @param executor 执行器
     */
    public static DeadlineFuture newFuture(
            String serviceName, String methodName, String address, int timeout, ExecutorService executor) {
        return new DeadlineFuture(serviceName, methodName, address, timeout, executor);
    }

    /**
     * 其中读取执行器的步骤交给 {@link #getExecutor}。
     *
     * @param status 状态
     * @param appResponse 应用响应
     */
    public void received(TriRpcStatus status, AppResponse appResponse) {
        DiagnosticSpan.observe(
                diagnosticSpan,
                isDone() ? "transport.lateResponse" : "transport.received",
                isDone() ? "failure" : "success",
                isDone() ? "LATE_RESPONSE" : "",
                RpcDiagnostics.fields(
                        "protocol",
                        "tri",
                        "elapsedMillis",
                        TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos)));
        if (!timeoutTask.isCancelled()) {
            timeoutTask.cancel();
        }
        ExecutorService callback = getExecutor();
        if (callback != null && !callback.isShutdown()) {
            try {
                callback.execute(() -> doReceived(status, appResponse));
            } catch (RejectedExecutionException error) {
                doReceived(status, appResponse);
            }
        } else {
            doReceived(status, appResponse);
        }
    }

    /**
     * 添加超时时间监听器。通过 {@code timeoutListeners} 追加条目。
     */
    public void addTimeoutListener(Runnable runnable) {
        AtomicBoolean invoked = new AtomicBoolean();
        Runnable once = () -> {
            if (invoked.compareAndSet(false, true)) {
                runnable.run();
            }
        };
        timeoutListeners.add(once);
        if (cancelledOrTimedOut) {
            once.run();
        }
    }

    /**
     * 将 {@code span} 保存到字段 {@code diagnosticSpan}。
     *
     * @param span 跨度
     */
    public void setDiagnosticSpan(DiagnosticSpan span) {
        diagnosticSpan = span;
    }

    /**
     * 读取超时时间监听器集合。
     *
     * @return 超时时间监听器集合
     */
    public List<Runnable> getTimeoutListeners() {
        return timeoutListeners;
    }

    /**
     * 读取执行器。
     *
     * @return 执行器
     */
    public ExecutorService getExecutor() {
        return executor;
    }

    /**
     * 设置执行器。
     *
     * @param executor 执行器
     */
    public void setExecutor(ExecutorService executor) {
        this.executor = executor;
    }

    /**
     * 内部调用 {@link #doReceived}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        if (!isDone()) {
            DiagnosticSpan.observe(
                    diagnosticSpan,
                    "transport.cancel",
                    "failure",
                    "CANCELLED",
                    RpcDiagnostics.fields("protocol", "tri"));
        }
        timeoutTask.cancel();
        doReceived(TriRpcStatus.CANCELLED, new AppResponse(TriRpcStatus.CANCELLED.asException()));
        return true;
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.cancel(true)}。
     */
    public void cancel() {
        this.cancel(true);
    }

    /**
     * {@code isDone() || !completionStarted.compareAndSet(false, true)} 成立时直接结束处理。
     * 通过 {@code this} 完成等待结果。
     *
     * @param status 状态
     * @param appResponse 应用响应
     */
    private void doReceived(TriRpcStatus status, AppResponse appResponse) {
        if (isDone() || !completionStarted.compareAndSet(false, true)) {
            return;
        }
        cancelledOrTimedOut =
                status.code == TriRpcStatus.Code.DEADLINE_EXCEEDED || status.code == TriRpcStatus.Code.CANCELLED;
        if (cancelledOrTimedOut) {
            for (Runnable listener : timeoutListeners) {
                try {
                    listener.run();
                } catch (Throwable error) {
                    LOGGER.warn(PROTOCOL_STREAM_LISTENER, "", "", "Failed to cancel an expired Triple call", error);
                }
            }
        }
        // Still needs to be discussed here, but for now, that's it
        // Remove the judgment of status is ok,
        // because the completelyExceptionally method will lead to the onError method in the filter,
        // but there are also exceptions in the onResponse in the filter,which is a bit confusing.
        // We recommend only handling onResponse in which onError is called for handling
        this.complete(appResponse);
    }

    /**
     * 读取超时时间消息。相关处理委托给 {@code TimeUnit.NANOSECONDS.toMillis}。
     *
     * @return 超时时间消息
     */
    private String getTimeoutMessage(long timerFiredNanos) {
        long nowTimestamp = System.currentTimeMillis();
        long timerElapsed = TimeUnit.NANOSECONDS.toMillis(timerFiredNanos - startNanos);
        long callbackWait = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - timerFiredNanos);
        return "Waiting for response timeout (client observed) by scan timer. start time: "
                + (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(start)))
                + ", end time: " + (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(nowTimestamp)))
                + ", timeout: " + timeout + " ms, timer elapsed: " + timerElapsed + " ms, timeout callback wait: "
                + callbackWait + " ms, service: " + serviceName
                + ", method: " + methodName;
    }

    /**
     * Triple 协议调用中的任务。承接 {@link org.apache.dubbo.common.timer.TimerTask} 的约定。
     */
    private class TimeoutCheckTask implements TimerTask {

        /**
         * {@code DeadlineFuture.this.isDone()} 成立时直接结束处理。
         * 其中通知超时时间的步骤交给 {@link #notifyTimeout}。
         *
         * @param timeout 超时时间
         * @see org.apache.dubbo.common.timer.TimerTask#run
         */
        @Override
        public void run(Timeout timeout) {
            long timerFiredNanos = System.nanoTime();
            if (DeadlineFuture.this.isDone()) {
                return;
            }

            ExecutorService executor = getExecutor();
            if (executor != null && !executor.isShutdown()) {
                try {
                    executor.execute(() -> notifyTimeout(timerFiredNanos));
                } catch (RejectedExecutionException error) {
                    notifyTimeout(timerFiredNanos);
                }
            } else {
                notifyTimeout(timerFiredNanos);
            }
        }

        /**
         * 通知超时时间。相关处理委托给 {@code timeoutResponse.setException}。
         */
        private void notifyTimeout(long timerFiredNanos) {
            if (!DeadlineFuture.this.isDone()) {
                long now = System.nanoTime();
                DiagnosticSpan.observe(
                        diagnosticSpan,
                        "transport.timeout",
                        "failure",
                        "TIMEOUT",
                        RpcDiagnostics.fields(
                                "protocol",
                                "tri",
                                "timeoutMillis",
                                DeadlineFuture.this.timeout,
                                "elapsedMillis",
                                TimeUnit.NANOSECONDS.toMillis(now - startNanos),
                                "timerElapsedMillis",
                                TimeUnit.NANOSECONDS.toMillis(timerFiredNanos - startNanos),
                                "callbackWaitMillis",
                                TimeUnit.NANOSECONDS.toMillis(now - timerFiredNanos),
                                "serverExecutionObserved",
                                false));
            }
            final TriRpcStatus status =
                    TriRpcStatus.DEADLINE_EXCEEDED.withDescription(getTimeoutMessage(timerFiredNanos));
            AppResponse timeoutResponse = new AppResponse();
            timeoutResponse.setException(status.asException());
            DeadlineFuture.this.doReceived(status, timeoutResponse);
        }
    }
}
