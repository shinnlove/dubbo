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
package org.apache.dubbo.rpc.protocol.tri;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.constants.CommonConstants;
import org.apache.dubbo.common.serialize.MultipleSerialization;
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.config.Constants;
import org.apache.dubbo.remoting.transport.CodecSupport;
import org.apache.dubbo.remoting.utils.UrlUtils;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.Pack;
import org.apache.dubbo.rpc.model.PackableMethod;
import org.apache.dubbo.rpc.model.UnPack;
import org.apache.dubbo.rpc.model.WrapperUnPack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Iterator;
import java.util.stream.Stream;

import com.google.protobuf.Message;

import static org.apache.dubbo.common.constants.CommonConstants.$ECHO;
import static org.apache.dubbo.common.utils.ProtobufUtils.isProtobufClass;

/**
 * Triple 协议调用中的 {@code ReflectionPackableMethod}。
 * 承接 {@link org.apache.dubbo.rpc.model.PackableMethod} 的约定。
 * 主要处理入口为 {@code convertHessianFromWrapper}。
 */
public class ReflectionPackableMethod implements PackableMethod {

    /** 字符串常量，取值为 {@code "com.google.common.util.concurrent.ListenableFuture"}。 */
    private static final String GRPC_ASYNC_RETURN_CLASS = "com.google.common.util.concurrent.ListenableFuture";

    /** 字符串常量，取值为 {@code "java.util.concurrent.CompletableFuture"}。 */
    private static final String TRI_ASYNC_RETURN_CLASS = "java.util.concurrent.CompletableFuture";

    /** 字符串常量，取值为 {@code "reactor.core.publisher.Mono"}。 */
    private static final String REACTOR_RETURN_CLASS = "reactor.core.publisher.Mono";

    /** 字符串常量，取值为 {@code "io.reactivex.Single"}。 */
    private static final String RX_RETURN_CLASS = "io.reactivex.Single";

    /** 字符串常量，取值为 {@code "io.grpc.stub.StreamObserver"}。 */
    private static final String GRPC_STREAM_CLASS = "io.grpc.stub.StreamObserver";

    private static final Pack PB_PACK = o -> ((Message) o).toByteArray();

    /** 保存 {@link #getRequestPack} 返回的值。 */
    private final Pack requestPack;

    /** 保存 {@link #getResponsePack} 返回的值。 */
    private final Pack responsePack;

    /** 保存 {@link #getRequestUnpack} 返回的值。 */
    private final UnPack requestUnpack;

    /** 保存 {@link #getResponseUnpack} 返回的值。 */
    private final UnPack responseUnpack;

    /** 保存 {@link #needWrapper} 返回的值。 */
    private final boolean needWrapper;

    private final Collection<String> allSerialize;

    /**
     * 返回字段 {@code needWrapper}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#needWrapper
     */
    @Override
    public boolean needWrapper() {
        return this.needWrapper;
    }

    /**
     * 构造时保存{@code allSerialize}。
     *
     * @param method 方法
     * @param url 本次操作使用的 URL
     * @param serializeName 序列化名称
     */
    public ReflectionPackableMethod(
            MethodDescriptor method, URL url, String serializeName, Collection<String> allSerialize) {
        Class<?>[] actualRequestTypes;
        Class<?> actualResponseType;
        switch (method.getRpcType()) {
            case CLIENT_STREAM:
            case BI_STREAM:
            case SERVER_STREAM:
                actualRequestTypes = method.getActualRequestTypes();
                actualResponseType = method.getActualResponseType();
                break;
            case UNARY:
                actualRequestTypes = method.getParameterClasses();
                actualResponseType = (Class<?>) method.getReturnTypes()[0];
                break;
            default:
                throw new IllegalStateException("Can not reach here");
        }

        boolean singleArgument = method.getRpcType() != MethodDescriptor.RpcType.UNARY;
        this.needWrapper = needWrap(method, actualRequestTypes, actualResponseType);
        if (!needWrapper) {
            requestPack = new PbArrayPacker(singleArgument);
            responsePack = PB_PACK;
            requestUnpack = new PbUnpack<>(actualRequestTypes[0]);
            responseUnpack = new PbUnpack<>(actualResponseType);
        } else {
            final MultipleSerialization serialization = url.getOrDefaultFrameworkModel()
                    .getExtensionLoader(MultipleSerialization.class)
                    .getExtension(url.getParameter(Constants.MULTI_SERIALIZATION_KEY, CommonConstants.DEFAULT_KEY));

            // client
            this.requestPack =
                    new WrapRequestPack(serialization, url, serializeName, actualRequestTypes, singleArgument);
            this.responseUnpack = new WrapResponseUnpack(serialization, url, allSerialize, actualResponseType);

            // server
            this.responsePack = new WrapResponsePack(serialization, url, serializeName, actualResponseType);
            this.requestUnpack = new WrapRequestUnpack(serialization, url, allSerialize, actualRequestTypes);
        }
        this.allSerialize = allSerialize;
    }

    /**
     * 相关处理委托给 {@code UrlUtils.serializationOrDefault}。
     *
     * @param methodDescriptor 方法描述符
     * @param url 本次操作使用的 URL
     */
    public static ReflectionPackableMethod init(MethodDescriptor methodDescriptor, URL url) {
        String serializeName = UrlUtils.serializationOrDefault(url);
        Collection<String> allSerialize = UrlUtils.allSerializations(url);
        return new ReflectionPackableMethod(methodDescriptor, url, serializeName, allSerialize);
    }

    /**
     * 判断流类型条件是否成立。相关处理委托给 {@code StreamObserver.class.isAssignableFrom}。
     *
     * @param type 类型
     * @return 条件是否成立
     */
    public static boolean isStreamType(Class<?> type) {
        return StreamObserver.class.isAssignableFrom(type) || GRPC_STREAM_CLASS.equalsIgnoreCase(type.getName());
    }

    /**
     * {@code $ECHO.equals(methodName)} 成立时返回 {@code true}。
     * 其中判断流类型条件是否成立的步骤交给 {@link #isStreamType}。
     *
     * Determine if the request and response instance should be wrapped in Protobuf wrapper object
     *
     * @return true if the request and response object is not generated by protobuf
     * @param methodDescriptor 方法描述符
     */
    public static boolean needWrap(
            MethodDescriptor methodDescriptor, Class<?>[] parameterClasses, Class<?> returnClass) {
        String methodName = methodDescriptor.getMethodName();
        // generic call must be wrapped
        if (CommonConstants.$INVOKE.equals(methodName) || CommonConstants.$INVOKE_ASYNC.equals(methodName)) {
            return true;
        }
        // echo must be wrapped
        if ($ECHO.equals(methodName)) {
            return true;
        }
        boolean returnClassProtobuf = isProtobufClass(returnClass);
        // Response foo()
        if (parameterClasses.length == 0) {
            return !returnClassProtobuf;
        }
        int protobufParameterCount = 0;
        int javaParameterCount = 0;
        int streamParameterCount = 0;
        boolean secondParameterStream = false;
        // count normal and protobuf param
        for (int i = 0; i < parameterClasses.length; i++) {
            Class<?> parameterClass = parameterClasses[i];
            if (isProtobufClass(parameterClass)) {
                protobufParameterCount++;
            } else {
                if (isStreamType(parameterClass)) {
                    if (i == 1) {
                        secondParameterStream = true;
                    }
                    streamParameterCount++;
                } else {
                    javaParameterCount++;
                }
            }
        }
        // more than one stream param
        if (streamParameterCount > 1) {
            throw new IllegalStateException("method params error: more than one Stream params. method=" + methodName);
        }
        // protobuf only support one param
        if (protobufParameterCount >= 2) {
            throw new IllegalStateException("method params error: more than one protobuf params. method=" + methodName);
        }
        // server stream support one normal param and one stream param
        if (streamParameterCount == 1) {
            if (javaParameterCount + protobufParameterCount > 1) {
                throw new IllegalStateException(
                        "method params error: server stream does not support more than one normal param." + " method="
                                + methodName);
            }
            // server stream: void foo(Request, StreamObserver<Response>)
            if (!secondParameterStream) {
                throw new IllegalStateException(
                        "method params error: server stream's second param must be StreamObserver." + " method="
                                + methodName);
            }
        }
        if (methodDescriptor.getRpcType() != MethodDescriptor.RpcType.UNARY) {
            if (MethodDescriptor.RpcType.SERVER_STREAM == methodDescriptor.getRpcType()) {
                if (!secondParameterStream) {
                    throw new IllegalStateException(
                            "method params error:server stream's second param must be StreamObserver." + " method="
                                    + methodName);
                }
            }
            // param type must be consistent
            if (returnClassProtobuf) {
                if (javaParameterCount > 0) {
                    throw new IllegalStateException(
                            "method params error: both normal and protobuf param found. method=" + methodName);
                }
            } else {
                if (protobufParameterCount > 0) {
                    throw new IllegalStateException("method params error method=" + methodName);
                }
            }
        } else {
            if (streamParameterCount > 0) {
                throw new IllegalStateException(
                        "method params error: unary method should not contain any StreamObserver." + " method="
                                + methodName);
            }
            if (protobufParameterCount > 0 && returnClassProtobuf) {
                return false;
            }
            // handler reactor or rxjava only consider gen by proto
            if (isMono(returnClass) || isRx(returnClass)) {
                return false;
            }
            if (protobufParameterCount <= 0 && !returnClassProtobuf) {
                return true;
            }
            // handle grpc stub only consider gen by proto
            if (GRPC_ASYNC_RETURN_CLASS.equalsIgnoreCase(returnClass.getName()) && protobufParameterCount == 1) {
                return false;
            }
            // handle dubbo generated method
            if (TRI_ASYNC_RETURN_CLASS.equalsIgnoreCase(returnClass.getName())) {
                Class<?> actualReturnClass = (Class<?>)
                        ((ParameterizedType) methodDescriptor.getMethod().getGenericReturnType())
                                .getActualTypeArguments()[0];
                boolean actualReturnClassProtobuf = isProtobufClass(actualReturnClass);
                if (actualReturnClassProtobuf && protobufParameterCount == 1) {
                    return false;
                }
                if (!actualReturnClassProtobuf && protobufParameterCount == 0) {
                    return true;
                }
            }
            // todo remove this in future
            boolean ignore = checkNeedIgnore(returnClass);
            if (ignore) {
                return protobufParameterCount != 1;
            }
            throw new IllegalStateException("method params error method=" + methodName);
        }
        // java param should be wrapped
        return javaParameterCount > 0;
    }

    /**
     * 检查当前状态。判定条件为 {@code Iterator.class.isAssignableFrom(returnClass)}。
     *
     * fixme will produce error on grpc. but is harmless so ignore now
     *
     * @return 条件是否成立
     */
    static boolean checkNeedIgnore(Class<?> returnClass) {
        return Iterator.class.isAssignableFrom(returnClass);
    }

    /**
     * 检查当前状态。判定条件为 {@code REACTOR_RETURN_CLASS.equalsIgnoreCase(clz.getName())}。
     *
     * @return 条件是否成立
     */
    static boolean isMono(Class<?> clz) {
        return REACTOR_RETURN_CLASS.equalsIgnoreCase(clz.getName());
    }

    /**
     * 检查当前状态。判定条件为 {@code RX_RETURN_CLASS.equalsIgnoreCase(clz.getName())}。
     *
     * @return 条件是否成立
     */
    static boolean isRx(Class<?> clz) {
        return RX_RETURN_CLASS.equalsIgnoreCase(clz.getName());
    }

    /**
     * {@code TripleConstants.HESSIAN4.equals(serializeType)} 成立时返回 {@code TripleConstants.HESSIAN2}。
     *
     * @param serializeType 序列化类型
     */
    private static String convertHessianFromWrapper(String serializeType) {
        if (TripleConstants.HESSIAN4.equals(serializeType)) {
            return TripleConstants.HESSIAN2;
        }
        return serializeType;
    }

    static Class<?> obtainActualTypeInStreamObserver(Type typeInStreamObserver) {
        return (Class<?>)
                (typeInStreamObserver instanceof ParameterizedType
                        ? ((ParameterizedType) typeInStreamObserver).getRawType()
                        : typeInStreamObserver);
    }

    /**
     * 返回字段 {@code requestPack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getRequestPack
     */
    @Override
    public Pack getRequestPack() {
        return requestPack;
    }

    /**
     * 返回字段 {@code responsePack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getResponsePack
     */
    @Override
    public Pack getResponsePack() {
        return responsePack;
    }

    /**
     * 返回字段 {@code responseUnpack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getResponseUnpack
     */
    @Override
    public UnPack getResponseUnpack() {
        return responseUnpack;
    }

    /**
     * 返回字段 {@code requestUnpack}。
     *
     * @see org.apache.dubbo.rpc.model.PackableMethod#getRequestUnpack
     */
    @Override
    public UnPack getRequestUnpack() {
        return requestUnpack;
    }

    /**
     * Triple 协议调用中的 {@code WrapResponsePack}。
     * 承接 {@link org.apache.dubbo.rpc.model.Pack} 的约定。
     */
    private static class WrapResponsePack implements Pack {

        /** 在 {@code pack} 中通过 {@code serialize} 访问的 {@code MultipleSerialization}。 */
        private final MultipleSerialization multipleSerialization;

        private final URL url;

        /** 实际值响应类型。 */
        private final Class<?> actualResponseType;
        // wrapper request set serialize type
        /** 请求序列化。 */
        String requestSerialize;

        /**
         * 构造时保存{@code multipleSerialization}、URL、实际值响应类型。
         *
         * @param url 本次操作使用的 URL
         * @param defaultSerialize 默认序列化
         * @param actualResponseType 实际值响应类型
         */
        private WrapResponsePack(
                MultipleSerialization multipleSerialization,
                URL url,
                String defaultSerialize,
                Class<?> actualResponseType) {
            this.multipleSerialization = multipleSerialization;
            this.url = url;
            this.actualResponseType = actualResponseType;
            this.requestSerialize = defaultSerialize;
        }

        /**
         * 相关处理委托给 {@code multipleSerialization.serialize}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.rpc.model.Pack#pack(Object)
         */
        @Override
        public byte[] pack(Object obj) throws IOException {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            multipleSerialization.serialize(url, requestSerialize, actualResponseType, obj, bos);
            return TripleCustomerProtocolWrapper.TripleResponseWrapper.Builder.newBuilder()
                    .setSerializeType(requestSerialize)
                    .setType(actualResponseType.getName())
                    .setData(bos.toByteArray())
                    .build()
                    .toByteArray();
        }

        /**
         * 相关处理委托给 {@code multipleSerialization.serialize}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.rpc.model.Pack#pack(Object,java.io.OutputStream)
         */
        @Override
        public void pack(Object obj, OutputStream out) throws IOException {
            ByteArrayOutputStream dataBos = new ByteArrayOutputStream();
            multipleSerialization.serialize(url, requestSerialize, actualResponseType, obj, dataBos);
            TripleCustomerProtocolWrapper.TripleResponseWrapper.Builder.newBuilder()
                    .setSerializeType(requestSerialize)
                    .setType(actualResponseType.getName())
                    .setData(dataBos.toByteArray())
                    .build()
                    .writeTo(out);
        }
    }

    /**
     * Triple 协议调用中的 {@code WrapResponseUnpack}。
     * 承接 {@link org.apache.dubbo.rpc.model.WrapperUnPack} 的约定。
     * 主要处理入口为 {@code deserializeFromWrapper}。
     */
    private static class WrapResponseUnpack implements WrapperUnPack {

        /** 序列化方式。 */
        private final MultipleSerialization serialization;

        private final URL url;
        private final Class<?> returnClass;

        private final Collection<String> allSerialize;

        /**
         * 构造时保存序列化方式、URL、{@code returnClass}。
         *
         * @param serialization 序列化方式
         * @param url 本次操作使用的 URL
         */
        private WrapResponseUnpack(
                MultipleSerialization serialization, URL url, Collection<String> allSerialize, Class<?> returnClass) {
            this.serialization = serialization;
            this.url = url;
            this.returnClass = returnClass;
            this.allSerialize = allSerialize;
        }

        /**
         * 结果取自 {@code unpack(data, false)}。
         *
         * @param data 数据
         * @see org.apache.dubbo.rpc.model.WrapperUnPack#unpack(byte[])
         */
        @Override
        public Object unpack(byte[] data) throws IOException, ClassNotFoundException {
            return unpack(data, false);
        }

        /**
         * 内部调用 {@link #deserializeFromWrapper}。
         *
         * @param data 数据
         * @see org.apache.dubbo.rpc.model.WrapperUnPack#unpack(byte[],boolean)
         */
        @Override
        public Object unpack(byte[] data, boolean isReturnTriException) throws IOException, ClassNotFoundException {
            TripleCustomerProtocolWrapper.TripleResponseWrapper wrapper =
                    TripleCustomerProtocolWrapper.TripleResponseWrapper.parseFrom(data);
            return deserializeFromWrapper(wrapper, isReturnTriException);
        }

        /**
         * 内部调用 {@link #deserializeFromWrapper}。
         *
         * @param inputStream 输入流
         * @see org.apache.dubbo.rpc.model.WrapperUnPack#unpack(java.io.InputStream,boolean)
         */
        @Override
        public Object unpack(InputStream inputStream, boolean isReturnTriException) throws Exception {
            TripleCustomerProtocolWrapper.TripleResponseWrapper wrapper =
                    TripleCustomerProtocolWrapper.TripleResponseWrapper.parseFrom(inputStream);
            return deserializeFromWrapper(wrapper, isReturnTriException);
        }

        /**
         * 相关处理委托给 {@code wrapper.getSerializeType}。
         *
         * @param wrapper 包装器
         */
        private Object deserializeFromWrapper(
                TripleCustomerProtocolWrapper.TripleResponseWrapper wrapper, boolean isReturnTriException)
                throws IOException, ClassNotFoundException {
            final String serializeType = convertHessianFromWrapper(wrapper.getSerializeType());

            CodecSupport.checkSerialization(serializeType, allSerialize);

            ByteArrayInputStream bais = new ByteArrayInputStream(wrapper.getData());
            if (isReturnTriException) {
                return serialization.deserialize(url, serializeType, Exception.class, bais);
            }
            return serialization.deserialize(url, serializeType, returnClass, bais);
        }
    }

    /**
     * Triple 协议调用中的 {@code WrapRequestPack}。
     * 承接 {@link org.apache.dubbo.rpc.model.Pack} 的约定。
     * 主要处理入口为 {@code buildWrapper}。
     */
    private static class WrapRequestPack implements Pack {

        /** 序列化。 */
        private final String serialize;

        /** 在 {@link #buildWrapper} 中通过 {@code serialize} 访问的 {@code MultipleSerialization}。 */
        private final MultipleSerialization multipleSerialization;

        /** 实参数组类型。 */
        private final String[] argumentsType;

        /** 实际值请求类型集合。 */
        private final Class<?>[] actualRequestTypes;

        private final URL url;
        private final boolean singleArgument;

        /**
         * 构造时保存URL、{@code multipleSerialization}、实际值请求类型集合。
         *
         * @param url 本次操作使用的 URL
         * @param serialize 序列化
         * @param actualRequestTypes 实际值请求类型集合
         */
        private WrapRequestPack(
                MultipleSerialization multipleSerialization,
                URL url,
                String serialize,
                Class<?>[] actualRequestTypes,
                boolean singleArgument) {
            this.url = url;
            this.serialize = convertHessianToWrapper(serialize);
            this.multipleSerialization = multipleSerialization;
            this.actualRequestTypes = actualRequestTypes;
            this.argumentsType =
                    Stream.of(actualRequestTypes).map(Class::getName).toArray(String[]::new);
            this.singleArgument = singleArgument;
        }

        /**
         * 结果取自 {@code buildWrapper(obj).toByteArray()}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.rpc.model.Pack#pack(Object)
         */
        @Override
        public byte[] pack(Object obj) throws IOException {
            return buildWrapper(obj).toByteArray();
        }

        /**
         * 将处理委托给下层对象。具体调用 {@code buildWrapper(obj).writeTo(out)}。
         *
         * @param obj 对象
         * @see org.apache.dubbo.rpc.model.Pack#pack(Object,java.io.OutputStream)
         */
        @Override
        public void pack(Object obj, OutputStream out) throws IOException {
            buildWrapper(obj).writeTo(out);
        }

        /**
         * 构造包装器。
         * {@code actualRequestTypes == null || actualRequestTypes.length == 0} 成立时返回 {@code builder.build()}。
         *
         * @param obj 对象
         */
        private TripleCustomerProtocolWrapper.TripleRequestWrapper buildWrapper(Object obj) throws IOException {
            Object[] arguments;
            if (singleArgument) {
                arguments = new Object[] {obj};
            } else {
                arguments = (Object[]) obj;
            }
            TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder builder =
                    TripleCustomerProtocolWrapper.TripleRequestWrapper.Builder.newBuilder();
            builder.setSerializeType(serialize);
            for (String type : argumentsType) {
                builder.addArgTypes(type);
            }
            if (actualRequestTypes == null || actualRequestTypes.length == 0) {
                return builder.build();
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            for (int i = 0; i < arguments.length; i++) {
                Object argument = arguments[i];
                multipleSerialization.serialize(url, serialize, actualRequestTypes[i], argument, bos);
                builder.addArgs(bos.toByteArray());
                bos.reset();
            }
            return builder.build();
        }

        /**
         * {@code TripleConstants.HESSIAN2.equals(serializeType)} 成立时返回 {@code TripleConstants.HESSIAN4}。
         *
         * Convert hessian version from Dubbo's SPI version(hessian2) to wrapper API version
         * (hessian4)
         *
         * @param serializeType literal type
         * @return hessian4 if the param is hessian2, otherwise return the param
         */
        private String convertHessianToWrapper(String serializeType) {
            if (TripleConstants.HESSIAN2.equals(serializeType)) {
                return TripleConstants.HESSIAN4;
            }
            return serializeType;
        }
    }

    /**
     * Triple 协议调用中的 {@code WrapRequestUnpack}。
     * 承接 {@link org.apache.dubbo.rpc.model.WrapperUnPack} 的约定。
     * 主要处理入口为 {@code deserializeFromWrapper}。
     */
    private class WrapRequestUnpack implements WrapperUnPack {

        /** 序列化方式。 */
        private final MultipleSerialization serialization;

        private final URL url;

        /** 实际值请求类型集合。 */
        private final Class<?>[] actualRequestTypes;

        private final Collection<String> allSerialize;

        /**
         * 构造时保存序列化方式、URL、实际值请求类型集合。
         *
         * @param serialization 序列化方式
         * @param url 本次操作使用的 URL
         * @param actualRequestTypes 实际值请求类型集合
         */
        private WrapRequestUnpack(
                MultipleSerialization serialization,
                URL url,
                Collection<String> allSerialize,
                Class<?>[] actualRequestTypes) {
            this.serialization = serialization;
            this.url = url;
            this.actualRequestTypes = actualRequestTypes;
            this.allSerialize = allSerialize;
        }

        /**
         * 内部调用 {@link #deserializeFromWrapper}。
         *
         * @param data 数据
         * @see org.apache.dubbo.rpc.model.WrapperUnPack#unpack(byte[],boolean)
         */
        @Override
        public Object unpack(byte[] data, boolean isReturnTriException) throws IOException, ClassNotFoundException {
            TripleCustomerProtocolWrapper.TripleRequestWrapper wrapper =
                    TripleCustomerProtocolWrapper.TripleRequestWrapper.parseFrom(data);
            return deserializeFromWrapper(wrapper);
        }

        /**
         * 内部调用 {@link #deserializeFromWrapper}。
         *
         * @param inputStream 输入流
         * @see org.apache.dubbo.rpc.model.WrapperUnPack#unpack(java.io.InputStream,boolean)
         */
        @Override
        public Object unpack(InputStream inputStream, boolean isReturnTriException) throws Exception {
            TripleCustomerProtocolWrapper.TripleRequestWrapper wrapper =
                    TripleCustomerProtocolWrapper.TripleRequestWrapper.parseFrom(inputStream);
            return deserializeFromWrapper(wrapper);
        }

        /**
         * 相关处理委托给 {@code wrapper.getSerializeType}。
         *
         * @param wrapper 包装器
         */
        private Object[] deserializeFromWrapper(TripleCustomerProtocolWrapper.TripleRequestWrapper wrapper)
                throws IOException, ClassNotFoundException {
            String wrapperSerializeType = convertHessianFromWrapper(wrapper.getSerializeType());
            CodecSupport.checkSerialization(wrapperSerializeType, allSerialize);

            Object[] ret = new Object[wrapper.getArgs().size()];
            ((WrapResponsePack) responsePack).requestSerialize = wrapper.getSerializeType();
            for (int i = 0; i < wrapper.getArgs().size(); i++) {
                ByteArrayInputStream bais =
                        new ByteArrayInputStream(wrapper.getArgs().get(i));
                ret[i] = serialization.deserialize(url, wrapper.getSerializeType(), actualRequestTypes[i], bais);
            }
            return ret;
        }
    }
}
