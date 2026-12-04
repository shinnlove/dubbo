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
package com.alibaba.dubbo.rpc.support;

import java.lang.reflect.Type;

import com.alibaba.dubbo.common.URL;
import com.alibaba.dubbo.rpc.Invocation;

/**
 * 旧包名下的兼容入口。对应的新包类型为 {@link org.apache.dubbo.rpc.support.RpcUtils}。
 *
 * 2019-04-18
 */
public class RpcUtils extends org.apache.dubbo.rpc.support.RpcUtils {

    /**
     * 读取返回类型。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getReturnType(invocation)}。
     *
     * @param invocation 本次调用描述
     * @return 返回类型
     */
    public static Class<?> getReturnType(Invocation invocation) {
        return org.apache.dubbo.rpc.support.RpcUtils.getReturnType(invocation);
    }

    // TODO why not get return type when initialize Invocation?
    /**
     * 读取返回类型集合。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getReturnTypes(invocation)}。
     *
     * @param invocation 本次调用描述
     * @return 返回类型集合
     */
    public static Type[] getReturnTypes(Invocation invocation) {
        return org.apache.dubbo.rpc.support.RpcUtils.getReturnTypes(invocation);
    }

    /**
     * 读取本次调用描述标识。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getInvocationId(inv)}。
     *
     * @return 本次调用描述标识
     */
    public static Long getInvocationId(Invocation inv) {
        return org.apache.dubbo.rpc.support.RpcUtils.getInvocationId(inv);
    }

    /**
     * 将处理委托给下层对象。
     * 具体调用 {@code org.apache.dubbo.rpc.support.RpcUtils.attachInvocationIdIfAsync(url.getOriginalURL(), inv)}。
     *
     * Idempotent operation: invocation id will be added in async operation by default
     *
     * @param url
     * @param inv
     */
    public static void attachInvocationIdIfAsync(URL url, Invocation inv) {
        org.apache.dubbo.rpc.support.RpcUtils.attachInvocationIdIfAsync(url.getOriginalURL(), inv);
    }

    /**
     * 读取方法名。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getMethodName(invocation)}。
     *
     * @param invocation 本次调用描述
     * @return 方法名
     */
    public static String getMethodName(Invocation invocation) {
        return org.apache.dubbo.rpc.support.RpcUtils.getMethodName(invocation);
    }

    /**
     * 读取实参数组。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getArguments(invocation)}。
     *
     * @param invocation 本次调用描述
     * @return 实参数组
     */
    public static Object[] getArguments(Invocation invocation) {
        return org.apache.dubbo.rpc.support.RpcUtils.getArguments(invocation);
    }

    /**
     * 读取方法的形参类型数组。
     * 结果取自 {@code org.apache.dubbo.rpc.support.RpcUtils.getParameterTypes(invocation)}。
     *
     * @param invocation 本次调用描述
     * @return 方法的形参类型数组
     */
    public static Class<?>[] getParameterTypes(Invocation invocation) {
        return org.apache.dubbo.rpc.support.RpcUtils.getParameterTypes(invocation);
    }

    /**
     * 判断异步条件是否成立。
     * 判定条件为 {@code org.apache.dubbo.rpc.support.RpcUtils.isAsync(url.getOriginalURL(), inv)}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isAsync(URL url, Invocation inv) {
        return org.apache.dubbo.rpc.support.RpcUtils.isAsync(url.getOriginalURL(), inv);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code org.apache.dubbo.rpc.support.RpcUtils.isReturnTypeFuture(inv)}。
     *
     * @return 条件是否成立
     */
    public static boolean isReturnTypeFuture(Invocation inv) {
        return org.apache.dubbo.rpc.support.RpcUtils.isReturnTypeFuture(inv);
    }

    /**
     * 检查当前状态。
     * 判定条件为 {@code org.apache.dubbo.rpc.support.RpcUtils.isOneway(url.getOriginalURL(), inv)}。
     *
     * @param url 本次操作使用的 URL
     * @return 条件是否成立
     */
    public static boolean isOneway(URL url, Invocation inv) {
        return org.apache.dubbo.rpc.support.RpcUtils.isOneway(url.getOriginalURL(), inv);
    }
}
