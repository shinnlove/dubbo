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

import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.common.logger.Level;
import org.apache.dubbo.remoting.http12.ExceptionHandler;
import org.apache.dubbo.remoting.http12.HttpResult;
import org.apache.dubbo.remoting.http12.RequestMetadata;
import org.apache.dubbo.remoting.http12.exception.HttpResultPayloadException;
import org.apache.dubbo.rpc.model.MethodDescriptor;

/**
 * 在 Dubbo SPI 配置中以 {@code payload} 登记到 {@link org.apache.dubbo.remoting.http12.ExceptionHandler}。
 * 所在模块负责Triple 协议调用。
 */
@Activate(order = -1000)
public final class HttpResultPayloadExceptionHandler implements ExceptionHandler<HttpResultPayloadException, Object> {

    /**
     * 返回路径中使用 {@code Level.DEBUG} 作为结果。
     *
     * @param throwable 异常对象
     * @see org.apache.dubbo.remoting.http12.ExceptionHandler#resolveLogLevel
     */
    @Override
    public Level resolveLogLevel(HttpResultPayloadException throwable) {
        return Level.DEBUG;
    }

    /**
     * 结果取自 {@code e.getResult()}。
     *
     * @param metadata 元数据
     * @param descriptor 描述符
     * @see org.apache.dubbo.remoting.http12.ExceptionHandler#handle
     */
    @Override
    public Object handle(HttpResultPayloadException e, RequestMetadata metadata, MethodDescriptor descriptor) {
        return e.getResult();
    }

    /**
     * 处理gRPC。结果取自 {@code HttpResult.of(e)}。
     *
     * @param metadata 元数据
     * @param descriptor 描述符
     * @see org.apache.dubbo.remoting.http12.ExceptionHandler#handleGrpc
     */
    @Override
    public Object handleGrpc(HttpResultPayloadException e, RequestMetadata metadata, MethodDescriptor descriptor) {
        return HttpResult.of(e);
    }
}
