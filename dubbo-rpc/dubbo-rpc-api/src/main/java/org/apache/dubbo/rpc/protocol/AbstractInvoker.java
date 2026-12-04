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
package org.apache.dubbo.rpc.protocol;

import org.apache.dubbo.common.Node;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.Version;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.serialize.SerializationException;
import org.apache.dubbo.common.threadpool.ThreadlessExecutor;
import org.apache.dubbo.common.threadpool.manager.ExecutorRepository;
import org.apache.dubbo.common.utils.ArrayUtils;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.remoting.RemotingException;
import org.apache.dubbo.remoting.TimeoutException;
import org.apache.dubbo.remoting.utils.UrlUtils;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.InvokeMode;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.TimeoutCountDown;
import org.apache.dubbo.rpc.protocol.dubbo.FutureAdapter;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static org.apache.dubbo.common.constants.CommonConstants.DEFAULT_VERSION;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_FAILED_REQUEST;
import static org.apache.dubbo.rpc.Constants.SERIALIZATION_ID_KEY;

/**
 * 协议 Invoker 的公共模板。整理调用模式与附加信息后执行协议实现。同步模式在公共层等待结果，异步模式允许 Future 继续完成。
 *
 * This Invoker works on Consumer side.
 */
public abstract class AbstractInvoker<T> implements Invoker<T> {

    /** 记录 AbstractInvoker 的运行日志。 */
    protected static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(AbstractInvoker.class);

    /**
     * 类型。保存 {@link #getInterface} 返回的值。
     *
     * Service interface type
     */
    private final Class<T> type;

    /**
     * URL。保存 {@link #getUrl} 返回的值。
     *
     * {@link Node} url
     */
    private final URL url;

    /**
     * 调用附加项的索引，映射类型为 {@code Map<String, Object>}。
     *
     * {@link Invoker} default attachment
     */
    private final Map<String, Object> attachment;

    /** 版本。 */
    protected final String version;

    /**
     * 可用状态。由 {@link #setAvailable} 更新，{@link #isAvailable} 读取。
     *
     * {@link Node} available
     */
    private volatile boolean available = true;

    /**
     * 销毁标志。由 {@link #destroy} 更新，{@link #isDestroyed} 读取。
     *
     * {@link Node} destroy
     */
    private volatile boolean destroyed = false;

    /**
     * Whether set future to Thread Local when invocation mode is sync
     */
    private static final boolean setFutureWhenSync = Boolean.parseBoolean(SystemPropertyConfigUtils.getSystemProperty(
            CommonConstants.ThirdPartyProperty.SET_FUTURE_IN_SYNC_MODE, "true"));

    // -- Constructor

    /**
     * 沿用本类的构造流程，以 {@code type, url, (Map<String, Object>) null} 作为委托参数。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     */
    public AbstractInvoker(Class<T> type, URL url) {
        this(type, url, (Map<String, Object>) null);
    }

    /**
     * 沿用本类的构造流程，以 {@code type, url, convertAttachment(url, keys)} 作为委托参数。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param keys 键集合
     */
    public AbstractInvoker(Class<T> type, URL url, String[] keys) {
        this(type, url, convertAttachment(url, keys));
    }

    /**
     * 构造时保存类型、URL。
     *
     * @param type 类型
     * @param url 本次操作使用的 URL
     * @param attachment 调用附加项
     */
    public AbstractInvoker(Class<T> type, URL url, Map<String, Object> attachment) {
        if (type == null) {
            throw new IllegalArgumentException("service type == null");
        }
        if (url == null) {
            throw new IllegalArgumentException("service url == null");
        }
        this.type = type;
        this.url = url;

        this.attachment = attachment == null ? null : Collections.unmodifiableMap(attachment);
        this.version = url.getVersion(DEFAULT_VERSION);
    }

    /**
     * 转换调用附加项。{@code ArrayUtils.isEmpty(keys)} 成立时返回 {@code null}。
     *
     * @param url 本次操作使用的 URL
     * @param keys 键集合
     */
    private static Map<String, Object> convertAttachment(URL url, String[] keys) {
        if (ArrayUtils.isEmpty(keys)) {
            return null;
        }
        Map<String, Object> attachment = new HashMap<>(keys.length);
        for (String key : keys) {
            String value = url.getParameter(key);
            if (value != null && value.length() > 0) {
                attachment.put(key, value);
            }
        }
        return attachment;
    }

    // -- Public api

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
     * 读取可用状态。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return available;
    }

    /**
     * 将 {@code true} 保存到字段 {@code destroyed}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        this.destroyed = true;
        setAvailable(false);
    }

    /**
     * 设置可用状态。
     *
     * @param available 可用状态
     */
    protected void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * 读取销毁标志。
     *
     * @return 条件是否成立
     */
    public boolean isDestroyed() {
        return destroyed;
    }

    /**
     * 转换为字符串。
     * 结果取自 {@code getInterface() + " -> " + (getUrl() == null ? "" : getUrl().getAddress())}。
     */
    @Override
    public String toString() {
        return getInterface() + " -> " + (getUrl() == null ? "" : getUrl().getAddress());
    }

    /**
     * 统一处理上下文及调用模式，再触发具体协议的 doInvoke。对同步请求，返回上层前还要等待异步结果。
     *
     * @return 此次调用的 Dubbo 结果
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation inv) throws RpcException {
        // if invoker is destroyed due to address refresh from registry, let's allow the current invoke to proceed
        if (isDestroyed()) {
            logger.warn(
                    PROTOCOL_FAILED_REQUEST,
                    "",
                    "",
                    "Invoker for service " + this + " on consumer " + NetUtils.getLocalHost() + " is destroyed, "
                            + ", dubbo version is " + Version.getVersion()
                            + ", this invoker should not be used any longer");
        }

        RpcInvocation invocation = (RpcInvocation) inv;

        // prepare rpc invocation
        prepareInvocation(invocation);

        // do invoke rpc invocation and return async result
        AsyncRpcResult asyncResult = doInvokeAndReturn(invocation);

        // wait rpc result if sync
        waitForResultIfSync(asyncResult, invocation);

        return asyncResult;
    }

    /**
     * 准备本次调用描述。其中添加本次调用描述调用附加信息的步骤交给 {@link #addInvocationAttachments}。
     */
    private void prepareInvocation(RpcInvocation inv) {
        inv.setInvoker(this);

        addInvocationAttachments(inv);

        inv.setInvokeMode(RpcUtils.getInvokeMode(url, inv));

        RpcUtils.attachInvocationIdIfAsync(getUrl(), inv);

        attachInvocationSerializationId(inv);
    }

    /**
     * 附加本次调用描述序列化方式标识。通过 {@code inv} 记录键值映射。
     *
     * Attach Invocation Serialization id
     * <p>
     *     <ol>
     *         <li>Obtain the value from <code>prefer_serialization</code></li>
     *         <li>If the preceding information is not obtained, obtain the value from <code>serialization</code></li>
     *         <li>If neither is obtained, use the default value</li>
     *     </ol>
     * </p>
     *
     * @param inv inv
     */
    private void attachInvocationSerializationId(RpcInvocation inv) {
        Byte serializationId = UrlUtils.serializationId(getUrl());

        if (serializationId != null) {
            inv.put(SERIALIZATION_ID_KEY, serializationId);
        }
    }

    /**
     * 添加本次调用描述调用附加信息。相关处理委托给 {@code invocation.addObjectAttachmentsIfAbsent}。
     *
     * @param invocation 本次调用描述
     */
    private void addInvocationAttachments(RpcInvocation invocation) {
        // invoker attachment
        if (CollectionUtils.isNotEmptyMap(attachment)) {
            invocation.addObjectAttachmentsIfAbsent(attachment);
        }

        // client context attachment
        Map<String, Object> clientContextAttachments =
                RpcContext.getClientAttachment().getObjectAttachments();
        if (CollectionUtils.isNotEmptyMap(clientContextAttachments)) {
            invocation.addObjectAttachmentsIfAbsent(clientContextAttachments);
        }
    }

    /**
     * 内部调用 {@link #doInvoke}。
     *
     * @param invocation 本次调用描述
     */
    private AsyncRpcResult doInvokeAndReturn(RpcInvocation invocation) {
        AsyncRpcResult asyncResult;
        try {
            asyncResult = (AsyncRpcResult) doInvoke(invocation);
        } catch (InvocationTargetException e) {
            Throwable te = e.getTargetException();
            if (te != null) {
                // if biz exception
                if (te instanceof RpcException) {
                    ((RpcException) te).setCode(RpcException.BIZ_EXCEPTION);
                }
                asyncResult = AsyncRpcResult.newDefaultAsyncResult(null, te, invocation);
            } else {
                asyncResult = AsyncRpcResult.newDefaultAsyncResult(null, e, invocation);
            }
        } catch (RpcException e) {
            // if biz exception
            if (e.isBiz()) {
                asyncResult = AsyncRpcResult.newDefaultAsyncResult(null, e, invocation);
            } else {
                throw e;
            }
        } catch (Throwable e) {
            asyncResult = AsyncRpcResult.newDefaultAsyncResult(null, e, invocation);
        }

        if (setFutureWhenSync || invocation.getInvokeMode() != InvokeMode.SYNC) {
            // set server context
            RpcContext.getServiceContext().setFuture(new FutureAdapter<>(asyncResult.getResponseFuture()));
        }

        return asyncResult;
    }

    /**
     * {@code InvokeMode.SYNC != invocation.getInvokeMode()} 成立时直接结束处理。
     * 相关处理委托给 {@code invocation.getInvokeMode}。
     *
     * @param asyncResult 异步结果
     * @param invocation 本次调用描述
     */
    private void waitForResultIfSync(AsyncRpcResult asyncResult, RpcInvocation invocation) {
        if (InvokeMode.SYNC != invocation.getInvokeMode()) {
            return;
        }
        try {
            /*
             * NOTICE!
             * must call {@link java.util.concurrent.CompletableFuture#get(long, TimeUnit)} because
             * {@link java.util.concurrent.CompletableFuture#get()} was proved to have serious performance drop.
             */
            Object timeoutKey = invocation.getObjectAttachmentWithoutConvert(TIMEOUT_KEY);
            long timeout = RpcUtils.convertToNumber(timeoutKey, Integer.MAX_VALUE);

            if (invocation.get(TimeoutCountDown.CALL_ATTRIBUTE) != null) {
                // The transport/cluster owns this call's deadline and cancellation.
                // A second waiter timeout can otherwise win and hide DEADLINE_EXCEEDED.
                asyncResult.get();
            } else {
                asyncResult.get(timeout, TimeUnit.MILLISECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RpcException(
                    "Interrupted unexpectedly while waiting for remote result to return! method: "
                            + invocation.getMethodName() + ", provider: " + getUrl() + ", cause: " + e.getMessage(),
                    e);
        } catch (ExecutionException e) {
            Throwable rootCause = e.getCause();
            if (rootCause instanceof TimeoutException) {
                throw new RpcException(
                        RpcException.TIMEOUT_EXCEPTION,
                        "Invoke remote method timeout. method: " + invocation.getMethodName() + ", provider: "
                                + getUrl() + ", cause: " + e.getMessage(),
                        e);
            } else if (rootCause instanceof RemotingException) {
                throw new RpcException(
                        RpcException.NETWORK_EXCEPTION,
                        "Failed to invoke remote method: " + invocation.getMethodName() + ", provider: " + getUrl()
                                + ", cause: " + e.getMessage(),
                        e);
            } else if (rootCause instanceof SerializationException) {
                throw new RpcException(
                        RpcException.SERIALIZATION_EXCEPTION,
                        "Invoke remote method failed cause by serialization error.  remote method: "
                                + invocation.getMethodName() + ", provider: " + getUrl() + ", cause: " + e.getMessage(),
                        e);
            } else {
                throw new RpcException(
                        RpcException.UNKNOWN_EXCEPTION,
                        "Fail to invoke remote method: " + invocation.getMethodName() + ", provider: " + getUrl()
                                + ", cause: " + e.getMessage(),
                        e);
            }
        } catch (java.util.concurrent.TimeoutException e) {
            throw new RpcException(
                    RpcException.TIMEOUT_EXCEPTION,
                    "Invoke remote method timeout. method: " + invocation.getMethodName() + ", provider: " + getUrl()
                            + ", cause: " + e.getMessage(),
                    e);
        } catch (Throwable e) {
            throw new RpcException(e.getMessage(), e);
        }
    }

    // -- Protected api

    /**
     * 读取回调执行器。
     * {@code InvokeMode.SYNC == RpcUtils.getInvokeMode(getUrl(), inv)} 成立时返回 {@code new ThreadlessExecutor()}。
     *
     * @param url 本次操作使用的 URL
     * @return 回调执行器
     */
    protected ExecutorService getCallbackExecutor(URL url, Invocation inv) {
        if (InvokeMode.SYNC == RpcUtils.getInvokeMode(getUrl(), inv)) {
            return new ThreadlessExecutor();
        }
        return ExecutorRepository.getInstance(url.getOrDefaultApplicationModel())
                .getExecutor(url);
    }

    /**
     * 按当前契约执行调用，并将执行结果交还上层。
     *
     * Specific implementation of the {@link #invoke(Invocation)} method
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     */
    protected abstract Result doInvoke(Invocation invocation) throws Throwable;
}
