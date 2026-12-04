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
package org.apache.dubbo.rpc.protocol.tri.h12;

import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.remoting.http12.exception.HttpRequestTimeout;
import org.apache.dubbo.remoting.http12.h2.Http2CancelableStreamObserver;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.Result;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.RpcServiceContext;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;

import java.net.InetSocketAddress;

import static org.apache.dubbo.common.constants.CommonConstants.REMOTE_APPLICATION_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.PROTOCOL_TIMEOUT_SERVER;
import static org.apache.dubbo.rpc.protocol.tri.TripleConstants.REMOTE_ADDRESS_KEY;

/**
 * Triple 协议调用中的监听器。
 * 承接 {@link org.apache.dubbo.rpc.protocol.tri.h12.ServerCallListener} 的约定。
 */
public abstract class AbstractServerCallListener implements ServerCallListener {

    /** 记录 AbstractServerCallListener 的运行日志。 */
    private static final ErrorTypeAwareLogger LOGGER =
            LoggerFactory.getErrorTypeAwareLogger(AbstractServerCallListener.class);

    /** 本次调用描述。 */
    protected final RpcInvocation invocation;

    /** 调用器。 */
    protected final Invoker<?> invoker;

    /** 在 {@link #invoke} 中通过 {@code onError} 访问的 {@code StreamObserver}。 */
    protected final StreamObserver<Object> responseObserver;

    /**
     * 构造时保存本次调用描述、调用器、{@code responseObserver}。
     *
     * @param invocation 本次调用描述
     * @param invoker 调用器
     */
    public AbstractServerCallListener(
            RpcInvocation invocation, Invoker<?> invoker, StreamObserver<Object> responseObserver) {
        this.invocation = invocation;
        this.invoker = invoker;
        this.responseObserver = responseObserver;
    }

    /**
     * 相关处理委托给 {@code serviceContext.setRemoteAddress}。
     */
    public void invoke() {
        if (responseObserver instanceof Http2CancelableStreamObserver) {
            RpcContext.restoreCancellationContext(
                    ((Http2CancelableStreamObserver<Object>) responseObserver).getCancellationContext());
        }

        RpcServiceContext serviceContext = RpcContext.getServiceContext();
        serviceContext.setRemoteAddress((InetSocketAddress) invocation.remove(REMOTE_ADDRESS_KEY));
        String remoteApp = (String) invocation.remove(TripleHeaderEnum.CONSUMER_APP_NAME_KEY);
        if (remoteApp != null) {
            serviceContext.setRemoteApplicationName(remoteApp);
            invocation.setAttachmentIfAbsent(REMOTE_APPLICATION_KEY, remoteApp);
        }
        if (serviceContext.getRequest() == null) {
            serviceContext.setRequest(invocation.get(TripleConstants.HTTP_REQUEST_KEY));
            serviceContext.setResponse(invocation.get(TripleConstants.HTTP_RESPONSE_KEY));
        }

        try {
            long stInMillis = System.currentTimeMillis();
            Result response = invoker.invoke(invocation);
            if (response.hasException()) {
                if (responseObserver instanceof AttachmentHolder) {
                    ((AttachmentHolder) responseObserver).setResponseAttachments(response.getObjectAttachments());
                }
                responseObserver.onError(response.getException());
                return;
            }
            response.whenCompleteWithContext((r, t) -> {
                if (responseObserver instanceof AttachmentHolder && r != null) {
                    ((AttachmentHolder) responseObserver).setResponseAttachments(r.getObjectAttachments());
                }
                if (t != null) {
                    responseObserver.onError(t);
                    return;
                }
                if (r.hasException()) {
                    responseObserver.onError(r.getException());
                    return;
                }
                long cost = System.currentTimeMillis() - stInMillis;
                Long timeout = (Long) invocation.get("timeout");
                if (timeout != null && timeout < cost) {
                    LOGGER.error(
                            PROTOCOL_TIMEOUT_SERVER,
                            "",
                            "",
                            String.format(
                                    "Invoke timeout at server side, ignored to send response. service=%s method=%s cost=%s",
                                    invocation.getTargetServiceUniqueName(), invocation.getMethodName(), cost));
                    HttpRequestTimeout serverSideTimeout = HttpRequestTimeout.serverSide();
                    responseObserver.onError(serverSideTimeout);
                    return;
                }
                onReturn(r.getValue());
            });
        } catch (Exception e) {
            responseObserver.onError(e);
        } finally {
            RpcContext.removeCancellationContext();
            RpcContext.removeContext();
        }
    }

    /**
     * 实现 {@code onReturn} 时以值为输入。
     *
     * @param value 值
     */
    public abstract void onReturn(Object value);
}
