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

import java.lang.reflect.Constructor;

/**
 * RPC 调用中的 {@code Dubbo2RpcExceptionUtils}。可从 {@code loadClass} 查看具体处理。
 */
public class Dubbo2RpcExceptionUtils {
    private static final Class<? extends org.apache.dubbo.rpc.RpcException> RPC_EXCEPTION_CLASS;
    private static final Constructor<? extends org.apache.dubbo.rpc.RpcException> RPC_EXCEPTION_CONSTRUCTOR_I_S_T;

    static {
        RPC_EXCEPTION_CLASS = loadClass();
        RPC_EXCEPTION_CONSTRUCTOR_I_S_T = loadConstructor(int.class, String.class, Throwable.class);
    }

    /**
     * 加载类。相关处理委托给 {@code Class.forName}。
     *
     * @return 对应的 Java 类型
     */
    @SuppressWarnings("unchecked")
    private static Class<? extends org.apache.dubbo.rpc.RpcException> loadClass() {
        try {
            Class<?> clazz = Class.forName("com.alibaba.dubbo.rpc.RpcException");
            if (org.apache.dubbo.rpc.RpcException.class.isAssignableFrom(clazz)) {
                return (Class<? extends org.apache.dubbo.rpc.RpcException>) clazz;
            } else {
                return null;
            }
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * {@code RPC_EXCEPTION_CLASS}为空时返回 {@code null}。
     * 相关处理委托给 {@code RPC_EXCEPTION_CLASS.getConstructor}。
     *
     * @param parameterTypes 方法的形参类型数组
     */
    private static Constructor<? extends org.apache.dubbo.rpc.RpcException> loadConstructor(
            Class<?>... parameterTypes) {
        if (RPC_EXCEPTION_CLASS == null) {
            return null;
        }
        try {
            return RPC_EXCEPTION_CLASS.getConstructor(parameterTypes);
        } catch (Throwable e) {
            return null;
        }
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code RPC_EXCEPTION_CLASS != null && RPC_EXCEPTION_CONSTRUCTOR_I_S_T != null}。
     *
     * @return 条件是否成立
     */
    public static boolean isRpcExceptionClassLoaded() {
        return RPC_EXCEPTION_CLASS != null && RPC_EXCEPTION_CONSTRUCTOR_I_S_T != null;
    }

    /**
     * 返回字段 {@code RPC_EXCEPTION_CLASS}。
     *
     * @return 对应的 Java 类型
     */
    public static Class<? extends org.apache.dubbo.rpc.RpcException> getRpcExceptionClass() {
        return RPC_EXCEPTION_CLASS;
    }

    /**
     * {@code RPC_EXCEPTION_CONSTRUCTOR_I_S_T}为空时返回 {@code null}。
     * 相关处理委托给 {@code RPC_EXCEPTION_CONSTRUCTOR_I_S_T.newInstance}。
     *
     * @param code 代码
     * @param message 消息
     * @param cause 异常原因
     */
    public static org.apache.dubbo.rpc.RpcException newRpcException(int code, String message, Throwable cause) {
        if (RPC_EXCEPTION_CONSTRUCTOR_I_S_T == null) {
            return null;
        }
        try {
            return RPC_EXCEPTION_CONSTRUCTOR_I_S_T.newInstance(code, message, cause);
        } catch (Throwable e) {
            return null;
        }
    }
}
