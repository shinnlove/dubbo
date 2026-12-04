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
package org.apache.dubbo.rpc.protocol.tri.h12.grpc;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.extension.Activate;
import org.apache.dubbo.remoting.http12.HttpRequest;
import org.apache.dubbo.remoting.http12.HttpResponse;
import org.apache.dubbo.remoting.http12.HttpStatus;
import org.apache.dubbo.remoting.http12.exception.HttpStatusException;
import org.apache.dubbo.remoting.http12.message.HttpMessageCodec;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.PathResolver;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.apache.dubbo.rpc.protocol.tri.DescriptorUtils;
import org.apache.dubbo.rpc.protocol.tri.RequestPath;
import org.apache.dubbo.rpc.protocol.tri.TripleConstants;
import org.apache.dubbo.rpc.protocol.tri.TripleHeaderEnum;
import org.apache.dubbo.rpc.protocol.tri.route.RequestHandler;
import org.apache.dubbo.rpc.protocol.tri.route.RequestHandlerMapping;

/**
 * 在 Dubbo SPI 配置中以 {@code grpc} 登记到 {@link org.apache.dubbo.rpc.protocol.tri.route.RequestHandlerMapping}。
 * 所在模块负责Triple 协议调用。
 */
@Activate(order = -3000)
public final class GrpcRequestHandlerMapping implements RequestHandlerMapping {

    public static final GrpcCompositeCodecFactory CODEC_FACTORY = new GrpcCompositeCodecFactory();

    /** 框架作用域模型。 */
    private final FrameworkModel frameworkModel;

    /** 服务路径解析器。 */
    private final PathResolver pathResolver;

    /**
     * 构造时保存框架作用域模型。
     *
     * @param frameworkModel 框架作用域模型
     */
    public GrpcRequestHandlerMapping(FrameworkModel frameworkModel) {
        this.frameworkModel = frameworkModel;
        pathResolver = frameworkModel.getDefaultExtension(PathResolver.class);
    }

    /**
     * 读取请求处理器。
     * {@code !GrpcUtils.isGrpcRequest(request.contentType())} 成立时返回 {@code null}。
     *
     * @param url 本次操作使用的 URL
     * @param request 请求
     * @param response 响应
     * @see org.apache.dubbo.rpc.protocol.tri.route.RequestHandlerMapping#getRequestHandler
     */
    @Override
    public RequestHandler getRequestHandler(URL url, HttpRequest request, HttpResponse response) {
        if (!GrpcUtils.isGrpcRequest(request.contentType())) {
            return null;
        }

        RequestPath path = RequestPath.parse(request.uri());
        if (path == null) {
            throw notFound();
        }

        String group = request.header(TripleHeaderEnum.SERVICE_GROUP.getKey());
        String version = request.header(TripleHeaderEnum.SERVICE_VERSION.getKey());
        Invoker<?> invoker = pathResolver.resolve(path.getPath(), group, version);
        if (invoker == null) {
            throw notFound();
        }

        RequestHandler handler = new RequestHandler(invoker);
        handler.setHasStub(pathResolver.hasNativeStub(path.getStubPath()));
        handler.setMethodName(path.getMethodName());
        String serviceName = path.getServiceInterface();
        handler.setServiceDescriptor(DescriptorUtils.findServiceDescriptor(invoker, serviceName, handler.isHasStub()));
        HttpMessageCodec codec = CODEC_FACTORY.createCodec(url, frameworkModel, request.contentType());
        handler.setHttpMessageDecoder(codec);
        handler.setHttpMessageEncoder(codec);
        return handler;
    }

    /**
     * 新建并返回 {@code HttpStatusException}。
     */
    private static HttpStatusException notFound() {
        return new HttpStatusException(HttpStatus.NOT_FOUND.getCode(), "Invoker for gRPC not found");
    }

    /**
     * 读取类型。
     *
     * @see org.apache.dubbo.rpc.protocol.tri.route.RequestHandlerMapping#getType
     */
    @Override
    public String getType() {
        return TripleConstants.TRIPLE_HANDLER_TYPE_GRPC;
    }
}
