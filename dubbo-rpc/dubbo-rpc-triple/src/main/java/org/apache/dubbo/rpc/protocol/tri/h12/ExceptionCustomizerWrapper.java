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

import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.remoting.http12.HttpHeaders;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.remoting.http12.message.DefaultHttpResult.Builder;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.StatusRpcException;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.TriRpcStatus.Code;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.protocol.tri.ExceptionUtils;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.h12.grpc.GrpcHeaderNames;

/**
 * Triple 协议调用中的包装器。处理入口为 {@code resolveLogLevel}。
 */
public final class ExceptionCustomizerWrapper {

    /** 异常处理器。 */
    private final CompositeExceptionHandler exceptionHandler;

    /** 元数据。由 {@link #setMetadata} 更新的状态。 */
    private RequestMetadata metadata;

    /** 方法描述符。由 {@link #setMethodDescriptor} 更新的状态。 */
    private MethodDescriptor methodDescriptor;

    /** 由 {@link #setNeedWrap} 更新的状态。 */
    private boolean needWrap;

    /**
     * 使用框架作用域模型 创建 {@code ExceptionCustomizerWrapper}。
     *
     * @param frameworkModel 框架作用域模型
     */
    public ExceptionCustomizerWrapper(FrameworkModel frameworkModel) {
        exceptionHandler = frameworkModel.getOrRegisterBean(CompositeExceptionHandler.class);
    }

    /**
     * 设置元数据。
     *
     * @param metadata 元数据
     */
    public void setMetadata(RequestMetadata metadata) {
        this.metadata = metadata;
    }

    /**
     * 设置方法描述符。
     *
     * @param methodDescriptor 方法描述符
     */
    public void setMethodDescriptor(MethodDescriptor methodDescriptor) {
        this.methodDescriptor = methodDescriptor;
    }

    /**
     * 将 {@code needWrap} 保存到字段 {@code needWrap}。
     */
    public void setNeedWrap(boolean needWrap) {
        this.needWrap = needWrap;
    }

    /**
     * 结果取自 {@code exceptionHandler.resolveLogLevel(throwable)}。
     *
     * @param throwable 异常对象
     */
    public Level resolveLogLevel(Throwable throwable) {
        return exceptionHandler.resolveLogLevel(throwable);
    }

    /**
     * 相关处理委托给 {@code headers.set}。
     *
     * @param headers 首部集合
     * @param throwable 异常对象
     */
    public void customizeGrpcStatus(HttpHeaders headers, Throwable throwable) {
        if (throwable == null) {
            headers.set(GrpcHeaderNames.GRPC_STATUS.getName(), "0");
            return;
        }
        exceptionHandler.resolveGrpcStatus(throwable, headers, metadata, methodDescriptor);
    }

    /**
     * 结果取自 {@code exceptionHandler.handle(throwable, metadata, methodDescriptor)}。
     *
     * @param throwable 异常对象
     */
    public Object customize(Throwable throwable) {
        return exceptionHandler.handle(throwable, metadata, methodDescriptor);
    }

    /**
     * 相关处理委托给 {@code exceptionHandler.handleGrpc}。
     *
     * @param throwable 异常对象
     */
    @SuppressWarnings("unchecked")
    public Object customizeGrpc(Throwable throwable) {
        Object result = exceptionHandler.handleGrpc(throwable, metadata, methodDescriptor);
        if (needWrap) {
            Throwable transportStatus = result instanceof Throwable
                    ? ExceptionUtils.unwrap((Throwable) result)
                    : result == null ? ExceptionUtils.unwrap(throwable) : null;
            // Explicit gRPC statuses belong in trailers, including for POJO methods.
            // Serializing them as a business response commits the call and loses retry semantics.
            if (transportStatus instanceof StatusRpcException) {
                return transportStatus;
            }
            Builder<Object> builder = null;
            if (result == null) {
                builder = HttpResult.builder().body(throwable);
            } else if (result instanceof Throwable) {
                builder = HttpResult.builder().body(result);
            } else if (result instanceof HttpResult) {
                HttpResult<Object> httpResult = (HttpResult<Object>) result;
                if (httpResult.getBody() instanceof Throwable) {
                    builder = HttpResult.builder().from(httpResult);
                }
            }
            if (builder == null) {
                return result;
            }
            Code code = TriRpcStatus.getStatus(throwable).code;
            return builder.header(
                            TripleHeaderEnum.TRI_EXCEPTION_CODE.getName(),
                            code == TriRpcStatus.UNKNOWN.code ? RpcException.BIZ_EXCEPTION : code.code)
                    .build();
        }
        return result instanceof Throwable ? result : null;
    }
}
