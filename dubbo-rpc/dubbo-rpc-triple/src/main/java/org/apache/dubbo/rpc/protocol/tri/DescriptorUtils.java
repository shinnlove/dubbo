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
import org.apache.dubbo.common.stream.StreamObserver;
import org.apache.dubbo.common.utils.CollectionUtils;
import org.apache.dubbo.remoting.http12.exception.UnimplementedException;
import org.apache.dubbo.rpc.Invoker;
import org.apache.dubbo.rpc.model.MethodDescriptor;
import org.apache.dubbo.rpc.model.ProviderModel;
import org.apache.dubbo.rpc.model.ServiceDescriptor;
import org.apache.dubbo.rpc.protocol.tri.TripleCustomerProtocolWrapper.TripleRequestWrapper;
import org.apache.dubbo.rpc.service.ServiceDescriptorInternalCache;
import org.apache.dubbo.rpc.stub.StubSuppliers;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

/**
 * Triple 协议调用中的 {@code DescriptorUtils}。
 * 可从 {@code parseRequestWrapper} 查看具体处理。
 *
 * The MetaUtils provides utility methods for working with service descriptors and method descriptors.
 */
public final class DescriptorUtils {

    private DescriptorUtils() {}

    /**
     * 查找服务描述符。结果为空时抛出 {@code UnimplementedException}。
     *
     * @param invoker 调用器
     * @param serviceName 服务名
     */
    public static ServiceDescriptor findServiceDescriptor(Invoker<?> invoker, String serviceName, boolean hasStub)
            throws UnimplementedException {
        ServiceDescriptor result;
        if (hasStub) {
            result = getStubServiceDescriptor(invoker.getUrl(), serviceName);
        } else {
            result = getReflectionServiceDescriptor(invoker.getUrl());
        }
        if (result == null) {
            throw new UnimplementedException("service:" + serviceName);
        }
        return result;
    }

    /**
     * 相关处理委托给 {@code url.getServiceModel}。
     *
     * @param url 本次操作使用的 URL
     * @param serviceName 服务名
     */
    public static ServiceDescriptor getStubServiceDescriptor(URL url, String serviceName) {
        ServiceDescriptor serviceDescriptor;
        if (url.getServiceModel() != null) {
            serviceDescriptor = url.getServiceModel().getServiceModel();
        } else {
            serviceDescriptor = StubSuppliers.getServiceDescriptor(serviceName);
        }
        return serviceDescriptor;
    }

    /**
     * {@code providerModel == null || providerModel.getServiceModel() == null} 成立时返回 {@code null}。
     * 相关处理委托给 {@code url.getServiceModel}。
     *
     * @param url 本次操作使用的 URL
     */
    public static ServiceDescriptor getReflectionServiceDescriptor(URL url) {
        ProviderModel providerModel = (ProviderModel) url.getServiceModel();
        if (providerModel == null || providerModel.getServiceModel() == null) {
            return null;
        }
        return providerModel.getServiceModel();
    }

    /**
     * 查找方法描述符。内部调用 {@link #findReflectionMethodDescriptor}。
     *
     * @param serviceDescriptor 服务描述符
     * @param originalMethodName 原始方法名称
     */
    public static MethodDescriptor findMethodDescriptor(
            ServiceDescriptor serviceDescriptor, String originalMethodName, boolean hasStub)
            throws UnimplementedException {
        MethodDescriptor result;
        if (hasStub) {
            result = serviceDescriptor.getMethods(originalMethodName).get(0);
        } else {
            result = findReflectionMethodDescriptor(serviceDescriptor, originalMethodName);
        }
        return result;
    }

    /**
     * 方法描述符有值时返回 {@code methodDescriptor}。
     * 内部调用 {@link #findWellKnownMethodDescriptor}。
     *
     * @param serviceDescriptor 服务描述符
     * @param methodName 方法名
     */
    public static MethodDescriptor findReflectionMethodDescriptor(
            ServiceDescriptor serviceDescriptor, String methodName) {
        MethodDescriptor methodDescriptor = findWellKnownMethodDescriptor(methodName);
        if (methodDescriptor != null) {
            return methodDescriptor;
        }

        List<MethodDescriptor> methodDescriptors = serviceDescriptor.getMethods(methodName);
        methodDescriptor = findSingleOrGeneratedUnaryMethodDescriptor(methodDescriptors);
        if (methodDescriptor == null && CollectionUtils.isNotEmpty(methodDescriptors)) {
            throw new UnimplementedException("method:" + methodName);
        }
        return methodDescriptor;
    }

    /**
     * 查找Triple方法描述符。方法描述符有值时返回 {@code methodDescriptor}。
     *
     * @param serviceDescriptor 服务描述符
     * @param methodName 方法名
     * @param rawMessage 原始内容消息
     */
    public static MethodDescriptor findTripleMethodDescriptor(
            ServiceDescriptor serviceDescriptor, String methodName, InputStream rawMessage) throws IOException {
        MethodDescriptor methodDescriptor = findWellKnownMethodDescriptor(methodName);
        if (methodDescriptor != null) {
            return methodDescriptor;
        }

        List<MethodDescriptor> methodDescriptors = serviceDescriptor.getMethods(methodName);
        if (CollectionUtils.isEmpty(methodDescriptors)) {
            throw new UnimplementedException("method:" + methodName);
        }
        if (methodDescriptors.size() == 1) {
            return methodDescriptors.get(0);
        }

        TripleRequestWrapper request = parseRequestWrapper(rawMessage);
        List<String> argTypes = request == null ? null : request.getArgTypes();
        if (argTypes != null) {
            MethodDescriptor matchedDescriptor =
                    findMethodDescriptorByParamTypes(methodDescriptors, argTypes.toArray(new String[0]));
            if (matchedDescriptor != null) {
                return matchedDescriptor;
            }
            if (CollectionUtils.isNotEmpty(argTypes)) {
                throw new UnimplementedException("method:" + methodName);
            }
        }

        MethodDescriptor generatedUnaryDescriptor = findGeneratedUnaryMethodDescriptor(methodDescriptors);
        if (generatedUnaryDescriptor != null) {
            return generatedUnaryDescriptor;
        }
        throw new UnimplementedException("method:" + methodName);
    }

    /**
     * {@code CollectionUtils.isEmpty(methodDescriptors)} 成立时返回 {@code null}。
     * 内部调用 {@link #findGeneratedUnaryMethodDescriptor}。
     */
    private static MethodDescriptor findSingleOrGeneratedUnaryMethodDescriptor(
            List<MethodDescriptor> methodDescriptors) {
        if (CollectionUtils.isEmpty(methodDescriptors)) {
            return null;
        }
        // In most cases there is only one method
        if (methodDescriptors.size() == 1) {
            return methodDescriptors.get(0);
        }
        return findGeneratedUnaryMethodDescriptor(methodDescriptors);
    }

    /**
     * 解析请求包装器。相关处理委托给 {@code rawMessage.mark}。
     *
     * @param rawMessage 原始内容消息
     */
    private static TripleRequestWrapper parseRequestWrapper(InputStream rawMessage) throws IOException {
        rawMessage.mark(Integer.MAX_VALUE);
        try {
            return TripleRequestWrapper.parseFrom(rawMessage);
        } finally {
            rawMessage.reset();
        }
    }

    /**
     * 其中判断泛化调用标记条件是否成立的步骤交给 {@link #isGeneric}。
     *
     * @param methodName 方法名
     */
    private static MethodDescriptor findWellKnownMethodDescriptor(String methodName) {
        if (isGeneric(methodName)) {
            return ServiceDescriptorInternalCache.genericService()
                    .getMethods(methodName)
                    .get(0);
        }
        if (isEcho(methodName)) {
            return ServiceDescriptorInternalCache.echoService()
                    .getMethods(methodName)
                    .get(0);
        }
        return null;
    }

    /**
     * 相关处理委托给 {@code descriptor.getCompatibleParamSignatures}。
     *
     * @param paramTypes 参数类型集合
     */
    private static MethodDescriptor findMethodDescriptorByParamTypes(
            List<MethodDescriptor> methodDescriptors, String[] paramTypes) {
        for (MethodDescriptor descriptor : methodDescriptors) {
            // wrapper mode the method can overload so maybe list
            if (Arrays.equals(descriptor.getCompatibleParamSignatures(), paramTypes)) {
                return descriptor;
            }
        }
        return null;
    }

    /**
     * {@code methodDescriptors.size() != 2} 成立时返回 {@code null}。
     * 其中读取服务端流请求类型集合的步骤交给 {@link #getServerStreamRequestTypes}。
     */
    private static MethodDescriptor findGeneratedUnaryMethodDescriptor(List<MethodDescriptor> methodDescriptors) {
        // Generated unary methods may expose two Java methods for the same RPC:
        // Response foo(Request)
        // void foo(Request, StreamObserver<Response>)
        if (methodDescriptors.size() != 2) {
            return null;
        }

        MethodDescriptor unaryMethodDescriptor = null;
        MethodDescriptor serverStreamMethodDescriptor = null;
        for (MethodDescriptor descriptor : methodDescriptors) {
            if (descriptor.getRpcType() == MethodDescriptor.RpcType.UNARY) {
                unaryMethodDescriptor = descriptor;
            } else if (descriptor.getRpcType() == MethodDescriptor.RpcType.SERVER_STREAM) {
                serverStreamMethodDescriptor = descriptor;
            }
        }
        if (unaryMethodDescriptor == null || serverStreamMethodDescriptor == null) {
            return null;
        }
        if (!Arrays.equals(
                unaryMethodDescriptor.getParameterClasses(),
                getServerStreamRequestTypes(serverStreamMethodDescriptor))) {
            return null;
        }
        if (!isSameResponseType(unaryMethodDescriptor, serverStreamMethodDescriptor)) {
            return null;
        }
        return unaryMethodDescriptor;
    }

    /**
     * 读取服务端流请求类型集合。
     * 相关处理委托给 {@code serverStreamMethodDescriptor.getParameterClasses}。
     *
     * @param serverStreamMethodDescriptor 服务端流方法描述符
     * @return 服务端流请求类型集合
     */
    private static Class<?>[] getServerStreamRequestTypes(MethodDescriptor serverStreamMethodDescriptor) {
        Class<?>[] parameterClasses = serverStreamMethodDescriptor.getParameterClasses();
        if (parameterClasses.length == 0
                || !StreamObserver.class.isAssignableFrom(parameterClasses[parameterClasses.length - 1])) {
            return null;
        }
        return Arrays.copyOf(parameterClasses, parameterClasses.length - 1);
    }

    /**
     * {@code returnTypes.length == 0 || !(returnTypes[0] instanceof Class)} 成立时返回 {@code false}。
     * 相关处理委托给 {@code unaryMethodDescriptor.getReturnTypes}。
     *
     * @param serverStreamMethodDescriptor 服务端流方法描述符
     * @return 条件是否成立
     */
    private static boolean isSameResponseType(
            MethodDescriptor unaryMethodDescriptor, MethodDescriptor serverStreamMethodDescriptor) {
        Type[] returnTypes = unaryMethodDescriptor.getReturnTypes();
        if (returnTypes.length == 0 || !(returnTypes[0] instanceof Class)) {
            return false;
        }
        Class<?> actualResponseType = serverStreamMethodDescriptor.getActualResponseType();
        if (actualResponseType == null) {
            return false;
        }
        return returnTypes[0].equals(actualResponseType);
    }

    /**
     * 判断泛化调用标记条件是否成立。
     *
     * @param methodName 方法名
     * @return 条件是否成立
     */
    private static boolean isGeneric(String methodName) {
        return CommonConstants.$INVOKE.equals(methodName) || CommonConstants.$INVOKE_ASYNC.equals(methodName);
    }

    /**
     * 检查当前状态。判定条件为 {@code CommonConstants.$ECHO.equals(methodName)}。
     *
     * @param methodName 方法名
     * @return 条件是否成立
     */
    private static boolean isEcho(String methodName) {
        return CommonConstants.$ECHO.equals(methodName);
    }
}
