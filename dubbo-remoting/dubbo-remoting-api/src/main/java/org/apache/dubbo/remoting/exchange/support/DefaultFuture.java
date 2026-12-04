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
package org.apache.dubbo.remoting.exchange.support;

import org.apache.dubbo.common.diagnostics.DiagnosticSpan;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.resource.GlobalResourceInitializer;
import org.apache.dubbo.common.serialize.SerializationException;
import org.apache.dubbo.common.threadpool.ThreadlessExecutor;
import org.apache.dubbo.common.timer.HashedWheelTimer;
import org.apache.dubbo.common.timer.Timeout;
import org.apache.dubbo.common.timer.Timer;
import org.apache.dubbo.common.timer.TimerTask;
import org.apache.dubbo.common.utils.NamedThreadFactory;
import org.apache.dubbo.remoting.Channel;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.TimeoutException;
import org.apache.dubbo.remoting.exchange.Request;
import org.apache.dubbo.remoting.exchange.Response;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_TIMEOUT;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_TIMEOUT_SERVER;

/**
 * 消费者进程中一个请求的等待项。FUTURES 以 Request.id 关联应答，响应到达、超时和通道失效都可能结束这次等待。
 *
 * DefaultFuture.
 */
public class DefaultFuture extends CompletableFuture<Object> {

    /** 记录 DefaultFuture 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(DefaultFuture.class);

    /**
     * 由请求 ID 找到所属通道，断连时用于识别仍在等待应答的请求。
     *
     * in-flight channels
     */
    private static final Map<Long, Channel> CHANNELS = new ConcurrentHashMap<>();

    /**
     * 请求 ID 到待完成 Future 的进程内索引。响应、超时和取消在这份索引上协调。
     *
     * in-flight requests
     */
    private static final Map<Long, DefaultFuture> FUTURES = new ConcurrentHashMap<>();

    private static final GlobalResourceInitializer<Timer> TIME_OUT_TIMER = new GlobalResourceInitializer<>(
            () -> new HashedWheelTimer(new NamedThreadFactory("dubbo-future-timeout", true), 30, TimeUnit.MILLISECONDS),
            DefaultFuture::destroy);

    // invoke id.
    /** 标识。保存 {@link #getId} 返回的值。 */
    private final Long id;

    /** 通道。保存 {@link #getChannel} 返回的值。 */
    private final Channel channel;

    /** 请求。保存 {@link #getRequest} 返回的值。 */
    private final Request request;

    /** 超时时间。保存 {@link #getTimeout} 返回的值。 */
    private final int timeout;

    /** 启动。 */
    private final long start = System.currentTimeMillis();

    private final long startNanos = System.nanoTime();

    /** 由 {@link #doSent} 更新的状态。 */
    private volatile long sent;

    /** 由 {@link #doSent} 更新的状态。 */
    private volatile long sentNanos;

    /** 由 {@code cancel} 更新的状态。 */
    private volatile boolean cancelledByCaller;

    private static final Map<Long, RecentRequest> RECENT_FAILURES = new LinkedHashMap<>();
    private static boolean recentPurgeScheduled;
    private static long recentGeneration;

    /** 当前等待项的超时任务句柄，正常应答先到时可取消它。 */
    private Timeout timeoutCheckTask;

    /** 执行器。由 {@link #setExecutor} 更新，{@link #getExecutor} 读取。 */
    private ExecutorService executor;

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
     * 构造时保存通道、请求。
     *
     * @param channel 通道
     * @param request 请求
     * @param timeout 超时时间
     */
    private DefaultFuture(Channel channel, Request request, int timeout) {
        this.channel = channel;
        this.request = request;
        this.id = request.getId();
        this.timeout = timeout > 0 ? timeout : channel.getUrl().getPositiveParameter(TIMEOUT_KEY, DEFAULT_TIMEOUT);
        // put into waiting map.
        FUTURES.put(id, this);
        CHANNELS.put(id, channel);
        observe("transport.wait", "pending", "", false);
    }

    /**
     * 相关处理委托给 {@code future.getId}。
     *
     * check time out of the future
     *
     * @param future 异步结果
     */
    private static void timeoutCheck(DefaultFuture future) {
        TimeoutCheckTask task = new TimeoutCheckTask(future.getId());
        future.timeoutCheckTask = TIME_OUT_TIMER.get().newTimeout(task, future.getTimeout(), TimeUnit.MILLISECONDS);
    }

    /**
     * 通过 {@code TIME_OUT_TIMER} 移除相应条目。
     */
    public static void destroy() {
        TIME_OUT_TIMER.remove(Timer::stop);
        FUTURES.clear();
        synchronized (RECENT_FAILURES) {
            RECENT_FAILURES.clear();
            recentPurgeScheduled = false;
            recentGeneration++;
        }
        CHANNELS.clear();
    }

    /**
     * 在发包前建立请求与 Future 的对应关系，配置回调执行器并安排超时检测。
     *
     * init a DefaultFuture
     * 1.init a DefaultFuture
     * 2.timeout check
     *
     * @param channel channel
     * @param request the request
     * @param timeout timeout
     * @return a new DefaultFuture
     * @param executor 执行器
     */
    public static DefaultFuture newFuture(Channel channel, Request request, int timeout, ExecutorService executor) {
        final DefaultFuture future = new DefaultFuture(channel, request, timeout);
        future.setExecutor(executor);
        // timeout check
        timeoutCheck(future);
        return future;
    }

    /**
     * 读取异步结果。结果取自 {@code FUTURES.get(id)}。
     *
     * @param id 标识
     * @return 异步结果
     */
    public static DefaultFuture getFuture(long id) {
        return FUTURES.get(id);
    }

    /**
     * 检查当前对象是否包含异步结果。判定条件为 {@code CHANNELS.containsValue(channel)}。
     *
     * @param channel 通道
     * @return 条件是否成立
     */
    public static boolean hasFuture(Channel channel) {
        return CHANNELS.containsValue(channel);
    }

    /**
     * 相关处理委托给 {@code request.getId}。
     *
     * @param channel 通道
     * @param request 请求
     */
    public static void sent(Channel channel, Request request) {
        DefaultFuture future = FUTURES.get(request.getId());
        if (future != null) {
            future.doSent();
        }
    }

    /**
     * 关闭通道。其中读取异步结果的步骤交给 {@link #getFuture}。
     *
     * close a channel when a channel is inactive
     * directly return the unfinished requests.
     *
     * @param channel channel to close
     * @param timeout 超时时间
     */
    public static void closeChannel(Channel channel, long timeout) {
        long deadline = timeout > 0 ? System.currentTimeMillis() + timeout : 0;
        for (Map.Entry<Long, Channel> entry : CHANNELS.entrySet()) {
            if (channel.equals(entry.getValue())) {
                DefaultFuture future = getFuture(entry.getKey());
                if (future != null && !future.isDone()) {
                    long restTime = deadline - System.currentTimeMillis();
                    if (restTime > 0) {
                        try {
                            future.get(restTime, TimeUnit.MILLISECONDS);
                        } catch (java.util.concurrent.TimeoutException ignore) {
                            logger.warn(
                                    PROTOCOL_TIMEOUT_SERVER,
                                    "",
                                    "",
                                    "Trying to close channel " + channel + ", but response is not received in "
                                            + timeout + "ms, and the request id is " + future.id);
                        } catch (Throwable ignore) {
                        }
                    }
                    if (!future.isDone()) {
                        respInactive(channel, future);
                    }
                }
            }
        }
    }

    /**
     * 相关处理委托给 {@code disconnectResponse.setStatus}。
     *
     * @param channel 通道
     * @param future 异步结果
     */
    private static void respInactive(Channel channel, DefaultFuture future) {
        Response disconnectResponse = new Response(future.getId());
        disconnectResponse.setStatus(Response.CHANNEL_INACTIVE);
        disconnectResponse.setErrorMessage("Channel " + channel
                + " is inactive. Directly return the unFinished request : "
                + (logger.isDebugEnabled()
                        ? future.getRequest()
                        : future.getRequest().copyWithoutData()));
        DefaultFuture.received(channel, disconnectResponse);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code received(channel, response, false)}。
     *
     * @param channel 通道
     * @param response 响应
     */
    public static void received(Channel channel, Response response) {
        received(channel, response, false);
    }

    /**
     * 按 Response.id 取得并移除等待项，正常回包还要撤销超时任务。随后按状态完成 Future。已经结束的请求收到迟到响应时走单独的诊断路径。
     *
     * @param channel 通道
     * @param response 响应
     * @param timeout 是否由本地超时检查触发这次完成
     */
    public static void received(Channel channel, Response response, boolean timeout) {
        try {
            // 本地计时器和真实网络回包都能到达这里，按请求 ID 协调完成权。
            boolean localTimeout = timeout
                    && (response.getStatus() == Response.CLIENT_TIMEOUT
                            || response.getStatus() == Response.SERVER_TIMEOUT);
            DefaultFuture future =
                    localTimeout ? removeTimedOutFuture(response.getId()) : FUTURES.remove(response.getId());
            if (future != null) {
                Timeout t = future.timeoutCheckTask;
                if (!timeout) {
                    // decrease Time
                    if (t != null) {
                        t.cancel();
                    }
                }
                future.doReceived(response, localTimeout);
                shutdownExecutorIfNeeded(future);
            } else if (!timeout) {
                RecentRequest recent = takeRecent(response.getId());
                String reason = "No pending request for response " + response.getId();
                if (recent != null) {
                    long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - recent.created);
                    reason = "Response " + response.getId() + " arrived " + elapsed
                            + (recent.localTimeout ? " ms after its local timeout" : " ms after request completion");
                    if (recent.span != null) {
                        Map<String, Object> details = new LinkedHashMap<>();
                        details.put("requestId", response.getId());
                        if (recent.localTimeout) {
                            details.put("afterTimeoutMillis", elapsed);
                        }
                        DiagnosticSpan.observe(
                                recent.span, "transport.lateResponse", "failure", "LATE_RESPONSE", details);
                    }
                }
                logger.warn(
                        PROTOCOL_TIMEOUT_SERVER,
                        "",
                        "",
                        reason + " at "
                                + (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()))
                                + ", response status is " + response.getStatus()
                                + (channel == null
                                        ? ""
                                        : ", channel: " + channel.getLocalAddress() + " -> "
                                                + channel.getRemoteAddress())
                                + ", please check provider side for detailed result.");
            }
        } finally {
            CHANNELS.remove(response.getId());
        }
    }

    /**
     * 相关处理委托给 {@code FUTURES.computeIfPresent}。
     *
     * @param id 标识
     */
    private static DefaultFuture removeTimedOutFuture(long id) {
        AtomicReference<DefaultFuture> removed = new AtomicReference<>();
        FUTURES.computeIfPresent(id, (requestId, future) -> {
            future.rememberFailure(true);
            removed.set(future);
            return null;
        });
        return removed.get();
    }

    /**
     * {@code !FUTURES.remove(id, this)} 成立时返回 {@code false}。
     * 内部调用 {@link #observe}。
     *
     * @return 条件是否成立
     */
    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        if (!FUTURES.remove(id, this)) {
            return false;
        }
        cancelledByCaller = true;
        observe("transport.cancel", "failure", "CANCELLED", true);
        rememberFailure(false);
        Response errorResult = new Response(id);
        errorResult.setStatus(Response.CLIENT_ERROR);
        errorResult.setErrorMessage("request future has been canceled.");
        this.doReceived(errorResult, false);
        shutdownExecutorIfNeeded(this);
        CHANNELS.remove(id);
        if (timeoutCheckTask != null) {
            timeoutCheckTask.cancel();
        }
        return true;
    }

    /**
     * 异步结果为空时直接结束处理。相关处理委托给 {@code future.getExecutor}。
     *
     * @param future 异步结果
     */
    private static void shutdownExecutorIfNeeded(DefaultFuture future) {
        if (future == null) {
            return;
        }
        ExecutorService executor = future.getExecutor();
        if (executor instanceof ThreadlessExecutor && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.cancel(true)}。
     */
    public void cancel() {
        this.cancel(true);
    }

    /**
     * 把协议响应状态转换成正常结果或异常完成。收到传输层 OK 后，业务值或业务异常仍由 AppResponse 表达。
     *
     * @param res 响应
     * @param localTimeout 本地超时时间
     */
    private void doReceived(Response res, boolean localTimeout) {
        if (res == null) {
            throw new IllegalStateException("response cannot be null");
        }
        if (res.getStatus() == Response.CLIENT_TIMEOUT || res.getStatus() == Response.SERVER_TIMEOUT) {
            observe("transport.timeout", "failure", isSent() ? "RESPONSE_WAIT_TIMEOUT" : "SEND_TIMEOUT", true);
            if (!localTimeout) {
                rememberFailure(false);
            }
        } else if (res.getStatus() == Response.CHANNEL_INACTIVE) {
            observe("transport.disconnect", "failure", "CHANNEL_INACTIVE", true);
            rememberFailure(false);
        } else if (!cancelledByCaller) {
            observe(
                    "transport.received",
                    res.getStatus() == Response.OK ? "success" : "failure",
                    res.getStatus() == Response.OK ? "" : "REMOTE_ERROR",
                    true);
        }
        if (res.getStatus() == Response.OK) {
            this.complete(res.getResult());
        } else if (res.getStatus() == Response.CLIENT_TIMEOUT || res.getStatus() == Response.SERVER_TIMEOUT) {
            this.completeExceptionally(
                    new TimeoutException(res.getStatus() == Response.SERVER_TIMEOUT, channel, res.getErrorMessage()));
        } else if (res.getStatus() == Response.SERIALIZATION_ERROR) {
            this.completeExceptionally(new SerializationException(res.getErrorMessage()));
        } else {
            this.completeExceptionally(new RemotingException(channel, res.getErrorMessage()));
        }
    }

    /**
     * 读取标识。
     *
     * @return 标识
     */
    private long getId() {
        return id;
    }

    /**
     * 读取通道。
     *
     * @return 通道
     */
    private Channel getChannel() {
        return channel;
    }

    /**
     * 检查当前状态。判定条件为 {@code sent > 0}。
     *
     * @return 条件是否成立
     */
    private boolean isSent() {
        return sent > 0;
    }

    /**
     * 读取请求。
     *
     * @return 请求
     */
    public Request getRequest() {
        return request;
    }

    /**
     * 读取超时时间。
     *
     * @return 超时时间
     */
    private int getTimeout() {
        return timeout;
    }

    /**
     * 内部调用 {@link #observe}。
     */
    private void doSent() {
        sent = System.currentTimeMillis();
        sentNanos = System.nanoTime();
        observe("transport.sent", "success", "", false);
    }

    /**
     * 跨度为空时直接结束处理。通过 {@code details} 记录键值映射。
     */
    private void observe(String stage, String outcome, String reason, boolean elapsed) {
        DiagnosticSpan span = request.getDiagnosticSpan();
        if (span == null) {
            return;
        }
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("requestId", id);
        details.put("timeoutMillis", timeout);
        details.put("sent", sentNanos != 0);
        details.put("serverExecutionObserved", false);
        if (elapsed) {
            long now = System.nanoTime();
            details.put("elapsedMillis", TimeUnit.NANOSECONDS.toMillis(now - startNanos));
            details.put("sendMillis", sentNanos == 0 ? 0 : TimeUnit.NANOSECONDS.toMillis(sentNanos - startNanos));
            details.put("responseWaitMillis", sentNanos == 0 ? 0 : TimeUnit.NANOSECONDS.toMillis(now - sentNanos));
        }
        DiagnosticSpan.observe(span, stage, outcome, reason, details);
    }

    /**
     * {@code span == null && !localTimeout} 成立时直接结束处理。内部调用 {@link #purgeRecent}。
     *
     * @param localTimeout 本地超时时间
     */
    private void rememberFailure(boolean localTimeout) {
        DiagnosticSpan span = request.getDiagnosticSpan();
        if (span == null && !localTimeout) {
            return;
        }
        synchronized (RECENT_FAILURES) {
            purgeRecent();
            RECENT_FAILURES.remove(id);
            RECENT_FAILURES.put(id, new RecentRequest(span, localTimeout));
            if (!recentPurgeScheduled) {
                try {
                    TIME_OUT_TIMER.get().newTimeout(new RecentPurgeTask(recentGeneration), 1, TimeUnit.MINUTES);
                    recentPurgeScheduled = true;
                } catch (RuntimeException ignored) {
                    /* Timer shutdown must not change the RPC failure. */
                }
            }
            if (RECENT_FAILURES.size() > 1024) {
                Iterator<Long> ids = RECENT_FAILURES.keySet().iterator();
                ids.next();
                ids.remove();
            }
        }
    }

    /**
     * 异步结果有值时返回 {@code future.request.getDiagnosticSpan()}。
     * 内部调用 {@link #purgeRecent}。
     *
     * @param id 标识
     */
    public static DiagnosticSpan findDiagnosticSpan(long id) {
        DefaultFuture future = FUTURES.get(id);
        if (future != null) {
            return future.request.getDiagnosticSpan();
        }
        synchronized (RECENT_FAILURES) {
            purgeRecent();
            RecentRequest recent = RECENT_FAILURES.get(id);
            return recent == null ? null : recent.span;
        }
    }

    /**
     * 内部调用 {@link #purgeRecent}。
     *
     * @param id 标识
     */
    private static RecentRequest takeRecent(long id) {
        synchronized (RECENT_FAILURES) {
            purgeRecent();
            return RECENT_FAILURES.remove(id);
        }
    }

    /**
     * 通过 {@code iterator} 移除相应条目。
     */
    private static void purgeRecent() {
        long now = System.nanoTime();
        Iterator<RecentRequest> iterator = RECENT_FAILURES.values().iterator();
        while (iterator.hasNext()) {
            if (now - iterator.next().created < TimeUnit.MINUTES.toNanos(2)) {
                break;
            }
            iterator.remove();
        }
    }

    /**
     * 请求与应答的关联中的任务。承接 {@link org.apache.dubbo.common.timer.TimerTask} 的约定。
     */
    private static final class RecentPurgeTask implements TimerTask {
        private final long generation;

        /**
         * 构造时保存{@code generation}。
         */
        private RecentPurgeTask(long generation) {
            this.generation = generation;
        }

        /**
         * 相关处理委托给 {@code timeout.timer}。
         *
         * @param timeout 超时时间
         * @see org.apache.dubbo.common.timer.TimerTask#run
         */
        @Override
        public void run(Timeout timeout) {
            synchronized (RECENT_FAILURES) {
                if (generation != recentGeneration) {
                    return;
                }
                purgeRecent();
                if (RECENT_FAILURES.isEmpty() || timeout.timer().isStop()) {
                    recentPurgeScheduled = false;
                } else {
                    try {
                        timeout.timer().newTimeout(this, 1, TimeUnit.MINUTES);
                    } catch (RuntimeException ignored) {
                        recentPurgeScheduled = false;
                    }
                }
            }
        }
    }

    /**
     * 保存请求与应答的关联所需的跨度、本地超时时间、{@code created}。
     */
    private static final class RecentRequest {
        /** 跨度。 */
        private final DiagnosticSpan span;

        /** 本地超时时间。 */
        private final boolean localTimeout;

        private final long created = System.nanoTime();

        /**
         * 构造时保存跨度、本地超时时间。
         *
         * @param span 跨度
         * @param localTimeout 本地超时时间
         */
        private RecentRequest(DiagnosticSpan span, boolean localTimeout) {
            this.span = span;
            this.localTimeout = localTimeout;
        }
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
        return (sent > 0 && sent - start < timeout
                        ? "Waiting for response timeout after request was sent"
                        : "Sending request timeout in client-side")
                + " by scan timer. start time: "
                + (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(start))) + ", end time: "
                + (new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(nowTimestamp))) + ","
                + (sent > 0
                        ? " client elapsed: " + (sent - start) + " ms, response wait elapsed (client observed): "
                                + (nowTimestamp - sent)
                        : " elapsed: " + (nowTimestamp - start))
                + " ms, timeout: "
                + timeout + " ms, timer elapsed: " + timerElapsed + " ms, timeout callback wait: " + callbackWait
                + " ms, request: " + (logger.isDebugEnabled() ? request : request.copyWithoutData())
                + ", channel: " + channel.getLocalAddress()
                + " -> " + channel.getRemoteAddress();
    }

    /**
     * 请求与应答的关联中的任务。承接 {@link org.apache.dubbo.common.timer.TimerTask} 的约定。
     */
    private static class TimeoutCheckTask implements TimerTask {

        /** 请求标识。 */
        private final Long requestID;

        /**
         * 构造时保存请求标识。
         *
         * @param requestID 请求标识
         */
        TimeoutCheckTask(Long requestID) {
            this.requestID = requestID;
        }

        /**
         * {@code future == null || future.isDone()} 成立时直接结束处理。
         * 内部调用 {@link #notifyExecutionError}。
         *
         * @param timeout 超时时间
         * @see org.apache.dubbo.common.timer.TimerTask#run
         */
        @Override
        public void run(Timeout timeout) {
            long timerFiredNanos = System.nanoTime();
            DefaultFuture future = DefaultFuture.getFuture(requestID);
            if (future == null || future.isDone()) {
                return;
            }

            ExecutorService executor = future.getExecutor();
            if (executor != null && !executor.isShutdown()) {
                try {
                    executor.execute(() -> notifyTimeout(future, timerFiredNanos));
                } catch (RejectedExecutionException e) {
                    notifyExecutionError(future, e);
                    throw e;
                }
            } else {
                notifyTimeout(future, timerFiredNanos);
            }
        }

        /**
         * 通知超时时间。相关处理委托给 {@code timeoutResponse.setStatus}。
         *
         * @param future 异步结果
         */
        private void notifyTimeout(DefaultFuture future, long timerFiredNanos) {
            // create exception response.
            Response timeoutResponse = new Response(future.getId());
            // set timeout status.
            timeoutResponse.setStatus(future.isSent() ? Response.SERVER_TIMEOUT : Response.CLIENT_TIMEOUT);
            timeoutResponse.setErrorMessage(future.getTimeoutMessage(timerFiredNanos));
            // handle response.
            DefaultFuture.received(future.getChannel(), timeoutResponse, true);
        }

        /**
         * 相关处理委托给 {@code errorResponse.setStatus}。
         *
         * @param future 异步结果
         */
        private void notifyExecutionError(DefaultFuture future, Throwable e) {
            // create exception response.
            Response errorResponse = new Response(future.getId());
            // set error status
            errorResponse.setStatus(Response.SERVER_THREADPOOL_EXHAUSTED_ERROR);
            // set detailed error message
            errorResponse.setErrorMessage("Executor rejected the task for handling timeout notification: "
                    + e.getClass().getSimpleName() + " - " + e.getMessage());
            // handle response.
            DefaultFuture.received(future.getChannel(), errorResponse, true);
        }
    }
}
