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
package org.apache.dubbo.xds.test.stream;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.PathResolver;
import org.apache.dubbo.rpc.RpcException;
import org.apache.dubbo.rpc.ServerService;
import org.apache.dubbo.rpc.TriRpcStatus;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.model.StubMethodDescriptor;
import org.apache.dubbo.rpc.model.StubServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.service.SchemaDescriptorRegistry;
import org.apache.dubbo.rpc.service.Destroyable;
import org.apache.dubbo.rpc.stub.BiStreamMethodHandler;
import org.apache.dubbo.rpc.stub.StubInvocationUtil;
import org.apache.dubbo.rpc.stub.StubInvoker;
import org.apache.dubbo.rpc.stub.StubMethodHandler;
import org.apache.dubbo.rpc.stub.StubSuppliers;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import com.google.protobuf.Message;

/**
 * xDS 配置与流量管理中的 {@code DubboNativeStreamsTriple}。可从 {@code newStub} 查看具体处理。
 */
public final class DubboNativeStreamsTriple {

    public static final String SERVICE_NAME = NativeStreams.SERVICE_NAME;

    /** 服务描述符。 */
    private static final StubServiceDescriptor serviceDescriptor =
            new StubServiceDescriptor(SERVICE_NAME, NativeStreams.class);

    static {
        SchemaDescriptorRegistry.addSchemaDescriptor(SERVICE_NAME, NativeStreamsOuterClass.getDescriptor());
        StubSuppliers.addSupplier(SERVICE_NAME, DubboNativeStreamsTriple::newStub);
        StubSuppliers.addSupplier(NativeStreams.JAVA_SERVICE_NAME, DubboNativeStreamsTriple::newStub);
        StubSuppliers.addDescriptor(SERVICE_NAME, serviceDescriptor);
        StubSuppliers.addDescriptor(NativeStreams.JAVA_SERVICE_NAME, serviceDescriptor);
    }

    /**
     * 新建并返回 {@code NativeStreamsStub}。
     *
     * @param invoker 调用器
     */
    @SuppressWarnings("unchecked")
    public static NativeStreams newStub(Invoker<?> invoker) {
        return new NativeStreamsStub((Invoker<NativeStreams>) invoker);
    }

    private static final StubMethodDescriptor collectMethod = new StubMethodDescriptor(
            "Collect",
            NativeStreamMessage.class,
            NativeStreamMessage.class,
            MethodDescriptor.RpcType.CLIENT_STREAM,
            obj -> ((Message) obj).toByteArray(),
            obj -> ((Message) obj).toByteArray(),
            NativeStreamMessage::parseFrom,
            NativeStreamMessage::parseFrom);

    private static final StubMethodDescriptor chatMethod = new StubMethodDescriptor(
            "Chat",
            NativeStreamMessage.class,
            NativeStreamMessage.class,
            MethodDescriptor.RpcType.BI_STREAM,
            obj -> ((Message) obj).toByteArray(),
            obj -> ((Message) obj).toByteArray(),
            NativeStreamMessage::parseFrom,
            NativeStreamMessage::parseFrom);

    static {
        serviceDescriptor.addMethod(collectMethod);
        serviceDescriptor.addMethod(chatMethod);
    }

    /**
     * xDS 配置与流量管理中的 {@code NativeStreamsStub}。
     * 承接 {@link org.apache.dubbo.xds.test.stream.NativeStreams} 的约定。
     * 主要处理入口为 {@code collect}。
     */
    public static class NativeStreamsStub implements NativeStreams, Destroyable {
        /** 调用器。 */
        private final Invoker<NativeStreams> invoker;

        /**
         * 构造时保存调用器。
         *
         * @param invoker 调用器
         */
        public NativeStreamsStub(Invoker<NativeStreams> invoker) {
            this.invoker = invoker;
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code invoker.destroy()}。
         *
         * @see org.apache.dubbo.rpc.service.Destroyable#$destroy
         */
        @Override
        public void $destroy() {
            invoker.destroy();
        }

        /**
         * 结果取自 {@code StubInvocationUtil.biOrClientStreamCall(invoker, chatMethod, responseObserver)}。
         *
         * @see org.apache.dubbo.xds.test.stream.NativeStreams#chat
         */
        @Override
        public StreamObserver<NativeStreamMessage> chat(StreamObserver<NativeStreamMessage> responseObserver) {
            return StubInvocationUtil.biOrClientStreamCall(invoker, chatMethod, responseObserver);
        }

        /**
         * 相关处理委托给 {@code StubInvocationUtil.biOrClientStreamCall}。
         *
         * @see org.apache.dubbo.xds.test.stream.NativeStreams#collect
         */
        @Override
        public StreamObserver<NativeStreamMessage> collect(StreamObserver<NativeStreamMessage> responseObserver) {
            return StubInvocationUtil.biOrClientStreamCall(invoker, collectMethod, responseObserver);
        }
    }

    /**
     * xDS 配置与流量管理中的 {@code NativeStreamsImplBase}。
     * 承接 {@link org.apache.dubbo.xds.test.stream.NativeStreams} 的约定。
     * 主要处理入口为 {@code collect}。
     */
    public abstract static class NativeStreamsImplBase implements NativeStreams, ServerService<NativeStreams> {
        /**
         * 构造 {@code BiConsumer} 并返回给调用方。
         */
        private <T, R> BiConsumer<T, StreamObserver<R>> syncToAsync(java.util.function.Function<T, R> syncFun) {
            return new BiConsumer<T, StreamObserver<R>>() {
                @Override
                public void accept(T t, StreamObserver<R> observer) {
                    try {
                        R ret = syncFun.apply(t);
                        observer.onNext(ret);
                        observer.onCompleted();
                    } catch (Throwable e) {
                        observer.onError(e);
                    }
                }
            };
        }

        // This server stream type unary method is <b>only</b> used for generated stub to support async unary method.
        // It will not be called if you are NOT using Dubbo3 generated triple stub and <b>DO NOT</b> implement this
        // method.

        /**
         * 读取调用器。相关处理委托给 {@code pathResolver.addNativeStub}。
         *
         * @param url 本次操作使用的 URL
         * @see org.apache.dubbo.rpc.ServerService#getInvoker
         */
        @Override
        public final Invoker<NativeStreams> getInvoker(URL url) {
            PathResolver pathResolver = url.getOrDefaultFrameworkModel()
                    .getExtensionLoader(PathResolver.class)
                    .getDefaultExtension();
            Map<String, StubMethodHandler<?, ?>> handlers = new HashMap<>();
            pathResolver.addNativeStub("/" + SERVICE_NAME + "/Collect");
            pathResolver.addNativeStub("/" + SERVICE_NAME + "/CollectAsync");
            // for compatibility
            pathResolver.addNativeStub("/" + JAVA_SERVICE_NAME + "/Collect");
            pathResolver.addNativeStub("/" + JAVA_SERVICE_NAME + "/CollectAsync");
            pathResolver.addNativeStub("/" + SERVICE_NAME + "/Chat");
            pathResolver.addNativeStub("/" + SERVICE_NAME + "/ChatAsync");
            // for compatibility
            pathResolver.addNativeStub("/" + JAVA_SERVICE_NAME + "/Chat");
            pathResolver.addNativeStub("/" + JAVA_SERVICE_NAME + "/ChatAsync");
            handlers.put(collectMethod.getMethodName(), new BiStreamMethodHandler<>(this::collect));
            handlers.put(chatMethod.getMethodName(), new BiStreamMethodHandler<>(this::chat));

            return new StubInvoker<>(this, url, NativeStreams.class, handlers);
        }

        /**
         * 内部调用 {@link #unimplementedMethodException}。
         *
         * @see org.apache.dubbo.xds.test.stream.NativeStreams#chat
         */
        @Override
        public StreamObserver<NativeStreamMessage> chat(StreamObserver<NativeStreamMessage> responseObserver) {
            throw unimplementedMethodException(chatMethod);
        }

        /**
         * 内部调用 {@link #unimplementedMethodException}。
         *
         * @see org.apache.dubbo.xds.test.stream.NativeStreams#collect
         */
        @Override
        public StreamObserver<NativeStreamMessage> collect(StreamObserver<NativeStreamMessage> responseObserver) {
            throw unimplementedMethodException(collectMethod);
        }

        /**
         * 读取服务描述符。
         *
         * @see org.apache.dubbo.rpc.ServerService#getServiceDescriptor
         */
        @Override
        public final ServiceDescriptor getServiceDescriptor() {
            return serviceDescriptor;
        }

        /**
         * 相关处理委托给 {@code serviceDescriptor.getInterfaceName}。
         *
         * @param methodDescriptor 方法描述符
         */
        private RpcException unimplementedMethodException(StubMethodDescriptor methodDescriptor) {
            return TriRpcStatus.UNIMPLEMENTED
                    .withDescription(String.format(
                            "Method %s is unimplemented",
                            "/" + serviceDescriptor.getInterfaceName() + "/" + methodDescriptor.getMethodName()))
                    .asException();
        }
    }
}
