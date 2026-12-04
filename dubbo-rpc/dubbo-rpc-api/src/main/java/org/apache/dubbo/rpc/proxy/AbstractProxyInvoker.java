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
package org.apache.dubbo.rpc.proxy;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.profiler.Profiler;
import org.apache.dubbo.common.profiler.ProfilerEntry;
import org.apache.dubbo.common.profiler.ProfilerSwitch;
import org.apache.dubbo.rpc.AppResponse;
import org.apache.dubbo.rpc.AsyncContextImpl;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.diagnostics.RpcDiagnostics;

import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER_ASYNC_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROXY_ERROR_ASYNC_RESPONSE;

/**
 * 提供端的业务执行模板。取出方法与实参，委托子类真正调用实现对象，再把同步值、异步结果或业务异常统一适配成 Dubbo 响应。
 *
 * This Invoker works on provider side, delegates RPC to interface implementation.
 */
public abstract class AbstractProxyInvoker<T> implements Invoker<T> {
    /** 记录 AbstractProxyInvoker 的运行日志。 */
    ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractProxyInvoker.class);

    /** 代理对象。 */
    private final T proxy;

    /** 类型。保存 {@link #getInterface} 返回的值。 */
    private final Class<T> type;

    /** URL。保存 {@link #getUrl} 返回的值。 */
    private final URL url;

    /**
     * 构造时保存代理对象、类型、URL。
     *
     * @param proxy 代理对象
     * @param type 类型
     * @param url 本次操作使用的 URL
     */
    public AbstractProxyInvoker(T proxy, Class<T> type, URL url) {
        if (proxy == null) {
            throw new IllegalArgumentException("proxy == null");
        }
        if (type == null) {
            throw new IllegalArgumentException("interface == null");
        }
        if (!type.isInstance(proxy)) {
            throw new IllegalArgumentException(proxy.getClass().getName() + " not implement interface " + type);
        }
        this.proxy = proxy;
        this.type = type;
        this.url = url;
    }

    /**
     * 读取类型。
     *
     * @return 接口
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return type;
    }

    /**
     * 读取URL。
     *
     * @return URL
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 判断可用状态条件是否成立。该实现固定返回 {@code true}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * 此实现保留该回调入口，调用时直接返回。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {}

    /**
     * 把方法名、参数类型和参数值交给 doInvoke。普通值和 Future 统一包装为异步响应。
     * InvocationTargetException 解出目标异常再交给上层。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        ProfilerEntry originEntry = null;
        try {
            if (ProfilerSwitch.isEnableSimpleProfiler()) {
                Object fromInvocation = invocation.get(Profiler.PROFILER_KEY);
                if (fromInvocation instanceof ProfilerEntry) {
                    ProfilerEntry profiler = Profiler.enter(
                            (ProfilerEntry) fromInvocation, "Receive request. Server biz impl invoke begin.");
                    invocation.put(Profiler.PROFILER_KEY, profiler);
                    originEntry = Profiler.setToBizProfiler(profiler);
                }
            }

            RpcDiagnostics.stage(invocation, "provider.business.start", "pending", "", RpcDiagnostics.fields());
            // 进入代理工厂提供的具体分派实现。在 JDK 与 Javassist 分支分别设断点可看出差别。
            Object value = doInvoke(
                    proxy, invocation.getMethodName(), invocation.getParameterTypes(), invocation.getArguments());

            // 同步返回值与异步业务结果从这里统一进入应答完成回调。
            CompletableFuture<Object> future = wrapWithFuture(value, invocation);
            CompletableFuture<AppResponse> appResponseFuture = future.handle((obj, t) -> {
                RpcDiagnostics.stage(
                        invocation,
                        "provider.business.complete",
                        t == null ? "success" : "failure",
                        t == null ? "" : "BUSINESS",
                        RpcDiagnostics.fields());
                AppResponse result = new AppResponse(invocation);
                if (t != null) {
                    if (t instanceof CompletionException) {
                        result.setException(t.getCause());
                    } else {
                        result.setException(t);
                    }
                } else {
                    result.setValue(obj);
                }
                return result;
            });
            return new AsyncRpcResult(appResponseFuture, invocation);
        } catch (InvocationTargetException e) {
            RpcDiagnostics.stage(
                    invocation,
                    "provider.business.complete",
                    "failure",
                    "BUSINESS",
                    RpcDiagnostics.fields(
                            "exceptionType", e.getTargetException().getClass().getName()));
            if (RpcContext.getServiceContext().isAsyncStarted()
                    && !RpcContext.getServiceContext().stopAsync()) {
                logger.error(
                        PROXY_ERROR_ASYNC_RESPONSE,
                        "",
                        "",
                        "Provider async started, but got an exception from the original method, cannot write the exception back to consumer because an async result may have returned the new thread.",
                        e);
            }
            return AsyncRpcResult.newDefaultAsyncResult(null, e.getTargetException(), invocation);
        } catch (Throwable e) {
            throw new RpcException(
                    "Failed to invoke remote proxy method " + invocation.getMethodName() + " to " + getUrl()
                            + ", cause: " + e.getMessage(),
                    e);
        } finally {
            if (ProfilerSwitch.isEnableSimpleProfiler()) {
                Object fromInvocation = invocation.get(Profiler.PROFILER_KEY);
                if (fromInvocation instanceof ProfilerEntry) {
                    ProfilerEntry profiler = Profiler.release((ProfilerEntry) fromInvocation);
                    invocation.put(Profiler.PROFILER_KEY, profiler);
                }
            }
            Profiler.removeBizProfiler();
            if (originEntry != null) {
                Profiler.setToBizProfiler(originEntry);
            }
        }
    }

    /**
     * 通过 {@code invocation} 记录键值映射。
     *
     * @param value 值
     * @param invocation 本次调用描述
     * @return 表示后续完成结果的 Future
     */
    private CompletableFuture<Object> wrapWithFuture(Object value, Invocation invocation) {
        if (value instanceof CompletableFuture) {
            invocation.put(PROVIDER_ASYNC_KEY, Boolean.TRUE);
            return (CompletableFuture<Object>) value;
        } else if (RpcContext.getServerAttachment().isAsyncStarted()) {
            invocation.put(PROVIDER_ASYNC_KEY, Boolean.TRUE);
            return ((AsyncContextImpl) (RpcContext.getServerAttachment().getAsyncContext())).getInternalFuture();
        }
        return CompletableFuture.completedFuture(value);
    }

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * @param proxy 代理对象
     * @param methodName 方法名
     * @param parameterTypes 方法的形参类型数组
     * @param arguments 实参数组
     */
    protected abstract Object doInvoke(T proxy, String methodName, Class<?>[] parameterTypes, Object[] arguments)
            throws Throwable;

    /**
     * 转换为字符串。
     * 结果取自 {@code getInterface() + " -> " + (getUrl() == null ? " " : getUrl().toString())}。
     */
    @Override
    public String toString() {
        return getInterface() + " -> " + (getUrl() == null ? " " : getUrl().toString());
    }
}
