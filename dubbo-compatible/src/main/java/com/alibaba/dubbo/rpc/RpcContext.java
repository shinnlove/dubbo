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
package com.alibaba.dubbo.rpc;

import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.rpc.FutureContext;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import com.alibaba.dubbo.common.Constants;
import com.alibaba.dubbo.common.DelegateURL;
import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.rpc.protocol.dubbo.FutureAdapter;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.RpcContext}。
 */
@Deprecated
public class RpcContext {

    /**
     * 新建并返回 {@code RpcContext}。读取上下文。
     *
     * @return 上下文
     */
    public static RpcContext getContext() {
        return new RpcContext(org.apache.dubbo.rpc.RpcContext.getContext());
    }

    /**
     * 新建并返回 {@code RpcContext}。读取服务端上下文。
     *
     * @return 服务端上下文
     */
    public static RpcContext getServerContext() {
        return new RpcContext(org.apache.dubbo.rpc.RpcContext.getServerContext());
    }

    /**
     * 新建并返回 {@code RpcContext}。读取客户端响应上下文。
     *
     * @return 客户端响应上下文
     */
    public static RpcContext getClientResponseContext() {
        return new RpcContext(org.apache.dubbo.rpc.RpcContext.getClientResponseContext());
    }

    /**
     * 新建并返回 {@code RpcContext}。读取服务端响应上下文。
     *
     * @return 服务端响应上下文
     */
    public static RpcContext getServerResponseContext() {
        return new RpcContext(org.apache.dubbo.rpc.RpcContext.getServerResponseContext());
    }

    /**
     * 移除客户端响应上下文。
     * 具体调用 {@code org.apache.dubbo.rpc.RpcContext.removeClientResponseContext()}。
     */
    public static void removeClientResponseContext() {
        org.apache.dubbo.rpc.RpcContext.removeClientResponseContext();
    }

    /**
     * 移除服务端响应上下文。
     * 具体调用 {@code org.apache.dubbo.rpc.RpcContext.removeServerResponseContext()}。
     */
    public static void removeServerResponseContext() {
        org.apache.dubbo.rpc.RpcContext.removeServerResponseContext();
    }

    /**
     * 移除服务端上下文。
     * 具体调用 {@code org.apache.dubbo.rpc.RpcContext.removeServerContext()}。
     */
    public static void removeServerContext() {
        org.apache.dubbo.rpc.RpcContext.removeServerContext();
    }

    /**
     * 移除上下文。具体调用 {@code org.apache.dubbo.rpc.RpcContext.removeContext()}。
     */
    public static void removeContext() {
        org.apache.dubbo.rpc.RpcContext.removeContext();
    }

    /** 由 {@code get} 查询的{@code org.apache.dubbo.rpc.RpcContext}。 */
    private org.apache.dubbo.rpc.RpcContext newRpcContext;

    /**
     * 构造时保存{@code newRpcContext}。
     */
    public RpcContext(org.apache.dubbo.rpc.RpcContext newRpcContext) {
        this.newRpcContext = newRpcContext;
    }

    /**
     * 读取请求。结果取自 {@code newRpcContext.getRequest()}。
     *
     * @return 请求
     */
    public Object getRequest() {
        return newRpcContext.getRequest();
    }

    /**
     * 读取请求。结果取自 {@code newRpcContext.getRequest(clazz)}。
     *
     * @param clazz Java类型
     * @return 请求
     */
    public <T> T getRequest(Class<T> clazz) {
        return newRpcContext.getRequest(clazz);
    }

    /**
     * 设置请求。具体调用 {@code newRpcContext.setRequest(request)}。
     *
     * @param request 请求
     */
    public void setRequest(Object request) {
        newRpcContext.setRequest(request);
    }

    /**
     * 读取响应。结果取自 {@code newRpcContext.getResponse()}。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response
     */
    public Object getResponse() {
        return newRpcContext.getResponse();
    }

    /**
     * 读取响应。结果取自 {@code newRpcContext.getResponse(clazz)}。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response or the response is not of the specified type
     * @param clazz Java类型
     */
    @SuppressWarnings("unchecked")
    public <T> T getResponse(Class<T> clazz) {
        return newRpcContext.getResponse(clazz);
    }

    /**
     * 设置响应。具体调用 {@code newRpcContext.setResponse(response)}。
     *
     * @param response 响应
     */
    public void setResponse(Object response) {
        newRpcContext.setResponse(response);
    }

    /**
     * 检查当前状态。判定条件为 {@code newRpcContext.isProviderSide()}。
     *
     * is provider side.
     *
     * @return provider side.
     */
    public boolean isProviderSide() {
        return newRpcContext.isProviderSide();
    }

    /**
     * 检查当前状态。判定条件为 {@code newRpcContext.isConsumerSide()}。
     *
     * is consumer side.
     *
     * @return consumer side.
     */
    public boolean isConsumerSide() {
        return newRpcContext.isConsumerSide();
    }

    /**
     * 读取URL集合。通过 {@code urls} 追加条目。
     *
     * @return URL集合
     */
    public List<URL> getUrls() {
        List<org.apache.dubbo.common.URL> newUrls = newRpcContext.getUrls();
        if (CollectionUtils.isNotEmpty(newUrls)) {
            List<URL> urls = new ArrayList<>(newUrls.size());
            for (org.apache.dubbo.common.URL newUrl : newUrls) {
                urls.add(new DelegateURL(newUrl));
            }
            return urls;
        }
        return Collections.emptyList();
    }

    /**
     * 设置URL集合。通过 {@code newUrls} 追加条目。
     *
     * @param urls URL集合
     */
    public void setUrls(List<URL> urls) {
        if (CollectionUtils.isNotEmpty(urls)) {
            List<org.apache.dubbo.common.URL> newUrls = new ArrayList<>(urls.size());
            for (URL url : urls) {
                newUrls.add(url.getOriginalURL());
            }
            newRpcContext.setUrls(newUrls);
        }
    }

    /**
     * 新建并返回 {@code DelegateURL}。读取URL。
     *
     * @return URL
     */
    public URL getUrl() {
        return new DelegateURL(newRpcContext.getUrl());
    }

    /**
     * 设置URL。具体调用 {@code newRpcContext.setUrl(url.getOriginalURL())}。
     *
     * @param url 本次操作使用的 URL
     */
    public void setUrl(URL url) {
        newRpcContext.setUrl(url.getOriginalURL());
    }

    /**
     * 读取方法名。结果取自 {@code newRpcContext.getMethodName()}。
     *
     * @return 方法名
     */
    public String getMethodName() {
        return newRpcContext.getMethodName();
    }

    /**
     * 设置方法名。具体调用 {@code newRpcContext.setMethodName(methodName)}。
     *
     * @param methodName 方法名
     */
    public void setMethodName(String methodName) {
        newRpcContext.setMethodName(methodName);
    }

    /**
     * 读取方法的形参类型数组。结果取自 {@code newRpcContext.getParameterTypes()}。
     *
     * @return 方法的形参类型数组
     */
    public Class<?>[] getParameterTypes() {
        return newRpcContext.getParameterTypes();
    }

    /**
     * 设置方法的形参类型数组。具体调用 {@code newRpcContext.setParameterTypes(parameterTypes)}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    public void setParameterTypes(Class<?>[] parameterTypes) {
        newRpcContext.setParameterTypes(parameterTypes);
    }

    /**
     * 读取实参数组。结果取自 {@code newRpcContext.getArguments()}。
     *
     * @return 实参数组
     */
    public Object[] getArguments() {
        return newRpcContext.getArguments();
    }

    /**
     * 设置实参数组。具体调用 {@code newRpcContext.setArguments(arguments)}。
     *
     * @param arguments 实参数组
     */
    public void setArguments(Object[] arguments) {
        newRpcContext.setArguments(arguments);
    }

    /**
     * 设置本地地址。相关处理委托给 {@code newRpcContext.setLocalAddress}。
     *
     * @param host 主机名
     * @param port 端口
     */
    public RpcContext setLocalAddress(String host, int port) {
        newRpcContext.setLocalAddress(host, port);
        return this;
    }

    /**
     * 读取本地地址。结果取自 {@code newRpcContext.getLocalAddress()}。
     *
     * get local address.
     *
     * @return local address
     */
    public InetSocketAddress getLocalAddress() {
        return newRpcContext.getLocalAddress();
    }

    /**
     * 设置本地地址。相关处理委托给 {@code newRpcContext.setLocalAddress}。
     *
     * @param address 地址
     */
    public RpcContext setLocalAddress(InetSocketAddress address) {
        newRpcContext.setLocalAddress(address);
        return this;
    }

    /**
     * 读取本地地址字符串。结果取自 {@code newRpcContext.getLocalAddressString()}。
     *
     * @return 本地地址字符串
     */
    public String getLocalAddressString() {
        return newRpcContext.getLocalAddressString();
    }

    /**
     * 读取本地主机名名称。结果取自 {@code newRpcContext.getLocalHostName()}。
     *
     * @return 本地主机名名称
     */
    public String getLocalHostName() {
        return newRpcContext.getLocalHostName();
    }

    /**
     * 设置对端地址。相关处理委托给 {@code newRpcContext.setRemoteAddress}。
     *
     * @param host 主机名
     * @param port 端口
     */
    public RpcContext setRemoteAddress(String host, int port) {
        newRpcContext.setRemoteAddress(host, port);
        return this;
    }

    /**
     * 读取对端地址。结果取自 {@code newRpcContext.getRemoteAddress()}。
     *
     * @return 对端地址
     */
    public InetSocketAddress getRemoteAddress() {
        return newRpcContext.getRemoteAddress();
    }

    /**
     * 设置对端地址。相关处理委托给 {@code newRpcContext.setRemoteAddress}。
     *
     * @param address 地址
     */
    public RpcContext setRemoteAddress(InetSocketAddress address) {
        newRpcContext.setRemoteAddress(address);
        return this;
    }

    /**
     * 读取远端地址字符串。结果取自 {@code newRpcContext.getRemoteAddressString()}。
     *
     * @return 远端地址字符串
     */
    public String getRemoteAddressString() {
        return newRpcContext.getRemoteAddressString();
    }

    /**
     * 读取远端主机名名称。结果取自 {@code newRpcContext.getRemoteHostName()}。
     *
     * @return 远端主机名名称
     */
    public String getRemoteHostName() {
        return newRpcContext.getRemoteHostName();
    }

    /**
     * 读取本地主机名。结果取自 {@code newRpcContext.getLocalHost()}。
     *
     * @return 本地主机名
     */
    public String getLocalHost() {
        return newRpcContext.getLocalHost();
    }

    /**
     * 读取本地端口。结果取自 {@code newRpcContext.getLocalPort()}。
     *
     * @return 本地端口
     */
    public int getLocalPort() {
        return newRpcContext.getLocalPort();
    }

    /**
     * 读取对端主机号。结果取自 {@code newRpcContext.getRemoteHost()}。
     *
     * @return 对端主机号
     */
    public String getRemoteHost() {
        return newRpcContext.getRemoteHost();
    }

    /**
     * 读取对端端口。结果取自 {@code newRpcContext.getRemotePort()}。
     *
     * @return 对端端口
     */
    public int getRemotePort() {
        return newRpcContext.getRemotePort();
    }

    /**
     * 读取调用附加项。结果取自 {@code newRpcContext.getAttachment(key)}。
     *
     * @param key 键
     * @return 调用附加项
     */
    public String getAttachment(String key) {
        return newRpcContext.getAttachment(key);
    }

    /**
     * 设置调用附加项。相关处理委托给 {@code newRpcContext.setAttachment}。
     *
     * @param key 键
     * @param value 值
     */
    public RpcContext setAttachment(String key, String value) {
        newRpcContext.setAttachment(key, value);
        return this;
    }

    /**
     * 移除调用附加项。相关处理委托给 {@code newRpcContext.removeAttachment}。
     *
     * @param key 键
     */
    public RpcContext removeAttachment(String key) {
        newRpcContext.removeAttachment(key);
        return this;
    }

    /**
     * 读取调用附加信息。结果取自 {@code newRpcContext.getAttachments()}。
     *
     * @return 调用附加信息
     */
    public Map<String, String> getAttachments() {
        return newRpcContext.getAttachments();
    }

    /**
     * 设置调用附加信息。相关处理委托给 {@code newRpcContext.setAttachments}。
     *
     * @param attachment 调用附加项
     */
    public RpcContext setAttachments(Map<String, String> attachment) {
        newRpcContext.setAttachments(attachment);
        return this;
    }

    /**
     * 清除调用附加信息。具体调用 {@code newRpcContext.clearAttachments()}。
     */
    public void clearAttachments() {
        newRpcContext.clearAttachments();
    }

    /**
     * 结果取自 {@code newRpcContext.get()}。
     *
     * get values.
     *
     * @return values
     */
    public Map<String, Object> get() {
        return newRpcContext.get();
    }

    /**
     * 相关处理委托给 {@code newRpcContext.set}。
     *
     * set value.
     *
     * @param key
     * @param value
     * @return context
     */
    public RpcContext set(String key, Object value) {
        newRpcContext.set(key, value);
        return this;
    }

    /**
     * 通过 {@code newRpcContext} 移除相应条目。
     *
     * @param key 键
     */
    public RpcContext remove(String key) {
        newRpcContext.remove(key);
        return this;
    }

    /**
     * 结果取自 {@code newRpcContext.get(key)}。
     *
     * @param key 键
     */
    public Object get(String key) {
        return newRpcContext.get(key);
    }

    /**
     * 新建并返回 {@code Invocation.CompatibleInvocation}。读取本次调用描述。
     *
     * @return 本次调用描述
     */
    public Invocation getInvocation() {
        return new Invocation.CompatibleInvocation(newRpcContext.getInvocation());
    }

    /**
     * 检查当前状态。判定条件为 {@code isProviderSide()}。
     *
     * @return 条件是否成立
     */
    @Deprecated
    public boolean isServerSide() {
        return isProviderSide();
    }

    /**
     * 检查当前状态。判定条件为 {@code isConsumerSide()}。
     *
     * @return 条件是否成立
     */
    @Deprecated
    public boolean isClientSide() {
        return isConsumerSide();
    }

    /**
     * 读取调用器。调用器为空时返回 {@code null}。
     *
     * @return 用于执行目标调用的 Invoker
     */
    @Deprecated
    public Invoker<?> getInvoker() {
        org.apache.dubbo.rpc.Invoker<?> invoker = newRpcContext.getInvoker();
        if (invoker == null) {
            return null;
        }
        return new Invoker.CompatibleInvoker<>(invoker);
    }

    /**
     * 读取候选调用器集合。
     * {@code CollectionUtils.isEmpty(invokers)} 成立时返回 {@code Collections.emptyList()}。
     *
     * @return 候选调用器集合
     */
    @Deprecated
    public List<Invoker<?>> getInvokers() {
        List<org.apache.dubbo.rpc.Invoker<?>> invokers = newRpcContext.getInvokers();
        if (CollectionUtils.isEmpty(invokers)) {
            return Collections.emptyList();
        }
        return invokers.stream().map(Invoker.CompatibleInvoker::new).collect(Collectors.toList());
    }
    /**
     * 其中设置调用附加项的步骤交给 {@link #setAttachment}。
     *
     * Async invocation. Timeout will be handled even if <code>Future.get()</code> is not called.
     *
     * @param callable
     * @return get the return result from <code>future.get()</code>
     */
    @SuppressWarnings("unchecked")
    public <T> Future<T> asyncCall(Callable<T> callable) {
        try {
            try {
                setAttachment(Constants.ASYNC_KEY, Boolean.TRUE.toString());
                final T o = callable.call();
                // local invoke will return directly
                if (o != null) {
                    FutureTask<T> f = new FutureTask<>(new Callable<T>() {
                        @Override
                        public T call() throws Exception {
                            return o;
                        }
                    });
                    f.run();
                    return f;
                } else {

                }
            } catch (Exception e) {
                throw new RpcException(e);
            } finally {
                removeAttachment(Constants.ASYNC_KEY);
            }
        } catch (final RpcException e) {
            return new Future<T>() {
                @Override
                public boolean cancel(boolean mayInterruptIfRunning) {
                    return false;
                }

                @Override
                public boolean isCancelled() {
                    return false;
                }

                @Override
                public boolean isDone() {
                    return true;
                }

                @Override
                public T get() throws InterruptedException, ExecutionException {
                    throw new ExecutionException(e.getCause());
                }

                @Override
                public T get(long timeout, TimeUnit unit)
                        throws InterruptedException, ExecutionException, TimeoutException {
                    return get();
                }
            };
        }
        return ((Future<T>) getContext().getFuture());
    }

    /**
     * 其中设置调用附加项的步骤交给 {@link #setAttachment}。
     *
     * one way async call, send request only, and result is not required
     *
     * @param runnable
     */
    public void asyncCall(Runnable runnable) {
        try {
            setAttachment(Constants.RETURN_KEY, Boolean.FALSE.toString());
            runnable.run();
        } catch (Throwable e) {
            // FIXME should put exception in future?
            throw new RpcException("oneway call error ." + e.getMessage(), e);
        } finally {
            removeAttachment(Constants.RETURN_KEY);
        }
    }

    /**
     * 读取异步结果。{@code completableFuture}为空时返回 {@code null}。
     *
     * @return 异步结果
     */
    public <T> Future<T> getFuture() {
        CompletableFuture completableFuture = FutureContext.getContext().getCompatibleCompletableFuture();
        if (completableFuture == null) {
            return null;
        }
        return new FutureAdapter(completableFuture);
    }

    /**
     * 设置异步结果。
     * 具体调用 {@code FutureContext.getContext().setCompatibleFuture(future)}。
     *
     * @param future 异步结果
     */
    public void setFuture(CompletableFuture<?> future) {
        FutureContext.getContext().setCompatibleFuture(future);
    }
}
