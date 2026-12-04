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
package org.apache.dubbo.rpc;

import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.threadpool.ThreadlessExecutor;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.rpc.model.ConsumerMethodModel;
import org.apache.dubbo.rpc.protocol.dubbo.FutureAdapter;

import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER_ASYNC_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_ERROR_ASYNC_RESPONSE;
import static org.apache.dubbo.common.utils.ReflectUtils.defaultReturn;

/**
 * 持有最终产出 AppResponse 的 Future，并在消费者或提供者的上下文中衔接后续处理。
 *
 * This class represents an unfinished RPC call, it will hold some context information for this call, for example RpcContext and Invocation,
 * so that when the call finishes and the result returns, it can guarantee all the contexts being recovered as the same as when the call was made
 * before any callback is invoked.
 * <p>
 * TODO if it's reasonable or even right to keep a reference to Invocation?
 * <p>
 * As {@link Result} implements CompletionStage, {@link AsyncRpcResult} allows you to easily build a async filter chain whose status will be
 * driven entirely by the state of the underlying RPC call.
 * <p>
 * AsyncRpcResult does not contain any concrete value (except the underlying value bring by CompletableFuture), consider it as a status transfer node.
 * {@link #getValue()} and {@link #getException()} are all inherited from {@link Result} interface, implementing them are mainly
 * for compatibility consideration. Because many legacy {@link Filter} implementation are most possibly to call getValue directly.
 */
public class AsyncRpcResult implements Result {
    /** 记录 AsyncRpcResult 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AsyncRpcResult.class);

    /**
     * RpcContext may already have been changed when callback happens, it happens when the same thread is used to execute another RPC call.
     * So we should keep the copy of current RpcContext instance and restore it before callback being executed.
     */
    private RpcContext.RestoreContext storedContext;

    /** 执行器。由 {@link #setExecutor} 更新，{@link #getExecutor} 读取。 */
    private Executor executor;

    /** 本次调用描述。 */
    private final Invocation invocation;

    /** 异步。 */
    private final boolean async;

    /** 响应异步结果。由 {@link #setResponseFuture} 更新，{@link #getResponseFuture} 读取。 */
    private CompletableFuture<AppResponse> responseFuture;

    /**
     * Whether set future to Thread Local when invocation mode is sync
     */
    private static final boolean setFutureWhenSync = Boolean.parseBoolean(SystemPropertyConfigUtils.getSystemProperty(
            CommonConstants.ThirdPartyProperty.SET_FUTURE_IN_SYNC_MODE, "true"));

    /**
     * 构造时保存响应异步结果、本次调用描述。
     *
     * @param future 异步结果
     * @param invocation 本次调用描述
     */
    public AsyncRpcResult(CompletableFuture<AppResponse> future, Invocation invocation) {
        this.responseFuture = future;
        this.invocation = invocation;
        RpcInvocation rpcInvocation = (RpcInvocation) invocation;
        if ((rpcInvocation.get(PROVIDER_ASYNC_KEY) != null || InvokeMode.SYNC != rpcInvocation.getInvokeMode())
                && !future.isDone()) {
            async = true;
            this.storedContext = RpcContext.clearAndStoreContext();
        } else {
            async = false;
        }
    }

    /**
     * 读取值。结果取自 {@code getAppResponse().getValue()}。
     *
     * Notice the return type of {@link #getValue} is the actual type of the RPC method, not {@link AppResponse}
     *
     * @return
     * @see org.apache.dubbo.rpc.Result#getValue
     */
    @Override
    public Object getValue() {
        return getAppResponse().getValue();
    }

    /**
     * 设置值。相关处理委托给 {@code appResponse.setValue}。
     *
     * CompletableFuture can only be completed once, so try to update the result of one completed CompletableFuture will
     * have no effect. To avoid this problem, we check the complete status of this future before update its value.
     * <p>
     * But notice that trying to give an uncompleted CompletableFuture a new specified value may face a race condition,
     * because the background thread watching the real result will also change the status of this CompletableFuture.
     * The result is you may lose the value you expected to set.
     *
     * @param value
     * @see org.apache.dubbo.rpc.Result#setValue
     */
    @Override
    public void setValue(Object value) {
        try {
            if (responseFuture.isDone()) {
                responseFuture.get().setValue(value);
            } else {
                AppResponse appResponse = new AppResponse(invocation);
                appResponse.setValue(value);
                responseFuture.complete(appResponse);
            }
        } catch (Exception e) {
            // This should not happen in normal request process;
            logger.error(
                    PROXY_ERROR_ASYNC_RESPONSE,
                    "",
                    "",
                    "Got exception when trying to fetch the underlying result from AsyncRpcResult.");
            throw new RpcException(e);
        }
    }

    /**
     * 读取异常。结果取自 {@code getAppResponse().getException()}。
     *
     * @return 异常
     * @see org.apache.dubbo.rpc.Result#getException
     */
    @Override
    public Throwable getException() {
        return getAppResponse().getException();
    }

    /**
     * 设置异常。相关处理委托给 {@code appResponse.setException}。
     *
     * @see org.apache.dubbo.rpc.Result#setException
     */
    @Override
    public void setException(Throwable t) {
        try {
            if (responseFuture.isDone()) {
                responseFuture.get().setException(t);
            } else {
                AppResponse appResponse = new AppResponse(invocation);
                appResponse.setException(t);
                responseFuture.complete(appResponse);
            }
        } catch (Exception e) {
            // This should not happen in normal request process;
            logger.error(
                    PROXY_ERROR_ASYNC_RESPONSE,
                    "",
                    "",
                    "Got exception when trying to fetch the underlying result from AsyncRpcResult.");
            throw new RpcException(e);
        }
    }

    /**
     * 检查当前对象是否包含异常。判定条件为 {@code getAppResponse().hasException()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.Result#hasException
     */
    @Override
    public boolean hasException() {
        return getAppResponse().hasException();
    }

    /**
     * 读取响应异步结果。
     *
     * @return 响应异步结果
     */
    public CompletableFuture<AppResponse> getResponseFuture() {
        return responseFuture;
    }

    /**
     * 设置响应异步结果。
     *
     * @param responseFuture 响应异步结果
     */
    public void setResponseFuture(CompletableFuture<AppResponse> responseFuture) {
        this.responseFuture = responseFuture;
    }

    /**
     * 读取应用响应。其中创建缺省值的步骤交给 {@link #createDefaultValue}。
     *
     * @return 应用响应
     */
    public Result getAppResponse() {
        try {
            if (responseFuture.isDone()) {
                return responseFuture.get();
            }
        } catch (Exception e) {
            if (e instanceof ExecutionException && invocation.get(TimeoutCountDown.CALL_ATTRIBUTE) != null) {
                Throwable cause = e.getCause();
                while (cause instanceof CompletionException && cause.getCause() != null) {
                    cause = cause.getCause();
                }
                if (cause instanceof RpcException) {
                    throw (RpcException) cause;
                }
            }
            // This should not happen in normal request process;
            logger.error(
                    PROXY_ERROR_ASYNC_RESPONSE,
                    "",
                    "",
                    "Got exception when trying to fetch the underlying result from AsyncRpcResult.");
            throw new RpcException(e);
        }

        return createDefaultValue(invocation);
    }

    /**
     * 相关处理委托给 {@code responseFuture.isDone}。
     *
     * This method will always return after a maximum 'timeout' waiting:
     * 1. if value returns before timeout, return normally.
     * 2. if no value returns after timeout, throw TimeoutException.
     *
     * @return
     * @throws InterruptedException
     * @throws ExecutionException
     * @see org.apache.dubbo.rpc.Result#get()
     */
    @Override
    public Result get() throws InterruptedException, ExecutionException {
        if (executor instanceof ThreadlessExecutor) {
            ThreadlessExecutor threadlessExecutor = (ThreadlessExecutor) executor;
            try {
                while (!responseFuture.isDone() && !threadlessExecutor.isShutdown()) {
                    threadlessExecutor.waitAndDrain(Long.MAX_VALUE);
                }
            } finally {
                threadlessExecutor.shutdown();
            }
        }
        return responseFuture.get();
    }

    /**
     * {@code !responseFuture.isDone() && restTime < 0} 成立时抛出 {@code TimeoutException}。
     * 相关处理委托给 {@code unit.toNanos}。
     *
     * @param timeout 超时时间
     * @return 此次调用的 Dubbo 结果
     * @throws InterruptedException 等待被其他线程中断
     * @throws TimeoutException 等待超过允许的时限
     * @see org.apache.dubbo.rpc.Result#get(long,java.util.concurrent.TimeUnit)
     */
    @Override
    public Result get(long timeout, TimeUnit unit) throws InterruptedException, ExecutionException, TimeoutException {
        long deadline = System.nanoTime() + unit.toNanos(timeout);
        if (executor instanceof ThreadlessExecutor) {
            ThreadlessExecutor threadlessExecutor = (ThreadlessExecutor) executor;
            try {
                while (!responseFuture.isDone() && !threadlessExecutor.isShutdown()) {
                    long restTime = deadline - System.nanoTime();
                    if (restTime > 0) {
                        threadlessExecutor.waitAndDrain(deadline);
                    } else {
                        throw new TimeoutException(
                                "Timeout after " + unit.toMillis(timeout) + "ms waiting for result.");
                    }
                }
            } finally {
                threadlessExecutor.shutdown();
            }
        }
        long restTime = deadline - System.nanoTime();
        if (!responseFuture.isDone() && restTime < 0) {
            throw new TimeoutException("Timeout after " + unit.toMillis(timeout) + "ms waiting for result.");
        }
        return responseFuture.get(restTime, TimeUnit.NANOSECONDS);
    }

    /**
     * {@code InvokeMode.FUTURE == rpcInvocation.getInvokeMode()} 成立时返回 {@code RpcContext.getClientAttachment().getFuture()}。
     * 其中创建缺省值的步骤交给 {@link #createDefaultValue}。
     *
     * @see org.apache.dubbo.rpc.Result#recreate
     */
    @Override
    public Object recreate() throws Throwable {
        RpcInvocation rpcInvocation = (RpcInvocation) invocation;
        if (InvokeMode.FUTURE == rpcInvocation.getInvokeMode()) {
            return RpcContext.getClientAttachment().getFuture();
        } else if (InvokeMode.ASYNC == rpcInvocation.getInvokeMode()) {
            return createDefaultValue(invocation).recreate();
        }

        return getAppResponse().recreate();
    }

    /**
     * 相关处理委托给 {@code original.whenComplete}。
     *
     * @return 此次调用的 Dubbo 结果
     */
    public Result whenCompleteWithContext(BiConsumer<Result, Throwable> fn) {
        CompletableFuture<AppResponse> original = this.responseFuture;
        CompletableFuture<AppResponse> observed = original.whenComplete((v, t) -> {
            if (async) {
                RpcContext.restoreContext(storedContext);
            }
            fn.accept(v, t);
        });

        if (invocation.get(TimeoutCountDown.CALL_ATTRIBUTE) != null) {
            // CompletionStage dependents do not propagate cancellation to their source.
            CompletableFuture<AppResponse> cancellable = new CompletableFuture<AppResponse>() {
                @Override
                public boolean cancel(boolean mayInterruptIfRunning) {
                    if (isDone()) {
                        return false;
                    }
                    boolean cancelled = original.cancel(mayInterruptIfRunning);
                    return super.cancel(mayInterruptIfRunning) || cancelled;
                }
            };
            observed.whenComplete((response, error) -> {
                if (error == null) {
                    cancellable.complete(response);
                } else {
                    Throwable cause = error;
                    while (cause instanceof CompletionException && cause.getCause() != null) {
                        cause = cause.getCause();
                    }
                    // Preserve Future cancellation across CompletionStage wrappers. Release the source
                    // before notifying application callbacks, including callbacks that may block.
                    cancellable.completeExceptionally(cause instanceof CancellationException ? cause : error);
                }
            });
            this.responseFuture = cancellable;
        } else {
            this.responseFuture = observed;
        }

        if (setFutureWhenSync || ((RpcInvocation) invocation).getInvokeMode() != InvokeMode.SYNC) {
            // Necessary! update future in context, see https://github.com/apache/dubbo/issues/9461
            RpcContext.getServiceContext().setFuture(new FutureAdapter<>(this.responseFuture));
        }

        return this;
    }

    /**
     * 结果取自 {@code this.responseFuture.thenApply(fn)}。
     *
     * @param <U> 此方法使用的类型参数
     * @return 表示后续完成结果的 Future
     * @see org.apache.dubbo.rpc.Result#thenApply
     */
    @Override
    public <U> CompletableFuture<U> thenApply(Function<Result, ? extends U> fn) {
        return this.responseFuture.thenApply(fn);
    }

    /**
     * 读取调用附加信息。结果取自 {@code getAppResponse().getAttachments()}。
     *
     * @return 调用附加信息
     * @see org.apache.dubbo.rpc.Result#getAttachments
     */
    @Override
    @Deprecated
    public Map<String, String> getAttachments() {
        return getAppResponse().getAttachments();
    }

    /**
     * 读取对象调用附加信息。结果取自 {@code getAppResponse().getObjectAttachments()}。
     *
     * @return 对象调用附加信息
     * @see org.apache.dubbo.rpc.Result#getObjectAttachments
     */
    @Override
    public Map<String, Object> getObjectAttachments() {
        return getAppResponse().getObjectAttachments();
    }

    /**
     * 设置调用附加信息。具体调用 {@code getAppResponse().setAttachments(map)}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#setAttachments
     */
    @Override
    public void setAttachments(Map<String, String> map) {
        getAppResponse().setAttachments(map);
    }

    /**
     * 设置对象调用附加信息。具体调用 {@code getAppResponse().setObjectAttachments(map)}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#setObjectAttachments
     */
    @Override
    public void setObjectAttachments(Map<String, Object> map) {
        getAppResponse().setObjectAttachments(map);
    }

    /**
     * 添加调用附加信息。具体调用 {@code getAppResponse().addAttachments(map)}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#addAttachments
     */
    @Deprecated
    @Override
    public void addAttachments(Map<String, String> map) {
        getAppResponse().addAttachments(map);
    }

    /**
     * 添加对象调用附加信息。具体调用 {@code getAppResponse().addObjectAttachments(map)}。
     *
     * @param map 映射表
     * @see org.apache.dubbo.rpc.Result#addObjectAttachments
     */
    @Override
    public void addObjectAttachments(Map<String, Object> map) {
        getAppResponse().addObjectAttachments(map);
    }

    /**
     * 读取调用附加项。结果取自 {@code getAppResponse().getAttachment(key)}。
     *
     * @param key 键
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Result#getAttachment(String)
     */
    @Override
    public String getAttachment(String key) {
        return getAppResponse().getAttachment(key);
    }

    /**
     * 读取对象调用附加项。结果取自 {@code getAppResponse().getObjectAttachment(key)}。
     *
     * @param key 键
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String)
     */
    @Override
    public Object getObjectAttachment(String key) {
        return getAppResponse().getObjectAttachment(key);
    }

    /**
     * 读取调用附加项。结果取自 {@code getAppResponse().getAttachment(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 调用附加项
     * @see org.apache.dubbo.rpc.Result#getAttachment(String,String)
     */
    @Override
    public String getAttachment(String key, String defaultValue) {
        return getAppResponse().getAttachment(key, defaultValue);
    }

    /**
     * 读取对象调用附加项。
     * 结果取自 {@code getAppResponse().getObjectAttachment(key, defaultValue)}。
     *
     * @param key 键
     * @param defaultValue 缺省值
     * @return 对象调用附加项
     * @see org.apache.dubbo.rpc.Result#getObjectAttachment(String,Object)
     */
    @Override
    public Object getObjectAttachment(String key, Object defaultValue) {
        return getAppResponse().getObjectAttachment(key, defaultValue);
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setAttachment(String,String)
     */
    @Override
    public void setAttachment(String key, String value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置调用附加项。具体调用 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setAttachment(String,Object)
     */
    @Override
    public void setAttachment(String key, Object value) {
        setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。具体调用 {@code getAppResponse().setAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     * @see org.apache.dubbo.rpc.Result#setObjectAttachment
     */
    @Override
    public void setObjectAttachment(String key, Object value) {
        getAppResponse().setAttachment(key, value);
    }

    /**
     * 读取执行器。
     *
     * @return 执行器
     */
    public Executor getExecutor() {
        return executor;
    }

    /**
     * 设置执行器。
     *
     * @param executor 执行器
     */
    public void setExecutor(Executor executor) {
        this.executor = executor;
    }

    /**
     * 新建并返回 {@code AsyncRpcResult}。
     *
     * Some utility methods used to quickly generate default AsyncRpcResult instance.
     *
     * @param appResponse 应用响应
     * @param invocation 本次调用描述
     */
    public static AsyncRpcResult newDefaultAsyncResult(AppResponse appResponse, Invocation invocation) {
        return new AsyncRpcResult(CompletableFuture.completedFuture(appResponse), invocation);
    }

    /**
     * 新建默认异步结果。结果取自 {@code newDefaultAsyncResult(null, null, invocation)}。
     *
     * @param invocation 本次调用描述
     */
    public static AsyncRpcResult newDefaultAsyncResult(Invocation invocation) {
        return newDefaultAsyncResult(null, null, invocation);
    }

    /**
     * 新建默认异步结果。结果取自 {@code newDefaultAsyncResult(value, null, invocation)}。
     *
     * @param value 值
     * @param invocation 本次调用描述
     */
    public static AsyncRpcResult newDefaultAsyncResult(Object value, Invocation invocation) {
        return newDefaultAsyncResult(value, null, invocation);
    }

    /**
     * 新建默认异步结果。结果取自 {@code newDefaultAsyncResult(null, t, invocation)}。
     *
     * @param invocation 本次调用描述
     */
    public static AsyncRpcResult newDefaultAsyncResult(Throwable t, Invocation invocation) {
        return newDefaultAsyncResult(null, t, invocation);
    }

    /**
     * 新建默认异步结果。相关处理委托给 {@code result.setException}。
     *
     * @param value 值
     * @param invocation 本次调用描述
     */
    public static AsyncRpcResult newDefaultAsyncResult(Object value, Throwable t, Invocation invocation) {
        CompletableFuture<AppResponse> future = new CompletableFuture<>();
        AppResponse result = new AppResponse(invocation);
        if (t != null) {
            result.setException(t);
        } else {
            result.setValue(value);
        }
        future.complete(result);
        return new AsyncRpcResult(future, invocation);
    }

    /**
     * 创建缺省值。相关处理委托给 {@code method.getReturnClass}。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    private static Result createDefaultValue(Invocation invocation) {
        ConsumerMethodModel method = (ConsumerMethodModel) invocation.get(Constants.METHOD_MODEL);
        return method != null ? new AppResponse(defaultReturn(method.getReturnClass())) : new AppResponse();
    }
}
