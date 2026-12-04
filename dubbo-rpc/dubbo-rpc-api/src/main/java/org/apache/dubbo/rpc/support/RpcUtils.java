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
package org.apache.dubbo.rpc.support;

import org.apache.dubbo.common.URL;
import org.apache.dubbo.common.logger.ErrorTypeAwareLogger;
import org.apache.dubbo.common.logger.LoggerFactory;
import org.apache.dubbo.common.utils.ReflectUtils;
import org.apache.dubbo.common.utils.StringUtils;
import org.apache.dubbo.rpc.Invocation;
import org.apache.dubbo.rpc.InvokeMode;
import org.apache.dubbo.rpc.RpcContext;
import org.apache.dubbo.rpc.RpcInvocation;
import org.apache.dubbo.rpc.TimeoutCountDown;
import org.apache.dubbo.rpc.service.GenericService;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.apache.dubbo.common.constants.CommonConstants.$INVOKE;
import static org.apache.dubbo.common.constants.CommonConstants.$INVOKE_ASYNC;
import static org.apache.dubbo.common.constants.CommonConstants.ENABLE_TIMEOUT_COUNTDOWN_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.GENERIC_PARAMETER_DESC;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_ATTACHMENT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_ATTACHMENT_KEY_LOWER;
import static org.apache.dubbo.common.constants.CommonConstants.TIMEOUT_KEY;
import static org.apache.dubbo.common.constants.CommonConstants.TIME_COUNTDOWN_KEY;
import static org.apache.dubbo.common.constants.LoggerCodeConstants.COMMON_REFLECTIVE_OPERATION_FAILED;
import static org.apache.dubbo.rpc.Constants.$ECHO;
import static org.apache.dubbo.rpc.Constants.$ECHO_PARAMETER_DESC;
import static org.apache.dubbo.rpc.Constants.ASYNC_KEY;
import static org.apache.dubbo.rpc.Constants.AUTO_ATTACH_INVOCATIONID_KEY;
import static org.apache.dubbo.rpc.Constants.ID_KEY;
import static org.apache.dubbo.rpc.Constants.RETURN_KEY;

/**
 * 从 URL、Invocation 和服务模型中解析方法、调用模式、返回类型及剩余超时。协议与集群实现共用这些规则。
 */
public class RpcUtils {

    /** 记录 RpcUtils 的运行日志。 */
    private static final ErrorTypeAwareLogger logger = LoggerFactory.getErrorTypeAwareLogger(RpcUtils.class);

    private static final AtomicLong INVOKE_ID = new AtomicLong(0);

    /**
     * 读取返回类型。内部调用 {@link #getMethodByService}。
     *
     * @param invocation 本次调用描述
     * @return 返回类型
     */
    public static Class<?> getReturnType(Invocation invocation) {
        try {
            if (invocation != null
                    && invocation.getInvoker() != null
                    && invocation.getInvoker().getUrl() != null
                    && invocation.getInvoker().getInterface() != GenericService.class
                    && !invocation.getMethodName().startsWith("$")) {
                String service = invocation.getInvoker().getUrl().getServiceInterface();
                if (StringUtils.isNotEmpty(service)) {
                    Method method = getMethodByService(invocation, service);
                    return method == null ? null : method.getReturnType();
                }
            }
        } catch (Throwable t) {
            logger.warn(COMMON_REFLECTIVE_OPERATION_FAILED, "", "", t.getMessage(), t);
        }
        return null;
    }

    /**
     * 读取返回类型集合。内部调用 {@link #getMethodByService}。
     *
     * @param invocation 本次调用描述
     * @return 返回类型集合
     */
    public static Type[] getReturnTypes(Invocation invocation) {
        try {
            if (invocation != null
                    && invocation.getInvoker() != null
                    && invocation.getInvoker().getUrl() != null
                    && invocation.getInvoker().getInterface() != GenericService.class
                    && !invocation.getMethodName().startsWith("$")) {
                Type[] returnTypes = null;
                if (invocation instanceof RpcInvocation) {
                    returnTypes = ((RpcInvocation) invocation).getReturnTypes();
                    if (returnTypes != null) {
                        return returnTypes;
                    }
                }
                String service = invocation.getInvoker().getUrl().getServiceInterface();
                if (StringUtils.isNotEmpty(service)) {
                    Method method = getMethodByService(invocation, service);
                    if (method != null) {
                        returnTypes = ReflectUtils.getReturnTypes(method);
                    }
                }
                if (returnTypes != null) {
                    return returnTypes;
                }
            }
        } catch (Throwable t) {
            logger.warn(COMMON_REFLECTIVE_OPERATION_FAILED, "", "", t.getMessage(), t);
        }
        return null;
    }

    /**
     * 读取本次调用描述标识。相关处理委托给 {@code inv.getAttachment}。
     *
     * @return 本次调用描述标识
     */
    public static Long getInvocationId(Invocation inv) {
        String id = inv.getAttachment(ID_KEY);
        return id == null ? null : new Long(id);
    }

    /**
     * 内部调用 {@link #isAttachInvocationId}。
     *
     * Idempotent operation: invocation id will be added in async operation by default
     *
     * @param url
     * @param inv
     */
    public static void attachInvocationIdIfAsync(URL url, Invocation inv) {
        if (isAttachInvocationId(url, inv) && getInvocationId(inv) == null && inv instanceof RpcInvocation) {
            inv.setAttachment(ID_KEY, String.valueOf(INVOKE_ID.getAndIncrement()));
        }
    }

    /**
     * 值为空时返回 {@code isAsync(url, invocation)}。
     * 其中判断异步条件是否成立的步骤交给 {@link #isAsync}。
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @return 条件是否成立
     */
    private static boolean isAttachInvocationId(URL url, Invocation invocation) {
        String value = url.getMethodParameter(invocation.getMethodName(), AUTO_ATTACH_INVOCATIONID_KEY);
        if (value == null) {
            // add invocationid in async operation by default
            return isAsync(url, invocation);
        }
        return Boolean.TRUE.toString().equalsIgnoreCase(value);
    }

    /**
     * 读取方法名。相关处理委托给 {@code invocation.getMethodName}。
     *
     * @param invocation 本次调用描述
     * @return 方法名
     */
    public static String getMethodName(Invocation invocation) {
        if (($INVOKE.equals(invocation.getMethodName()) || $INVOKE_ASYNC.equals(invocation.getMethodName()))
                && invocation.getArguments() != null
                && invocation.getArguments().length > 0
                && invocation.getArguments()[0] instanceof String) {
            return (String) invocation.getArguments()[0];
        }
        return invocation.getMethodName();
    }

    /**
     * 读取实参数组。相关处理委托给 {@code invocation.getMethodName}。
     *
     * @param invocation 本次调用描述
     * @return 实参数组
     */
    public static Object[] getArguments(Invocation invocation) {
        if (($INVOKE.equals(invocation.getMethodName()) || $INVOKE_ASYNC.equals(invocation.getMethodName()))
                && invocation.getArguments() != null
                && invocation.getArguments().length > 2
                && invocation.getArguments()[2] instanceof Object[]) {
            return (Object[]) invocation.getArguments()[2];
        }
        return invocation.getArguments();
    }

    /**
     * 读取方法的形参类型数组。相关处理委托给 {@code invocation.getMethodName}。
     *
     * @param invocation 本次调用描述
     * @return 方法的形参类型数组
     */
    public static Class<?>[] getParameterTypes(Invocation invocation) {
        if (($INVOKE.equals(invocation.getMethodName()) || $INVOKE_ASYNC.equals(invocation.getMethodName()))
                && invocation.getArguments() != null
                && invocation.getArguments().length > 1
                && invocation.getArguments()[1] instanceof String[]) {
            String[] types = (String[]) invocation.getArguments()[1];
            if (types == null) {
                return new Class<?>[0];
            }
            Class<?>[] parameterTypes = new Class<?>[types.length];
            for (int i = 0; i < types.length; i++) {
                parameterTypes[i] = ReflectUtils.forName(types[i]);
            }
            return parameterTypes;
        }
        return invocation.getParameterTypes();
    }

    /**
     * 判断异步条件是否成立。其中读取方法名的步骤交给 {@link #getMethodName}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isAsync(URL url, Invocation inv) {
        boolean isAsync;

        if (inv instanceof RpcInvocation) {
            RpcInvocation rpcInvocation = (RpcInvocation) inv;
            if (rpcInvocation.getInvokeMode() != null) {
                return rpcInvocation.getInvokeMode() == InvokeMode.ASYNC;
            }
        }

        if (Boolean.TRUE.toString().equals(inv.getAttachment(ASYNC_KEY))) {
            isAsync = true;
        } else {
            isAsync = url.getMethodParameter(getMethodName(inv), ASYNC_KEY, false);
        }
        return isAsync;
    }

    /**
     * 其中读取返回类型的步骤交给 {@link #getReturnType}。
     *
     * @return 条件是否成立
     */
    public static boolean isReturnTypeFuture(Invocation inv) {
        Class<?> clazz;
        if (inv instanceof RpcInvocation) {
            clazz = ((RpcInvocation) inv).getReturnType();
        } else {
            clazz = getReturnType(inv);
        }
        return (clazz != null && CompletableFuture.class.isAssignableFrom(clazz)) || isGenericAsync(inv);
    }

    /**
     * 判断泛化调用标记异步条件是否成立。判定条件为 {@code $INVOKE_ASYNC.equals(inv.getMethodName())}。
     *
     * @return 条件是否成立
     */
    public static boolean isGenericAsync(Invocation inv) {
        return $INVOKE_ASYNC.equals(inv.getMethodName());
    }

    // check parameterTypesDesc to fix CVE-2020-1948
    public static boolean isGenericCall(String parameterTypesDesc, String method) {
        return ($INVOKE.equals(method) || $INVOKE_ASYNC.equals(method))
                && GENERIC_PARAMETER_DESC.equals(parameterTypesDesc);
    }

    // check parameterTypesDesc to fix CVE-2020-1948
    /**
     * 检查当前状态。
     * 判定条件为 {@code $ECHO.equals(method) && $ECHO_PARAMETER_DESC.equals(parameterTypesDesc)}。
     *
     * @param method 方法
     * @return 条件是否成立
     */
    public static boolean isEcho(String parameterTypesDesc, String method) {
        return $ECHO.equals(method) && $ECHO_PARAMETER_DESC.equals(parameterTypesDesc);
    }

    /**
     * {@code isReturnTypeFuture(inv)} 成立时返回 {@code InvokeMode.FUTURE}。
     * 内部调用 {@link #isReturnTypeFuture}。
     *
     * @param url 本次操作使用的 URL
     */
    public static InvokeMode getInvokeMode(URL url, Invocation inv) {
        if (inv instanceof RpcInvocation) {
            RpcInvocation rpcInvocation = (RpcInvocation) inv;
            if (rpcInvocation.getInvokeMode() != null) {
                return rpcInvocation.getInvokeMode();
            }
        }

        if (isReturnTypeFuture(inv)) {
            return InvokeMode.FUTURE;
        } else if (isAsync(url, inv)) {
            return InvokeMode.ASYNC;
        } else {
            return InvokeMode.SYNC;
        }
    }

    /**
     * 其中读取方法名的步骤交给 {@link #getMethodName}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isOneway(URL url, Invocation inv) {
        boolean isOneway;
        if (Boolean.FALSE.toString().equals(inv.getAttachment(RETURN_KEY))) {
            isOneway = true;
        } else {
            isOneway = !url.getMethodParameter(getMethodName(inv), RETURN_KEY, true);
        }
        return isOneway;
    }

    /**
     * {@code method.getReturnType() == void.class} 成立时返回 {@code null}。
     * 相关处理委托给 {@code invocation.getInvoker}。
     *
     * @param invocation 本次调用描述
     * @param service 服务
     * @throws NoSuchMethodException 找不到匹配的方法签名
     */
    private static Method getMethodByService(Invocation invocation, String service) throws NoSuchMethodException {
        Class<?> invokerInterface = invocation.getInvoker().getInterface();
        Class<?> cls = invokerInterface != null ? invokerInterface : ReflectUtils.forName(service);
        Method method = cls.getMethod(invocation.getMethodName(), invocation.getParameterTypes());
        if (method.getReturnType() == void.class) {
            return null;
        }
        return method;
    }

    /**
     * 读取超时时间。内部调用 {@code convertToNumber}。
     *
     * @param invocation 本次调用描述
     * @param defaultTimeout 默认超时时间
     * @return 超时时间
     */
    public static long getTimeout(Invocation invocation, long defaultTimeout) {
        long timeout = defaultTimeout;
        Object genericTimeout = invocation.getObjectAttachmentWithoutConvert(TIMEOUT_ATTACHMENT_KEY);
        if (genericTimeout == null) {
            genericTimeout = invocation.getObjectAttachmentWithoutConvert(TIMEOUT_ATTACHMENT_KEY_LOWER);
        }
        if (genericTimeout != null) {
            timeout = convertToNumber(genericTimeout, defaultTimeout);
        }
        return timeout;
    }

    /**
     * 读取超时时间。内部调用 {@code convertToNumber}。
     *
     * @param url 本次操作使用的 URL
     * @param methodName 方法名
     * @param context 上下文
     * @param invocation 本次调用描述
     * @param defaultTimeout 默认超时时间
     * @return 超时时间
     */
    public static long getTimeout(
            URL url, String methodName, RpcContext context, Invocation invocation, long defaultTimeout) {
        long timeout = defaultTimeout;
        Object timeoutFromContext = context.getObjectAttachment(TIMEOUT_KEY);
        Object timeoutFromInvocation = invocation.getObjectAttachment(TIMEOUT_KEY);

        if (timeoutFromContext != null) {
            timeout = convertToNumber(timeoutFromContext, defaultTimeout);
        } else if (timeoutFromInvocation != null) {
            timeout = convertToNumber(timeoutFromInvocation, defaultTimeout);
        } else if (url != null) {
            timeout = url.getMethodPositiveParameter(methodName, TIMEOUT_KEY, defaultTimeout);
        }
        return timeout;
    }

    /**
     * {@code RpcContext.getClientAttachment().getObjectAttachment(TIMEOUT_KEY) != null} 成立时返回 {@code "client-context"}。
     * 相关处理委托给 {@code RpcContext.getClientAttachment}。
     *
     * Resolve the winning timeout source before calculateTimeout changes invocation attachments.
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @param methodName 方法名
     */
    public static String timeoutSource(URL url, Invocation invocation, String methodName) {
        if (RpcContext.getClientAttachment().getObjectAttachment(TIME_COUNTDOWN_KEY) != null) {
            return "propagated-countdown";
        }
        if (RpcContext.getClientAttachment().getObjectAttachment(TIMEOUT_KEY) != null) {
            return "client-context";
        }
        if (invocation.getObjectAttachment(TIMEOUT_KEY) != null) {
            return "invocation";
        }
        if (url != null && url.hasParameter(methodName + "." + TIMEOUT_KEY)) {
            return "method-url";
        }
        if (url != null && url.hasParameter(TIMEOUT_KEY)) {
            return "service-url";
        }
        return "default";
    }

    /**
     * 计算超时时间。相关处理委托给 {@code invocation.setObjectAttachment}。
     *
     * @param url 本次操作使用的 URL
     * @param invocation 本次调用描述
     * @param methodName 方法名
     * @param defaultTimeout 默认超时时间
     */
    public static int calculateTimeout(URL url, Invocation invocation, String methodName, long defaultTimeout) {
        Object countdown = RpcContext.getClientAttachment().getObjectAttachment(TIME_COUNTDOWN_KEY);
        long timeout = defaultTimeout;
        if (countdown == null) {
            if (url != null) {
                timeout = RpcUtils.getTimeout(
                        url, methodName, RpcContext.getClientAttachment(), invocation, defaultTimeout);
                if (url.getMethodParameter(methodName, ENABLE_TIMEOUT_COUNTDOWN_KEY, false)) {
                    // pass timeout to remote server
                    invocation.setObjectAttachment(
                            TIMEOUT_ATTACHMENT_KEY, (int) Math.max(0, Math.min(timeout, Integer.MAX_VALUE)));
                }
            }
        } else {
            TimeoutCountDown timeoutCountDown = (TimeoutCountDown) countdown;
            timeout = timeoutCountDown.timeRemaining(TimeUnit.MILLISECONDS);
            // pass timeout to remote server
            invocation.setObjectAttachment(
                    TIMEOUT_ATTACHMENT_KEY, (int) Math.max(0, Math.min(timeout, Integer.MAX_VALUE)));
        }

        TimeoutCountDown callDeadline = (TimeoutCountDown) invocation.get(TimeoutCountDown.CALL_ATTRIBUTE);
        if (callDeadline != null) {
            timeout = Math.min(timeout, callDeadline.timeRemaining(TimeUnit.MILLISECONDS));
            invocation.setObjectAttachment(
                    TIMEOUT_ATTACHMENT_KEY, (int) Math.max(0, Math.min(timeout, Integer.MAX_VALUE)));
        }
        invocation.getObjectAttachments().remove(TIME_COUNTDOWN_KEY);
        return (int) Math.max(0, Math.min(timeout, Integer.MAX_VALUE));
    }

    /**
     * 返回路径中使用 {@code timeout == null ? defaultTimeout : timeout} 作为结果。
     *
     * @param obj 对象
     * @param defaultTimeout 默认超时时间
     */
    public static Long convertToNumber(Object obj, long defaultTimeout) {
        Long timeout = convertToNumber(obj);
        return timeout == null ? defaultTimeout : timeout;
    }

    /**
     * 相关处理委托给 {@code Long.parseLong}。
     *
     * @param obj 对象
     */
    public static Long convertToNumber(Object obj) {
        Long timeout = null;
        try {
            if (obj instanceof String) {
                timeout = Long.parseLong((String) obj);
            } else if (obj instanceof Number) {
                timeout = ((Number) obj).longValue();
            } else if (obj != null) {
                timeout = Long.parseLong(obj.toString());
            }
        } catch (Exception e) {
            // ignore
        }
        return timeout;
    }
}
