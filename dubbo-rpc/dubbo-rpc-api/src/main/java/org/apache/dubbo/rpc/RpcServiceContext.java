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

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.NetUtils;
import org.apache.dubbo.common.utils.StringUtils;

import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

import static org.apache.dubbo.common.constants.CommonConstants.CONSUMER_SIDE;
import static org.apache.dubbo.common.constants.CommonConstants.PROVIDER_SIDE;
import static org.apache.dubbo.rpc.Constants.ASYNC_KEY;
import static org.apache.dubbo.rpc.Constants.RETURN_KEY;

/**
 * RPC 调用中的 {@code RpcServiceContext}。
 * 承接 {@link org.apache.dubbo.rpc.RpcContext} 的约定。
 */
public class RpcServiceContext extends RpcContext {

    protected RpcServiceContext() {}

    // RPC service context updated before each service call.
    /** 消费者URL。由 {@link #setConsumerUrl} 更新，{@link #getConsumerUrl} 读取。 */
    private URL consumerUrl;

    /** URL集合。由 {@link #setUrls} 更新的状态。 */
    private List<URL> urls;

    /** URL。由 {@link #setUrl} 更新，{@link #getUrl} 读取。 */
    private URL url;

    /** 方法名。由 {@link #setMethodName} 更新，{@link #getMethodName} 读取。 */
    private String methodName;

    /** 方法的形参类型数组。由 {@link #setParameterTypes} 更新，{@link #getParameterTypes} 读取。 */
    private Class<?>[] parameterTypes;

    /** 实参数组。由 {@link #setArguments} 更新，{@link #getArguments} 读取。 */
    private Object[] arguments;

    /** 本地地址。由 {@code setLocalAddress} 更新，{@link #getLocalAddress} 读取。 */
    private InetSocketAddress localAddress;

    /** 对端地址。由 {@code setRemoteAddress} 更新，{@link #getRemoteAddress} 读取。 */
    private InetSocketAddress remoteAddress;

    /** 远端应用名称。由 {@link #setRemoteApplicationName} 更新，{@link #getRemoteApplicationName} 读取。 */
    private String remoteApplicationName;

    /** 由 {@link #setLocalInvoke} 更新，{@link #getLocalInvoke} 读取。 */
    private Boolean localInvoke;

    /** 候选调用器集合。由 {@link #setInvokers} 更新的状态。 */
    @Deprecated
    private List<Invoker<?>> invokers;

    /** 调用器。由 {@link #setInvoker} 更新，{@link #getInvoker} 读取。 */
    @Deprecated
    private Invoker<?> invoker;

    /** 本次调用描述。由 {@link #setInvocation} 更新，{@link #getInvocation} 读取。 */
    @Deprecated
    private Invocation invocation;

    // now we don't use the 'values' map to hold these objects
    // we want these objects to be as generic as possible
    /** 请求。由 {@link #setRequest} 更新，{@code getRequest} 读取。 */
    private Object request;

    /** 响应。由 {@link #setResponse} 更新，{@code getResponse} 读取。 */
    private Object response;

    /** 由 {@link #setNeedPrintRouterSnapshot} 更新，{@link #isNeedPrintRouterSnapshot} 读取。 */
    private boolean needPrintRouterSnapshot;

    /**
     * 读取请求。
     *
     * Get the request object of the underlying RPC protocol, e.g. HttpServletRequest
     *
     * @return null if the underlying protocol doesn't provide support for getting request
     * @see org.apache.dubbo.rpc.RpcContext#getRequest()
     */
    @Override
    public Object getRequest() {
        return request;
    }

    /**
     * 设置请求。
     *
     * @param request 请求
     * @see org.apache.dubbo.rpc.RpcContext#setRequest
     */
    @Override
    public void setRequest(Object request) {
        this.request = request;
    }

    /**
     * 读取请求。相关处理委托给 {@code clazz.isAssignableFrom}。
     *
     * Get the request object of the underlying RPC protocol, e.g. HttpServletRequest
     *
     * @return null if the underlying protocol doesn't provide support for getting request or the request is not of the specified type
     * @param clazz Java类型
     * @see org.apache.dubbo.rpc.RpcContext#getRequest(Class)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getRequest(Class<T> clazz) {
        return (request != null && clazz.isAssignableFrom(request.getClass())) ? (T) request : null;
    }

    /**
     * 读取响应。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response
     * @see org.apache.dubbo.rpc.RpcContext#getResponse()
     */
    @Override
    public Object getResponse() {
        return response;
    }

    /**
     * 设置响应。
     *
     * @param response 响应
     * @see org.apache.dubbo.rpc.RpcContext#setResponse
     */
    @Override
    public void setResponse(Object response) {
        this.response = response;
    }

    /**
     * 读取响应。相关处理委托给 {@code clazz.isAssignableFrom}。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response or the response is not of the specified type
     * @param clazz Java类型
     * @see org.apache.dubbo.rpc.RpcContext#getResponse(Class)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T getResponse(Class<T> clazz) {
        return (response != null && clazz.isAssignableFrom(response.getClass())) ? (T) response : null;
    }

    /**
     * 检查当前状态。判定条件为 {@code !isConsumerSide()}。
     *
     * is provider side.
     *
     * @return provider side.
     * @see org.apache.dubbo.rpc.RpcContext#isProviderSide
     */
    @Override
    public boolean isProviderSide() {
        return !isConsumerSide();
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code getUrl().getSide(PROVIDER_SIDE).equals(CONSUMER_SIDE)}。
     *
     * is consumer side.
     *
     * @return consumer side.
     * @see org.apache.dubbo.rpc.RpcContext#isConsumerSide
     */
    @Override
    public boolean isConsumerSide() {
        return getUrl().getSide(PROVIDER_SIDE).equals(CONSUMER_SIDE);
    }

    /**
     * 结果取自 {@code FutureContext.getContext().getCompletableFuture()}。
     *
     * get CompletableFuture.
     *
     * @param <T>
     * @return future
     * @see org.apache.dubbo.rpc.RpcContext#getCompletableFuture
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> CompletableFuture<T> getCompletableFuture() {
        return FutureContext.getContext().getCompletableFuture();
    }

    /**
     * 读取异步结果。结果取自 {@code FutureContext.getContext().getCompletableFuture()}。
     *
     * get future.
     *
     * @param <T>
     * @return future
     * @see org.apache.dubbo.rpc.RpcContext#getFuture
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> Future<T> getFuture() {
        return FutureContext.getContext().getCompletableFuture();
    }

    /**
     * 设置异步结果。具体调用 {@code FutureContext.getContext().setFuture(future)}。
     *
     * set future.
     *
     * @param future
     * @see org.apache.dubbo.rpc.RpcContext#setFuture
     */
    @Override
    public void setFuture(CompletableFuture<?> future) {
        FutureContext.getContext().setFuture(future);
    }

    /**
     * 读取URL集合。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getUrls
     */
    @Override
    public List<URL> getUrls() {
        return urls == null && url != null ? Arrays.asList(url) : urls;
    }

    /**
     * 设置URL集合。
     *
     * @param urls URL集合
     * @see org.apache.dubbo.rpc.RpcContext#setUrls
     */
    @Override
    public void setUrls(List<URL> urls) {
        this.urls = urls;
        if (!urls.isEmpty()) {
            this.url = urls.get(0);
        }
    }

    /**
     * 读取URL。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getUrl
     */
    @Override
    public URL getUrl() {
        return url;
    }

    /**
     * 设置URL。
     *
     * @param url 本次操作使用的 URL
     * @see org.apache.dubbo.rpc.RpcContext#setUrl
     */
    @Override
    public void setUrl(URL url) {
        this.url = url;
    }

    /**
     * 读取方法名。
     *
     * get method name.
     *
     * @return method name.
     * @see org.apache.dubbo.rpc.RpcContext#getMethodName
     */
    @Override
    public String getMethodName() {
        return methodName;
    }

    /**
     * 设置方法名。
     *
     * @param methodName 方法名
     * @see org.apache.dubbo.rpc.RpcContext#setMethodName
     */
    @Override
    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    /**
     * 读取方法的形参类型数组。
     *
     * get parameter types.
     *
     * @serial
     * @see org.apache.dubbo.rpc.RpcContext#getParameterTypes
     */
    @Override
    public Class<?>[] getParameterTypes() {
        return parameterTypes;
    }

    /**
     * 设置方法的形参类型数组。
     *
     * @param parameterTypes 方法的形参类型数组
     * @see org.apache.dubbo.rpc.RpcContext#setParameterTypes
     */
    @Override
    public void setParameterTypes(Class<?>[] parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    /**
     * 读取实参数组。
     *
     * get arguments.
     *
     * @return arguments.
     * @see org.apache.dubbo.rpc.RpcContext#getArguments
     */
    @Override
    public Object[] getArguments() {
        return arguments;
    }

    /**
     * 设置实参数组。
     *
     * @param arguments 实参数组
     * @see org.apache.dubbo.rpc.RpcContext#setArguments
     */
    @Override
    public void setArguments(Object[] arguments) {
        this.arguments = arguments;
    }

    /**
     * 设置本地地址。相关处理委托给 {@code InetSocketAddress.createUnresolved}。
     *
     * set local address.
     *
     * @param host
     * @param port
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setLocalAddress(String,int)
     */
    @Override
    public RpcServiceContext setLocalAddress(String host, int port) {
        if (port < 0) {
            port = 0;
        }
        this.localAddress = InetSocketAddress.createUnresolved(host, port);
        return this;
    }

    /**
     * 读取本地地址。
     *
     * get local address.
     *
     * @return local address
     * @see org.apache.dubbo.rpc.RpcContext#getLocalAddress
     */
    @Override
    public InetSocketAddress getLocalAddress() {
        return localAddress;
    }

    /**
     * 将 {@code address} 保存到字段 {@code localAddress}。返回当前对象以便连续配置。
     *
     * set local address.
     *
     * @param address
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setLocalAddress(java.net.InetSocketAddress)
     */
    @Override
    public RpcServiceContext setLocalAddress(InetSocketAddress address) {
        this.localAddress = address;
        return this;
    }

    /**
     * 读取本地地址字符串。结果取自 {@code getLocalHost() + ":" + getLocalPort()}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getLocalAddressString
     */
    @Override
    public String getLocalAddressString() {
        return getLocalHost() + ":" + getLocalPort();
    }

    /**
     * 读取本地主机名名称。{@code StringUtils.isEmpty(host)} 成立时返回 {@code getLocalHost()}。
     *
     * get local host name.
     *
     * @return local host name
     * @see org.apache.dubbo.rpc.RpcContext#getLocalHostName
     */
    @Override
    public String getLocalHostName() {
        String host = localAddress == null ? null : localAddress.getHostName();
        if (StringUtils.isEmpty(host)) {
            return getLocalHost();
        }
        return host;
    }

    /**
     * 设置对端地址。相关处理委托给 {@code InetSocketAddress.createUnresolved}。
     *
     * set remote address.
     *
     * @param host
     * @param port
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setRemoteAddress(String,int)
     */
    @Override
    public RpcServiceContext setRemoteAddress(String host, int port) {
        if (port < 0) {
            port = 0;
        }
        this.remoteAddress = InetSocketAddress.createUnresolved(host, port);
        return this;
    }

    /**
     * 读取对端地址。
     *
     * get remote address.
     *
     * @return remote address
     * @see org.apache.dubbo.rpc.RpcContext#getRemoteAddress
     */
    @Override
    public InetSocketAddress getRemoteAddress() {
        return remoteAddress;
    }

    /**
     * 将 {@code address} 保存到字段 {@code remoteAddress}。返回当前对象以便连续配置。
     *
     * set remote address.
     *
     * @param address
     * @return context
     * @see org.apache.dubbo.rpc.RpcContext#setRemoteAddress(java.net.InetSocketAddress)
     */
    @Override
    public RpcServiceContext setRemoteAddress(InetSocketAddress address) {
        this.remoteAddress = address;
        return this;
    }

    /**
     * 读取远端应用名称。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getRemoteApplicationName
     */
    @Override
    public String getRemoteApplicationName() {
        return remoteApplicationName;
    }

    /**
     * 设置远端应用名称。返回当前对象以便连续配置。
     *
     * @param remoteApplicationName 远端应用名称
     * @see org.apache.dubbo.rpc.RpcContext#setRemoteApplicationName
     */
    @Override
    public RpcServiceContext setRemoteApplicationName(String remoteApplicationName) {
        this.remoteApplicationName = remoteApplicationName;
        return this;
    }

    /**
     * 读取远端地址字符串。结果取自 {@code getRemoteHost() + ":" + getRemotePort()}。
     *
     * get remote address string.
     *
     * @return remote address string.
     * @see org.apache.dubbo.rpc.RpcContext#getRemoteAddressString
     */
    @Override
    public String getRemoteAddressString() {
        return getRemoteHost() + ":" + getRemotePort();
    }

    /**
     * 读取远端主机名名称。相关处理委托给 {@code remoteAddress.getHostName}。
     *
     * get remote host name.
     *
     * @return remote host name
     * @see org.apache.dubbo.rpc.RpcContext#getRemoteHostName
     */
    @Override
    public String getRemoteHostName() {
        return remoteAddress == null ? null : remoteAddress.getHostName();
    }

    /**
     * 读取本地主机名。
     * {@code host == null || host.length() == 0} 成立时返回 {@code NetUtils.getLocalHost()}。
     *
     * get local host.
     *
     * @return local host
     * @see org.apache.dubbo.rpc.RpcContext#getLocalHost
     */
    @Override
    public String getLocalHost() {
        String host = localAddress == null
                ? null
                : localAddress.getAddress() == null
                        ? localAddress.getHostName()
                        : NetUtils.filterLocalHost(localAddress.getAddress().getHostAddress());
        if (host == null || host.length() == 0) {
            return NetUtils.getLocalHost();
        }
        return host;
    }

    /**
     * 读取本地端口。相关处理委托给 {@code localAddress.getPort}。
     *
     * get local port.
     *
     * @return port
     * @see org.apache.dubbo.rpc.RpcContext#getLocalPort
     */
    @Override
    public int getLocalPort() {
        return localAddress == null ? 0 : localAddress.getPort();
    }

    /**
     * 读取对端主机号。相关处理委托给 {@code remoteAddress.getAddress}。
     *
     * get remote host.
     *
     * @return remote host
     * @see org.apache.dubbo.rpc.RpcContext#getRemoteHost
     */
    @Override
    public String getRemoteHost() {
        return remoteAddress == null
                ? null
                : remoteAddress.getAddress() == null
                        ? remoteAddress.getHostName()
                        : NetUtils.filterLocalHost(remoteAddress.getAddress().getHostAddress());
    }

    /**
     * 读取对端端口。相关处理委托给 {@code remoteAddress.getPort}。
     *
     * get remote port.
     *
     * @return remote port
     * @see org.apache.dubbo.rpc.RpcContext#getRemotePort
     */
    @Override
    public int getRemotePort() {
        return remoteAddress == null ? 0 : remoteAddress.getPort();
    }

    /**
     * 检查当前状态。判定条件为 {@code isProviderSide()}。
     *
     * @deprecated Replace to isProviderSide()
     * @see org.apache.dubbo.rpc.RpcContext#isServerSide
     */
    @Override
    @Deprecated
    public boolean isServerSide() {
        return isProviderSide();
    }

    /**
     * 检查当前状态。判定条件为 {@code isConsumerSide()}。
     *
     * @deprecated Replace to isConsumerSide()
     * @see org.apache.dubbo.rpc.RpcContext#isClientSide
     */
    @Override
    @Deprecated
    public boolean isClientSide() {
        return isConsumerSide();
    }

    /**
     * 读取候选调用器集合。
     *
     * @deprecated Replace to getUrls()
     * @see org.apache.dubbo.rpc.RpcContext#getInvokers
     */
    @Override
    @Deprecated
    @SuppressWarnings({"unchecked", "rawtypes"})
    public List<Invoker<?>> getInvokers() {
        return invokers == null && invoker != null ? (List) Arrays.asList(invoker) : invokers;
    }

    /**
     * 设置候选调用器集合。其中设置URL集合的步骤交给 {@link #setUrls}。
     *
     * @param invokers 候选调用器集合
     * @see org.apache.dubbo.rpc.RpcContext#setInvokers
     */
    @Override
    public RpcServiceContext setInvokers(List<Invoker<?>> invokers) {
        this.invokers = invokers;
        if (CollectionUtils.isNotEmpty(invokers)) {
            List<URL> urls = new ArrayList<>(invokers.size());
            for (Invoker<?> invoker : invokers) {
                urls.add(invoker.getUrl());
            }
            setUrls(urls);
        }
        return this;
    }

    /**
     * 读取调用器。
     *
     * @deprecated Replace to getUrl()
     * @see org.apache.dubbo.rpc.RpcContext#getInvoker
     */
    @Override
    @Deprecated
    public Invoker<?> getInvoker() {
        return invoker;
    }

    /**
     * 设置调用器。其中设置URL的步骤交给 {@link #setUrl}。
     *
     * @param invoker 调用器
     * @see org.apache.dubbo.rpc.RpcContext#setInvoker
     */
    @Override
    public RpcServiceContext setInvoker(Invoker<?> invoker) {
        this.invoker = invoker;
        if (invoker != null) {
            setUrl(invoker.getUrl());
        }
        return this;
    }

    /**
     * 读取本次调用描述。
     *
     * @deprecated Replace to getMethodName(), getParameterTypes(), getArguments()
     * @see org.apache.dubbo.rpc.RpcContext#getInvocation
     */
    @Override
    @Deprecated
    public Invocation getInvocation() {
        return invocation;
    }

    /**
     * 设置本次调用描述。其中设置方法名的步骤交给 {@link #setMethodName}。
     *
     * @param invocation 本次调用描述
     * @see org.apache.dubbo.rpc.RpcContext#setInvocation
     */
    @Override
    public RpcServiceContext setInvocation(Invocation invocation) {
        this.invocation = invocation;
        if (invocation != null) {
            setMethodName(invocation.getMethodName());
            setParameterTypes(invocation.getParameterTypes());
            setArguments(invocation.getArguments());
        }
        return this;
    }

    /**
     * 相关处理委托给 {@code CompletableFuture.completedFuture}。
     *
     * Async invocation. Timeout will be handled even if <code>Future.get()</code> is not called.
     *
     * @param callable
     * @return get the return result from <code>future.get()</code>
     * @see org.apache.dubbo.rpc.RpcContext#asyncCall(java.util.concurrent.Callable)
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> CompletableFuture<T> asyncCall(Callable<T> callable) {
        try {
            try {
                setAttachment(ASYNC_KEY, Boolean.TRUE.toString());
                final T o = callable.call();
                // local invoke will return directly
                if (o != null) {
                    if (o instanceof CompletableFuture) {
                        return (CompletableFuture<T>) o;
                    }
                    return CompletableFuture.completedFuture(o);
                } else {
                    // The service has a normal sync method signature, should get future from RpcContext.
                }
            } catch (Exception e) {
                throw new RpcException(e);
            } finally {
                removeAttachment(ASYNC_KEY);
            }
        } catch (final RpcException e) {
            CompletableFuture<T> exceptionFuture = new CompletableFuture<>();
            exceptionFuture.completeExceptionally(e);
            return exceptionFuture;
        }
        return ((CompletableFuture<T>) getServiceContext().getFuture());
    }

    /**
     * 相关处理委托给 {@code runnable.run}。
     *
     * one way async call, send request only, and result is not required
     *
     * @param runnable
     * @see org.apache.dubbo.rpc.RpcContext
     */
    @Override
    public void asyncCall(Runnable runnable) {
        try {
            setAttachment(RETURN_KEY, Boolean.FALSE.toString());
            runnable.run();
        } catch (Throwable e) {
            // FIXME should put exception in future?
            throw new RpcException("oneway call error ." + e.getMessage(), e);
        } finally {
            removeAttachment(RETURN_KEY);
        }
    }

    /**
     * 读取分组。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getGroup
     */
    @Override
    public String getGroup() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getGroup();
    }

    /**
     * 读取版本。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getVersion
     */
    @Override
    public String getVersion() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getVersion();
    }

    /**
     * 读取接口全名。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getInterfaceName
     */
    @Override
    public String getInterfaceName() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getServiceInterface();
    }

    /**
     * 读取协议。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getProtocol
     */
    @Override
    public String getProtocol() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getProtocol();
    }

    /**
     * 读取服务键。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getServiceKey
     */
    @Override
    public String getServiceKey() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getServiceKey();
    }

    /**
     * 读取带协议的服务键。消费者URL为空时返回 {@code null}。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getProtocolServiceKey
     */
    @Override
    public String getProtocolServiceKey() {
        if (consumerUrl == null) {
            return null;
        }
        return consumerUrl.getProtocolServiceKey();
    }

    /**
     * 读取消费者URL。
     *
     * @see org.apache.dubbo.rpc.RpcContext#getConsumerUrl
     */
    @Override
    public URL getConsumerUrl() {
        return consumerUrl;
    }

    /**
     * 设置消费者URL。
     *
     * @param consumerUrl 消费者URL
     * @see org.apache.dubbo.rpc.RpcContext#setConsumerUrl
     */
    @Override
    public void setConsumerUrl(URL consumerUrl) {
        this.consumerUrl = consumerUrl;
    }

    /**
     * 返回字段 {@code needPrintRouterSnapshot}。
     *
     * @return 条件是否成立
     */
    public boolean isNeedPrintRouterSnapshot() {
        return needPrintRouterSnapshot;
    }

    /**
     * 将 {@code needPrintRouterSnapshot} 保存到字段 {@code needPrintRouterSnapshot}。
     */
    public void setNeedPrintRouterSnapshot(boolean needPrintRouterSnapshot) {
        this.needPrintRouterSnapshot = needPrintRouterSnapshot;
    }

    /**
     * 将 {@code localInvoke} 保存到字段 {@code localInvoke}。返回当前对象以便连续配置。
     */
    public RpcServiceContext setLocalInvoke(Boolean localInvoke) {
        this.localInvoke = localInvoke;
        return this;
    }

    /**
     * 返回字段 {@code localInvoke}。
     *
     * @return 布尔结果
     */
    public Boolean getLocalInvoke() {
        return this.localInvoke;
    }

    /**
     * Only part of the properties are copied, the others are either not used currently or can be got from invocation.
     * Also see {@link RpcContextAttachment#copyOf(boolean)}
     *
     * @param needCopy
     * @return a shallow copy of RpcServiceContext
     */
    public RpcServiceContext copyOf(boolean needCopy) {
        if (needCopy) {
            RpcServiceContext copy = new RpcServiceContext();
            copy.arguments = this.arguments;
            copy.consumerUrl = this.consumerUrl;
            copy.invocation = this.invocation;
            copy.invokers = this.invokers;
            copy.invoker = this.invoker;
            copy.localAddress = this.localAddress;
            copy.methodName = this.methodName;
            copy.needPrintRouterSnapshot = this.needPrintRouterSnapshot;
            copy.parameterTypes = this.parameterTypes;
            copy.remoteAddress = this.remoteAddress;
            copy.remoteApplicationName = this.remoteApplicationName;
            copy.request = this.request;
            copy.response = this.response;
            copy.url = this.url;
            copy.urls = this.urls;
            return copy;
        } else {
            return this;
        }
    }
}
