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
package org.apache.dubbo.rpc.cluster.support.wrapper;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.common.utils.ConfigUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.common.utils.SystemPropertyConfigUtils;
import org.apache.dubbo.rpc.AsyncRpcResult;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.InvokeMode;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.cluster.ClusterInvoker;
import org.apache.dubbo.rpc.cluster.Directory;
import org.apache.dubbo.rpc.protocol.dubbo.FutureAdapter;
import org.apache.dubbo.rpc.support.MockInvoker;
import org.apache.dubbo.rpc.support.RpcUtils;

import java.util.List;

import static org.apache.dubbo.common.constants.LoggerCodeConstants.CLUSTER_FAILED_MOCK_REQUEST;
import static org.apache.dubbo.rpc.Constants.MOCK_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.FORCE_KEY;
import static org.apache.dubbo.rpc.cluster.Constants.INVOCATION_NEED_MOCK;

/**
 * 在消费端包住真实集群调用器，读取方法级 mock 配置。force 直接走降级实现，fail 分支先调用真实服务，区分 RPC 失败和业务异常。
 */
public class MockClusterInvoker<T> implements ClusterInvoker<T> {

    /** 记录 MockClusterInvoker 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(MockClusterInvoker.class);

    private static final boolean setFutureWhenSync = Boolean.parseBoolean(SystemPropertyConfigUtils.getSystemProperty(
            CommonConstants.ThirdPartyProperty.SET_FUTURE_IN_SYNC_MODE, "true"));

    /** 调用目录。保存 {@link #getDirectory} 返回的值。 */
    private final Directory<T> directory;

    /** 调用器。 */
    private final Invoker<T> invoker;

    /**
     * 构造时保存调用目录、调用器。
     *
     * @param directory 调用目录
     * @param invoker 调用器
     */
    public MockClusterInvoker(Directory<T> directory, Invoker<T> invoker) {
        this.directory = directory;
        this.invoker = invoker;
    }

    /**
     * 读取URL。结果取自 {@code directory.getConsumerUrl()}。
     *
     * @return URL
     * @see org.apache.dubbo.common.Node#getUrl
     */
    @Override
    public URL getUrl() {
        return directory.getConsumerUrl();
    }

    /**
     * 读取注册中心URL。结果取自 {@code directory.getUrl()}。
     *
     * @return 注册中心URL
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getRegistryUrl
     */
    @Override
    public URL getRegistryUrl() {
        return directory.getUrl();
    }

    /**
     * 读取调用目录。
     *
     * @return 调用目录
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#getDirectory
     */
    @Override
    public Directory<T> getDirectory() {
        return directory;
    }

    /**
     * 判断销毁条件是否成立。判定条件为 {@code directory.isDestroyed()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.rpc.cluster.ClusterInvoker#isDestroyed
     */
    @Override
    public boolean isDestroyed() {
        return directory.isDestroyed();
    }

    /**
     * 判断可用状态条件是否成立。判定条件为 {@code directory.isAvailable()}。
     *
     * @return 条件是否成立
     * @see org.apache.dubbo.common.Node#isAvailable
     */
    @Override
    public boolean isAvailable() {
        return directory.isAvailable();
    }

    /**
     * 将处理委托给下层对象。具体调用 {@code this.invoker.destroy()}。
     *
     * @see org.apache.dubbo.common.Node#destroy
     */
    @Override
    public void destroy() {
        this.invoker.destroy();
    }

    /**
     * 读取接口。结果取自 {@code directory.getInterface()}。
     *
     * @return 接口
     * @see org.apache.dubbo.rpc.Invoker#getInterface
     */
    @Override
    public Class<T> getInterface() {
        return directory.getInterface();
    }

    /**
     * 未启用 mock 时直接委托。force 分支跳过远程调用。
     * fail 分支检查抛出的 RpcException 以及结果携带的 RpcException，非业务失败才转入降级。
     *
     * @param invocation 本次调用描述
     * @return 此次调用的 Dubbo 结果
     * @throws RpcException RPC 调用、引用或导出失败时抛出，具体阶段见错误码及原因
     * @see org.apache.dubbo.rpc.Invoker#invoke
     */
    @Override
    public Result invoke(Invocation invocation) throws RpcException {
        Result result;

        String value = getUrl().getMethodParameter(
                        RpcUtils.getMethodName(invocation), MOCK_KEY, Boolean.FALSE.toString())
                .trim();
        // 当前方法没有启用降级，沿真实的集群调用链继续执行。
        if (ConfigUtils.isEmpty(value)) {
            // no mock
            result = this.invoker.invoke(invocation);
        } else if (value.startsWith(FORCE_KEY)) {
            if (logger.isWarnEnabled()) {
                logger.warn(
                        CLUSTER_FAILED_MOCK_REQUEST,
                        "force mock",
                        "",
                        "force-mock: " + RpcUtils.getMethodName(invocation) + " force-mock enabled , url : "
                                + getUrl());
            }
            // force:direct mock
            // force 分支在本地选择替代行为，真实服务不会收到该次请求。
            result = doMockInvoke(invocation, null);
        } else {
            // fail-mock
            try {
                result = this.invoker.invoke(invocation);

                // fix:#4585
                // 同时检查装在 Result 中的 RpcException，不能只捕获直接 throw 的异常。
                if (result.getException() != null && result.getException() instanceof RpcException) {
                    RpcException rpcException = (RpcException) result.getException();
                    if (rpcException.isBiz()) {
                        throw rpcException;
                    } else {
                        result = doMockInvoke(invocation, rpcException);
                    }
                }

            } catch (RpcException e) {
                if (e.isBiz()) {
                    throw e;
                }

                if (logger.isWarnEnabled()) {
                    logger.warn(
                            CLUSTER_FAILED_MOCK_REQUEST,
                            "failed to mock invoke",
                            "",
                            "fail-mock: " + RpcUtils.getMethodName(invocation) + " fail-mock enabled , url : "
                                    + getUrl(),
                            e);
                }
                result = doMockInvoke(invocation, e);
            }
        }
        return result;
    }

    /**
     * 优先使用目录提供的 mock 调用器。
     * 列表为空时构造本地 {@link org.apache.dubbo.rpc.support.MockInvoker}。
     * 把 mock 的结果或异常按原调用模式交还上层。
     *
     * @param invocation 本次调用描述
     * @param e 触发降级的 RPC 异常，强制降级时可以为空
     * @return 替代实现产生的调用结果
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private Result doMockInvoke(Invocation invocation, RpcException e) {
        Result result;
        Invoker<T> mockInvoker;

        RpcInvocation rpcInvocation = (RpcInvocation) invocation;
        rpcInvocation.setInvokeMode(RpcUtils.getInvokeMode(getUrl(), invocation));

        // 先从目录查找专用的 mock 目标，找不到时再使用本地实现。
        List<Invoker<T>> mockInvokers = selectMockInvoker(invocation);
        if (CollectionUtils.isEmpty(mockInvokers)) {
            mockInvoker = (Invoker<T>) new MockInvoker(getUrl(), directory.getInterface());
        } else {
            mockInvoker = mockInvokers.get(0);
        }
        try {
            result = mockInvoker.invoke(invocation);
        } catch (RpcException mockException) {
            if (mockException.isBiz()) {
                result = AsyncRpcResult.newDefaultAsyncResult(mockException.getCause(), invocation);
            } else {
                throw new RpcException(
                        mockException.getCode(), getMockExceptionMessage(e, mockException), mockException.getCause());
            }
        } catch (Throwable me) {
            throw new RpcException(getMockExceptionMessage(e, me), me.getCause());
        }
        if (setFutureWhenSync || rpcInvocation.getInvokeMode() != InvokeMode.SYNC) {
            // set server context
            RpcContext.getServiceContext()
                    .setFuture(new FutureAdapter<>(((AsyncRpcResult) result).getResponseFuture()));
        }
        return result;
    }

    /**
     * 读取降级模拟异常消息。相关处理委托给 {@code mt.getMessage}。
     *
     * @return 降级模拟异常消息
     */
    private String getMockExceptionMessage(Throwable t, Throwable mt) {
        String msg = "mock error : " + mt.getMessage();
        if (t != null) {
            msg = msg + ", invoke error is :" + StringUtils.toString(t);
        }
        return msg;
    }

    /**
     * 选择降级模拟调用器。相关处理委托给 {@code invocation.setAttachment}。
     *
     * Return MockInvoker
     * Contract：
     * directory.list() will return a list of normal invokers if Constants.INVOCATION_NEED_MOCK is absent or not true in invocation, otherwise, a list of mock invokers will return.
     * if directory.list() returns more than one mock invoker, only one of them will be used.
     *
     * @param invocation
     * @return
     */
    private List<Invoker<T>> selectMockInvoker(Invocation invocation) {
        List<Invoker<T>> invokers = null;
        // TODO generic invoker？
        if (invocation instanceof RpcInvocation) {
            // Note the implicit contract (although the description is added to the interface declaration, but
            // extensibility is a problem. The practice placed in the attachment needs to be improved)
            invocation.setAttachment(INVOCATION_NEED_MOCK, Boolean.TRUE.toString());
            // directory will return a list of normal invokers if Constants.INVOCATION_NEED_MOCK is absent or not true
            // in invocation, otherwise, a list of mock invokers will return.
            try {
                RpcContext.getServiceContext().setConsumerUrl(getUrl());
                invokers = directory.list(invocation);
            } catch (RpcException e) {
                if (logger.isInfoEnabled()) {
                    logger.info(
                            "Exception when try to invoke mock. Get mock invokers error for service:"
                                    + getUrl().getServiceInterface() + ", method:" + RpcUtils.getMethodName(invocation)
                                    + ", will construct a new mock with 'new MockInvoker()'.",
                            e);
                }
            }
        }
        return invokers;
    }

    /**
     * 转换为字符串。
     */
    @Override
    public String toString() {
        return "invoker :" + this.invoker + ",directory: " + this.directory;
    }
}
