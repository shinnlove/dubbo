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

import org.apache.dubbo.common.Experimental;
import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.threadlocal.InternalThreadLocal;
import org.apache.dubbo.common.utils.StringUtils;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;

/**
 * 保存一次调用在当前执行上下文中的信息，如远端地址、服务身份和附加项。嵌套调用前后可保存并恢复上下文。
 *
 * Thread local context. (API, ThreadLocal, ThreadSafe)
 * <p>
 * Note: RpcContext is a temporary state holder. States in RpcContext changes every time when request is sent or received.
 * <p/>
 * There are four kinds of RpcContext, which are ServerContext, ClientAttachment, ServerAttachment and ServiceContext.
 * <p/>
 * ServiceContext: Using to pass environment parameters in the whole invocation. For example, `remotingApplicationName`,
 * `remoteAddress`, etc. {@link RpcServiceContext}
 * ClientAttachment, ServerAttachment and ServiceContext are using to transfer attachments.
 * Imaging a situation like this, A is calling B, and B will call C, after that, B wants to return some attachments back to A.
 * ClientAttachment is using to pass attachments to next hop as a consumer. ( A --> B , in A side)
 * ServerAttachment is using to fetch attachments from previous hop as a provider. ( A --> B , in B side)
 * ServerContext is using to return some attachments back to client as a provider. ( A <-- B , in B side)
 * The reason why using `ServiceContext` is to make API compatible with previous.
 *
 * @export
 * @see org.apache.dubbo.rpc.filter.ContextFilter
 */
public class RpcContext {

    private static final RpcContext AGENT = new RpcContext();

    /**
     * use internal thread local to improve performance
     */
    private static final InternalThreadLocal<RpcContextAttachment> CLIENT_RESPONSE_LOCAL =
            new InternalThreadLocal<RpcContextAttachment>() {
                @Override
                protected RpcContextAttachment initialValue() {
                    return new RpcContextAttachment();
                }
            };

    private static final InternalThreadLocal<RpcContextAttachment> SERVER_RESPONSE_LOCAL =
            new InternalThreadLocal<RpcContextAttachment>() {
                @Override
                protected RpcContextAttachment initialValue() {
                    return new RpcContextAttachment();
                }
            };

    private static final InternalThreadLocal<RpcContextAttachment> CLIENT_ATTACHMENT =
            new InternalThreadLocal<RpcContextAttachment>() {
                @Override
                protected RpcContextAttachment initialValue() {
                    return new RpcContextAttachment();
                }
            };

    private static final InternalThreadLocal<RpcContextAttachment> SERVER_ATTACHMENT =
            new InternalThreadLocal<RpcContextAttachment>() {
                @Override
                protected RpcContextAttachment initialValue() {
                    return new RpcContextAttachment();
                }
            };

    private static final InternalThreadLocal<RpcServiceContext> SERVICE_CONTEXT =
            new InternalThreadLocal<RpcServiceContext>() {
                @Override
                protected RpcServiceContext initialValue() {
                    return new RpcServiceContext();
                }
            };

    /**
     * use by cancel call
     */
    private static final InternalThreadLocal<CancellationContext> CANCELLATION_CONTEXT =
            new InternalThreadLocal<CancellationContext>() {
                @Override
                protected CancellationContext initialValue() {
                    return new CancellationContext();
                }
            };

    /**
     * 读取取消信号上下文。结果取自 {@code CANCELLATION_CONTEXT.get()}。
     *
     * @return 取消信号上下文
     */
    public static CancellationContext getCancellationContext() {
        return CANCELLATION_CONTEXT.get();
    }

    /**
     * 移除取消信号上下文。具体调用 {@code CANCELLATION_CONTEXT.remove()}。
     */
    public static void removeCancellationContext() {
        CANCELLATION_CONTEXT.remove();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code CANCELLATION_CONTEXT.set(oldContext)}。
     */
    public static void restoreCancellationContext(CancellationContext oldContext) {
        CANCELLATION_CONTEXT.set(oldContext);
    }

    /** 由 {@link #clearAfterEachInvoke} 更新，{@link #canRemove} 读取。 */
    private boolean remove = true;

    protected RpcContext() {}

    /**
     * 新建并返回 {@code RpcServerContextAttachment}。读取服务端上下文。
     *
     * get server side context. ( A <-- B , in B side)
     *
     * @return server context
     */
    public static RpcContextAttachment getServerContext() {
        return new RpcServerContextAttachment();
    }

    /**
     * 读取客户端响应上下文。结果取自 {@code CLIENT_RESPONSE_LOCAL.get()}。
     *
     * remove server side context.
     *
     * @see org.apache.dubbo.rpc.filter.ContextFilter
     * @return 客户端响应上下文
     */
    public static RpcContextAttachment getClientResponseContext() {
        return CLIENT_RESPONSE_LOCAL.get();
    }

    /**
     * 读取服务端响应上下文。结果取自 {@code SERVER_RESPONSE_LOCAL.get()}。
     *
     * @return 服务端响应上下文
     */
    public static RpcContextAttachment getServerResponseContext() {
        return SERVER_RESPONSE_LOCAL.get();
    }

    /**
     * 移除客户端响应上下文。具体调用 {@code CLIENT_RESPONSE_LOCAL.remove()}。
     */
    public static void removeClientResponseContext() {
        CLIENT_RESPONSE_LOCAL.remove();
    }

    /**
     * 移除服务端响应上下文。具体调用 {@code SERVER_RESPONSE_LOCAL.remove()}。
     */
    public static void removeServerResponseContext() {
        SERVER_RESPONSE_LOCAL.remove();
    }

    /**
     * 返回字段 {@code AGENT}。
     *
     * get context.
     *
     * @return context
     */
    @Deprecated
    public static RpcContext getContext() {
        return AGENT;
    }

    /**
     * 读取客户端调用附加项。结果取自 {@code CLIENT_ATTACHMENT.get()}。
     *
     * get consumer side attachment ( A --> B , in A side)
     *
     * @return context
     */
    public static RpcContextAttachment getClientAttachment() {
        return CLIENT_ATTACHMENT.get();
    }

    /**
     * 读取服务端调用附加项。结果取自 {@code SERVER_ATTACHMENT.get()}。
     *
     * get provider side attachment from consumer ( A --> B , in B side)
     *
     * @return context
     */
    public static RpcContextAttachment getServerAttachment() {
        return SERVER_ATTACHMENT.get();
    }

    /**
     * 移除服务端上下文。通过 {@code rpcContextAttachment} 移除相应条目。
     */
    public static void removeServerContext() {
        RpcContextAttachment rpcContextAttachment = RpcContext.getServerContext();
        for (String key : rpcContextAttachment.attachments.keySet()) {
            rpcContextAttachment.remove(key);
        }
    }

    /**
     * 返回字段 {@code remove}。
     *
     * @return 条件是否成立
     */
    public boolean canRemove() {
        return remove;
    }

    /**
     * 将 {@code remove} 保存到字段 {@code remove}。
     */
    public void clearAfterEachInvoke(boolean remove) {
        this.remove = remove;
    }

    /**
     * 读取服务上下文。结果取自 {@code SERVICE_CONTEXT.get()}。
     *
     * Using to pass environment parameters in the whole invocation. For example, `remotingApplicationName`,
     * `remoteAddress`, etc. {@link RpcServiceContext}
     *
     * @return context
     */
    public static RpcServiceContext getServiceContext() {
        return SERVICE_CONTEXT.get();
    }

    /**
     * 读取当前服务上下文。结果取自 {@code SERVICE_CONTEXT.getWithoutInitialize()}。
     *
     * @return 当前服务上下文
     */
    public static RpcServiceContext getCurrentServiceContext() {
        return SERVICE_CONTEXT.getWithoutInitialize();
    }

    /**
     * 移除服务上下文。具体调用 {@code SERVICE_CONTEXT.remove()}。
     */
    public static void removeServiceContext() {
        SERVICE_CONTEXT.remove();
    }

    /**
     * 移除客户端调用附加项。通过 {@code CLIENT_ATTACHMENT} 移除相应条目。
     */
    public static void removeClientAttachment() {
        if (CLIENT_ATTACHMENT.get().canRemove()) {
            CLIENT_ATTACHMENT.remove();
        }
    }

    /**
     * 移除服务端调用附加项。通过 {@code SERVER_ATTACHMENT} 移除相应条目。
     */
    public static void removeServerAttachment() {
        if (SERVER_ATTACHMENT.get().canRemove()) {
            SERVER_ATTACHMENT.remove();
        }
    }

    /**
     * 移除上下文。通过 {@code CLIENT_ATTACHMENT} 移除相应条目。
     *
     * customized for internal use.
     */
    public static void removeContext() {
        if (CLIENT_ATTACHMENT.get().canRemove()) {
            CLIENT_ATTACHMENT.remove();
        }
        if (SERVER_ATTACHMENT.get().canRemove()) {
            SERVER_ATTACHMENT.remove();
        }
        CLIENT_RESPONSE_LOCAL.remove();
        SERVER_RESPONSE_LOCAL.remove();
        SERVICE_CONTEXT.remove();
        CANCELLATION_CONTEXT.remove();
    }

    /**
     * 读取请求。结果取自 {@code SERVICE_CONTEXT.get().getRequest()}。
     *
     * Get the request object of the underlying RPC protocol, e.g. HttpServletRequest
     *
     * @return null if the underlying protocol doesn't provide support for getting request
     */
    public Object getRequest() {
        return SERVICE_CONTEXT.get().getRequest();
    }

    /**
     * 设置请求。具体调用 {@code SERVICE_CONTEXT.get().setRequest(request)}。
     *
     * @param request 请求
     */
    public void setRequest(Object request) {
        SERVICE_CONTEXT.get().setRequest(request);
    }

    /**
     * 读取请求。结果取自 {@code SERVICE_CONTEXT.get().getRequest(clazz)}。
     *
     * Get the request object of the underlying RPC protocol, e.g. HttpServletRequest
     *
     * @return null if the underlying protocol doesn't provide support for getting request or the request is not of the specified type
     * @param <T> 此方法使用的类型参数
     * @param clazz Java类型
     */
    @SuppressWarnings("unchecked")
    public <T> T getRequest(Class<T> clazz) {
        return SERVICE_CONTEXT.get().getRequest(clazz);
    }

    /**
     * 读取响应。结果取自 {@code SERVICE_CONTEXT.get().getResponse()}。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response
     */
    public Object getResponse() {
        return SERVICE_CONTEXT.get().getResponse();
    }

    /**
     * 设置响应。具体调用 {@code SERVICE_CONTEXT.get().setResponse(response)}。
     *
     * @param response 响应
     */
    public void setResponse(Object response) {
        SERVICE_CONTEXT.get().setResponse(response);
    }

    /**
     * 读取响应。结果取自 {@code SERVICE_CONTEXT.get().getResponse(clazz)}。
     *
     * Get the response object of the underlying RPC protocol, e.g. HttpServletResponse
     *
     * @return null if the underlying protocol doesn't provide support for getting response or the response is not of the specified type
     * @param <T> 此方法使用的类型参数
     * @param clazz Java类型
     */
    @SuppressWarnings("unchecked")
    public <T> T getResponse(Class<T> clazz) {
        return SERVICE_CONTEXT.get().getResponse(clazz);
    }

    /**
     * 检查当前状态。判定条件为 {@code SERVICE_CONTEXT.get().isProviderSide()}。
     *
     * is provider side.
     *
     * @return provider side.
     */
    public boolean isProviderSide() {
        return SERVICE_CONTEXT.get().isProviderSide();
    }

    /**
     * 检查当前状态。判定条件为 {@code SERVICE_CONTEXT.get().isConsumerSide()}。
     *
     * is consumer side.
     *
     * @return consumer side.
     */
    public boolean isConsumerSide() {
        return SERVICE_CONTEXT.get().isConsumerSide();
    }

    /**
     * 结果取自 {@code SERVICE_CONTEXT.get().getCompletableFuture()}。
     *
     * get CompletableFuture.
     *
     * @param <T>
     * @return future
     */
    @SuppressWarnings("unchecked")
    public <T> CompletableFuture<T> getCompletableFuture() {
        return SERVICE_CONTEXT.get().getCompletableFuture();
    }

    /**
     * 读取异步结果。结果取自 {@code SERVICE_CONTEXT.get().getFuture()}。
     *
     * get future.
     *
     * @param <T>
     * @return future
     */
    @SuppressWarnings("unchecked")
    public <T> Future<T> getFuture() {
        return SERVICE_CONTEXT.get().getFuture();
    }

    /**
     * 设置异步结果。具体调用 {@code SERVICE_CONTEXT.get().setFuture(future)}。
     *
     * set future.
     *
     * @param future
     */
    public void setFuture(CompletableFuture<?> future) {
        SERVICE_CONTEXT.get().setFuture(future);
    }

    /**
     * 读取URL集合。结果取自 {@code SERVICE_CONTEXT.get().getUrls()}。
     *
     * @return URL集合
     */
    public List<URL> getUrls() {
        return SERVICE_CONTEXT.get().getUrls();
    }

    /**
     * 设置URL集合。具体调用 {@code SERVICE_CONTEXT.get().setUrls(urls)}。
     *
     * @param urls URL集合
     */
    public void setUrls(List<URL> urls) {
        SERVICE_CONTEXT.get().setUrls(urls);
    }

    /**
     * 读取URL。结果取自 {@code SERVICE_CONTEXT.get().getUrl()}。
     *
     * @return URL
     */
    public URL getUrl() {
        return SERVICE_CONTEXT.get().getUrl();
    }

    /**
     * 设置URL。具体调用 {@code SERVICE_CONTEXT.get().setUrl(url)}。
     *
     * @param url 本次操作使用的 URL
     */
    public void setUrl(URL url) {
        SERVICE_CONTEXT.get().setUrl(url);
    }

    /**
     * 读取方法名。结果取自 {@code SERVICE_CONTEXT.get().getMethodName()}。
     *
     * get method name.
     *
     * @return method name.
     */
    public String getMethodName() {
        return SERVICE_CONTEXT.get().getMethodName();
    }

    /**
     * 设置方法名。具体调用 {@code SERVICE_CONTEXT.get().setMethodName(methodName)}。
     *
     * @param methodName 方法名
     */
    public void setMethodName(String methodName) {
        SERVICE_CONTEXT.get().setMethodName(methodName);
    }

    /**
     * 读取方法的形参类型数组。结果取自 {@code SERVICE_CONTEXT.get().getParameterTypes()}。
     *
     * get parameter types.
     *
     * @serial
     * @return 方法的形参类型数组
     */
    public Class<?>[] getParameterTypes() {
        return SERVICE_CONTEXT.get().getParameterTypes();
    }

    /**
     * 设置方法的形参类型数组。
     * 具体调用 {@code SERVICE_CONTEXT.get().setParameterTypes(parameterTypes)}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    public void setParameterTypes(Class<?>[] parameterTypes) {
        SERVICE_CONTEXT.get().setParameterTypes(parameterTypes);
    }

    /**
     * 读取实参数组。结果取自 {@code SERVICE_CONTEXT.get().getArguments()}。
     *
     * get arguments.
     *
     * @return arguments.
     */
    public Object[] getArguments() {
        return SERVICE_CONTEXT.get().getArguments();
    }

    /**
     * 设置实参数组。具体调用 {@code SERVICE_CONTEXT.get().setArguments(arguments)}。
     *
     * @param arguments 实参数组
     */
    public void setArguments(Object[] arguments) {
        SERVICE_CONTEXT.get().setArguments(arguments);
    }

    /**
     * 设置本地地址。结果取自 {@code SERVICE_CONTEXT.get().setLocalAddress(host, port)}。
     *
     * set local address.
     *
     * @param host
     * @param port
     * @return context
     */
    public RpcContext setLocalAddress(String host, int port) {
        return SERVICE_CONTEXT.get().setLocalAddress(host, port);
    }

    /**
     * 读取本地地址。结果取自 {@code SERVICE_CONTEXT.get().getLocalAddress()}。
     *
     * get local address.
     *
     * @return local address
     */
    public InetSocketAddress getLocalAddress() {
        return SERVICE_CONTEXT.get().getLocalAddress();
    }

    /**
     * 设置本地地址。结果取自 {@code SERVICE_CONTEXT.get().setLocalAddress(address)}。
     *
     * set local address.
     *
     * @param address
     * @return context
     */
    public RpcContext setLocalAddress(InetSocketAddress address) {
        return SERVICE_CONTEXT.get().setLocalAddress(address);
    }

    /**
     * 读取本地地址字符串。结果取自 {@code SERVICE_CONTEXT.get().getLocalAddressString()}。
     *
     * @return 本地地址字符串
     */
    public String getLocalAddressString() {
        return SERVICE_CONTEXT.get().getLocalAddressString();
    }

    /**
     * 读取本地主机名名称。结果取自 {@code SERVICE_CONTEXT.get().getLocalHostName()}。
     *
     * get local host name.
     *
     * @return local host name
     */
    public String getLocalHostName() {
        return SERVICE_CONTEXT.get().getLocalHostName();
    }

    /**
     * 设置对端地址。结果取自 {@code SERVICE_CONTEXT.get().setRemoteAddress(host, port)}。
     *
     * set remote address.
     *
     * @param host
     * @param port
     * @return context
     */
    public RpcContext setRemoteAddress(String host, int port) {
        return SERVICE_CONTEXT.get().setRemoteAddress(host, port);
    }

    /**
     * 读取对端地址。结果取自 {@code SERVICE_CONTEXT.get().getRemoteAddress()}。
     *
     * get remote address.
     *
     * @return remote address
     */
    public InetSocketAddress getRemoteAddress() {
        return SERVICE_CONTEXT.get().getRemoteAddress();
    }

    /**
     * 设置对端地址。结果取自 {@code SERVICE_CONTEXT.get().setRemoteAddress(address)}。
     *
     * set remote address.
     *
     * @param address
     * @return context
     */
    public RpcContext setRemoteAddress(InetSocketAddress address) {
        return SERVICE_CONTEXT.get().setRemoteAddress(address);
    }

    /**
     * 读取远端应用名称。结果取自 {@code SERVICE_CONTEXT.get().getRemoteApplicationName()}。
     *
     * @return 远端应用名称
     */
    public String getRemoteApplicationName() {
        return SERVICE_CONTEXT.get().getRemoteApplicationName();
    }

    /**
     * 设置远端应用名称。
     * 结果取自 {@code SERVICE_CONTEXT.get().setRemoteApplicationName(remoteApplicationName)}。
     *
     * @param remoteApplicationName 远端应用名称
     */
    public RpcContext setRemoteApplicationName(String remoteApplicationName) {
        return SERVICE_CONTEXT.get().setRemoteApplicationName(remoteApplicationName);
    }

    /**
     * 读取远端地址字符串。结果取自 {@code SERVICE_CONTEXT.get().getRemoteAddressString()}。
     *
     * get remote address string.
     *
     * @return remote address string.
     */
    public String getRemoteAddressString() {
        return SERVICE_CONTEXT.get().getRemoteAddressString();
    }

    /**
     * 读取远端主机名名称。结果取自 {@code SERVICE_CONTEXT.get().getRemoteHostName()}。
     *
     * get remote host name.
     *
     * @return remote host name
     */
    public String getRemoteHostName() {
        return SERVICE_CONTEXT.get().getRemoteHostName();
    }

    /**
     * 读取本地主机名。结果取自 {@code SERVICE_CONTEXT.get().getLocalHost()}。
     *
     * get local host.
     *
     * @return local host
     */
    public String getLocalHost() {
        return SERVICE_CONTEXT.get().getLocalHost();
    }

    /**
     * 读取本地端口。结果取自 {@code SERVICE_CONTEXT.get().getLocalPort()}。
     *
     * get local port.
     *
     * @return port
     */
    public int getLocalPort() {
        return SERVICE_CONTEXT.get().getLocalPort();
    }

    /**
     * 读取对端主机号。结果取自 {@code SERVICE_CONTEXT.get().getRemoteHost()}。
     *
     * get remote host.
     *
     * @return remote host
     */
    public String getRemoteHost() {
        return SERVICE_CONTEXT.get().getRemoteHost();
    }

    /**
     * 读取对端端口。结果取自 {@code SERVICE_CONTEXT.get().getRemotePort()}。
     *
     * get remote port.
     *
     * @return remote port
     */
    public int getRemotePort() {
        return SERVICE_CONTEXT.get().getRemotePort();
    }

    /**
     * 读取调用附加项。
     * {@code StringUtils.isEmpty(client)} 成立时返回 {@code SERVER_ATTACHMENT.get().getAttachment(key)}。
     *
     * also see {@link #getObjectAttachment(String)}.
     *
     * @param key
     * @return attachment
     */
    public String getAttachment(String key) {
        String client = CLIENT_ATTACHMENT.get().getAttachment(key);
        if (StringUtils.isEmpty(client)) {
            return SERVER_ATTACHMENT.get().getAttachment(key);
        }
        return client;
    }

    /**
     * 读取对象调用附加项。
     * 客户端为空时返回 {@code SERVER_ATTACHMENT.get().getObjectAttachment(key)}。
     *
     * get attachment.
     *
     * @param key
     * @return attachment
     */
    @Experimental("Experiment api for supporting Object transmission")
    public Object getObjectAttachment(String key) {
        Object client = CLIENT_ATTACHMENT.get().getObjectAttachment(key);
        if (client == null) {
            return SERVER_ATTACHMENT.get().getObjectAttachment(key);
        }
        return client;
    }

    /**
     * 设置调用附加项。结果取自 {@code setObjectAttachment(key, value)}。
     *
     * set attachment.
     *
     * @param key
     * @param value
     * @return context
     */
    public RpcContext setAttachment(String key, String value) {
        return setObjectAttachment(key, value);
    }

    /**
     * 设置调用附加项。结果取自 {@code setObjectAttachment(key, value)}。
     *
     * @param key 键
     * @param value 值
     */
    public RpcContext setAttachment(String key, Object value) {
        return setObjectAttachment(key, value);
    }

    /**
     * 设置对象调用附加项。
     *
     * @param key 键
     * @param value 值
     */
    @Experimental("Experiment api for supporting Object transmission")
    public RpcContext setObjectAttachment(String key, Object value) {
        // TODO compatible with previous
        CLIENT_ATTACHMENT.get().setObjectAttachment(key, value);
        return this;
    }

    /**
     * 移除调用附加项。
     *
     * remove attachment.
     *
     * @param key
     * @return context
     */
    public RpcContext removeAttachment(String key) {
        CLIENT_ATTACHMENT.get().removeAttachment(key);
        return this;
    }

    /**
     * 新建并返回 {@code AttachmentsAdapter.ObjectToStringMap}。读取调用附加信息。
     *
     * get attachments.
     *
     * @return attachments
     */
    @Deprecated
    public Map<String, String> getAttachments() {
        return new AttachmentsAdapter.ObjectToStringMap(this.getObjectAttachments());
    }

    /**
     * 读取对象调用附加信息。相关处理委托给 {@code result.putAll}。
     *
     * get attachments.
     *
     * @return attachments
     */
    @Experimental("Experiment api for supporting Object transmission")
    public Map<String, Object> getObjectAttachments() {
        Map<String, Object> result =
                new HashMap<>((int) ((CLIENT_ATTACHMENT.get().attachments.size()
                                        + SERVER_ATTACHMENT.get().attachments.size())
                                / .75)
                        + 1);
        result.putAll(SERVER_ATTACHMENT.get().attachments);
        result.putAll(CLIENT_ATTACHMENT.get().attachments);
        return result;
    }

    /**
     * 设置调用附加信息。
     *
     * set attachments
     *
     * @param attachment
     * @return context
     */
    public RpcContext setAttachments(Map<String, String> attachment) {
        CLIENT_ATTACHMENT.get().attachments.clear();
        if (attachment != null && attachment.size() > 0) {
            CLIENT_ATTACHMENT.get().attachments.putAll(attachment);
        }
        return this;
    }

    /**
     * 设置对象调用附加信息。
     *
     * set attachments
     *
     * @param attachment
     * @return context
     */
    @Experimental("Experiment api for supporting Object transmission")
    public RpcContext setObjectAttachments(Map<String, Object> attachment) {
        CLIENT_ATTACHMENT.get().attachments.clear();
        if (attachment != null && attachment.size() > 0) {
            CLIENT_ATTACHMENT.get().attachments.putAll(attachment);
        }
        return this;
    }

    /**
     * 清除调用附加信息。具体调用 {@code CLIENT_ATTACHMENT.get().attachments.clear()}。
     */
    public void clearAttachments() {
        CLIENT_ATTACHMENT.get().attachments.clear();
    }

    /**
     * 结果取自 {@code CLIENT_ATTACHMENT.get().get()}。
     *
     * get values.
     *
     * @return values
     */
    @Deprecated
    public Map<String, Object> get() {
        return CLIENT_ATTACHMENT.get().get();
    }

    /**
     * 返回路径中使用 {@code this} 作为结果。
     *
     * set value.
     *
     * @param key
     * @param value
     * @return context
     */
    @Deprecated
    public RpcContext set(String key, Object value) {
        CLIENT_ATTACHMENT.get().set(key, value);
        return this;
    }

    /**
     * 返回路径中使用 {@code this} 作为结果。
     *
     * remove value.
     *
     * @param key
     * @return value
     */
    @Deprecated
    public RpcContext remove(String key) {
        CLIENT_ATTACHMENT.get().remove(key);
        return this;
    }

    /**
     * 结果取自 {@code CLIENT_ATTACHMENT.get().get(key)}。
     *
     * get value.
     *
     * @param key
     * @return value
     */
    @Deprecated
    public Object get(String key) {
        return CLIENT_ATTACHMENT.get().get(key);
    }

    /**
     * 检查当前状态。判定条件为 {@code SERVICE_CONTEXT.get().isServerSide()}。
     *
     * @deprecated Replace to isProviderSide()
     * @return 条件是否成立
     */
    @Deprecated
    public boolean isServerSide() {
        return SERVICE_CONTEXT.get().isServerSide();
    }

    /**
     * 检查当前状态。判定条件为 {@code SERVICE_CONTEXT.get().isClientSide()}。
     *
     * @deprecated Replace to isConsumerSide()
     * @return 条件是否成立
     */
    @Deprecated
    public boolean isClientSide() {
        return SERVICE_CONTEXT.get().isClientSide();
    }

    /**
     * 读取候选调用器集合。结果取自 {@code SERVICE_CONTEXT.get().getInvokers()}。
     *
     * @deprecated Replace to getUrls()
     * @return 候选调用器集合
     */
    @Deprecated
    @SuppressWarnings({"unchecked", "rawtypes"})
    public List<Invoker<?>> getInvokers() {
        return SERVICE_CONTEXT.get().getInvokers();
    }

    /**
     * 设置候选调用器集合。结果取自 {@code SERVICE_CONTEXT.get().setInvokers(invokers)}。
     *
     * @param invokers 候选调用器集合
     */
    public RpcContext setInvokers(List<Invoker<?>> invokers) {
        return SERVICE_CONTEXT.get().setInvokers(invokers);
    }

    /**
     * 读取调用器。结果取自 {@code SERVICE_CONTEXT.get().getInvoker()}。
     *
     * @deprecated Replace to getUrl()
     * @return 用于执行目标调用的 Invoker
     */
    @Deprecated
    public Invoker<?> getInvoker() {
        return SERVICE_CONTEXT.get().getInvoker();
    }

    /**
     * 设置调用器。结果取自 {@code SERVICE_CONTEXT.get().setInvoker(invoker)}。
     *
     * @param invoker 调用器
     */
    public RpcContext setInvoker(Invoker<?> invoker) {
        return SERVICE_CONTEXT.get().setInvoker(invoker);
    }

    /**
     * 读取本次调用描述。结果取自 {@code SERVICE_CONTEXT.get().getInvocation()}。
     *
     * @deprecated Replace to getMethodName(), getParameterTypes(), getArguments()
     * @return 本次调用描述
     */
    @Deprecated
    public Invocation getInvocation() {
        return SERVICE_CONTEXT.get().getInvocation();
    }

    /**
     * 设置本次调用描述。结果取自 {@code SERVICE_CONTEXT.get().setInvocation(invocation)}。
     *
     * @param invocation 本次调用描述
     */
    public RpcContext setInvocation(Invocation invocation) {
        return SERVICE_CONTEXT.get().setInvocation(invocation);
    }

    /**
     * 结果取自 {@code SERVICE_CONTEXT.get().asyncCall(callable)}。
     *
     * Async invocation. Timeout will be handled even if <code>Future.get()</code> is not called.
     *
     * @param callable
     * @return get the return result from <code>future.get()</code>
     * @param <T> 此方法使用的类型参数
     */
    @SuppressWarnings("unchecked")
    public <T> CompletableFuture<T> asyncCall(Callable<T> callable) {
        return SERVICE_CONTEXT.get().asyncCall(callable);
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code SERVICE_CONTEXT.get().asyncCall(runnable)}。
     *
     * one way async call, send request only, and result is not required
     *
     * @param runnable
     */
    public void asyncCall(Runnable runnable) {
        SERVICE_CONTEXT.get().asyncCall(runnable);
    }

    /**
     * 启动异步。结果取自 {@code RpcContextAttachment.startAsync()}。
     *
     * @return
     * @throws IllegalStateException
     */
    @SuppressWarnings("unchecked")
    public static AsyncContext startAsync() throws IllegalStateException {
        return RpcContextAttachment.startAsync();
    }

    /**
     * 设置异步上下文。
     * 具体调用 {@code SERVER_ATTACHMENT.get().setAsyncContext(asyncContext)}。
     *
     * @param asyncContext 异步上下文
     */
    protected void setAsyncContext(AsyncContext asyncContext) {
        SERVER_ATTACHMENT.get().setAsyncContext(asyncContext);
    }

    /**
     * 判断异步已启动条件是否成立。判定条件为 {@code SERVER_ATTACHMENT.get().isAsyncStarted()}。
     *
     * @return 条件是否成立
     */
    public boolean isAsyncStarted() {
        return SERVER_ATTACHMENT.get().isAsyncStarted();
    }

    /**
     * 停止异步。判定条件为 {@code SERVER_ATTACHMENT.get().stopAsync()}。
     *
     * @return 条件是否成立
     */
    public boolean stopAsync() {
        return SERVER_ATTACHMENT.get().stopAsync();
    }

    /**
     * 读取异步上下文。结果取自 {@code SERVER_ATTACHMENT.get().getAsyncContext()}。
     *
     * @return 异步上下文
     */
    public AsyncContext getAsyncContext() {
        return SERVER_ATTACHMENT.get().getAsyncContext();
    }

    /**
     * 读取分组。结果取自 {@code SERVICE_CONTEXT.get().getGroup()}。
     *
     * @return 分组
     */
    public String getGroup() {
        return SERVICE_CONTEXT.get().getGroup();
    }

    /**
     * 读取版本。结果取自 {@code SERVICE_CONTEXT.get().getVersion()}。
     *
     * @return 版本
     */
    public String getVersion() {
        return SERVICE_CONTEXT.get().getVersion();
    }

    /**
     * 读取接口全名。结果取自 {@code SERVICE_CONTEXT.get().getInterfaceName()}。
     *
     * @return 接口全名
     */
    public String getInterfaceName() {
        return SERVICE_CONTEXT.get().getInterfaceName();
    }

    /**
     * 读取协议。结果取自 {@code SERVICE_CONTEXT.get().getProtocol()}。
     *
     * @return 协议
     */
    public String getProtocol() {
        return SERVICE_CONTEXT.get().getProtocol();
    }

    /**
     * 读取服务键。结果取自 {@code SERVICE_CONTEXT.get().getServiceKey()}。
     *
     * @return 服务键
     */
    public String getServiceKey() {
        return SERVICE_CONTEXT.get().getServiceKey();
    }

    /**
     * 读取带协议的服务键。结果取自 {@code SERVICE_CONTEXT.get().getProtocolServiceKey()}。
     *
     * @return 带协议的服务键
     */
    public String getProtocolServiceKey() {
        return SERVICE_CONTEXT.get().getProtocolServiceKey();
    }

    /**
     * 读取消费者URL。结果取自 {@code SERVICE_CONTEXT.get().getConsumerUrl()}。
     *
     * @return 消费者URL
     */
    public URL getConsumerUrl() {
        return SERVICE_CONTEXT.get().getConsumerUrl();
    }

    /**
     * 设置消费者URL。具体调用 {@code SERVICE_CONTEXT.get().setConsumerUrl(consumerUrl)}。
     *
     * @param consumerUrl 消费者URL
     */
    public void setConsumerUrl(URL consumerUrl) {
        SERVICE_CONTEXT.get().setConsumerUrl(consumerUrl);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code RpcServiceContext.getServiceContext().setConsumerUrl(url)}。
     *
     * @param url 本次操作使用的 URL
     */
    @Deprecated
    public static void setRpcContext(URL url) {
        RpcServiceContext.getServiceContext().setConsumerUrl(url);
    }

    /**
     * 相关处理委托给 {@code RpcContext.removeContext}。
     */
    protected static RestoreContext clearAndStoreContext() {
        RestoreContext restoreContext = new RestoreContext();
        RpcContext.removeContext();
        return restoreContext;
    }

    /**
     * 新建并返回 {@code RestoreContext}。
     */
    protected static RestoreContext storeContext() {
        return new RestoreContext();
    }

    /**
     * 新建并返回 {@code RestoreServiceContext}。
     */
    public static RestoreServiceContext storeServiceContext() {
        return new RestoreServiceContext();
    }

    /**
     * 相关处理委托给 {@code restoreServiceContext.restore}。
     */
    public static void restoreServiceContext(RestoreServiceContext restoreServiceContext) {
        if (restoreServiceContext != null) {
            restoreServiceContext.restore();
        }
    }

    /**
     * 相关处理委托给 {@code restoreContext.restore}。
     */
    protected static void restoreContext(RestoreContext restoreContext) {
        if (restoreContext != null) {
            restoreContext.restore();
        }
    }

    /**
     * 保存RPC 调用所需的服务上下文、客户端调用附加项、服务端调用附加项。
     *
     * Used to temporarily store and restore all kinds of contexts of current thread.
     */
    public static class RestoreContext {
        /** 服务上下文。 */
        private final RpcServiceContext serviceContext;

        /** 客户端调用附加项。 */
        private final RpcContextAttachment clientAttachment;

        /** 服务端调用附加项。 */
        private final RpcContextAttachment serverAttachment;

        /** 客户端响应本地。 */
        private final RpcContextAttachment clientResponseLocal;

        /** 服务端响应本地。 */
        private final RpcContextAttachment serverResponseLocal;

        /**
         * 初始化 {@code RestoreContext}。
         */
        public RestoreContext() {
            serviceContext = getServiceContext().copyOf(false);
            clientAttachment = getClientAttachment().copyOf(false);
            serverAttachment = getServerAttachment().copyOf(false);
            clientResponseLocal = getClientResponseContext().copyOf(false);
            serverResponseLocal = getServerResponseContext().copyOf(false);
        }

        /**
         * 相关处理委托给 {@code SERVICE_CONTEXT.set}。
         */
        public void restore() {
            if (serviceContext != null) {
                SERVICE_CONTEXT.set(serviceContext);
            } else {
                removeServiceContext();
            }
            if (clientAttachment != null) {
                CLIENT_ATTACHMENT.set(clientAttachment);
            } else {
                removeClientAttachment();
            }
            if (serverAttachment != null) {
                SERVER_ATTACHMENT.set(serverAttachment);
            } else {
                removeServerAttachment();
            }
            if (clientResponseLocal != null) {
                CLIENT_RESPONSE_LOCAL.set(clientResponseLocal);
            } else {
                removeClientResponseContext();
            }
            if (serverResponseLocal != null) {
                SERVER_RESPONSE_LOCAL.set(serverResponseLocal);
            } else {
                removeServerResponseContext();
            }
        }
    }

    /**
     * 保存RPC 调用所需的服务上下文。
     */
    public static class RestoreServiceContext {
        /** 服务上下文。 */
        private final RpcServiceContext serviceContext;

        /**
         * 初始化 {@code RestoreServiceContext}。相关处理委托给 {@code originContext.copyOf}。
         */
        public RestoreServiceContext() {
            RpcServiceContext originContext = getCurrentServiceContext();
            if (originContext == null) {
                this.serviceContext = null;
            } else {
                this.serviceContext = originContext.copyOf(true);
            }
        }

        /**
         * 相关处理委托给 {@code SERVICE_CONTEXT.set}。
         */
        protected void restore() {
            if (serviceContext != null) {
                SERVICE_CONTEXT.set(serviceContext);
            } else {
                removeServiceContext();
            }
        }
    }
}
